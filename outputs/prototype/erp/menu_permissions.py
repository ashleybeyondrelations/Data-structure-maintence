"""Feature visibility state shared by the unified menu generator."""
import hashlib,json
from . import metadata as m
from .auth import allowed

def state(user):
 rows=m.records('MF4500');features={}
 settings=user.get('settingsId','MASTER')
 for owner in dict.fromkeys(['MASTER',settings]):
  for r in rows:
   # MF4500 C000 is the six-character settings key; A002 is the feature ID.
   if r['key_text'][:6].strip()==owner:features[r['strings'][2].strip()]=bool(float(r['numbers'][0] or 0))
 return features,hashlib.sha256(json.dumps([user.get('menuFlags',{}),user.get('menuAccess',False),features],sort_keys=True).encode()).hexdigest()
