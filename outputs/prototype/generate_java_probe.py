"""Exploratory Java target. Metadata is the sole generator input; ERP sources are comparison only.

Outputs isolated proof classes, not BrBean/BrFrame replacements. Does not write app data.
"""
import argparse,json,re,hashlib
from pathlib import Path
from erp import dictionary_schema as dictionary,frames,metadata as m

def literal(x):return json.dumps(x,ensure_ascii=True)
def cap(s):return s[:1].upper()+s[1:]
def java_type(c):
 t=c['sqlType'].lower()
 if t=='tinyint(1)':return 'Boolean'
 if t.startswith(('decimal','numeric')):return 'java.math.BigDecimal'
 if t.startswith('bigint unsigned'):return 'java.math.BigInteger'
 if t.startswith(('bigint','int','smallint','tinyint')):return 'Long'
 if t.startswith(('datetime','timestamp')):return 'java.sql.Timestamp'
 if t=='date':return 'java.sql.Date'
 if t.startswith(('char','varchar','text')):return 'String'
 raise ValueError('No tested Java mapping for '+t)

def bean_source(s):
 cls='bean'+s['table'];cols=s['columns'];keys=[next(c for c in cols if c['code']==k) for k in s['primaryKey']]
 out=['package probe;','/** Generated from native metadata; isolated JDBC feasibility target, not a BrBean replacement. */',f'public final class {cls} {{',f' public static final String SQL_TABLE={literal(s["sqlName"])};', ' private final java.util.Map<String,Object> values=new java.util.LinkedHashMap<>();',' private final java.util.Set<String> dirty=new java.util.LinkedHashSet<>();',' private boolean loaded;']
 for c in cols:
  n=c['name'];t=java_type(c)
  out += [f' /** {c["field"]}: {c["sqlType"]}; nullable={str(c["nullable"]).lower()}. */',f' public {t} get{cap(n)}() {{ return ({t})values.get({literal(n)}); }}',f' public void set{cap(n)}({t} value) {{ set({literal(n)},value); }}']
 out+=[' public Object get(String column){return values.get(column);}',' public java.util.Map<String,Object> snapshot(){return java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(values));}',' public void set(String column,Object value){','  switch(column){']
 for c in cols:
  n=c['name'];t=java_type(c);check=f'if(value!=null && !(value instanceof {t}))throw new IllegalArgumentException("Wrong Java type for {n}");'
  if c in keys:check+='if(loaded && !java.util.Objects.equals(values.get(column),value))throw new IllegalStateException("Loaded keys are immutable");'
  if not c['nullable']:check+='if(value==null)throw new IllegalArgumentException("Required column");'
  if c['sqlType'].startswith('varchar'):check+=f'if(value!=null && ((String)value).length()>{int(re.search(r"\d+",c["sqlType"])[0])})throw new IllegalArgumentException("Text exceeds SQL length");'
  out += [f'   case {literal(n)}: {check} break;']
 out+=['   default:throw new IllegalArgumentException("Unknown SQL column: "+column);','  }','  values.put(column,value);dirty.add(column);',' }',f' public static {cls} from(java.sql.ResultSet rs)throws java.sql.SQLException {{',f'  {cls} bean=new {cls}();']
 for c in cols:
  n=literal(c['name']);t=java_type(c)
  expr={'String':f'rs.getString({n})','Boolean':f'(rs.getObject({n})==null?null:rs.getBoolean({n}))','Long':f'(rs.getObject({n})==null?null:rs.getLong({n}))','java.math.BigInteger':f'(rs.getString({n})==null?null:new java.math.BigInteger(rs.getString({n})))','java.math.BigDecimal':f'rs.getBigDecimal({n})','java.sql.Timestamp':f'rs.getTimestamp({n})','java.sql.Date':f'rs.getDate({n})'}[t]
  out += [f'  bean.values.put({n},{expr});']
 where=' AND '.join('`'+c['name']+'`=?' for c in keys)
 select='SELECT '+','.join('`'+c['name']+'`' for c in cols)+' FROM `'+s['sqlName']+'` WHERE '+where
 args=', '.join('String '+c['name'] for c in keys)
 out += ['  bean.loaded=true;return bean;',' }',f' public static {cls} read(java.sql.Connection db,{args})throws java.sql.SQLException {{',f'  try(java.sql.PreparedStatement p=db.prepareStatement({literal(select)})){{']
 for i,c in enumerate(keys,1):out += [f'   p.setString({i},{c["name"]});']
 out+=['   try(java.sql.ResultSet rs=p.executeQuery()){return rs.next()?from(rs):null;}','  }',' }',' /** Caller owns transaction, authorization and domain validation. No INSERT/DELETE in this probe. */',' public int update(java.sql.Connection db)throws java.sql.SQLException {','  if(!loaded)throw new IllegalStateException("Read an existing row before updating");','  if(db.getAutoCommit())throw new IllegalStateException("Caller must begin a transaction before UPDATE");','  if(dirty.isEmpty())return 0;','  java.util.List<String> changed=new java.util.ArrayList<>(dirty);','  String sets=String.join(",",changed.stream().map(n->"`"+n+"`=?").toArray(String[]::new));',f'  try(java.sql.PreparedStatement p=db.prepareStatement("UPDATE `{s["sqlName"]}` SET "+sets+{literal(" WHERE "+where)})){{','   int i=1;for(String n:changed)p.setObject(i++,values.get(n));']
 for c in keys:out += [f'   if(values.get({literal(c["name"])})==null || values.get({literal(c["name"])}).toString().trim().isEmpty())throw new IllegalStateException("Incomplete logical key");',f'   p.setObject(i++,values.get({literal(c["name"])}));']
 out+=['   int count=p.executeUpdate();if(count!=1)throw new java.sql.SQLException("Expected one updated row; caller must roll back transaction");','   dirty.clear();return count;','  }',' }','}']
 return '\n'.join(out)+'\n'

