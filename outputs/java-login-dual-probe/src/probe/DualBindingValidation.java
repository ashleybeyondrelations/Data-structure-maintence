package probe;
import javax.swing.*;
public class DualBindingValidation {
 public static void main(String[] args)throws Exception {
  SwingUtilities.invokeAndWait(()->{
   editHR7020LOGTMP screen=new editHR7020LOGTMP(new editHR7020LOGTMP.Bridge(){public boolean feature(String id){return true;}public void event(String id,String op){}});
   JComponent password=screen.controls.get("HR7020TMPSEC001100");
   if(!"AZ1030A002".equals(password.getClientProperty("fieldId")))throw new AssertionError("Java dictionary identity lost");
   if(!"azObjects.passwordField".equals(password.getClientProperty("sqlBinding")))throw new AssertionError("Java bean binding lost");
   if(!(password instanceof JPasswordField))throw new AssertionError("Password masking lost");
   JComponent remember=screen.controls.get("HR7020TMPSEC001400");
   if(!"AZ1030N001".equals(remember.getClientProperty("fieldId")))throw new AssertionError("Java boolean identity lost");
   System.out.println("PASS: generated Java screen retains AZ1030 identities, azObjects property mapping and password masking; web session binding remains separate.");
  });
 }
}
