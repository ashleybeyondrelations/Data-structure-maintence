"""Explicit AZ1036 menu entry points; never execute arbitrary registered code."""
from . import metadata as m
from .studio_actions import MODULE
CALLERS={
 'WEB:BRIDGE:OPEN':{'method':'bridgeOpen','operation':'bridge','title':'Bridge'},
 'WEB:MENU:EDIT':{'method':'menuEdit','operation':'menu-edit','title':'Menu page designer'},
 'WEB:SCREEN:CATALOG':{'method':'screenCatalog','operation':'screen-catalog','title':'Screen designer'},
 'WEB:LAYOUT:CATALOG':{'method':'tableLayoutCatalog','operation':'table-layout','title':'Browser & lookup designer'},
}
def resolve(key,user):
 if not isinstance(key,str):raise ValueError('Choose a registered menu caller class.')
 spec=CALLERS.get(key)
 if not user.get('studio'):raise PermissionError('Application studio access is required.')
 if not spec:raise ValueError('This menu class has no supported caller adapter.')
 row=next((r for r in m.records('AZ1036',keys=[key.ljust(60)]) if r['key_text'].strip()==key),None)
 if not row:raise ValueError('The menu caller class is missing from AZ1036.')
 if row['strings'][15].strip()!=MODULE or row['strings'][16].strip()!=spec['method']:raise ValueError('The menu caller class/method does not match its adapter.')
 return {'kind':'caller','classId':key,'classModule':MODULE,'classMethod':spec['method'],'studioOperation':spec['operation'],'destinationTitle':spec['title']}
def library():
 classes={r['key_text'].strip():r for r in m.records('AZ1036',keys=[key.ljust(60) for key in CALLERS])}
 return [{'id':key,'title':spec['title']} for key,spec in CALLERS.items() if key in classes and classes[key]['strings'][15].strip()==MODULE and classes[key]['strings'][16].strip()==spec['method']]