def screen_source(f,schemas,raw):
 cls='edit'+f['id'];out=['package probe;','import javax.swing.*;import java.awt.*;import java.util.*;','/** Metadata layout proof. Business behavior, lookups and feature/security decisions require a Bridge. */',f'public final class {cls} extends JPanel {{',' public interface Bridge { boolean feature(String id); void event(String controlId,String operation); }',' private final Bridge bridge;',' public final Map<String,JComponent> controls=new LinkedHashMap<>();',' public final Map<String,JPanel> screens=new LinkedHashMap<>();',' public final JTabbedPane tabs=new JTabbedPane();',' private final Map<String,String> bindings=new LinkedHashMap<>();',f' public {cls}(Bridge bridge){{','  super(new BorderLayout());this.bridge=java.util.Objects.requireNonNull(bridge);',f'  setName({literal(f["id"])});setPreferredSize(new Dimension({int(f["desktopLayout"]["preferredWidth"])},{int(f["desktopLayout"]["preferredHeight"])}));','  JPanel top=new JPanel(new BorderLayout());']
 if f['header']:out += [f'  top.add(new JScrollPane(build_{f["header"]}()),BorderLayout.CENTER);']
 out+=['  JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));']
 for r in raw['AZ1339']:
  s=r['strings'];n=r['numbers'];label=s[2].strip().replace('&','')
  if not label:continue
  out += [f'  action(actions,{literal(r["key_text"])},{literal(label)},{str(not(bool(float(n[11] or 0)) or bool(float(n[44] or 0)))).lower()});']
 out+=['  top.add(actions,BorderLayout.SOUTH);add(top,BorderLayout.NORTH);add(tabs,BorderLayout.CENTER);']
 for p in f['panels']:out += [f'  if({literal(p["feature"])}.isEmpty()||bridge.feature({literal(p["feature"])}))tabs.addTab({literal(p["label"])},new JScrollPane(build_{p["screen"]}()));']
 out+=[' }',' private void action(JPanel parent,String id,String label,boolean enabled){JButton b=new JButton(label);b.setName(id);b.setEnabled(enabled);b.addActionListener(e->bridge.event(id,"action"));parent.add(b);controls.put("AZ1339:"+id,b);controls.putIfAbsent(id,b);}']
 for sid,screen in f['screens'].items():
  layout=screen['layout'];out += [f' private JPanel build_{sid}(){{',f'  JPanel p=new JPanel(null);p.setName({literal(sid)});screens.put({literal(sid)},p);p.setPreferredSize(new Dimension({int(layout["width"])},{int(layout["height"])}));','  Map<String,ButtonGroup> groups=new HashMap<>();']
  # Absolute metadata bounds intentionally keep exact field offsets; pane hierarchy is recorded in manifest.
  for panel in layout['panels']:
   if panel['hidden']:continue
   out += [f'  panel(p,{literal(panel["id"])},{literal(panel["title"])},{int(panel.get("javaX",panel["x"]))},{int(panel.get("javaY",panel["y"]))},{int(panel["width"])},{int(panel["height"])});']
  for field in screen['fields']:
   if field['ignored']:continue
   identity=field.get('dictionaryField') or field['key'];java_table=identity[:6] if not identity.startswith('@') else field['table']
   schema=schemas.get(java_table);column=next((c['name'] for c in schema['columns'] if c['field']==identity),field['name']) if schema else field['name'];sql=schema['sqlName'] if schema else java_table
   out += [f'  field(p,groups,{literal(field["id"])},{literal(sql+"."+column)},{literal(field["label"])},{literal(field["ui"]["kind"])},{literal(field["ui"].get("radioGroup") or "")},{literal(field["visibility"]["feature"])},{str(field["enabled"]).lower()},{str(field["placement"]["data"]["hidden"]).lower()},{str(field["placement"]["label"]["hidden"]).lower()},{int(field["placement"]["data"].get("javaX",field["placement"]["data"]["x"]))},{int(field["placement"]["data"].get("javaY",field["placement"]["data"]["y"]))},{max(24,int(field["displayLength"]*8))},{max(26,int(field["ui"].get("rows",4)*19)) if field["ui"]["kind"]=="textarea" else 26},{int(field["placement"]["label"].get("javaX",field["placement"]["label"]["x"]))},{int(field["placement"]["label"].get("javaY",field["placement"]["label"]["y"]))},{max(24,int(field["placement"]["label"]["length"]*8))},{str(bool(field.get("lookup")) and not field.get("disableLookup")).lower()},{int(field["placement"]["data"]["fontSize"])},{literal(field["placement"]["data"]["fontFace"])},{literal(identity)},{str(bool(field.get('sensitive'))).lower()});']
  for browser in screen.get('embeddedBrowsers',[]):
   g=browser['geometry'];out += [f'  browser(p,{literal(browser["id"])},{literal(browser["browser"])},{int(g.get("javaX",g["x"]))},{int(g.get("javaY",g["y"]))},{int(g["width"])},{int(g["height"])});']
  out += ['  return p;',' }']
 out += [''' private void browser(JPanel p,String id,String browser,int x,int y,int w,int h){
  JPanel holder=new JPanel(new BorderLayout());holder.setName(id);holder.add(new JLabel("Data supplied by Java bridge: "+browser),BorderLayout.NORTH);holder.add(new JScrollPane(new JTable()),BorderLayout.CENTER);JButton open=new JButton("Open related browser");open.addActionListener(e->bridge.event(id,"browser"));holder.add(open,BorderLayout.SOUTH);holder.setBounds(x,y,w,h);p.add(holder);p.setComponentZOrder(holder,0);controls.put("AZ1633:"+id,holder);controls.putIfAbsent(id,holder);
 }
 private void panel(JPanel p,String id,String title,int x,int y,int w,int h){
  JPanel outline=new JPanel();outline.setName(id);outline.setOpaque(false);outline.setBorder(title.startsWith("Back Panel")||title.startsWith("Front Panel")?BorderFactory.createLineBorder(new Color(210,220,225)):BorderFactory.createTitledBorder(title));outline.setBounds(x,y,w,h);p.add(outline);
 }
 private void field(JPanel p,Map<String,ButtonGroup> groups,String id,String binding,String label,String kind,String group,String feature,boolean enabled,boolean hidden,boolean labelHidden,int x,int y,int w,int h,int lx,int ly,int lw,boolean lookup,int fontSize,String face,String fieldKey,boolean sensitive){
  JComponent c;
  switch(kind){
   case "boolean": c=new JCheckBox();break;
   case "radio": c=new JRadioButton();groups.computeIfAbsent(group,k->new ButtonGroup()).add((JRadioButton)c);break;
   case "list": JComboBox<String> combo=new JComboBox<>();combo.setEditable(true);c=combo;break;
   case "textarea": c=new JTextArea();break;
   case "static": c=new JLabel(label);break;
   default:c=sensitive?new JPasswordField():new JTextField();
  }
  c.setName(id);c.putClientProperty("sqlBinding",binding);c.putClientProperty("fieldId",fieldKey);c.setFont(new Font(face,Font.PLAIN,fontSize));c.setBounds(x,y,w,h);c.setEnabled(enabled);c.setVisible(!hidden&&(feature.isEmpty()||bridge.feature(feature)));controls.put(id,c);bindings.put(id,binding);p.add(c);p.setComponentZOrder(c,0);
  if(!labelHidden&&!kind.equals("static")){JLabel l=new JLabel(label);l.setLabelFor(c);l.setBounds(lx,ly,lw,26);l.setVisible(c.isVisible());p.add(l);p.setComponentZOrder(l,0);}
  c.addFocusListener(new java.awt.event.FocusAdapter(){public void focusLost(java.awt.event.FocusEvent e){bridge.event(id,"focusLost");}});
  if(lookup){JButton b=new JButton("…");b.setBounds(x+w+2,y,26,26);b.setEnabled(enabled);b.setVisible(c.isVisible());b.addActionListener(e->bridge.event(id,"lookup"));p.add(b);p.setComponentZOrder(b,0);}
 }
 /** The caller supplies related SQL objects; no joins, defaults or Java hooks execute implicitly. */
 public void bind(String sqlName,Map<String,Object> row){
  for(Map.Entry<String,String> b:bindings.entrySet()){
   if(!b.getValue().startsWith(sqlName+"."))continue;Object v=row.get(b.getValue().substring(sqlName.length()+1));JComponent c=controls.get(b.getKey());
   if(c instanceof javax.swing.text.JTextComponent)((javax.swing.text.JTextComponent)c).setText(v==null?"":v.toString());
   else if(c instanceof AbstractButton)((AbstractButton)c).setSelected(Boolean.TRUE.equals(v));
   else if(c instanceof JComboBox)((JComboBox<?>)c).setSelectedItem(v==null?"":v.toString());
  }
 }
}''']
 return '\n'.join(out)+'\n'

