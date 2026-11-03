from .relational_links import toolbar_links,menu_links
"""Typed Java-container targets, distinct from BDK content frames and Java code."""
import hashlib,re

def tab_number(value):
 text=str(value or '').strip()
 if not text or re.fullmatch('0+',text):return None
 if not re.fullmatch('[0-9]+',text):raise ValueError('Invalid container tab ID')
 return int(text)

def container_target(module,table,container,tab=None):
 module,table,container=(str(v).strip() for v in (module,table,container))
 if not re.fullmatch('[A-Z0-9]{2}',module) or not re.fullmatch('[0-9]{4}',table) or not re.fullmatch('[A-Z0-9_-]{1,6}',container):raise ValueError('Invalid Java container target')
 return {'kind':'java_container','module':module,'table':table,'containerId':container,'tabId':tab_number(tab),'id':module+table+container}

def from_id(identifier,tab=None):return container_target(identifier[:2],identifier[2:6],identifier[6:].strip(),tab)

def content_target(identifier):return {'kind':'bdk_content_frame','id':identifier,'definitionTable':'AZ1033','fieldTable':'AZ1333'}

def implementation_target(container_key,symbol):
 """SCREEN_CODE.showFrame derives implementation suffix from the stored symbol.
 This symbol is not a lookup into AZ1036, and must not redirect container content.
 """
 symbol=str(symbol or '').strip()
 if not symbol:return {**from_id(container_key),'kind':'java_container_implementation'}
 if re.fullmatch('[A-Z0-9_-]{1,6}',symbol):return {**container_target(container_key[:2],container_key[2:6],symbol),'kind':'java_container_implementation'}
 match=re.fullmatch(r'EDIT[A-Z0-9]{2}[0-9]{4}([A-Z0-9_-]{1,6})',symbol,re.I)
 if not match:return {'kind':'java_implementation_symbol','symbol':symbol,'requiresJavaAdapter':True}
 target=container_target(container_key[:2],container_key[2:6],match[1])
 return {**target,'kind':'java_container_implementation','symbol':symbol,'derivedJavaClass':'rise.edit'+target['id']}

def resolve(field_id,record_key,source_id=None):
 """Resolve live class-backed toolbar links and legacy direct references."""
 from .db import query
 from . import metadata as m
 table=field_id[:6]
 if field_id=='AZ1312A009':
  from .record_creation import registry
  tools=m.records('AZ1312',keys=[record_key])
  if tools:
   class_id=tools[0]['strings'][9].strip();classes,containers=registry(m.epoch());entry=classes.get(class_id)
   if entry and entry.get('target'):
    target=entry['target'];return from_id(containers.get(target,{}).get('key',target),entry.get('tab'))
   if class_id.startswith('EDIT'):return None
  rows=query('SELECT container_key,tab_id FROM '+toolbar_links()+' WHERE toolbar_key=%s',(record_key.strip(),))
  return from_id(rows[0]['container_key'],rows[0]['tab_id']) if rows and rows[0]['container_key'] else None
 if field_id=='AZ1039A006':
  records=m.records('AZ1039',keys=[record_key])
  return implementation_target(record_key,records[0]['strings'][6]) if records else None
 if source_id is None:
  source=m.source(table)
  if not source:return None
  source_id=source['id']
 digest=hashlib.sha256(record_key.encode('latin1')).digest()
 rows=query('SELECT module_id,table_id,container_id,tab_id FROM direct_screen_links WHERE source_id=%s AND key_hash=%s AND field_id=%s',(source_id,digest,field_id))
 return container_target(rows[0]['module_id'],rows[0]['table_id'],rows[0]['container_id'],rows[0]['tab_id']) if rows else None

def container_actions(container_key):
 """Return typed button/event targets for a container, without executing Java."""
 from .db import query
 from . import metadata as m
 source=m.source('AZ1339')
 if not source:return []
 rows=query("SELECT l.field_id,l.module_id,l.table_id,l.container_id,l.tab_id,r.key_text,JSON_UNQUOTE(JSON_EXTRACT(r.strings,'$[1]')) label FROM direct_screen_links l JOIN "+m.record_sql(source['id'],'r')+" ON r.source_id=l.source_id AND r.key_hash=l.key_hash WHERE l.field_id LIKE %s AND r.key_text LIKE %s ORDER BY r.key_text",('AZ1339%',container_key.replace('\\','\\\\').replace('%','\\%').replace('_','\\_')+'%'))
 return [{'ownerRecord':r['key_text'],'field':r['field_id'],'label':str(r['label'] or '').strip(),'target':container_target(r['module_id'],r['table_id'],r['container_id'],r['tab_id'])} for r in rows]

def compatibility_columns(table,names,raw_alias='r'):
 """Rebuild a Java implementation name from native container data, never AZ1036."""
 if table!='AZ1039' or 'javaClassId' in names:return []
 raw="TRIM(COALESCE(JSON_UNQUOTE(JSON_EXTRACT(`"+raw_alias+"`.`strings`,'$[6]')),''))"
 return ["CASE WHEN "+raw+"='' THEN CONCAT('EDIT',`"+raw_alias+"`.`key_text`) WHEN CHAR_LENGTH("+raw+")>10 AND UPPER(LEFT("+raw+",4))='EDIT' THEN "+raw+" ELSE CONCAT('EDIT',LEFT(`"+raw_alias+"`.`key_text`,6),"+raw+") END AS `javaClassId`"]
