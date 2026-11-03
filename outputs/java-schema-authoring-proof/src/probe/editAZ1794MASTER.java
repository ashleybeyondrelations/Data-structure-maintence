package probe;
import javax.swing.*;import java.awt.*;import java.util.*;
/** Metadata layout proof. Business behavior, lookups and feature/security decisions require a Bridge. */
public final class editAZ1794MASTER extends JPanel {
 public interface Bridge { boolean feature(String id); void event(String controlId,String operation); }
 private final Bridge bridge;
 public final Map<String,JComponent> controls=new LinkedHashMap<>();
 public final Map<String,JPanel> screens=new LinkedHashMap<>();
 public final JTabbedPane tabs=new JTabbedPane();
 private final Map<String,String> bindings=new LinkedHashMap<>();
 public editAZ1794MASTER(Bridge bridge){
  super(new BorderLayout());this.bridge=java.util.Objects.requireNonNull(bridge);
  setName("AZ1794MASTER");setPreferredSize(new Dimension(1100,780));
  JPanel top=new JPanel(new BorderLayout());
  top.add(new JScrollPane(build_AZ1794MASTER()),BorderLayout.CENTER);
  JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));
  action(actions,"AZ1794MASTER001000","New",true);
  action(actions,"AZ1794MASTER002000","Save",true);
  action(actions,"AZ1794MASTER003000","Abandon changes",true);
  top.add(actions,BorderLayout.SOUTH);add(top,BorderLayout.NORTH);add(tabs,BorderLayout.CENTER);
 }
 private void action(JPanel parent,String id,String label,boolean enabled){JButton b=new JButton(label);b.setName(id);b.setEnabled(enabled);b.addActionListener(e->bridge.event(id,"action"));parent.add(b);controls.put("AZ1339:"+id,b);controls.putIfAbsent(id,b);}
 private JPanel build_AZ1794MASTER(){
  JPanel p=new JPanel(null);p.setName("AZ1794MASTER");screens.put("AZ1794MASTER",p);p.setPreferredSize(new Dimension(802,318));
  Map<String,ButtonGroup> groups=new HashMap<>();
  field(p,groups,"AZ1794MASTER001000","studioStockDemo.stockCode","Stock code","text","","",true,false,false,240,38,96,26,16,38,224,false,13,"Tahoma","AZ1794C000",false);
  field(p,groups,"AZ1794MASTER002000","studioStockDemo.itemDescription","Item description","text","","",true,false,false,240,95,336,26,16,95,224,false,13,"Tahoma","AZ1794A001",false);
  field(p,groups,"AZ1794MASTER003000","studioStockDemo.notes","Notes","textarea","","",true,false,false,240,152,336,76,16,152,224,false,13,"Tahoma","AZ1794A002",false);
  field(p,groups,"AZ1794MASTER004000","studioStockDemo.quantity","Quantity","decimal","","",true,false,false,240,266,128,26,16,266,224,false,13,"Tahoma","AZ1794N001",false);
  return p;
 }
 private void browser(JPanel p,String id,String browser,int x,int y,int w,int h){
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
}
