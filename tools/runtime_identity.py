#!/usr/bin/env python3
"""Read-only source/deployment comparison; never claims an in-memory revision."""
import argparse
import hashlib
import json
import os
from pathlib import Path, PurePosixPath
import re
import subprocess
import sys
from datetime import datetime, timezone

DEFAULT_LIVE = Path('/home/devuser/Documents/Codex/2026-10-30/erp-web-migration/outputs/prototype')
TOP_LEVEL = {'server.py', 'start.py', 'start_mysql.py', 'requirements.txt'}
DEFINITION_FILES = {'erp/app_surfaces.json', 'erp/details_usage.json', 'erp/main_workspace_properties.json'}
WEB_SUFFIXES = {'.js', '.css', '.html', '.svg', '.png', '.jpg', '.jpeg', '.gif', '.ico', '.woff', '.woff2'}


def utc(timestamp=None):
    return datetime.fromtimestamp(timestamp, timezone.utc).isoformat() if timestamp is not None else datetime.now(timezone.utc).isoformat()


def eligible(name):
    """Explicit runtime scope: omit tests, caches, journals and private configs."""
    path = PurePosixPath(name)
    if any(part.startswith('.') or part == '__pycache__' for part in path.parts):
        return False
    if path.name.startswith('test_'):
        return False
    return (name in TOP_LEVEL or name in DEFINITION_FILES or
            (path.parts[0] in {'erp', 'backend_methods'} and path.suffix == '.py') or
            (path.parts[0] == 'web' and path.suffix in WEB_SUFFIXES))


def digest(path):
    result = hashlib.sha256()
    with path.open('rb') as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b''):
            result.update(block)
    return result.hexdigest()


def inventory(root, names=()):
    selected = {name for name in names if eligible(name)}
    hashes, errors = {}, {}
    for directory, subdirs, files in os.walk(root, followlinks=False):
        subdirs[:] = [part for part in subdirs if not part.startswith('.') and part != '__pycache__']
        if Path(directory) == root:
            subdirs[:] = [part for part in subdirs if part in {'erp', 'backend_methods', 'web'}]
        for part in list(subdirs):
            target = Path(directory) / part
            if target.is_symlink():
                errors[target.relative_to(root).as_posix() + '/'] = 'symlink directory is outside the verified regular-file contract'
                subdirs.remove(part)
        for filename in files:
            relative = (Path(directory) / filename).relative_to(root).as_posix()
            if eligible(relative):
                selected.add(relative)
    for name in sorted(selected):
        path = root / name
        try:
            # A linked parent can conceal source outside the declared runtime tree.
            if any(parent.is_symlink() for parent in [path, *path.parents] if parent != root and root in parent.parents):
                raise ValueError('symlink is outside the verified regular-file contract')
            if not path.is_file():
                raise ValueError('expected file is missing or is not a regular file')
            hashes[name] = digest(path)
        except (OSError, ValueError) as exc:
            errors[name] = str(exc)
    return hashes, errors


def tree_digest(hashes):
    return hashlib.sha256(json.dumps(hashes, sort_keys=True, separators=(',', ':')).encode()).hexdigest()


def compare(repo_source, live_source, expected=()):
    repo_hashes, repo_errors = inventory(repo_source, expected)
    live_hashes, live_errors = inventory(live_source)
    differences = [{'path': name, 'repositorySHA256': repo_hashes[name], 'liveSHA256': live_hashes[name]}
                   for name in sorted(repo_hashes.keys() & live_hashes.keys()) if repo_hashes[name] != live_hashes[name]]
    missing = sorted(repo_hashes.keys() - live_hashes.keys())
    extra = sorted(live_hashes.keys() - repo_hashes.keys())
    result = {
        'scope': 'server/start/start_mysql/requirements; Python in erp and backend_methods; allowlisted definition JSON; web assets',
        'excluded': 'tests, docs, migration/installer/audit tools, generated outputs, caches, dependencies, private configs and runtime data',
        'repositoryFiles': len(repo_hashes), 'liveFiles': len(live_hashes),
        'repositoryTreeSHA256': tree_digest(repo_hashes), 'liveTreeSHA256': tree_digest(live_hashes),
        'different': differences, 'missingFromLive': missing, 'extraInLive': extra,
        'repositoryReadErrors': repo_errors, 'liveReadErrors': live_errors,
        'matches': bool(repo_hashes) and not (differences or missing or extra or repo_errors or live_errors),
    }
    return result, live_hashes


def git(repo, *args):
    return subprocess.check_output(['git', '-C', str(repo), *args], stderr=subprocess.PIPE).decode().strip()


