package probe;
import javax.swing.*;import java.awt.*;import java.util.*;
/** Metadata layout proof. Business behavior, lookups and feature/security decisions require a Bridge. */
public final class editAR2011MASTER extends JPanel {
 public interface Bridge { boolean feature(String id); void event(String controlId,String operation); }
 private final Bridge bridge;
 public final Map<String,JComponent> controls=new LinkedHashMap<>();
 public final Map<String,JPanel> screens=new LinkedHashMap<>();
 public final JTabbedPane tabs=new JTabbedPane();
 private final Map<String,String> bindings=new LinkedHashMap<>();
 public editAR2011MASTER(Bridge bridge){
  super(new BorderLayout());this.bridge=java.util.Objects.requireNonNull(bridge);
  setName("AR2011MASTER");setPreferredSize(new Dimension(1301,851));
  JPanel top=new JPanel(new BorderLayout());
  top.add(new JScrollPane(build_AR2011TABCTL()),BorderLayout.CENTER);
  JPanel actions=new JPanel(new FlowLayout(FlowLayout.LEFT));
  action(actions,"AR2011MASTER001100","<<",true);
  action(actions,"AR2011MASTER001200","<",true);
  action(actions,"AR2011MASTER001300",">",true);
  action(actions,"AR2011MASTER001400",">>",true);
  action(actions,"AR2011MASTER001600","Add",true);
  action(actions,"AR2011MASTER001700","Save",true);
  action(actions,"AR2011MASTER001800","Notes",true);
  action(actions,"AR2011MASTER001900","Trace",true);
  action(actions,"AR2011MASTER002100","File",true);
  action(actions,"AR2011MASTER002200","Print",true);
  action(actions,"AR2011MASTER002300","Print Preview",true);
  action(actions,"AR2011MASTER002400","Browse  Ctl+Shift+B",true);
  action(actions,"AR2011MASTER002500","Debug",true);
  action(actions,"AR2011MASTER002600","Exit",true);
  action(actions,"AR2011MASTER002700","Edit",true);
  action(actions,"AR2011MASTER002800","New Record",true);
  action(actions,"AR2011MASTER002900","Save Record",true);
  action(actions,"AR2011MASTER003000","Abandon Changes",true);
  action(actions,"AR2011MASTER003100","Record",true);
  action(actions,"AR2011MASTER003200","First",true);
  action(actions,"AR2011MASTER003300","Previous",true);
  action(actions,"AR2011MASTER003400","Next",true);
  action(actions,"AR2011MASTER003500","Last",true);
  action(actions,"AR2011MASTER003600","Find Links",true);
  action(actions,"AR2011MASTER003700","Help",true);
  action(actions,"AR2011MASTER003800","Module",true);
  action(actions,"AR2011MASTER003900","Program",true);
  action(actions,"AR2011MASTER004000","Field",true);
  action(actions,"AR2011MASTER004100","Help Topics",true);
  action(actions,"AR2011MASTER004200","About",true);
  action(actions,"AR2011MASTER004300","Edit Messages",true);
  top.add(actions,BorderLayout.SOUTH);add(top,BorderLayout.NORTH);add(tabs,BorderLayout.CENTER);
  if("".isEmpty()||bridge.feature(""))tabs.addTab("Address",new JScrollPane(build_AR2011TAB001()));
  if("".isEmpty()||bridge.feature(""))tabs.addTab("Details",new JScrollPane(build_AR2011TAB002()));
  if("".isEmpty()||bridge.feature(""))tabs.addTab("Billing",new JScrollPane(build_AR2011TAB005()));
  if("".isEmpty()||bridge.feature(""))tabs.addTab("Credit",new JScrollPane(build_AR2011TAB006()));
  if("".isEmpty()||bridge.feature(""))tabs.addTab("Quality",new JScrollPane(build_AR2011TAB003()));
  if("".isEmpty()||bridge.feature(""))tabs.addTab("Quality",new JScrollPane(build_AR2011TAB009()));
  if("".isEmpty()||bridge.feature(""))tabs.addTab("Charge Limit",new JScrollPane(build_AR2411TABMEN()));
  if("".isEmpty()||bridge.feature(""))tabs.addTab("Price Increase",new JScrollPane(build_AR2011TAB010()));
  if("".isEmpty()||bridge.feature(""))tabs.addTab("SurCharges",new JScrollPane(build_AR2311TABMEN()));
  if("".isEmpty()||bridge.feature(""))tabs.addTab("Comment",new JScrollPane(build_AR2011TAB050()));
 }
 private void action(JPanel parent,String id,String label,boolean enabled){JButton b=new JButton(label);b.setName(id);b.setEnabled(enabled);b.addActionListener(e->bridge.event(id,"action"));parent.add(b);controls.put(id,b);}
 private JPanel build_AR2011TABCTL(){
  JPanel p=new JPanel(null);p.setName("AR2011TABCTL");screens.put("AR2011TABCTL",p);p.setPreferredSize(new Dimension(1266,149));
  Map<String,ButtonGroup> groups=new HashMap<>();
  panel(p,"AR2011TABCTL005001","Back Panel 1",8,19,1184,114);
  panel(p,"AR2011TABCTL006001","Front Panel 1",16,19,1168,114);
  field(p,groups,"AR2011TABCTL001000","arCustomerBillto.customerId","Customer","text","","",true,false,false,112,38,64,26,32,38,64,true,13,"Tahoma","AR2011C000",false);
  field(p,groups,"AR2011TABCTL001500","arCustomerBillto.defaultLocation","Location","text","","",false,false,false,752,38,48,26,672,38,64,true,13,"Tahoma","AR2011A044",false);
  field(p,groups,"AR2011TABCTL001600","arCustomerBillto.isSurchargeSet","Surcharges Set","boolean","","",false,false,false,960,38,24,26,832,38,112,false,14,"Tahoma","AR2011N126",false);
  field(p,groups,"AR2011TABCTL001100","arCustomerBillto.customerBilltoId","BillTo","text","","",true,false,false,128,57,48,26,64,57,48,true,13,"Tahoma","AR2011C001",false);
  field(p,groups,"AR2011TABCTL001200","arCustomerBillto.customerBilltoDesc","Desc","text","AR2011:IDENTITY","",true,false,true,232,57,240,26,0,0,32,false,13,"Tahoma","AR2011A001",false);
  field(p,groups,"AR2011TABCTL001700","arCustomerBillto.companyPhone1","Phone","text","AR2011:ADDRESS","",true,false,false,752,57,112,26,696,57,40,false,13,"Tahoma","AR2011A014",false);
  field(p,groups,"AR2011TABCTL001300","arCustomerBillto.nickname","Nickname","text","","NICKNAME",true,false,false,232,76,160,26,120,76,64,false,13,"Tahoma","AR2011A002",false);
  field(p,groups,"AR2011TABCTL001800","arCustomerBillto.companyFax","Fax","text","","",true,false,false,752,76,112,26,712,76,24,false,13,"Tahoma","AR2011A016",false);
  field(p,groups,"AR2011TABCTL001400","arCustomer.customerTypeId","Type","text","","",true,false,false,232,95,96,26,184,95,32,true,13,"Tahoma","AR2010A032",false);
  field(p,groups,"AR2011TABCTL001900","arCustomerBillto.contactName","QB Contact","text","","",true,false,false,752,95,200,26,656,95,80,false,13,"Tahoma","AR2011A023",false);
  return p;
 }
 private JPanel build_AR2011TAB001(){
  JPanel p=new JPanel(null);p.setName("AR2011TAB001");screens.put("AR2011TAB001",p);p.setPreferredSize(new Dimension(1208,548));
  Map<String,ButtonGroup> groups=new HashMap<>();
  panel(p,"AR2011TAB001005001","Back Panel 1",8,19,1184,285);
  panel(p,"AR2011TAB001005002","Back Panel 2",8,304,1184,228);
  panel(p,"AR2011TAB001006001","Front Panel 1",16,19,1168,285);
  panel(p,"AR2011TAB001006002","Front Panel 2",16,304,1168,228);
  field(p,groups,"AR2011TAB001001000","arCustomerBillto.countryId","Country","list","AR2011:ADDRESS","",true,false,false,128,38,24,26,56,38,56,true,13,"Tahoma","AR2011A008",false);
  field(p,groups,"AR2011TAB001001100","arCustomerBillto.addressLine1","Address","text","AR2011:ADDRESS","",true,false,false,128,57,240,26,56,57,56,false,13,"Tahoma","AR2011A003",false);
  field(p,groups,"AR2011TAB001002200","arCustomerBillto.isActive","Active","radio","AR2011:ACTIVE","",true,false,false,720,57,24,26,656,57,48,false,13,"Tahoma","AR2011N077",false);
  field(p,groups,"AR2011TAB001001200","arCustomerBillto.addressLine2","Address","text","AR2011:ADDRESS","",true,false,false,128,76,240,26,56,76,56,false,13,"Tahoma","AR2011A004",false);
  field(p,groups,"AR2011TAB001002300","arCustomerBillto.isInActive","InActive","radio","AR2011:ACTIVE","",true,false,false,720,76,24,26,640,76,64,false,13,"Tahoma","AR2011N078",false);
  field(p,groups,"AR2011TAB001001300","arCustomerBillto.addressLine3","Address","text","AR2011:ADDRESS","",true,false,false,128,95,240,26,56,95,56,false,13,"Tahoma","AR2011A005",false);
  field(p,groups,"AR2011TAB001002400","arCustomerBillto.isVoid","Void","radio","AR2011:ACTIVE","",true,false,false,720,95,24,26,672,95,32,false,13,"Tahoma","AR2011N079",false);
  field(p,groups,"AR2011TAB001001400","arCustomerBillto.city","City","text","AR2011:ADDRESS","",true,false,false,128,114,240,26,80,114,32,false,13,"Tahoma","AR2011A007",false);
  field(p,groups,"AR2011TAB001001500","arCustomerBillto.countryStateId","State","list","AR2011:ADDRESS","",true,false,false,128,133,24,26,72,133,40,true,13,"Tahoma","AR2011A009",false);
  field(p,groups,"AR2011TAB001001600","arCustomerBillto.postalCode","Zip","text","AR2011:ADDRESS","",true,false,false,272,133,96,26,232,133,24,false,13,"Tahoma","AR2011A011",false);
  field(p,groups,"AR2011TAB001001700","arCustomerBillto.cityStateAndZip","City State and Zip","text","","",false,false,false,192,171,320,26,32,171,144,false,13,"Tahoma","AR2011A010",false);
  field(p,groups,"AR2011TAB001001800","arCustomerBillto.manager","Manager","text","","",true,false,false,128,209,48,26,56,209,56,true,13,"Tahoma","AR2011A035",false);
  field(p,groups,"AR2011TAB001001900","arCustomerBillto.attention","Attention","text","","",true,false,false,128,228,48,26,40,228,72,true,13,"Tahoma","AR2011A020",false);
  field(p,groups,"AR2011TAB001002000","arCustomerBillto.contact","Contact","text","","",true,false,false,128,247,48,26,56,247,56,true,13,"Tahoma","AR2011A021",false);
  field(p,groups,"AR2011TAB001002100","arCustomerBillto.salesGroup","Sales Group","text","","",true,false,false,128,266,48,26,24,266,88,true,13,"Tahoma","AR2011A049",false);
  field(p,groups,"AR2011TAB001002500","arCustomerBillto.invoiceEmail","Invoice Email","text","","",true,false,false,192,323,400,26,72,323,104,false,13,"Tahoma","AR2011A028",false);
  field(p,groups,"AR2011TAB001002600","arCustomerBillto.certificationEmail","Certification Email","text","","",true,false,false,192,342,400,26,24,342,152,false,13,"Tahoma","AR2011A027",false);
  field(p,groups,"AR2011TAB001002700","arCustomerBillto.statementEmail","Statement Email","text","","",true,false,false,192,361,400,26,56,361,120,false,13,"Tahoma","AR2011A029",false);
  field(p,groups,"AR2011TAB001002800","arCustomerBillto.packageTypeId","Package Type","text","","",true,false,false,192,399,96,26,80,399,96,true,13,"Tahoma","AR2011A048",false);
  field(p,groups,"AR2011TAB001002900","arCustomerBillto.packagingTypeId","Packaging Type","text","","",true,false,false,192,418,160,26,64,418,112,false,13,"Tahoma","AR2011A031",false);
  field(p,groups,"AR2011TAB001003000","arCustomerBillto.unitOfPrice","Unit of Price","text","","",true,false,false,128,456,48,26,8,456,104,true,13,"Tahoma","AR2011A032",false);
  field(p,groups,"AR2011TAB001003100","arCustomerBillto.priceListId","Price List","text","","",true,false,false,128,475,48,26,32,475,80,true,13,"Tahoma","AR2011A060",false);
  field(p,groups,"AR2011TAB001003200","arCustomerBillto.arTermsId","ARTerms","text","","",true,false,false,128,494,48,26,56,494,56,true,13,"Tahoma","AR2011A045",false);
  return p;
 }
 private JPanel build_AR2011TAB002(){
  JPanel p=new JPanel(null);p.setName("AR2011TAB002");screens.put("AR2011TAB002",p);p.setPreferredSize(new Dimension(1208,567));
  Map<String,ButtonGroup> groups=new HashMap<>();
  panel(p,"AR2011TAB002005001","Back Panel 1",8,0,1184,551);
  panel(p,"AR2011TAB002006001","Front Panel 1",16,0,1168,551);
  field(p,groups,"AR2011TAB002002200","azNoFile_variables.universalLabel","Days","static","","",false,true,false,0,19,24,26,296,399,32,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB002002400","azNoFile_variables.universalLabel","Days","static","","",false,true,false,0,19,24,26,296,437,32,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB002002700","azNoFile_variables.universalLabel","Disable Duplicate P.O. Warning","static","","",false,true,false,0,19,24,26,296,513,240,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB002001000","arCustomerBillto.customerSince","Customer Since","date","AR2011:HISTORY","",true,false,false,200,19,56,26,72,19,112,false,14,"Tahoma","AR2011N000",false);
  field(p,groups,"AR2011TAB002001100","arCustomerBillto.customerLevelId","Level","text","","",true,false,false,240,57,48,26,184,57,40,true,14,"Tahoma","AR2011A055",false);
  field(p,groups,"AR2011TAB002001200","arCustomerBillto.customerGroupId","Group","text","","",true,false,false,240,95,160,26,184,95,40,true,14,"Tahoma","AR2011A054",false);
  field(p,groups,"AR2011TAB002001300","arCustomerBillto.customerClassId","Class","text","","",true,false,false,240,133,48,26,184,133,40,true,14,"Tahoma","AR2011A056",false);
  field(p,groups,"AR2011TAB002001400","arCustomerBillto.salesTerritoryId","Territory","text","","",true,false,false,240,171,48,26,152,171,72,true,14,"Tahoma","AR2011A061",false);
  field(p,groups,"AR2011TAB002001500","arCustomerBillto.salesTax","Sales Tax","text","","",true,false,false,240,209,48,26,152,209,72,true,14,"Tahoma","AR2011A062",false);
  field(p,groups,"AR2011TAB002001600","arCustomerBillto.taxExemptId","Tax Exempt ID","text","","",true,false,false,240,247,96,26,120,247,104,false,14,"Tahoma","AR2011A063",false);
  field(p,groups,"AR2011TAB002001700","arCustomerBillto.qtyDiscrepancyAllowance","Qty Discrepancy Allowance","decimal","","",true,false,false,240,285,56,26,24,285,200,false,14,"Tahoma","AR2011N216",false);
  field(p,groups,"AR2011TAB002001800","arCustomerBillto.statementDays","Statement Days","integer","","",true,false,false,240,323,24,26,112,323,112,false,14,"Tahoma","AR2011N160",false);
  field(p,groups,"AR2011TAB002001900","arCustomerBillto.isPoRequired","PO Required","boolean","","",true,false,false,240,361,24,26,136,361,88,false,14,"Tahoma","AR2011N135",false);
  field(p,groups,"AR2011TAB002002000","arCustomerBillto.blanketPo","Blanket PO","text","","",true,false,false,440,361,160,26,344,361,80,false,14,"Tahoma","AR2011A058",false);
  field(p,groups,"AR2011TAB002002100","arCustomerBillto.quotesGoodForDays","Quotes are Good for","integer","","",true,false,false,240,399,24,26,72,399,152,false,14,"Tahoma","AR2011N054",false);
  field(p,groups,"AR2011TAB002002800","arCustomerBillto.isQuoteShowsNonSurchargeSubtotal","Quote report needs process subtotal","boolean","","",true,false,false,680,399,24,26,384,399,280,false,14,"Tahoma","AR2011N114",false);
  field(p,groups,"AR2011TAB002002300","arCustomerBillto.quoteFollowUpDays","Follow-Up Quotes in","integer","","",true,false,false,240,437,24,26,72,437,152,false,14,"Tahoma","AR2011N110",false);
  field(p,groups,"AR2011TAB002002500","arCustomerBillto.retentionYears","Retention Years","integer","","",true,false,false,240,475,24,26,104,475,120,false,14,"Tahoma","AR2011N055",false);
  field(p,groups,"AR2011TAB002002600","arCustomerBillto.isIgnoreDuplicatePos","Ignore Duplicate POs","boolean","","",true,false,false,240,513,24,26,64,513,160,false,14,"Tahoma","AR2011N194",false);
  return p;
 }
 private JPanel build_AR2011TAB005(){
  JPanel p=new JPanel(null);p.setName("AR2011TAB005");screens.put("AR2011TAB005",p);p.setPreferredSize(new Dimension(1208,586));
  Map<String,ButtonGroup> groups=new HashMap<>();
  panel(p,"AR2011TAB005005001","Back Panel 1",8,0,1184,570);
  panel(p,"AR2011TAB005006001","Front Panel 1",16,0,1168,570);
  field(p,groups,"AR2011TAB005001100","azNoFile_variables.universalLabel","Implement 'WASTE1' Environmental Surcharge","static","","",false,true,false,0,19,24,26,320,38,336,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB005001700","azNoFile_variables.universalLabel","Ignore Minimums for Pricing","static","","",false,true,false,0,19,24,26,320,190,216,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB005001000","arCustomerBillto.isWasteTreatment","Environmental","boolean","","",true,false,false,240,38,24,26,120,38,104,false,14,"Tahoma","AR2011N177",false);
  field(p,groups,"AR2011TAB005001200","arCustomerBillto.isEnergyCharge","Energy Surcharge","boolean","","",true,false,false,240,76,24,26,96,76,128,false,14,"Tahoma","AR2011N176",false);
  field(p,groups,"AR2011TAB005001300","arCustomerBillto.isPriceReview","Price Review","boolean","","",true,false,false,240,114,24,26,128,114,96,false,14,"Tahoma","AR2011N071",false);
  field(p,groups,"AR2011TAB005001400","arCustomerBillto.isOePriceCheck","OE Price Check","boolean","","",true,false,false,240,152,24,26,112,152,112,false,14,"Tahoma","AR2011N223",false);
  field(p,groups,"AR2011TAB005001500","arCustomerBillto.priceVarianceAllowance","Variance Allowed","decimal","","",true,false,false,400,152,56,26,256,152,128,false,14,"Tahoma","AR2011N173",false);
  field(p,groups,"AR2011TAB005001600","arCustomerBillto.isIgnoreMinimumsByDefault","Ignore Minimums","boolean","","",true,false,false,240,190,24,26,104,190,120,false,14,"Tahoma","AR2011N106",false);
  field(p,groups,"AR2011TAB005001800","arCustomerBillto.customerInvoiceMinimum","Invoice Minimum","decimal","","",true,false,false,240,228,64,26,104,228,120,false,14,"Tahoma","AR2011N105",false);
  field(p,groups,"AR2011TAB005001900","arCustomerBillto.isNoPriceOk","No Price OK","boolean","","",true,false,false,240,266,24,26,136,266,88,false,14,"Tahoma","AR2011N127",false);
  field(p,groups,"AR2011TAB005002000","arCustomerBillto.isBillPartialShipments","Bill Partial Shipments","boolean","","",true,false,false,240,304,24,26,48,304,176,false,14,"Tahoma","AR2011N191",false);
  field(p,groups,"AR2011TAB005002100","arCustomerBillto.isBillMultipleCerts","Bill Multiple Certs","boolean","","",true,false,false,240,342,24,26,72,342,152,false,14,"Tahoma","AR2011N192",false);
  field(p,groups,"AR2011TAB005002200","arCustomerBillto.isPrintPriceOnPS","Print Price on P S.","boolean","","",true,false,false,240,380,24,26,72,380,152,false,14,"Tahoma","AR2011N057",false);
  field(p,groups,"AR2011TAB005002300","arCustomerBillto.isEmailInvoices","Email Invoices","boolean","","",true,false,false,240,418,24,26,112,418,112,false,14,"Tahoma","AR2011N218",false);
  field(p,groups,"AR2011TAB005002400","arCustomerBillto.isOneInvoicePerEmail","One Invoice Per Email","boolean","","",true,false,false,480,418,24,26,296,418,168,false,14,"Tahoma","AR2011N190",false);
  field(p,groups,"AR2011TAB005002500","arCustomerBillto.isPrintBarcodeOnInvoice","Print BarCode on Invoice","boolean","","",true,false,false,720,418,24,26,512,418,192,false,14,"Tahoma","AR2011N112",false);
  field(p,groups,"AR2011TAB005002600","arCustomerBillto.isSendPriceConfirmation","Uses price confirmation","boolean","","",true,false,false,240,456,24,26,40,456,184,false,14,"Tahoma","AR2011N098",false);
  field(p,groups,"AR2011TAB005002700","arCustomerBillto.isGroupedInvoice","Grouped Invoice","boolean","","",true,false,false,240,494,24,26,104,494,120,false,14,"Tahoma","AR2011N118",false);
  field(p,groups,"AR2011TAB005002800","arCustomerBillto.isBatchInvoice","Batch Invoice","boolean","","",true,false,false,480,494,24,26,360,494,104,false,14,"Tahoma","AR2011N120",false);
  field(p,groups,"AR2011TAB005002900","arCustomerBillto.isShowExpediteOnInvoice","Show Expedite on Invoice","boolean","","",true,false,false,720,494,24,26,512,494,192,false,14,"Tahoma","AR2011N193",false);
  field(p,groups,"AR2011TAB005003000","arCustomerBillto.isWorkOrdersForPoPricedSeparately","Price W.O.'s for P.O.","boolean","","",true,false,false,240,532,24,26,56,532,168,false,14,"Tahoma","AR2011N097",false);
  field(p,groups,"AR2011TAB005003100","arCustomerBillto.isOneInvoiceForAWorkOrder","One Invoice Per W.O.","boolean","","",true,false,false,480,532,24,26,304,532,160,false,14,"Tahoma","AR2011N108",false);
  field(p,groups,"AR2011TAB005003200","arCustomerBillto.isOneInvoiceForAPurchaseOrder","One Invoice per P.O.","boolean","","",true,false,false,720,532,24,26,544,532,160,false,14,"Tahoma","AR2011N109",false);
  return p;
 }
 private JPanel build_AR2011TAB006(){
  JPanel p=new JPanel(null);p.setName("AR2011TAB006");screens.put("AR2011TAB006",p);p.setPreferredSize(new Dimension(1346,548));
  Map<String,ButtonGroup> groups=new HashMap<>();
  panel(p,"AR2011TAB006005001","Back Panel 1",8,19,1184,513);
  panel(p,"AR2011TAB006006001","Front Panel 1",16,19,1168,513);
  field(p,groups,"AR2011TAB006001600","azNoFile_variables.universalLabel","Restrictions below apply.","static","","",false,true,false,0,19,24,26,240,152,200,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB006001800","azNoFile_variables.universalLabel","Place on Credit HOLD (MRB) at Order Entry","static","","",false,true,false,0,19,24,26,240,190,328,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB006002000","azNoFile_variables.universalLabel","Warn User at Packing Slip Generation","static","","",false,true,false,0,19,24,26,240,228,288,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB006002200","azNoFile_variables.universalLabel","Automatically apply Credit Hold (IF).","static","","",false,true,false,0,19,24,26,240,266,296,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB006002400","azNoFile_variables.universalLabel","Send Price Confirmation","static","","",false,true,false,0,19,24,26,240,304,184,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB006002600","azNoFile_variables.universalLabel","Hold when Credit Balance exceeds this.","static","","",false,true,false,0,19,24,26,280,342,304,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB006002800","azNoFile_variables.universalLabel","Credit Balance High Point","static","","",false,true,false,0,19,24,26,280,380,200,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB006003000","azNoFile_variables.universalLabel","Require a Purchase Order including Changes","static","","",false,true,false,0,19,24,26,240,418,336,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB006003200","azNoFile_variables.universalLabel","Default W.O. Purchase Order to this.","static","","",false,true,false,0,19,24,26,360,456,288,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB006003400","azNoFile_variables.universalLabel","Prices and Quotes are Good for X Days","static","","",false,true,false,0,19,24,26,240,494,296,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB006001000","arCustomerBillto.arTermsId","ARTerms","text","","",true,false,false,128,38,48,26,56,38,56,true,14,"Tahoma","AR2011A045",false);
  field(p,groups,"AR2011TAB006001100","arCustomerBillto.creditLimitId","Credit Limit","text","","",true,false,false,160,76,48,26,48,76,96,true,14,"Tahoma","AR2011A046",false);
  field(p,groups,"AR2011TAB006001200","arCustomerBillto.creditLimit","Credit Limit","decimal","AR2011:CREDIT","",true,false,false,680,76,48,26,568,76,96,false,14,"Tahoma","AR2011N035",false);
  field(p,groups,"AR2011TAB006003500","arCustomerBillto.isCreditApplicationSigned","Credit Application Signed","boolean","","",true,false,false,1040,76,24,26,824,76,200,false,14,"Tahoma","AR2011N091",false);
  field(p,groups,"AR2011TAB006001300","arCustomerBillto.creditStatus","Credit Status","text","","",true,false,false,160,114,80,26,40,114,104,true,14,"Tahoma","AR2011A090",false);
  field(p,groups,"AR2011TAB006003600","arCustomerBillto.currencyId","Currency","text","","",true,false,false,1040,114,24,26,960,114,64,true,14,"Tahoma","AR2011A018",false);
  field(p,groups,"AR2011TAB006001400","arCustomerBillto.isCreditHold","Credit Hold","boolean","","",true,false,false,160,152,24,26,56,152,88,false,14,"Tahoma","AR2011N130",false);
  field(p,groups,"AR2011TAB006001500","arCustomerBillto.creditHoldDate","Date","date","","",true,false,false,640,152,56,26,592,152,32,false,14,"Tahoma","AR2011N151",false);
  field(p,groups,"AR2011TAB006003700","arCustomerBillto.federalTaxId","Federal Tax ID","text","","",true,false,false,880,152,240,26,752,152,112,false,14,"Tahoma","AR2011A059",false);
  field(p,groups,"AR2011TAB006001700","arCustomerBillto.isOrderEntryHold","Order Entry Hold","boolean","","",true,false,false,160,190,24,26,16,190,128,false,14,"Tahoma","AR2011N131",false);
  field(p,groups,"AR2011TAB006003800","arCustomerBillto.taxExemptId","Tax Exempt ID","text","","",true,false,false,880,190,240,26,760,190,104,false,14,"Tahoma","AR2011A063",false);
  field(p,groups,"AR2011TAB006001900","arCustomerBillto.isShippingHold","Shipping Hold","boolean","","",true,false,false,160,228,24,26,40,228,104,false,14,"Tahoma","AR2011N132",false);
  field(p,groups,"AR2011TAB006002100","arCustomerBillto.isAutoCreditHold","Auto Credit Hold","boolean","","",true,false,false,160,266,24,26,16,266,128,false,14,"Tahoma","AR2011N133",false);
  field(p,groups,"AR2011TAB006002300","arCustomerBillto.isSendPriceConfirmation","Confirm Price","boolean","","",true,false,false,160,304,24,26,40,304,104,false,14,"Tahoma","AR2011N098",false);
  field(p,groups,"AR2011TAB006002500","arCustomerBillto.creditLimit","Credit Limit","decimal","AR2011:CREDIT","",true,false,false,160,342,64,26,48,342,96,false,14,"Tahoma","AR2011N035",false);
  field(p,groups,"AR2011TAB006002700","arCustomerBillto.highCreditBalance","High Credit","decimal","AR2011:CREDIT","",true,false,false,160,380,64,26,56,380,88,false,14,"Tahoma","AR2011N036",false);
  field(p,groups,"AR2011TAB006002900","arCustomerBillto.isPoRequired","PO Required","boolean","","",true,false,false,160,418,24,26,56,418,88,false,14,"Tahoma","AR2011N135",false);
  field(p,groups,"AR2011TAB006003100","arCustomerBillto.blanketPo","Blanket PO","text","","",true,false,false,160,456,160,26,64,456,80,false,14,"Tahoma","AR2011A058",false);
  field(p,groups,"AR2011TAB006003300","arCustomerBillto.quotesGoodForDays","Price Days","integer","","",true,false,false,160,494,24,26,64,494,80,false,14,"Tahoma","AR2011N054",false);
  return p;
 }
 private JPanel build_AR2011TAB003(){
  JPanel p=new JPanel(null);p.setName("AR2011TAB003");screens.put("AR2011TAB003",p);p.setPreferredSize(new Dimension(1208,605));
  Map<String,ButtonGroup> groups=new HashMap<>();
  panel(p,"AR2011TAB003005001","Back Panel 1",8,0,1184,589);
  panel(p,"AR2011TAB003006001","Front Panel 1",16,0,1168,589);
  field(p,groups,"AR2011TAB003001100","azNoFile_variables.universalLabel","Allow WorkOrders with Multiple Items","static","","",false,true,false,0,19,24,26,280,19,288,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003001300","azNoFile_variables.universalLabel","Mark this Customer for Value Review","static","","",false,true,false,0,19,24,26,280,57,280,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003001500","azNoFile_variables.universalLabel","Skip Quality Review unless QUALITY REVIEW ALL feature is true","static","","",false,true,false,0,19,24,26,280,95,488,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003001700","azNoFile_variables.universalLabel","Skip Contract Review unless CONTRACT REVIEW ALL Feature is true","static","","",false,true,false,0,19,24,26,280,133,504,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003001900","azNoFile_variables.universalLabel","Break Multi-Item Orders into single orders","static","","SPLIT ITEMS AT PLANNING",false,true,false,0,19,24,26,280,171,336,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003002100","azNoFile_variables.universalLabel","Default Work Orders to Nadcap True (Customer)","static","","NADCAP",false,true,false,0,19,24,26,280,209,360,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003002300","azNoFile_variables.universalLabel","Default Work Orders to Certify True (Customer)","static","","",false,true,false,0,19,24,26,280,247,368,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003002500","azNoFile_variables.universalLabel","Default Work Orders to Lot Control true (Customer)","static","","LOT CONTROL",false,true,false,0,19,24,26,280,285,400,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003002700","azNoFile_variables.universalLabel","Set All Work Orders to Quality HOLD","static","","",false,true,false,0,19,24,26,280,323,280,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003002900","azNoFile_variables.universalLabel","Set Default Turnaround days for Scheduling","static","","",false,true,false,0,19,24,26,280,361,336,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003003100","azNoFile_variables.universalLabel","Set Priority for the Customer - Custom Implementations","static","","",false,true,false,0,19,24,26,280,399,432,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003003300","azNoFile_variables.universalLabel","Set Default PSO for Work Order Stops, usually 000 or 999","static","","BROWSER STOP PSO",false,true,false,0,19,24,26,280,437,448,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003003500","azNoFile_variables.universalLabel","Enable Automatic Emailing of Certifications","static","","",false,true,false,0,19,24,26,280,475,344,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003003700","azNoFile_variables.universalLabel","Do Not ever Allow Etching (Process Type ETCH)","static","","",false,true,false,0,19,24,26,280,513,360,false,13,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB003001000","arCustomerBillto.isAllowWoItemList","Allow WO Item List","boolean","","",true,false,false,200,19,24,26,40,19,144,false,14,"Tahoma","AR2011N128",false);
  field(p,groups,"AR2011TAB003001200","arCustomerBillto.isReview","Review this Customer","boolean","","",true,false,false,200,57,24,26,24,57,160,false,14,"Tahoma","AR2011N080",false);
  field(p,groups,"AR2011TAB003001400","arCustomerBillto.isSkipQualityReview","Skip Quality Review","boolean","","",true,false,false,200,95,24,26,32,95,152,false,14,"Tahoma","AR2011N116",false);
  field(p,groups,"AR2011TAB003001600","arCustomerBillto.isSkipContractReview","Skip Contract Review","boolean","","",true,false,false,200,133,24,26,24,133,160,false,14,"Tahoma","AR2011N117",false);
  field(p,groups,"AR2011TAB003001800","arCustomerBillto.isCreateOrderForEachOpItem","Make Orders for Items","boolean","","SPLIT ITEMS AT PLANNING",true,false,false,200,171,24,26,16,171,168,false,14,"Tahoma","AR2011N104",false);
  field(p,groups,"AR2011TAB003002000","arCustomerBillto.isNadcap","Nadcap","boolean","","NADCAP",false,false,false,200,209,24,26,136,209,48,false,14,"Tahoma","AR2011N082",false);
  field(p,groups,"AR2011TAB003002200","arCustomerBillto.isCertify","Certify","boolean","","",false,false,false,200,247,24,26,128,247,56,false,14,"Tahoma","AR2011N043",false);
  field(p,groups,"AR2011TAB003002400","arCustomerBillto.isLotControl","Lot Control","boolean","","LOT CONTROL",false,false,false,200,285,24,26,96,285,88,false,14,"Tahoma","AR2011N115",false);
  field(p,groups,"AR2011TAB003002600","arCustomerBillto.isQualityHold","Quality Hold","boolean","","",true,false,false,200,323,24,26,88,323,96,false,14,"Tahoma","AR2011N129",false);
  field(p,groups,"AR2011TAB003002800","arCustomerBillto.turnaroundDays","Turnaround Days","integer","","",true,false,false,200,361,24,26,64,361,120,false,14,"Tahoma","AR2011N049",false);
  field(p,groups,"AR2011TAB003003000","arCustomerBillto.priority","Priority","text","","",true,false,false,200,399,24,26,120,399,64,false,14,"Tahoma","AR2011A037",false);
  field(p,groups,"AR2011TAB003003200","arCustomerBillto.productionSortOrder","Production Sort Order","text","","BROWSER STOP PSO",true,false,false,200,437,24,26,16,437,168,false,14,"Tahoma","AR2011A033",false);
  field(p,groups,"AR2011TAB003003400","arCustomerBillto.isEmailCertifications","Email Certifications","boolean","","",true,false,false,200,475,24,26,24,475,160,false,14,"Tahoma","AR2011N195",false);
  field(p,groups,"AR2011TAB003003600","arCustomerBillto.isDoNotEtch","Do Not Etch","boolean","","",true,false,false,200,513,24,26,96,513,88,false,14,"Tahoma","AR2011N119",false);
  field(p,groups,"AR2011TAB003003800","arCustomerBillto.isReturnScrapToCustomer","Return to Customer","radio","AR2011:SCRAP","",true,false,false,200,551,24,26,40,551,144,false,14,"Tahoma","AR2011N155",false);
  field(p,groups,"AR2011TAB003003900","arCustomerBillto.isReturnScrapToManufacturer","Return to Manufacturer","radio","AR2011:SCRAP","",true,false,false,440,551,24,26,248,551,176,false,14,"Tahoma","AR2011N156",false);
  field(p,groups,"AR2011TAB003004000","arCustomerBillto.isDisposeOfScrap","Dispose of Scrap","radio","AR2011:SCRAP","",true,false,false,688,551,24,26,544,551,128,false,14,"Tahoma","AR2011N157",false);
  return p;
 }
 private JPanel build_AR2011TAB009(){
  JPanel p=new JPanel(null);p.setName("AR2011TAB009");screens.put("AR2011TAB009",p);p.setPreferredSize(new Dimension(1208,282));
  Map<String,ButtonGroup> groups=new HashMap<>();
  panel(p,"AR2011TAB009005001","Back Panel 1",8,19,1184,247);
  panel(p,"AR2011TAB009006001","Front Panel 1",16,19,1168,247);
  field(p,groups,"AR2011TAB009001000","arCustomerBillto.isCertify","Certify","boolean","","",true,false,false,200,38,24,26,128,38,56,false,13,"Tahoma","AR2011N043",false);
  field(p,groups,"AR2011TAB009001600","arCustomerBillto.htSampleSize","HT Sample Size","integer","","",true,false,false,680,57,24,26,552,57,112,false,13,"Tahoma","AR2011N145",false);
  field(p,groups,"AR2011TAB009001100","arCustomerBillto.isDefaultDefectsAtOe","Default Defects at OE","boolean","","",true,false,false,200,76,24,26,16,76,168,false,13,"Tahoma","AR2011N149",false);
  field(p,groups,"AR2011TAB009001700","arCustomerBillto.zincSampleSize","Zinc Sample Size","integer","","",true,false,false,680,76,24,26,536,76,128,false,13,"Tahoma","AR2011N146",false);
  field(p,groups,"AR2011TAB009001800","arCustomerBillto.isSendSamples","Send Samples","boolean","","",true,false,false,680,95,24,26,568,95,96,false,13,"Tahoma","AR2011N147",false);
  field(p,groups,"AR2011TAB009001200","arCustomerBillto.turnaroundDays","Turnaround Days","integer","","",true,false,false,200,114,24,26,64,114,120,false,14,"Tahoma","AR2011N049",false);
  field(p,groups,"AR2011TAB009001900","arCustomerBillto.isSendMounts","Send Mounts","boolean","","",true,false,false,680,114,24,26,576,114,88,false,13,"Tahoma","AR2011N148",false);
  field(p,groups,"AR2011TAB009001300","arCustomerBillto.priority","Priority","text","","",true,false,false,200,152,24,26,120,152,64,false,14,"Tahoma","AR2011A037",false);
  field(p,groups,"AR2011TAB009001400","arCustomerBillto.productionSortOrder","Production Sort Order","text","","",true,false,false,200,190,24,26,16,190,168,false,14,"Tahoma","AR2011A033",false);
  field(p,groups,"AR2011TAB009002000","arCustomerBillto.quantityPerBox","Quantity per Box","decimal","","",true,false,false,680,190,64,26,536,190,128,false,13,"Tahoma","AR2011N171",false);
  field(p,groups,"AR2011TAB009002100","arCustomerBillto.boxesPerPallet","Boxes per Pallet","decimal","","",true,false,false,680,209,64,26,536,209,128,false,13,"Tahoma","AR2011N170",false);
  field(p,groups,"AR2011TAB009001500","arCustomerBillto.isEmailCertifications","Email Certifications","boolean","","",true,false,false,200,228,24,26,24,228,160,false,14,"Tahoma","AR2011N195",false);
  field(p,groups,"AR2011TAB009002200","arCustomerBillto.lbsPerPallet","LBS per Pallet","decimal","","",true,false,false,680,228,64,26,552,228,112,false,13,"Tahoma","AR2011N172",false);
  return p;
 }
 private JPanel build_AR2411TABMEN(){
  JPanel p=new JPanel(null);p.setName("AR2411TABMEN");screens.put("AR2411TABMEN",p);p.setPreferredSize(new Dimension(808,96));
  Map<String,ButtonGroup> groups=new HashMap<>();
  panel(p,"AR2411TABMEN005001","Back Panel 1",8,0,784,57);
  panel(p,"AR2411TABMEN006001","Front Panel 1",16,0,768,57);
  browser(p,"AR2411TABMEN001200","AR2411SCROLL",16,171,768,342);
  return p;
 }
 private JPanel build_AR2011TAB010(){
  JPanel p=new JPanel(null);p.setName("AR2011TAB010");screens.put("AR2011TAB010",p);p.setPreferredSize(new Dimension(1208,434));
  Map<String,ButtonGroup> groups=new HashMap<>();
  panel(p,"AR2011TAB010005001","Back Panel 1",8,0,1184,95);
  panel(p,"AR2011TAB010005002","Back Panel 2",8,95,1184,133);
  panel(p,"AR2011TAB010005003","Back Panel 3",8,228,1184,57);
  panel(p,"AR2011TAB010005004","Back Panel 4",8,285,1184,133);
  panel(p,"AR2011TAB010006001","Front Panel 1",16,0,1168,95);
  panel(p,"AR2011TAB010006002","Front Panel 2",16,95,1168,133);
  panel(p,"AR2011TAB010006003","Front Panel 3",16,228,1168,57);
  panel(p,"AR2011TAB010006004","Front Panel 4",16,285,1168,133);
  field(p,groups,"AR2011TAB010002600","azNoFile_variables.universalLabel","SPC? on the Browser","static","","",false,true,false,0,19,24,26,480,304,152,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB010002800","azNoFile_variables.universalLabel","TP? on the Browser","static","","",false,true,false,0,19,24,26,480,342,144,false,14,"Tahoma","AZ9999A999",false);
  field(p,groups,"AR2011TAB010001000","arCustomerBillto.priceListId","Price List","text","","",true,false,false,240,19,48,26,144,19,80,true,16,"Tahoma","AR2011A060",false);
  field(p,groups,"AR2011TAB010001100","arCustomerBillto.isIncreasePrices","Include This BillTo","boolean","","",true,false,false,400,57,24,26,232,57,152,false,16,"Tahoma","AR2011N138",false);
  field(p,groups,"AR2011TAB010001200","arCustomerBillto.unitPriceChangeValue","Unit Price Value","decimal","","",true,false,false,240,114,56,26,96,114,128,false,14,"Tahoma","AR2011N162",false);
  field(p,groups,"AR2011TAB010001300","arCustomerBillto.isChangeUnitPricePercent","Percent","radio","AR2011:UNIT_IN","",true,false,false,520,114,24,26,448,114,56,false,14,"Tahoma","AR2011N184",false);
  field(p,groups,"AR2011TAB010001400","arCustomerBillto.isChangeUnitPriceAdjust","Adjustment","radio","AR2011:UNIT_IN","",true,false,false,640,114,24,26,544,114,80,false,14,"Tahoma","AR2011N185",false);
  field(p,groups,"AR2011TAB010001500","arCustomerBillto.isChangeUnitPriceSet","Set Amount","radio","AR2011:UNIT_IN","",true,false,false,760,114,24,26,664,114,80,false,14,"Tahoma","AR2011N196",false);
  field(p,groups,"AR2011TAB010001600","arCustomerBillto.minimumPriceChangeValue","Minimum Value","decimal","","",true,false,false,240,152,56,26,120,152,104,false,14,"Tahoma","AR2011N163",false);
  field(p,groups,"AR2011TAB010001700","arCustomerBillto.isChangeMinimumPercent","Percent","radio","AR2011:MIN_IN","",true,false,false,520,152,24,26,448,152,56,false,14,"Tahoma","AR2011N186",false);
  field(p,groups,"AR2011TAB010001800","arCustomerBillto.isChangeMinimumAdjust","Adjustment","radio","AR2011:MIN_IN","",true,false,false,640,152,24,26,544,152,80,false,14,"Tahoma","AR2011N187",false);
  field(p,groups,"AR2011TAB010001900","arCustomerBillto.isChangeMinimumSet","Set Amount","radio","AR2011:MIN_IN","",true,false,false,760,152,24,26,664,152,80,false,14,"Tahoma","AR2011N197",false);
  field(p,groups,"AR2011TAB010002000","arCustomerBillto.poMinimumPriceChangeValue","PO Minimum Value","decimal","","",true,false,false,240,190,56,26,96,190,128,false,14,"Tahoma","AR2011N164",false);
  field(p,groups,"AR2011TAB010002100","arCustomerBillto.isChangePoMinimumPercent","Percent","radio","AR2011:PO_MIN_IN","",true,false,false,520,190,24,26,448,190,56,false,14,"Tahoma","AR2011N188",false);
  field(p,groups,"AR2011TAB010002200","arCustomerBillto.isChangePoMinimumAdjust","Adjustment","radio","AR2011:PO_MIN_IN","",true,false,false,640,190,24,26,544,190,80,false,14,"Tahoma","AR2011N189",false);
  field(p,groups,"AR2011TAB010002300","arCustomerBillto.isChangePoMinimumSet","Set Amount","radio","AR2011:PO_MIN_IN","",true,false,false,760,190,24,26,664,190,80,false,14,"Tahoma","AR2011N198",false);
  field(p,groups,"AR2011TAB010002400","arCustomerBillto.priceIncreaseEffectiveDate","Effective Date","date","","",true,false,false,320,247,56,26,192,247,112,false,14,"Tahoma","AR2011N152",false);
  field(p,groups,"AR2011TAB010002500","arCustomerBillto.isIncreaseForProductCode","Include Only for Selected Product Codes","boolean","","",true,false,false,400,304,24,26,72,304,312,false,14,"Tahoma","AR2011N158",false);
  field(p,groups,"AR2011TAB010002700","arCustomerBillto.isChangeTechniquePrices","Update Technique Prices","boolean","","",true,false,false,400,342,24,26,200,342,184,false,14,"Tahoma","AR2011N154",false);
  field(p,groups,"AR2011TAB010002900","arCustomerBillto.priceIncreaseEffectiveDate","Effective Date","date","","",true,false,false,320,380,56,26,192,380,112,false,14,"Tahoma","AR2011N152",false);
  return p;
 }
 private JPanel build_AR2311TABMEN(){
  JPanel p=new JPanel(null);p.setName("AR2311TABMEN");screens.put("AR2311TABMEN",p);p.setPreferredSize(new Dimension(336,96));
  Map<String,ButtonGroup> groups=new HashMap<>();
  browser(p,"AR2311TABMEN001000","AR2311MASTER",16,171,768,342);
  return p;
 }
 private JPanel build_AR2011TAB050(){
  JPanel p=new JPanel(null);p.setName("AR2011TAB050");screens.put("AR2011TAB050",p);p.setPreferredSize(new Dimension(1208,515));
  Map<String,ButtonGroup> groups=new HashMap<>();
  panel(p,"AR2011TAB050005001","Back Panel 1",8,19,1184,271);
  panel(p,"AR2011TAB050005002","Back Panel 2",8,266,1184,233);
  panel(p,"AR2011TAB050006001","Front Panel 1",16,19,1168,259);
  panel(p,"AR2011TAB050006002","Front Panel 2",16,266,1168,221);
  field(p,groups,"AR2011TAB050001000","arCustomerBillto.customerBilltoDesc","Name","text","AR2011:IDENTITY","",true,false,false,120,38,320,26,72,38,32,false,13,"Tahoma","AR2011A001",false);
  field(p,groups,"AR2011TAB050001100","arCustomerBillto.commentBox","Comment","textarea","","",true,false,false,120,76,480,190,48,76,56,false,13,"Tahoma","AR2011A030",false);
  field(p,groups,"AR2011TAB050001200","arCustomerBillto.billtoBillingNotes","Billing","textarea","","",true,false,false,120,285,480,190,48,285,56,false,13,"Tahoma","AR2011A079",false);
  return p;
 }
 private void browser(JPanel p,String id,String browser,int x,int y,int w,int h){
  JPanel holder=new JPanel(new BorderLayout());holder.setName(id);holder.add(new JLabel("Data supplied by Java bridge: "+browser),BorderLayout.NORTH);holder.add(new JScrollPane(new JTable()),BorderLayout.CENTER);JButton open=new JButton("Open related browser");open.addActionListener(e->bridge.event(id,"browser"));holder.add(open,BorderLayout.SOUTH);holder.setBounds(x,y,w,h);p.add(holder);p.setComponentZOrder(holder,0);controls.put(id,holder);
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
