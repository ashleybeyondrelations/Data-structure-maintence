"""Presentation-only adapters for app-owned SQL frames and the public login frame."""
import json
from pathlib import Path
from . import metadata as m
from .layout import field,number
BINDINGS=json.loads(Path(__file__).with_suffix('.json').read_text())

def surfaces():
 frames={r['key_text']:r for r in m.records('AZ1039',keys=[v['frame'] for v in BINDINGS.values()])}
 buttons={r['key_text']:r for r in m.records('AZ1339') if r['key_text'][:12] in frames}
 return {dom:{'frame':spec['frame'],'panel':spec['frame'],'title':frames[spec['frame']]['strings'][1].strip(),'buttons':{target:{'id':key,'label':buttons[key]['strings'][2].strip() or buttons[key]['strings'][1].strip(),'hidden':bool(number(buttons[key],44) or number(buttons[key],11))} for target,key in spec['buttons'].items() if key in buttons}} for dom,spec in BINDINGS.items() if spec['frame'] in frames}

def login(mode='desktop',frame=None):
 from .login_actions import definition,renderer_definition
 spec=definition(mode,frame);return {**spec,'rendererDefinition':renderer_definition(spec)}
