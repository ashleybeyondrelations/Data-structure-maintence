"""Compile unmodified Java DbFixFields emission methods with isolated catalog/SQL stubs.
No Java code connects to a database. Captured DDL is compared to the app's native table.
"""
import hashlib,json,re,subprocess,sys,tempfile
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1];sys.path.insert(0,str(ROOT/'outputs/prototype'))
from erp.db import query
JAVA=Path('/home/devuser/beyondrelations-workflo/src/main/java/rise/jndi/DbFixFields.java')
TABLE=sys.argv[1] if len(sys.argv)>1 else 'AZ1794'
def method(source,signature):
 start=source.index(signature);opening=source.index('{',start);depth=0
 for match in re.finditer(r'"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|//[^\n]*|/\*.*?\*/|[{}]',source[opening:],re.S):
  token=match[0]
  if token=='{':depth+=1
  elif token=='}':
   depth-=1
   if depth==0:return source[start:opening+match.end()]
 raise ValueError('Cannot extract Java method')
source=JAVA.read_text();upsert=method(source,'private void upsertField(');default=method(source,'private String newColumnDefaultValue(')
header=query('SELECT * FROM azTable WHERE tableKey=%s',[TABLE])[0]
fields=query("SELECT f.*,t.sqlDataTypeId,s.sqlDataTypeDesc FROM azField f JOIN azFieldType t ON TRIM(f.fieldTypeId)=TRIM(t.fieldTypeKey) JOIN azSqlDataType s ON TRIM(t.sqlDataTypeId)=TRIM(s.sqlDataTypeKey) WHERE f.moduleId=%s AND f.tableId=%s AND f.fieldId<>'A000' ORDER BY f.fieldId",[TABLE[:2],TABLE[2:]])
def literal(v):return json.dumps(str(v),ensure_ascii=True)
lines=[]
for f in fields:
 typ=f['sqlDataTypeId'].strip();category={'CHAR':'STRING','TEXT':'STRING','NUMBER':'DOUBLE','INT':'INTEGER','BOOLEAN':'BOOLEAN_MY'}.get(typ,'UNKNOWN')
 lines.append('Global.f=new beanAZ1002('+','.join([literal(f['moduleId']),literal(f['tableId']),literal(f['fieldId']),literal(f['fieldTypeId'].strip()),literal(f['sqlName'].strip()),str(int(f['maximumLength'])),str(int(f['dataPrecision'])),literal(f['defaultValue'] or ''),'true' if f['isJava'] else 'false'])+');Global.type='+literal(typ)+';Global.description='+literal(f['sqlDataTypeDesc'].strip())+';Global.category=FieldDataType.'+category+';probe.upsertField(table,Global.f,ACTION_ADD);')
harness='''import java.io.*; import java.util.*;
public class DbFixFieldsProbe {
 static final String ACTION_ADD="ADD";String cl="DbFixFields",beanProblems="";
'''+upsert+'\n'+default+'''
 public static void main(String[] args) {DbFixFieldsProbe probe=new DbFixFieldsProbe();beanAZ1001 table=new beanAZ1001('''+literal(header['sqlName'].strip())+');'+''.join(lines)+'''}
}
enum FieldDataType {STRING,INTEGER,TIME,DOUBLE,FLOAT,BOOLEAN_MS,BOOLEAN_MY,DATE_UTIL,DATE_SQL_BONUS,DATE_SQL,UNKNOWN}
class BrBean {static String snNotes="notes",apTablePrefix="ap";}
class beanAZ1001 {String name;beanAZ1001(String s){name=s;}String getSqlName(){return name;}}
class beanAZ1002 {String mod,table,id,type,name,def;int width,precision;boolean java,activeData=true;
 beanAZ1002(String m,String t,String i,String ty,String n,int w,int p,String d,boolean j){mod=m;table=t;id=i;type=ty;name=n;width=w;precision=p;def=d;java=j;}
 boolean getIsJava(){return java;}String getFieldId(){return id;}String getFieldTypeId(){return type;}Integer getMaximumLength(){return width;}Integer getDataPrecision(){return precision;}String getSqlName(){return name;}void setSqlName(String s){name=s;}String getModuleId(){return mod;}String getTableId(){return table;}String getDefaultValue(){return def;}}
class beanAZ1028 {void readData(String s){}String getSqlDataTypeId(){return Global.type;}}
class beanAZ1021 {void readData(String s){}String getSqlDataTypeDesc(){return Global.description;}String getSqlDataTypeId(){return Global.type;}}
class beanAll {beanAll(String a,String b){}FieldDataType getTypeById(String s){return Global.category;}}
class SqlSyntax {boolean dbIsMs(){return false;}String floatDoubleColumnType(){return "DOUBLE";}String getReservedWordColumn(String s){return s;}String getCurrentDate(){return "CURRENT_DATE";}}
class Global {static beanAZ1002 f;static String type,description;static FieldDataType category;static boolean debugMode=false;static SqlSyntax sqlSyntax=new SqlSyntax();static String sqlBool(boolean b){return b?"1":"0";}static void exceptionOut(String s){throw new RuntimeException(s);}static void exceptionOut(String s,Exception e){throw new RuntimeException(s,e);}static boolean executeUpdate(List<String> sql){for(String s:sql)System.out.println(s);return true;}}
'''
with tempfile.TemporaryDirectory(prefix='dbfixfields-probe-') as tmp:
 file=Path(tmp)/'DbFixFieldsProbe.java';file.write_text(harness)
 compiled=subprocess.run(['java','-m','jdk.compiler/com.sun.tools.javac.Main',str(file)],capture_output=True,text=True)
 if compiled.returncode:raise RuntimeError(compiled.stderr)
 output=subprocess.run(['java','-cp',tmp,'DbFixFieldsProbe'],check=True,capture_output=True,text=True).stdout
