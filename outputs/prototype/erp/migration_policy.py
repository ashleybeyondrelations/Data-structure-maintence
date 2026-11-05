"""Explicit scope exclusions for legacy structures replaced in the Java ERP."""
from . import metadata as m
from functools import lru_cache

LEGACY_TABLES={'AZ1034':('legacy_screen_style','JFRM field geometry and AZ1633 containers'),'AZ1334':('legacy_screen_style','JFRM field geometry and AZ1633 containers'),'AZ1301':('legacy_relation_registry','AZ1002 dictionary relationships, as used by beanAll.findLinks')}

def retired_kind(definition):
 table=definition.get('key_text','').strip()
 if table in LEGACY_TABLES:return LEGACY_TABLES[table][0]
 strings=definition['strings'];kind=strings[18].strip().casefold() if len(strings)>18 else '';comment=strings[23].strip().casefold() if len(strings)>23 else ''
 # Use the dictionary's table flavor and explicit SQL exclusion, not a name match.
 if kind=='note':return 'inline_notes'
 if kind=='log' and 'not an sql table' in comment:return 'application_trace'
 return None

def archived_note_log_tables():
 """Current dictionary-only archive status, cached by metadata revision."""
 from .definition_cache import revision
 revision('AZ1001')
 return _archived_note_log_tables(m.epoch())

@lru_cache(maxsize=2)
def _archived_note_log_tables(version):
 from . import dictionary_schema as d
 d.refresh();state=d.data();published=state['tableRows']
 # Only two native header columns determine archive status. Reconstructing every
 # legacy array here used to compile all storage adapters after each metadata save.
 return frozenset(table for table,r in state['headers'].items() if table not in published and table not in LEGACY_TABLES and (str(r['screenFormLabel'] or '').strip().casefold()=='note' or str(r['screenFormLabel'] or '').strip().casefold()=='log' and 'not an sql table' in str(r['qualifiedName'] or '').strip().casefold()))

def exclusions():
 return {r['key_text']:{'kind':kind,'label':r['strings'][1].strip(),'replacement':'notes text field on the owning record' if kind=='inline_notes' else LEGACY_TABLES[r['key_text']][1] if r['key_text'] in LEGACY_TABLES else 'application-wide trace (AA9088)'} for r in m.records('AZ1001') if (kind:=retired_kind(r))}

def apply_report_scope(report,ignored,relation_targets=None):
 """Keep history visible while exposing only actionable active-scope counts."""
 for key in ['exceptionSummary','definitionIssues','unsupportedDefinitions']:
  if key not in report:continue
  all_items=report.get('ignoredLegacy',{}).get(key,[])+report[key]
  retired=[];active=[]
  for item in all_items:
   field=item.get('field_id',item.get('field',''));target=item.get('target',item.get('targetTable','')) or (relation_targets or {}).get(field,'')
   (retired if field[:6] in ignored or target in ignored or retired_relationship(field) else active).append(item)
  report[key]=active;report.setdefault('ignoredLegacy',{})[key]=retired
 return report

# Screen-wide tab-record loading belonged to AZJTAB07/AZTABC07. Current JFRM
# uses AZ1333 field bindings and AZ1002 key ancestry/relationships instead.
SCREEN_RELATED_FIELDS={'AZ1033A033','AZ1033A035','AZ1033A036'}
def retired_relationship(field_id):
 if field_id=='AA9088A009':return 'execution_provenance_not_class_reference'
 if field_id in SCREEN_RELATED_FIELDS:return 'legacy_screen_related_record'
 if field_id=='AZ1312A010':return 'legacy_toolbar_tab_focus'
 if field_id in {'AZ1018A023','AZ1018A024'}:return 'legacy_browser_notes'
 if field_id=='AZ1001A010':return 'legacy_table_trace'
 if field_id in {'AZ1333A013','AZ1333A014','AZ1033A012'}:return 'legacy_screen_style'
 return None

def field_overrides(field_id):
 if field_id=='AA9088A009':return {'lookup':None,'enabled':False,'referenceKind':'execution_provenance','help':'Server-authored execution provenance; not a registered Java screen class.'}
 if field_id=='AZ1039A006':return {'lookup':None,'label':'Implementation container','referenceKind':'java_container_implementation','help':'Blank derives the implementation from this container; an alias does not redirect its BDK content.'}
 if field_id=='AZ1036A005':return {'lookup':None,'enabled':False,'compatibilityOnly':True,'referenceKind':'retired_screen_class_target'}
 kind=retired_relationship(field_id)
 return {'lookup':None,'enabled':False,'compatibilityOnly':True,'retiredRelationship':kind,'default':{'expression':'','legacy':'','force':False}} if kind else {}

RELATED_SOURCE_FIELDS={'AZ1333A068','AZ1333A069'}
def related_read_state(key_field,module,table):
 """AZJFRM30 1665 and 8115–8118: use an override only for an active read."""
 if not str(key_field or '').strip():return 'unused_related_read'
 if not str(module or '').strip() or str(table or '').strip()=='0000':return 'default_related_read_source'
 return 'explicit_related_read_source'

def related_read_binding(screen,key_field,module,table):
 state=related_read_state(key_field,module,table)
 return {'field':str(key_field or '').strip(),'sourceTable':str(module).strip()+str(table).strip() if state=='explicit_related_read_source' else screen[:6],'active':state!='unused_related_read','sourceOverrideActive':state=='explicit_related_read_source','state':state}

# User-confirmed legacy object: collects screen input for code, never SQL data.
TRANSIENT_OBJECTS={"MF4999":{"kind":"transient_screen_input","persistence":"none","confirmedBy":"user"}}
def transient_table_reference(target_table,parts):
 return target_table=="AZ1001" and len(parts)==2 and "".join(str(v).strip() for v in parts) in TRANSIENT_OBJECTS

# User-confirmed dead dictionary objects; preserve historical metadata rows.
RETIRED_METADATA_RECORDS={"AZ1002":{"MF4279C000","AZ1311C000"},"AZ1333":{"AZ1311MASTER001000","AZ1311ADMINS001000"}}
RETIRED_TAB_FOCUS_TOOLS={'M14005NDTMAS07','M14005BROWSE07','M14005MASTER07','M14005PAINTS07'}
def retired_metadata_record(source_table,record_key,field_id=None):
 if source_table=='AZ1312' and field_id=='AZ1312A010' and record_key.strip() in RETIRED_TAB_FOCUS_TOOLS:return True
 return record_key.strip() in RETIRED_METADATA_RECORDS.get(source_table,set())
