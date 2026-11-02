"""Import static Java menu declarations into editable runtime menu data."""
import hashlib,json,re
from pathlib import Path
from erp.db import ROOT,connect
CLASSES={'Menu':('Classic administration','N017',None),'Cloud1':('Cloud menu',None,None),'Workflow3':('Workflow',None,None),'AdministrationMenu':('Administration','N017',None),'WoMenu':('Work in progress','N005',None),'AccountingMenu':('Accounting','N030',None),'ProductionMenu':('Production','N033',None),'PaintMenu':('Paint shop','N038','MENU PAINT SHOP'),'PlanningMenu':('Planning',None,None),'InventoryMenu':('Inventory',None,None),'BillingMenu':('Billing','N043',None),'ReportMenu':('Reports',None,'MENU REPORTS'),'WorxMenu':('Worx',None,'MENU WORX'),'AutoplanMenu':('Autoplan',None,None),'SpoolInventoryMenu':('Spool inventory',None,None)}
TYPES={'CLOUD_MAIN_MENU':'Cloud1','ADMINISTRATION':'AdministrationMenu','ADMINISTRATION_VERSION_3':'AdministrationMenu','WORK_IN_PROGRESS':'WoMenu','ACCOUNTING':'AccountingMenu','PRODUCTION':'ProductionMenu','PAINT':'PaintMenu','PLANNING':'PlanningMenu','INVENTORY':'InventoryMenu','BILLING':'BillingMenu','REPORT':'ReportMenu','WORX':'WorxMenu','FLOW_VERSION_3':'Workflow3','INITIAL':'Workflow3','MAIN_MENU_CLOUD_AUTOPLAN':'AutoplanMenu'}
# Preserve strings while removing comments; no Java is executed.
def clean(text):return re.sub(r'"(?:\\.|[^"\\])*"|//[^\n]*|/\*[\s\S]*?\*/',lambda x:x[0] if x[0].startswith('"') else ' ',text)
def extract(text,name):
 code=clean(text);labels={m[1]:(m[2],m.start()) for m in re.finditer(r'(\w+)\.setText\(\s*"([^"\n]*)"\s*\)',code)};entries=[]
 for match in re.finditer(r'private void (\w+)ActionPerformed\([^)]*\)\s*\{',code):
  button=match[1]
  if button not in labels or button.startswith('jm'):continue
  pos=match.end();depth=1;i=pos;quoted=False;escaped=False
  while i<len(code) and depth:
   c=code[i]
   if quoted:
    if escaped:escaped=False
    elif c=='\\':escaped=True
    elif c=='"':quoted=False
   elif c=='"':quoted=True
   elif c=='{':depth+=1
   elif c=='}':depth-=1
   i+=1
  body=code[pos:i-1].strip();target=None;kind='unavailable';reason='This Java action requires a business-logic adapter.'
  browser=re.fullmatch(r'INTERPRET\.menuBrowser\(\s*"([A-Z0-9_-]+)"\s*\)\s*;',body)
  menu=re.fullmatch(r'Global\.mainWindow\.setMenuVisibility\(\s*MenuType\.(\w+)\s*\)\s*;',body)
  if browser:kind='browser';target=browser[1];reason=None
  elif menu and menu[1] in TYPES:kind='menu';target='JAVA:'+TYPES[menu[1]];reason=None
  feature=re.search(re.escape(button)+r'\.setVisible\(\s*SCREEN_CODE\.showComponentWhen\s*\(\s*"([^"]+)"',code)
  permission=re.search(re.escape(button)+r'\.setEnabled\(\s*Global\.hrPerson\.get(\w+)\(\)\s*\)',code)
  gate=None
  if permission:
   bean=(ROOT.parents[1]/'work/java-menus/beanHR7020.java').read_text();getter=re.search(r'get'+permission[1]+r'\(\)[^{]*\{[^}]*return (N\d+)',bean);gate=getter[1] if getter else 'UNRESOLVED'
  if re.search(re.escape(button)+r'\.set(?:Visible|Enabled)\(\s*false\s*\)',code):gate='DISABLED'
  for guard in re.findall(re.escape(button)+r'\.set(?:Visible|Enabled)\(([^;]+)\);',code):
   guard=guard.strip()
   if guard in ['true','false'] or re.fullmatch(r'SCREEN_CODE\.showComponentWhen\s*\(\s*"[^"]+"\s*\)',guard) or re.fullmatch(r'Global\.hrPerson\.get\w+\(\)',guard):continue
   gate='UNRESOLVED'
  entries.append({'id':'JAVA:'+name+':'+button,'menu':'JAVA:'+name,'title':labels[button][0].strip(),'kind':kind,'target':target,'feature':feature[1] if feature else None,'permission':gate,'reason':reason,'order':labels[button][1],'sourceClass':name,'sourceLine':text[:text.index('private void '+button+'ActionPerformed')].count('\n')+1,'sourceSha':hashlib.sha256(text.encode()).hexdigest()})
 return sorted(entries,key=lambda x:x['order'])
def run():
 # Java extraction feeds the same native menu generator; there is no staging table.
 from generate_menus import run as generate
 return generate()
if __name__=='__main__':run()