def run(table,frame,outdir):
 before=m.epoch();s=dictionary.definition(table);f=frames.definition(frame)
 tables={(field.get('dictionaryField') or field['key'])[:6] if not (field.get('dictionaryField') or field['key']).startswith('@') else field['table'] for screen in f['screens'].values() for field in screen['fields']};schemas={t:dictionary.definition(t) for t in sorted(tables)};schemas={t:d for t,d in schemas.items() if d}
 raw={t:m.records(t,prefix=frame) for t in ['AZ1039','AZ1439','AZ1339']}
 raw['content']={sid:{t:m.records(t,prefix=sid) for t in ['AZ1333','AZ1633']} for sid in f['screens']}
 if before!=m.epoch():raise ValueError('Metadata changed during Java export; retry.')
 output=Path(outdir);sources=output/'src/probe';sources.mkdir(parents=True,exist_ok=True)
 (sources/('bean'+table+'.java')).write_text(bean_source(s));(sources/('edit'+frame+'.java')).write_text(screen_source(f,schemas,raw))
 manifest={'schema':s,'frame':f,'relatedSchemas':schemas,'raw':raw,'metadataEpoch':before,'limitations':['Isolated package probe; does not extend legacy BrBean/BrFrame or replace their public ABI.','No Java business/default/focus/validation code is executed or translated; raw hook references are preserved here for adapters.','Uses legacy row/column and Java offsets; independent web absolute positions are excluded.','Absolute Swing field bounds; GroupLayout pane sizing/pinning and full description styling are not reproduced.','Lists/embedded browsers require bridge population; related beans must be supplied by caller.','JDBC read/dirty-column UPDATE only; no inserts, deletes, technical identity synthesis, authorization or transaction manager.']}
 (output/'metadata.json').write_text(json.dumps(manifest,indent=2,default=str)+'\n')
 print('Generated',sources,'from metadata epoch',before)
if __name__=='__main__':
 p=argparse.ArgumentParser();p.add_argument('--table',default='AR2011');p.add_argument('--frame',default='AR2011MASTER');p.add_argument('--output',default='outputs/java-feasibility');a=p.parse_args();run(a.table,a.frame,a.output)
