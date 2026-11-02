from pathlib import Path
import os,signal
root=Path(__file__).resolve().parents[1]
for entry in Path('/proc').iterdir():
 if not entry.name.isdigit():continue
 try:
  args=(entry/'cmdline').read_bytes().split(b'\0')
  if len(args)>1 and args[1]==b'outputs/prototype/correct_child_keys.py' and (entry/'cwd').resolve()==root:os.kill(int(entry.name),signal.SIGTERM)
 except OSError:pass
