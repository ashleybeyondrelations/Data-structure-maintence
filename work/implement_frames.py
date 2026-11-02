from pathlib import Path
p=Path('outputs/prototype/erp/metadata.py');s=p.read_text();needle="  f.update({k:v for k,v in override"
pos=s.index(needle)
s=s[:pos]+'''  f.update({'control':s[30].strip() or ds[29].strip(),'enabled':float(n[52])!=0,'ignored':float(n[55])!=0,'disableLookup':len(n)>67 and float(n[67])!=0,'default':{'expression':s[45].strip(),'legacy':s[25].strip(),'force':float(n[57])!=0},'visibility':{'expression':s[48].strip(),'feature':s[64].strip()},'relatedRead':{'field':s[5].strip(),'sourceTable':s[68].strip()+s[69].strip() if len(s)>69 and s[68].strip() and s[69].strip() not in ['', '0000'] else screen[:6]},'keyParts':[v.strip() for v in ds[20:24] if v.strip()]})
  if f['sensitive']:f['default']={'expression':'','legacy':'','force':False}
'''+s[pos:];p.write_text(s)
