"""Bulk inventory of browser columns pointing at absent tables or fields."""
import collections,json
from erp.db import query,ROOT
from erp import metadata as m
from erp.browser_columns import problems

def audit():
 tables={r['key_text'] for r in m.records('AZ1001')};fields={r['key_text']:r for r in m.records('AZ1002')};sources=query('SELECT id,path,row_count,revision,export_sha FROM sources WHERE table_id=%s AND status=%s',('AZ1318','complete'));invalid=[];checked=0
 for source in sources:
  for row in query('SELECT key_hash,key_text,strings,numbers FROM legacy_records WHERE source_id=%s',(source['id'],)):
   row=m.unpack(row);checked+=1;bad=problems(row,tables,fields)
   if bad:invalid.append({'sourceId':source['id'],'source':source['path'],'key':row['key_text'],'keyHash':row['key_hash'].hex(),'description':row['strings'][1].strip(),'browser':row['key_text'][:12],'reasons':bad})
 report={'scope':'AZ1318 browser columns across all imported sources; current explicit and interpreted AZ1001/AZ1002 definitions accepted','blankReferencePolicy':'Blank module/table values inherit from the browser key; blank computed-field slots and 0000 no-table placeholders are not treated as missing references. X-prefixed virtual columns are preserved. Explicit stored join table pointers are checked even when inactive.','checkedRecords':checked,'invalidRecords':len(invalid),'affectedBrowsers':len({r['browser'] for r in invalid}),'reasonCounts':dict(collections.Counter(p['reason'] for r in invalid for p in r['reasons'])),'sources':sources,'records':invalid}
 (ROOT.parent/('browser-column-reference-audit.json' if '--verify' in __import__('sys').argv else 'browser-column-cleanup-plan.json')).write_text(json.dumps(report,indent=2));print(json.dumps({k:v for k,v in report.items() if k not in ['records','sources']},indent=2))
 return report
if __name__=='__main__':audit()