def git_source(repo):
    prefix = 'outputs/prototype/'
    tracked = git(repo, 'ls-files', '-z', '--', prefix).split('\0')
    tracked = [name[len(prefix):] for name in tracked if name.startswith(prefix) and eligible(name[len(prefix):])]
    changed = set()
    for args in [('diff', '--name-only', '-z', 'HEAD', '--', prefix),
                 ('ls-files', '--others', '--exclude-standard', '-z', '--', prefix)]:
        changed.update(name[len(prefix):] for name in git(repo, *args).split('\0')
                       if name.startswith(prefix) and eligible(name[len(prefix):]))
    return {'commit': git(repo, 'rev-parse', 'HEAD'), 'runtimeSourceDirty': bool(changed),
            'changedRuntimePaths': sorted(changed)}, tracked


def process_evidence(live, port, hashes):
    result = {'port': port, 'listeners': [], 'loadedSourceRevision': None,
              'loadedRevisionVerification': 'Unverified: current process has no startup source-digest attestation. Disk parity does not prove which Python modules are already loaded.'}
    try:
        listeners = subprocess.check_output(['ss', '-ltnp', f'sport = :{port}'], stderr=subprocess.PIPE).decode()
        result['listening'] = len(listeners.splitlines()) > 1
        pids = sorted(set(int(pid) for pid in re.findall(r'pid=(\d+)', listeners)))
        if result['listening'] and not pids:
            result['processInspection'] = 'Listener exists; process identity is unavailable with current permissions.'
        boot = next(int(line.split()[1]) for line in Path('/proc/stat').read_text().splitlines() if line.startswith('btime '))
        for pid in pids:
            process = Path('/proc') / str(pid)
            try:
                args = (process / 'cmdline').read_bytes().split(b'\0')
                # Do not report complete command lines or environment variables.
                script = Path(os.fsdecode(args[1])) if len(args) > 1 else None
                if script and not script.is_absolute():
                    script = (process / 'cwd').resolve() / script
                started = boot + int((process / 'stat').read_text().rsplit(')', 1)[1].split()[19]) / os.sysconf('SC_CLK_TCK')
                matches = bool(script and script.resolve() == live / 'server.py')
                item = {'pid': pid, 'executable': str((process / 'exe').resolve()),
                        'startedUTC': utc(started), 'serverScriptMatchesLive': matches}
                if matches:
                    item['serverScript'] = str(script)
                    item['pythonOrDefinitionFilesModifiedAfterStart'] = sorted(
                        name for name in hashes if (name.endswith('.py') or name in DEFINITION_FILES)
                        and (live / name).stat().st_mtime > started)
                    item['staticFilesModifiedAfterStart'] = sorted(
                        name for name in hashes if name.startswith('web/') and (live / name).stat().st_mtime > started)
                result['listeners'].append(item)
            except (OSError, ValueError, IndexError):
                result['listeners'].append({'pid': pid, 'inspection': 'Process exited or is not readable.'})
    except (OSError, ValueError, StopIteration, subprocess.SubprocessError):
        result['processInspection'] = 'Unavailable: requires Linux /proc and ss with readable listener identity.'
    return result


def backup_identity(repo):
    manifest_path = repo / 'backups/manifest.json'
    manifest = json.loads(manifest_path.read_text())
    result = {key: manifest.get(key) for key in ['createdUTC', 'database', 'archiveIncluded', 'file', 'bytes', 'sha256']}
    name = result['file']
    if not isinstance(name, str) or Path(name).name != name:
        raise ValueError('Backup manifest file must be a filename inside backups/')
    archive = repo / 'backups' / name
    result['snapshotPresent'] = archive.is_file()
    result['snapshotChecksumMatches'] = digest(archive) == result['sha256'] if archive.is_file() else None
    result['currentDatabaseComparison'] = 'Not performed. This identifies a historical backup, not the live database contents or metadata revision.'
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--repo', type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument('--live', type=Path, default=DEFAULT_LIVE)
    parser.add_argument('--port', type=int, default=8766)
    parser.add_argument('--output', type=Path, help='Optional JSON report path; runtime and database are never modified.')
    args = parser.parse_args()
    repo, live = args.repo.resolve(), args.live.resolve()
    try:
        source, tracked = git_source(repo)
        comparison, hashes = compare(repo / 'outputs/prototype', live, tracked)
        report = {'observedUTC': utc(), 'repository': str(repo), 'liveDirectory': str(live),
                  'source': source, 'onDiskRuntime': comparison,
                  'process': process_evidence(live, args.port, hashes), 'backup': backup_identity(repo)}
        content = json.dumps(report, indent=2) + '\n'
        if args.output:
            args.output.parent.mkdir(parents=True, exist_ok=True)
            args.output.write_text(content)
        else:
            print(content, end='')
        return 0 if comparison['matches'] else 1
    except (OSError, ValueError, subprocess.SubprocessError) as exc:
        print(f'Runtime identity audit could not complete: {type(exc).__name__}', file=sys.stderr)
        return 2


if __name__ == '__main__':
    sys.exit(main())
