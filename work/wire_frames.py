from pathlib import Path
p=Path('outputs/prototype/server.py');s=p.read_text().replace('from erp import auth,navigation as nav','from erp import auth,navigation as nav,frames')
pos=s.index("   if path.path=='/api/lookup':")
s=s[:pos]+'''   if path.path=='/api/frame':
    nav.require_screen(user,arg('screen'));frame=frames.definition(arg('screen'))
    for sid in frame['screens']:nav.require_screen(user,sid)
    return self.reply(frame,etag=frame['cacheToken'])
'''+s[pos:]
pos=s.index("   if path=='/api/layout':")
s=s[:pos]+'''   if path=='/api/frame/evaluate':
    nav.require_screen(user,d['screen']);frame=frames.definition(d['screen'])
    for sid in frame['screens']:nav.require_screen(user,sid)
    return self.reply(frames.run(frame,user,str(d.get('key','')),d.get('values'),d.get('event','open'),d.get('selectedPanel'),d.get('touched'),d.get('recordKeys')))
'''+s[pos:]
s=s.replace("model,_=m.definition(d['screen']);allowed={f['id']:f for f in model['fields']};values=d.get('values',{})", "model,_=m.definition(d['screen'])\n    if d.get('frame'):\n     frame=frames.definition(d['screen'])\n     for sid in frame['screens']:nav.require_screen(user,sid)\n     allowed={f['id']:f for sm in frame['screens'].values() for f in sm['fields']}\n    else:allowed={f['id']:f for f in model['fields']}\n    values=d.get('values',{})")
p.write_text(s)
p=Path('outputs/prototype/erp/navigation.py');s=p.read_text();s=s.replace("  tabs=m.records('AZ1439');changed=True", "  frames={r['key_text']:r for r in m.records('AZ1039')}\n  tabs=m.records('AZ1439');changed=True")
s=s.replace("   changed=False\n   for r in tabs:","   changed=False\n   for key in list(allowed_screens):\n    frame=frames.get(key)\n    header=key[:6]+frame['strings'][15].strip() if frame and frame['strings'][15].strip() else None\n    if header in screens and header not in allowed_screens:allowed_screens.add(header);changed=True\n   for r in tabs:")
p.write_text(s)
p=Path('outputs/prototype/erp/frames.py');s=p.read_text().replace("selected=None,touched=None):","selected=None,touched=None,previous_keys=None):")
s=s.replace("if f['table']==table and fk in submitted and isinstance(submitted[fk],(str,bool,int,float)):","if f['table']==table and fk in submitted and (table==frame['table'] or (previous_keys or {}).get(table)==record_keys[table]) and isinstance(submitted[fk],(str,bool,int,float)):")
p.write_text(s)
