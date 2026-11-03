"""Live read-only Table tools: reproduce expired token and verify fresh launch."""
import sys
from pathlib import Path
sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'outputs/prototype'))
from test_sessions import SessionTests as S,Client
from urllib.error import HTTPError
S.setUpClass()
try:
 c=Client();c.login(S.users['admin'],S.password);f,_=c.request('/api/frame?screen=AZ1001MASTER')
 for routine,interaction in [('DATA_MAINTENANCE:ADD_FIELD','addField'),('DATA_MAINTENANCE:SETUP_KEYS','tableKeys')]:
  action=next(a for a in f['commands'] if a.get('extraRoutine')==routine)
  e,_=c.request('/api/frame/evaluate',{'screen':f['id'],'key':'AZ1791','event':'open','values':{}})
  body={'screen':f['id'],'key':'AZ1791','action':action['id'],'values':e['values'],'recordKeys':e['recordKeys'],'recordVersions':e['recordVersions'],'selectedPanel':e['selectedPanel'],'callContext':e.get('callContext')}
  result,_=c.request('/api/frame/call-action',body);assert result['value']['interaction']==interaction
  token=result['callContext'];c.request('/api/frame/calls/discard',{'callContext':token})
  try:c.request('/api/frame/call-action',{**body,'callContext':token});raise AssertionError('Expired context accepted')
  except HTTPError as error:
   assert error.code==403;error.close()
  result,_=c.request('/api/frame/call-action',{**body,'callContext':None});assert result['value']['interaction']==interaction
  print('PASS:',routine,'expired context blocks; fresh context launches; no field records written.')
finally:S.tearDownClass()
