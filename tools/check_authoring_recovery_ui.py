"""Disposable fixtures for a browser walkthrough; control the UI through CUA.

Run --prepare, then --verify-preview / --verify, then --cleanup from repo root.
Private account information remains in /tmp and is removed by cleanup.
"""
import argparse,json,secrets,sys,os
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'outputs/prototype'))
from erp import metadata as m,auth,schema_authoring,table_interface as interface
from erp.db import connect
from register_native import Registrar
import test_authoring_recovery as recovery
import test_table_interface as fixtures
p=argparse.ArgumentParser();p.add_argument('stage',choices=['prepare','verify-preview','verify','cleanup']);a=p.parse_args()
private=Path('/tmp/authoring-recovery-ui.json');report_dir=Path('validation/authoring-recovery');report_dir.mkdir(parents=True,exist_ok=True)
if a.stage=='prepare':
 if private.exists():raise SystemExit('A recovery walkthrough already exists; clean it up first.')
 recovery.RecoverySqlTests.setUpClass()
 with connect() as db,db.cursor() as q:
  reg=Registrar(q,['AZ1012','AZ1312']);r=reg.record('AZ1012',fixtures.PARENT+'MASTER');r['strings'][0]=r['key_text'];r['strings'][1]='Preserved toolbar';reg.put('AZ1012',r)
  for suffix in ['1 ','21']:
   r=reg.record('AZ1312',fixtures.PARENT+'MASTER'+suffix);r['strings'][0]=r['key_text'];r['strings'][1]=r['strings'][2]='Preserved '+suffix.strip();reg.put('AZ1312',r)
  reg.finish();q.execute('UPDATE metadata_epoch SET revision=revision+1 WHERE id=1')
  username='TEST_RECOVERY_'+secrets.token_hex(4).upper();password=secrets.token_urlsafe(25);salt=secrets.token_bytes(16)
  profile={'username':username,'name':'Recovery validation','group':'Z','company':'TEST','fileSystem':'CUBE','location':'MASTER','enabled':True}
  q.execute('INSERT INTO web_accounts(username,salt,password_hash,origin,profile) VALUES(%s,%s,%s,%s,%s)',(username,salt,auth.password_hash(password,salt),'test',json.dumps(profile)))
 private.write_text(json.dumps({'username':username,'password':password,'tables':fixtures.TableInterfaceTests.tables}));private.chmod(0o600);schema_authoring.invalidate();print('Prepared isolated fixtures and private account.')
elif a.stage=='verify-preview':
 assert private.exists();assert not m.records('AZ1039',keys=[fixtures.PARENT+'MASTER']);assert not m.records('AZ1018',keys=[fixtures.PARENT+'MASTER']);assert len(m.records('AZ1312',prefix=fixtures.PARENT+'MASTER'))==2
 (report_dir/'preview-cancel.json').write_text(json.dumps({'previewAndCancelMadeNoInterfaceChanges':True},indent=2)+'\n');print('Preview/cancel preserved the database.')
elif a.stage=='verify':
 assert private.exists();fields=m.records('AZ1002',prefix=recovery.DEST);parent=next(r for r in fields if ''.join(v.strip() for v in r['strings'][17:19])==fixtures.PARENT);child=next(r for r in fields if ''.join(v.strip() for v in r['strings'][17:19])==fixtures.CHILD)
 assert child['strings'][20].strip()==parent['key_text'][6:];assert child['strings'][1].strip()=='Child draft kept'
 assert m.records('AZ1039',keys=[fixtures.PARENT+'MASTER']);assert m.records('AZ1018',keys=[fixtures.PARENT+'MASTER']);tools=m.records('AZ1312',prefix=fixtures.PARENT+'MASTER');assert len(tools)==len({interface.tool_number(r) for r in tools})
 for suffix in ['1 ','21']:assert m.records('AZ1312',keys=[fixtures.PARENT+'MASTER'+suffix])[0]['strings'][2]=='Preserved '+suffix.strip()
 (report_dir/'live-result.json').write_text(json.dumps({'parentCreatedWithinChildDialog':True,'childDescriptionPreserved':True,'childParentMappingVerified':True,'buildGeneratedAfterReview':True,'numericToolIdsUnique':True,'legacyToolRecordsPreserved':True},indent=2)+'\n');print('Real saved child mapping and generated interface verified.')
else:
 state=json.loads(private.read_text())
 for table in state['tables']:
  header=m.records('AZ1001',keys=[table]);assert len(header)==1 and header[0]['strings'][3]=='_buildFixture'+table
 fixtures.TableInterfaceTests.tables=state['tables'];fixtures.TableInterfaceTests.tearDownClass()
 with connect() as db,db.cursor() as q:
  q.execute('DELETE FROM aaApplicationTrace WHERE revisedBy=%s',[state['username']]);q.execute('DELETE FROM prototype_drafts WHERE owner_user=%s',[state['username']]);q.execute('DELETE FROM web_sessions WHERE username=%s',[state['username']]);q.execute('DELETE FROM web_accounts WHERE username=%s AND origin=%s',[state['username'],'test']);assert q.rowcount==1
 private.unlink();(report_dir/'cleanup.json').write_text(json.dumps({'fixtureTablesRemoved':state['tables'],'accountRemoved':True},indent=2)+'\n');print('Disposed recovery fixtures and account.')
