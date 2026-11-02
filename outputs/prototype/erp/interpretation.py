"""Conservative, reviewable field inference. Never allocate C5 IDs from samples."""
import collections,re
from decimal import Decimal,InvalidOperation
FIELD_FLAG_INDEX=33
TABLE_FLAG_INDEX=62

def interpreted(record,index=FIELD_FLAG_INDEX):
 n=record.get('numbers') or []
 return len(n)>index and str(n[index]).strip() not in ('','0','0.0')

def raw_parts(raw,key):
 """Accept only delimiter records with a matching key and NUL-only end padding."""
 payload=raw.rstrip(b'\0')
 if not payload.endswith(b'\n'):return None
 parts=payload[:-1].split(b'\n')
 if not parts or parts[0].decode('latin1')!=key or any(b'\0' in p for p in parts):return None
 return [p.decode('latin1') for p in parts]

def field_profile(values):
 text=[str('' if v is None else v).strip() for v in values];nonempty=[v for v in text if v]
 numeric=0;scale=0
 for value in nonempty:
  try:
   n=Decimal(value)
   if n.is_finite():numeric+=1;scale=max(scale,max(0,-n.as_tuple().exponent))
  except InvalidOperation:pass
 return {'records':len(text),'nonempty':len(nonempty),'distinctValues':len(set(nonempty)),'maxLength':max(map(len,text),default=0),'numericValues':numeric,'maxScale':scale}

def bean_fields(text):
 result={}
 pattern=r'/\*\*\s*(\w+);\s*len\s+(\d+)\s*\*/[^\n]*\n\s*public\s+([\w.]+)\s+([ANC]\d{3})\s*='
 for name,length,kind,code in re.findall(pattern,text):result[code]={'name':name,'length':int(length),'javaType':kind}
 return result

def label(name):return re.sub(r'(?<=[a-z0-9])(?=[A-Z])',' ',name).replace('_',' ').strip().capitalize()

def field_record(table,code,name,title,width=0,kind='CHAR',key_width=0,hidden=False,flag=True):
 s=['']*63;n=['0']*34;fid=table+code;s[0]=fid;s[1]=title[:90];s[3]=name[:60];s[14]='1';s[15]='MASTER';s[16]=kind;s[29]='CHECKB' if kind=='BOOLEAN' else 'INPUTN' if kind=='NUMBER' else 'INPUTE';s[37]=title[:30];s[43]='PRIMARY_KEY' if code.startswith('C') else '';s[46]=title.upper()[:60];s[47]=title.upper()[:90];s[60]='MASTER';s[62]='INTERPRETED' if flag else 'SYSTEM'
 if code.startswith('C'):s[2]='C0';n[3]='1';n[4]=str(key_width)
 n[2]=str(max(1,width));n[27]='1' if hidden else '0';n[FIELD_FLAG_INDEX]='1' if flag else '0'
 return {'key_text':fid,'strings':s,'numbers':n}

def review(table=None):
 from .db import query
 import json
 if table and not re.fullmatch('[A-Z]{2}[0-9]{4}',table):raise ValueError('Invalid table')
 rows=query('SELECT record_id,table_id,record_kind,is_interpreted,confidence,status,evidence FROM metadata_interpretations'+(' WHERE table_id=%s' if table else " WHERE record_kind='table'")+' ORDER BY record_id',((table,) if table else ()))
 for row in rows:
  row['evidence']=json.loads(row['evidence']) if isinstance(row['evidence'],str) else row['evidence'];row['is_interpreted']=bool(row['is_interpreted'])
 return rows
