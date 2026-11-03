"""Field dictionary defaults; never writes SQL or renames an existing column."""
import re
import unicodedata

class FieldMetadata:
 @staticmethod
 def validateFieldMeta(azField):
  if not azField.is_new or str(azField.get('sqlName') or '').strip():return
  words=re.findall(r'[A-Za-z0-9]+',unicodedata.normalize('NFKD',str(azField.get('fieldDesc') or '')).encode('ascii','ignore').decode())
  if not words:return
  name=words[0][:1].lower()+words[0][1:]+''.join(w[:1].upper()+w[1:].lower() if w.isupper() else w[:1].upper()+w[1:] for w in words[1:])
  if words[0].isupper():name=words[0].lower()+name[len(words[0]):]
  if name[0].isdigit():name='field'+name
  azField['sqlName']=name[:64]

# Also usable as a module entry point.
validateFieldMeta=FieldMetadata.validateFieldMeta
