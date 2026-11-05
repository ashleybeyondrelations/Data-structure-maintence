"""Read-only review checks: no generation, SQL writes or metadata changes.

Run from repository root with PYTHONPATH=outputs/prototype and the project venv.
The persistence example reproduces the field assignment loop in
erp.frame_variants.create in memory; it is not an end-to-end generation test.
"""
import copy
import json
from pathlib import Path
from unittest.mock import patch

from erp import db, frame_variants as variants, layout, native, screen_designer


def record(key):
    return {'key_text': key, 'strings': [''] * 100, 'numbers': ['0'] * 100}


desktop = record('AA9001MASTER')
desktop['strings'][38] = 'MOBILE'
mobile = record('AA9001MOBILE')
mobile['strings'][38] = 'MASTER'
mobile['numbers'][38] = '1'
with patch.object(variants.m, 'records', return_value=[desktop, mobile]), \
        patch.object(screen_designer, 'document', return_value={'base': {}}), \
        patch.object(db, 'connect', side_effect=AssertionError('No SQL allowed')):
    assert variants.select('AA9001MASTER', 'mobile') == 'AA9001MOBILE'
    assert not variants.can_generate('AA9001MASTER', {'studio': True})
    try:
        variants.create({'studio': True}, {'source': 'AA9001MASTER', 'id': 'MOBIL2', 'base': {}})
    except native.Conflict as error:
        refusal = str(error)
    else:
        raise AssertionError('Generation should refuse an existing alternate')

old = record('AA9001MAIN01001000')
old['numbers'][90:97] = ['500', '100', '380', '100', '650', '100', '1']
content = {'panels': [], 'fields': [{
    'id': old['key_text'], 'x': 500, 'y': 100, 'labelX': 380, 'labelY': 100,
    'descX': 650, 'descY': 100, 'width': 12, 'label': 'Example',
    'ui': {'kind': 'text'}, 'descHidden': False,
}]}
flowed, _, _ = variants.reflow(content, [], 352)
field = flowed['fields'][0]
copied = copy.deepcopy(old)
n = copied['numbers']
# Exact coordinate assignment used by create at the reviewed revision.
for i, name, unit, tweak in [(1, 'x', 8, 22), (2, 'y', 19, 23),
                            (7, 'labelX', 8, 12), (8, 'labelY', 19, 13),
                            (4, 'descX', 8, 32), (5, 'descY', 19, 33)]:
    n[i] = str(int(field[name] // unit))
    n[tweak] = str(field[name] % unit)
n[9] = str(field['labelWidth'])
n[3] = str(field['width'])
n[6] = str(field['descriptionWidth'])
n[61] = '1'
resolved = layout.field(copied)
result = {
    'readOnly': True,
    'existingMobileSelected': True,
    'existingAlternateGenerationRefusedBeforeSql': refusal,
    'coordinateExample': {
        'kind': 'synthetic in-memory save-loop reproduction, not live generation',
        'reflowIntended': {'x': field['x'], 'y': field['y']},
        'resolvedAfterCopyAssignments': {k: resolved['data'][k] for k in ['x', 'y']},
        'absolutePositioningStillActive': resolved['absolute'],
        'staleAbsoluteCoordinatesOverrideReflow': resolved['data']['x'] != field['x'],
    },
}
assert result['coordinateExample']['staleAbsoluteCoordinatesOverrideReflow']
Path(__file__).with_name('mobile-read-only-check.json').write_text(json.dumps(result, indent=2) + '\n')
print(json.dumps(result, indent=2))
