"""Request-scoped default policy; screen metadata takes precedence over dictionary fallbacks."""
import os
from datetime import datetime
from zoneinfo import ZoneInfo,ZoneInfoNotFoundError
from decimal import Decimal,InvalidOperation
from .expressions import default_value,Unsupported,truth
from . import controls

def context(user):
 zone=user.get('timezone') or os.environ.get('ERP_TIMEZONE','America/Chicago')
 try:now=datetime.now(ZoneInfo(zone))
 except ZoneInfoNotFoundError:zone='UTC';now=datetime.now(ZoneInfo(zone))
 return {'now':now,'timezone':zone,'seen':set(),'applied':set()}

def empty(field,value):
 control=field['control']
 if value in [None,'']:return True
 if control in ['INPUTD','INPUTX']:return value in [0,'0',-1,'-1']
 if control=='INPUTN':
  try:return Decimal(str(value))==0
  except InvalidOperation:return False
 if control in ['CHECKB','RADIOB']:return not truth(value)
 return False

def source(plan):return 'AZ1333.A045' if plan.get('expression') else 'AZ1333.A025' if plan.get('legacy') else 'AZ1002.A012'

def value(field,beans,user,clock):
 result=default_value(field['default'],beans,user,clock);ui=field.get('ui') or {}
 if ui.get('kind') in ['date','datetime'] and result not in [None,'']:
  display=controls.date_display(result,ui)
  if display['encoding']=='raw':raise Unsupported('Default date encoding needs an adapter')
  result=display['value']
 if ui:
  try:result=controls.validate(field,result)
  except (ValueError,TypeError) as ex:raise Unsupported('Default does not match the field metadata: '+str(ex)) from ex
 return result
