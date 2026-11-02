import json,os
from pathlib import Path
import pymysql
ROOT=Path(__file__).resolve().parents[1]
CONFIG=Path(os.environ.get('ERP_DB_CONFIG',ROOT.parents[1]/'work/mysql-config.json'))
def config():return json.loads(CONFIG.read_text())
def connect(local=False):
 c=config();return pymysql.connect(host='127.0.0.1',port=c['port'],user='erp',password=c['password'],database='bdk',charset='utf8mb4',autocommit=True,local_infile=local,cursorclass=pymysql.cursors.DictCursor,read_timeout=600,write_timeout=600)
def query(sql,args=()):
 with connect() as c,c.cursor() as q:q.execute(sql,args);return q.fetchall()
