import json,os
from pathlib import Path
import pymysql
from contextlib import contextmanager
from contextvars import ContextVar
_READ_SESSION=ContextVar('erp_read_session',default=None)
ROOT=Path(__file__).resolve().parents[1]
CONFIG=Path(os.environ.get('ERP_DB_CONFIG',ROOT.parents[1]/'work/mysql-config.json'))
def config():return json.loads(CONFIG.read_text())
def connect(local=False):
 c=config();return pymysql.connect(host='127.0.0.1',port=c['port'],user='erp',password=c['password'],database='bdk',charset='utf8mb4',autocommit=True,local_infile=local,cursorclass=pymysql.cursors.DictCursor,read_timeout=600,write_timeout=600)
@contextmanager
def read_session():
 # One thread/context-local autocommit connection per bounded request/compilation.
 # Explicit writer transactions always use their own connect() connection.
 if _READ_SESSION.get() is not None:
  yield;return
 connection=connect();token=_READ_SESSION.set(connection)
 try:yield
 finally:
  _READ_SESSION.reset(token);connection.close()
def query(sql,args=()):
 borrowed=_READ_SESSION.get()
 if borrowed is not None:
  with borrowed.cursor() as q:q.execute(sql,args);return q.fetchall()
 with connect() as c,c.cursor() as q:q.execute(sql,args);return q.fetchall()
