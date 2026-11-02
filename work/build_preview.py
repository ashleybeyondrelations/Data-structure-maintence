#!/usr/bin/env python3
"""Generate an inert web form from real BDK screen metadata, not business records."""
import collections
import html
import json
from pathlib import Path

HERE = Path(__file__).resolve().parent
EXPORT = Path('/home/devuser/Documents/ChatGPT/devops-stack/legacy-analysis/table-export')
INVENTORY = {e['relative']: e for e in json.loads((EXPORT / 'inventory.json').read_text())}

def records(table):
    entry = INVENTORY['data/' + table]
    schema = entry['schema']
    sc, nc = schema['string_upper'], schema['numeric_upper']
    with Path(entry['output']).open() as f:
        for line in f:
            parts = line.rstrip('\n').split('\t')
            if len(parts) != sc + nc + 4:
                raise ValueError(f'{table}: unexpected export column count')
            yield {'key': bytes.fromhex(parts[0]).decode('latin1'),
                   'strings': [bytes.fromhex(s).decode('latin1') for s in parts[2:3+sc]],
                   'numbers': parts[3+sc:]}

def build(screen_id='HR7020TABSEC'):
    definitions = {r['key']: r for r in records('AZ1002')}
    screens = {r['key']: r for r in records('AZ1033')}
    catalog = {r['key']: r for r in records('AZ1001')}
    screen = screens[screen_id]
    fields = []
    for r in records('AZ1333'):
        if r['key'][:12] != screen_id:
            continue
        s, n = r['strings'], r['numbers']
        field_key = s[2].strip() + s[3].strip() + s[4].strip()
        definition = definitions.get(field_key)
        ds = definition['strings'] if definition else [''] * 63
        dn = definition['numbers'] if definition else ['0'] * 32
        label = s[8].strip() or s[1].strip() or ds[1].strip() or field_key
        fields.append({'id': r['key'], 'field_key': field_key,
                       'label': label, 'name': ds[3].strip(), 'type_code': ds[2].strip(),
                       'data_type': ds[16].strip(), 'input_hint': s[30].strip() or ds[30].strip(),
                       'max_length': int(float(dn[2] or 0)),
                       'mask': ds[7].strip(), 'display_length': float(n[3] or 0),
                       'x': float(n[1] or 0), 'y': float(n[2] or 0),
                       'label_x': float(n[7] or 0), 'label_y': float(n[8] or 0),
                       'enabled': n[52] != '0', 'password': n[66] != '0', 'before_hook': s[43].strip(),
                       'after_hook': s[44].strip(), 'default_expression': s[45].strip(),
                       'metadata_resolved': definition is not None})
    # Exact Y rows are the conservative first pass. Do not guess cross-row equivalence.
    groups = collections.defaultdict(list)
    for field in fields:
        groups[field['y']].append(field)
    rows = []
    for y, group in sorted(groups.items()):
        ordered = sorted(group, key=lambda f: (f['x'], f['id']))
        rows.append({'legacy_y': y, 'fields': ordered})
    # Pair adjacent singleton rows without losing source order; retain shared-Y rows.
    paired = []
    for row in rows:
        if len(row['fields']) == 1 and paired and len(paired[-1]['fields']) == 1:
            paired[-1]['fields'].extend(row['fields'])
        else:
            paired.append(row)
    rows = paired
    payload = {'screen_id': screen_id, 'title': screen['strings'][1].strip(),
               'rows': rows, 'field_count': len(fields),
               'review': ['Shared-Y rows retained; adjacent single fields paired in source order for a two-column trial.',
                          'Java defaults and event hooks are recorded but never evaluated.',
                          'No ERP data is loaded or written; save stores a browser-session draft only.'],
               'provenance': {'screen': 'AZ1033', 'screen_fields': 'AZ1333', 'field_definitions': 'AZ1002', 'tables': 'AZ1001'}}
    output = HERE.parent / 'outputs' / 'preview'
    output.mkdir(exist_ok=True)
    (output / 'screen.json').write_text(json.dumps(payload, indent=2) + '\n')
    template = (HERE / 'screen-preview-template.html').read_text()
    safe = json.dumps(payload).replace('<', '\\u003c').replace('>', '\\u003e').replace('&', '\\u0026')
    (output / 'index.html').write_text(template.replace('__SCREEN_DATA__', safe))
    (output / 'table-catalog.json').write_text(json.dumps([
        {'id': r['key'], 'title': r['strings'][1].strip()} for r in catalog.values()], indent=2) + '\n')
    print(f'{screen_id}: {len(fields)} fields in {len(rows)} inferred rows')
    return payload

if __name__ == '__main__':
    import sys
    build(sys.argv[1] if len(sys.argv)>1 else 'HR7020TABSEC')
