"""Review/apply a dictionary-owned native schema. Bootstrap hooks stay CLI-only."""
import argparse,json,subprocess
from erp import native,native_schema
from erp.db import ROOT,connect

def bootstrap(table,token):
 spec=native.definition(table)
 if spec['role']!='application':raise PermissionError('Platform storage requires its own reviewed bootstrap migration.')
 plan=native_schema.plan(table)
 if token!=plan['nativePlanToken']:raise native.Conflict('Plan changed. Review it again before bootstrap.')
 blockers=[b for b in plan['blocked'] if not b.startswith(('Metadata invalidation hooks require','Metadata invalidation hooks are incomplete'))]
 if blockers:raise ValueError(' '.join(blockers))
 completed=0
 try:
  with connect() as db,db.cursor() as q:
   for statement in plan['steps']:q.execute(statement);completed+=1
  if spec.get('hooks',{}).get('metadataEpoch'):
   actual=native_schema.inspect(spec['sqlName']);hooked={t['EVENT_MANIPULATION'] for t in actual['triggers'] if t['ACTION_TIMING']=='AFTER' and 'metadata_epoch' in t['ACTION_STATEMENT']}
   for event in ['INSERT','UPDATE','DELETE']:
    if event in hooked:continue
    sql='CREATE TRIGGER '+native.ident('native_epoch_'+table+'_'+event.lower())+' AFTER '+event+' ON '+native.ident(spec['sqlName'])+' FOR EACH ROW UPDATE metadata_epoch SET revision=revision+1 WHERE id=1;'
    subprocess.run(['docker','exec','-i','bdk-mysql-prototype','sh','-c','MYSQL_PWD="$MYSQL_ROOT_PASSWORD" exec mysql -uroot bdk'],input=sql,text=True,capture_output=True,check=True);completed+=1
 except Exception:raise ValueError('Native bootstrap stopped after '+str(completed)+' completed changes; inspect the live schema before retrying.') from None
 return {'applied':True,'changes':completed,'matches':native_schema.plan(table)['matches']}

def main():
 p=argparse.ArgumentParser();p.add_argument('--table',required=True);group=p.add_mutually_exclusive_group();group.add_argument('--apply',action='store_true');group.add_argument('--bootstrap',action='store_true');p.add_argument('--token');args=p.parse_args();plan=native_schema.plan(args.table)
 if args.apply or args.bootstrap:
  if not args.token:p.error('--token from the reviewed plan is required')
  print(json.dumps(bootstrap(args.table,args.token) if args.bootstrap else native_schema.apply(args.table,args.token),indent=2));return
 path=ROOT.parent/('native-schema-plan-'+args.table+'.json');path.write_text(json.dumps(plan,indent=2));path.with_suffix('.sql').write_text(plan['sql']+';\n');print(json.dumps({'plan':str(path),'matches':plan['matches'],'steps':len(plan['steps']),'blocked':plan['blocked'],'nativePlanToken':plan['nativePlanToken']},indent=2))
if __name__=='__main__':main()
