import sys,json
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from import_data import EXPORT
inv=json.loads((EXPORT/'inventory.json').read_text());entry=next(e for e in inv if e.get('relative')=='data/AZ1039')
original={bytes.fromhex(line.split('\t',1)[0]).decode('latin1') for line in Path(entry['output']).read_text().splitlines()}
current={r['key_text'] for r in query('SELECT key_text FROM legacy_records WHERE source_id=41')}
added=sorted(current-original);toolbar={r['container_key'] for r in query('SELECT container_key FROM toolbar_container_links WHERE container_key IS NOT NULL')}
report={'originalContainerCount':len(original),'currentContainerCount':len(current),'addedContainerKeys':added,'addedContainersUsedByToolbars':sorted(set(added)&toolbar),'removableGeneratedContainers':sorted(set(added)-toolbar),'missingOriginalContainers':sorted(original-current)}
Path('outputs/generated-container-cleanup-audit.json').write_text(json.dumps(report,indent=2));print(json.dumps(report,indent=2))
