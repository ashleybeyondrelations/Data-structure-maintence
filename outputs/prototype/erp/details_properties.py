"""Logical Details property groups and generator-backed authoring help."""
import csv
import json
from functools import lru_cache
from pathlib import Path
FIELD_GROUPS=[('WBIND','Binding'),('WPLACE','Position & size'),('WLABEL','Labels & appearance'),('WBEHAV','Behavior & Java')]
OBJECT_GROUPS=[('WOBIND','Object binding'),('WOPOS','Position & appearance')]
@lru_cache(maxsize=1)
def usage():
 return json.loads(Path(__file__).with_name('details_usage.json').read_text())
def used(table,code):
 return code in usage().get(table,{})
def group(table,code):
 result=legacy_group(table,code)
 return {'WSTYLE':'WLABEL','WHOOK':'WBEHAV','WOSTYL':'WOPOS'}.get(result,result)

def legacy_group(table,code):
 i=int(code[1:])
 if table=='AZ1633':
  if code in ['A003','A004','A005','A006','A007','A008'] or code.startswith('N') and i in [4,6,7,8,9,10,15,16,17,18,19,20]:return 'WOSTYL'
  if code.startswith('N') and i in [0,1,2,3,11,12,13,14,90,91,96]:return 'WOPOS'
  return 'WOBIND'
 if code in ['A013','A014'] or code.startswith('N') and i in [1,2,3,19,20,21,22,23,28,29,40,41,42,43,61,90,91,96]:return 'WPLACE'
 if code in ['A008','A010','A011'] or code.startswith('A') and (50<=i<=53 or 60<=i<=63) or code.startswith('N') and (4<=i<=17 or 30<=i<=37 or i in [63,92,93,94,95]):return 'WLABEL'
 if code in ['A007','A009','A055','A056','A057','A058','A067','A070'] or code.startswith('N') and i in [24,25,26,27,39,44,45,46,66,69,72,73]:return 'WSTYLE'
 if code in ['A001','A002','A003','A004','A005','A012','A016','A017','A030','A039','A040','A041','A042','A049','A068','A069'] or code.startswith('N') and i in [0,38,53,62,67,71]:return 'WBIND'
 if code.startswith('A') and i in [15,18,19,20,21,22,28,29,31,32,34,36,37,38,43,44,45,46,47,48,54,59,64,65,66]:return 'WHOOK'
 return 'WBEHAV'
def enabled(table,code):
 return code not in ['N090','N091','N092','N093','N094','N095','N096'] and not(table=='AZ1333' and code in ['N012','N013','N022','N023','N032','N033'])
def evidence():
 path=Path(__file__).resolve().parents[3]/'outputs/java-frame-generator-inputs.csv'
 if not path.exists():return {}
 with path.open() as stream:return {r['field']:r['evidence'].split('; ')[:2] for r in csv.DictReader(stream)}
