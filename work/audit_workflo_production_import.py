import sys,json,collections
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp import metadata as m,production,menu_permissions
from erp.auth import legacy_profile
user={**legacy_profile('PET010'),'studio':True};features=menu_permissions.state(user)[0]
rows=m.records('MF4317');groups={r['key_text'].strip().casefold():r for r in m.records('MF4017')};headers={r['key_text']:r for r in m.records('AZ1018')}
identities={production.identity(r['key_text']):r for r in rows};actions=[]
for tool in m.records('AZ1312'):
 ref=production.reference(tool)
 if not ref or ref.get('selected'):continue
 item=str(ref['item']);key=(ref['group'].casefold(),str(int(item)) if item.isdigit() else item);target=identities.get(key)
 desc=production.description(target,user,features,headers,groups) if target else None
 actions.append({'id':tool['key_text'],'label':tool['strings'][2].strip(),'reference':ref,'definition':target['key_text'] if target else None,'browser':desc['browser'] if desc else None,'reason':desc.get('reason') if desc else 'missing or gated target','ready':bool(desc and not desc.get('reason'))})
report={'groups':len(groups),'items':len(rows),'literalActions':len(actions),'matchedLiteralActions':sum(bool(r['definition']) for r in actions),'readyLiteralActions':sum(r['ready'] for r in actions),'missingLiteralActions':sum(not r['definition'] for r in actions),'availableDefinitions':sum(bool(d and not d.get('reason')) for d in [production.description(r,user,features,headers,groups) for r in rows]),'actions':actions}
Path('outputs/workflo-production-launch-coverage.json').write_text(json.dumps(report,indent=2));print(json.dumps({k:v for k,v in report.items() if k!='actions'},indent=2));print('Ready examples:',json.dumps([a for a in actions if a['ready']][:5]))
