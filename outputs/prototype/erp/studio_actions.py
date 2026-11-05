"""Bounded web editor adapters registered in AZ1036 and invoked by AZ1312 tools."""
from functools import lru_cache
from . import metadata as m

MODULE='web.studio_actions'
ACTIONS={
 'WEB:SCREEN:EDIT':{'method':'screenEdit','operation':'screen-edit','tables':{'AZ1039'}},
 'WEB:SCREEN:NEW':{'method':'screenNew','operation':'screen-new','tables':{'AZ1039'}},
 'WEB:SCREEN:PANEL':{'method':'screenPanel','operation':'screen-panel','tables':{'AZ1039'}},
 'WEB:BROWSER:LAYOUT':{'method':'browserLayout','operation':'browser-layout','tables':{'AZ1018'}},
 'WEB:LOOKUP:LAYOUT':{'method':'lookupLayout','operation':'lookup-layout','tables':{'AZ1003','AZ1303'}},
 'WEB:MENU:EDIT':{'method':'menuEdit','operation':'menu-edit','tables':{'AZ1790'}},
}

@lru_cache(maxsize=3)
def registry(version):
 return {r['key_text'].strip():r for r in m.records('AZ1036',keys=[key.ljust(60) for key in ACTIONS])}

def action(browser,tool,user,classes=None):
 from .definition_cache import revision
 revision('AZ1036')
 key=tool['strings'][9].strip()
 if key not in ACTIONS:return None
 expected=ACTIONS[key];classes=registry(m.epoch()) if classes is None else classes;record=classes.get(key);reason=None
 if not user.get('studio'):reason='Application studio access is required.'
 elif browser[:6] not in expected['tables']:reason='This editor action is linked to the wrong catalog.'
 elif not record:reason='This editor code is not registered in AZ1036.'
 elif record['strings'][15].strip()!=MODULE or record['strings'][16].strip()!=expected['method']:reason='The registered editor class/method has no supported web adapter.'
 elif float(tool['numbers'][3] or 0):reason='This editor does not have a view-only adapter.'
 elif expected['operation']=='screen-new' and (not float(tool['numbers'][8] or 0) or not float(tool['numbers'][10] or 0)):reason='New container requires blank-record creation; copying is not supported.'
 elif expected['operation'] not in {'screen-new','menu-edit'} and (float(tool['numbers'][8] or 0) or float(tool['numbers'][9] or 0)):reason='This editor requires a selected catalog record.'
 return {'kind':'studio','classId':key,'classModule':MODULE,'classMethod':expected['method'],'studioOperation':expected['operation'],'screen':None,'containerKey':None,'tab':None,'reason':reason,'source':'AZ1036 / AZ1312'}
