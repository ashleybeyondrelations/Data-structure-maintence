"""Dictionary-driven modern keys; legacy packing is confined to the import adapter."""

def policy(dictionary,key_count=None,related_key_count=None):
 strings,numbers=dictionary['strings'],dictionary['numbers']
 code=strings[2].strip();maximum=int(float(numbers[2] or 0))
 if code=='C5':
  related=''.join(v.strip() for v in strings[17:19]) if len(strings)>18 else ''
  table=dictionary.get('key_text','')[:6]
  owns=not related or related==table or not table
  if key_count is None:key_count=1 if not dictionary.get('key_text') else None
  automatic=owns and key_count==1
  unsigned=automatic or not owns and related_key_count==1
  return {'kind':'integer','sqlType':'BIGINT UNSIGNED' if unsigned else 'BIGINT','autoIncrement':automatic,'keyComponents':key_count,'padding':False,'requiresDataConversion':True,'dictionaryType':code}
 if code=='C0':
  if maximum<=0:raise ValueError('C0 key needs a positive maximum length')
  return {'kind':'string','sqlType':f'VARCHAR({maximum})','maxLength':maximum,'autoIncrement':False,'padding':False,'dictionaryType':code}
 return {'kind':'legacy','dictionaryType':code,'requiresReview':True}

def validate(value,key_policy):
 if key_policy['kind']=='string':
  if not isinstance(value,str) or len(value)>key_policy['maxLength']:raise ValueError('Key exceeds its maximum length')
  return value
 if key_policy['kind']=='integer':
  if isinstance(value,bool) or not isinstance(value,int):raise ValueError('Key must be an integer')
  low,high=(1,18446744073709551615) if key_policy['sqlType']=='BIGINT UNSIGNED' else (-(2**63),2**63-1)
  if not low<=value<=high:raise ValueError('Key is outside its integer range')
  return value
 return value

def legacy_lookup_key(components,values):
 """Read existing packed records only. Modern keys must never call this adapter."""
 if len(components)!=len(values):raise ValueError('Key component count does not match')
 pieces=[]
 for dictionary,value in zip(components,values):
  width=int(float(dictionary['numbers'][4] or 0));text=str(value)
  if not width or len(text)>width:raise ValueError('Legacy key component exceeds its width')
  key_policy=policy(dictionary)
  if key_policy['kind']=='string':validate(text,key_policy)
  # A single C0 value has no positional boundary to pack. Compound legacy
  # records still require their historical boundaries until converted.
  pieces.append(text if len(components)==1 and key_policy['kind']=='string' else text.ljust(width))
 return ''.join(pieces)
