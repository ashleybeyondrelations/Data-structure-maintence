"""Portable control semantics derived from the Java generator's existing dictionary."""
import re
from datetime import date,datetime
from decimal import Decimal,InvalidOperation
from .layout import number

def text(record,index):
 values=record.get('strings') or []
 return values[index].strip() if index<len(values) else ''

def definition(raw,dictionary,datatype,radio=None):
 code=text(dictionary,2);control=text(raw,30) or text(dictionary,29) or text(datatype,2) or 'INPUTE'
 kind={'INPUTE':'text','INPUTB':'textarea','JTEXTA':'textarea','INPUTN':'decimal','INPUTD':'date','INPUTX':'date','CHECKB':'boolean','RADIOB':'radio','STATIC':'static','ACTION':'action','LISTBN':'list'}.get(control,'unsupported')
 if kind=='decimal' and (text(dictionary,16) in ['INT','INTEGER','BIGINT','SMALLINT','MEDIUMINT','TINYINT'] or code[:1] in ['U','I','K']):kind='integer'
 if kind=='date' and (code=='J2' or text(dictionary,16)=='DATETIME'):kind='datetime'
 if code=='C5' and kind=='text' and dictionary.get('key_text','')[6:7]=='C':kind='integer'
 mask=text(raw,67) or text(dictionary,35) or text(datatype,21)
 scale=int(number(dictionary,5) or number(datatype,5));match=re.fullmatch(r'f\$?%,?\.(\d+)f',mask)
 if match:scale=int(match[1])
 group=text(dictionary,34)
 result={'control':control,'kind':kind,'dataType':code,'format':mask,'scale':min(30,max(0,scale)),'grouping':',' in mask or ',' in (text(raw,7) or text(dictionary,7)),'currency':'$' if '$' in mask else '', 'unsigned':code.startswith('U'),'maxDigits':int(number(datatype,7) or number(dictionary,2)),'case':'upper' if code=='C1' else 'lower' if code=='C2' else None,'radioGroup':dictionary.get('key_text','')[:6]+':'+group if group else None,'radioDefault':dictionary.get('key_text','')[:6]+text(radio or {},2) if group else None,'rows':max(2,min(30,int(number(raw,29) or 4))),'columns':int(number(raw,28) or number(raw,3) or 40),'storage':'iso' if dictionary.get('native') else 'legacy','provenance':['AZ1333','AZ1002','AZ1028']}
 if code=='C5' and kind=='integer':result['maxDigits']=20
 if kind=='action':result['reason']='This field action requires its Java business routine adapter.'
 if kind=='unsupported':result['reason']='This legacy control type is not supported yet.'
 return result

def date_display(value,spec):
 """Integer PRO/5 JUL day numbers and ISO values only; unknown encodings stay raw."""
 if value in [None,'',0,'0','-1',-1]:return {'value':'','encoding':'empty','raw':value}
 text=str(value).strip();dt=spec['kind']=='datetime'
 try:
  if re.fullmatch(r'\d{4}-\d{2}-\d{2}(?:[ T]\d{2}:\d{2}(?::\d{2}(?:\.\d{1,6})?)?)?',text):
   parsed=datetime.fromisoformat(text);return {'value':parsed.isoformat(timespec='microseconds' if parsed.microsecond else 'seconds') if dt else parsed.date().isoformat(),'encoding':'iso','raw':value}
  day=Decimal(text)
  if day!=day.to_integral_value():raise ValueError('Unverified fractional Julian timestamp')
  iso=date.fromordinal(int(day)-1721425).isoformat()
  return {'value':iso+('T00:00:00' if dt else ''),'encoding':'julian','raw':value}
 except (ValueError,InvalidOperation,OverflowError):return {'value':text,'encoding':'raw','raw':value,'reason':'Unrecognized legacy date encoding; retained without conversion.'}

def validate(field,value):
 """Validate edits, not pre-existing imported values. Do not round or execute masks."""
 spec=field.get('ui') or {};kind=spec.get('kind');label=field.get('label') or field['key']
 if kind in ['static','action','unsupported']:raise ValueError(label+' is not an editable control.')
 if value is None:return value
 if kind in ['boolean','radio']:
  if value not in [True,False,0,1,'0','1','true','false','']:raise ValueError(label+' must be a boolean.')
  return value not in [False,0,'0','false','']
 if value=='':return value
 if kind in ['integer','decimal']:
  s=str(value)
  if isinstance(value,bool) or not re.fullmatch(r'[+-]?\d+(?:\.\d+)?',s):raise ValueError(label+' must be '+('an integer.' if kind=='integer' else 'a decimal number.'))
  n=Decimal(s)
  if kind=='integer' and n!=n.to_integral_value():raise ValueError(label+' must be an integer.')
  if spec.get('unsigned') and n<0:raise ValueError(label+' cannot be negative.')
  places=max(0,-n.as_tuple().exponent)
  if kind=='decimal' and places>spec.get('scale',30):raise ValueError(label+' allows at most '+str(spec['scale'])+' decimal places.')
  digits=len(s.lstrip('+-').split('.')[0].lstrip('0')) or 1
  if spec.get('maxDigits',0)>0 and digits>spec['maxDigits']:raise ValueError(label+' exceeds its maximum length.')
  return s
 if kind in ['date','datetime']:
  if date_display(value,spec)['encoding']=='raw':raise ValueError(label+' has an unsupported date value.')
  return value
 if not isinstance(value,str):raise ValueError(label+' must be text.')
 # Passwords belong to dedicated authentication handling, never whitespace
 # normalization. Authorable text is trimmed before measuring its SQL width.
 if kind!='password' and not field.get('sensitive'):value=value.strip()
 if kind!='textarea' and field.get('maxLength',0)>0 and len(value)>field['maxLength']:raise ValueError(label+' exceeds its maximum length.')
 if spec.get('case')=='upper':return value.upper()
 if spec.get('case')=='lower':return value.lower()
 return value

def validate_changes(fields,values,original):
 for f in fields:
  if f['key'] in values and values[f['key']]!=original.get(f['key']):values[f['key']]=validate(f,values[f['key']])
 return values


def validate_groups(fields,values,changed):
 groups={}
 for f in fields:
  group=f.get('ui',{}).get('radioGroup')
  if group:groups.setdefault(group,{})[f['key']]=f
 for group,members in groups.items():
  if set(members)&set(changed) and sum(values.get(k) in [True,1,'1','true'] for k in members)>1:raise ValueError('Only one option may be selected in radio group '+group)
