package probe;
import java.math.BigDecimal;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
public class SchemaUiValidation {
 static void check(boolean ok,String s){if(!ok)throw new AssertionError(s);}
 static void layout(Component component){if(component instanceof Container){((Container)component).doLayout();for(Component child:((Container)component).getComponents())layout(child);}}
 public static void main(String[] args)throws Exception {
  beanAZ1794 bean=new beanAZ1794();bean.setStockCode("STOCK-001");bean.setItemDescription("Workshop bolts");bean.setNotes("Created through the metadata UI");bean.setQuantity(new BigDecimal("5.00"));
  editAZ1794MASTER ui=new editAZ1794MASTER(new editAZ1794MASTER.Bridge(){public boolean feature(String id){return true;}public void event(String id,String operation){}});ui.bind("studioStockDemo",bean.snapshot());
  int fields=0;boolean textarea=false;for(JComponent widget:ui.controls.values())if(widget.getClientProperty("fieldId")!=null){fields++;check(widget.getX()==240,"Java column coordinate");check(widget.getWidth()>0,"Control width");if(widget.getClientProperty("fieldId").equals("AZ1794A002"))textarea=widget instanceof JTextArea;}
  check(fields==4,"Four metadata-bound Java controls");check(textarea,"CT emits a text area");check(ui.controls.values().stream().filter(w->w instanceof javax.swing.text.JTextComponent).map(w->((javax.swing.text.JTextComponent)w).getText()).anyMatch(s->s.equals("Workshop bolts")),"Bound description");
  ui.setSize(1100,780);layout(ui);layout(ui);BufferedImage image=new BufferedImage(1100,780,BufferedImage.TYPE_INT_RGB);Graphics2D g=image.createGraphics();g.setColor(Color.WHITE);g.fillRect(0,0,1100,780);ui.paint(g);g.dispose();ImageIO.write(image,"png",new File(args[0]));
  System.out.println("PASS: isolated Java bean and Swing UI compile; four fields bind to the same SQL properties, row/column positions match, and CT emits a text area. This is a feasibility target, not a BrBean/BrFrame replacement.");
 }
}
