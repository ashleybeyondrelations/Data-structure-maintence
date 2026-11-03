"""Session-bound, server-only pending record changes. Tokens confer no extra access."""
import secrets,time,threading
from contextvars import ContextVar
from contextlib import contextmanager
from .native import Conflict
ACTIVE=ContextVar('backend_execution',default=None)
LOCK=threading.RLock();STATES={}
def owner(user):return user.get('_token_hash') or user.get('_request_scope') or ('internal',user.get('username'))
def acquire(frame,user,body,fresh=False):
 now=time.time();identity=owner(user)
 with LOCK:
  for token,state in list(STATES.items()):
   if state['expires']<=now:STATES.pop(token,None)
  token=body.get('callContext')
  if token and fresh and token in STATES and STATES[token]['owner']==identity and STATES[token].get('seededCreate'):fresh=False
  if token and fresh and token in STATES and STATES[token]['owner']==identity:STATES.pop(token,None)
  if token and not fresh:
   state=STATES.get(token)
   if not state or state['owner']!=identity:raise PermissionError('This call context is unavailable in your session.')
   if (state['screen'],state['key'],state['metadata'])!=(frame['id'],str(body.get('key','')),frame['cacheToken']):raise Conflict('The call context changed. Reopen the record.')
   state['expires']=min(float(user.get('expiresAt',now+3600)),now+3600)
   return token,state
  if sum(s['owner']==identity for s in STATES.values())>=128:raise ValueError('Close unused record editors before opening another.')
  token=secrets.token_urlsafe(32);state={'owner':identity,'screen':frame['id'],'key':str(body.get('key','')),'metadata':frame['cacheToken'],'expires':min(float(user.get('expiresAt',now+3600)),now+3600),'patch':{},'versions':{},'recordKeys':{},'lock':threading.RLock()};STATES[token]=state
  return token,state
def discard(user,token):
 with LOCK:
  state=STATES.get(token)
  if state and state['owner']==owner(user):STATES.pop(token,None)
def discard_session(user):
 with LOCK:
  for token,state in list(STATES.items()):
   if state['owner']==owner(user):STATES.pop(token,None)
@contextmanager
def activate(execution):
 token=ACTIVE.set(execution)
 try:yield
 finally:ACTIVE.reset(token)