def help_content(table,column,refs=None):
 code=column['code'];name=column['name'];label=column['label'];i=int(code[1:])
 common={
 'AZ1333A001':'Describes this screen-field instance. Used as a label fallback when the Label override is blank.',
 'AZ1333A002':'Module of the dictionary field bound to this control. Combine with Table ID2 and Field ID2 to identify an AZ1002 field.',
 'AZ1333A003':'Table of the dictionary field bound to this control. Related-table fields need a verified key/read chain.',
 'AZ1333A004':'Dictionary field code bound to this screen control. Its dictionary supplies type, length, key and related-record semantics.',
 'AZ1333A005':'Field providing the key for the related-record read. Key Field Module and Table can select another loaded source bean.',
 'AZ1333A008':'Text displayed beside the input. This is independent of the descriptive name of the screen-field record.',
 'AZ1333A013':'Vertical panel containing this field. Choose a panel in the same content screen.',
 'AZ1333A014':'Horizontal panel containing this field. Choose a panel in the same content screen.',
 'AZ1333A025':'Literal default used when no Java default expression overrides it. Overwrite Data controls forced assignment.',
 'AZ1333A030':'Control type emitted for this field, such as text, numeric, date, checkbox, list or multiline input.',
 'AZ1333A040':'Explicit related lookup module; with Table ID3 overrides the dictionary relation target.',
 'AZ1333A041':'Explicit related lookup table. The runtime validates the complete related key before reading a description.',
 'AZ1333A042':'Lookup definition for the related table. Supplies lookup columns and query scope.',
 'AZ1333A031':'App focus-gained call expression, for example call("CLASS_ID", azField). Arguments name loaded SQL objects, properties or literal values. Existing Java parameters are retained until a separate conversion.',
 'AZ1333A032':'App focus-lost call expression, for example call("VALIDATE_FIELD_META", azField). Current-record changes wait for Save; related-record changes are written before return.',
 'AZ1333A043':'Java focus-gained class hook. Stored for Java emission; arbitrary Java is not executed by the web renderer.',
 'AZ1333A044':'Focus-lost class reference. Web calls use its registered backend path and method, passing the SQL objects in After Parameters. Missing backend methods are ignored.',
 'AZ1333A045':'Portable default expression, including call("CLASS_ID", azField). Scalar results supply the field value; returned object changes are retained until Save. Missing backend methods leave the default unchanged. Java conversion is deferred.',
 'AZ1333A046':'Method invoked by the Java before/focus-gained hook. Requires a supported adapter for web behavior.',
 'AZ1333A047':'Method override for the Java after/focus-lost hook. Web dispatch uses Backend method on the referenced class record.',
 'AZ1333A048':'Expression controlling visibility. The web runtime evaluates supported expressions and reports unsupported behavior.',
 'AZ1333A064':'Feature condition controlling visibility in generated Java. Web feature behavior needs an explicit supported adapter.',
 'AZ1333A068':'Module supplying the related-read key field. Blank falls back to this content screen’s module.',
 'AZ1333A069':'Table supplying the related-read key field. The source record must already be loaded; no arbitrary global read is inferred.',
 'AZ1333A090':'Plain-text help shown when hovering or focusing this field on a rendered screen, when Field help is enabled. HTML is displayed as text.',
 'AZ1333N001':'Java input column on the 8-pixel grid. Editing it sets web absolute X to column × 8 and clears the input X tweak.',
 'AZ1333N002':'Java input row on the 19-pixel grid. Editing it sets web absolute Y to row × 19 and clears the input Y tweak.',
 'AZ1333N003':'Displayed input length used to size the control; independent of the dictionary’s database maximum length.',
 'AZ1333N004':'Description column on the 8-pixel grid. Used independently when the label/description is unpinned.',
 'AZ1333N005':'Description row on the 19-pixel grid. A zero legacy row/column can suppress generated description output.',
 'AZ1333N007':'Label column on the 8-pixel grid. Pinned labels follow the input instead of using independent placement.',
 'AZ1333N008':'Label row on the 19-pixel grid. Editing a grid coordinate recalculates its corresponding web pixel coordinate.',
 'AZ1333N019':'Older Column property, retained for compatibility. It is not the current input placement column; use Data Column.',
 'AZ1333N028':'Legacy DataW sizing metadata. Current web input width comes from Data Length and control geometry.',
 'AZ1333N029':'Multiline input height in rows. The shared renderer expands the containing panel to fit multiline controls.',
 'AZ1333N052':'Enables user editing of this control. Security, tab rights, sensitive-field rules and missing related records may still disable it.',
 'AZ1333N055':'Omits this control from the generated/rendered screen while retaining its metadata record.',
 'AZ1333N057':'Forces the configured default to overwrite an existing value when the default rules apply.',
 'AZ1333N061':'Unpins label and description from the input so each can use independent coordinates and be dragged separately.',
 'AZ1333N062':'Cancels the dictionary-driven related read in the web binding. No description is loaded through that relation.',
 'AZ1333N066':'Masks the input as a password/sensitive control. The renderer and writer also enforce sensitive-field handling.',
 'AZ1333N067':'Disables the related lookup button while preserving the control’s value binding.',
 'AZ1333N069':'Decimal precision override used in generated numeric formatting; database scale remains dictionary metadata.',
 'AZ1633A001':'Describes this screen-object record. Used as a title fallback where no explicit title is supplied.',
 'AZ1633A010':'Module of the child lookup table, combined with Table ID2 and Lookup ID2.',
 'AZ1633A011':'Child lookup table. The browser must have a complete, verified relation to the current parent record.',
 'AZ1633A012':'Lookup definition for the child list; supplies its query/index and visible columns.',
 'AZ1633A013':'Default command metadata for the child lookup. Unsupported legacy commands require an adapter.',
 'AZ1633A014':'Editor screen suffix for the child table. The web runtime resolves it with the lookup module/table and checks authorization.',
 'AZ1633N000':'Java object start column. A Details edit sets web X to column × 8; GUI movement stores the nearest integer Java column.',
 'AZ1633N002':'Java object start row. A Details edit sets web Y to row × 19; GUI movement stores the nearest integer Java row.',
 'AZ1633N001':'Object width in 8-pixel columns. Used for panel and related-list geometry.',
 'AZ1633N003':'Object height in 19-pixel rows. Multiline content can expand the rendered panel.',
 'AZ1633N005':'Declares a child scroll/lookup object rather than a simple decorative panel.',
 'AZ1633N011':'Older object X property, retained for compatibility. Current placement uses Start Column and web absolute X.',
 'AZ1633N012':'Older object Y property, retained for compatibility. Current placement uses Start Row and web absolute Y.',
 'AZ1633N015':'Declares a vertical panel used to group child controls.',
 'AZ1633N016':'Declares a horizontal panel used to group child controls.',
 'AZ1633N020':'Hides this screen object without deleting its metadata.',
 }
 result=common.get(table+code)
 if not result and table=='AZ1333' and name.startswith(('labelFont','dataFont','descFont')):
  part='description' if name.startswith('desc') else 'label' if name.startswith('label') else 'input';attribute='face' if name.endswith('face') else 'style' if name.endswith('type') else 'color'
  result='Font '+attribute+' for the '+part+'. The generator and web renderer resolve its font/color catalog independently of row/column placement.'
 if not result and code.startswith('N') and i in [90,91,92,93,94,95,96]:
  result='Web-only absolute positioning metadata. '+('Enables independent web pixel coordinates; existing Java coordinates remain unchanged.' if i==96 else 'Stored as a whole pixel. Edited by the GUI view; Java continues to use row/column and its existing tweaks.')+' Read-only here to keep the edit direction unambiguous.'
 if not result and table=='AZ1333' and code in ['N012','N013','N022','N023','N032','N033']:
  result='Legacy Java pixel tweak added after grid placement. Preserved for Java compatibility; current authoring keeps edited-axis tweaks at zero. Read-only in Details.'
 if not result and table=='AZ1333' and code in ['N017','N027','N037']:
  result='Font size for the '+{'N017':'label','N027':'input','N037':'description'}[code]+'. Affects text/control sizing, not the fixed Java 8 × 19 coordinate grid.'
 if not result and code in ['A086','A087','A088','N085','N086','N087','N088'] and table=='AZ1333' or not result and table=='AZ1633' and code in ['A022','A023','A024','N021','N022','N023','N024']:
  result='Legacy site, selection or revision metadata ('+label+'). Retained with the screen definition; it is not a placement coordinate.'
 if not result:
  section=dict(FIELD_GROUPS+OBJECT_GROUPS)[group(table,code)]
  result=label+' is a '+section.lower()+' property in the shared screen metadata. '
  result+=('It is consumed by the checked Java frame generators; web behavior beyond the supported renderer/runtime subset needs an adapter.' if (refs or {}).get(table+code) else 'No direct use was found in the checked Java frame-generator inventory; it remains available for legacy compatibility.')
 proof=(refs or {}).get(table+code,[])
 if proof:result+=' Generator reference: '+proof[0].replace('references/bdk-generators/','')+'.'
 return result
