"""Inventory remaining scratch bindings before any global storage-policy migration."""
import sys,json,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp.db import query
from erp.native import ident
codes=['A025','A043','A044','A045','A048','N055']
cols={r['fieldKey'][6:]:r['sqlName'] for r in query('SELECT fieldKey,sqlName FROM azField WHERE fieldKey IN ('+','.join(['%s']*len(codes))+')',['AZ1333'+c for c in codes])}
rows=query('SELECT __legacy_key controlId,fieldId2,'+','.join(ident(n)+' AS '+ident(c) for c,n in cols.items())+' FROM azScreenField WHERE moduleId2=%s AND tableId2=%s',['AZ','1030'])
bound={r['control_id'] for r in query('SELECT control_id FROM temporary_control_bindings')}
report={'totalAz1030References':len(rows),'explicitTemporaryBindings':sum(r['controlId'] in bound for r in rows),'contentFrames':len({r['controlId'][:12] for r in rows}),'az1030OwnScreenControls':sum(r['controlId'].startswith('AZ1030') for r in rows),'fieldUsage':dict(collections.Counter(r['fieldId2'] for r in rows)),'existingExpressions':{c:sum(bool(str(r.get(c) or '').strip()) for r in rows) for c in ['A025','A043','A044','A045','A048']},'policy':'Explicit per-control session overrides enabled; no blanket conversion of existing AZ1030 workflows. Existing Java expressions and own-record administration require a separate behavior-preserving migration.','references':[{'control':r['controlId'],'field':'AZ1030'+r['fieldId2'],'temporary':r['controlId'] in bound} for r in rows]}
Path('outputs/az1030-session-binding-audit.json').write_text(json.dumps(report,indent=2)+'\n');print(json.dumps({k:v for k,v in report.items() if k!='references'}))
