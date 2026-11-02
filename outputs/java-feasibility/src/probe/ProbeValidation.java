package probe;
import java.lang.reflect.*;import java.sql.*;import java.math.*;import java.util.*;import javax.swing.*;import java.awt.*;import java.awt.image.BufferedImage;import javax.imageio.ImageIO;import java.io.File;
/** Executes generated code using JDBC proxies; never connects to the application database. */
public final class ProbeValidation {
 static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
 static Object zero(Class<?> t){if(!t.isPrimitive())return null;if(t==boolean.class)return false;if(t==int.class)return 0;if(t==long.class)return 0L;return null;}
 public static void main(String[] args)throws Exception {
  beanAR2011 fresh=new beanAR2011();int getters=0;
  for(Method setter:beanAR2011.class.getDeclaredMethods()){
   if(!setter.getName().startsWith("set")||setter.getParameterCount()!=1)continue;
   Class<?> type=setter.getParameterTypes()[0];Object value=type==String.class?"T":type==Boolean.class?Boolean.TRUE:type==Long.class?7L:type==BigInteger.class?new BigInteger("18446744073709551615"):type==BigDecimal.class?new BigDecimal("123.456789012345678901234567890123"):type==Timestamp.class?Timestamp.valueOf("2026-11-01 12:34:56.123456"):null;
   setter.invoke(fresh,value);Object got=beanAR2011.class.getMethod("get"+setter.getName().substring(3)).invoke(fresh);check(Objects.equals(got,value),setter.getName());getters++;
  }
  java.util.List<String> sql=new ArrayList<>();Map<Integer,Object> bindings=new LinkedHashMap<>();int[] updates={0};boolean[] next={true};
  ResultSet rs=(ResultSet)Proxy.newProxyInstance(ProbeValidation.class.getClassLoader(),new Class[]{ResultSet.class},(p,m,a)->{
   switch(m.getName()){
    case "next":boolean v=next[0];next[0]=false;return v;
    case "getString":return a[0].equals("customerId")?"TEST0001":a[0].equals("customerBilltoId")?"BILL01":null;
    default:return zero(m.getReturnType());
   }
  });
  PreparedStatement statement=(PreparedStatement)Proxy.newProxyInstance(ProbeValidation.class.getClassLoader(),new Class[]{PreparedStatement.class},(p,m,a)->{
   if(m.getName().startsWith("set")){bindings.put((Integer)a[0],a[1]);return null;}
   if(m.getName().equals("executeQuery"))return rs;
   if(m.getName().equals("executeUpdate")){updates[0]++;return 1;}
   return zero(m.getReturnType());
  });
  Connection db=(Connection)Proxy.newProxyInstance(ProbeValidation.class.getClassLoader(),new Class[]{Connection.class},(p,m,a)->{
   if(m.getName().equals("prepareStatement")){sql.add((String)a[0]);bindings.clear();return statement;}return zero(m.getReturnType());
  });
  beanAR2011 row=beanAR2011.read(db,"TEST0001","BILL01");
  check(row.getCustomerId().equals("TEST0001"),"Read composite key");check(row.getIsActive()==null,"SQL NULL boolean");check(row.getMinimumBilling()==null,"SQL NULL decimal");
  check(bindings.equals(Map.of(1,"TEST0001",2,"BILL01")),"Parameterized read keys");
  String input="x' WHERE 1=1 --";row.setCustomerBilltoDesc(input);check(row.update(db)==1,"Dirty update");
  check(sql.get(1).equals("UPDATE `arCustomerBillto` SET `customerBilltoDesc`=? WHERE `customerId`=? AND `customerBilltoId`=?"),"Dirty SQL");check(bindings.get(1).equals(input),"Value bound, never SQL interpolation");check(row.update(db)==0&&updates[0]==1,"No-op update");
  try{row.setCustomerId("CHANGED");throw new AssertionError("Loaded key mutable");}catch(IllegalStateException expected){}
  try{row.set("inventedColumn","bad");throw new AssertionError("Unknown column accepted");}catch(IllegalArgumentException expected){}
  int[] events={0};
  SwingUtilities.invokeAndWait(()->{
   try{
    editAR2011MASTER screen=new editAR2011MASTER(new editAR2011MASTER.Bridge(){public boolean feature(String id){return false;}public void event(String id,String op){events[0]++;}});
    screen.bind("arCustomerBillto",row.snapshot());
    check(screen.tabs.getTabCount()==10,"Tab count");check(screen.tabs.getTitleAt(0).equals("Address"),"Tab order");
    JTextField desc=(JTextField)screen.controls.get("AR2011TABCTL001200");check(desc.getText().equals(input),"Bean-to-screen binding");
    JTextField key=(JTextField)screen.controls.get("AR2011TABCTL001000");check(key.getX()==112&&key.getY()==38,"Exact metadata field position");
    ((JButton)screen.controls.get("AR2011MASTER001700")).doClick();check(events[0]==1,"Explicit Java behavior bridge");
    screen.bind("arCustomerBillto",Map.of("customerId","TEST0001","customerBilltoId","BILL01","customerBilltoDesc","Bill To feasibility preview","addressLine1","123 Example Street","city","Sample City","countryId","USA","countryStateId","WI","postalCode","00000","isActive",true));
    screen.setSize(1301,851);layout(screen);BufferedImage image=new BufferedImage(1301,851,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();screen.paint(g);g.dispose();ImageIO.write(image,"png",new File("outputs/java-feasibility/generated-billto.png"));
    System.out.println("PASS Swing: "+screen.screens.size()+" content panels, "+screen.tabs.getTabCount()+" tabs, "+screen.controls.size()+" controls/actions; bean binding, geometry, action bridge and PNG rendering.");
   }catch(Exception e){throw new RuntimeException(e);}
  });
  System.out.println("PASS bean: "+getters+" typed property round trips, nullable JDBC hydration, parameterized composite-key read and dirty UPDATE, immutable loaded keys, no-op update and SQL injection-value binding.");
 }
 static void layout(Container c){c.doLayout();for(Component child:c.getComponents())if(child instanceof Container)layout((Container)child);}
}
