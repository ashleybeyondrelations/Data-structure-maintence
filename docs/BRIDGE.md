# Bridge authoring and recovery

Bridge provides a shared custom web canvas per authenticated username. Studio access is required. Separate browser sessions for the same login share content and JSON state, with polling about once per second. It does not write proposals into application metadata.

HTML can include inline JavaScript and CSS. The sandbox allows scripts but has an opaque origin, no parent DOM/cookies, and no network access. Bundle dependencies inline. The parent only relays shared-state messages from the current frame and channel through authenticated, CSRF-protected endpoints.

## Review boundary

Bridge content is for collaboration and review only. Generating or updating a Bridge canvas, selecting tools, sorting fields, or adding notes does not authorize database, schema, metadata, or application screen changes based on that content. Discuss the review with the user and agree on the changes to apply before making them. Keep Bridge interactions in its private shared-state files until that separate implementation direction is given.

## Shared-state API

```js
Bridge.onChange(state => render(state));
const state = Bridge.getState();
await Bridge.update(['placements', 'description'], 'data');
```

`Bridge.get(path)` reads a value. Paths are arrays of object keys; arrays can be replaced as whole values. Updates to different paths merge. Stale updates to the same path are rejected. For text drafts, capture the base value when editing starts and submit it explicitly:

```js
await Bridge.patch([{
  path: ['notes'], exists: true, base: originalNotes, value: editedNotes
}]);
```

Handle rejected promises and retain the local draft until the user resolves the conflict. `Bridge.onChange` returns an unsubscribe function. `Bridge.clientId` and `Bridge.username` identify the browser and account. State must be a JSON object. State/HTML each have an 8 MiB resource bound; this is not a fixed widget schema.

## Local publishing

From the repository, use the application's Python environment and database configuration to locate the normal work directory, or pass `--directory` explicitly:

```sh
python tools/bridge_workspace.py --directory /path/to/work/bridge list
python tools/bridge_workspace.py --directory /path/to/work/bridge --user USER read --state-only
python tools/bridge_workspace.py --directory /path/to/work/bridge --user USER publish --html /tmp/canvas.html --title 'Field review'
```

HTML-only publishing preserves collaborative state. Pass `--expected-content-version` from a prior read to guard against another publisher. Replacing state additionally requires `--state file.json --expected-version N` from a prior read. The UI publisher uses the same revision checks. Local publishing is trusted filesystem access, not an HTTP ability to select another user.

## Storage and recovery

Default snapshots live in `CONFIG.parent/bridge`, configurable with `ERP_BRIDGE_DIR`. In the deployed application this is `/home/devuser/Documents/Codex/2026-10-30/erp-web-migration/work/bridge`. Private directories use mode 0700; snapshot and lock files use 0600. Filenames hash the normalized username. Changes are protected by thread/process locks, written using atomic replacement and fsync, and detected by other processes. Every accepted update is saved; graceful shutdown also flushes the cache. These files contain user content and are excluded from Git. Back them up separately if needed.

No Bridge SQL tables are created. `install_bridge.py` registers only the class-backed Design and administration menu entry. Authentication and Studio gating remain server-side.

Validation covers two independent browser sessions, drag/selector updates, conflicting notes, isolated users, sandbox access, forged messages, custom JavaScript publishing, UI publication, and graceful restart recovery.
