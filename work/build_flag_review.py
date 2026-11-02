import json,sys
from pathlib import Path
sys.path.insert(0,'outputs/prototype')
from erp.migration_policy import retired_relationship,LEGACY_TABLES
rows=json.load(open('work/remaining-flags.json'));report=json.load(open('outputs/c5-migration-report.json'))
reasons={
'AZ1036':'Java class frame launch uses module/table/frame (AZJCALLS 1265,2005-2025; browserAll 5310+); missing targets cannot be inferred safely.',
'M24005':'Active Asset process-group lookup (editM24005MASTER 5067-5068; handcode/view/m2/Asset 204-217). Imported M24022 has no rows; restore parent data.',
'MF4470':'Active generated inspection process/group lookups (editMF4470MASTER 916-927,1170+); M24020/M24022 imports are empty.',
'M24016':'Model group remains a live generated field; missing M24022 group definitions require restored data.',
'MF4609':'WO_UTILS 11163 uses shiftId; imported AA9022 defines 01/02/03/20/21/22, not referenced 04/05/06.',
'AZ1009':'Program registration still exists; only editor consumers found for module/table association. Insufficient evidence to suppress or infer replacement tables; retain for review.',
'AZ1307':'All flagged submenu records have blank program, and table routes use AZIN0000; both are active branches. Targets are missing.',
'AZ1312':'Toolbar buttons are selected by Java behavior and use numeric tool IDs (browserAll 3391-3416). No safe rule established for malformed tab targets or blank tool ID; retain instead of rewriting.',
'AZ1002':'Field dictionary relationship remains active; missing AZ1011/MF4079 definitions cannot be inferred.',
'AZ1333':'Field-level lookup binding remains active in AZJFRM30; distinct from retired screen-wide extra-record loader.',
'AZ1318':'browserAll.getJoin 4784+ conditions joins on fieldForKey and reads key module/table metadata. Missing target or inactive-row status requires record-level repair; retain conservatively.',
'AZ1633':'Embedded panel target remains active (AZJFRM2C 6720); missing MF4351 cannot be reconstructed.',
'AZ1005':'Empty filter parent key is malformed metadata; no verified generator rule permits deleting or assigning it.',
'MF4060':'Contact JOH010/000100 is absent from AR2014; selecting another contact would alter business meaning.',
'MF4066':'Charge references use zero work-order parent and missing item/stop. No verified Java condition permits clearing these relationships; retain for business review.',
'AZ1007':'Menu page AZ36 refers to absent parent AZ35; no unambiguous replacement parent.'}
for row in rows:
 field=row['field_id'];kind=retired_relationship(field);table=field[:6]
 row['resolution']='retired_compatibility_metadata' if kind or table in LEGACY_TABLES else 'retained_unresolved'
 row['review']=('Java replacements: browserAll notesEditor owning table (4736), Global AA9088 trace (2183+), JFRM coordinate/container placement (AZJFRM2C 8000-8375), beanAll.findLinks AZ1002 dictionary (1006-1081). Raw values retained.' if kind or table in LEGACY_TABLES else reasons[table])
result={'originalActiveIssues':sum(x['count'] for x in rows),'remainingActiveIssues':report['unresolvedReferences'],'retiredIssueRows':sum(x['count'] for x in rows if x['resolution'].startswith('retired')),'groups':rows,'remainingDefinitionIssues':[dict(x,resolution='retained_unresolved',review='Incomplete declared target key: no safe full-key transform established; do not infer parent/module segments or add an invalid FK.') for x in report['definitionIssues']], 'retiredDefinitionIssues':['AZ1333A013','AZ1333A014'],'nextBusinessDataIssue':{'field':'M24005A010','count':173,'example':{'asset':'W260.26','legacyProcessGroup':'00001012'},'target':'M24022','condition':'Imported Process Group table is empty; Java actively uses this relationship. Requires parent-data restoration or explicit remapping.'}}
Path('outputs/remaining-flag-review.json').write_text(json.dumps(result,indent=2))
print(result['remainingActiveIssues'],result['retiredIssueRows'])