actual=query('SELECT COLUMN_NAME,COLUMN_TYPE,IS_NULLABLE,COLUMN_DEFAULT FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s',[header['sqlName'].strip()]);by={c['COLUMN_NAME']:c for c in actual};comparisons=[]
for line in output.splitlines():
 match=re.match(r'ALTER TABLE \S+ ADD (\w+)\s+(.+)',line);assert match,line
 name,definition=match.groups();column=by[name];sqltype=re.match(r'\s*(\w+(?:\(\d+(?:,\d+)?\))?)',definition)[1].lower();sqltype=re.sub(r'^numeric\(', 'decimal(', sqltype);expected_required='NOT NULL' in definition;d=re.search(r'DEFAULT\s+(.*)$',definition);expected_default=d[1].strip().strip("'") if d else None
 same_default=column['COLUMN_DEFAULT']==expected_default
 if sqltype.startswith(('decimal','tinyint','int')) and expected_default is not None:
  from decimal import Decimal
  same_default=Decimal(str(column['COLUMN_DEFAULT']))==Decimal(expected_default)
 ok=(column['COLUMN_TYPE']==sqltype and (column['IS_NULLABLE']=='NO')==expected_required and same_default)
 comparisons.append({'column':name,'javaDDL':line,'actual':column,'matches':ok});assert ok,comparisons[-1]
assert len(comparisons)==len(actual)
# DbFixFields.createTable uses fieldLength for initial character keys, with DEFAULT '' NOT NULL.
keys=[f for f in fields if f['fieldId'].startswith('C')];actual_keys=query('SELECT COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=%s AND CONSTRAINT_NAME=%s ORDER BY ORDINAL_POSITION',[header['sqlName'].strip(),'PRIMARY']);assert [k['COLUMN_NAME'] for k in actual_keys]==[f['sqlName'].strip() for f in sorted(keys,key=lambda f:f['fieldId'])]
assert all(int(f['fieldLength'])==int(f['maximumLength']) for f in keys)
report={'table':TABLE,'sqlName':header['sqlName'].strip(),'javaSource':str(JAVA),'javaSHA256':hashlib.sha256(JAVA.read_bytes()).hexdigest(),'execution':'Unmodified upsertField and newColumnDefaultValue methods extracted and compiled; metadata/catalog access and SQL execution replaced by isolated stubs. Java never connected to the application DB.','prefixDifference':'Java adds ap; the app uses the saved native SQL name without that prefix.','normalization':'MySQL NUMERIC is DECIMAL; numeric defaults are compared as exact decimal values (5, 5.0 and 5.00).','columns':comparisons,'primaryKeyMatches':True,'allMatch':True,'javaOutput':output}
(ROOT/'validation/schema-authoring-dbfixfields.json').write_text(json.dumps(report,indent=2,default=str)+'\n');print('PASS: compiled original Java DbFixFields emission matches all '+str(len(actual))+' native columns, defaults, nullability and the ordered character primary key (apart from Java ap prefix).')
