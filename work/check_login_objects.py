"""Exercise the public SQL-object login with disposable local accounts."""
import sys,json,subprocess,secrets
sys.path.insert(0,'outputs/prototype')
from test_sessions import SessionTests
from erp.db import connect
from erp import auth
SessionTests.setUpClass()
mini="T"+secrets.token_hex(3).upper()[:5]
with connect() as db,db.cursor() as q:
 salt=secrets.token_bytes(16);profile={"username":mini,"name":"Temporary login test","group":"Z","company":"TEST","location":"MASTER","enabled":True}
 q.execute('INSERT INTO web_accounts(username,salt,password_hash,origin,profile) VALUES(%s,%s,%s,"local",%s)',[mini,salt,auth.password_hash(SessionTests.password,salt),json.dumps(profile)])
SessionTests.users["mini"]=mini
try:
 result=subprocess.run(['/home/devuser/.cache/codex-runtimes/codex-primary-runtime/dependencies/node/bin/node','work/check_login_objects.cjs'],input=json.dumps({'username':mini,'password':SessionTests.password}),text=True)
 raise SystemExit(result.returncode)
finally:SessionTests.tearDownClass()
