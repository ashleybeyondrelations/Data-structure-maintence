 /* // AZJFRM00.5050
 edit screen // AZJFRM00.5065
 REM | Version 1.00 | // AZJFRM00.5080
 &copy; beyondRelations, LLC // AZJFRM00.5095
*/ // AZJFRM00.5110
 // AZJFRM00.5125
// AR-2011-MASTER - Customer BillTo on 07/27/26 by PET010 // AZJFRM00.5155
package rise; // AZJFRM00.5170
import java.sql.*; import rise.handcode.SCREEN_CODE; // AZJFRM00.5185
import rise.view.DimensionCache; import rise.model.AZ.AzControlType; // AZJFRM00.5200
import rise.handcode.screenServices.InlineButton; // AZJFRM00.5215
import java.awt.Color; import rise.view.ColorCache; // AZJFRM00.5230
import java.awt.Font; import rise.view.FontCache; // AZJFRM00.5245
import javax.swing.border.*; import rise.jndi.SqlStr; // AZJFRM00.5260
import javax.swing.*; import rise.services.AdjustsTime; // AZJFRM00.5275
import java.text.*; import rise.handcode.getKey; // AZJFRM00.5290
import javax.swing.event.*; import java.awt.event.*; // AZJFRM00.5305
import java.util.Set; import java.util.HashSet; // AZJFRM00.5320
import java.util.LinkedList; import java.util.Collection; // AZJFRM00.5335
import java.beans.PropertyVetoException; // AZJFRM00.5350
import java.awt.print.*; import rise.services.FeatureCache; // AZJFRM00.5365
import java.time.LocalDateTime; import rise.model.AA.AaFeature; // AZJFRM00.5380
import rise.model.BrBean; import rise.view.component.MouseAdapterForBrFrame; // AZJFRM00.5395
import rise.view.component.ShowsAttachments; import java.util.List; // AZJFRM00.5410
import rise.handcode.logging.PopupBus; // AZJFRM00.5425
import java.beans.PropertyChangeEvent; // AZJFRM00.5440
import java.beans.PropertyChangeListener; // AZJFRM00.5455
import rise.handcode.attachments.Console; // AZJFRM00.5470
import rise.view.BrFrameUtils; import rise.jndi.SavesRecordChanges; // AZJFRM00.5485
import rise.view.BrFrame; import rise.model.AZ.*; // AZJFRM00.5500
import java.util.logging.Level; import rise.view.KeyboardMap; // AZJFRM00.5515
import rise.view.ReopenFrameVitals; import rise.view.KeyPressIntention; // AZJFRM00.5530
public class editAR2011MASTER extends BrFrame // AZJFRM00.5545
		implements ActionListener, FocusListener, BrFrameUtils { // AZJFRM00.5560
	private static final long serialVersionUID = 1L; // AZJFRM00.5575
private boolean alwaysRepaint = false;// AZJFRM00.5595
public editAR2011MASTER( varArray localParams ) { // AZJFRM00.5610
	passParams = localParams; // AZJFRM00.5625
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Opening Frame AR-2011-MASTER" ); // AZJFRM00.5645
	initComponents(); // AZJFRM00.5660
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame initialized" ); // AZJFRM00.5705
} // AZJFRM00.5720
public void reinit( varArray localParams ) { // AZJFRM00.5735
	passParams = localParams; // AZJFRM00.5750
	initComponents(); // AZJFRM00.5765
	try{ TabbedPane.setSelectedIndex( 0 ); } catch ( Exception ignored ){} // AZJFRM00.5805
} // AZJFRM00.5820
public editAR2011MASTER() { // AZJFRM00.5835
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Opening frame AR-2011-MASTER" ); // AZJFRM00.5855
	initComponents(); // AZJFRM00.5870
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame initialized" ); // AZJFRM00.5920
} // AZJFRM00.5935
public void reinit() { // AZJFRM00.5950
	initComponents();// AZJFRM00.5965
	try{ TabbedPane.setSelectedIndex( 0 ); } catch ( Exception ignored ){} // AZJFRM00.5980
} // AZJFRM00.6025
public editAR2011MASTER( String rKey0, String rKey1 ) { // AZJFRM00.6065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Opening frame AR-2011-MASTER" ); // AZJFRM00.6085
	initComponents(); // AZJFRM00.6100
	AR2010.readData( rKey0, false ); // AZJFRM00.6140
	AR2011.readData( rKey0, rKey1, false ); // AZJFRM00.6140
	AR2011.readData( rKey0, rKey1, false ); // AZJFRM00.6185
	initAction(); // AZJFRM00.6210
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame initialized for "+ AR2011 ); // AZJFRM00.6230
} // AZJFRM00.6245
public editAR2011MASTER( beanAR2011 pAR2011 ) { // AZJFRM00.6260
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Opening frame AR-2011-MASTER" ); // AZJFRM00.6280
	initComponents(); // AZJFRM00.6295
	AR2011 = pAR2011; // AZJFRM00.6310
	AR2010.readData( AR2011.C000, false ); // AZJFRM00.6355
	initAction(); // AZJFRM00.6395
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame initialized with "+ AR2011 ); // AZJFRM00.6415
} // AZJFRM00.6430
public void reinit( String rKey0, String rKey1 ) { // AZJFRM00.6475
	initComponents(); // AZJFRM00.6490
	AR2010.readData( rKey0, false ); // AZJFRM00.6530
	AR2011.readData( rKey0, rKey1, false ); // AZJFRM00.6530
	if ( ! AR2011.readData( rKey0, rKey1,  false ) ) // AZJFRM00.6570
		ADD_RECORD( false ); // AZJFRM00.6580
	try{ TabbedPane.setSelectedIndex( 0 ); } catch ( Exception ignored ){} // AZJFRM00.6595
	initAction(); // AZJFRM00.6620
} // AZJFRM00.6635
@Override // AZJFRM00.6650
public void focusGained( FocusEvent argEvt ) { // AZJFRM00.6665
	focusChecker.setFocusColor( argEvt.getComponent() ); // AZJFRM00.6680
	if ( argEvt.getComponent() instanceof JTextField ) { // AZJFRM00.6695
		JTextField arriving = (JTextField)argEvt.getComponent(); // AZJFRM00.6710
		if ( arriving.getName().contains( AzControlType.TEXT_FIELD_NUMBER.getControlTypeId() ) && Global.numberToString.isZero( arriving.getText() ) ) // AZJFRM00.6735
			arriving.setText( "" ); // AZJFRM00.6745
	} // AZJFRM00.6755
} // AZJFRM00.6775
public void focusLost( FocusEvent argEvt ) { // AZJFRM00.6800
	focusChecker.setFocusColor( null ); // AZJFRM00.6815
} // AZJFRM00.6830
@Override // AZJFRM00.6845
public void actionPerformed( ActionEvent ignored ) {} // AZJFRM00.6860
public ReopenFrameVitals infoToReopen() { // AZJFRM00.6875
	ReopenFrameVitals rfv = new ReopenFrameVitals(); // AZJFRM00.6890
	rfv.bdkModuleId = beanAR2011.bdkModuleId; // AZJFRM00.6905
	rfv.bdkTableId = beanAR2011.bdkTableId; // AZJFRM00.6920
	rfv.frameId = "MASTER"; // AZJFRM00.6935
	rfv.idOfRecord = ! AR2011.selectedKeys.isEmpty() ? AR2011.selectedKeys.get( 0 ) // AZJFRM00.6955
		: new varArray<>( AR2011.C000, AR2011.C001 ); // AZJFRM00.6990
	rfv.prepsFrameBeforeShowing = null; // AZJFRM00.7010
	rfv.xxPosition = getLocation().x; // AZJFRM00.7025
	rfv.yyPosition = getLocation().y; // AZJFRM00.7040
	rfv.whetherAppropriateToStart = null; // AZJFRM00.7055
	rfv.livingRecordToCheckPropriety = AR2011; // AZJFRM00.7070
	return rfv; // AZJFRM00.7085
} // AZJFRM00.7100
 // AZJFRM10.125
 // AZJFRM10 Get Required Objects for screen// AZJFRM10.140
	@Override public rise.model.BrBean getPrimaryRecord() { // AZJFRM10.155
		return AR2011; } // AZJFRM10.170
	public beanAZ1030 getAzObjectRecord() { // AZJFRM10.185
		return AZ1030; } // AZJFRM10.200
	public beanAR2011 AR2011 = new beanAR2011(); // AZJFRM10.495
	public beanAZ1030 AZ1030 = new beanAZ1030(); // AZJFRM10.495
	public beanAR2010 AR2010 = new beanAR2010(); // AZJFRM10.495
	public beanAR2411 AR2411 = new beanAR2411(); // AZJFRM10.495
	public beanAR2311 AR2311 = new beanAR2311(); // AZJFRM10.495
 // AZJFRM1A.260
// Window Object Declaration // AZJFRM1A.290
	beanAZ1039 javaEditFrame = new beanAZ1039(); // AZJFRM1A.320
	varArray passParams = new varArray(); // AZJFRM1A.350
	lookupAll dataLookup; // AZJFRM1A.380
	/* this convention of adding to a collection simplifies bbr generator */ // AZJFRM1A.410
	varArray<lookupAll> addedLookups = new varArray<>( dataLookup ); // AZJFRM1A.440
	Set<String> cachedEnabledFeatures = new HashSet<>(); // AZJFRM1A.470
	varArray<FocusAdapter> addedFocusAdapters = new varArray<>(); // AZJFRM1A.500
	varArray<ActionListener> addedActionListeners = new varArray<>(); // AZJFRM1A.530
	public varArray<JTextField> addedTextFields = new varArray<>(); // AZJFRM1A.560
	public varArray<dateTimeChooser> addedDateTimeFields = new varArray<>(); // AZJFRM1A.590
	public varArray<riseDateChooser> addedRiseDateFields = new varArray<>(); // AZJFRM1A.620
	public varArray<JTextArea> addedTextAreas = new varArray<>(); // AZJFRM1A.650
	private Collection<MouseAdapterForBrFrame> mouseAdapters = new LinkedList<>(); // AZJFRM1A.690
	private Collection<ShowsAttachments> addedAttachmentPanes = new LinkedList<>(); // AZJFRM1A.730
	JMenuBar MenuBar = new JMenuBar(); // AZJFRM1A.760
	JPanel DataHeader = new JPanel(); // AZJFRM1A.790
	boolean DataHeaderEditable = true; // AZJFRM1A.820
	JPanel DataHeaderMisc = new JPanel(); // AZJFRM1A.2030
	JPanel DataHeaderhpane006001 = new JPanel(); // AZJFRM1A.2130
	JScrollPane DataHeaderScroll = new JScrollPane(); // AZJFRM1A.880
	public JTabbedPane TabbedPane = new JTabbedPane(); // AZJFRM1A.910
	JPanel ToolBar = new JPanel(); // AZJFRM1A.940
	JPanel NavigationPanel = new JPanel(); // AZJFRM1A.970
	JPanel RecordControlPanel = new JPanel(); // AZJFRM1A.1000
	JPanel CustomButtonPanel = new JPanel(); // AZJFRM1A.1030
	JPanel StatusBar = new JPanel(); // AZJFRM1A.1060
	JLabel Status1 = new JLabel(); // AZJFRM1A.1090
	JLabel Status2 = new JLabel(); // AZJFRM1A.1120
	JLabel Status3 = new JLabel(); // AZJFRM1A.1150
	JLabel Status4 = new JLabel(); // AZJFRM1A.1180
	JSeparator StatusSeparator1 = new JSeparator(); // AZJFRM1A.1210
	JSeparator StatusSeparator2 = new JSeparator(); // AZJFRM1A.1240
	JSeparator StatusSeparator3 = new JSeparator(); // AZJFRM1A.1270
	private EditPanels panelContainer = new EditPanels(); // AZJFRM1A.1300
	JPanel TabAddress = new JPanel(); // AZJFRM1A.1370
	boolean TabAddressEditable = true; // AZJFRM1A.1400
	JPanel TabAddressMisc = new JPanel(); // AZJFRM1A.2030
	JPanel TabAddresshpane006001 = new JPanel(); // AZJFRM1A.2130
	JPanel TabAddresshpane006002 = new JPanel(); // AZJFRM1A.2130
	JScrollPane TabAddressScroll = new JScrollPane(); // AZJFRM1A.1550
	JPanel TabDetails = new JPanel(); // AZJFRM1A.1370
	boolean TabDetailsEditable = true; // AZJFRM1A.1400
	JPanel TabDetailsMisc = new JPanel(); // AZJFRM1A.2030
	JPanel TabDetailshpane006001 = new JPanel(); // AZJFRM1A.2130
	JScrollPane TabDetailsScroll = new JScrollPane(); // AZJFRM1A.1550
	JPanel TabBilling = new JPanel(); // AZJFRM1A.1370
	boolean TabBillingEditable = true; // AZJFRM1A.1400
	JPanel TabBillingMisc = new JPanel(); // AZJFRM1A.2030
	JPanel TabBillinghpane006001 = new JPanel(); // AZJFRM1A.2130
	JScrollPane TabBillingScroll = new JScrollPane(); // AZJFRM1A.1550
	JPanel TabCredit = new JPanel(); // AZJFRM1A.1370
	boolean TabCreditEditable = true; // AZJFRM1A.1400
	JPanel TabCreditMisc = new JPanel(); // AZJFRM1A.2030
	JPanel TabCredithpane006001 = new JPanel(); // AZJFRM1A.2130
	JScrollPane TabCreditScroll = new JScrollPane(); // AZJFRM1A.1550
	JPanel TabQuality = new JPanel(); // AZJFRM1A.1370
	boolean TabQualityEditable = true; // AZJFRM1A.1400
	JPanel TabQualityMisc = new JPanel(); // AZJFRM1A.2030
	JPanel TabQualityhpane006001 = new JPanel(); // AZJFRM1A.2130
	JScrollPane TabQualityScroll = new JScrollPane(); // AZJFRM1A.1550
	JPanel TabCustQuality = new JPanel(); // AZJFRM1A.1370
	boolean TabCustQualityEditable = true; // AZJFRM1A.1400
	JPanel TabCustQualityMisc = new JPanel(); // AZJFRM1A.2030
	JPanel TabCustQualityhpane006001 = new JPanel(); // AZJFRM1A.2130
	JScrollPane TabCustQualityScroll = new JScrollPane(); // AZJFRM1A.1550
	JPanel TabChargeLimit = new JPanel(); // AZJFRM1A.1370
	boolean TabChargeLimitEditable = true; // AZJFRM1A.1400
	JPanel TabChargeLimitMisc = new JPanel(); // AZJFRM1A.2030
	JPanel TabChargeLimitHpaneScroll001200 = new JPanel(); // AZJFRM1A.2190
	JPanel TabChargeLimithpane006001 = new JPanel(); // AZJFRM1A.2130
	JScrollPane TabChargeLimitScroll = new JScrollPane(); // AZJFRM1A.1550
	JPanel TabPriceIncrease = new JPanel(); // AZJFRM1A.1370
	boolean TabPriceIncreaseEditable = true; // AZJFRM1A.1400
	JPanel TabPriceIncreaseMisc = new JPanel(); // AZJFRM1A.2030
	JPanel TabPriceIncreasehpane006001 = new JPanel(); // AZJFRM1A.2130
	JPanel TabPriceIncreasehpane006002 = new JPanel(); // AZJFRM1A.2130
	JPanel TabPriceIncreasehpane006003 = new JPanel(); // AZJFRM1A.2130
	JPanel TabPriceIncreasehpane006004 = new JPanel(); // AZJFRM1A.2130
	JScrollPane TabPriceIncreaseScroll = new JScrollPane(); // AZJFRM1A.1550
	JPanel TabSurCharges = new JPanel(); // AZJFRM1A.1370
	boolean TabSurChargesEditable = true; // AZJFRM1A.1400
	JPanel TabSurChargesMisc = new JPanel(); // AZJFRM1A.2030
	JPanel TabSurChargesHpaneScroll001000 = new JPanel(); // AZJFRM1A.2190
	JScrollPane TabSurChargesScroll = new JScrollPane(); // AZJFRM1A.1550
	JPanel TabComment = new JPanel(); // AZJFRM1A.1370
	boolean TabCommentEditable = true; // AZJFRM1A.1400
	JPanel TabCommentMisc = new JPanel(); // AZJFRM1A.2030
	JPanel TabCommenthpane006001 = new JPanel(); // AZJFRM1A.2130
	JPanel TabCommenthpane006002 = new JPanel(); // AZJFRM1A.2130
	JScrollPane TabCommentScroll = new JScrollPane(); // AZJFRM1A.1550
	private JInternalFrame messageDisplay; // AZJFRM1A.1610
private void popMessages() // AZJFRM1A.1650
{ // AZJFRM1A.1680
	messageDisplay = new PopupBus().showMessagesFor( messageDisplay,"editAR2011MASTER", AR2011 ); // AZJFRM1A.1740
} // AZJFRM1A.1770
public void setVisible( boolean visible ) { // AZJFRM1A.1800
	if (visible) focusChecker.setLast( 0, true ); // AZJFRM1A.1830
	super.setVisible( visible ); // AZJFRM1A.1860
	if ( visible ) repaint_screen(); // AZJFRM1A.1890
	if ( visible ) popMessages(); // AZJFRM1A.1920
} // AZJFRM1A.1950
 // AZJFRM1B.150
// Screen Button Declarations // AZJFRM1B.180
	JButton AR2011MASTER001100_Button = new JButton( new ImageIcon( getClass().getResource( "/rise/resources/First.png" ) ) ); // AZJFRM1B.1040
	JButton AR2011MASTER001200_Button = new JButton( new ImageIcon( getClass().getResource( "/rise/resources/Prior.png" ) ) ); // AZJFRM1B.1040
	JButton AR2011MASTER001300_Button = new JButton( new ImageIcon( getClass().getResource( "/rise/resources/Next.png" ) ) ); // AZJFRM1B.1040
	JButton AR2011MASTER001400_Button = new JButton( new ImageIcon( getClass().getResource( "/rise/resources/Last.png" ) ) ); // AZJFRM1B.1040
	JButton AR2011MASTER001600_Button = new JButton( new ImageIcon( getClass().getResource( "/rise/resources/New.png" ) ) ); // AZJFRM1B.1040
	JButton AR2011MASTER001700_Button = new JButton( new ImageIcon( getClass().getResource( "/rise/resources/Save.png" ) ) ); // AZJFRM1B.1040
	JButton AR2011MASTER001800_Button = new JButton( new ImageIcon( getClass().getResource( "/rise/resources/Notes.png" ) ) ); // AZJFRM1B.1040
	JButton AR2011MASTER001900_Button = new JButton( new ImageIcon( getClass().getResource( "/rise/resources/History.png" ) ) ); // AZJFRM1B.1040
	JMenu File = new JMenu( "File" ); // AZJFRM1B.2015
	JMenuItem Print = new JMenuItem( "Print" ); // AZJFRM1B.3015
	JMenuItem Preview = new JMenuItem( "Print Preview" ); // AZJFRM1B.3015
	JMenuItem Browse = new JMenuItem( "Browse  Ctl+Shift+B" ); // AZJFRM1B.3015
	JMenuItem Debug = new JMenuItem( "Debug" ); // AZJFRM1B.3015
	JMenuItem Exit = new JMenuItem( "Exit" ); // AZJFRM1B.3015
	JMenu Edit = new JMenu( "Edit" ); // AZJFRM1B.2015
	JMenuItem editScreenSettings = new JMenuItem( "Settings" ); // AZJFRM1B.2035
	JMenuItem New = new JMenuItem( "New Record" ); // AZJFRM1B.3015
	JMenuItem Save = new JMenuItem( "Save Record" ); // AZJFRM1B.3015
	JMenuItem Abandon = new JMenuItem( "Abandon Changes" ); // AZJFRM1B.3015
	JMenu Record = new JMenu( "Record" ); // AZJFRM1B.2015
	JMenuItem First = new JMenuItem( "First" ); // AZJFRM1B.3015
	JMenuItem Previous = new JMenuItem( "Previous" ); // AZJFRM1B.3015
	JMenuItem Next = new JMenuItem( "Next" ); // AZJFRM1B.3015
	JMenuItem Last = new JMenuItem( "Last" ); // AZJFRM1B.3015
	JMenuItem Find_Links = new JMenuItem( "Find Links" ); // AZJFRM1B.3015
	JMenu Help = new JMenu( "Help" ); // AZJFRM1B.2015
	JMenuItem Module = new JMenuItem( "Module" ); // AZJFRM1B.3015
	JMenuItem Program = new JMenuItem( "Program" ); // AZJFRM1B.3015
	JMenuItem Field = new JMenuItem( "Field" ); // AZJFRM1B.3015
	JMenuItem Topics = new JMenuItem( "Help Topics" ); // AZJFRM1B.3015
	JMenuItem About = new JMenuItem( "About" ); // AZJFRM1B.3015
	JButton AR2011MASTER004300_Button = new JButton( new ImageIcon( getClass().getResource( "/rise/resources/apmessge.png" ) ) ); // AZJFRM1B.1040
 // AZJFRM1C.170
// AZJFRM1C Get Required Objects for screen // AZJFRM1C.200
// Date Format for reading and writing sql dates // AZJFRM1C.240
private SimpleDateFormat JDBCEscapeDateFormat = new SimpleDateFormat( "yyyy-MM-dd" ); // AZJFRM1C.270
private java.util.Date utilDate = new java.util.Date(); // AZJFRM1C.290
private int hoursTmp = 0; // AZJFRM1C.310
private int minutesTmp = 0; // AZJFRM1C.330
private boolean textFieldDataHeader001000_AR2011C000_customerIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldDataHeader001000_AR2011C000_customerId = new JTextField( 8 ); // AZJFRM1C.3525
private JLabel labelDataHeader001000_AR2011C000_customerId = new JLabel(); // AZJFRM1C.3540
private JLabel labelDescDataHeader001000_AR2011C000_customerId = new JLabel(); // AZJFRM1C.3555
private JButton buttonLUDataHeader001000_AR2011C000_customerId = new JButton( "..." ); // AZJFRM1C.3570
private boolean textFieldDataHeader001100_AR2011C001_customerBilltoIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldDataHeader001100_AR2011C001_customerBilltoId = new JTextField( 6 ); // AZJFRM1C.3525
private JLabel labelDataHeader001100_AR2011C001_customerBilltoId = new JLabel(); // AZJFRM1C.3540
private JLabel labelDescDataHeader001100_AR2011C001_customerBilltoId = new JLabel(); // AZJFRM1C.3555
private JButton buttonLUDataHeader001100_AR2011C001_customerBilltoId = new JButton( "..." ); // AZJFRM1C.3570
private boolean textFieldDataHeader001200_AR2011A001_customerBilltoDescfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldDataHeader001200_AR2011A001_customerBilltoDesc = new JTextField( 30 ); // AZJFRM1C.4030
private JLabel labelDataHeader001200_AR2011A001_customerBilltoDesc = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescDataHeader001200_AR2011A001_customerBilltoDesc = new JLabel(); // AZJFRM1C.4055
private boolean textFieldDataHeader001300_AR2011A002_nicknamefocusOn = false; // AZJFRM1C.1580
private JTextField textFieldDataHeader001300_AR2011A002_nickname = new JTextField( 20 ); // AZJFRM1C.4030
private JLabel labelDataHeader001300_AR2011A002_nickname = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescDataHeader001300_AR2011A002_nickname = new JLabel(); // AZJFRM1C.4055
private boolean textFieldDataHeader001400_AR2010A032_customerTypeIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldDataHeader001400_AR2010A032_customerTypeId = new JTextField( 12 ); // AZJFRM1C.4030
private JLabel labelDataHeader001400_AR2010A032_customerTypeId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescDataHeader001400_AR2010A032_customerTypeId = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUDataHeader001400_AR2010A032_customerTypeId = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldDataHeader001500_AR2011A044_defaultLocationfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldDataHeader001500_AR2011A044_defaultLocation = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelDataHeader001500_AR2011A044_defaultLocation = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescDataHeader001500_AR2011A044_defaultLocation = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUDataHeader001500_AR2011A044_defaultLocation = new JButton( "..." ); // AZJFRM1C.4075
private boolean checkBoxDataHeader001600_AR2011N126_isSurchargeSetfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxDataHeader001600_AR2011N126_isSurchargeSet = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelDataHeader001600_AR2011N126_isSurchargeSet = new JLabel(); // AZJFRM1C.7230
private boolean textFieldDataHeader001700_AR2011A014_companyPhone1focusOn = false; // AZJFRM1C.1580
private JTextField textFieldDataHeader001700_AR2011A014_companyPhone1 = new JTextField( 14 ); // AZJFRM1C.4030
private JLabel labelDataHeader001700_AR2011A014_companyPhone1 = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescDataHeader001700_AR2011A014_companyPhone1 = new JLabel(); // AZJFRM1C.4055
private boolean textFieldDataHeader001800_AR2011A016_companyFaxfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldDataHeader001800_AR2011A016_companyFax = new JTextField( 14 ); // AZJFRM1C.4030
private JLabel labelDataHeader001800_AR2011A016_companyFax = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescDataHeader001800_AR2011A016_companyFax = new JLabel(); // AZJFRM1C.4055
private boolean textFieldDataHeader001900_AR2011A023_contactNamefocusOn = false; // AZJFRM1C.1580
private JTextField textFieldDataHeader001900_AR2011A023_contactName = new JTextField( 25 ); // AZJFRM1C.4030
private JLabel labelDataHeader001900_AR2011A023_contactName = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescDataHeader001900_AR2011A023_contactName = new JLabel(); // AZJFRM1C.4055
private JButton DataHeaderEdit = new JButton( "Edit" ); // AZJFRM1C.2515
private JButton DataHeaderDelete = new JButton( "Delete" ); // AZJFRM1C.2530
private JButton DataHeaderAdd = new JButton( "Add" ); // AZJFRM1C.2545
private JButton DataHeaderInsert = new JButton( "Insert" ); // AZJFRM1C.2555
private boolean comboBoxTabAddress001000_AR2011A008_countryIdfocusOn = false; // AZJFRM1C.1580
private JComboBox<String> comboBoxTabAddress001000_AR2011A008_countryId = new JComboBox<>(); // AZJFRM1C.6515
private JLabel labelTabAddress001000_AR2011A008_countryId = new JLabel(); // AZJFRM1C.6530
private JLabel labelDescTabAddress001000_AR2011A008_countryId = new JLabel(); // AZJFRM1C.6545
private boolean textFieldTabAddress001100_AR2011A003_addressLine1focusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress001100_AR2011A003_addressLine1 = new JTextField( 30 ); // AZJFRM1C.4030
private JLabel labelTabAddress001100_AR2011A003_addressLine1 = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress001100_AR2011A003_addressLine1 = new JLabel(); // AZJFRM1C.4055
private boolean textFieldTabAddress001200_AR2011A004_addressLine2focusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress001200_AR2011A004_addressLine2 = new JTextField( 30 ); // AZJFRM1C.4030
private JLabel labelTabAddress001200_AR2011A004_addressLine2 = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress001200_AR2011A004_addressLine2 = new JLabel(); // AZJFRM1C.4055
private boolean textFieldTabAddress001300_AR2011A005_addressLine3focusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress001300_AR2011A005_addressLine3 = new JTextField( 30 ); // AZJFRM1C.4030
private JLabel labelTabAddress001300_AR2011A005_addressLine3 = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress001300_AR2011A005_addressLine3 = new JLabel(); // AZJFRM1C.4055
private boolean textFieldTabAddress001400_AR2011A007_cityfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress001400_AR2011A007_city = new JTextField( 30 ); // AZJFRM1C.4030
private JLabel labelTabAddress001400_AR2011A007_city = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress001400_AR2011A007_city = new JLabel(); // AZJFRM1C.4055
private boolean comboBoxTabAddress001500_AR2011A009_countryStateIdfocusOn = false; // AZJFRM1C.1580
private JComboBox<String> comboBoxTabAddress001500_AR2011A009_countryStateId = new JComboBox<>(); // AZJFRM1C.6515
private JLabel labelTabAddress001500_AR2011A009_countryStateId = new JLabel(); // AZJFRM1C.6530
private JLabel labelDescTabAddress001500_AR2011A009_countryStateId = new JLabel(); // AZJFRM1C.6545
private boolean textFieldTabAddress001600_AR2011A011_postalCodefocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress001600_AR2011A011_postalCode = new JTextField( 12 ); // AZJFRM1C.4030
private JLabel labelTabAddress001600_AR2011A011_postalCode = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress001600_AR2011A011_postalCode = new JLabel(); // AZJFRM1C.4055
private boolean textFieldTabAddress001700_AR2011A010_cityStateAndZipfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress001700_AR2011A010_cityStateAndZip = new JTextField( 40 ); // AZJFRM1C.4030
private JLabel labelTabAddress001700_AR2011A010_cityStateAndZip = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress001700_AR2011A010_cityStateAndZip = new JLabel(); // AZJFRM1C.4055
private boolean textFieldTabAddress001800_AR2011A035_managerfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress001800_AR2011A035_manager = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabAddress001800_AR2011A035_manager = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress001800_AR2011A035_manager = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabAddress001800_AR2011A035_manager = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabAddress001900_AR2011A020_attentionfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress001900_AR2011A020_attention = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabAddress001900_AR2011A020_attention = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress001900_AR2011A020_attention = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabAddress001900_AR2011A020_attention = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabAddress002000_AR2011A021_contactfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress002000_AR2011A021_contact = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabAddress002000_AR2011A021_contact = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress002000_AR2011A021_contact = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabAddress002000_AR2011A021_contact = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabAddress002100_AR2011A049_salesGroupfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress002100_AR2011A049_salesGroup = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabAddress002100_AR2011A049_salesGroup = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress002100_AR2011A049_salesGroup = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabAddress002100_AR2011A049_salesGroup = new JButton( "..." ); // AZJFRM1C.4075
private boolean radioButtonTabAddress002200_AR2011N077_isActivefocusOn = false; // AZJFRM1C.1580
private ButtonGroup groupACTIVE = new ButtonGroup(); // AZJFRM1C.7025
private JRadioButton radioButtonTabAddress002200_AR2011N077_isActive = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabAddress002200_AR2011N077_isActive = new JLabel(); // AZJFRM1C.7065
private boolean radioButtonTabAddress002300_AR2011N078_isInActivefocusOn = false; // AZJFRM1C.1580
private JRadioButton radioButtonTabAddress002300_AR2011N078_isInActive = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabAddress002300_AR2011N078_isInActive = new JLabel(); // AZJFRM1C.7065
private boolean radioButtonTabAddress002400_AR2011N079_isVoidfocusOn = false; // AZJFRM1C.1580
private JRadioButton radioButtonTabAddress002400_AR2011N079_isVoid = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabAddress002400_AR2011N079_isVoid = new JLabel(); // AZJFRM1C.7065
private boolean textFieldTabAddress002500_AR2011A028_invoiceEmailfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress002500_AR2011A028_invoiceEmail = new JTextField( 50 ); // AZJFRM1C.4030
private JLabel labelTabAddress002500_AR2011A028_invoiceEmail = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress002500_AR2011A028_invoiceEmail = new JLabel(); // AZJFRM1C.4055
private boolean textFieldTabAddress002600_AR2011A027_certificationEmailfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress002600_AR2011A027_certificationEmail = new JTextField( 50 ); // AZJFRM1C.4030
private JLabel labelTabAddress002600_AR2011A027_certificationEmail = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress002600_AR2011A027_certificationEmail = new JLabel(); // AZJFRM1C.4055
private boolean textFieldTabAddress002700_AR2011A029_statementEmailfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress002700_AR2011A029_statementEmail = new JTextField( 50 ); // AZJFRM1C.4030
private JLabel labelTabAddress002700_AR2011A029_statementEmail = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress002700_AR2011A029_statementEmail = new JLabel(); // AZJFRM1C.4055
private boolean textFieldTabAddress002800_AR2011A048_packageTypeIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress002800_AR2011A048_packageTypeId = new JTextField( 12 ); // AZJFRM1C.4030
private JLabel labelTabAddress002800_AR2011A048_packageTypeId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress002800_AR2011A048_packageTypeId = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabAddress002800_AR2011A048_packageTypeId = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabAddress002900_AR2011A031_packagingTypeIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress002900_AR2011A031_packagingTypeId = new JTextField( 20 ); // AZJFRM1C.4030
private JLabel labelTabAddress002900_AR2011A031_packagingTypeId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress002900_AR2011A031_packagingTypeId = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabAddress002900_AR2011A031_packagingTypeId = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabAddress003000_AR2011A032_unitOfPricefocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress003000_AR2011A032_unitOfPrice = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabAddress003000_AR2011A032_unitOfPrice = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress003000_AR2011A032_unitOfPrice = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabAddress003000_AR2011A032_unitOfPrice = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabAddress003100_AR2011A060_priceListIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress003100_AR2011A060_priceListId = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabAddress003100_AR2011A060_priceListId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress003100_AR2011A060_priceListId = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabAddress003100_AR2011A060_priceListId = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabAddress003200_AR2011A045_arTermsIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabAddress003200_AR2011A045_arTermsId = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabAddress003200_AR2011A045_arTermsId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabAddress003200_AR2011A045_arTermsId = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabAddress003200_AR2011A045_arTermsId = new JButton( "..." ); // AZJFRM1C.4075
private JButton TabAddressEdit = new JButton( "Edit" ); // AZJFRM1C.2515
private JButton TabAddressDelete = new JButton( "Delete" ); // AZJFRM1C.2530
private JButton TabAddressAdd = new JButton( "Add" ); // AZJFRM1C.2545
private JButton TabAddressInsert = new JButton( "Insert" ); // AZJFRM1C.2555
private boolean dateChooserTabDetails001000_AR2011N000_customerSincefocusOn = false; // AZJFRM1C.1580
private riseDateChooser dateChooserTabDetails001000_AR2011N000_customerSince = new riseDateChooser("MM/dd/yy", "##/##/##", '_', false  ); // AZJFRM1C.6035
private JLabel labelTabDetails001000_AR2011N000_customerSince = new JLabel();// AZJFRM1C.6050
private boolean textFieldTabDetails001100_AR2011A055_customerLevelIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabDetails001100_AR2011A055_customerLevelId = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabDetails001100_AR2011A055_customerLevelId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabDetails001100_AR2011A055_customerLevelId = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabDetails001100_AR2011A055_customerLevelId = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabDetails001200_AR2011A054_customerGroupIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabDetails001200_AR2011A054_customerGroupId = new JTextField( 20 ); // AZJFRM1C.4030
private JLabel labelTabDetails001200_AR2011A054_customerGroupId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabDetails001200_AR2011A054_customerGroupId = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabDetails001200_AR2011A054_customerGroupId = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabDetails001300_AR2011A056_customerClassIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabDetails001300_AR2011A056_customerClassId = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabDetails001300_AR2011A056_customerClassId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabDetails001300_AR2011A056_customerClassId = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabDetails001300_AR2011A056_customerClassId = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabDetails001400_AR2011A061_salesTerritoryIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabDetails001400_AR2011A061_salesTerritoryId = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabDetails001400_AR2011A061_salesTerritoryId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabDetails001400_AR2011A061_salesTerritoryId = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabDetails001400_AR2011A061_salesTerritoryId = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabDetails001500_AR2011A062_salesTaxfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabDetails001500_AR2011A062_salesTax = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabDetails001500_AR2011A062_salesTax = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabDetails001500_AR2011A062_salesTax = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabDetails001500_AR2011A062_salesTax = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabDetails001600_AR2011A063_taxExemptIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabDetails001600_AR2011A063_taxExemptId = new JTextField( 12 ); // AZJFRM1C.4030
private JLabel labelTabDetails001600_AR2011A063_taxExemptId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabDetails001600_AR2011A063_taxExemptId = new JLabel(); // AZJFRM1C.4055
private boolean textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowancefocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance = new JTextField( 8 ); // AZJFRM1C.5215
private JLabel labelTabDetails001700_AR2011N216_qtyDiscrepancyAllowance = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabDetails001700_AR2011N216_qtyDiscrepancyAllowance = new JLabel(); // AZJFRM1C.5240
private boolean textFieldTabDetails001800_AR2011N160_statementDaysfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabDetails001800_AR2011N160_statementDays = new JTextField( 4 ); // AZJFRM1C.5215
private JLabel labelTabDetails001800_AR2011N160_statementDays = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabDetails001800_AR2011N160_statementDays = new JLabel(); // AZJFRM1C.5240
private boolean checkBoxTabDetails001900_AR2011N135_isPoRequiredfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabDetails001900_AR2011N135_isPoRequired = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabDetails001900_AR2011N135_isPoRequired = new JLabel(); // AZJFRM1C.7230
private boolean textFieldTabDetails002000_AR2011A058_blanketPofocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabDetails002000_AR2011A058_blanketPo = new JTextField( 20 ); // AZJFRM1C.4030
private JLabel labelTabDetails002000_AR2011A058_blanketPo = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabDetails002000_AR2011A058_blanketPo = new JLabel(); // AZJFRM1C.4055
private boolean textFieldTabDetails002100_AR2011N054_quotesGoodForDaysfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabDetails002100_AR2011N054_quotesGoodForDays = new JTextField( 4 ); // AZJFRM1C.5215
private JLabel labelTabDetails002100_AR2011N054_quotesGoodForDays = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabDetails002100_AR2011N054_quotesGoodForDays = new JLabel(); // AZJFRM1C.5240
private boolean labelTabDetails002200_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabDetails002200_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean textFieldTabDetails002300_AR2011N110_quoteFollowUpDaysfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabDetails002300_AR2011N110_quoteFollowUpDays = new JTextField( 4 ); // AZJFRM1C.5215
private JLabel labelTabDetails002300_AR2011N110_quoteFollowUpDays = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabDetails002300_AR2011N110_quoteFollowUpDays = new JLabel(); // AZJFRM1C.5240
private boolean labelTabDetails002400_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabDetails002400_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean textFieldTabDetails002500_AR2011N055_retentionYearsfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabDetails002500_AR2011N055_retentionYears = new JTextField( 3 ); // AZJFRM1C.5215
private JLabel labelTabDetails002500_AR2011N055_retentionYears = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabDetails002500_AR2011N055_retentionYears = new JLabel(); // AZJFRM1C.5240
private boolean checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePosfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabDetails002600_AR2011N194_isIgnoreDuplicatePos = new JLabel(); // AZJFRM1C.7230
private boolean labelTabDetails002700_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabDetails002700_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotalfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal = new JLabel(); // AZJFRM1C.7230
private JButton TabDetailsEdit = new JButton( "Edit" ); // AZJFRM1C.2515
private JButton TabDetailsDelete = new JButton( "Delete" ); // AZJFRM1C.2530
private JButton TabDetailsAdd = new JButton( "Add" ); // AZJFRM1C.2545
private JButton TabDetailsInsert = new JButton( "Insert" ); // AZJFRM1C.2555
private boolean checkBoxTabBilling001000_AR2011N177_isWasteTreatmentfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling001000_AR2011N177_isWasteTreatment = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling001000_AR2011N177_isWasteTreatment = new JLabel(); // AZJFRM1C.7230
private boolean labelTabBilling001100_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabBilling001100_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabBilling001200_AR2011N176_isEnergyChargefocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling001200_AR2011N176_isEnergyCharge = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling001200_AR2011N176_isEnergyCharge = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling001300_AR2011N071_isPriceReviewfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling001300_AR2011N071_isPriceReview = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling001300_AR2011N071_isPriceReview = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling001400_AR2011N223_isOePriceCheckfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling001400_AR2011N223_isOePriceCheck = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling001400_AR2011N223_isOePriceCheck = new JLabel(); // AZJFRM1C.7230
private boolean textFieldTabBilling001500_AR2011N173_priceVarianceAllowancefocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabBilling001500_AR2011N173_priceVarianceAllowance = new JTextField( 8 ); // AZJFRM1C.5215
private JLabel labelTabBilling001500_AR2011N173_priceVarianceAllowance = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabBilling001500_AR2011N173_priceVarianceAllowance = new JLabel(); // AZJFRM1C.5240
private boolean checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefaultfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault = new JLabel(); // AZJFRM1C.7230
private boolean labelTabBilling001700_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabBilling001700_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean textFieldTabBilling001800_AR2011N105_customerInvoiceMinimumfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum = new JTextField( 9 ); // AZJFRM1C.5215
private JLabel labelTabBilling001800_AR2011N105_customerInvoiceMinimum = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabBilling001800_AR2011N105_customerInvoiceMinimum = new JLabel(); // AZJFRM1C.5240
private boolean checkBoxTabBilling001900_AR2011N127_isNoPriceOkfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling001900_AR2011N127_isNoPriceOk = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling001900_AR2011N127_isNoPriceOk = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling002000_AR2011N191_isBillPartialShipmentsfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling002000_AR2011N191_isBillPartialShipments = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling002000_AR2011N191_isBillPartialShipments = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling002100_AR2011N192_isBillMultipleCertsfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling002100_AR2011N192_isBillMultipleCerts = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPSfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling002200_AR2011N057_isPrintPriceOnPS = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling002300_AR2011N218_isEmailInvoicesfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling002300_AR2011N218_isEmailInvoices = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling002300_AR2011N218_isEmailInvoices = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmailfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling002400_AR2011N190_isOneInvoicePerEmail = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoicefocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmationfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling002600_AR2011N098_isSendPriceConfirmation = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling002700_AR2011N118_isGroupedInvoicefocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling002700_AR2011N118_isGroupedInvoice = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling002700_AR2011N118_isGroupedInvoice = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling002800_AR2011N120_isBatchInvoicefocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling002800_AR2011N120_isBatchInvoice = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling002800_AR2011N120_isBatchInvoice = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoicefocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling002900_AR2011N193_isShowExpediteOnInvoice = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparatelyfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrderfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrderfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder = new JLabel(); // AZJFRM1C.7230
private JButton TabBillingEdit = new JButton( "Edit" ); // AZJFRM1C.2515
private JButton TabBillingDelete = new JButton( "Delete" ); // AZJFRM1C.2530
private JButton TabBillingAdd = new JButton( "Add" ); // AZJFRM1C.2545
private JButton TabBillingInsert = new JButton( "Insert" ); // AZJFRM1C.2555
private boolean textFieldTabCredit001000_AR2011A045_arTermsIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCredit001000_AR2011A045_arTermsId = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabCredit001000_AR2011A045_arTermsId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabCredit001000_AR2011A045_arTermsId = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabCredit001000_AR2011A045_arTermsId = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabCredit001100_AR2011A046_creditLimitIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCredit001100_AR2011A046_creditLimitId = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabCredit001100_AR2011A046_creditLimitId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabCredit001100_AR2011A046_creditLimitId = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabCredit001100_AR2011A046_creditLimitId = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabCredit001200_AR2011N035_creditLimitfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCredit001200_AR2011N035_creditLimit = new JTextField( 7 ); // AZJFRM1C.5215
private JLabel labelTabCredit001200_AR2011N035_creditLimit = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabCredit001200_AR2011N035_creditLimit = new JLabel(); // AZJFRM1C.5240
private boolean textFieldTabCredit001300_AR2011A090_creditStatusfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCredit001300_AR2011A090_creditStatus = new JTextField( 10 ); // AZJFRM1C.4030
private JLabel labelTabCredit001300_AR2011A090_creditStatus = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabCredit001300_AR2011A090_creditStatus = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabCredit001300_AR2011A090_creditStatus = new JButton( "..." ); // AZJFRM1C.4075
private boolean checkBoxTabCredit001400_AR2011N130_isCreditHoldfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabCredit001400_AR2011N130_isCreditHold = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabCredit001400_AR2011N130_isCreditHold = new JLabel(); // AZJFRM1C.7230
private boolean dateChooserTabCredit001500_AR2011N151_creditHoldDatefocusOn = false; // AZJFRM1C.1580
private riseDateChooser dateChooserTabCredit001500_AR2011N151_creditHoldDate = new riseDateChooser("MM/dd/yy", "##/##/##", '_', false  ); // AZJFRM1C.6035
private JLabel labelTabCredit001500_AR2011N151_creditHoldDate = new JLabel();// AZJFRM1C.6050
private boolean labelTabCredit001600_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabCredit001600_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabCredit001700_AR2011N131_isOrderEntryHoldfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabCredit001700_AR2011N131_isOrderEntryHold = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabCredit001700_AR2011N131_isOrderEntryHold = new JLabel(); // AZJFRM1C.7230
private boolean labelTabCredit001800_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabCredit001800_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabCredit001900_AR2011N132_isShippingHoldfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabCredit001900_AR2011N132_isShippingHold = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabCredit001900_AR2011N132_isShippingHold = new JLabel(); // AZJFRM1C.7230
private boolean labelTabCredit002000_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabCredit002000_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabCredit002100_AR2011N133_isAutoCreditHoldfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabCredit002100_AR2011N133_isAutoCreditHold = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabCredit002100_AR2011N133_isAutoCreditHold = new JLabel(); // AZJFRM1C.7230
private boolean labelTabCredit002200_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabCredit002200_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmationfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabCredit002300_AR2011N098_isSendPriceConfirmation = new JLabel(); // AZJFRM1C.7230
private boolean labelTabCredit002400_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabCredit002400_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean textFieldTabCredit002500_AR2011N035_creditLimitfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCredit002500_AR2011N035_creditLimit = new JTextField( 9 ); // AZJFRM1C.5215
private JLabel labelTabCredit002500_AR2011N035_creditLimit = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabCredit002500_AR2011N035_creditLimit = new JLabel(); // AZJFRM1C.5240
private boolean labelTabCredit002600_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabCredit002600_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean textFieldTabCredit002700_AR2011N036_highCreditBalancefocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCredit002700_AR2011N036_highCreditBalance = new JTextField( 9 ); // AZJFRM1C.5215
private JLabel labelTabCredit002700_AR2011N036_highCreditBalance = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabCredit002700_AR2011N036_highCreditBalance = new JLabel(); // AZJFRM1C.5240
private boolean labelTabCredit002800_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabCredit002800_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabCredit002900_AR2011N135_isPoRequiredfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabCredit002900_AR2011N135_isPoRequired = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabCredit002900_AR2011N135_isPoRequired = new JLabel(); // AZJFRM1C.7230
private boolean labelTabCredit003000_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabCredit003000_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean textFieldTabCredit003100_AR2011A058_blanketPofocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCredit003100_AR2011A058_blanketPo = new JTextField( 20 ); // AZJFRM1C.4030
private JLabel labelTabCredit003100_AR2011A058_blanketPo = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabCredit003100_AR2011A058_blanketPo = new JLabel(); // AZJFRM1C.4055
private boolean labelTabCredit003200_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabCredit003200_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean textFieldTabCredit003300_AR2011N054_quotesGoodForDaysfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCredit003300_AR2011N054_quotesGoodForDays = new JTextField( 4 ); // AZJFRM1C.5215
private JLabel labelTabCredit003300_AR2011N054_quotesGoodForDays = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabCredit003300_AR2011N054_quotesGoodForDays = new JLabel(); // AZJFRM1C.5240
private boolean labelTabCredit003400_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabCredit003400_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabCredit003500_AR2011N091_isCreditApplicationSignedfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabCredit003500_AR2011N091_isCreditApplicationSigned = new JLabel(); // AZJFRM1C.7230
private boolean textFieldTabCredit003600_AR2011A018_currencyIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCredit003600_AR2011A018_currencyId = new JTextField( 3 ); // AZJFRM1C.4030
private JLabel labelTabCredit003600_AR2011A018_currencyId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabCredit003600_AR2011A018_currencyId = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabCredit003600_AR2011A018_currencyId = new JButton( "..." ); // AZJFRM1C.4075
private boolean textFieldTabCredit003700_AR2011A059_federalTaxIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCredit003700_AR2011A059_federalTaxId = new JTextField( 30 ); // AZJFRM1C.4030
private JLabel labelTabCredit003700_AR2011A059_federalTaxId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabCredit003700_AR2011A059_federalTaxId = new JLabel(); // AZJFRM1C.4055
private boolean textFieldTabCredit003800_AR2011A063_taxExemptIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCredit003800_AR2011A063_taxExemptId = new JTextField( 30 ); // AZJFRM1C.4030
private JLabel labelTabCredit003800_AR2011A063_taxExemptId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabCredit003800_AR2011A063_taxExemptId = new JLabel(); // AZJFRM1C.4055
private JButton TabCreditEdit = new JButton( "Edit" ); // AZJFRM1C.2515
private JButton TabCreditDelete = new JButton( "Delete" ); // AZJFRM1C.2530
private JButton TabCreditAdd = new JButton( "Add" ); // AZJFRM1C.2545
private JButton TabCreditInsert = new JButton( "Insert" ); // AZJFRM1C.2555
private boolean checkBoxTabQuality001000_AR2011N128_isAllowWoItemListfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabQuality001000_AR2011N128_isAllowWoItemList = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabQuality001000_AR2011N128_isAllowWoItemList = new JLabel(); // AZJFRM1C.7230
private boolean labelTabQuality001100_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality001100_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabQuality001200_AR2011N080_isReviewfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabQuality001200_AR2011N080_isReview = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabQuality001200_AR2011N080_isReview = new JLabel(); // AZJFRM1C.7230
private boolean labelTabQuality001300_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality001300_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabQuality001400_AR2011N116_isSkipQualityReviewfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabQuality001400_AR2011N116_isSkipQualityReview = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabQuality001400_AR2011N116_isSkipQualityReview = new JLabel(); // AZJFRM1C.7230
private boolean labelTabQuality001500_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality001500_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabQuality001600_AR2011N117_isSkipContractReviewfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabQuality001600_AR2011N117_isSkipContractReview = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabQuality001600_AR2011N117_isSkipContractReview = new JLabel(); // AZJFRM1C.7230
private boolean labelTabQuality001700_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality001700_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItemfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem = new JLabel(); // AZJFRM1C.7230
private boolean labelTabQuality001900_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality001900_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabQuality002000_AR2011N082_isNadcapfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabQuality002000_AR2011N082_isNadcap = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabQuality002000_AR2011N082_isNadcap = new JLabel(); // AZJFRM1C.7230
private boolean labelTabQuality002100_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality002100_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabQuality002200_AR2011N043_isCertifyfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabQuality002200_AR2011N043_isCertify = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabQuality002200_AR2011N043_isCertify = new JLabel(); // AZJFRM1C.7230
private boolean labelTabQuality002300_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality002300_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabQuality002400_AR2011N115_isLotControlfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabQuality002400_AR2011N115_isLotControl = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabQuality002400_AR2011N115_isLotControl = new JLabel(); // AZJFRM1C.7230
private boolean labelTabQuality002500_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality002500_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabQuality002600_AR2011N129_isQualityHoldfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabQuality002600_AR2011N129_isQualityHold = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabQuality002600_AR2011N129_isQualityHold = new JLabel(); // AZJFRM1C.7230
private boolean labelTabQuality002700_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality002700_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean textFieldTabQuality002800_AR2011N049_turnaroundDaysfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabQuality002800_AR2011N049_turnaroundDays = new JTextField( 3 ); // AZJFRM1C.5215
private JLabel labelTabQuality002800_AR2011N049_turnaroundDays = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabQuality002800_AR2011N049_turnaroundDays = new JLabel(); // AZJFRM1C.5240
private boolean labelTabQuality002900_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality002900_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean textFieldTabQuality003000_AR2011A037_priorityfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabQuality003000_AR2011A037_priority = new JTextField( 3 ); // AZJFRM1C.4030
private JLabel labelTabQuality003000_AR2011A037_priority = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabQuality003000_AR2011A037_priority = new JLabel(); // AZJFRM1C.4055
private boolean labelTabQuality003100_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality003100_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean textFieldTabQuality003200_AR2011A033_productionSortOrderfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabQuality003200_AR2011A033_productionSortOrder = new JTextField( 3 ); // AZJFRM1C.4030
private JLabel labelTabQuality003200_AR2011A033_productionSortOrder = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabQuality003200_AR2011A033_productionSortOrder = new JLabel(); // AZJFRM1C.4055
private boolean labelTabQuality003300_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality003300_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabQuality003400_AR2011N195_isEmailCertificationsfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabQuality003400_AR2011N195_isEmailCertifications = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabQuality003400_AR2011N195_isEmailCertifications = new JLabel(); // AZJFRM1C.7230
private boolean labelTabQuality003500_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality003500_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabQuality003600_AR2011N119_isDoNotEtchfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabQuality003600_AR2011N119_isDoNotEtch = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabQuality003600_AR2011N119_isDoNotEtch = new JLabel(); // AZJFRM1C.7230
private boolean labelTabQuality003700_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabQuality003700_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomerfocusOn = false; // AZJFRM1C.1580
private ButtonGroup groupSCRAP = new ButtonGroup(); // AZJFRM1C.7025
private JRadioButton radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabQuality003800_AR2011N155_isReturnScrapToCustomer = new JLabel(); // AZJFRM1C.7065
private boolean radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturerfocusOn = false; // AZJFRM1C.1580
private JRadioButton radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabQuality003900_AR2011N156_isReturnScrapToManufacturer = new JLabel(); // AZJFRM1C.7065
private boolean radioButtonTabQuality004000_AR2011N157_isDisposeOfScrapfocusOn = false; // AZJFRM1C.1580
private JRadioButton radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabQuality004000_AR2011N157_isDisposeOfScrap = new JLabel(); // AZJFRM1C.7065
private JButton TabQualityEdit = new JButton( "Edit" ); // AZJFRM1C.2515
private JButton TabQualityDelete = new JButton( "Delete" ); // AZJFRM1C.2530
private JButton TabQualityAdd = new JButton( "Add" ); // AZJFRM1C.2545
private JButton TabQualityInsert = new JButton( "Insert" ); // AZJFRM1C.2555
private boolean checkBoxTabCustQuality001000_AR2011N043_isCertifyfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabCustQuality001000_AR2011N043_isCertify = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabCustQuality001000_AR2011N043_isCertify = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOefocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe = new JLabel(); // AZJFRM1C.7230
private boolean textFieldTabCustQuality001200_AR2011N049_turnaroundDaysfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCustQuality001200_AR2011N049_turnaroundDays = new JTextField( 3 ); // AZJFRM1C.5215
private JLabel labelTabCustQuality001200_AR2011N049_turnaroundDays = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabCustQuality001200_AR2011N049_turnaroundDays = new JLabel(); // AZJFRM1C.5240
private boolean textFieldTabCustQuality001300_AR2011A037_priorityfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCustQuality001300_AR2011A037_priority = new JTextField( 3 ); // AZJFRM1C.4030
private JLabel labelTabCustQuality001300_AR2011A037_priority = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabCustQuality001300_AR2011A037_priority = new JLabel(); // AZJFRM1C.4055
private boolean textFieldTabCustQuality001400_AR2011A033_productionSortOrderfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCustQuality001400_AR2011A033_productionSortOrder = new JTextField( 3 ); // AZJFRM1C.4030
private JLabel labelTabCustQuality001400_AR2011A033_productionSortOrder = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabCustQuality001400_AR2011A033_productionSortOrder = new JLabel(); // AZJFRM1C.4055
private boolean checkBoxTabCustQuality001500_AR2011N195_isEmailCertificationsfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabCustQuality001500_AR2011N195_isEmailCertifications = new JLabel(); // AZJFRM1C.7230
private boolean textFieldTabCustQuality001600_AR2011N145_htSampleSizefocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCustQuality001600_AR2011N145_htSampleSize = new JTextField( 3 ); // AZJFRM1C.5215
private JLabel labelTabCustQuality001600_AR2011N145_htSampleSize = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabCustQuality001600_AR2011N145_htSampleSize = new JLabel(); // AZJFRM1C.5240
private boolean textFieldTabCustQuality001700_AR2011N146_zincSampleSizefocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCustQuality001700_AR2011N146_zincSampleSize = new JTextField( 3 ); // AZJFRM1C.5215
private JLabel labelTabCustQuality001700_AR2011N146_zincSampleSize = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabCustQuality001700_AR2011N146_zincSampleSize = new JLabel(); // AZJFRM1C.5240
private boolean checkBoxTabCustQuality001800_AR2011N147_isSendSamplesfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabCustQuality001800_AR2011N147_isSendSamples = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabCustQuality001800_AR2011N147_isSendSamples = new JLabel(); // AZJFRM1C.7230
private boolean checkBoxTabCustQuality001900_AR2011N148_isSendMountsfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabCustQuality001900_AR2011N148_isSendMounts = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabCustQuality001900_AR2011N148_isSendMounts = new JLabel(); // AZJFRM1C.7230
private boolean textFieldTabCustQuality002000_AR2011N171_quantityPerBoxfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCustQuality002000_AR2011N171_quantityPerBox = new JTextField( 9 ); // AZJFRM1C.5215
private JLabel labelTabCustQuality002000_AR2011N171_quantityPerBox = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabCustQuality002000_AR2011N171_quantityPerBox = new JLabel(); // AZJFRM1C.5240
private boolean textFieldTabCustQuality002100_AR2011N170_boxesPerPalletfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCustQuality002100_AR2011N170_boxesPerPallet = new JTextField( 9 ); // AZJFRM1C.5215
private JLabel labelTabCustQuality002100_AR2011N170_boxesPerPallet = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabCustQuality002100_AR2011N170_boxesPerPallet = new JLabel(); // AZJFRM1C.5240
private boolean textFieldTabCustQuality002200_AR2011N172_lbsPerPalletfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabCustQuality002200_AR2011N172_lbsPerPallet = new JTextField( 9 ); // AZJFRM1C.5215
private JLabel labelTabCustQuality002200_AR2011N172_lbsPerPallet = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabCustQuality002200_AR2011N172_lbsPerPallet = new JLabel(); // AZJFRM1C.5240
private JButton TabCustQualityEdit = new JButton( "Edit" ); // AZJFRM1C.2515
private JButton TabCustQualityDelete = new JButton( "Delete" ); // AZJFRM1C.2530
private JButton TabCustQualityAdd = new JButton( "Add" ); // AZJFRM1C.2545
private JButton TabCustQualityInsert = new JButton( "Insert" ); // AZJFRM1C.2555
private boolean textFieldTabChargeLimit001000_AR2411C001_customerBilltoIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabChargeLimit001000_AR2411C001_customerBilltoId = new JTextField( 4 ); // AZJFRM1C.3525
private JLabel labelTabChargeLimit001000_AR2411C001_customerBilltoId = new JLabel(); // AZJFRM1C.3540
private JLabel labelDescTabChargeLimit001000_AR2411C001_customerBilltoId = new JLabel(); // AZJFRM1C.3555
private JButton buttonLUTabChargeLimit001000_AR2411C001_customerBilltoId = new JButton( "..." ); // AZJFRM1C.3570
lookupAll scrollTabChargeLimit001200=new lookupAll( "AR", "2411", "SCROLL", AR2411.MASTER_index," 1=0 AND ", hashCode() );// AZJFRM1C.8080
private JButton TabChargeLimitEdit = new JButton( "Edit" ); // AZJFRM1C.2515
private JButton TabChargeLimitDelete = new JButton( "Delete" ); // AZJFRM1C.2530
private JButton TabChargeLimitAdd = new JButton( "Add" ); // AZJFRM1C.2545
private JButton TabChargeLimitInsert = new JButton( "Insert" ); // AZJFRM1C.2555
private boolean textFieldTabPriceIncrease001000_AR2011A060_priceListIdfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabPriceIncrease001000_AR2011A060_priceListId = new JTextField( 6 ); // AZJFRM1C.4030
private JLabel labelTabPriceIncrease001000_AR2011A060_priceListId = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabPriceIncrease001000_AR2011A060_priceListId = new JLabel(); // AZJFRM1C.4055
private JButton buttonLUTabPriceIncrease001000_AR2011A060_priceListId = new JButton( "..." ); // AZJFRM1C.4075
private boolean checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePricesfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabPriceIncrease001100_AR2011N138_isIncreasePrices = new JLabel(); // AZJFRM1C.7230
private boolean textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValuefocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue = new JTextField( 8 ); // AZJFRM1C.5215
private JLabel labelTabPriceIncrease001200_AR2011N162_unitPriceChangeValue = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabPriceIncrease001200_AR2011N162_unitPriceChangeValue = new JLabel(); // AZJFRM1C.5240
private boolean radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercentfocusOn = false; // AZJFRM1C.1580
private ButtonGroup groupUNIT_IN = new ButtonGroup(); // AZJFRM1C.7025
private JRadioButton radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent = new JLabel(); // AZJFRM1C.7065
private boolean radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjustfocusOn = false; // AZJFRM1C.1580
private JRadioButton radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust = new JLabel(); // AZJFRM1C.7065
private boolean radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSetfocusOn = false; // AZJFRM1C.1580
private JRadioButton radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet = new JLabel(); // AZJFRM1C.7065
private boolean textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValuefocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue = new JTextField( 8 ); // AZJFRM1C.5215
private JLabel labelTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue = new JLabel(); // AZJFRM1C.5240
private boolean radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercentfocusOn = false; // AZJFRM1C.1580
private ButtonGroup groupMIN_IN = new ButtonGroup(); // AZJFRM1C.7025
private JRadioButton radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent = new JLabel(); // AZJFRM1C.7065
private boolean radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjustfocusOn = false; // AZJFRM1C.1580
private JRadioButton radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust = new JLabel(); // AZJFRM1C.7065
private boolean radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSetfocusOn = false; // AZJFRM1C.1580
private JRadioButton radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabPriceIncrease001900_AR2011N197_isChangeMinimumSet = new JLabel(); // AZJFRM1C.7065
private boolean textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValuefocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue = new JTextField( 8 ); // AZJFRM1C.5215
private JLabel labelTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue = new JLabel(); // AZJFRM1C.5230
private JLabel labelDescTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue = new JLabel(); // AZJFRM1C.5240
private boolean radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercentfocusOn = false; // AZJFRM1C.1580
private ButtonGroup groupPO_MIN_IN = new ButtonGroup(); // AZJFRM1C.7025
private JRadioButton radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent = new JLabel(); // AZJFRM1C.7065
private boolean radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjustfocusOn = false; // AZJFRM1C.1580
private JRadioButton radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust = new JLabel(); // AZJFRM1C.7065
private boolean radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSetfocusOn = false; // AZJFRM1C.1580
private JRadioButton radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet = new JRadioButton(); // AZJFRM1C.7050
private JLabel labelTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet = new JLabel(); // AZJFRM1C.7065
private boolean dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDatefocusOn = false; // AZJFRM1C.1580
private riseDateChooser dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate = new riseDateChooser("MM/dd/yy", "##/##/##", '_', false  ); // AZJFRM1C.6035
private JLabel labelTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate = new JLabel();// AZJFRM1C.6050
private boolean checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCodefocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode = new JLabel(); // AZJFRM1C.7230
private boolean labelTabPriceIncrease002600_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabPriceIncrease002600_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePricesfocusOn = false; // AZJFRM1C.1580
private JCheckBox checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices = new JCheckBox(); // AZJFRM1C.7215
private JLabel labelTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices = new JLabel(); // AZJFRM1C.7230
private boolean labelTabPriceIncrease002800_AZ9999A999_universalLabelfocusOn = false; // AZJFRM1C.1580
private JLabel labelTabPriceIncrease002800_AZ9999A999_universalLabel = new JLabel(); // AZJFRM1C.5015
private boolean dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDatefocusOn = false; // AZJFRM1C.1580
private riseDateChooser dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate = new riseDateChooser("MM/dd/yy", "##/##/##", '_', false  ); // AZJFRM1C.6035
private JLabel labelTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate = new JLabel();// AZJFRM1C.6050
private JButton TabPriceIncreaseEdit = new JButton( "Edit" ); // AZJFRM1C.2515
private JButton TabPriceIncreaseDelete = new JButton( "Delete" ); // AZJFRM1C.2530
private JButton TabPriceIncreaseAdd = new JButton( "Add" ); // AZJFRM1C.2545
private JButton TabPriceIncreaseInsert = new JButton( "Insert" ); // AZJFRM1C.2555
lookupAll scrollTabSurCharges001000=new lookupAll( "AR", "2311", "MASTER", AR2311.MASTER_index," 1=0 AND ", hashCode() );// AZJFRM1C.8080
private JButton TabSurChargesEdit = new JButton( "Edit" ); // AZJFRM1C.2515
private JButton TabSurChargesDelete = new JButton( "Delete" ); // AZJFRM1C.2530
private JButton TabSurChargesAdd = new JButton( "Add" ); // AZJFRM1C.2545
private JButton TabSurChargesInsert = new JButton( "Insert" ); // AZJFRM1C.2555
private boolean textFieldTabComment001000_AR2011A001_customerBilltoDescfocusOn = false; // AZJFRM1C.1580
private JTextField textFieldTabComment001000_AR2011A001_customerBilltoDesc = new JTextField( 40 ); // AZJFRM1C.4030
private JLabel labelTabComment001000_AR2011A001_customerBilltoDesc = new JLabel(); // AZJFRM1C.4045
private JLabel labelDescTabComment001000_AR2011A001_customerBilltoDesc = new JLabel(); // AZJFRM1C.4055
private boolean textAreaTabComment001100_AR2011A030_commentBoxfocusOn = false; // AZJFRM1C.1580
private JTextArea textAreaTabComment001100_AR2011A030_commentBox = new JTextArea( 100, 80 ); // AZJFRM1C.4535
private JScrollPane scrollPaneTabComment001100_AR2011A030_commentBox = new JScrollPane( // AZJFRM1C.4550
		textAreaTabComment001100_AR2011A030_commentBox, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS ); // AZJFRM1C.4570
private JLabel labelTabComment001100_AR2011A030_commentBox = new JLabel(); // AZJFRM1C.4585
private JLabel labelDescTabComment001100_AR2011A030_commentBox = new JLabel(); // AZJFRM1C.4600
private boolean textAreaTabComment001200_AR2011A079_billtoBillingNotesfocusOn = false; // AZJFRM1C.1580
private JTextArea textAreaTabComment001200_AR2011A079_billtoBillingNotes = new JTextArea( 100, 80 ); // AZJFRM1C.4535
private JScrollPane scrollPaneTabComment001200_AR2011A079_billtoBillingNotes = new JScrollPane( // AZJFRM1C.4550
		textAreaTabComment001200_AR2011A079_billtoBillingNotes, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS ); // AZJFRM1C.4570
private JLabel labelTabComment001200_AR2011A079_billtoBillingNotes = new JLabel(); // AZJFRM1C.4585
private JLabel labelDescTabComment001200_AR2011A079_billtoBillingNotes = new JLabel(); // AZJFRM1C.4600
private JButton TabCommentEdit = new JButton( "Edit" ); // AZJFRM1C.2515
private JButton TabCommentDelete = new JButton( "Delete" ); // AZJFRM1C.2530
private JButton TabCommentAdd = new JButton( "Add" ); // AZJFRM1C.2545
private JButton TabCommentInsert = new JButton( "Insert" ); // AZJFRM1C.2555
public FocusHelper focusChecker = new FocusHelper(); // AZJFRM00.1075
boolean screenInitialized = false; // AZJFRM00.1090
private void addFocusAdapterTo( JComponent component, FocusAdapter handlesFocus ) {// AZJFRM00.1105
	component.addFocusListener( this ); // AZJFRM00.1120
	component.addFocusListener( handlesFocus ); // AZJFRM00.1135
	addedFocusAdapters.add( handlesFocus ); } // AZJFRM00.1150
private void initComponents() { // AZJFRM00.1165
	setDefaultCloseOperation( JFrame.DISPOSE_ON_CLOSE ); // AZJFRM00.1185
 // AZJFRM2A.170
// AZJFRM2A Screen Object Declaration // AZJFRM2A.200
	javaEditFrame.readData( "AR", "2011", "MASTER" ); // AZJFRM2A.1020
	if ( ! Global.checkSecurity("AZ","1039",new varArray<>( javaEditFrame.C000, javaEditFrame.C001, javaEditFrame.C002 ), javaEditFrame.A039, true ) ) { // AZJFRM2A.1040
		close(); // AZJFRM2A.1060
		return; } // AZJFRM2A.1075
	AR2011 = new beanAR2011(); // AZJFRM2A.1100
	AZ1030 = new beanAZ1030(); // AZJFRM2A.1100
	AR2010 = new beanAR2010(); // AZJFRM2A.1100
	AR2411 = new beanAR2411(); // AZJFRM2A.1100
	AR2311 = new beanAR2311(); // AZJFRM2A.1100
	AZ1030.C000 = "MASTER"; // AZJFRM2A.1120
	if ( screenInitialized ) return; else screenInitialized = true; // AZJFRM2A.1135
	setClosable( ! javaEditFrame.getIsDisableCloseButton() ); setIconifiable( true ); // AZJFRM2A.1155
	setTitle( "Customer BillTo" ); // AZJFRM2A.1170
	if ( javaEditFrame.N022 == 0 || javaEditFrame.N023 == 0 ) setPreferredSize( DimensionCache.find.with( 1101, 801 ) ); // AZJFRM2A.1190
	else setPreferredSize( DimensionCache.find.with( javaEditFrame.N022, javaEditFrame.N023 ) ); // AZJFRM2A.1205
	initLayout(); // AZJFRM2A.1245
	initChrome(); // AZJFRM2A.1260
	initHeader(); // AZJFRM2A.1275
	initTabAddress();// AZJFRM2A.1320
	initTabDetails();// AZJFRM2A.1320
	initTabBilling();// AZJFRM2A.1320
	initTabCredit();// AZJFRM2A.1320
	initTabQuality();// AZJFRM2A.1320
	initTabCustQuality();// AZJFRM2A.1320
	initTabChargeLimit();// AZJFRM2A.1320
	initTabPriceIncrease();// AZJFRM2A.1320
	initTabSurCharges();// AZJFRM2A.1320
	initTabComment();// AZJFRM2A.1320
	wrapUpInit(); // AZJFRM2A.1355
	}// AZJFRM2A.1370
	private void initLayout() {// AZJFRM2A.1385
	DataHeader.setName( "DataHeader" ); // AZJFRM2A.1400
	GroupLayout DataHeaderLayout = new GroupLayout( DataHeader ); // AZJFRM2A.8115
	DataHeader.setLayout( DataHeaderLayout ); // AZJFRM2A.8125
	DataHeaderLayout.setVerticalGroup( DataHeaderLayout.createParallelGroup( GroupLayout.Alignment.LEADING ).addGroup( GroupLayout.Alignment.TRAILING, DataHeaderLayout.createSequentialGroup() // AZJFRM2A.8150
		.addGroup( DataHeaderLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( DataHeaderhpane006001, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addComponent( DataHeaderMisc, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8340
		) ); // AZJFRM2A.8440
	DataHeaderLayout.setHorizontalGroup( DataHeaderLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8460
		.addGroup( DataHeaderLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( DataHeaderhpane006001, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addComponent( DataHeaderMisc, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8655
		); // AZJFRM2A.8755
	DataHeaderhpane006001.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	DataHeaderMisc.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8915
	TabbedPane.setName( "TabbedPane" ); // AZJFRM2A.1445
	DataHeaderScroll.setViewportView( DataHeader ); // AZJFRM2A.1470
	GroupLayout TabAddressLayout = new GroupLayout( TabAddress ); // AZJFRM2A.8115
	TabAddress.setLayout( TabAddressLayout ); // AZJFRM2A.8125
	TabAddressLayout.setVerticalGroup( TabAddressLayout.createParallelGroup( GroupLayout.Alignment.LEADING ).addGroup( GroupLayout.Alignment.TRAILING, TabAddressLayout.createSequentialGroup() // AZJFRM2A.8150
		.addGroup( TabAddressLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabAddresshpane006001, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addGroup( TabAddressLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabAddresshpane006002, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addComponent( TabAddressMisc, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8340
		) ); // AZJFRM2A.8440
	TabAddressLayout.setHorizontalGroup( TabAddressLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8460
		.addGroup( TabAddressLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabAddresshpane006001, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addGroup( TabAddressLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabAddresshpane006002, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addComponent( TabAddressMisc, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8655
		); // AZJFRM2A.8755
	TabAddresshpane006001.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabAddresshpane006002.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabAddressMisc.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8915
	if( Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001000", "TabView" ), false, javaEditFrame) ) // AZJFRM2A.2580
		TabAddressScroll.setViewportView( TabAddress ); // AZJFRM2A.2595
	TabAddressEditable = Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001000", "TabEdit" ), false, javaEditFrame ); // AZJFRM2A.2650
	TabbedPane.addTab( "Address", TabAddressScroll ); // AZJFRM2A.2675
	panelContainer.setPanel( TabAddressScroll, "AR2011TAB001" ); // AZJFRM2A.2690
	TabAddress.addAncestorListener( new AncestorListener() { public void ancestorMoved( AncestorEvent evt ) {} public void ancestorAdded( AncestorEvent evt ) { TabAddressAncestorAdded( evt ); } public void ancestorRemoved( AncestorEvent evt ) { TabAddressAncestorRemoved( evt ); } } ); // AZJFRM2A.2750
	GroupLayout TabDetailsLayout = new GroupLayout( TabDetails ); // AZJFRM2A.8115
	TabDetails.setLayout( TabDetailsLayout ); // AZJFRM2A.8125
	TabDetailsLayout.setVerticalGroup( TabDetailsLayout.createParallelGroup( GroupLayout.Alignment.LEADING ).addGroup( GroupLayout.Alignment.TRAILING, TabDetailsLayout.createSequentialGroup() // AZJFRM2A.8150
		.addGroup( TabDetailsLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabDetailshpane006001, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addComponent( TabDetailsMisc, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8340
		) ); // AZJFRM2A.8440
	TabDetailsLayout.setHorizontalGroup( TabDetailsLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8460
		.addGroup( TabDetailsLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabDetailshpane006001, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addComponent( TabDetailsMisc, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8655
		); // AZJFRM2A.8755
	TabDetailshpane006001.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabDetailsMisc.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8915
	if( Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001100", "TabView" ), false, javaEditFrame) ) // AZJFRM2A.2580
		TabDetailsScroll.setViewportView( TabDetails ); // AZJFRM2A.2595
	TabDetailsEditable = Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001100", "TabEdit" ), false, javaEditFrame ); // AZJFRM2A.2650
	TabbedPane.addTab( "Details", TabDetailsScroll ); // AZJFRM2A.2675
	panelContainer.setPanel( TabDetailsScroll, "AR2011TAB002" ); // AZJFRM2A.2690
	TabDetails.addAncestorListener( new AncestorListener() { public void ancestorMoved( AncestorEvent evt ) {} public void ancestorAdded( AncestorEvent evt ) { TabDetailsAncestorAdded( evt ); } public void ancestorRemoved( AncestorEvent evt ) { TabDetailsAncestorRemoved( evt ); } } ); // AZJFRM2A.2750
	GroupLayout TabBillingLayout = new GroupLayout( TabBilling ); // AZJFRM2A.8115
	TabBilling.setLayout( TabBillingLayout ); // AZJFRM2A.8125
	TabBillingLayout.setVerticalGroup( TabBillingLayout.createParallelGroup( GroupLayout.Alignment.LEADING ).addGroup( GroupLayout.Alignment.TRAILING, TabBillingLayout.createSequentialGroup() // AZJFRM2A.8150
		.addGroup( TabBillingLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabBillinghpane006001, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addComponent( TabBillingMisc, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8340
		) ); // AZJFRM2A.8440
	TabBillingLayout.setHorizontalGroup( TabBillingLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8460
		.addGroup( TabBillingLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabBillinghpane006001, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addComponent( TabBillingMisc, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8655
		); // AZJFRM2A.8755
	TabBillinghpane006001.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabBillingMisc.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8915
	if( Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001200", "TabView" ), false, javaEditFrame) ) // AZJFRM2A.2580
		TabBillingScroll.setViewportView( TabBilling ); // AZJFRM2A.2595
	TabBillingEditable = Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001200", "TabEdit" ), false, javaEditFrame ); // AZJFRM2A.2650
	TabbedPane.addTab( "Billing", TabBillingScroll ); // AZJFRM2A.2675
	panelContainer.setPanel( TabBillingScroll, "AR2011TAB005" ); // AZJFRM2A.2690
	TabBilling.addAncestorListener( new AncestorListener() { public void ancestorMoved( AncestorEvent evt ) {} public void ancestorAdded( AncestorEvent evt ) { TabBillingAncestorAdded( evt ); } public void ancestorRemoved( AncestorEvent evt ) { TabBillingAncestorRemoved( evt ); } } ); // AZJFRM2A.2750
	GroupLayout TabCreditLayout = new GroupLayout( TabCredit ); // AZJFRM2A.8115
	TabCredit.setLayout( TabCreditLayout ); // AZJFRM2A.8125
	TabCreditLayout.setVerticalGroup( TabCreditLayout.createParallelGroup( GroupLayout.Alignment.LEADING ).addGroup( GroupLayout.Alignment.TRAILING, TabCreditLayout.createSequentialGroup() // AZJFRM2A.8150
		.addGroup( TabCreditLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabCredithpane006001, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addComponent( TabCreditMisc, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8340
		) ); // AZJFRM2A.8440
	TabCreditLayout.setHorizontalGroup( TabCreditLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8460
		.addGroup( TabCreditLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabCredithpane006001, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addComponent( TabCreditMisc, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8655
		); // AZJFRM2A.8755
	TabCredithpane006001.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabCreditMisc.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8915
	if( Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001300", "TabView" ), false, javaEditFrame) ) // AZJFRM2A.2580
		TabCreditScroll.setViewportView( TabCredit ); // AZJFRM2A.2595
	TabCreditEditable = Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001300", "TabEdit" ), false, javaEditFrame ); // AZJFRM2A.2650
	TabbedPane.addTab( "Credit", TabCreditScroll ); // AZJFRM2A.2675
	panelContainer.setPanel( TabCreditScroll, "AR2011TAB006" ); // AZJFRM2A.2690
	TabCredit.addAncestorListener( new AncestorListener() { public void ancestorMoved( AncestorEvent evt ) {} public void ancestorAdded( AncestorEvent evt ) { TabCreditAncestorAdded( evt ); } public void ancestorRemoved( AncestorEvent evt ) { TabCreditAncestorRemoved( evt ); } } ); // AZJFRM2A.2750
	GroupLayout TabQualityLayout = new GroupLayout( TabQuality ); // AZJFRM2A.8115
	TabQuality.setLayout( TabQualityLayout ); // AZJFRM2A.8125
	TabQualityLayout.setVerticalGroup( TabQualityLayout.createParallelGroup( GroupLayout.Alignment.LEADING ).addGroup( GroupLayout.Alignment.TRAILING, TabQualityLayout.createSequentialGroup() // AZJFRM2A.8150
		.addGroup( TabQualityLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabQualityhpane006001, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addComponent( TabQualityMisc, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8340
		) ); // AZJFRM2A.8440
	TabQualityLayout.setHorizontalGroup( TabQualityLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8460
		.addGroup( TabQualityLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabQualityhpane006001, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addComponent( TabQualityMisc, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8655
		); // AZJFRM2A.8755
	TabQualityhpane006001.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabQualityMisc.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8915
	if( Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001400", "TabView" ), false, javaEditFrame) ) // AZJFRM2A.2580
		TabQualityScroll.setViewportView( TabQuality ); // AZJFRM2A.2595
	TabQualityEditable = Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001400", "TabEdit" ), false, javaEditFrame ); // AZJFRM2A.2650
	TabbedPane.addTab( "Quality", TabQualityScroll ); // AZJFRM2A.2675
	panelContainer.setPanel( TabQualityScroll, "AR2011TAB003" ); // AZJFRM2A.2690
	TabQuality.addAncestorListener( new AncestorListener() { public void ancestorMoved( AncestorEvent evt ) {} public void ancestorAdded( AncestorEvent evt ) { TabQualityAncestorAdded( evt ); } public void ancestorRemoved( AncestorEvent evt ) { TabQualityAncestorRemoved( evt ); } } ); // AZJFRM2A.2750
	GroupLayout TabCustQualityLayout = new GroupLayout( TabCustQuality ); // AZJFRM2A.8115
	TabCustQuality.setLayout( TabCustQualityLayout ); // AZJFRM2A.8125
	TabCustQualityLayout.setVerticalGroup( TabCustQualityLayout.createParallelGroup( GroupLayout.Alignment.LEADING ).addGroup( GroupLayout.Alignment.TRAILING, TabCustQualityLayout.createSequentialGroup() // AZJFRM2A.8150
		.addGroup( TabCustQualityLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabCustQualityhpane006001, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addComponent( TabCustQualityMisc, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8340
		) ); // AZJFRM2A.8440
	TabCustQualityLayout.setHorizontalGroup( TabCustQualityLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8460
		.addGroup( TabCustQualityLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabCustQualityhpane006001, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addComponent( TabCustQualityMisc, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8655
		); // AZJFRM2A.8755
	TabCustQualityhpane006001.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabCustQualityMisc.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8915
	if( Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001500", "TabView" ), false, javaEditFrame) ) // AZJFRM2A.2580
		TabCustQualityScroll.setViewportView( TabCustQuality ); // AZJFRM2A.2595
	TabCustQualityEditable = Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001500", "TabEdit" ), false, javaEditFrame ); // AZJFRM2A.2650
	TabbedPane.addTab( "Quality", TabCustQualityScroll ); // AZJFRM2A.2675
	panelContainer.setPanel( TabCustQualityScroll, "AR2011TAB009" ); // AZJFRM2A.2690
	TabCustQuality.addAncestorListener( new AncestorListener() { public void ancestorMoved( AncestorEvent evt ) {} public void ancestorAdded( AncestorEvent evt ) { TabCustQualityAncestorAdded( evt ); } public void ancestorRemoved( AncestorEvent evt ) { TabCustQualityAncestorRemoved( evt ); } } ); // AZJFRM2A.2750
	GroupLayout TabChargeLimitLayout = new GroupLayout( TabChargeLimit ); // AZJFRM2A.8115
	TabChargeLimit.setLayout( TabChargeLimitLayout ); // AZJFRM2A.8125
	TabChargeLimitLayout.setVerticalGroup( TabChargeLimitLayout.createParallelGroup( GroupLayout.Alignment.LEADING ).addGroup( GroupLayout.Alignment.TRAILING, TabChargeLimitLayout.createSequentialGroup() // AZJFRM2A.8150
		.addGroup( TabChargeLimitLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabChargeLimithpane006001, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addComponent( TabChargeLimitMisc, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8340
		.addComponent( TabChargeLimitHpaneScroll001200, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8400
		) ); // AZJFRM2A.8440
	TabChargeLimitLayout.setHorizontalGroup( TabChargeLimitLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8460
		.addGroup( TabChargeLimitLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabChargeLimithpane006001, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addComponent( TabChargeLimitMisc, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8655
		.addComponent( TabChargeLimitHpaneScroll001200, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8725
		); // AZJFRM2A.8755
	TabChargeLimithpane006001.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabChargeLimitMisc.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8915
	if( Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001600", "TabView" ), false, javaEditFrame) ) // AZJFRM2A.2580
		TabChargeLimitScroll.setViewportView( TabChargeLimit ); // AZJFRM2A.2595
	TabChargeLimitEditable = Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001600", "TabEdit" ), false, javaEditFrame ); // AZJFRM2A.2650
	TabbedPane.addTab( "Charge Limit", TabChargeLimitScroll ); // AZJFRM2A.2675
	panelContainer.setPanel( TabChargeLimitScroll, "AR2411TABMEN" ); // AZJFRM2A.2690
	TabChargeLimit.addAncestorListener( new AncestorListener() { public void ancestorMoved( AncestorEvent evt ) {} public void ancestorAdded( AncestorEvent evt ) { TabChargeLimitAncestorAdded( evt ); } public void ancestorRemoved( AncestorEvent evt ) { TabChargeLimitAncestorRemoved( evt ); } } ); // AZJFRM2A.2750
	GroupLayout TabPriceIncreaseLayout = new GroupLayout( TabPriceIncrease ); // AZJFRM2A.8115
	TabPriceIncrease.setLayout( TabPriceIncreaseLayout ); // AZJFRM2A.8125
	TabPriceIncreaseLayout.setVerticalGroup( TabPriceIncreaseLayout.createParallelGroup( GroupLayout.Alignment.LEADING ).addGroup( GroupLayout.Alignment.TRAILING, TabPriceIncreaseLayout.createSequentialGroup() // AZJFRM2A.8150
		.addGroup( TabPriceIncreaseLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabPriceIncreasehpane006001, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addGroup( TabPriceIncreaseLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabPriceIncreasehpane006002, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addGroup( TabPriceIncreaseLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabPriceIncreasehpane006003, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addGroup( TabPriceIncreaseLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabPriceIncreasehpane006004, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addComponent( TabPriceIncreaseMisc, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8340
		) ); // AZJFRM2A.8440
	TabPriceIncreaseLayout.setHorizontalGroup( TabPriceIncreaseLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8460
		.addGroup( TabPriceIncreaseLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabPriceIncreasehpane006001, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addGroup( TabPriceIncreaseLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabPriceIncreasehpane006002, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addGroup( TabPriceIncreaseLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabPriceIncreasehpane006003, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addGroup( TabPriceIncreaseLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabPriceIncreasehpane006004, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addComponent( TabPriceIncreaseMisc, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8655
		); // AZJFRM2A.8755
	TabPriceIncreasehpane006001.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabPriceIncreasehpane006002.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabPriceIncreasehpane006003.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabPriceIncreasehpane006004.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabPriceIncreaseMisc.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8915
	if( Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001700", "TabView" ), false, javaEditFrame) ) // AZJFRM2A.2580
		TabPriceIncreaseScroll.setViewportView( TabPriceIncrease ); // AZJFRM2A.2595
	TabPriceIncreaseEditable = Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001700", "TabEdit" ), false, javaEditFrame ); // AZJFRM2A.2650
	TabbedPane.addTab( "Price Increase", TabPriceIncreaseScroll ); // AZJFRM2A.2675
	panelContainer.setPanel( TabPriceIncreaseScroll, "AR2011TAB010" ); // AZJFRM2A.2690
	TabPriceIncrease.addAncestorListener( new AncestorListener() { public void ancestorMoved( AncestorEvent evt ) {} public void ancestorAdded( AncestorEvent evt ) { TabPriceIncreaseAncestorAdded( evt ); } public void ancestorRemoved( AncestorEvent evt ) { TabPriceIncreaseAncestorRemoved( evt ); } } ); // AZJFRM2A.2750
	GroupLayout TabSurChargesLayout = new GroupLayout( TabSurCharges ); // AZJFRM2A.8115
	TabSurCharges.setLayout( TabSurChargesLayout ); // AZJFRM2A.8125
	TabSurChargesLayout.setVerticalGroup( TabSurChargesLayout.createParallelGroup( GroupLayout.Alignment.LEADING ).addGroup( GroupLayout.Alignment.TRAILING, TabSurChargesLayout.createSequentialGroup() // AZJFRM2A.8150
		.addComponent( TabSurChargesMisc, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8340
		.addComponent( TabSurChargesHpaneScroll001000, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8400
		) ); // AZJFRM2A.8440
	TabSurChargesLayout.setHorizontalGroup( TabSurChargesLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8460
		.addComponent( TabSurChargesMisc, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8655
		.addComponent( TabSurChargesHpaneScroll001000, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8725
		); // AZJFRM2A.8755
	TabSurChargesMisc.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8915
	if( Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001800", "TabView" ), false, javaEditFrame) ) // AZJFRM2A.2580
		TabSurChargesScroll.setViewportView( TabSurCharges ); // AZJFRM2A.2595
	TabSurChargesEditable = Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001800", "TabEdit" ), false, javaEditFrame ); // AZJFRM2A.2650
	TabbedPane.addTab( "SurCharges", TabSurChargesScroll ); // AZJFRM2A.2675
	panelContainer.setPanel( TabSurChargesScroll, "AR2311TABMEN" ); // AZJFRM2A.2690
	TabSurCharges.addAncestorListener( new AncestorListener() { public void ancestorMoved( AncestorEvent evt ) {} public void ancestorAdded( AncestorEvent evt ) { TabSurChargesAncestorAdded( evt ); } public void ancestorRemoved( AncestorEvent evt ) { TabSurChargesAncestorRemoved( evt ); } } ); // AZJFRM2A.2750
	GroupLayout TabCommentLayout = new GroupLayout( TabComment ); // AZJFRM2A.8115
	TabComment.setLayout( TabCommentLayout ); // AZJFRM2A.8125
	TabCommentLayout.setVerticalGroup( TabCommentLayout.createParallelGroup( GroupLayout.Alignment.LEADING ).addGroup( GroupLayout.Alignment.TRAILING, TabCommentLayout.createSequentialGroup() // AZJFRM2A.8150
		.addGroup( TabCommentLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabCommenthpane006001, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addGroup( TabCommentLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8240
		.addComponent( TabCommenthpane006002, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8300
		) // AZJFRM2A.8320
		.addComponent( TabCommentMisc, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.8340
		) ); // AZJFRM2A.8440
	TabCommentLayout.setHorizontalGroup( TabCommentLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.8460
		.addGroup( TabCommentLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabCommenthpane006001, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addGroup( TabCommentLayout.createSequentialGroup() // AZJFRM2A.8545
		.addComponent( TabCommenthpane006002, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8605
		.addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.8615
		) // AZJFRM2A.8635
		.addComponent( TabCommentMisc, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2A.8655
		); // AZJFRM2A.8755
	TabCommenthpane006001.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabCommenthpane006002.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8800
	// Set Border // AZJFRM2A.8815
	TabCommentMisc.setLayout( new AbsoluteLayout() ); // AZJFRM2A.8915
	if( Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001900", "TabView" ), false, javaEditFrame) ) // AZJFRM2A.2580
		TabCommentScroll.setViewportView( TabComment ); // AZJFRM2A.2595
	TabCommentEditable = Global.checkSecurity( "AZ", "1439", new varArray<>( "AR", "2011", "MASTER", "001900", "TabEdit" ), false, javaEditFrame ); // AZJFRM2A.2650
	TabbedPane.addTab( "Comment", TabCommentScroll ); // AZJFRM2A.2675
	panelContainer.setPanel( TabCommentScroll, "AR2011TAB050" ); // AZJFRM2A.2690
	TabComment.addAncestorListener( new AncestorListener() { public void ancestorMoved( AncestorEvent evt ) {} public void ancestorAdded( AncestorEvent evt ) { TabCommentAncestorAdded( evt ); } public void ancestorRemoved( AncestorEvent evt ) { TabCommentAncestorRemoved( evt ); } } ); // AZJFRM2A.2750
	ToolBar.setName( "ToolBar" ); // AZJFRM2A.2805
	GroupLayout ToolBarLayout = new GroupLayout( ToolBar ); ToolBar.setLayout( ToolBarLayout ); // AZJFRM2A.2820
	ToolBar.setBorder( BorderFactory.createBevelBorder( BevelBorder.RAISED ) ); // AZJFRM2A.2835
	ToolBarLayout.setHorizontalGroup( ToolBarLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) .addGroup( ToolBarLayout.createSequentialGroup().addComponent( NavigationPanel, 0, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ).addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ).addComponent( RecordControlPanel, 0, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ).addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ).addComponent( CustomButtonPanel, 0, 200, Short.MAX_VALUE ) ) ); // AZJFRM2A.2900
	ToolBarLayout.setVerticalGroup( ToolBarLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) .addComponent( NavigationPanel, 0, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ).addComponent( RecordControlPanel, 0, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ).addComponent( CustomButtonPanel, 0, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) ); // AZJFRM2A.2950
	StatusBar.setBorder( BorderFactory.createEtchedBorder() ); // AZJFRM2A.2975
	StatusBar.setName( "StatusBar" ); // AZJFRM2A.2990
	Status1.setText( "AR2011MASTER( MASTER )" ); // AZJFRM2A.3005
	Status2.setText( "v-07/27/26" ); // AZJFRM2A.3020
	GroupLayout StatusBarLayout = new GroupLayout( StatusBar ); StatusBar.setLayout( StatusBarLayout ); // AZJFRM2A.3040
	StatusBarLayout.setHorizontalGroup( // AZJFRM2A.3050
	StatusBarLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.3060
		.addGroup( StatusBarLayout.createSequentialGroup() .addComponent( Status1, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE ) .addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) .addComponent( StatusSeparator1, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.3100
		.addComponent( Status2, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE ) .addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) .addComponent( StatusSeparator2, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) // AZJFRM2A.3135
		.addComponent( Status3, GroupLayout.PREFERRED_SIZE, 200, GroupLayout.PREFERRED_SIZE ).addPreferredGap( LayoutStyle.ComponentPlacement.UNRELATED, Math.max( 0, javaEditFrame.getFrameWidth() -90 ), Short.MAX_VALUE ).addComponent( StatusSeparator3, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ) .addComponent( Status4, GroupLayout.PREFERRED_SIZE, 150, Short.MAX_VALUE ) ) ); // AZJFRM2A.3180
	StatusBarLayout.setVerticalGroup( // AZJFRM2A.3195
		StatusBarLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2A.3205
		.addGroup( StatusBarLayout.createParallelGroup( GroupLayout.Alignment.LEADING ) .addComponent( Status1, GroupLayout.DEFAULT_SIZE, 23, Short.MAX_VALUE ) .addComponent( StatusSeparator1, GroupLayout.DEFAULT_SIZE, 23, Short.MAX_VALUE ) .addComponent( Status2, GroupLayout.DEFAULT_SIZE, 23, Short.MAX_VALUE ) .addComponent( StatusSeparator2, GroupLayout.DEFAULT_SIZE, 23, Short.MAX_VALUE ) .addComponent( Status3, GroupLayout.DEFAULT_SIZE, 23, Short.MAX_VALUE ) .addComponent( StatusSeparator3, GroupLayout.DEFAULT_SIZE, 23, Short.MAX_VALUE ) .addComponent( Status4, GroupLayout.DEFAULT_SIZE, 23, Short.MAX_VALUE ) ) ); // AZJFRM2A.3290
	CustomButtonPanel.setBorder( new SoftBevelBorder( BevelBorder.LOWERED ) ); // AZJFRM2A.3315
	CustomButtonPanel.setName( "CustomButtonPanel" ); // AZJFRM2A.3330
	CustomButtonPanel.setLayout( new AbsoluteLayout() ); // AZJFRM2A.3345
	NavigationPanel.setBorder( new SoftBevelBorder( BevelBorder.LOWERED));// AZJFRM2A.3370
	NavigationPanel.setName( "NavigationPanel" ); // AZJFRM2A.3385
	NavigationPanel.setLayout( new AbsoluteLayout() ); // AZJFRM2A.3400
	RecordControlPanel.setBorder( new SoftBevelBorder( BevelBorder.LOWERED ) ); // AZJFRM2A.3425
	RecordControlPanel.setName( "RecordControlPanel" ); // AZJFRM2A.3440
	RecordControlPanel.setLayout( new AbsoluteLayout() ); // AZJFRM2A.3450
	setJMenuBar( MenuBar ); // AZJFRM2A.3475
	setMaximizable( true ); setResizable( true ); setAutoscrolls( true ); // AZJFRM2A.3505
	try { setMaximum( true ); } catch ( Exception e ) { } // AZJFRM2A.3520
	GroupLayout layout = new GroupLayout( getContentPane() ); getContentPane().setLayout( layout ); // AZJFRM2A.3540
	layout.setHorizontalGroup( layout.createParallelGroup( GroupLayout.Alignment.LEADING ).addComponent( DataHeaderScroll, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ).addComponent( StatusBar, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ).addGroup( layout.createSequentialGroup().addContainerGap().addComponent( ToolBar, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ).addContainerGap()).addComponent( TabbedPane, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) ); // AZJFRM2A.3605
	layout.setVerticalGroup( layout.createParallelGroup( GroupLayout.Alignment.LEADING ).addGroup( layout.createSequentialGroup().addComponent( DataHeaderScroll, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ).addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.3665
		.addComponent( TabbedPane, 80, 547, Short.MAX_VALUE ).addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ) // AZJFRM2A.3685
		.addComponent( ToolBar, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE, GroupLayout.PREFERRED_SIZE ).addPreferredGap( LayoutStyle.ComponentPlacement.RELATED ).addComponent( StatusBar, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE ) ) ); // AZJFRM2A.3720
	} // AZJFRM2A.3735
	private void initChrome() { // AZJFRM2A.3750
	addInternalFrameListener( new InternalFrameListener() { // AZJFRM2A.3765
		public void internalFrameActivated( InternalFrameEvent evt ) { repaint_screen( true ); } // AZJFRM2A.3780
		public void internalFrameClosed( InternalFrameEvent evt ) { close(); } // AZJFRM2A.3790
		public void internalFrameClosing( InternalFrameEvent evt ) { closeAction(); } // AZJFRM2A.3800
		public void internalFrameDeactivated( InternalFrameEvent evt ) {} // AZJFRM2A.3810
		public void internalFrameDeiconified( InternalFrameEvent evt ) {} // AZJFRM2A.3820
		public void internalFrameIconified( InternalFrameEvent evt ) {} // AZJFRM2A.3830
		public void internalFrameOpened( InternalFrameEvent evt ) {} } ); // AZJFRM2A.3840
	// AZJFRM2B.150
	// AZJFRM2B Screen Object Declaration // AZJFRM2B.180
		String featureId = "", featureId2 = ""; // AZJFRM2B.210
	ActionListener frameButtonDispatch = new ActionListener() { // AZJFRM2B.4515
		public void actionPerformed( ActionEvent evt ) { // AZJFRM2B.4530
			Object pressee = evt.getSource(); // AZJFRM2B.4545
			if ( pressee.equals( null ) ) { return; } // AZJFRM2B.4560
			else if ( pressee.equals( AR2011MASTER001100_Button ) ) { // AZJFRM2B.4730
				FIRST_RECORD( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( AR2011MASTER001200_Button ) ) { // AZJFRM2B.4730
				PREVIOUS_RECORD( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( AR2011MASTER001300_Button ) ) { // AZJFRM2B.4730
				NEXT_RECORD( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( AR2011MASTER001400_Button ) ) { // AZJFRM2B.4730
				LAST_RECORD( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( AR2011MASTER001600_Button ) ) { // AZJFRM2B.4730
				ADD_RECORD( true ); } // AZJFRM2B.4755
			else if ( pressee.equals( AR2011MASTER001700_Button ) ) { // AZJFRM2B.4730
				SAVE_RECORD( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( AR2011MASTER001800_Button ) ) { // AZJFRM2B.4730
				NOTES( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( AR2011MASTER001900_Button ) ) { // AZJFRM2B.4730
				TRACE( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Print ) ) { // AZJFRM2B.4730
				OUTPUT( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Preview ) ) { // AZJFRM2B.4730
				PREVIEW( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Browse ) ) { // AZJFRM2B.4730
				BROWSER( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Debug ) ) { // AZJFRM2B.4730
				DEBUGGER( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Exit ) ) { // AZJFRM2B.4730
				QUIT_PROGRAM( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( New ) ) { // AZJFRM2B.4730
				ADD_RECORD( true ); } // AZJFRM2B.4755
			else if ( pressee.equals( Save ) ) { // AZJFRM2B.4730
				SAVE_RECORD( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Abandon ) ) { // AZJFRM2B.4730
				ABORT_EDIT( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( First ) ) { // AZJFRM2B.4730
				FIRST_RECORD( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Previous ) ) { // AZJFRM2B.4730
				PREVIOUS_RECORD( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Next ) ) { // AZJFRM2B.4730
				NEXT_RECORD( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Last ) ) { // AZJFRM2B.4730
				LAST_RECORD( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Find_Links ) ) { // AZJFRM2B.4730
				FIND_LINKS( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Module ) ) { // AZJFRM2B.4730
				HELP( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Program ) ) { // AZJFRM2B.4730
				HELP( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Field ) ) { // AZJFRM2B.4730
				HELP( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( Topics ) ) { // AZJFRM2B.4730
				HELP( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( About ) ) { // AZJFRM2B.4730
				EMPTY( evt ); } // AZJFRM2B.4755
			else if ( pressee.equals( AR2011MASTER004300_Button ) ) { // AZJFRM2B.4730
				SHOW_MESSAGE_EDITOR( evt ); } // AZJFRM2B.4755
	}	}; // AZJFRM2B.1100
	AR2011MASTER001100_Button.setEnabled( true ); // AZJFRM2B.3055
	AR2011MASTER001100_Button.setVisible( true ); // AZJFRM2B.3120
	AR2011MASTER001100_Button.setToolTipText( "First" ); // AZJFRM2B.3135
	AR2011MASTER001100_Button.setName( "AR2011MASTER001100_Button" ); // AZJFRM2B.3145
	AR2011MASTER001100_Button.setPreferredSize( DimensionCache.find.with( 24, 24 ) ); // AZJFRM2B.3160
	AR2011MASTER001100_Button.addActionListener( frameButtonDispatch ); // AZJFRM2B.3175
	if ( Global.checkSecurity( "AZ", "1339", new varArray<>( "AR", "2011", "MASTER", "001100" ), false, javaEditFrame ) ) // AZJFRM2B.3190
		NavigationPanel.add( AR2011MASTER001100_Button, new AbsoluteConstraints( 0, 3, -1, -1 ) ); // AZJFRM2B.3210
	AR2011MASTER001200_Button.setEnabled( true ); // AZJFRM2B.3055
	AR2011MASTER001200_Button.setVisible( true ); // AZJFRM2B.3120
	AR2011MASTER001200_Button.setToolTipText( "Previous" ); // AZJFRM2B.3135
	AR2011MASTER001200_Button.setName( "AR2011MASTER001200_Button" ); // AZJFRM2B.3145
	AR2011MASTER001200_Button.setPreferredSize( DimensionCache.find.with( 24, 24 ) ); // AZJFRM2B.3160
	AR2011MASTER001200_Button.addActionListener( frameButtonDispatch ); // AZJFRM2B.3175
	if ( Global.checkSecurity( "AZ", "1339", new varArray<>( "AR", "2011", "MASTER", "001200" ), false, javaEditFrame ) ) // AZJFRM2B.3190
		NavigationPanel.add( AR2011MASTER001200_Button, new AbsoluteConstraints( 24, 3, -1, -1 ) ); // AZJFRM2B.3210
	AR2011MASTER001300_Button.setEnabled( true ); // AZJFRM2B.3055
	AR2011MASTER001300_Button.setVisible( true ); // AZJFRM2B.3120
	AR2011MASTER001300_Button.setToolTipText( "Next" ); // AZJFRM2B.3135
	AR2011MASTER001300_Button.setName( "AR2011MASTER001300_Button" ); // AZJFRM2B.3145
	AR2011MASTER001300_Button.setPreferredSize( DimensionCache.find.with( 24, 24 ) ); // AZJFRM2B.3160
	AR2011MASTER001300_Button.addActionListener( frameButtonDispatch ); // AZJFRM2B.3175
	if ( Global.checkSecurity( "AZ", "1339", new varArray<>( "AR", "2011", "MASTER", "001300" ), false, javaEditFrame ) ) // AZJFRM2B.3190
		NavigationPanel.add( AR2011MASTER001300_Button, new AbsoluteConstraints( 48, 3, -1, -1 ) ); // AZJFRM2B.3210
	AR2011MASTER001400_Button.setEnabled( true ); // AZJFRM2B.3055
	AR2011MASTER001400_Button.setVisible( true ); // AZJFRM2B.3120
	AR2011MASTER001400_Button.setToolTipText( "Last" ); // AZJFRM2B.3135
	AR2011MASTER001400_Button.setName( "AR2011MASTER001400_Button" ); // AZJFRM2B.3145
	AR2011MASTER001400_Button.setPreferredSize( DimensionCache.find.with( 24, 24 ) ); // AZJFRM2B.3160
	AR2011MASTER001400_Button.addActionListener( frameButtonDispatch ); // AZJFRM2B.3175
	if ( Global.checkSecurity( "AZ", "1339", new varArray<>( "AR", "2011", "MASTER", "001400" ), false, javaEditFrame ) ) // AZJFRM2B.3190
		NavigationPanel.add( AR2011MASTER001400_Button, new AbsoluteConstraints( 72, 3, -1, -1 ) ); // AZJFRM2B.3210
	AR2011MASTER001600_Button.setEnabled( true ); // AZJFRM2B.3055
	AR2011MASTER001600_Button.setVisible( true ); // AZJFRM2B.3120
	AR2011MASTER001600_Button.setToolTipText( "New" ); // AZJFRM2B.3135
	AR2011MASTER001600_Button.setName( "AR2011MASTER001600_Button" ); // AZJFRM2B.3145
	AR2011MASTER001600_Button.setPreferredSize( DimensionCache.find.with( 48, 24 ) ); // AZJFRM2B.3160
	AR2011MASTER001600_Button.addActionListener( frameButtonDispatch ); // AZJFRM2B.3175
	if ( Global.checkSecurity( "AZ", "1339", new varArray<>( "AR", "2011", "MASTER", "001600" ), false, javaEditFrame ) ) // AZJFRM2B.3190
		RecordControlPanel.add( AR2011MASTER001600_Button, new AbsoluteConstraints( 0, 3, -1, -1 ) ); // AZJFRM2B.3210
	AR2011MASTER001700_Button.setEnabled( true ); // AZJFRM2B.3055
	AR2011MASTER001700_Button.setVisible( true ); // AZJFRM2B.3120
	AR2011MASTER001700_Button.setToolTipText( "Save" ); // AZJFRM2B.3135
	AR2011MASTER001700_Button.setName( "AR2011MASTER001700_Button" ); // AZJFRM2B.3145
	AR2011MASTER001700_Button.setPreferredSize( DimensionCache.find.with( 48, 24 ) ); // AZJFRM2B.3160
	AR2011MASTER001700_Button.addActionListener( frameButtonDispatch ); // AZJFRM2B.3175
	if ( Global.checkSecurity( "AZ", "1339", new varArray<>( "AR", "2011", "MASTER", "001700" ), false, javaEditFrame ) ) // AZJFRM2B.3190
		RecordControlPanel.add( AR2011MASTER001700_Button, new AbsoluteConstraints( 50, 3, -1, -1 ) ); // AZJFRM2B.3210
	AR2011MASTER001800_Button.setEnabled( true ); // AZJFRM2B.3055
	AR2011MASTER001800_Button.setVisible( true ); // AZJFRM2B.3120
	AR2011MASTER001800_Button.setToolTipText( "Notes" ); // AZJFRM2B.3135
	AR2011MASTER001800_Button.setName( "AR2011MASTER001800_Button" ); // AZJFRM2B.3145
	AR2011MASTER001800_Button.setPreferredSize( DimensionCache.find.with( 48, 24 ) ); // AZJFRM2B.3160
	AR2011MASTER001800_Button.addActionListener( frameButtonDispatch ); // AZJFRM2B.3175
	if ( Global.checkSecurity( "AZ", "1339", new varArray<>( "AR", "2011", "MASTER", "001800" ), false, javaEditFrame ) ) // AZJFRM2B.3190
		RecordControlPanel.add( AR2011MASTER001800_Button, new AbsoluteConstraints( 100, 3, -1, -1 ) ); // AZJFRM2B.3210
	AR2011MASTER001900_Button.setEnabled( true ); // AZJFRM2B.3055
	AR2011MASTER001900_Button.setVisible( true ); // AZJFRM2B.3120
	AR2011MASTER001900_Button.setToolTipText( "Trace" ); // AZJFRM2B.3135
	AR2011MASTER001900_Button.setName( "AR2011MASTER001900_Button" ); // AZJFRM2B.3145
	AR2011MASTER001900_Button.setPreferredSize( DimensionCache.find.with( 48, 24 ) ); // AZJFRM2B.3160
	AR2011MASTER001900_Button.addActionListener( frameButtonDispatch ); // AZJFRM2B.3175
	if ( Global.checkSecurity( "AZ", "1339", new varArray<>( "AR", "2011", "MASTER", "001900" ), false, javaEditFrame ) ) // AZJFRM2B.3190
		RecordControlPanel.add( AR2011MASTER001900_Button, new AbsoluteConstraints( 150, 3, -1, -1 ) ); // AZJFRM2B.3210
	File.setText( "File" ); File.setName( "File" ); // AZJFRM2B.3545
	File.setMnemonic( 'F' ); // AZJFRM2B.3560
	MenuBar.add( File ); // AZJFRM2B.3575
	Print.setText( "Print" ); Print.setName( "Print" ); // AZJFRM2B.4030
	Print.setMnemonic( 'P' ); // AZJFRM2B.4115
	Print.setAccelerator( KeyStroke.getKeyStroke( 'P', KeyEvent.CTRL_DOWN_MASK + 0 ) ); // AZJFRM2B.4145
	Print.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	File.add( Print ); // AZJFRM2B.4185
	Preview.setText( "Print Preview" ); Preview.setName( "Preview" ); // AZJFRM2B.4030
	Preview.setMnemonic( 'P' ); // AZJFRM2B.4115
	Preview.setAccelerator( KeyStroke.getKeyStroke( 'P', KeyEvent.CTRL_DOWN_MASK + KeyEvent.SHIFT_DOWN_MASK + 0 ) ); // AZJFRM2B.4145
	Preview.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	File.add( Preview ); // AZJFRM2B.4185
	Browse.setText( "Browse  Ctl+Shift+B" ); Browse.setName( "Browse" ); // AZJFRM2B.4030
	Browse.setMnemonic( 'B' ); // AZJFRM2B.4115
	Browse.setAccelerator( KeyStroke.getKeyStroke( 'B', KeyEvent.CTRL_DOWN_MASK + KeyEvent.SHIFT_DOWN_MASK + 0 ) ); // AZJFRM2B.4145
	Browse.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	File.add( Browse ); // AZJFRM2B.4185
	Debug.setText( "Debug" ); Debug.setName( "Debug" ); // AZJFRM2B.4030
	Debug.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	File.add( Debug ); // AZJFRM2B.4185
	Exit.setText( "Exit" ); Exit.setName( "Exit" ); // AZJFRM2B.4030
	Exit.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	File.add( Exit ); // AZJFRM2B.4185
	Edit.setText( "Edit" ); Edit.setName( "Edit" ); // AZJFRM2B.3545
	Edit.setMnemonic( 'E' ); // AZJFRM2B.3560
	MenuBar.add( Edit ); // AZJFRM2B.3575
	Edit.add( editScreenSettings ); editScreenSettings.setName( "editScreenSettings" ); editScreenSettings.setAccelerator( KeyStroke.getKeyStroke('S', KeyEvent.ALT_DOWN_MASK + 0 ) ); // AZJFRM2B.3595
	editScreenSettings.addActionListener( new ActionListener() { public void actionPerformed( ActionEvent evt ) { Global.launchEditSettings( "AR", "2011", "MASTER" ); } } ); // AZJFRM2B.3610
	New.setText( "New Record" ); New.setName( "New" ); // AZJFRM2B.4030
	New.setMnemonic( 'N' ); // AZJFRM2B.4115
	New.setAccelerator( KeyStroke.getKeyStroke( 'N', KeyEvent.CTRL_DOWN_MASK + 0 ) ); // AZJFRM2B.4145
	New.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	Edit.add( New ); // AZJFRM2B.4185
	Save.setText( "Save Record" ); Save.setName( "Save" ); // AZJFRM2B.4030
	Save.setMnemonic( 'S' ); // AZJFRM2B.4115
	Save.setAccelerator( KeyStroke.getKeyStroke( 'S', KeyEvent.CTRL_DOWN_MASK + 0 ) ); // AZJFRM2B.4145
	Save.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	Edit.add( Save ); // AZJFRM2B.4185
	Abandon.setText( "Abandon Changes" ); Abandon.setName( "Abandon" ); // AZJFRM2B.4030
	Abandon.setMnemonic( KeyboardMap.map.mnemonic( KeyPressIntention.CLOSE_EDITOR ) ); // AZJFRM2B.4060
	Abandon.setAccelerator( KeyboardMap.map.keystroke( KeyPressIntention.CLOSE_EDITOR ) ); // AZJFRM2B.4080
	Abandon.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	Edit.add( Abandon ); // AZJFRM2B.4185
	Record.setText( "Record" ); Record.setName( "Record" ); // AZJFRM2B.3545
	Record.setMnemonic( 'R' ); // AZJFRM2B.3560
	MenuBar.add( Record ); // AZJFRM2B.3575
	First.setText( "First" ); First.setName( "First" ); // AZJFRM2B.4030
	First.setMnemonic( 'F' ); // AZJFRM2B.4115
	First.setAccelerator( KeyStroke.getKeyStroke( 'F', KeyEvent.CTRL_DOWN_MASK + KeyEvent.SHIFT_DOWN_MASK + 0 ) ); // AZJFRM2B.4145
	First.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	Record.add( First ); // AZJFRM2B.4185
	Previous.setText( "Previous" ); Previous.setName( "Previous" ); // AZJFRM2B.4030
	Previous.setMnemonic( 'P' ); // AZJFRM2B.4115
	Previous.setAccelerator( KeyStroke.getKeyStroke( 'P', KeyEvent.CTRL_DOWN_MASK + KeyEvent.SHIFT_DOWN_MASK + 0 ) ); // AZJFRM2B.4145
	Previous.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	Record.add( Previous ); // AZJFRM2B.4185
	Next.setText( "Next" ); Next.setName( "Next" ); // AZJFRM2B.4030
	Next.setMnemonic( 'N' ); // AZJFRM2B.4115
	Next.setAccelerator( KeyStroke.getKeyStroke( 'N', KeyEvent.CTRL_DOWN_MASK + KeyEvent.SHIFT_DOWN_MASK + 0 ) ); // AZJFRM2B.4145
	Next.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	Record.add( Next ); // AZJFRM2B.4185
	Last.setText( "Last" ); Last.setName( "Last" ); // AZJFRM2B.4030
	Last.setMnemonic( 'L' ); // AZJFRM2B.4115
	Last.setAccelerator( KeyStroke.getKeyStroke( 'L', KeyEvent.CTRL_DOWN_MASK + KeyEvent.SHIFT_DOWN_MASK + 0 ) ); // AZJFRM2B.4145
	Last.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	Record.add( Last ); // AZJFRM2B.4185
	Find_Links.setText( "Find Links" ); Find_Links.setName( "Find_Links" ); // AZJFRM2B.4030
	Find_Links.setMnemonic( 'F' ); // AZJFRM2B.4115
	Find_Links.setAccelerator( KeyStroke.getKeyStroke( 'F', KeyEvent.CTRL_DOWN_MASK + 0 ) ); // AZJFRM2B.4145
	Find_Links.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	Record.add( Find_Links ); // AZJFRM2B.4185
	Help.setText( "Help" ); Help.setName( "Help" ); // AZJFRM2B.3545
	Help.setMnemonic( 'H' ); // AZJFRM2B.3560
	MenuBar.add( Help ); // AZJFRM2B.3575
	Module.setText( "Module" ); Module.setName( "Module" ); // AZJFRM2B.4030
	Module.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	Help.add( Module ); // AZJFRM2B.4185
	Program.setText( "Program" ); Program.setName( "Program" ); // AZJFRM2B.4030
	Program.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	Help.add( Program ); // AZJFRM2B.4185
	Field.setText( "Field" ); Field.setName( "Field" ); // AZJFRM2B.4030
	Field.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	Help.add( Field ); // AZJFRM2B.4185
	Topics.setText( "Help Topics" ); Topics.setName( "Topics" ); // AZJFRM2B.4030
	Topics.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	Help.add( Topics ); // AZJFRM2B.4185
	About.setText( "About" ); About.setName( "About" ); // AZJFRM2B.4030
	About.setMnemonic( 'A' ); // AZJFRM2B.4115
	About.setAccelerator( KeyStroke.getKeyStroke( 'A', KeyEvent.CTRL_DOWN_MASK + KeyEvent.SHIFT_DOWN_MASK + 0 ) ); // AZJFRM2B.4145
	About.addActionListener( frameButtonDispatch ); // AZJFRM2B.4170
	Help.add( About ); // AZJFRM2B.4185
	AR2011MASTER004300_Button.setEnabled( true ); // AZJFRM2B.3055
	AR2011MASTER004300_Button.setVisible( true ); // AZJFRM2B.3120
	AR2011MASTER004300_Button.setToolTipText( "Edit Messages" ); // AZJFRM2B.3135
	AR2011MASTER004300_Button.setName( "AR2011MASTER004300_Button" ); // AZJFRM2B.3145
	AR2011MASTER004300_Button.setPreferredSize( DimensionCache.find.with( 50, 24 ) ); // AZJFRM2B.3160
	AR2011MASTER004300_Button.addActionListener( frameButtonDispatch ); // AZJFRM2B.3175
	if ( Global.checkSecurity( "AZ", "1339", new varArray<>( "AR", "2011", "MASTER", "004300" ), false, javaEditFrame ) ) // AZJFRM2B.3190
		CustomButtonPanel.add( AR2011MASTER004300_Button, new AbsoluteConstraints( 1, 3, -1, -1 ) ); // AZJFRM2B.3210
 // AZJFRM2C.185
// AZJFRM2C Get Required Objects for screen // AZJFRM2C.200
	} // AZJFRM2C.275
	private void initHeader() { // AZJFRM2C.290
	JComponent currComponent; String featureId; // AZJFRM2C.305
	MouseAdapterForBrFrame mouseClickListener = new MouseAdapterForBrFrame(); // AZJFRM2C.320
	mouseAdapters.add( mouseClickListener ); // AZJFRM2C.335
	textFieldDataHeader001000_AR2011C000_customerId.setDocument( new limitInputDocument( 8 ) ); // AZJFRM2C.1404
	textFieldDataHeader001000_AR2011C000_customerId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldDataHeader001000_AR2011C000_customerId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldDataHeader001000_AR2011C000_customerId.isVisible() ) // AZJFRM2C.1816
		DataHeaderhpane006001.add( textFieldDataHeader001000_AR2011C000_customerId, new AbsoluteConstraints( // AZJFRM2C.1828
				10 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUDataHeader001000_AR2011C000_customerId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUDataHeader001000_AR2011C000_customerId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Customer ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUDataHeader001000_AR2011C000_customerId( evt ); } } ); // AZJFRM2C.4195
		buttonLUDataHeader001000_AR2011C000_customerId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	DataHeaderhpane006001.add( currComponent, new AbsoluteConstraints( 10 *Global.fontWidth+textFieldDataHeader001000_AR2011C000_customerId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 1 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelDataHeader001000_AR2011C000_customerId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelDataHeader001000_AR2011C000_customerId.setName( "labelDataHeader001000_AR2011C000_customerId" ); // AZJFRM2C.2250
	labelDataHeader001000_AR2011C000_customerId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelDataHeader001000_AR2011C000_customerId.setText( "Customer" );// AZJFRM2C.2385
	labelDataHeader001000_AR2011C000_customerId.setSize( 8 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelDataHeader001000_AR2011C000_customerId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "C000" ); // AZJFRM2C.2450
	labelDataHeader001000_AR2011C000_customerId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	DataHeaderhpane006001.add( labelDataHeader001000_AR2011C000_customerId, new AbsoluteConstraints( // AZJFRM2C.2505
			10 *Global.fontWidth - labelDataHeader001000_AR2011C000_customerId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			8 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescDataHeader001000_AR2011C000_customerId.setName( "labelDescDataHeader001000_AR2011C000_customerId" ); // AZJFRM2C.2820
	labelDescDataHeader001000_AR2011C000_customerId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2905
	DataHeaderhpane006001.add( labelDescDataHeader001000_AR2011C000_customerId, new AbsoluteConstraints( 10 *Global.fontWidth+textFieldDataHeader001000_AR2011C000_customerId.getPreferredSize().width + dataDescMargin( 0 ) +0, 1 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescDataHeader001000_AR2011C000_customerId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.3000
	textFieldDataHeader001100_AR2011C001_customerBilltoId.setDocument( new limitInputDocument( 6 ) ); // AZJFRM2C.1404
	textFieldDataHeader001100_AR2011C001_customerBilltoId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldDataHeader001100_AR2011C001_customerBilltoId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldDataHeader001100_AR2011C001_customerBilltoId.isVisible() ) // AZJFRM2C.1816
		DataHeaderhpane006001.add( textFieldDataHeader001100_AR2011C001_customerBilltoId, new AbsoluteConstraints( // AZJFRM2C.1828
				12 *Global.fontWidth +0, // AZJFRM2C.1840
				2 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUDataHeader001100_AR2011C001_customerBilltoId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUDataHeader001100_AR2011C001_customerBilltoId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Customer BillTo ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUDataHeader001100_AR2011C001_customerBilltoId( evt ); } } ); // AZJFRM2C.4195
		buttonLUDataHeader001100_AR2011C001_customerBilltoId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	DataHeaderhpane006001.add( currComponent, new AbsoluteConstraints( 12 *Global.fontWidth+textFieldDataHeader001100_AR2011C001_customerBilltoId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 2 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelDataHeader001100_AR2011C001_customerBilltoId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelDataHeader001100_AR2011C001_customerBilltoId.setName( "labelDataHeader001100_AR2011C001_customerBilltoId" ); // AZJFRM2C.2250
	labelDataHeader001100_AR2011C001_customerBilltoId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelDataHeader001100_AR2011C001_customerBilltoId.setText( "BillTo" );// AZJFRM2C.2385
	labelDataHeader001100_AR2011C001_customerBilltoId.setSize( 6 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelDataHeader001100_AR2011C001_customerBilltoId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "C001" ); // AZJFRM2C.2450
	labelDataHeader001100_AR2011C001_customerBilltoId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	DataHeaderhpane006001.add( labelDataHeader001100_AR2011C001_customerBilltoId, new AbsoluteConstraints( // AZJFRM2C.2505
			12 *Global.fontWidth - labelDataHeader001100_AR2011C001_customerBilltoId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			2 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			6 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldDataHeader001200_AR2011A001_customerBilltoDesc.setDocument( new limitInputDocument( 90 ) ); // AZJFRM2C.1404
	textFieldDataHeader001200_AR2011A001_customerBilltoDesc.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldDataHeader001200_AR2011A001_customerBilltoDesc.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldDataHeader001200_AR2011A001_customerBilltoDesc.isVisible() ) // AZJFRM2C.1816
		DataHeaderhpane006001.add( textFieldDataHeader001200_AR2011A001_customerBilltoDesc, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				2 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	featureId = "NICKNAME"; // AZJFRM2C.1368
	labelDataHeader001300_AR2011A002_nickname.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.1378
	textFieldDataHeader001300_AR2011A002_nickname.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.1384
	textFieldDataHeader001300_AR2011A002_nickname.setDocument( new limitInputDocument( 20 ) ); // AZJFRM2C.1404
	textFieldDataHeader001300_AR2011A002_nickname.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldDataHeader001300_AR2011A002_nickname.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldDataHeader001300_AR2011A002_nickname.isVisible() ) // AZJFRM2C.1816
		DataHeaderhpane006001.add( textFieldDataHeader001300_AR2011A002_nickname, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelDataHeader001300_AR2011A002_nickname.setName( "labelDataHeader001300_AR2011A002_nickname" ); // AZJFRM2C.2250
	featureId = "NICKNAME"; // AZJFRM2C.2275
	labelDataHeader001300_AR2011A002_nickname.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.2300
	labelDataHeader001300_AR2011A002_nickname.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelDataHeader001300_AR2011A002_nickname.setText( "Nickname" );// AZJFRM2C.2385
	labelDataHeader001300_AR2011A002_nickname.setSize( 8 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelDataHeader001300_AR2011A002_nickname, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A002" ); // AZJFRM2C.2450
	labelDataHeader001300_AR2011A002_nickname.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	DataHeaderhpane006001.add( labelDataHeader001300_AR2011A002_nickname, new AbsoluteConstraints( // AZJFRM2C.2505
			11 *Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			8 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldDataHeader001400_AR2010A032_customerTypeId.setDocument( new limitInputDocument( 12 ) ); // AZJFRM2C.1404
	textFieldDataHeader001400_AR2010A032_customerTypeId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldDataHeader001400_AR2010A032_customerTypeId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldDataHeader001400_AR2010A032_customerTypeId.isVisible() ) // AZJFRM2C.1816
		DataHeaderhpane006001.add( textFieldDataHeader001400_AR2010A032_customerTypeId, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				4 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUDataHeader001400_AR2010A032_customerTypeId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUDataHeader001400_AR2010A032_customerTypeId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Customer Type ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUDataHeader001400_AR2010A032_customerTypeId( evt ); } } ); // AZJFRM2C.4195
		buttonLUDataHeader001400_AR2010A032_customerTypeId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	DataHeaderhpane006001.add( currComponent, new AbsoluteConstraints( 25 *Global.fontWidth+textFieldDataHeader001400_AR2010A032_customerTypeId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 4 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelDataHeader001400_AR2010A032_customerTypeId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelDataHeader001400_AR2010A032_customerTypeId.setName( "labelDataHeader001400_AR2010A032_customerTypeId" ); // AZJFRM2C.2250
	labelDataHeader001400_AR2010A032_customerTypeId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelDataHeader001400_AR2010A032_customerTypeId.setText( "Type" );// AZJFRM2C.2385
	labelDataHeader001400_AR2010A032_customerTypeId.setSize( 4 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelDataHeader001400_AR2010A032_customerTypeId, // AZJFRM2C.2430
		beanAR2010.bdkModuleId, beanAR2010.bdkTableId, "A032" ); // AZJFRM2C.2450
	labelDataHeader001400_AR2010A032_customerTypeId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	DataHeaderhpane006001.add( labelDataHeader001400_AR2010A032_customerTypeId, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelDataHeader001400_AR2010A032_customerTypeId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			4 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			4 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldDataHeader001500_AR2011A044_defaultLocation.setDocument( new limitInputDocument( 6 ) ); // AZJFRM2C.1404
	textFieldDataHeader001500_AR2011A044_defaultLocation.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldDataHeader001500_AR2011A044_defaultLocation.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldDataHeader001500_AR2011A044_defaultLocation.isVisible() ) // AZJFRM2C.1816
		DataHeaderhpane006001.add( textFieldDataHeader001500_AR2011A044_defaultLocation, new AbsoluteConstraints( // AZJFRM2C.1828
				90 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelDataHeader001500_AR2011A044_defaultLocation.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelDataHeader001500_AR2011A044_defaultLocation.setName( "labelDataHeader001500_AR2011A044_defaultLocation" ); // AZJFRM2C.2250
	labelDataHeader001500_AR2011A044_defaultLocation.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelDataHeader001500_AR2011A044_defaultLocation.setText( "Location" );// AZJFRM2C.2385
	labelDataHeader001500_AR2011A044_defaultLocation.setSize( 8 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelDataHeader001500_AR2011A044_defaultLocation, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A044" ); // AZJFRM2C.2450
	labelDataHeader001500_AR2011A044_defaultLocation.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	DataHeaderhpane006001.add( labelDataHeader001500_AR2011A044_defaultLocation, new AbsoluteConstraints( // AZJFRM2C.2505
			90 *Global.fontWidth - labelDataHeader001500_AR2011A044_defaultLocation.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			8 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxDataHeader001600_AR2011N126_isSurchargeSet.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxDataHeader001600_AR2011N126_isSurchargeSet.setPreferredSize( sizeToReflect( checkBoxDataHeader001600_AR2011N126_isSurchargeSet.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxDataHeader001600_AR2011N126_isSurchargeSet.isVisible() ) // AZJFRM2C.1816
		DataHeaderhpane006001.add( checkBoxDataHeader001600_AR2011N126_isSurchargeSet, new AbsoluteConstraints( // AZJFRM2C.1828
				116 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxDataHeader001600_AR2011N126_isSurchargeSet.getPreferredSize().height, checkBoxDataHeader001600_AR2011N126_isSurchargeSet.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelDataHeader001600_AR2011N126_isSurchargeSet.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelDataHeader001600_AR2011N126_isSurchargeSet.setName( "labelDataHeader001600_AR2011N126_isSurchargeSet" ); // AZJFRM2C.2250
	labelDataHeader001600_AR2011N126_isSurchargeSet.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelDataHeader001600_AR2011N126_isSurchargeSet.setText( "Surcharges Set" );// AZJFRM2C.2385
	labelDataHeader001600_AR2011N126_isSurchargeSet.setSize( 14 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelDataHeader001600_AR2011N126_isSurchargeSet, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N126" ); // AZJFRM2C.2450
	labelDataHeader001600_AR2011N126_isSurchargeSet.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	DataHeaderhpane006001.add( labelDataHeader001600_AR2011N126_isSurchargeSet, new AbsoluteConstraints( // AZJFRM2C.2505
			116 *Global.fontWidth - labelDataHeader001600_AR2011N126_isSurchargeSet.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			14 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldDataHeader001700_AR2011A014_companyPhone1.setDocument( new limitInputDocument( 20 ) ); // AZJFRM2C.1404
	textFieldDataHeader001700_AR2011A014_companyPhone1.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldDataHeader001700_AR2011A014_companyPhone1.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldDataHeader001700_AR2011A014_companyPhone1.isVisible() ) // AZJFRM2C.1816
		DataHeaderhpane006001.add( textFieldDataHeader001700_AR2011A014_companyPhone1, new AbsoluteConstraints( // AZJFRM2C.1828
				90 *Global.fontWidth +0, // AZJFRM2C.1840
				2 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelDataHeader001700_AR2011A014_companyPhone1.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelDataHeader001700_AR2011A014_companyPhone1.setName( "labelDataHeader001700_AR2011A014_companyPhone1" ); // AZJFRM2C.2250
	labelDataHeader001700_AR2011A014_companyPhone1.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelDataHeader001700_AR2011A014_companyPhone1.setText( "Phone" );// AZJFRM2C.2385
	labelDataHeader001700_AR2011A014_companyPhone1.setSize( 5 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelDataHeader001700_AR2011A014_companyPhone1, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A014" ); // AZJFRM2C.2450
	labelDataHeader001700_AR2011A014_companyPhone1.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	DataHeaderhpane006001.add( labelDataHeader001700_AR2011A014_companyPhone1, new AbsoluteConstraints( // AZJFRM2C.2505
			90 *Global.fontWidth - labelDataHeader001700_AR2011A014_companyPhone1.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			2 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			5 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldDataHeader001800_AR2011A016_companyFax.setDocument( new limitInputDocument( 20 ) ); // AZJFRM2C.1404
	textFieldDataHeader001800_AR2011A016_companyFax.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldDataHeader001800_AR2011A016_companyFax.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldDataHeader001800_AR2011A016_companyFax.isVisible() ) // AZJFRM2C.1816
		DataHeaderhpane006001.add( textFieldDataHeader001800_AR2011A016_companyFax, new AbsoluteConstraints( // AZJFRM2C.1828
				90 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelDataHeader001800_AR2011A016_companyFax.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelDataHeader001800_AR2011A016_companyFax.setName( "labelDataHeader001800_AR2011A016_companyFax" ); // AZJFRM2C.2250
	labelDataHeader001800_AR2011A016_companyFax.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelDataHeader001800_AR2011A016_companyFax.setText( "Fax" );// AZJFRM2C.2385
	labelDataHeader001800_AR2011A016_companyFax.setSize( 3 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelDataHeader001800_AR2011A016_companyFax, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A016" ); // AZJFRM2C.2450
	labelDataHeader001800_AR2011A016_companyFax.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	DataHeaderhpane006001.add( labelDataHeader001800_AR2011A016_companyFax, new AbsoluteConstraints( // AZJFRM2C.2505
			90 *Global.fontWidth - labelDataHeader001800_AR2011A016_companyFax.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			3 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldDataHeader001900_AR2011A023_contactName.setDocument( new limitInputDocument( 30 ) ); // AZJFRM2C.1404
	textFieldDataHeader001900_AR2011A023_contactName.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldDataHeader001900_AR2011A023_contactName.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldDataHeader001900_AR2011A023_contactName.isVisible() ) // AZJFRM2C.1816
		DataHeaderhpane006001.add( textFieldDataHeader001900_AR2011A023_contactName, new AbsoluteConstraints( // AZJFRM2C.1828
				90 *Global.fontWidth +0, // AZJFRM2C.1840
				4 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelDataHeader001900_AR2011A023_contactName.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelDataHeader001900_AR2011A023_contactName.setName( "labelDataHeader001900_AR2011A023_contactName" ); // AZJFRM2C.2250
	labelDataHeader001900_AR2011A023_contactName.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelDataHeader001900_AR2011A023_contactName.setText( "QB Contact" );// AZJFRM2C.2385
	labelDataHeader001900_AR2011A023_contactName.setSize( 10 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelDataHeader001900_AR2011A023_contactName, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A023" ); // AZJFRM2C.2450
	labelDataHeader001900_AR2011A023_contactName.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	DataHeaderhpane006001.add( labelDataHeader001900_AR2011A023_contactName, new AbsoluteConstraints( // AZJFRM2C.2505
			90 *Global.fontWidth - labelDataHeader001900_AR2011A023_contactName.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			4 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			10 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	} // AZJFRM2C.410
	public void initTabAddress() { // AZJFRM2C.425
		JComponent currComponent; String featureId; // AZJFRM2C.440
		MouseAdapterForBrFrame mouseClickListener =new MouseAdapterForBrFrame(); // AZJFRM2C.455
		mouseAdapters.add( mouseClickListener ); // AZJFRM2C.470
	comboBoxTabAddress001000_AR2011A008_countryId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( comboBoxTabAddress001000_AR2011A008_countryId.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( comboBoxTabAddress001000_AR2011A008_countryId, new AbsoluteConstraints( // AZJFRM2C.1828
				13 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				emWidthOfJcombobox( Global.fontSize, comboBoxTabAddress001000_AR2011A008_countryId, 3 ), emHeightOfJcombobox( Global.fontSize, comboBoxTabAddress001000_AR2011A008_countryId ) ) ); // AZJFRM2C.1864
	labelTabAddress001000_AR2011A008_countryId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress001000_AR2011A008_countryId.setName( "labelTabAddress001000_AR2011A008_countryId" ); // AZJFRM2C.2250
	labelTabAddress001000_AR2011A008_countryId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress001000_AR2011A008_countryId.setText( "Country" );// AZJFRM2C.2385
	labelTabAddress001000_AR2011A008_countryId.setSize( 7 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress001000_AR2011A008_countryId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A008" ); // AZJFRM2C.2450
	labelTabAddress001000_AR2011A008_countryId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress001000_AR2011A008_countryId, new AbsoluteConstraints( // AZJFRM2C.2505
			13 *Global.fontWidth - labelTabAddress001000_AR2011A008_countryId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabAddress001000_AR2011A008_countryId.setName( "labelDescTabAddress001000_AR2011A008_countryId" ); // AZJFRM2C.2820
	labelDescTabAddress001000_AR2011A008_countryId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2905
	TabAddresshpane006001.add( labelDescTabAddress001000_AR2011A008_countryId, new AbsoluteConstraints( 13 *Global.fontWidth+comboBoxTabAddress001000_AR2011A008_countryId.getPreferredSize().width + dataDescMargin( 0 ) +15, 1 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabAddress001000_AR2011A008_countryId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.3000
	textFieldTabAddress001100_AR2011A003_addressLine1.setDocument( new limitInputDocument( 30 ) ); // AZJFRM2C.1404
	textFieldTabAddress001100_AR2011A003_addressLine1.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress001100_AR2011A003_addressLine1.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress001100_AR2011A003_addressLine1.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( textFieldTabAddress001100_AR2011A003_addressLine1, new AbsoluteConstraints( // AZJFRM2C.1828
				13 *Global.fontWidth +0, // AZJFRM2C.1840
				2 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabAddress001100_AR2011A003_addressLine1.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress001100_AR2011A003_addressLine1.setName( "labelTabAddress001100_AR2011A003_addressLine1" ); // AZJFRM2C.2250
	labelTabAddress001100_AR2011A003_addressLine1.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress001100_AR2011A003_addressLine1.setText( "Address" );// AZJFRM2C.2385
	labelTabAddress001100_AR2011A003_addressLine1.setSize( 7 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress001100_AR2011A003_addressLine1, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A003" ); // AZJFRM2C.2450
	labelTabAddress001100_AR2011A003_addressLine1.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress001100_AR2011A003_addressLine1, new AbsoluteConstraints( // AZJFRM2C.2505
			13 *Global.fontWidth - labelTabAddress001100_AR2011A003_addressLine1.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			2 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabAddress001200_AR2011A004_addressLine2.setDocument( new limitInputDocument( 30 ) ); // AZJFRM2C.1404
	textFieldTabAddress001200_AR2011A004_addressLine2.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress001200_AR2011A004_addressLine2.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress001200_AR2011A004_addressLine2.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( textFieldTabAddress001200_AR2011A004_addressLine2, new AbsoluteConstraints( // AZJFRM2C.1828
				13 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabAddress001200_AR2011A004_addressLine2.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress001200_AR2011A004_addressLine2.setName( "labelTabAddress001200_AR2011A004_addressLine2" ); // AZJFRM2C.2250
	labelTabAddress001200_AR2011A004_addressLine2.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress001200_AR2011A004_addressLine2.setText( "Address" );// AZJFRM2C.2385
	labelTabAddress001200_AR2011A004_addressLine2.setSize( 7 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress001200_AR2011A004_addressLine2, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A004" ); // AZJFRM2C.2450
	labelTabAddress001200_AR2011A004_addressLine2.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress001200_AR2011A004_addressLine2, new AbsoluteConstraints( // AZJFRM2C.2505
			13 *Global.fontWidth - labelTabAddress001200_AR2011A004_addressLine2.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabAddress001300_AR2011A005_addressLine3.setDocument( new limitInputDocument( 30 ) ); // AZJFRM2C.1404
	textFieldTabAddress001300_AR2011A005_addressLine3.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress001300_AR2011A005_addressLine3.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress001300_AR2011A005_addressLine3.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( textFieldTabAddress001300_AR2011A005_addressLine3, new AbsoluteConstraints( // AZJFRM2C.1828
				13 *Global.fontWidth +0, // AZJFRM2C.1840
				4 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabAddress001300_AR2011A005_addressLine3.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress001300_AR2011A005_addressLine3.setName( "labelTabAddress001300_AR2011A005_addressLine3" ); // AZJFRM2C.2250
	labelTabAddress001300_AR2011A005_addressLine3.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress001300_AR2011A005_addressLine3.setText( "Address" );// AZJFRM2C.2385
	labelTabAddress001300_AR2011A005_addressLine3.setSize( 7 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress001300_AR2011A005_addressLine3, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A005" ); // AZJFRM2C.2450
	labelTabAddress001300_AR2011A005_addressLine3.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress001300_AR2011A005_addressLine3, new AbsoluteConstraints( // AZJFRM2C.2505
			13 *Global.fontWidth - labelTabAddress001300_AR2011A005_addressLine3.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			4 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabAddress001400_AR2011A007_city.setDocument( new limitInputDocument( 30 ) ); // AZJFRM2C.1404
	textFieldTabAddress001400_AR2011A007_city.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress001400_AR2011A007_city.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress001400_AR2011A007_city.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( textFieldTabAddress001400_AR2011A007_city, new AbsoluteConstraints( // AZJFRM2C.1828
				13 *Global.fontWidth +0, // AZJFRM2C.1840
				5 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabAddress001400_AR2011A007_city.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress001400_AR2011A007_city.setName( "labelTabAddress001400_AR2011A007_city" ); // AZJFRM2C.2250
	labelTabAddress001400_AR2011A007_city.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress001400_AR2011A007_city.setText( "City" );// AZJFRM2C.2385
	labelTabAddress001400_AR2011A007_city.setSize( 4 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress001400_AR2011A007_city, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A007" ); // AZJFRM2C.2450
	labelTabAddress001400_AR2011A007_city.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress001400_AR2011A007_city, new AbsoluteConstraints( // AZJFRM2C.2505
			13 *Global.fontWidth - labelTabAddress001400_AR2011A007_city.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			4 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	comboBoxTabAddress001500_AR2011A009_countryStateId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( comboBoxTabAddress001500_AR2011A009_countryStateId.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( comboBoxTabAddress001500_AR2011A009_countryStateId, new AbsoluteConstraints( // AZJFRM2C.1828
				13 *Global.fontWidth +0, // AZJFRM2C.1840
				6 *Global.fontHeight +0, // AZJFRM2C.1852
				emWidthOfJcombobox( Global.fontSize, comboBoxTabAddress001500_AR2011A009_countryStateId, 3 ), emHeightOfJcombobox( Global.fontSize, comboBoxTabAddress001500_AR2011A009_countryStateId ) ) ); // AZJFRM2C.1864
	labelTabAddress001500_AR2011A009_countryStateId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress001500_AR2011A009_countryStateId.setName( "labelTabAddress001500_AR2011A009_countryStateId" ); // AZJFRM2C.2250
	labelTabAddress001500_AR2011A009_countryStateId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress001500_AR2011A009_countryStateId.setText( "State" );// AZJFRM2C.2385
	labelTabAddress001500_AR2011A009_countryStateId.setSize( 5 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress001500_AR2011A009_countryStateId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A009" ); // AZJFRM2C.2450
	labelTabAddress001500_AR2011A009_countryStateId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress001500_AR2011A009_countryStateId, new AbsoluteConstraints( // AZJFRM2C.2505
			13 *Global.fontWidth - labelTabAddress001500_AR2011A009_countryStateId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			6 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			5 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabAddress001600_AR2011A011_postalCode.setDocument( new limitInputDocument( 12 ) ); // AZJFRM2C.1404
	textFieldTabAddress001600_AR2011A011_postalCode.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress001600_AR2011A011_postalCode.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress001600_AR2011A011_postalCode.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( textFieldTabAddress001600_AR2011A011_postalCode, new AbsoluteConstraints( // AZJFRM2C.1828
				31 *Global.fontWidth +0, // AZJFRM2C.1840
				6 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabAddress001600_AR2011A011_postalCode.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress001600_AR2011A011_postalCode.setName( "labelTabAddress001600_AR2011A011_postalCode" ); // AZJFRM2C.2250
	labelTabAddress001600_AR2011A011_postalCode.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress001600_AR2011A011_postalCode.setText( "Zip" );// AZJFRM2C.2385
	labelTabAddress001600_AR2011A011_postalCode.setSize( 3 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress001600_AR2011A011_postalCode, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A011" ); // AZJFRM2C.2450
	labelTabAddress001600_AR2011A011_postalCode.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress001600_AR2011A011_postalCode, new AbsoluteConstraints( // AZJFRM2C.2505
			31 *Global.fontWidth - labelTabAddress001600_AR2011A011_postalCode.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			6 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			3 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabAddress001700_AR2011A010_cityStateAndZip.setDocument( new limitInputDocument( 40 ) ); // AZJFRM2C.1404
	textFieldTabAddress001700_AR2011A010_cityStateAndZip.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress001700_AR2011A010_cityStateAndZip.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress001700_AR2011A010_cityStateAndZip.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( textFieldTabAddress001700_AR2011A010_cityStateAndZip, new AbsoluteConstraints( // AZJFRM2C.1828
				21 *Global.fontWidth +0, // AZJFRM2C.1840
				8 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabAddress001700_AR2011A010_cityStateAndZip.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress001700_AR2011A010_cityStateAndZip.setName( "labelTabAddress001700_AR2011A010_cityStateAndZip" ); // AZJFRM2C.2250
	labelTabAddress001700_AR2011A010_cityStateAndZip.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress001700_AR2011A010_cityStateAndZip.setText( "City State and Zip" );// AZJFRM2C.2385
	labelTabAddress001700_AR2011A010_cityStateAndZip.setSize( 18 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress001700_AR2011A010_cityStateAndZip, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A010" ); // AZJFRM2C.2450
	labelTabAddress001700_AR2011A010_cityStateAndZip.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress001700_AR2011A010_cityStateAndZip, new AbsoluteConstraints( // AZJFRM2C.2505
			21 *Global.fontWidth - labelTabAddress001700_AR2011A010_cityStateAndZip.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			8 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			18 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabAddress001800_AR2011A035_manager.setDocument( new limitInputDocument( 6 ) ); // AZJFRM2C.1404
	textFieldTabAddress001800_AR2011A035_manager.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress001800_AR2011A035_manager.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress001800_AR2011A035_manager.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( textFieldTabAddress001800_AR2011A035_manager, new AbsoluteConstraints( // AZJFRM2C.1828
				13 *Global.fontWidth +0, // AZJFRM2C.1840
				10 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabAddress001800_AR2011A035_manager; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabAddress001800_AR2011A035_manager" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Manager" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabAddress001800_AR2011A035_manager( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabAddress001800_AR2011A035_manager.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabAddresshpane006001.add( currComponent, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress001800_AR2011A035_manager.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 10 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabAddress001800_AR2011A035_manager.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress001800_AR2011A035_manager.setName( "labelTabAddress001800_AR2011A035_manager" ); // AZJFRM2C.2250
	labelTabAddress001800_AR2011A035_manager.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress001800_AR2011A035_manager.setText( "Manager" );// AZJFRM2C.2385
	labelTabAddress001800_AR2011A035_manager.setSize( 7 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress001800_AR2011A035_manager, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A035" ); // AZJFRM2C.2450
	labelTabAddress001800_AR2011A035_manager.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress001800_AR2011A035_manager, new AbsoluteConstraints( // AZJFRM2C.2505
			13 *Global.fontWidth - labelTabAddress001800_AR2011A035_manager.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			10 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabAddress001800_AR2011A035_manager.setName( "labelDescTabAddress001800_AR2011A035_manager" ); // AZJFRM2C.2820
	labelDescTabAddress001800_AR2011A035_manager.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2905
	TabAddresshpane006001.add( labelDescTabAddress001800_AR2011A035_manager, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress001800_AR2011A035_manager.getPreferredSize().width + dataDescMargin( 0 ) +0, 10 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabAddress001800_AR2011A035_manager.setFont( FontCache.find.with("Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.3000
	textFieldTabAddress001900_AR2011A020_attention.setDocument( new limitInputDocument( 6 ) ); // AZJFRM2C.1404
	textFieldTabAddress001900_AR2011A020_attention.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress001900_AR2011A020_attention.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress001900_AR2011A020_attention.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( textFieldTabAddress001900_AR2011A020_attention, new AbsoluteConstraints( // AZJFRM2C.1828
				13 *Global.fontWidth +0, // AZJFRM2C.1840
				11 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabAddress001900_AR2011A020_attention; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabAddress001900_AR2011A020_attention" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Attention" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabAddress001900_AR2011A020_attention( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabAddress001900_AR2011A020_attention.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabAddresshpane006001.add( currComponent, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress001900_AR2011A020_attention.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 11 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabAddress001900_AR2011A020_attention.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress001900_AR2011A020_attention.setName( "labelTabAddress001900_AR2011A020_attention" ); // AZJFRM2C.2250
	labelTabAddress001900_AR2011A020_attention.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress001900_AR2011A020_attention.setText( "Attention" );// AZJFRM2C.2385
	labelTabAddress001900_AR2011A020_attention.setSize( 9 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress001900_AR2011A020_attention, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A020" ); // AZJFRM2C.2450
	labelTabAddress001900_AR2011A020_attention.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress001900_AR2011A020_attention, new AbsoluteConstraints( // AZJFRM2C.2505
			13 *Global.fontWidth - labelTabAddress001900_AR2011A020_attention.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			11 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			9 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabAddress001900_AR2011A020_attention.setName( "labelDescTabAddress001900_AR2011A020_attention" ); // AZJFRM2C.2820
	labelDescTabAddress001900_AR2011A020_attention.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2905
	TabAddresshpane006001.add( labelDescTabAddress001900_AR2011A020_attention, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress001900_AR2011A020_attention.getPreferredSize().width + dataDescMargin( 0 ) +0, 11 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabAddress001900_AR2011A020_attention.setFont( FontCache.find.with("Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.3000
	textFieldTabAddress002000_AR2011A021_contact.setDocument( new limitInputDocument( 6 ) ); // AZJFRM2C.1404
	textFieldTabAddress002000_AR2011A021_contact.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress002000_AR2011A021_contact.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress002000_AR2011A021_contact.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( textFieldTabAddress002000_AR2011A021_contact, new AbsoluteConstraints( // AZJFRM2C.1828
				13 *Global.fontWidth +0, // AZJFRM2C.1840
				12 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabAddress002000_AR2011A021_contact; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabAddress002000_AR2011A021_contact" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Contact" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabAddress002000_AR2011A021_contact( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabAddress002000_AR2011A021_contact.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabAddresshpane006001.add( currComponent, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress002000_AR2011A021_contact.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 12 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabAddress002000_AR2011A021_contact.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress002000_AR2011A021_contact.setName( "labelTabAddress002000_AR2011A021_contact" ); // AZJFRM2C.2250
	labelTabAddress002000_AR2011A021_contact.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress002000_AR2011A021_contact.setText( "Contact" );// AZJFRM2C.2385
	labelTabAddress002000_AR2011A021_contact.setSize( 7 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress002000_AR2011A021_contact, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A021" ); // AZJFRM2C.2450
	labelTabAddress002000_AR2011A021_contact.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress002000_AR2011A021_contact, new AbsoluteConstraints( // AZJFRM2C.2505
			13 *Global.fontWidth - labelTabAddress002000_AR2011A021_contact.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			12 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabAddress002000_AR2011A021_contact.setName( "labelDescTabAddress002000_AR2011A021_contact" ); // AZJFRM2C.2820
	labelDescTabAddress002000_AR2011A021_contact.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2905
	TabAddresshpane006001.add( labelDescTabAddress002000_AR2011A021_contact, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress002000_AR2011A021_contact.getPreferredSize().width + dataDescMargin( 0 ) +0, 12 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabAddress002000_AR2011A021_contact.setFont( FontCache.find.with("Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.3000
	textFieldTabAddress002100_AR2011A049_salesGroup.setDocument( new limitInputDocument( 6 ) ); // AZJFRM2C.1404
	textFieldTabAddress002100_AR2011A049_salesGroup.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress002100_AR2011A049_salesGroup.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress002100_AR2011A049_salesGroup.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( textFieldTabAddress002100_AR2011A049_salesGroup, new AbsoluteConstraints( // AZJFRM2C.1828
				13 *Global.fontWidth +0, // AZJFRM2C.1840
				13 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabAddress002100_AR2011A049_salesGroup; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabAddress002100_AR2011A049_salesGroup" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Sales Group" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabAddress002100_AR2011A049_salesGroup( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabAddress002100_AR2011A049_salesGroup.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabAddresshpane006001.add( currComponent, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress002100_AR2011A049_salesGroup.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 13 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabAddress002100_AR2011A049_salesGroup.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress002100_AR2011A049_salesGroup.setName( "labelTabAddress002100_AR2011A049_salesGroup" ); // AZJFRM2C.2250
	labelTabAddress002100_AR2011A049_salesGroup.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress002100_AR2011A049_salesGroup.setText( "Sales Group" );// AZJFRM2C.2385
	labelTabAddress002100_AR2011A049_salesGroup.setSize( 11 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress002100_AR2011A049_salesGroup, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A049" ); // AZJFRM2C.2450
	labelTabAddress002100_AR2011A049_salesGroup.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress002100_AR2011A049_salesGroup, new AbsoluteConstraints( // AZJFRM2C.2505
			13 *Global.fontWidth - labelTabAddress002100_AR2011A049_salesGroup.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			13 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			11 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabAddress002100_AR2011A049_salesGroup.setName( "labelDescTabAddress002100_AR2011A049_salesGroup" ); // AZJFRM2C.2820
	labelDescTabAddress002100_AR2011A049_salesGroup.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2905
	TabAddresshpane006001.add( labelDescTabAddress002100_AR2011A049_salesGroup, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress002100_AR2011A049_salesGroup.getPreferredSize().width + dataDescMargin( 0 ) +0, 13 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabAddress002100_AR2011A049_salesGroup.setFont( FontCache.find.with("Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.3000
	radioButtonTabAddress002200_AR2011N077_isActive.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	radioButtonTabAddress002200_AR2011N077_isActive.setPreferredSize( sizeToReflect( radioButtonTabAddress002200_AR2011N077_isActive.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabAddress002200_AR2011N077_isActive.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( radioButtonTabAddress002200_AR2011N077_isActive, new AbsoluteConstraints( // AZJFRM2C.1828
				87 *Global.fontWidth +0, // AZJFRM2C.1840
				2 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabAddress002200_AR2011N077_isActive.getPreferredSize().height, radioButtonTabAddress002200_AR2011N077_isActive.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabAddress002200_AR2011N077_isActive.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress002200_AR2011N077_isActive.setName( "labelTabAddress002200_AR2011N077_isActive" ); // AZJFRM2C.2250
	labelTabAddress002200_AR2011N077_isActive.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress002200_AR2011N077_isActive.setText( "Active" );// AZJFRM2C.2385
	labelTabAddress002200_AR2011N077_isActive.setSize( 6 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress002200_AR2011N077_isActive, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N077" ); // AZJFRM2C.2450
	labelTabAddress002200_AR2011N077_isActive.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress002200_AR2011N077_isActive, new AbsoluteConstraints( // AZJFRM2C.2505
			87 *Global.fontWidth - labelTabAddress002200_AR2011N077_isActive.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			2 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			6 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabAddress002300_AR2011N078_isInActive.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	radioButtonTabAddress002300_AR2011N078_isInActive.setPreferredSize( sizeToReflect( radioButtonTabAddress002300_AR2011N078_isInActive.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabAddress002300_AR2011N078_isInActive.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( radioButtonTabAddress002300_AR2011N078_isInActive, new AbsoluteConstraints( // AZJFRM2C.1828
				87 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabAddress002300_AR2011N078_isInActive.getPreferredSize().height, radioButtonTabAddress002300_AR2011N078_isInActive.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabAddress002300_AR2011N078_isInActive.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress002300_AR2011N078_isInActive.setName( "labelTabAddress002300_AR2011N078_isInActive" ); // AZJFRM2C.2250
	labelTabAddress002300_AR2011N078_isInActive.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress002300_AR2011N078_isInActive.setText( "InActive" );// AZJFRM2C.2385
	labelTabAddress002300_AR2011N078_isInActive.setSize( 8 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress002300_AR2011N078_isInActive, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N078" ); // AZJFRM2C.2450
	labelTabAddress002300_AR2011N078_isInActive.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress002300_AR2011N078_isInActive, new AbsoluteConstraints( // AZJFRM2C.2505
			87 *Global.fontWidth - labelTabAddress002300_AR2011N078_isInActive.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			8 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabAddress002400_AR2011N079_isVoid.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	radioButtonTabAddress002400_AR2011N079_isVoid.setPreferredSize( sizeToReflect( radioButtonTabAddress002400_AR2011N079_isVoid.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabAddress002400_AR2011N079_isVoid.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006001.add( radioButtonTabAddress002400_AR2011N079_isVoid, new AbsoluteConstraints( // AZJFRM2C.1828
				87 *Global.fontWidth +0, // AZJFRM2C.1840
				4 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabAddress002400_AR2011N079_isVoid.getPreferredSize().height, radioButtonTabAddress002400_AR2011N079_isVoid.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabAddress002400_AR2011N079_isVoid.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress002400_AR2011N079_isVoid.setName( "labelTabAddress002400_AR2011N079_isVoid" ); // AZJFRM2C.2250
	labelTabAddress002400_AR2011N079_isVoid.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress002400_AR2011N079_isVoid.setText( "Void" );// AZJFRM2C.2385
	labelTabAddress002400_AR2011N079_isVoid.setSize( 4 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress002400_AR2011N079_isVoid, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N079" ); // AZJFRM2C.2450
	labelTabAddress002400_AR2011N079_isVoid.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006001.add( labelTabAddress002400_AR2011N079_isVoid, new AbsoluteConstraints( // AZJFRM2C.2505
			87 *Global.fontWidth - labelTabAddress002400_AR2011N079_isVoid.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			4 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			4 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabAddress002500_AR2011A028_invoiceEmail.setDocument( new limitInputDocument( 50 ) ); // AZJFRM2C.1404
	textFieldTabAddress002500_AR2011A028_invoiceEmail.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress002500_AR2011A028_invoiceEmail.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress002500_AR2011A028_invoiceEmail.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006002.add( textFieldTabAddress002500_AR2011A028_invoiceEmail, new AbsoluteConstraints( // AZJFRM2C.1828
				21 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabAddress002500_AR2011A028_invoiceEmail.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress002500_AR2011A028_invoiceEmail.setName( "labelTabAddress002500_AR2011A028_invoiceEmail" ); // AZJFRM2C.2250
	labelTabAddress002500_AR2011A028_invoiceEmail.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress002500_AR2011A028_invoiceEmail.setText( "Invoice Email" );// AZJFRM2C.2385
	labelTabAddress002500_AR2011A028_invoiceEmail.setSize( 13 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress002500_AR2011A028_invoiceEmail, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A028" ); // AZJFRM2C.2450
	labelTabAddress002500_AR2011A028_invoiceEmail.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006002.add( labelTabAddress002500_AR2011A028_invoiceEmail, new AbsoluteConstraints( // AZJFRM2C.2505
			21 *Global.fontWidth - labelTabAddress002500_AR2011A028_invoiceEmail.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			13 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabAddress002600_AR2011A027_certificationEmail.setDocument( new limitInputDocument( 50 ) ); // AZJFRM2C.1404
	textFieldTabAddress002600_AR2011A027_certificationEmail.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress002600_AR2011A027_certificationEmail.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress002600_AR2011A027_certificationEmail.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006002.add( textFieldTabAddress002600_AR2011A027_certificationEmail, new AbsoluteConstraints( // AZJFRM2C.1828
				21 *Global.fontWidth +0, // AZJFRM2C.1840
				2 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabAddress002600_AR2011A027_certificationEmail.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress002600_AR2011A027_certificationEmail.setName( "labelTabAddress002600_AR2011A027_certificationEmail" ); // AZJFRM2C.2250
	labelTabAddress002600_AR2011A027_certificationEmail.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress002600_AR2011A027_certificationEmail.setText( "Certification Email" );// AZJFRM2C.2385
	labelTabAddress002600_AR2011A027_certificationEmail.setSize( 19 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress002600_AR2011A027_certificationEmail, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A027" ); // AZJFRM2C.2450
	labelTabAddress002600_AR2011A027_certificationEmail.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006002.add( labelTabAddress002600_AR2011A027_certificationEmail, new AbsoluteConstraints( // AZJFRM2C.2505
			21 *Global.fontWidth - labelTabAddress002600_AR2011A027_certificationEmail.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			2 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			19 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabAddress002700_AR2011A029_statementEmail.setDocument( new limitInputDocument( 50 ) ); // AZJFRM2C.1404
	textFieldTabAddress002700_AR2011A029_statementEmail.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress002700_AR2011A029_statementEmail.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress002700_AR2011A029_statementEmail.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006002.add( textFieldTabAddress002700_AR2011A029_statementEmail, new AbsoluteConstraints( // AZJFRM2C.1828
				21 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabAddress002700_AR2011A029_statementEmail.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress002700_AR2011A029_statementEmail.setName( "labelTabAddress002700_AR2011A029_statementEmail" ); // AZJFRM2C.2250
	labelTabAddress002700_AR2011A029_statementEmail.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress002700_AR2011A029_statementEmail.setText( "Statement Email" );// AZJFRM2C.2385
	labelTabAddress002700_AR2011A029_statementEmail.setSize( 15 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress002700_AR2011A029_statementEmail, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A029" ); // AZJFRM2C.2450
	labelTabAddress002700_AR2011A029_statementEmail.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006002.add( labelTabAddress002700_AR2011A029_statementEmail, new AbsoluteConstraints( // AZJFRM2C.2505
			21 *Global.fontWidth - labelTabAddress002700_AR2011A029_statementEmail.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			15 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabAddress002800_AR2011A048_packageTypeId.setDocument( new limitInputDocument( 12 ) ); // AZJFRM2C.1404
	textFieldTabAddress002800_AR2011A048_packageTypeId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress002800_AR2011A048_packageTypeId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress002800_AR2011A048_packageTypeId.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006002.add( textFieldTabAddress002800_AR2011A048_packageTypeId, new AbsoluteConstraints( // AZJFRM2C.1828
				21 *Global.fontWidth +0, // AZJFRM2C.1840
				5 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabAddress002800_AR2011A048_packageTypeId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabAddress002800_AR2011A048_packageTypeId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Package Type ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabAddress002800_AR2011A048_packageTypeId( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabAddress002800_AR2011A048_packageTypeId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabAddresshpane006002.add( currComponent, new AbsoluteConstraints( 21 *Global.fontWidth+textFieldTabAddress002800_AR2011A048_packageTypeId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 5 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabAddress002800_AR2011A048_packageTypeId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress002800_AR2011A048_packageTypeId.setName( "labelTabAddress002800_AR2011A048_packageTypeId" ); // AZJFRM2C.2250
	labelTabAddress002800_AR2011A048_packageTypeId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress002800_AR2011A048_packageTypeId.setText( "Package Type" );// AZJFRM2C.2385
	labelTabAddress002800_AR2011A048_packageTypeId.setSize( 12 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress002800_AR2011A048_packageTypeId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A048" ); // AZJFRM2C.2450
	labelTabAddress002800_AR2011A048_packageTypeId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006002.add( labelTabAddress002800_AR2011A048_packageTypeId, new AbsoluteConstraints( // AZJFRM2C.2505
			21 *Global.fontWidth - labelTabAddress002800_AR2011A048_packageTypeId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			12 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabAddress002800_AR2011A048_packageTypeId.setName( "labelDescTabAddress002800_AR2011A048_packageTypeId" ); // AZJFRM2C.2820
	labelDescTabAddress002800_AR2011A048_packageTypeId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2905
	TabAddresshpane006002.add( labelDescTabAddress002800_AR2011A048_packageTypeId, new AbsoluteConstraints( 21 *Global.fontWidth+textFieldTabAddress002800_AR2011A048_packageTypeId.getPreferredSize().width + dataDescMargin( 0 ) +0, 5 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabAddress002800_AR2011A048_packageTypeId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.3000
	textFieldTabAddress002900_AR2011A031_packagingTypeId.setDocument( new limitInputDocument( 20 ) ); // AZJFRM2C.1404
	textFieldTabAddress002900_AR2011A031_packagingTypeId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress002900_AR2011A031_packagingTypeId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress002900_AR2011A031_packagingTypeId.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006002.add( textFieldTabAddress002900_AR2011A031_packagingTypeId, new AbsoluteConstraints( // AZJFRM2C.1828
				21 *Global.fontWidth +0, // AZJFRM2C.1840
				6 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabAddress002900_AR2011A031_packagingTypeId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabAddress002900_AR2011A031_packagingTypeId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Packaging Type ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabAddress002900_AR2011A031_packagingTypeId( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabAddress002900_AR2011A031_packagingTypeId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabAddresshpane006002.add( currComponent, new AbsoluteConstraints( 21 *Global.fontWidth+textFieldTabAddress002900_AR2011A031_packagingTypeId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 6 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabAddress002900_AR2011A031_packagingTypeId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress002900_AR2011A031_packagingTypeId.setName( "labelTabAddress002900_AR2011A031_packagingTypeId" ); // AZJFRM2C.2250
	labelTabAddress002900_AR2011A031_packagingTypeId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress002900_AR2011A031_packagingTypeId.setText( "Packaging Type" );// AZJFRM2C.2385
	labelTabAddress002900_AR2011A031_packagingTypeId.setSize( 14 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress002900_AR2011A031_packagingTypeId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A031" ); // AZJFRM2C.2450
	labelTabAddress002900_AR2011A031_packagingTypeId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006002.add( labelTabAddress002900_AR2011A031_packagingTypeId, new AbsoluteConstraints( // AZJFRM2C.2505
			21 *Global.fontWidth - labelTabAddress002900_AR2011A031_packagingTypeId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			6 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			14 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabAddress002900_AR2011A031_packagingTypeId.setName( "labelDescTabAddress002900_AR2011A031_packagingTypeId" ); // AZJFRM2C.2820
	labelDescTabAddress002900_AR2011A031_packagingTypeId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2905
	TabAddresshpane006002.add( labelDescTabAddress002900_AR2011A031_packagingTypeId, new AbsoluteConstraints( 21 *Global.fontWidth+textFieldTabAddress002900_AR2011A031_packagingTypeId.getPreferredSize().width + dataDescMargin( 0 ) +0, 6 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabAddress002900_AR2011A031_packagingTypeId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.3000
	textFieldTabAddress003000_AR2011A032_unitOfPrice.setDocument( new limitInputDocument( 6 ) ); // AZJFRM2C.1404
	textFieldTabAddress003000_AR2011A032_unitOfPrice.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress003000_AR2011A032_unitOfPrice.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress003000_AR2011A032_unitOfPrice.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006002.add( textFieldTabAddress003000_AR2011A032_unitOfPrice, new AbsoluteConstraints( // AZJFRM2C.1828
				13 *Global.fontWidth +0, // AZJFRM2C.1840
				8 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabAddress003000_AR2011A032_unitOfPrice; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabAddress003000_AR2011A032_unitOfPrice" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Unit of Price" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabAddress003000_AR2011A032_unitOfPrice( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabAddress003000_AR2011A032_unitOfPrice.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabAddresshpane006002.add( currComponent, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress003000_AR2011A032_unitOfPrice.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 8 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabAddress003000_AR2011A032_unitOfPrice.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress003000_AR2011A032_unitOfPrice.setName( "labelTabAddress003000_AR2011A032_unitOfPrice" ); // AZJFRM2C.2250
	labelTabAddress003000_AR2011A032_unitOfPrice.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress003000_AR2011A032_unitOfPrice.setText( "Unit of Price" );// AZJFRM2C.2385
	labelTabAddress003000_AR2011A032_unitOfPrice.setSize( 13 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress003000_AR2011A032_unitOfPrice, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A032" ); // AZJFRM2C.2450
	labelTabAddress003000_AR2011A032_unitOfPrice.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006002.add( labelTabAddress003000_AR2011A032_unitOfPrice, new AbsoluteConstraints( // AZJFRM2C.2505
			13 *Global.fontWidth - labelTabAddress003000_AR2011A032_unitOfPrice.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			8 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			13 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabAddress003000_AR2011A032_unitOfPrice.setName( "labelDescTabAddress003000_AR2011A032_unitOfPrice" ); // AZJFRM2C.2820
	labelDescTabAddress003000_AR2011A032_unitOfPrice.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2905
	TabAddresshpane006002.add( labelDescTabAddress003000_AR2011A032_unitOfPrice, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress003000_AR2011A032_unitOfPrice.getPreferredSize().width + dataDescMargin( 0 ) +0, 8 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabAddress003000_AR2011A032_unitOfPrice.setFont( FontCache.find.with("Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.3000
	textFieldTabAddress003100_AR2011A060_priceListId.setDocument( new limitInputDocument( 6 ) ); // AZJFRM2C.1404
	textFieldTabAddress003100_AR2011A060_priceListId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress003100_AR2011A060_priceListId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress003100_AR2011A060_priceListId.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006002.add( textFieldTabAddress003100_AR2011A060_priceListId, new AbsoluteConstraints( // AZJFRM2C.1828
				13 *Global.fontWidth +0, // AZJFRM2C.1840
				9 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabAddress003100_AR2011A060_priceListId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabAddress003100_AR2011A060_priceListId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Price List ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabAddress003100_AR2011A060_priceListId( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabAddress003100_AR2011A060_priceListId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabAddresshpane006002.add( currComponent, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress003100_AR2011A060_priceListId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 9 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabAddress003100_AR2011A060_priceListId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress003100_AR2011A060_priceListId.setName( "labelTabAddress003100_AR2011A060_priceListId" ); // AZJFRM2C.2250
	labelTabAddress003100_AR2011A060_priceListId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress003100_AR2011A060_priceListId.setText( "Price List" );// AZJFRM2C.2385
	labelTabAddress003100_AR2011A060_priceListId.setSize( 10 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress003100_AR2011A060_priceListId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A060" ); // AZJFRM2C.2450
	labelTabAddress003100_AR2011A060_priceListId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006002.add( labelTabAddress003100_AR2011A060_priceListId, new AbsoluteConstraints( // AZJFRM2C.2505
			13 *Global.fontWidth - labelTabAddress003100_AR2011A060_priceListId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			9 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			10 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabAddress003100_AR2011A060_priceListId.setName( "labelDescTabAddress003100_AR2011A060_priceListId" ); // AZJFRM2C.2820
	labelDescTabAddress003100_AR2011A060_priceListId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2905
	TabAddresshpane006002.add( labelDescTabAddress003100_AR2011A060_priceListId, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress003100_AR2011A060_priceListId.getPreferredSize().width + dataDescMargin( 0 ) +0, 9 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabAddress003100_AR2011A060_priceListId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.3000
	textFieldTabAddress003200_AR2011A045_arTermsId.setDocument( new limitInputDocument( 6 ) ); // AZJFRM2C.1404
	textFieldTabAddress003200_AR2011A045_arTermsId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabAddress003200_AR2011A045_arTermsId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabAddress003200_AR2011A045_arTermsId.isVisible() ) // AZJFRM2C.1816
		TabAddresshpane006002.add( textFieldTabAddress003200_AR2011A045_arTermsId, new AbsoluteConstraints( // AZJFRM2C.1828
				13 *Global.fontWidth +0, // AZJFRM2C.1840
				10 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabAddress003200_AR2011A045_arTermsId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabAddress003200_AR2011A045_arTermsId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose AR Terms ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabAddress003200_AR2011A045_arTermsId( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabAddress003200_AR2011A045_arTermsId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabAddresshpane006002.add( currComponent, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress003200_AR2011A045_arTermsId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 10 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabAddress003200_AR2011A045_arTermsId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabAddress003200_AR2011A045_arTermsId.setName( "labelTabAddress003200_AR2011A045_arTermsId" ); // AZJFRM2C.2250
	labelTabAddress003200_AR2011A045_arTermsId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabAddress003200_AR2011A045_arTermsId.setText( "ARTerms" );// AZJFRM2C.2385
	labelTabAddress003200_AR2011A045_arTermsId.setSize( 7 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabAddress003200_AR2011A045_arTermsId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A045" ); // AZJFRM2C.2450
	labelTabAddress003200_AR2011A045_arTermsId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabAddresshpane006002.add( labelTabAddress003200_AR2011A045_arTermsId, new AbsoluteConstraints( // AZJFRM2C.2505
			13 *Global.fontWidth - labelTabAddress003200_AR2011A045_arTermsId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			10 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabAddress003200_AR2011A045_arTermsId.setName( "labelDescTabAddress003200_AR2011A045_arTermsId" ); // AZJFRM2C.2820
	labelDescTabAddress003200_AR2011A045_arTermsId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2905
	TabAddresshpane006002.add( labelDescTabAddress003200_AR2011A045_arTermsId, new AbsoluteConstraints( 13 *Global.fontWidth+textFieldTabAddress003200_AR2011A045_arTermsId.getPreferredSize().width + dataDescMargin( 0 ) +0, 10 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabAddress003200_AR2011A045_arTermsId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.3000
	} // AZJFRM2C.410
	public void initTabDetails() { // AZJFRM2C.425
		JComponent currComponent; String featureId; // AZJFRM2C.440
		MouseAdapterForBrFrame mouseClickListener =new MouseAdapterForBrFrame(); // AZJFRM2C.455
		mouseAdapters.add( mouseClickListener ); // AZJFRM2C.470
	dateChooserTabDetails001000_AR2011N000_customerSince.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( dateChooserTabDetails001000_AR2011N000_customerSince.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( dateChooserTabDetails001000_AR2011N000_customerSince, new AbsoluteConstraints( // AZJFRM2C.1828
				22 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabDetails001000_AR2011N000_customerSince.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails001000_AR2011N000_customerSince.setName( "labelTabDetails001000_AR2011N000_customerSince" ); // AZJFRM2C.2250
	labelTabDetails001000_AR2011N000_customerSince.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails001000_AR2011N000_customerSince.setText( "Customer Since" );// AZJFRM2C.2385
	labelTabDetails001000_AR2011N000_customerSince.setSize( 14 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails001000_AR2011N000_customerSince, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N000" ); // AZJFRM2C.2450
	labelTabDetails001000_AR2011N000_customerSince.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails001000_AR2011N000_customerSince, new AbsoluteConstraints( // AZJFRM2C.2505
			22 *Global.fontWidth - labelTabDetails001000_AR2011N000_customerSince.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			14 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabDetails001100_AR2011A055_customerLevelId.setDocument( new limitInputDocument( 20 ) ); // AZJFRM2C.1404
	textFieldTabDetails001100_AR2011A055_customerLevelId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabDetails001100_AR2011A055_customerLevelId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabDetails001100_AR2011A055_customerLevelId.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( textFieldTabDetails001100_AR2011A055_customerLevelId, new AbsoluteConstraints( // AZJFRM2C.1828
				27 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabDetails001100_AR2011A055_customerLevelId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabDetails001100_AR2011A055_customerLevelId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Customer Level ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabDetails001100_AR2011A055_customerLevelId( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabDetails001100_AR2011A055_customerLevelId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabDetailshpane006001.add( currComponent, new AbsoluteConstraints( 27 *Global.fontWidth+textFieldTabDetails001100_AR2011A055_customerLevelId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 3 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabDetails001100_AR2011A055_customerLevelId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails001100_AR2011A055_customerLevelId.setName( "labelTabDetails001100_AR2011A055_customerLevelId" ); // AZJFRM2C.2250
	labelTabDetails001100_AR2011A055_customerLevelId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails001100_AR2011A055_customerLevelId.setText( "Level" );// AZJFRM2C.2385
	labelTabDetails001100_AR2011A055_customerLevelId.setSize( 5 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails001100_AR2011A055_customerLevelId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A055" ); // AZJFRM2C.2450
	labelTabDetails001100_AR2011A055_customerLevelId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails001100_AR2011A055_customerLevelId, new AbsoluteConstraints( // AZJFRM2C.2505
			27 *Global.fontWidth - labelTabDetails001100_AR2011A055_customerLevelId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			5 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabDetails001100_AR2011A055_customerLevelId.setName( "labelDescTabDetails001100_AR2011A055_customerLevelId" ); // AZJFRM2C.2820
	labelDescTabDetails001100_AR2011A055_customerLevelId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2905
	TabDetailshpane006001.add( labelDescTabDetails001100_AR2011A055_customerLevelId, new AbsoluteConstraints( 27 *Global.fontWidth+textFieldTabDetails001100_AR2011A055_customerLevelId.getPreferredSize().width + dataDescMargin( 14 ) +0, 3 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabDetails001100_AR2011A055_customerLevelId.setForeground( ColorCache.find.with( 125,125,255 ) ); // AZJFRM2C.2970
	labelDescTabDetails001100_AR2011A055_customerLevelId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.3000
	textFieldTabDetails001200_AR2011A054_customerGroupId.setDocument( new limitInputDocument( 20 ) ); // AZJFRM2C.1404
	textFieldTabDetails001200_AR2011A054_customerGroupId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabDetails001200_AR2011A054_customerGroupId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabDetails001200_AR2011A054_customerGroupId.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( textFieldTabDetails001200_AR2011A054_customerGroupId, new AbsoluteConstraints( // AZJFRM2C.1828
				27 *Global.fontWidth +0, // AZJFRM2C.1840
				5 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabDetails001200_AR2011A054_customerGroupId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabDetails001200_AR2011A054_customerGroupId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Customer Group ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabDetails001200_AR2011A054_customerGroupId( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabDetails001200_AR2011A054_customerGroupId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabDetailshpane006001.add( currComponent, new AbsoluteConstraints( 27 *Global.fontWidth+textFieldTabDetails001200_AR2011A054_customerGroupId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 5 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabDetails001200_AR2011A054_customerGroupId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails001200_AR2011A054_customerGroupId.setName( "labelTabDetails001200_AR2011A054_customerGroupId" ); // AZJFRM2C.2250
	labelTabDetails001200_AR2011A054_customerGroupId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails001200_AR2011A054_customerGroupId.setText( "Group" );// AZJFRM2C.2385
	labelTabDetails001200_AR2011A054_customerGroupId.setSize( 5 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails001200_AR2011A054_customerGroupId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A054" ); // AZJFRM2C.2450
	labelTabDetails001200_AR2011A054_customerGroupId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails001200_AR2011A054_customerGroupId, new AbsoluteConstraints( // AZJFRM2C.2505
			27 *Global.fontWidth - labelTabDetails001200_AR2011A054_customerGroupId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			5 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabDetails001200_AR2011A054_customerGroupId.setName( "labelDescTabDetails001200_AR2011A054_customerGroupId" ); // AZJFRM2C.2820
	labelDescTabDetails001200_AR2011A054_customerGroupId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2905
	TabDetailshpane006001.add( labelDescTabDetails001200_AR2011A054_customerGroupId, new AbsoluteConstraints( 27 *Global.fontWidth+textFieldTabDetails001200_AR2011A054_customerGroupId.getPreferredSize().width + dataDescMargin( 14 ) +0, 5 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabDetails001200_AR2011A054_customerGroupId.setForeground( ColorCache.find.with( 125,125,255 ) ); // AZJFRM2C.2970
	labelDescTabDetails001200_AR2011A054_customerGroupId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.3000
	textFieldTabDetails001300_AR2011A056_customerClassId.setDocument( new limitInputDocument( 20 ) ); // AZJFRM2C.1404
	textFieldTabDetails001300_AR2011A056_customerClassId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabDetails001300_AR2011A056_customerClassId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabDetails001300_AR2011A056_customerClassId.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( textFieldTabDetails001300_AR2011A056_customerClassId, new AbsoluteConstraints( // AZJFRM2C.1828
				27 *Global.fontWidth +0, // AZJFRM2C.1840
				7 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabDetails001300_AR2011A056_customerClassId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabDetails001300_AR2011A056_customerClassId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Customer Class ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabDetails001300_AR2011A056_customerClassId( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabDetails001300_AR2011A056_customerClassId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabDetailshpane006001.add( currComponent, new AbsoluteConstraints( 27 *Global.fontWidth+textFieldTabDetails001300_AR2011A056_customerClassId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 7 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabDetails001300_AR2011A056_customerClassId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails001300_AR2011A056_customerClassId.setName( "labelTabDetails001300_AR2011A056_customerClassId" ); // AZJFRM2C.2250
	labelTabDetails001300_AR2011A056_customerClassId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails001300_AR2011A056_customerClassId.setText( "Class" );// AZJFRM2C.2385
	labelTabDetails001300_AR2011A056_customerClassId.setSize( 5 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails001300_AR2011A056_customerClassId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A056" ); // AZJFRM2C.2450
	labelTabDetails001300_AR2011A056_customerClassId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails001300_AR2011A056_customerClassId, new AbsoluteConstraints( // AZJFRM2C.2505
			27 *Global.fontWidth - labelTabDetails001300_AR2011A056_customerClassId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			7 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			5 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabDetails001300_AR2011A056_customerClassId.setName( "labelDescTabDetails001300_AR2011A056_customerClassId" ); // AZJFRM2C.2820
	labelDescTabDetails001300_AR2011A056_customerClassId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2905
	TabDetailshpane006001.add( labelDescTabDetails001300_AR2011A056_customerClassId, new AbsoluteConstraints( 27 *Global.fontWidth+textFieldTabDetails001300_AR2011A056_customerClassId.getPreferredSize().width + dataDescMargin( 14 ) +0, 7 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabDetails001300_AR2011A056_customerClassId.setForeground( ColorCache.find.with( 125,125,255 ) ); // AZJFRM2C.2970
	labelDescTabDetails001300_AR2011A056_customerClassId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.3000
	textFieldTabDetails001400_AR2011A061_salesTerritoryId.setDocument( new limitInputDocument( 20 ) ); // AZJFRM2C.1404
	textFieldTabDetails001400_AR2011A061_salesTerritoryId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabDetails001400_AR2011A061_salesTerritoryId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabDetails001400_AR2011A061_salesTerritoryId.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( textFieldTabDetails001400_AR2011A061_salesTerritoryId, new AbsoluteConstraints( // AZJFRM2C.1828
				27 *Global.fontWidth +0, // AZJFRM2C.1840
				9 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabDetails001400_AR2011A061_salesTerritoryId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabDetails001400_AR2011A061_salesTerritoryId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Sales Territory ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabDetails001400_AR2011A061_salesTerritoryId( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabDetails001400_AR2011A061_salesTerritoryId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabDetailshpane006001.add( currComponent, new AbsoluteConstraints( 27 *Global.fontWidth+textFieldTabDetails001400_AR2011A061_salesTerritoryId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 9 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabDetails001400_AR2011A061_salesTerritoryId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails001400_AR2011A061_salesTerritoryId.setName( "labelTabDetails001400_AR2011A061_salesTerritoryId" ); // AZJFRM2C.2250
	labelTabDetails001400_AR2011A061_salesTerritoryId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails001400_AR2011A061_salesTerritoryId.setText( "Territory" );// AZJFRM2C.2385
	labelTabDetails001400_AR2011A061_salesTerritoryId.setSize( 9 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails001400_AR2011A061_salesTerritoryId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A061" ); // AZJFRM2C.2450
	labelTabDetails001400_AR2011A061_salesTerritoryId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails001400_AR2011A061_salesTerritoryId, new AbsoluteConstraints( // AZJFRM2C.2505
			27 *Global.fontWidth - labelTabDetails001400_AR2011A061_salesTerritoryId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			9 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			9 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabDetails001400_AR2011A061_salesTerritoryId.setName( "labelDescTabDetails001400_AR2011A061_salesTerritoryId" ); // AZJFRM2C.2820
	labelDescTabDetails001400_AR2011A061_salesTerritoryId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2905
	TabDetailshpane006001.add( labelDescTabDetails001400_AR2011A061_salesTerritoryId, new AbsoluteConstraints( 27 *Global.fontWidth+textFieldTabDetails001400_AR2011A061_salesTerritoryId.getPreferredSize().width + dataDescMargin( 14 ) +0, 9 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabDetails001400_AR2011A061_salesTerritoryId.setForeground( ColorCache.find.with( 125,125,255 ) ); // AZJFRM2C.2970
	labelDescTabDetails001400_AR2011A061_salesTerritoryId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.3000
	textFieldTabDetails001500_AR2011A062_salesTax.setDocument( new limitInputDocument( 6 ) ); // AZJFRM2C.1404
	textFieldTabDetails001500_AR2011A062_salesTax.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabDetails001500_AR2011A062_salesTax.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabDetails001500_AR2011A062_salesTax.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( textFieldTabDetails001500_AR2011A062_salesTax, new AbsoluteConstraints( // AZJFRM2C.1828
				27 *Global.fontWidth +0, // AZJFRM2C.1840
				11 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabDetails001500_AR2011A062_salesTax; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabDetails001500_AR2011A062_salesTax" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Sales Tax" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabDetails001500_AR2011A062_salesTax( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabDetails001500_AR2011A062_salesTax.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabDetailshpane006001.add( currComponent, new AbsoluteConstraints( 27 *Global.fontWidth+textFieldTabDetails001500_AR2011A062_salesTax.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 11 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabDetails001500_AR2011A062_salesTax.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails001500_AR2011A062_salesTax.setName( "labelTabDetails001500_AR2011A062_salesTax" ); // AZJFRM2C.2250
	labelTabDetails001500_AR2011A062_salesTax.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails001500_AR2011A062_salesTax.setText( "Sales Tax" );// AZJFRM2C.2385
	labelTabDetails001500_AR2011A062_salesTax.setSize( 9 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails001500_AR2011A062_salesTax, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A062" ); // AZJFRM2C.2450
	labelTabDetails001500_AR2011A062_salesTax.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails001500_AR2011A062_salesTax, new AbsoluteConstraints( // AZJFRM2C.2505
			27 *Global.fontWidth - labelTabDetails001500_AR2011A062_salesTax.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			11 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			9 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabDetails001500_AR2011A062_salesTax.setName( "labelDescTabDetails001500_AR2011A062_salesTax" ); // AZJFRM2C.2820
	labelDescTabDetails001500_AR2011A062_salesTax.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2905
	TabDetailshpane006001.add( labelDescTabDetails001500_AR2011A062_salesTax, new AbsoluteConstraints( 27 *Global.fontWidth+textFieldTabDetails001500_AR2011A062_salesTax.getPreferredSize().width + dataDescMargin( 14 ) +0, 11 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabDetails001500_AR2011A062_salesTax.setForeground( ColorCache.find.with( 125,125,255 ) ); // AZJFRM2C.2970
	labelDescTabDetails001500_AR2011A062_salesTax.setFont( FontCache.find.with("Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.3000
	textFieldTabDetails001600_AR2011A063_taxExemptId.setDocument( new limitInputDocument( 30 ) ); // AZJFRM2C.1404
	textFieldTabDetails001600_AR2011A063_taxExemptId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabDetails001600_AR2011A063_taxExemptId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabDetails001600_AR2011A063_taxExemptId.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( textFieldTabDetails001600_AR2011A063_taxExemptId, new AbsoluteConstraints( // AZJFRM2C.1828
				27 *Global.fontWidth +0, // AZJFRM2C.1840
				13 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabDetails001600_AR2011A063_taxExemptId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails001600_AR2011A063_taxExemptId.setName( "labelTabDetails001600_AR2011A063_taxExemptId" ); // AZJFRM2C.2250
	labelTabDetails001600_AR2011A063_taxExemptId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails001600_AR2011A063_taxExemptId.setText( "Tax Exempt ID" );// AZJFRM2C.2385
	labelTabDetails001600_AR2011A063_taxExemptId.setSize( 13 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails001600_AR2011A063_taxExemptId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A063" ); // AZJFRM2C.2450
	labelTabDetails001600_AR2011A063_taxExemptId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails001600_AR2011A063_taxExemptId, new AbsoluteConstraints( // AZJFRM2C.2505
			27 *Global.fontWidth - labelTabDetails001600_AR2011A063_taxExemptId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			13 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			13 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.setDocument( new limitInputDocument( 7 ) ); // AZJFRM2C.1404
	textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance, new AbsoluteConstraints( // AZJFRM2C.1828
				27 *Global.fontWidth +0, // AZJFRM2C.1840
				15 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.setName( "labelTabDetails001700_AR2011N216_qtyDiscrepancyAllowance" ); // AZJFRM2C.2250
	labelTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.setText( "Qty Discrepancy Allowance" );// AZJFRM2C.2385
	labelTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.setSize( 25 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails001700_AR2011N216_qtyDiscrepancyAllowance, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N216" ); // AZJFRM2C.2450
	labelTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails001700_AR2011N216_qtyDiscrepancyAllowance, new AbsoluteConstraints( // AZJFRM2C.2505
			27 *Global.fontWidth - labelTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			15 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			25 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabDetails001800_AR2011N160_statementDays.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabDetails001800_AR2011N160_statementDays.setDocument( new limitInputDocument( 3 ) ); // AZJFRM2C.1404
	textFieldTabDetails001800_AR2011N160_statementDays.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabDetails001800_AR2011N160_statementDays.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabDetails001800_AR2011N160_statementDays.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( textFieldTabDetails001800_AR2011N160_statementDays, new AbsoluteConstraints( // AZJFRM2C.1828
				27 *Global.fontWidth +0, // AZJFRM2C.1840
				17 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabDetails001800_AR2011N160_statementDays.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails001800_AR2011N160_statementDays.setName( "labelTabDetails001800_AR2011N160_statementDays" ); // AZJFRM2C.2250
	labelTabDetails001800_AR2011N160_statementDays.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails001800_AR2011N160_statementDays.setText( "Statement Days" );// AZJFRM2C.2385
	labelTabDetails001800_AR2011N160_statementDays.setSize( 14 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails001800_AR2011N160_statementDays, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N160" ); // AZJFRM2C.2450
	labelTabDetails001800_AR2011N160_statementDays.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails001800_AR2011N160_statementDays, new AbsoluteConstraints( // AZJFRM2C.2505
			27 *Global.fontWidth - labelTabDetails001800_AR2011N160_statementDays.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			17 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			14 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabDetails001900_AR2011N135_isPoRequired.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabDetails001900_AR2011N135_isPoRequired.setPreferredSize( sizeToReflect( checkBoxTabDetails001900_AR2011N135_isPoRequired.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabDetails001900_AR2011N135_isPoRequired.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( checkBoxTabDetails001900_AR2011N135_isPoRequired, new AbsoluteConstraints( // AZJFRM2C.1828
				27 *Global.fontWidth +0, // AZJFRM2C.1840
				19 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabDetails001900_AR2011N135_isPoRequired.getPreferredSize().height, checkBoxTabDetails001900_AR2011N135_isPoRequired.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabDetails001900_AR2011N135_isPoRequired.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails001900_AR2011N135_isPoRequired.setName( "labelTabDetails001900_AR2011N135_isPoRequired" ); // AZJFRM2C.2250
	labelTabDetails001900_AR2011N135_isPoRequired.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails001900_AR2011N135_isPoRequired.setText( "PO Required" );// AZJFRM2C.2385
	labelTabDetails001900_AR2011N135_isPoRequired.setSize( 11 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails001900_AR2011N135_isPoRequired, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N135" ); // AZJFRM2C.2450
	labelTabDetails001900_AR2011N135_isPoRequired.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails001900_AR2011N135_isPoRequired, new AbsoluteConstraints( // AZJFRM2C.2505
			27 *Global.fontWidth - labelTabDetails001900_AR2011N135_isPoRequired.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			19 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			11 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabDetails002000_AR2011A058_blanketPo.setDocument( new limitInputDocument( 20 ) ); // AZJFRM2C.1404
	textFieldTabDetails002000_AR2011A058_blanketPo.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabDetails002000_AR2011A058_blanketPo.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabDetails002000_AR2011A058_blanketPo.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( textFieldTabDetails002000_AR2011A058_blanketPo, new AbsoluteConstraints( // AZJFRM2C.1828
				52 *Global.fontWidth +0, // AZJFRM2C.1840
				19 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabDetails002000_AR2011A058_blanketPo.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails002000_AR2011A058_blanketPo.setName( "labelTabDetails002000_AR2011A058_blanketPo" ); // AZJFRM2C.2250
	labelTabDetails002000_AR2011A058_blanketPo.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails002000_AR2011A058_blanketPo.setText( "Blanket PO" );// AZJFRM2C.2385
	labelTabDetails002000_AR2011A058_blanketPo.setSize( 10 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails002000_AR2011A058_blanketPo, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A058" ); // AZJFRM2C.2450
	labelTabDetails002000_AR2011A058_blanketPo.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails002000_AR2011A058_blanketPo, new AbsoluteConstraints( // AZJFRM2C.2505
			52 *Global.fontWidth - labelTabDetails002000_AR2011A058_blanketPo.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			19 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			10 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabDetails002100_AR2011N054_quotesGoodForDays.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabDetails002100_AR2011N054_quotesGoodForDays.setDocument( new limitInputDocument( 3 ) ); // AZJFRM2C.1404
	textFieldTabDetails002100_AR2011N054_quotesGoodForDays.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabDetails002100_AR2011N054_quotesGoodForDays.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabDetails002100_AR2011N054_quotesGoodForDays.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( textFieldTabDetails002100_AR2011N054_quotesGoodForDays, new AbsoluteConstraints( // AZJFRM2C.1828
				27 *Global.fontWidth +0, // AZJFRM2C.1840
				21 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabDetails002100_AR2011N054_quotesGoodForDays.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails002100_AR2011N054_quotesGoodForDays.setName( "labelTabDetails002100_AR2011N054_quotesGoodForDays" ); // AZJFRM2C.2250
	labelTabDetails002100_AR2011N054_quotesGoodForDays.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails002100_AR2011N054_quotesGoodForDays.setText( "Quotes are Good for" );// AZJFRM2C.2385
	labelTabDetails002100_AR2011N054_quotesGoodForDays.setSize( 19 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails002100_AR2011N054_quotesGoodForDays, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N054" ); // AZJFRM2C.2450
	labelTabDetails002100_AR2011N054_quotesGoodForDays.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails002100_AR2011N054_quotesGoodForDays, new AbsoluteConstraints( // AZJFRM2C.2505
			27 *Global.fontWidth - labelTabDetails002100_AR2011N054_quotesGoodForDays.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			21 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			19 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabDetails002200_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabDetails002200_AZ9999A999_universalLabel.setName( "labelTabDetails002200_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabDetails002200_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails002200_AZ9999A999_universalLabel.setText( "Days" );// AZJFRM2C.2385
	labelTabDetails002200_AZ9999A999_universalLabel.setSize( 4 *14, -1 ); // AZJFRM2C.2405
	TabDetailshpane006001.add( labelTabDetails002200_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			34 *Global.fontWidth +0, // AZJFRM2C.2520
			21 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			4 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabDetails002300_AR2011N110_quoteFollowUpDays.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabDetails002300_AR2011N110_quoteFollowUpDays.setDocument( new limitInputDocument( 3 ) ); // AZJFRM2C.1404
	textFieldTabDetails002300_AR2011N110_quoteFollowUpDays.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabDetails002300_AR2011N110_quoteFollowUpDays.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabDetails002300_AR2011N110_quoteFollowUpDays.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( textFieldTabDetails002300_AR2011N110_quoteFollowUpDays, new AbsoluteConstraints( // AZJFRM2C.1828
				27 *Global.fontWidth +0, // AZJFRM2C.1840
				23 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabDetails002300_AR2011N110_quoteFollowUpDays.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails002300_AR2011N110_quoteFollowUpDays.setName( "labelTabDetails002300_AR2011N110_quoteFollowUpDays" ); // AZJFRM2C.2250
	labelTabDetails002300_AR2011N110_quoteFollowUpDays.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails002300_AR2011N110_quoteFollowUpDays.setText( "Follow-Up Quotes in" );// AZJFRM2C.2385
	labelTabDetails002300_AR2011N110_quoteFollowUpDays.setSize( 19 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails002300_AR2011N110_quoteFollowUpDays, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N110" ); // AZJFRM2C.2450
	labelTabDetails002300_AR2011N110_quoteFollowUpDays.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails002300_AR2011N110_quoteFollowUpDays, new AbsoluteConstraints( // AZJFRM2C.2505
			27 *Global.fontWidth - labelTabDetails002300_AR2011N110_quoteFollowUpDays.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			23 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			19 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabDetails002400_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabDetails002400_AZ9999A999_universalLabel.setName( "labelTabDetails002400_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabDetails002400_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails002400_AZ9999A999_universalLabel.setText( "Days" );// AZJFRM2C.2385
	labelTabDetails002400_AZ9999A999_universalLabel.setSize( 4 *14, -1 ); // AZJFRM2C.2405
	TabDetailshpane006001.add( labelTabDetails002400_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			34 *Global.fontWidth +0, // AZJFRM2C.2520
			23 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			4 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabDetails002500_AR2011N055_retentionYears.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabDetails002500_AR2011N055_retentionYears.setDocument( new limitInputDocument( 2 ) ); // AZJFRM2C.1404
	textFieldTabDetails002500_AR2011N055_retentionYears.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabDetails002500_AR2011N055_retentionYears.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabDetails002500_AR2011N055_retentionYears.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( textFieldTabDetails002500_AR2011N055_retentionYears, new AbsoluteConstraints( // AZJFRM2C.1828
				27 *Global.fontWidth +0, // AZJFRM2C.1840
				25 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabDetails002500_AR2011N055_retentionYears.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails002500_AR2011N055_retentionYears.setName( "labelTabDetails002500_AR2011N055_retentionYears" ); // AZJFRM2C.2250
	labelTabDetails002500_AR2011N055_retentionYears.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails002500_AR2011N055_retentionYears.setText( "Retention Years" );// AZJFRM2C.2385
	labelTabDetails002500_AR2011N055_retentionYears.setSize( 15 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails002500_AR2011N055_retentionYears, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N055" ); // AZJFRM2C.2450
	labelTabDetails002500_AR2011N055_retentionYears.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails002500_AR2011N055_retentionYears, new AbsoluteConstraints( // AZJFRM2C.2505
			27 *Global.fontWidth - labelTabDetails002500_AR2011N055_retentionYears.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			25 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			15 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos.setPreferredSize( sizeToReflect( checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos, new AbsoluteConstraints( // AZJFRM2C.1828
				27 *Global.fontWidth +0, // AZJFRM2C.1840
				27 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos.getPreferredSize().height, checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabDetails002600_AR2011N194_isIgnoreDuplicatePos.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails002600_AR2011N194_isIgnoreDuplicatePos.setName( "labelTabDetails002600_AR2011N194_isIgnoreDuplicatePos" ); // AZJFRM2C.2250
	labelTabDetails002600_AR2011N194_isIgnoreDuplicatePos.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails002600_AR2011N194_isIgnoreDuplicatePos.setText( "Ignore Duplicate POs" );// AZJFRM2C.2385
	labelTabDetails002600_AR2011N194_isIgnoreDuplicatePos.setSize( 20 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails002600_AR2011N194_isIgnoreDuplicatePos, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N194" ); // AZJFRM2C.2450
	labelTabDetails002600_AR2011N194_isIgnoreDuplicatePos.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails002600_AR2011N194_isIgnoreDuplicatePos, new AbsoluteConstraints( // AZJFRM2C.2505
			27 *Global.fontWidth - labelTabDetails002600_AR2011N194_isIgnoreDuplicatePos.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			27 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			20 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabDetails002700_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabDetails002700_AZ9999A999_universalLabel.setName( "labelTabDetails002700_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabDetails002700_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails002700_AZ9999A999_universalLabel.setForeground( ColorCache.find.with( 125,125,255 ) ); // AZJFRM2C.2355
	labelTabDetails002700_AZ9999A999_universalLabel.setText( "Disable Duplicate P.O. Warning" );// AZJFRM2C.2385
	labelTabDetails002700_AZ9999A999_universalLabel.setSize( 30 *14, -1 ); // AZJFRM2C.2405
	TabDetailshpane006001.add( labelTabDetails002700_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			34 *Global.fontWidth +0, // AZJFRM2C.2520
			27 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			30 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.setPreferredSize( sizeToReflect( checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.isVisible() ) // AZJFRM2C.1816
		TabDetailshpane006001.add( checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal, new AbsoluteConstraints( // AZJFRM2C.1828
				82 *Global.fontWidth +0, // AZJFRM2C.1840
				21 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.getPreferredSize().height, checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.setName( "labelTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal" ); // AZJFRM2C.2250
	labelTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.setText( "Quote report needs process subtotal" );// AZJFRM2C.2385
	labelTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.setSize( 35 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N114" ); // AZJFRM2C.2450
	labelTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabDetailshpane006001.add( labelTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal, new AbsoluteConstraints( // AZJFRM2C.2505
			82 *Global.fontWidth - labelTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			21 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			35 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	} // AZJFRM2C.410
	public void initTabBilling() { // AZJFRM2C.425
		JComponent currComponent; String featureId; // AZJFRM2C.440
		MouseAdapterForBrFrame mouseClickListener =new MouseAdapterForBrFrame(); // AZJFRM2C.455
		mouseAdapters.add( mouseClickListener ); // AZJFRM2C.470
	checkBoxTabBilling001000_AR2011N177_isWasteTreatment.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling001000_AR2011N177_isWasteTreatment.setPreferredSize( sizeToReflect( checkBoxTabBilling001000_AR2011N177_isWasteTreatment.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling001000_AR2011N177_isWasteTreatment.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling001000_AR2011N177_isWasteTreatment, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				2 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling001000_AR2011N177_isWasteTreatment.getPreferredSize().height, checkBoxTabBilling001000_AR2011N177_isWasteTreatment.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling001000_AR2011N177_isWasteTreatment.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling001000_AR2011N177_isWasteTreatment.setName( "labelTabBilling001000_AR2011N177_isWasteTreatment" ); // AZJFRM2C.2250
	labelTabBilling001000_AR2011N177_isWasteTreatment.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling001000_AR2011N177_isWasteTreatment.setText( "Environmental" );// AZJFRM2C.2385
	labelTabBilling001000_AR2011N177_isWasteTreatment.setSize( 13 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling001000_AR2011N177_isWasteTreatment, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N177" ); // AZJFRM2C.2450
	labelTabBilling001000_AR2011N177_isWasteTreatment.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling001000_AR2011N177_isWasteTreatment, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling001000_AR2011N177_isWasteTreatment.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			2 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			13 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabBilling001100_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabBilling001100_AZ9999A999_universalLabel.setName( "labelTabBilling001100_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabBilling001100_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling001100_AZ9999A999_universalLabel.setText( "Implement 'WASTE1' Environmental Surcharge" );// AZJFRM2C.2385
	labelTabBilling001100_AZ9999A999_universalLabel.setSize( 42 *14, -1 ); // AZJFRM2C.2405
	TabBillinghpane006001.add( labelTabBilling001100_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			35 *Global.fontWidth +0, // AZJFRM2C.2520
			2 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			42 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling001200_AR2011N176_isEnergyCharge.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling001200_AR2011N176_isEnergyCharge.setPreferredSize( sizeToReflect( checkBoxTabBilling001200_AR2011N176_isEnergyCharge.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling001200_AR2011N176_isEnergyCharge.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling001200_AR2011N176_isEnergyCharge, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				4 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling001200_AR2011N176_isEnergyCharge.getPreferredSize().height, checkBoxTabBilling001200_AR2011N176_isEnergyCharge.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling001200_AR2011N176_isEnergyCharge.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling001200_AR2011N176_isEnergyCharge.setName( "labelTabBilling001200_AR2011N176_isEnergyCharge" ); // AZJFRM2C.2250
	labelTabBilling001200_AR2011N176_isEnergyCharge.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling001200_AR2011N176_isEnergyCharge.setText( "Energy Surcharge" );// AZJFRM2C.2385
	labelTabBilling001200_AR2011N176_isEnergyCharge.setSize( 16 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling001200_AR2011N176_isEnergyCharge, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N176" ); // AZJFRM2C.2450
	labelTabBilling001200_AR2011N176_isEnergyCharge.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling001200_AR2011N176_isEnergyCharge, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling001200_AR2011N176_isEnergyCharge.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			4 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			16 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling001300_AR2011N071_isPriceReview.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling001300_AR2011N071_isPriceReview.setPreferredSize( sizeToReflect( checkBoxTabBilling001300_AR2011N071_isPriceReview.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling001300_AR2011N071_isPriceReview.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling001300_AR2011N071_isPriceReview, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				6 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling001300_AR2011N071_isPriceReview.getPreferredSize().height, checkBoxTabBilling001300_AR2011N071_isPriceReview.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling001300_AR2011N071_isPriceReview.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling001300_AR2011N071_isPriceReview.setName( "labelTabBilling001300_AR2011N071_isPriceReview" ); // AZJFRM2C.2250
	labelTabBilling001300_AR2011N071_isPriceReview.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling001300_AR2011N071_isPriceReview.setText( "Price Review" );// AZJFRM2C.2385
	labelTabBilling001300_AR2011N071_isPriceReview.setSize( 12 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling001300_AR2011N071_isPriceReview, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N071" ); // AZJFRM2C.2450
	labelTabBilling001300_AR2011N071_isPriceReview.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling001300_AR2011N071_isPriceReview, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling001300_AR2011N071_isPriceReview.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			6 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			12 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling001400_AR2011N223_isOePriceCheck.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling001400_AR2011N223_isOePriceCheck.setPreferredSize( sizeToReflect( checkBoxTabBilling001400_AR2011N223_isOePriceCheck.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling001400_AR2011N223_isOePriceCheck.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling001400_AR2011N223_isOePriceCheck, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				8 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling001400_AR2011N223_isOePriceCheck.getPreferredSize().height, checkBoxTabBilling001400_AR2011N223_isOePriceCheck.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling001400_AR2011N223_isOePriceCheck.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling001400_AR2011N223_isOePriceCheck.setName( "labelTabBilling001400_AR2011N223_isOePriceCheck" ); // AZJFRM2C.2250
	labelTabBilling001400_AR2011N223_isOePriceCheck.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling001400_AR2011N223_isOePriceCheck.setText( "OE Price Check" );// AZJFRM2C.2385
	labelTabBilling001400_AR2011N223_isOePriceCheck.setSize( 14 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling001400_AR2011N223_isOePriceCheck, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N223" ); // AZJFRM2C.2450
	labelTabBilling001400_AR2011N223_isOePriceCheck.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling001400_AR2011N223_isOePriceCheck, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling001400_AR2011N223_isOePriceCheck.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			8 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			14 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabBilling001500_AR2011N173_priceVarianceAllowance.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabBilling001500_AR2011N173_priceVarianceAllowance.setDocument( new limitInputDocument( 7 ) ); // AZJFRM2C.1404
	textFieldTabBilling001500_AR2011N173_priceVarianceAllowance.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabBilling001500_AR2011N173_priceVarianceAllowance.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabBilling001500_AR2011N173_priceVarianceAllowance.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( textFieldTabBilling001500_AR2011N173_priceVarianceAllowance, new AbsoluteConstraints( // AZJFRM2C.1828
				45 *Global.fontWidth +0, // AZJFRM2C.1840
				8 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabBilling001500_AR2011N173_priceVarianceAllowance.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling001500_AR2011N173_priceVarianceAllowance.setName( "labelTabBilling001500_AR2011N173_priceVarianceAllowance" ); // AZJFRM2C.2250
	labelTabBilling001500_AR2011N173_priceVarianceAllowance.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling001500_AR2011N173_priceVarianceAllowance.setText( "Variance Allowed" );// AZJFRM2C.2385
	labelTabBilling001500_AR2011N173_priceVarianceAllowance.setSize( 16 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling001500_AR2011N173_priceVarianceAllowance, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N173" ); // AZJFRM2C.2450
	labelTabBilling001500_AR2011N173_priceVarianceAllowance.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling001500_AR2011N173_priceVarianceAllowance, new AbsoluteConstraints( // AZJFRM2C.2505
			45 *Global.fontWidth - labelTabBilling001500_AR2011N173_priceVarianceAllowance.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			8 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			16 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.setPreferredSize( sizeToReflect( checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				10 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.getPreferredSize().height, checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.setName( "labelTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault" ); // AZJFRM2C.2250
	labelTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.setText( "Ignore Minimums" );// AZJFRM2C.2385
	labelTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.setSize( 15 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N106" ); // AZJFRM2C.2450
	labelTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			10 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			15 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabBilling001700_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabBilling001700_AZ9999A999_universalLabel.setName( "labelTabBilling001700_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabBilling001700_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling001700_AZ9999A999_universalLabel.setText( "Ignore Minimums for Pricing" );// AZJFRM2C.2385
	labelTabBilling001700_AZ9999A999_universalLabel.setSize( 27 *14, -1 ); // AZJFRM2C.2405
	TabBillinghpane006001.add( labelTabBilling001700_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			35 *Global.fontWidth +0, // AZJFRM2C.2520
			10 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			27 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum.setDocument( new limitInputDocument( 12 ) ); // AZJFRM2C.1404
	textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				12 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabBilling001800_AR2011N105_customerInvoiceMinimum.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling001800_AR2011N105_customerInvoiceMinimum.setName( "labelTabBilling001800_AR2011N105_customerInvoiceMinimum" ); // AZJFRM2C.2250
	labelTabBilling001800_AR2011N105_customerInvoiceMinimum.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling001800_AR2011N105_customerInvoiceMinimum.setText( "Invoice Minimum" );// AZJFRM2C.2385
	labelTabBilling001800_AR2011N105_customerInvoiceMinimum.setSize( 15 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling001800_AR2011N105_customerInvoiceMinimum, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N105" ); // AZJFRM2C.2450
	labelTabBilling001800_AR2011N105_customerInvoiceMinimum.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling001800_AR2011N105_customerInvoiceMinimum, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling001800_AR2011N105_customerInvoiceMinimum.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			12 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			15 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling001900_AR2011N127_isNoPriceOk.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling001900_AR2011N127_isNoPriceOk.setPreferredSize( sizeToReflect( checkBoxTabBilling001900_AR2011N127_isNoPriceOk.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling001900_AR2011N127_isNoPriceOk.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling001900_AR2011N127_isNoPriceOk, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				14 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling001900_AR2011N127_isNoPriceOk.getPreferredSize().height, checkBoxTabBilling001900_AR2011N127_isNoPriceOk.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling001900_AR2011N127_isNoPriceOk.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling001900_AR2011N127_isNoPriceOk.setName( "labelTabBilling001900_AR2011N127_isNoPriceOk" ); // AZJFRM2C.2250
	labelTabBilling001900_AR2011N127_isNoPriceOk.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling001900_AR2011N127_isNoPriceOk.setText( "No Price OK" );// AZJFRM2C.2385
	labelTabBilling001900_AR2011N127_isNoPriceOk.setSize( 11 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling001900_AR2011N127_isNoPriceOk, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N127" ); // AZJFRM2C.2450
	labelTabBilling001900_AR2011N127_isNoPriceOk.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling001900_AR2011N127_isNoPriceOk, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling001900_AR2011N127_isNoPriceOk.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			14 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			11 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling002000_AR2011N191_isBillPartialShipments.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling002000_AR2011N191_isBillPartialShipments.setPreferredSize( sizeToReflect( checkBoxTabBilling002000_AR2011N191_isBillPartialShipments.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling002000_AR2011N191_isBillPartialShipments.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling002000_AR2011N191_isBillPartialShipments, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				16 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling002000_AR2011N191_isBillPartialShipments.getPreferredSize().height, checkBoxTabBilling002000_AR2011N191_isBillPartialShipments.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling002000_AR2011N191_isBillPartialShipments.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling002000_AR2011N191_isBillPartialShipments.setName( "labelTabBilling002000_AR2011N191_isBillPartialShipments" ); // AZJFRM2C.2250
	labelTabBilling002000_AR2011N191_isBillPartialShipments.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling002000_AR2011N191_isBillPartialShipments.setText( "Bill Partial Shipments" );// AZJFRM2C.2385
	labelTabBilling002000_AR2011N191_isBillPartialShipments.setSize( 22 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling002000_AR2011N191_isBillPartialShipments, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N191" ); // AZJFRM2C.2450
	labelTabBilling002000_AR2011N191_isBillPartialShipments.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling002000_AR2011N191_isBillPartialShipments, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling002000_AR2011N191_isBillPartialShipments.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			16 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			22 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts.setPreferredSize( sizeToReflect( checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				18 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts.getPreferredSize().height, checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling002100_AR2011N192_isBillMultipleCerts.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling002100_AR2011N192_isBillMultipleCerts.setName( "labelTabBilling002100_AR2011N192_isBillMultipleCerts" ); // AZJFRM2C.2250
	labelTabBilling002100_AR2011N192_isBillMultipleCerts.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling002100_AR2011N192_isBillMultipleCerts.setText( "Bill Multiple Certs" );// AZJFRM2C.2385
	labelTabBilling002100_AR2011N192_isBillMultipleCerts.setSize( 19 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling002100_AR2011N192_isBillMultipleCerts, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N192" ); // AZJFRM2C.2450
	labelTabBilling002100_AR2011N192_isBillMultipleCerts.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling002100_AR2011N192_isBillMultipleCerts, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling002100_AR2011N192_isBillMultipleCerts.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			18 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			19 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS.setPreferredSize( sizeToReflect( checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				20 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS.getPreferredSize().height, checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling002200_AR2011N057_isPrintPriceOnPS.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling002200_AR2011N057_isPrintPriceOnPS.setName( "labelTabBilling002200_AR2011N057_isPrintPriceOnPS" ); // AZJFRM2C.2250
	labelTabBilling002200_AR2011N057_isPrintPriceOnPS.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling002200_AR2011N057_isPrintPriceOnPS.setText( "Print Price on P S." );// AZJFRM2C.2385
	labelTabBilling002200_AR2011N057_isPrintPriceOnPS.setSize( 19 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling002200_AR2011N057_isPrintPriceOnPS, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N057" ); // AZJFRM2C.2450
	labelTabBilling002200_AR2011N057_isPrintPriceOnPS.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling002200_AR2011N057_isPrintPriceOnPS, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling002200_AR2011N057_isPrintPriceOnPS.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			20 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			19 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling002300_AR2011N218_isEmailInvoices.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling002300_AR2011N218_isEmailInvoices.setPreferredSize( sizeToReflect( checkBoxTabBilling002300_AR2011N218_isEmailInvoices.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling002300_AR2011N218_isEmailInvoices.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling002300_AR2011N218_isEmailInvoices, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				22 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling002300_AR2011N218_isEmailInvoices.getPreferredSize().height, checkBoxTabBilling002300_AR2011N218_isEmailInvoices.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling002300_AR2011N218_isEmailInvoices.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling002300_AR2011N218_isEmailInvoices.setName( "labelTabBilling002300_AR2011N218_isEmailInvoices" ); // AZJFRM2C.2250
	labelTabBilling002300_AR2011N218_isEmailInvoices.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling002300_AR2011N218_isEmailInvoices.setText( "Email Invoices" );// AZJFRM2C.2385
	labelTabBilling002300_AR2011N218_isEmailInvoices.setSize( 14 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling002300_AR2011N218_isEmailInvoices, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N218" ); // AZJFRM2C.2450
	labelTabBilling002300_AR2011N218_isEmailInvoices.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling002300_AR2011N218_isEmailInvoices, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling002300_AR2011N218_isEmailInvoices.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			22 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			14 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail.setPreferredSize( sizeToReflect( checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail, new AbsoluteConstraints( // AZJFRM2C.1828
				55 *Global.fontWidth +0, // AZJFRM2C.1840
				22 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail.getPreferredSize().height, checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling002400_AR2011N190_isOneInvoicePerEmail.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling002400_AR2011N190_isOneInvoicePerEmail.setName( "labelTabBilling002400_AR2011N190_isOneInvoicePerEmail" ); // AZJFRM2C.2250
	labelTabBilling002400_AR2011N190_isOneInvoicePerEmail.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling002400_AR2011N190_isOneInvoicePerEmail.setText( "One Invoice Per Email" );// AZJFRM2C.2385
	labelTabBilling002400_AR2011N190_isOneInvoicePerEmail.setSize( 21 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling002400_AR2011N190_isOneInvoicePerEmail, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N190" ); // AZJFRM2C.2450
	labelTabBilling002400_AR2011N190_isOneInvoicePerEmail.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling002400_AR2011N190_isOneInvoicePerEmail, new AbsoluteConstraints( // AZJFRM2C.2505
			55 *Global.fontWidth - labelTabBilling002400_AR2011N190_isOneInvoicePerEmail.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			22 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			21 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.setPreferredSize( sizeToReflect( checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice, new AbsoluteConstraints( // AZJFRM2C.1828
				85 *Global.fontWidth +0, // AZJFRM2C.1840
				22 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.getPreferredSize().height, checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.setName( "labelTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice" ); // AZJFRM2C.2250
	labelTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.setText( "Print BarCode on Invoice" );// AZJFRM2C.2385
	labelTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.setSize( 24 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N112" ); // AZJFRM2C.2450
	labelTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice, new AbsoluteConstraints( // AZJFRM2C.2505
			85 *Global.fontWidth - labelTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			22 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			24 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation.setPreferredSize( sizeToReflect( checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				24 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation.getPreferredSize().height, checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling002600_AR2011N098_isSendPriceConfirmation.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling002600_AR2011N098_isSendPriceConfirmation.setName( "labelTabBilling002600_AR2011N098_isSendPriceConfirmation" ); // AZJFRM2C.2250
	labelTabBilling002600_AR2011N098_isSendPriceConfirmation.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling002600_AR2011N098_isSendPriceConfirmation.setText( "Uses price confirmation" );// AZJFRM2C.2385
	labelTabBilling002600_AR2011N098_isSendPriceConfirmation.setSize( 23 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling002600_AR2011N098_isSendPriceConfirmation, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N098" ); // AZJFRM2C.2450
	labelTabBilling002600_AR2011N098_isSendPriceConfirmation.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling002600_AR2011N098_isSendPriceConfirmation, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling002600_AR2011N098_isSendPriceConfirmation.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			24 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			23 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling002700_AR2011N118_isGroupedInvoice.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling002700_AR2011N118_isGroupedInvoice.setPreferredSize( sizeToReflect( checkBoxTabBilling002700_AR2011N118_isGroupedInvoice.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling002700_AR2011N118_isGroupedInvoice.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling002700_AR2011N118_isGroupedInvoice, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				26 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling002700_AR2011N118_isGroupedInvoice.getPreferredSize().height, checkBoxTabBilling002700_AR2011N118_isGroupedInvoice.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling002700_AR2011N118_isGroupedInvoice.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling002700_AR2011N118_isGroupedInvoice.setName( "labelTabBilling002700_AR2011N118_isGroupedInvoice" ); // AZJFRM2C.2250
	labelTabBilling002700_AR2011N118_isGroupedInvoice.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling002700_AR2011N118_isGroupedInvoice.setText( "Grouped Invoice" );// AZJFRM2C.2385
	labelTabBilling002700_AR2011N118_isGroupedInvoice.setSize( 15 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling002700_AR2011N118_isGroupedInvoice, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N118" ); // AZJFRM2C.2450
	labelTabBilling002700_AR2011N118_isGroupedInvoice.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling002700_AR2011N118_isGroupedInvoice, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling002700_AR2011N118_isGroupedInvoice.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			26 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			15 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling002800_AR2011N120_isBatchInvoice.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling002800_AR2011N120_isBatchInvoice.setPreferredSize( sizeToReflect( checkBoxTabBilling002800_AR2011N120_isBatchInvoice.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling002800_AR2011N120_isBatchInvoice.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling002800_AR2011N120_isBatchInvoice, new AbsoluteConstraints( // AZJFRM2C.1828
				55 *Global.fontWidth +0, // AZJFRM2C.1840
				26 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling002800_AR2011N120_isBatchInvoice.getPreferredSize().height, checkBoxTabBilling002800_AR2011N120_isBatchInvoice.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling002800_AR2011N120_isBatchInvoice.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling002800_AR2011N120_isBatchInvoice.setName( "labelTabBilling002800_AR2011N120_isBatchInvoice" ); // AZJFRM2C.2250
	labelTabBilling002800_AR2011N120_isBatchInvoice.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling002800_AR2011N120_isBatchInvoice.setText( "Batch Invoice" );// AZJFRM2C.2385
	labelTabBilling002800_AR2011N120_isBatchInvoice.setSize( 13 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling002800_AR2011N120_isBatchInvoice, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N120" ); // AZJFRM2C.2450
	labelTabBilling002800_AR2011N120_isBatchInvoice.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling002800_AR2011N120_isBatchInvoice, new AbsoluteConstraints( // AZJFRM2C.2505
			55 *Global.fontWidth - labelTabBilling002800_AR2011N120_isBatchInvoice.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			26 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			13 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice.setPreferredSize( sizeToReflect( checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice, new AbsoluteConstraints( // AZJFRM2C.1828
				85 *Global.fontWidth +0, // AZJFRM2C.1840
				26 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice.getPreferredSize().height, checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling002900_AR2011N193_isShowExpediteOnInvoice.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling002900_AR2011N193_isShowExpediteOnInvoice.setName( "labelTabBilling002900_AR2011N193_isShowExpediteOnInvoice" ); // AZJFRM2C.2250
	labelTabBilling002900_AR2011N193_isShowExpediteOnInvoice.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling002900_AR2011N193_isShowExpediteOnInvoice.setText( "Show Expedite on Invoice" );// AZJFRM2C.2385
	labelTabBilling002900_AR2011N193_isShowExpediteOnInvoice.setSize( 24 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling002900_AR2011N193_isShowExpediteOnInvoice, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N193" ); // AZJFRM2C.2450
	labelTabBilling002900_AR2011N193_isShowExpediteOnInvoice.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling002900_AR2011N193_isShowExpediteOnInvoice, new AbsoluteConstraints( // AZJFRM2C.2505
			85 *Global.fontWidth - labelTabBilling002900_AR2011N193_isShowExpediteOnInvoice.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			26 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			24 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.setPreferredSize( sizeToReflect( checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately, new AbsoluteConstraints( // AZJFRM2C.1828
				25 *Global.fontWidth +0, // AZJFRM2C.1840
				28 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.getPreferredSize().height, checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.setName( "labelTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately" ); // AZJFRM2C.2250
	labelTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.setText( "Price W.O.'s for P.O." );// AZJFRM2C.2385
	labelTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.setSize( 21 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N097" ); // AZJFRM2C.2450
	labelTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately, new AbsoluteConstraints( // AZJFRM2C.2505
			25 *Global.fontWidth - labelTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			28 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			21 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.setPreferredSize( sizeToReflect( checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder, new AbsoluteConstraints( // AZJFRM2C.1828
				55 *Global.fontWidth +0, // AZJFRM2C.1840
				28 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.getPreferredSize().height, checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.setName( "labelTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder" ); // AZJFRM2C.2250
	labelTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.setText( "One Invoice Per W.O." );// AZJFRM2C.2385
	labelTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.setSize( 20 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N108" ); // AZJFRM2C.2450
	labelTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder, new AbsoluteConstraints( // AZJFRM2C.2505
			55 *Global.fontWidth - labelTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			28 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			20 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.setPreferredSize( sizeToReflect( checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.isVisible() ) // AZJFRM2C.1816
		TabBillinghpane006001.add( checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder, new AbsoluteConstraints( // AZJFRM2C.1828
				85 *Global.fontWidth +0, // AZJFRM2C.1840
				28 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.getPreferredSize().height, checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.setName( "labelTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder" ); // AZJFRM2C.2250
	labelTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.setText( "One Invoice per P.O." );// AZJFRM2C.2385
	labelTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.setSize( 20 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N109" ); // AZJFRM2C.2450
	labelTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabBillinghpane006001.add( labelTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder, new AbsoluteConstraints( // AZJFRM2C.2505
			85 *Global.fontWidth - labelTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			28 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			20 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	} // AZJFRM2C.410
	public void initTabCredit() { // AZJFRM2C.425
		JComponent currComponent; String featureId; // AZJFRM2C.440
		MouseAdapterForBrFrame mouseClickListener =new MouseAdapterForBrFrame(); // AZJFRM2C.455
		mouseAdapters.add( mouseClickListener ); // AZJFRM2C.470
	textFieldTabCredit001000_AR2011A045_arTermsId.setDocument( new limitInputDocument( 6 ) ); // AZJFRM2C.1404
	textFieldTabCredit001000_AR2011A045_arTermsId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCredit001000_AR2011A045_arTermsId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCredit001000_AR2011A045_arTermsId.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( textFieldTabCredit001000_AR2011A045_arTermsId, new AbsoluteConstraints( // AZJFRM2C.1828
				14 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabCredit001000_AR2011A045_arTermsId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabCredit001000_AR2011A045_arTermsId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose AR Terms ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabCredit001000_AR2011A045_arTermsId( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabCredit001000_AR2011A045_arTermsId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabCredithpane006001.add( currComponent, new AbsoluteConstraints( 14 *Global.fontWidth+textFieldTabCredit001000_AR2011A045_arTermsId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 1 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabCredit001000_AR2011A045_arTermsId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit001000_AR2011A045_arTermsId.setName( "labelTabCredit001000_AR2011A045_arTermsId" ); // AZJFRM2C.2250
	labelTabCredit001000_AR2011A045_arTermsId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit001000_AR2011A045_arTermsId.setText( "ARTerms" );// AZJFRM2C.2385
	labelTabCredit001000_AR2011A045_arTermsId.setSize( 7 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit001000_AR2011A045_arTermsId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A045" ); // AZJFRM2C.2450
	labelTabCredit001000_AR2011A045_arTermsId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit001000_AR2011A045_arTermsId, new AbsoluteConstraints( // AZJFRM2C.2505
			14 *Global.fontWidth - labelTabCredit001000_AR2011A045_arTermsId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabCredit001000_AR2011A045_arTermsId.setName( "labelDescTabCredit001000_AR2011A045_arTermsId" ); // AZJFRM2C.2820
	labelDescTabCredit001000_AR2011A045_arTermsId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2905
	TabCredithpane006001.add( labelDescTabCredit001000_AR2011A045_arTermsId, new AbsoluteConstraints( 14 *Global.fontWidth+textFieldTabCredit001000_AR2011A045_arTermsId.getPreferredSize().width + dataDescMargin( 14 ) +0, 1 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabCredit001000_AR2011A045_arTermsId.setForeground( ColorCache.find.with( 125,125,255 ) ); // AZJFRM2C.2970
	labelDescTabCredit001000_AR2011A045_arTermsId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.3000
	textFieldTabCredit001100_AR2011A046_creditLimitId.setDocument( new limitInputDocument( 20 ) ); // AZJFRM2C.1404
	textFieldTabCredit001100_AR2011A046_creditLimitId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCredit001100_AR2011A046_creditLimitId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCredit001100_AR2011A046_creditLimitId.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( textFieldTabCredit001100_AR2011A046_creditLimitId, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabCredit001100_AR2011A046_creditLimitId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabCredit001100_AR2011A046_creditLimitId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Credit Limit ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabCredit001100_AR2011A046_creditLimitId( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabCredit001100_AR2011A046_creditLimitId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabCredithpane006001.add( currComponent, new AbsoluteConstraints( 18 *Global.fontWidth+textFieldTabCredit001100_AR2011A046_creditLimitId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 3 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabCredit001100_AR2011A046_creditLimitId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit001100_AR2011A046_creditLimitId.setName( "labelTabCredit001100_AR2011A046_creditLimitId" ); // AZJFRM2C.2250
	labelTabCredit001100_AR2011A046_creditLimitId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit001100_AR2011A046_creditLimitId.setText( "Credit Limit" );// AZJFRM2C.2385
	labelTabCredit001100_AR2011A046_creditLimitId.setSize( 12 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit001100_AR2011A046_creditLimitId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A046" ); // AZJFRM2C.2450
	labelTabCredit001100_AR2011A046_creditLimitId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit001100_AR2011A046_creditLimitId, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabCredit001100_AR2011A046_creditLimitId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			12 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabCredit001100_AR2011A046_creditLimitId.setName( "labelDescTabCredit001100_AR2011A046_creditLimitId" ); // AZJFRM2C.2820
	labelDescTabCredit001100_AR2011A046_creditLimitId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2905
	TabCredithpane006001.add( labelDescTabCredit001100_AR2011A046_creditLimitId, new AbsoluteConstraints( 18 *Global.fontWidth+textFieldTabCredit001100_AR2011A046_creditLimitId.getPreferredSize().width + dataDescMargin( 14 ) +0, 3 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabCredit001100_AR2011A046_creditLimitId.setForeground( ColorCache.find.with( 125,125,255 ) ); // AZJFRM2C.2970
	labelDescTabCredit001100_AR2011A046_creditLimitId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.3000
	textFieldTabCredit001200_AR2011N035_creditLimit.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabCredit001200_AR2011N035_creditLimit.setDocument( new limitInputDocument( 10 ) ); // AZJFRM2C.1404
	textFieldTabCredit001200_AR2011N035_creditLimit.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCredit001200_AR2011N035_creditLimit.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCredit001200_AR2011N035_creditLimit.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( textFieldTabCredit001200_AR2011N035_creditLimit, new AbsoluteConstraints( // AZJFRM2C.1828
				83 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCredit001200_AR2011N035_creditLimit.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit001200_AR2011N035_creditLimit.setName( "labelTabCredit001200_AR2011N035_creditLimit" ); // AZJFRM2C.2250
	labelTabCredit001200_AR2011N035_creditLimit.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit001200_AR2011N035_creditLimit.setText( "Credit Limit" );// AZJFRM2C.2385
	labelTabCredit001200_AR2011N035_creditLimit.setSize( 12 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit001200_AR2011N035_creditLimit, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N035" ); // AZJFRM2C.2450
	labelTabCredit001200_AR2011N035_creditLimit.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit001200_AR2011N035_creditLimit, new AbsoluteConstraints( // AZJFRM2C.2505
			83 *Global.fontWidth - labelTabCredit001200_AR2011N035_creditLimit.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			12 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCredit001300_AR2011A090_creditStatus.setDocument( new limitInputDocument( 10 ) ); // AZJFRM2C.1404
	textFieldTabCredit001300_AR2011A090_creditStatus.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCredit001300_AR2011A090_creditStatus.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCredit001300_AR2011A090_creditStatus.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( textFieldTabCredit001300_AR2011A090_creditStatus, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				5 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabCredit001300_AR2011A090_creditStatus; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabCredit001300_AR2011A090_creditStatus" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Credit Status" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabCredit001300_AR2011A090_creditStatus( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabCredit001300_AR2011A090_creditStatus.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabCredithpane006001.add( currComponent, new AbsoluteConstraints( 18 *Global.fontWidth+textFieldTabCredit001300_AR2011A090_creditStatus.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 5 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabCredit001300_AR2011A090_creditStatus.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit001300_AR2011A090_creditStatus.setName( "labelTabCredit001300_AR2011A090_creditStatus" ); // AZJFRM2C.2250
	labelTabCredit001300_AR2011A090_creditStatus.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit001300_AR2011A090_creditStatus.setText( "Credit Status" );// AZJFRM2C.2385
	labelTabCredit001300_AR2011A090_creditStatus.setSize( 13 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit001300_AR2011A090_creditStatus, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A090" ); // AZJFRM2C.2450
	labelTabCredit001300_AR2011A090_creditStatus.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit001300_AR2011A090_creditStatus, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabCredit001300_AR2011A090_creditStatus.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			13 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabCredit001300_AR2011A090_creditStatus.setName( "labelDescTabCredit001300_AR2011A090_creditStatus" ); // AZJFRM2C.2820
	labelDescTabCredit001300_AR2011A090_creditStatus.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2905
	TabCredithpane006001.add( labelDescTabCredit001300_AR2011A090_creditStatus, new AbsoluteConstraints( 18 *Global.fontWidth+textFieldTabCredit001300_AR2011A090_creditStatus.getPreferredSize().width + dataDescMargin( 14 ) +0, 5 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabCredit001300_AR2011A090_creditStatus.setForeground( ColorCache.find.with( 125,125,255 ) ); // AZJFRM2C.2970
	labelDescTabCredit001300_AR2011A090_creditStatus.setFont( FontCache.find.with("Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.3000
	checkBoxTabCredit001400_AR2011N130_isCreditHold.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabCredit001400_AR2011N130_isCreditHold.setPreferredSize( sizeToReflect( checkBoxTabCredit001400_AR2011N130_isCreditHold.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabCredit001400_AR2011N130_isCreditHold.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( checkBoxTabCredit001400_AR2011N130_isCreditHold, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				7 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabCredit001400_AR2011N130_isCreditHold.getPreferredSize().height, checkBoxTabCredit001400_AR2011N130_isCreditHold.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabCredit001400_AR2011N130_isCreditHold.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit001400_AR2011N130_isCreditHold.setName( "labelTabCredit001400_AR2011N130_isCreditHold" ); // AZJFRM2C.2250
	labelTabCredit001400_AR2011N130_isCreditHold.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit001400_AR2011N130_isCreditHold.setText( "Credit Hold" );// AZJFRM2C.2385
	labelTabCredit001400_AR2011N130_isCreditHold.setSize( 11 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit001400_AR2011N130_isCreditHold, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N130" ); // AZJFRM2C.2450
	labelTabCredit001400_AR2011N130_isCreditHold.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit001400_AR2011N130_isCreditHold, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabCredit001400_AR2011N130_isCreditHold.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			7 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			11 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	dateChooserTabCredit001500_AR2011N151_creditHoldDate.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( dateChooserTabCredit001500_AR2011N151_creditHoldDate.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( dateChooserTabCredit001500_AR2011N151_creditHoldDate, new AbsoluteConstraints( // AZJFRM2C.1828
				78 *Global.fontWidth +0, // AZJFRM2C.1840
				7 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCredit001500_AR2011N151_creditHoldDate.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit001500_AR2011N151_creditHoldDate.setName( "labelTabCredit001500_AR2011N151_creditHoldDate" ); // AZJFRM2C.2250
	labelTabCredit001500_AR2011N151_creditHoldDate.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit001500_AR2011N151_creditHoldDate.setText( "Date" );// AZJFRM2C.2385
	labelTabCredit001500_AR2011N151_creditHoldDate.setSize( 4 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit001500_AR2011N151_creditHoldDate, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N151" ); // AZJFRM2C.2450
	labelTabCredit001500_AR2011N151_creditHoldDate.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit001500_AR2011N151_creditHoldDate, new AbsoluteConstraints( // AZJFRM2C.2505
			78 *Global.fontWidth - labelTabCredit001500_AR2011N151_creditHoldDate.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			7 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			4 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabCredit001600_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabCredit001600_AZ9999A999_universalLabel.setName( "labelTabCredit001600_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabCredit001600_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit001600_AZ9999A999_universalLabel.setText( "Restrictions below apply." );// AZJFRM2C.2385
	labelTabCredit001600_AZ9999A999_universalLabel.setSize( 25 *14, -1 ); // AZJFRM2C.2405
	TabCredithpane006001.add( labelTabCredit001600_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			28 *Global.fontWidth +0, // AZJFRM2C.2520
			7 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			25 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabCredit001700_AR2011N131_isOrderEntryHold.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabCredit001700_AR2011N131_isOrderEntryHold.setPreferredSize( sizeToReflect( checkBoxTabCredit001700_AR2011N131_isOrderEntryHold.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabCredit001700_AR2011N131_isOrderEntryHold.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( checkBoxTabCredit001700_AR2011N131_isOrderEntryHold, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				9 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabCredit001700_AR2011N131_isOrderEntryHold.getPreferredSize().height, checkBoxTabCredit001700_AR2011N131_isOrderEntryHold.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabCredit001700_AR2011N131_isOrderEntryHold.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit001700_AR2011N131_isOrderEntryHold.setName( "labelTabCredit001700_AR2011N131_isOrderEntryHold" ); // AZJFRM2C.2250
	labelTabCredit001700_AR2011N131_isOrderEntryHold.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit001700_AR2011N131_isOrderEntryHold.setText( "Order Entry Hold" );// AZJFRM2C.2385
	labelTabCredit001700_AR2011N131_isOrderEntryHold.setSize( 16 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit001700_AR2011N131_isOrderEntryHold, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N131" ); // AZJFRM2C.2450
	labelTabCredit001700_AR2011N131_isOrderEntryHold.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit001700_AR2011N131_isOrderEntryHold, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabCredit001700_AR2011N131_isOrderEntryHold.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			9 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			16 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabCredit001800_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabCredit001800_AZ9999A999_universalLabel.setName( "labelTabCredit001800_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabCredit001800_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit001800_AZ9999A999_universalLabel.setText( "Place on Credit HOLD (MRB) at Order Entry" );// AZJFRM2C.2385
	labelTabCredit001800_AZ9999A999_universalLabel.setSize( 41 *14, -1 ); // AZJFRM2C.2405
	TabCredithpane006001.add( labelTabCredit001800_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			28 *Global.fontWidth +0, // AZJFRM2C.2520
			9 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			41 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabCredit001900_AR2011N132_isShippingHold.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabCredit001900_AR2011N132_isShippingHold.setPreferredSize( sizeToReflect( checkBoxTabCredit001900_AR2011N132_isShippingHold.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabCredit001900_AR2011N132_isShippingHold.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( checkBoxTabCredit001900_AR2011N132_isShippingHold, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				11 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabCredit001900_AR2011N132_isShippingHold.getPreferredSize().height, checkBoxTabCredit001900_AR2011N132_isShippingHold.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabCredit001900_AR2011N132_isShippingHold.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit001900_AR2011N132_isShippingHold.setName( "labelTabCredit001900_AR2011N132_isShippingHold" ); // AZJFRM2C.2250
	labelTabCredit001900_AR2011N132_isShippingHold.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit001900_AR2011N132_isShippingHold.setText( "Shipping Hold" );// AZJFRM2C.2385
	labelTabCredit001900_AR2011N132_isShippingHold.setSize( 13 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit001900_AR2011N132_isShippingHold, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N132" ); // AZJFRM2C.2450
	labelTabCredit001900_AR2011N132_isShippingHold.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit001900_AR2011N132_isShippingHold, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabCredit001900_AR2011N132_isShippingHold.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			11 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			13 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabCredit002000_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabCredit002000_AZ9999A999_universalLabel.setName( "labelTabCredit002000_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabCredit002000_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit002000_AZ9999A999_universalLabel.setText( "Warn User at Packing Slip Generation" );// AZJFRM2C.2385
	labelTabCredit002000_AZ9999A999_universalLabel.setSize( 36 *14, -1 ); // AZJFRM2C.2405
	TabCredithpane006001.add( labelTabCredit002000_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			28 *Global.fontWidth +0, // AZJFRM2C.2520
			11 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			36 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabCredit002100_AR2011N133_isAutoCreditHold.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabCredit002100_AR2011N133_isAutoCreditHold.setPreferredSize( sizeToReflect( checkBoxTabCredit002100_AR2011N133_isAutoCreditHold.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabCredit002100_AR2011N133_isAutoCreditHold.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( checkBoxTabCredit002100_AR2011N133_isAutoCreditHold, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				13 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabCredit002100_AR2011N133_isAutoCreditHold.getPreferredSize().height, checkBoxTabCredit002100_AR2011N133_isAutoCreditHold.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabCredit002100_AR2011N133_isAutoCreditHold.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit002100_AR2011N133_isAutoCreditHold.setName( "labelTabCredit002100_AR2011N133_isAutoCreditHold" ); // AZJFRM2C.2250
	labelTabCredit002100_AR2011N133_isAutoCreditHold.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit002100_AR2011N133_isAutoCreditHold.setText( "Auto Credit Hold" );// AZJFRM2C.2385
	labelTabCredit002100_AR2011N133_isAutoCreditHold.setSize( 16 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit002100_AR2011N133_isAutoCreditHold, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N133" ); // AZJFRM2C.2450
	labelTabCredit002100_AR2011N133_isAutoCreditHold.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit002100_AR2011N133_isAutoCreditHold, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabCredit002100_AR2011N133_isAutoCreditHold.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			13 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			16 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabCredit002200_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabCredit002200_AZ9999A999_universalLabel.setName( "labelTabCredit002200_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabCredit002200_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit002200_AZ9999A999_universalLabel.setText( "Automatically apply Credit Hold (IF)." );// AZJFRM2C.2385
	labelTabCredit002200_AZ9999A999_universalLabel.setSize( 37 *14, -1 ); // AZJFRM2C.2405
	TabCredithpane006001.add( labelTabCredit002200_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			28 *Global.fontWidth +0, // AZJFRM2C.2520
			13 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			37 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation.setPreferredSize( sizeToReflect( checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				15 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation.getPreferredSize().height, checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabCredit002300_AR2011N098_isSendPriceConfirmation.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit002300_AR2011N098_isSendPriceConfirmation.setName( "labelTabCredit002300_AR2011N098_isSendPriceConfirmation" ); // AZJFRM2C.2250
	labelTabCredit002300_AR2011N098_isSendPriceConfirmation.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit002300_AR2011N098_isSendPriceConfirmation.setText( "Confirm Price" );// AZJFRM2C.2385
	labelTabCredit002300_AR2011N098_isSendPriceConfirmation.setSize( 13 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit002300_AR2011N098_isSendPriceConfirmation, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N098" ); // AZJFRM2C.2450
	labelTabCredit002300_AR2011N098_isSendPriceConfirmation.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit002300_AR2011N098_isSendPriceConfirmation, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabCredit002300_AR2011N098_isSendPriceConfirmation.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			15 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			13 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabCredit002400_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabCredit002400_AZ9999A999_universalLabel.setName( "labelTabCredit002400_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabCredit002400_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit002400_AZ9999A999_universalLabel.setText( "Send Price Confirmation" );// AZJFRM2C.2385
	labelTabCredit002400_AZ9999A999_universalLabel.setSize( 23 *14, -1 ); // AZJFRM2C.2405
	TabCredithpane006001.add( labelTabCredit002400_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			28 *Global.fontWidth +0, // AZJFRM2C.2520
			15 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			23 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCredit002500_AR2011N035_creditLimit.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabCredit002500_AR2011N035_creditLimit.setDocument( new limitInputDocument( 10 ) ); // AZJFRM2C.1404
	textFieldTabCredit002500_AR2011N035_creditLimit.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCredit002500_AR2011N035_creditLimit.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCredit002500_AR2011N035_creditLimit.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( textFieldTabCredit002500_AR2011N035_creditLimit, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				17 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCredit002500_AR2011N035_creditLimit.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit002500_AR2011N035_creditLimit.setName( "labelTabCredit002500_AR2011N035_creditLimit" ); // AZJFRM2C.2250
	labelTabCredit002500_AR2011N035_creditLimit.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit002500_AR2011N035_creditLimit.setText( "Credit Limit" );// AZJFRM2C.2385
	labelTabCredit002500_AR2011N035_creditLimit.setSize( 12 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit002500_AR2011N035_creditLimit, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N035" ); // AZJFRM2C.2450
	labelTabCredit002500_AR2011N035_creditLimit.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit002500_AR2011N035_creditLimit, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabCredit002500_AR2011N035_creditLimit.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			17 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			12 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabCredit002600_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabCredit002600_AZ9999A999_universalLabel.setName( "labelTabCredit002600_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabCredit002600_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit002600_AZ9999A999_universalLabel.setText( "Hold when Credit Balance exceeds this." );// AZJFRM2C.2385
	labelTabCredit002600_AZ9999A999_universalLabel.setSize( 38 *14, -1 ); // AZJFRM2C.2405
	TabCredithpane006001.add( labelTabCredit002600_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			17 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			38 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCredit002700_AR2011N036_highCreditBalance.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabCredit002700_AR2011N036_highCreditBalance.setDocument( new limitInputDocument( 10 ) ); // AZJFRM2C.1404
	textFieldTabCredit002700_AR2011N036_highCreditBalance.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCredit002700_AR2011N036_highCreditBalance.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCredit002700_AR2011N036_highCreditBalance.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( textFieldTabCredit002700_AR2011N036_highCreditBalance, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				19 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCredit002700_AR2011N036_highCreditBalance.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit002700_AR2011N036_highCreditBalance.setName( "labelTabCredit002700_AR2011N036_highCreditBalance" ); // AZJFRM2C.2250
	labelTabCredit002700_AR2011N036_highCreditBalance.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit002700_AR2011N036_highCreditBalance.setText( "High Credit" );// AZJFRM2C.2385
	labelTabCredit002700_AR2011N036_highCreditBalance.setSize( 11 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit002700_AR2011N036_highCreditBalance, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N036" ); // AZJFRM2C.2450
	labelTabCredit002700_AR2011N036_highCreditBalance.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit002700_AR2011N036_highCreditBalance, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabCredit002700_AR2011N036_highCreditBalance.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			19 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			11 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabCredit002800_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabCredit002800_AZ9999A999_universalLabel.setName( "labelTabCredit002800_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabCredit002800_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit002800_AZ9999A999_universalLabel.setText( "Credit Balance High Point" );// AZJFRM2C.2385
	labelTabCredit002800_AZ9999A999_universalLabel.setSize( 25 *14, -1 ); // AZJFRM2C.2405
	TabCredithpane006001.add( labelTabCredit002800_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			19 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			25 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabCredit002900_AR2011N135_isPoRequired.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabCredit002900_AR2011N135_isPoRequired.setPreferredSize( sizeToReflect( checkBoxTabCredit002900_AR2011N135_isPoRequired.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabCredit002900_AR2011N135_isPoRequired.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( checkBoxTabCredit002900_AR2011N135_isPoRequired, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				21 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabCredit002900_AR2011N135_isPoRequired.getPreferredSize().height, checkBoxTabCredit002900_AR2011N135_isPoRequired.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabCredit002900_AR2011N135_isPoRequired.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit002900_AR2011N135_isPoRequired.setName( "labelTabCredit002900_AR2011N135_isPoRequired" ); // AZJFRM2C.2250
	labelTabCredit002900_AR2011N135_isPoRequired.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit002900_AR2011N135_isPoRequired.setText( "PO Required" );// AZJFRM2C.2385
	labelTabCredit002900_AR2011N135_isPoRequired.setSize( 11 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit002900_AR2011N135_isPoRequired, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N135" ); // AZJFRM2C.2450
	labelTabCredit002900_AR2011N135_isPoRequired.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit002900_AR2011N135_isPoRequired, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabCredit002900_AR2011N135_isPoRequired.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			21 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			11 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabCredit003000_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabCredit003000_AZ9999A999_universalLabel.setName( "labelTabCredit003000_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabCredit003000_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit003000_AZ9999A999_universalLabel.setText( "Require a Purchase Order including Changes" );// AZJFRM2C.2385
	labelTabCredit003000_AZ9999A999_universalLabel.setSize( 42 *14, -1 ); // AZJFRM2C.2405
	TabCredithpane006001.add( labelTabCredit003000_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			28 *Global.fontWidth +0, // AZJFRM2C.2520
			21 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			42 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCredit003100_AR2011A058_blanketPo.setDocument( new limitInputDocument( 20 ) ); // AZJFRM2C.1404
	textFieldTabCredit003100_AR2011A058_blanketPo.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCredit003100_AR2011A058_blanketPo.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCredit003100_AR2011A058_blanketPo.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( textFieldTabCredit003100_AR2011A058_blanketPo, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				23 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCredit003100_AR2011A058_blanketPo.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit003100_AR2011A058_blanketPo.setName( "labelTabCredit003100_AR2011A058_blanketPo" ); // AZJFRM2C.2250
	labelTabCredit003100_AR2011A058_blanketPo.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit003100_AR2011A058_blanketPo.setText( "Blanket PO" );// AZJFRM2C.2385
	labelTabCredit003100_AR2011A058_blanketPo.setSize( 10 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit003100_AR2011A058_blanketPo, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A058" ); // AZJFRM2C.2450
	labelTabCredit003100_AR2011A058_blanketPo.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit003100_AR2011A058_blanketPo, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabCredit003100_AR2011A058_blanketPo.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			23 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			10 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabCredit003200_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabCredit003200_AZ9999A999_universalLabel.setName( "labelTabCredit003200_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabCredit003200_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit003200_AZ9999A999_universalLabel.setText( "Default W.O. Purchase Order to this." );// AZJFRM2C.2385
	labelTabCredit003200_AZ9999A999_universalLabel.setSize( 36 *14, -1 ); // AZJFRM2C.2405
	TabCredithpane006001.add( labelTabCredit003200_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			43 *Global.fontWidth +0, // AZJFRM2C.2520
			23 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			36 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCredit003300_AR2011N054_quotesGoodForDays.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabCredit003300_AR2011N054_quotesGoodForDays.setDocument( new limitInputDocument( 3 ) ); // AZJFRM2C.1404
	textFieldTabCredit003300_AR2011N054_quotesGoodForDays.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCredit003300_AR2011N054_quotesGoodForDays.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCredit003300_AR2011N054_quotesGoodForDays.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( textFieldTabCredit003300_AR2011N054_quotesGoodForDays, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				25 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCredit003300_AR2011N054_quotesGoodForDays.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit003300_AR2011N054_quotesGoodForDays.setName( "labelTabCredit003300_AR2011N054_quotesGoodForDays" ); // AZJFRM2C.2250
	labelTabCredit003300_AR2011N054_quotesGoodForDays.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit003300_AR2011N054_quotesGoodForDays.setText( "Price Days" );// AZJFRM2C.2385
	labelTabCredit003300_AR2011N054_quotesGoodForDays.setSize( 10 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit003300_AR2011N054_quotesGoodForDays, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N054" ); // AZJFRM2C.2450
	labelTabCredit003300_AR2011N054_quotesGoodForDays.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit003300_AR2011N054_quotesGoodForDays, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabCredit003300_AR2011N054_quotesGoodForDays.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			25 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			10 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabCredit003400_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabCredit003400_AZ9999A999_universalLabel.setName( "labelTabCredit003400_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabCredit003400_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit003400_AZ9999A999_universalLabel.setText( "Prices and Quotes are Good for X Days" );// AZJFRM2C.2385
	labelTabCredit003400_AZ9999A999_universalLabel.setSize( 37 *14, -1 ); // AZJFRM2C.2405
	TabCredithpane006001.add( labelTabCredit003400_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			28 *Global.fontWidth +0, // AZJFRM2C.2520
			25 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			37 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned.setPreferredSize( sizeToReflect( checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned, new AbsoluteConstraints( // AZJFRM2C.1828
				128 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned.getPreferredSize().height, checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabCredit003500_AR2011N091_isCreditApplicationSigned.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit003500_AR2011N091_isCreditApplicationSigned.setName( "labelTabCredit003500_AR2011N091_isCreditApplicationSigned" ); // AZJFRM2C.2250
	labelTabCredit003500_AR2011N091_isCreditApplicationSigned.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit003500_AR2011N091_isCreditApplicationSigned.setText( "Credit Application Signed" );// AZJFRM2C.2385
	labelTabCredit003500_AR2011N091_isCreditApplicationSigned.setSize( 25 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit003500_AR2011N091_isCreditApplicationSigned, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N091" ); // AZJFRM2C.2450
	labelTabCredit003500_AR2011N091_isCreditApplicationSigned.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit003500_AR2011N091_isCreditApplicationSigned, new AbsoluteConstraints( // AZJFRM2C.2505
			128 *Global.fontWidth - labelTabCredit003500_AR2011N091_isCreditApplicationSigned.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			25 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCredit003600_AR2011A018_currencyId.setDocument( new limitInputDocument( 3 ) ); // AZJFRM2C.1404
	textFieldTabCredit003600_AR2011A018_currencyId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCredit003600_AR2011A018_currencyId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCredit003600_AR2011A018_currencyId.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( textFieldTabCredit003600_AR2011A018_currencyId, new AbsoluteConstraints( // AZJFRM2C.1828
				128 *Global.fontWidth +0, // AZJFRM2C.1840
				5 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabCredit003600_AR2011A018_currencyId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabCredit003600_AR2011A018_currencyId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Currency ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabCredit003600_AR2011A018_currencyId( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabCredit003600_AR2011A018_currencyId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabCredithpane006001.add( currComponent, new AbsoluteConstraints( 128 *Global.fontWidth+textFieldTabCredit003600_AR2011A018_currencyId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 5 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabCredit003600_AR2011A018_currencyId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit003600_AR2011A018_currencyId.setName( "labelTabCredit003600_AR2011A018_currencyId" ); // AZJFRM2C.2250
	labelTabCredit003600_AR2011A018_currencyId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit003600_AR2011A018_currencyId.setText( "Currency" );// AZJFRM2C.2385
	labelTabCredit003600_AR2011A018_currencyId.setSize( 8 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit003600_AR2011A018_currencyId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A018" ); // AZJFRM2C.2450
	labelTabCredit003600_AR2011A018_currencyId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit003600_AR2011A018_currencyId, new AbsoluteConstraints( // AZJFRM2C.2505
			128 *Global.fontWidth - labelTabCredit003600_AR2011A018_currencyId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			8 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabCredit003600_AR2011A018_currencyId.setName( "labelDescTabCredit003600_AR2011A018_currencyId" ); // AZJFRM2C.2820
	labelDescTabCredit003600_AR2011A018_currencyId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2905
	TabCredithpane006001.add( labelDescTabCredit003600_AR2011A018_currencyId, new AbsoluteConstraints( 128 *Global.fontWidth+textFieldTabCredit003600_AR2011A018_currencyId.getPreferredSize().width + dataDescMargin( 14 ) +0, 5 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabCredit003600_AR2011A018_currencyId.setForeground( ColorCache.find.with( 125,125,255 ) ); // AZJFRM2C.2970
	labelDescTabCredit003600_AR2011A018_currencyId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.3000
	textFieldTabCredit003700_AR2011A059_federalTaxId.setDocument( new limitInputDocument( 30 ) ); // AZJFRM2C.1404
	textFieldTabCredit003700_AR2011A059_federalTaxId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCredit003700_AR2011A059_federalTaxId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCredit003700_AR2011A059_federalTaxId.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( textFieldTabCredit003700_AR2011A059_federalTaxId, new AbsoluteConstraints( // AZJFRM2C.1828
				108 *Global.fontWidth +0, // AZJFRM2C.1840
				7 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCredit003700_AR2011A059_federalTaxId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit003700_AR2011A059_federalTaxId.setName( "labelTabCredit003700_AR2011A059_federalTaxId" ); // AZJFRM2C.2250
	labelTabCredit003700_AR2011A059_federalTaxId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit003700_AR2011A059_federalTaxId.setText( "Federal Tax ID" );// AZJFRM2C.2385
	labelTabCredit003700_AR2011A059_federalTaxId.setSize( 14 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit003700_AR2011A059_federalTaxId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A059" ); // AZJFRM2C.2450
	labelTabCredit003700_AR2011A059_federalTaxId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit003700_AR2011A059_federalTaxId, new AbsoluteConstraints( // AZJFRM2C.2505
			108 *Global.fontWidth - labelTabCredit003700_AR2011A059_federalTaxId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			7 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			14 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCredit003800_AR2011A063_taxExemptId.setDocument( new limitInputDocument( 30 ) ); // AZJFRM2C.1404
	textFieldTabCredit003800_AR2011A063_taxExemptId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCredit003800_AR2011A063_taxExemptId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCredit003800_AR2011A063_taxExemptId.isVisible() ) // AZJFRM2C.1816
		TabCredithpane006001.add( textFieldTabCredit003800_AR2011A063_taxExemptId, new AbsoluteConstraints( // AZJFRM2C.1828
				108 *Global.fontWidth +0, // AZJFRM2C.1840
				9 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCredit003800_AR2011A063_taxExemptId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCredit003800_AR2011A063_taxExemptId.setName( "labelTabCredit003800_AR2011A063_taxExemptId" ); // AZJFRM2C.2250
	labelTabCredit003800_AR2011A063_taxExemptId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCredit003800_AR2011A063_taxExemptId.setText( "Tax Exempt ID" );// AZJFRM2C.2385
	labelTabCredit003800_AR2011A063_taxExemptId.setSize( 13 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCredit003800_AR2011A063_taxExemptId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A063" ); // AZJFRM2C.2450
	labelTabCredit003800_AR2011A063_taxExemptId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCredithpane006001.add( labelTabCredit003800_AR2011A063_taxExemptId, new AbsoluteConstraints( // AZJFRM2C.2505
			108 *Global.fontWidth - labelTabCredit003800_AR2011A063_taxExemptId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			9 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			13 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	} // AZJFRM2C.410
	public void initTabQuality() { // AZJFRM2C.425
		JComponent currComponent; String featureId; // AZJFRM2C.440
		MouseAdapterForBrFrame mouseClickListener =new MouseAdapterForBrFrame(); // AZJFRM2C.455
		mouseAdapters.add( mouseClickListener ); // AZJFRM2C.470
	checkBoxTabQuality001000_AR2011N128_isAllowWoItemList.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabQuality001000_AR2011N128_isAllowWoItemList.setPreferredSize( sizeToReflect( checkBoxTabQuality001000_AR2011N128_isAllowWoItemList.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabQuality001000_AR2011N128_isAllowWoItemList.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( checkBoxTabQuality001000_AR2011N128_isAllowWoItemList, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabQuality001000_AR2011N128_isAllowWoItemList.getPreferredSize().height, checkBoxTabQuality001000_AR2011N128_isAllowWoItemList.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality001000_AR2011N128_isAllowWoItemList.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality001000_AR2011N128_isAllowWoItemList.setName( "labelTabQuality001000_AR2011N128_isAllowWoItemList" ); // AZJFRM2C.2250
	labelTabQuality001000_AR2011N128_isAllowWoItemList.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality001000_AR2011N128_isAllowWoItemList.setText( "Allow WO Item List" );// AZJFRM2C.2385
	labelTabQuality001000_AR2011N128_isAllowWoItemList.setSize( 18 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality001000_AR2011N128_isAllowWoItemList, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N128" ); // AZJFRM2C.2450
	labelTabQuality001000_AR2011N128_isAllowWoItemList.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality001000_AR2011N128_isAllowWoItemList, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality001000_AR2011N128_isAllowWoItemList.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			18 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality001100_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality001100_AZ9999A999_universalLabel.setName( "labelTabQuality001100_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabQuality001100_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality001100_AZ9999A999_universalLabel.setText( "Allow WorkOrders with Multiple Items" );// AZJFRM2C.2385
	labelTabQuality001100_AZ9999A999_universalLabel.setSize( 36 *14, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality001100_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			36 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabQuality001200_AR2011N080_isReview.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabQuality001200_AR2011N080_isReview.setPreferredSize( sizeToReflect( checkBoxTabQuality001200_AR2011N080_isReview.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabQuality001200_AR2011N080_isReview.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( checkBoxTabQuality001200_AR2011N080_isReview, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabQuality001200_AR2011N080_isReview.getPreferredSize().height, checkBoxTabQuality001200_AR2011N080_isReview.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality001200_AR2011N080_isReview.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality001200_AR2011N080_isReview.setName( "labelTabQuality001200_AR2011N080_isReview" ); // AZJFRM2C.2250
	labelTabQuality001200_AR2011N080_isReview.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality001200_AR2011N080_isReview.setText( "Review this Customer" );// AZJFRM2C.2385
	labelTabQuality001200_AR2011N080_isReview.setSize( 20 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality001200_AR2011N080_isReview, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N080" ); // AZJFRM2C.2450
	labelTabQuality001200_AR2011N080_isReview.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality001200_AR2011N080_isReview, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality001200_AR2011N080_isReview.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			20 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality001300_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality001300_AZ9999A999_universalLabel.setName( "labelTabQuality001300_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabQuality001300_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality001300_AZ9999A999_universalLabel.setText( "Mark this Customer for Value Review" );// AZJFRM2C.2385
	labelTabQuality001300_AZ9999A999_universalLabel.setSize( 35 *14, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality001300_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			35 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabQuality001400_AR2011N116_isSkipQualityReview.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabQuality001400_AR2011N116_isSkipQualityReview.setPreferredSize( sizeToReflect( checkBoxTabQuality001400_AR2011N116_isSkipQualityReview.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabQuality001400_AR2011N116_isSkipQualityReview.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( checkBoxTabQuality001400_AR2011N116_isSkipQualityReview, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				5 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabQuality001400_AR2011N116_isSkipQualityReview.getPreferredSize().height, checkBoxTabQuality001400_AR2011N116_isSkipQualityReview.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality001400_AR2011N116_isSkipQualityReview.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality001400_AR2011N116_isSkipQualityReview.setName( "labelTabQuality001400_AR2011N116_isSkipQualityReview" ); // AZJFRM2C.2250
	labelTabQuality001400_AR2011N116_isSkipQualityReview.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality001400_AR2011N116_isSkipQualityReview.setText( "Skip Quality Review" );// AZJFRM2C.2385
	labelTabQuality001400_AR2011N116_isSkipQualityReview.setSize( 19 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality001400_AR2011N116_isSkipQualityReview, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N116" ); // AZJFRM2C.2450
	labelTabQuality001400_AR2011N116_isSkipQualityReview.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality001400_AR2011N116_isSkipQualityReview, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality001400_AR2011N116_isSkipQualityReview.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			19 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality001500_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality001500_AZ9999A999_universalLabel.setName( "labelTabQuality001500_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabQuality001500_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality001500_AZ9999A999_universalLabel.setText( "Skip Quality Review unless QUALITY REVIEW ALL feature is true" );// AZJFRM2C.2385
	labelTabQuality001500_AZ9999A999_universalLabel.setSize( 61 *14, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality001500_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			61 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabQuality001600_AR2011N117_isSkipContractReview.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabQuality001600_AR2011N117_isSkipContractReview.setPreferredSize( sizeToReflect( checkBoxTabQuality001600_AR2011N117_isSkipContractReview.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabQuality001600_AR2011N117_isSkipContractReview.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( checkBoxTabQuality001600_AR2011N117_isSkipContractReview, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				7 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabQuality001600_AR2011N117_isSkipContractReview.getPreferredSize().height, checkBoxTabQuality001600_AR2011N117_isSkipContractReview.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality001600_AR2011N117_isSkipContractReview.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality001600_AR2011N117_isSkipContractReview.setName( "labelTabQuality001600_AR2011N117_isSkipContractReview" ); // AZJFRM2C.2250
	labelTabQuality001600_AR2011N117_isSkipContractReview.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality001600_AR2011N117_isSkipContractReview.setText( "Skip Contract Review" );// AZJFRM2C.2385
	labelTabQuality001600_AR2011N117_isSkipContractReview.setSize( 20 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality001600_AR2011N117_isSkipContractReview, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N117" ); // AZJFRM2C.2450
	labelTabQuality001600_AR2011N117_isSkipContractReview.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality001600_AR2011N117_isSkipContractReview, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality001600_AR2011N117_isSkipContractReview.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			7 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			20 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality001700_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality001700_AZ9999A999_universalLabel.setName( "labelTabQuality001700_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabQuality001700_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality001700_AZ9999A999_universalLabel.setText( "Skip Contract Review unless CONTRACT REVIEW ALL Feature is true" );// AZJFRM2C.2385
	labelTabQuality001700_AZ9999A999_universalLabel.setSize( 63 *14, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality001700_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			7 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			63 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	featureId = "SPLIT ITEMS AT PLANNING"; // AZJFRM2C.1368
	labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.1378
	checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.1384
	checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setPreferredSize( sizeToReflect( checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				9 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.getPreferredSize().height, checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setName( "labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem" ); // AZJFRM2C.2250
	featureId = "SPLIT ITEMS AT PLANNING"; // AZJFRM2C.2275
	labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.2300
	labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setText( "Make Orders for Items" );// AZJFRM2C.2385
	labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setSize( 21 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N104" ); // AZJFRM2C.2450
	labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			9 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			21 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality001900_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality001900_AZ9999A999_universalLabel.setName( "labelTabQuality001900_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	featureId = "SPLIT ITEMS AT PLANNING"; // AZJFRM2C.2275
	labelTabQuality001900_AZ9999A999_universalLabel.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.2300
	labelTabQuality001900_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality001900_AZ9999A999_universalLabel.setText( "Break Multi-Item Orders into single orders" );// AZJFRM2C.2385
	labelTabQuality001900_AZ9999A999_universalLabel.setSize( 42 *14, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality001900_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			9 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			42 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	featureId = "NADCAP"; // AZJFRM2C.1368
	labelTabQuality002000_AR2011N082_isNadcap.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.1378
	checkBoxTabQuality002000_AR2011N082_isNadcap.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.1384
	checkBoxTabQuality002000_AR2011N082_isNadcap.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabQuality002000_AR2011N082_isNadcap.setPreferredSize( sizeToReflect( checkBoxTabQuality002000_AR2011N082_isNadcap.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabQuality002000_AR2011N082_isNadcap.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( checkBoxTabQuality002000_AR2011N082_isNadcap, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				11 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabQuality002000_AR2011N082_isNadcap.getPreferredSize().height, checkBoxTabQuality002000_AR2011N082_isNadcap.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality002000_AR2011N082_isNadcap.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality002000_AR2011N082_isNadcap.setName( "labelTabQuality002000_AR2011N082_isNadcap" ); // AZJFRM2C.2250
	featureId = "NADCAP"; // AZJFRM2C.2275
	labelTabQuality002000_AR2011N082_isNadcap.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.2300
	labelTabQuality002000_AR2011N082_isNadcap.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality002000_AR2011N082_isNadcap.setText( "Nadcap" );// AZJFRM2C.2385
	labelTabQuality002000_AR2011N082_isNadcap.setSize( 6 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality002000_AR2011N082_isNadcap, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N082" ); // AZJFRM2C.2450
	labelTabQuality002000_AR2011N082_isNadcap.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality002000_AR2011N082_isNadcap, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality002000_AR2011N082_isNadcap.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			11 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			6 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality002100_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality002100_AZ9999A999_universalLabel.setName( "labelTabQuality002100_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	featureId = "NADCAP"; // AZJFRM2C.2275
	labelTabQuality002100_AZ9999A999_universalLabel.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.2300
	labelTabQuality002100_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality002100_AZ9999A999_universalLabel.setText( "Default Work Orders to Nadcap True (Customer)" );// AZJFRM2C.2385
	labelTabQuality002100_AZ9999A999_universalLabel.setSize( 45 *14, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality002100_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			11 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			45 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabQuality002200_AR2011N043_isCertify.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabQuality002200_AR2011N043_isCertify.setPreferredSize( sizeToReflect( checkBoxTabQuality002200_AR2011N043_isCertify.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabQuality002200_AR2011N043_isCertify.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( checkBoxTabQuality002200_AR2011N043_isCertify, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				13 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabQuality002200_AR2011N043_isCertify.getPreferredSize().height, checkBoxTabQuality002200_AR2011N043_isCertify.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality002200_AR2011N043_isCertify.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality002200_AR2011N043_isCertify.setName( "labelTabQuality002200_AR2011N043_isCertify" ); // AZJFRM2C.2250
	labelTabQuality002200_AR2011N043_isCertify.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality002200_AR2011N043_isCertify.setText( "Certify" );// AZJFRM2C.2385
	labelTabQuality002200_AR2011N043_isCertify.setSize( 7 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality002200_AR2011N043_isCertify, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N043" ); // AZJFRM2C.2450
	labelTabQuality002200_AR2011N043_isCertify.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality002200_AR2011N043_isCertify, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality002200_AR2011N043_isCertify.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			13 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality002300_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality002300_AZ9999A999_universalLabel.setName( "labelTabQuality002300_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabQuality002300_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality002300_AZ9999A999_universalLabel.setText( "Default Work Orders to Certify True (Customer)" );// AZJFRM2C.2385
	labelTabQuality002300_AZ9999A999_universalLabel.setSize( 46 *14, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality002300_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			13 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			46 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	featureId = "LOT CONTROL"; // AZJFRM2C.1368
	labelTabQuality002400_AR2011N115_isLotControl.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.1378
	checkBoxTabQuality002400_AR2011N115_isLotControl.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.1384
	checkBoxTabQuality002400_AR2011N115_isLotControl.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabQuality002400_AR2011N115_isLotControl.setPreferredSize( sizeToReflect( checkBoxTabQuality002400_AR2011N115_isLotControl.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabQuality002400_AR2011N115_isLotControl.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( checkBoxTabQuality002400_AR2011N115_isLotControl, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				15 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabQuality002400_AR2011N115_isLotControl.getPreferredSize().height, checkBoxTabQuality002400_AR2011N115_isLotControl.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality002400_AR2011N115_isLotControl.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality002400_AR2011N115_isLotControl.setName( "labelTabQuality002400_AR2011N115_isLotControl" ); // AZJFRM2C.2250
	featureId = "LOT CONTROL"; // AZJFRM2C.2275
	labelTabQuality002400_AR2011N115_isLotControl.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.2300
	labelTabQuality002400_AR2011N115_isLotControl.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality002400_AR2011N115_isLotControl.setText( "Lot Control" );// AZJFRM2C.2385
	labelTabQuality002400_AR2011N115_isLotControl.setSize( 11 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality002400_AR2011N115_isLotControl, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N115" ); // AZJFRM2C.2450
	labelTabQuality002400_AR2011N115_isLotControl.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality002400_AR2011N115_isLotControl, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality002400_AR2011N115_isLotControl.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			15 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			11 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality002500_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality002500_AZ9999A999_universalLabel.setName( "labelTabQuality002500_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	featureId = "LOT CONTROL"; // AZJFRM2C.2275
	labelTabQuality002500_AZ9999A999_universalLabel.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.2300
	labelTabQuality002500_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality002500_AZ9999A999_universalLabel.setText( "Default Work Orders to Lot Control true (Customer)" );// AZJFRM2C.2385
	labelTabQuality002500_AZ9999A999_universalLabel.setSize( 50 *14, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality002500_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			15 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			50 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabQuality002600_AR2011N129_isQualityHold.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabQuality002600_AR2011N129_isQualityHold.setPreferredSize( sizeToReflect( checkBoxTabQuality002600_AR2011N129_isQualityHold.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabQuality002600_AR2011N129_isQualityHold.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( checkBoxTabQuality002600_AR2011N129_isQualityHold, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				17 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabQuality002600_AR2011N129_isQualityHold.getPreferredSize().height, checkBoxTabQuality002600_AR2011N129_isQualityHold.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality002600_AR2011N129_isQualityHold.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality002600_AR2011N129_isQualityHold.setName( "labelTabQuality002600_AR2011N129_isQualityHold" ); // AZJFRM2C.2250
	labelTabQuality002600_AR2011N129_isQualityHold.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality002600_AR2011N129_isQualityHold.setText( "Quality Hold" );// AZJFRM2C.2385
	labelTabQuality002600_AR2011N129_isQualityHold.setSize( 12 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality002600_AR2011N129_isQualityHold, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N129" ); // AZJFRM2C.2450
	labelTabQuality002600_AR2011N129_isQualityHold.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality002600_AR2011N129_isQualityHold, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality002600_AR2011N129_isQualityHold.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			17 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			12 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality002700_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality002700_AZ9999A999_universalLabel.setName( "labelTabQuality002700_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabQuality002700_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality002700_AZ9999A999_universalLabel.setText( "Set All Work Orders to Quality HOLD" );// AZJFRM2C.2385
	labelTabQuality002700_AZ9999A999_universalLabel.setSize( 35 *14, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality002700_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			17 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			35 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabQuality002800_AR2011N049_turnaroundDays.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabQuality002800_AR2011N049_turnaroundDays.setDocument( new limitInputDocument( 2 ) ); // AZJFRM2C.1404
	textFieldTabQuality002800_AR2011N049_turnaroundDays.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabQuality002800_AR2011N049_turnaroundDays.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabQuality002800_AR2011N049_turnaroundDays.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( textFieldTabQuality002800_AR2011N049_turnaroundDays, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				19 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabQuality002800_AR2011N049_turnaroundDays.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality002800_AR2011N049_turnaroundDays.setName( "labelTabQuality002800_AR2011N049_turnaroundDays" ); // AZJFRM2C.2250
	labelTabQuality002800_AR2011N049_turnaroundDays.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality002800_AR2011N049_turnaroundDays.setText( "Turnaround Days" );// AZJFRM2C.2385
	labelTabQuality002800_AR2011N049_turnaroundDays.setSize( 15 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality002800_AR2011N049_turnaroundDays, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N049" ); // AZJFRM2C.2450
	labelTabQuality002800_AR2011N049_turnaroundDays.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality002800_AR2011N049_turnaroundDays, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality002800_AR2011N049_turnaroundDays.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			19 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			15 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality002900_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality002900_AZ9999A999_universalLabel.setName( "labelTabQuality002900_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabQuality002900_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality002900_AZ9999A999_universalLabel.setText( "Set Default Turnaround days for Scheduling" );// AZJFRM2C.2385
	labelTabQuality002900_AZ9999A999_universalLabel.setSize( 42 *14, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality002900_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			19 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			42 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabQuality003000_AR2011A037_priority.setDocument( new limitInputDocument( 3 ) ); // AZJFRM2C.1404
	textFieldTabQuality003000_AR2011A037_priority.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabQuality003000_AR2011A037_priority.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabQuality003000_AR2011A037_priority.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( textFieldTabQuality003000_AR2011A037_priority, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				21 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabQuality003000_AR2011A037_priority.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality003000_AR2011A037_priority.setName( "labelTabQuality003000_AR2011A037_priority" ); // AZJFRM2C.2250
	labelTabQuality003000_AR2011A037_priority.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality003000_AR2011A037_priority.setText( "Priority" );// AZJFRM2C.2385
	labelTabQuality003000_AR2011A037_priority.setSize( 8 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality003000_AR2011A037_priority, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A037" ); // AZJFRM2C.2450
	labelTabQuality003000_AR2011A037_priority.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality003000_AR2011A037_priority, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality003000_AR2011A037_priority.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			21 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			8 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality003100_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality003100_AZ9999A999_universalLabel.setName( "labelTabQuality003100_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabQuality003100_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality003100_AZ9999A999_universalLabel.setText( "Set Priority for the Customer - Custom Implementations" );// AZJFRM2C.2385
	labelTabQuality003100_AZ9999A999_universalLabel.setSize( 54 *14, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality003100_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			21 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			54 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	featureId = "BROWSER STOP PSO"; // AZJFRM2C.1368
	labelTabQuality003200_AR2011A033_productionSortOrder.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.1378
	textFieldTabQuality003200_AR2011A033_productionSortOrder.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.1384
	textFieldTabQuality003200_AR2011A033_productionSortOrder.setDocument( new limitInputDocument( 3 ) ); // AZJFRM2C.1404
	textFieldTabQuality003200_AR2011A033_productionSortOrder.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabQuality003200_AR2011A033_productionSortOrder.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabQuality003200_AR2011A033_productionSortOrder.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( textFieldTabQuality003200_AR2011A033_productionSortOrder, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				23 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabQuality003200_AR2011A033_productionSortOrder.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality003200_AR2011A033_productionSortOrder.setName( "labelTabQuality003200_AR2011A033_productionSortOrder" ); // AZJFRM2C.2250
	featureId = "BROWSER STOP PSO"; // AZJFRM2C.2275
	labelTabQuality003200_AR2011A033_productionSortOrder.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.2300
	labelTabQuality003200_AR2011A033_productionSortOrder.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality003200_AR2011A033_productionSortOrder.setText( "Production Sort Order" );// AZJFRM2C.2385
	labelTabQuality003200_AR2011A033_productionSortOrder.setSize( 21 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality003200_AR2011A033_productionSortOrder, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A033" ); // AZJFRM2C.2450
	labelTabQuality003200_AR2011A033_productionSortOrder.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality003200_AR2011A033_productionSortOrder, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality003200_AR2011A033_productionSortOrder.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			23 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			21 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality003300_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality003300_AZ9999A999_universalLabel.setName( "labelTabQuality003300_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	featureId = "BROWSER STOP PSO"; // AZJFRM2C.2275
	labelTabQuality003300_AZ9999A999_universalLabel.setVisible( FeatureCache.find.isEnabled( featureId ) ); // AZJFRM2C.2300
	labelTabQuality003300_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality003300_AZ9999A999_universalLabel.setText( "Set Default PSO for Work Order Stops, usually 000 or 999" );// AZJFRM2C.2385
	labelTabQuality003300_AZ9999A999_universalLabel.setSize( 56 *14, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality003300_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			23 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			56 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabQuality003400_AR2011N195_isEmailCertifications.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabQuality003400_AR2011N195_isEmailCertifications.setPreferredSize( sizeToReflect( checkBoxTabQuality003400_AR2011N195_isEmailCertifications.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabQuality003400_AR2011N195_isEmailCertifications.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( checkBoxTabQuality003400_AR2011N195_isEmailCertifications, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				25 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabQuality003400_AR2011N195_isEmailCertifications.getPreferredSize().height, checkBoxTabQuality003400_AR2011N195_isEmailCertifications.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality003400_AR2011N195_isEmailCertifications.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality003400_AR2011N195_isEmailCertifications.setName( "labelTabQuality003400_AR2011N195_isEmailCertifications" ); // AZJFRM2C.2250
	labelTabQuality003400_AR2011N195_isEmailCertifications.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality003400_AR2011N195_isEmailCertifications.setText( "Email Certifications" );// AZJFRM2C.2385
	labelTabQuality003400_AR2011N195_isEmailCertifications.setSize( 20 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality003400_AR2011N195_isEmailCertifications, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N195" ); // AZJFRM2C.2450
	labelTabQuality003400_AR2011N195_isEmailCertifications.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality003400_AR2011N195_isEmailCertifications, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality003400_AR2011N195_isEmailCertifications.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			25 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			20 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality003500_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality003500_AZ9999A999_universalLabel.setName( "labelTabQuality003500_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabQuality003500_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality003500_AZ9999A999_universalLabel.setText( "Enable Automatic Emailing of Certifications" );// AZJFRM2C.2385
	labelTabQuality003500_AZ9999A999_universalLabel.setSize( 43 *14, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality003500_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			25 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			43 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabQuality003600_AR2011N119_isDoNotEtch.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabQuality003600_AR2011N119_isDoNotEtch.setPreferredSize( sizeToReflect( checkBoxTabQuality003600_AR2011N119_isDoNotEtch.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabQuality003600_AR2011N119_isDoNotEtch.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( checkBoxTabQuality003600_AR2011N119_isDoNotEtch, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				27 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabQuality003600_AR2011N119_isDoNotEtch.getPreferredSize().height, checkBoxTabQuality003600_AR2011N119_isDoNotEtch.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality003600_AR2011N119_isDoNotEtch.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality003600_AR2011N119_isDoNotEtch.setName( "labelTabQuality003600_AR2011N119_isDoNotEtch" ); // AZJFRM2C.2250
	labelTabQuality003600_AR2011N119_isDoNotEtch.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality003600_AR2011N119_isDoNotEtch.setText( "Do Not Etch" );// AZJFRM2C.2385
	labelTabQuality003600_AR2011N119_isDoNotEtch.setSize( 11 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality003600_AR2011N119_isDoNotEtch, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N119" ); // AZJFRM2C.2450
	labelTabQuality003600_AR2011N119_isDoNotEtch.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality003600_AR2011N119_isDoNotEtch, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality003600_AR2011N119_isDoNotEtch.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			27 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			11 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabQuality003700_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabQuality003700_AZ9999A999_universalLabel.setName( "labelTabQuality003700_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabQuality003700_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabQuality003700_AZ9999A999_universalLabel.setForeground( ColorCache.find.with( 0,0,150 ) ); // AZJFRM2C.2355
	labelTabQuality003700_AZ9999A999_universalLabel.setText( "Do Not ever Allow Etching (Process Type ETCH)" );// AZJFRM2C.2385
	labelTabQuality003700_AZ9999A999_universalLabel.setSize( 45 *Global.fontSize, -1 ); // AZJFRM2C.2405
	TabQualityhpane006001.add( labelTabQuality003700_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			33 *Global.fontWidth +0, // AZJFRM2C.2520
			27 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			45 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer.setPreferredSize( sizeToReflect( radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				29 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer.getPreferredSize().height, radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality003800_AR2011N155_isReturnScrapToCustomer.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality003800_AR2011N155_isReturnScrapToCustomer.setName( "labelTabQuality003800_AR2011N155_isReturnScrapToCustomer" ); // AZJFRM2C.2250
	labelTabQuality003800_AR2011N155_isReturnScrapToCustomer.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality003800_AR2011N155_isReturnScrapToCustomer.setText( "Return to Customer" );// AZJFRM2C.2385
	labelTabQuality003800_AR2011N155_isReturnScrapToCustomer.setSize( 18 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality003800_AR2011N155_isReturnScrapToCustomer, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N155" ); // AZJFRM2C.2450
	labelTabQuality003800_AR2011N155_isReturnScrapToCustomer.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality003800_AR2011N155_isReturnScrapToCustomer, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabQuality003800_AR2011N155_isReturnScrapToCustomer.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			29 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			18 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer.setPreferredSize( sizeToReflect( radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer, new AbsoluteConstraints( // AZJFRM2C.1828
				53 *Global.fontWidth +0, // AZJFRM2C.1840
				29 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer.getPreferredSize().height, radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality003900_AR2011N156_isReturnScrapToManufacturer.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality003900_AR2011N156_isReturnScrapToManufacturer.setName( "labelTabQuality003900_AR2011N156_isReturnScrapToManufacturer" ); // AZJFRM2C.2250
	labelTabQuality003900_AR2011N156_isReturnScrapToManufacturer.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality003900_AR2011N156_isReturnScrapToManufacturer.setText( "Return to Manufacturer" );// AZJFRM2C.2385
	labelTabQuality003900_AR2011N156_isReturnScrapToManufacturer.setSize( 22 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality003900_AR2011N156_isReturnScrapToManufacturer, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N156" ); // AZJFRM2C.2450
	labelTabQuality003900_AR2011N156_isReturnScrapToManufacturer.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality003900_AR2011N156_isReturnScrapToManufacturer, new AbsoluteConstraints( // AZJFRM2C.2505
			53 *Global.fontWidth - labelTabQuality003900_AR2011N156_isReturnScrapToManufacturer.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			29 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			22 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap.setPreferredSize( sizeToReflect( radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap.isVisible() ) // AZJFRM2C.1816
		TabQualityhpane006001.add( radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap, new AbsoluteConstraints( // AZJFRM2C.1828
				84 *Global.fontWidth +0, // AZJFRM2C.1840
				29 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap.getPreferredSize().height, radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabQuality004000_AR2011N157_isDisposeOfScrap.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabQuality004000_AR2011N157_isDisposeOfScrap.setName( "labelTabQuality004000_AR2011N157_isDisposeOfScrap" ); // AZJFRM2C.2250
	labelTabQuality004000_AR2011N157_isDisposeOfScrap.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabQuality004000_AR2011N157_isDisposeOfScrap.setText( "Dispose of Scrap" );// AZJFRM2C.2385
	labelTabQuality004000_AR2011N157_isDisposeOfScrap.setSize( 16 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabQuality004000_AR2011N157_isDisposeOfScrap, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N157" ); // AZJFRM2C.2450
	labelTabQuality004000_AR2011N157_isDisposeOfScrap.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabQualityhpane006001.add( labelTabQuality004000_AR2011N157_isDisposeOfScrap, new AbsoluteConstraints( // AZJFRM2C.2505
			84 *Global.fontWidth - labelTabQuality004000_AR2011N157_isDisposeOfScrap.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			29 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			16 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	} // AZJFRM2C.410
	public void initTabCustQuality() { // AZJFRM2C.425
		JComponent currComponent; String featureId; // AZJFRM2C.440
		MouseAdapterForBrFrame mouseClickListener =new MouseAdapterForBrFrame(); // AZJFRM2C.455
		mouseAdapters.add( mouseClickListener ); // AZJFRM2C.470
	checkBoxTabCustQuality001000_AR2011N043_isCertify.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	checkBoxTabCustQuality001000_AR2011N043_isCertify.setPreferredSize( sizeToReflect( checkBoxTabCustQuality001000_AR2011N043_isCertify.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabCustQuality001000_AR2011N043_isCertify.isVisible() ) // AZJFRM2C.1816
		TabCustQualityhpane006001.add( checkBoxTabCustQuality001000_AR2011N043_isCertify, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabCustQuality001000_AR2011N043_isCertify.getPreferredSize().height, checkBoxTabCustQuality001000_AR2011N043_isCertify.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabCustQuality001000_AR2011N043_isCertify.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCustQuality001000_AR2011N043_isCertify.setName( "labelTabCustQuality001000_AR2011N043_isCertify" ); // AZJFRM2C.2250
	labelTabCustQuality001000_AR2011N043_isCertify.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabCustQuality001000_AR2011N043_isCertify.setText( "Certify" );// AZJFRM2C.2385
	labelTabCustQuality001000_AR2011N043_isCertify.setSize( 7 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCustQuality001000_AR2011N043_isCertify, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N043" ); // AZJFRM2C.2450
	labelTabCustQuality001000_AR2011N043_isCertify.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCustQualityhpane006001.add( labelTabCustQuality001000_AR2011N043_isCertify, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabCustQuality001000_AR2011N043_isCertify.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.setPreferredSize( sizeToReflect( checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.isVisible() ) // AZJFRM2C.1816
		TabCustQualityhpane006001.add( checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.getPreferredSize().height, checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.setName( "labelTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe" ); // AZJFRM2C.2250
	labelTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.setText( "Default Defects at OE" );// AZJFRM2C.2385
	labelTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.setSize( 21 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N149" ); // AZJFRM2C.2450
	labelTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCustQualityhpane006001.add( labelTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			21 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCustQuality001200_AR2011N049_turnaroundDays.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabCustQuality001200_AR2011N049_turnaroundDays.setDocument( new limitInputDocument( 2 ) ); // AZJFRM2C.1404
	textFieldTabCustQuality001200_AR2011N049_turnaroundDays.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCustQuality001200_AR2011N049_turnaroundDays.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCustQuality001200_AR2011N049_turnaroundDays.isVisible() ) // AZJFRM2C.1816
		TabCustQualityhpane006001.add( textFieldTabCustQuality001200_AR2011N049_turnaroundDays, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				5 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCustQuality001200_AR2011N049_turnaroundDays.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCustQuality001200_AR2011N049_turnaroundDays.setName( "labelTabCustQuality001200_AR2011N049_turnaroundDays" ); // AZJFRM2C.2250
	labelTabCustQuality001200_AR2011N049_turnaroundDays.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCustQuality001200_AR2011N049_turnaroundDays.setText( "Turnaround Days" );// AZJFRM2C.2385
	labelTabCustQuality001200_AR2011N049_turnaroundDays.setSize( 15 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCustQuality001200_AR2011N049_turnaroundDays, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N049" ); // AZJFRM2C.2450
	labelTabCustQuality001200_AR2011N049_turnaroundDays.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCustQualityhpane006001.add( labelTabCustQuality001200_AR2011N049_turnaroundDays, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabCustQuality001200_AR2011N049_turnaroundDays.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			15 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCustQuality001300_AR2011A037_priority.setDocument( new limitInputDocument( 3 ) ); // AZJFRM2C.1404
	textFieldTabCustQuality001300_AR2011A037_priority.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCustQuality001300_AR2011A037_priority.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCustQuality001300_AR2011A037_priority.isVisible() ) // AZJFRM2C.1816
		TabCustQualityhpane006001.add( textFieldTabCustQuality001300_AR2011A037_priority, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				7 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCustQuality001300_AR2011A037_priority.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCustQuality001300_AR2011A037_priority.setName( "labelTabCustQuality001300_AR2011A037_priority" ); // AZJFRM2C.2250
	labelTabCustQuality001300_AR2011A037_priority.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCustQuality001300_AR2011A037_priority.setText( "Priority" );// AZJFRM2C.2385
	labelTabCustQuality001300_AR2011A037_priority.setSize( 8 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCustQuality001300_AR2011A037_priority, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A037" ); // AZJFRM2C.2450
	labelTabCustQuality001300_AR2011A037_priority.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCustQualityhpane006001.add( labelTabCustQuality001300_AR2011A037_priority, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabCustQuality001300_AR2011A037_priority.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			7 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			8 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCustQuality001400_AR2011A033_productionSortOrder.setDocument( new limitInputDocument( 3 ) ); // AZJFRM2C.1404
	textFieldTabCustQuality001400_AR2011A033_productionSortOrder.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCustQuality001400_AR2011A033_productionSortOrder.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabCustQuality001400_AR2011A033_productionSortOrder.isVisible() ) // AZJFRM2C.1816
		TabCustQualityhpane006001.add( textFieldTabCustQuality001400_AR2011A033_productionSortOrder, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				9 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCustQuality001400_AR2011A033_productionSortOrder.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCustQuality001400_AR2011A033_productionSortOrder.setName( "labelTabCustQuality001400_AR2011A033_productionSortOrder" ); // AZJFRM2C.2250
	labelTabCustQuality001400_AR2011A033_productionSortOrder.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCustQuality001400_AR2011A033_productionSortOrder.setText( "Production Sort Order" );// AZJFRM2C.2385
	labelTabCustQuality001400_AR2011A033_productionSortOrder.setSize( 21 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCustQuality001400_AR2011A033_productionSortOrder, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A033" ); // AZJFRM2C.2450
	labelTabCustQuality001400_AR2011A033_productionSortOrder.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCustQualityhpane006001.add( labelTabCustQuality001400_AR2011A033_productionSortOrder, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabCustQuality001400_AR2011A033_productionSortOrder.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			9 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			21 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications.setPreferredSize( sizeToReflect( checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications.isVisible() ) // AZJFRM2C.1816
		TabCustQualityhpane006001.add( checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications, new AbsoluteConstraints( // AZJFRM2C.1828
				23 *Global.fontWidth +0, // AZJFRM2C.1840
				11 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications.getPreferredSize().height, checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabCustQuality001500_AR2011N195_isEmailCertifications.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCustQuality001500_AR2011N195_isEmailCertifications.setName( "labelTabCustQuality001500_AR2011N195_isEmailCertifications" ); // AZJFRM2C.2250
	labelTabCustQuality001500_AR2011N195_isEmailCertifications.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabCustQuality001500_AR2011N195_isEmailCertifications.setText( "Email Certifications" );// AZJFRM2C.2385
	labelTabCustQuality001500_AR2011N195_isEmailCertifications.setSize( 20 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCustQuality001500_AR2011N195_isEmailCertifications, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N195" ); // AZJFRM2C.2450
	labelTabCustQuality001500_AR2011N195_isEmailCertifications.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCustQualityhpane006001.add( labelTabCustQuality001500_AR2011N195_isEmailCertifications, new AbsoluteConstraints( // AZJFRM2C.2505
			23 *Global.fontWidth - labelTabCustQuality001500_AR2011N195_isEmailCertifications.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			11 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			20 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCustQuality001600_AR2011N145_htSampleSize.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabCustQuality001600_AR2011N145_htSampleSize.setDocument( new limitInputDocument( 2 ) ); // AZJFRM2C.1404
	textFieldTabCustQuality001600_AR2011N145_htSampleSize.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCustQuality001600_AR2011N145_htSampleSize.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabCustQuality001600_AR2011N145_htSampleSize.isVisible() ) // AZJFRM2C.1816
		TabCustQualityhpane006001.add( textFieldTabCustQuality001600_AR2011N145_htSampleSize, new AbsoluteConstraints( // AZJFRM2C.1828
				83 *Global.fontWidth +0, // AZJFRM2C.1840
				2 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCustQuality001600_AR2011N145_htSampleSize.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCustQuality001600_AR2011N145_htSampleSize.setName( "labelTabCustQuality001600_AR2011N145_htSampleSize" ); // AZJFRM2C.2250
	labelTabCustQuality001600_AR2011N145_htSampleSize.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabCustQuality001600_AR2011N145_htSampleSize.setText( "HT Sample Size" );// AZJFRM2C.2385
	labelTabCustQuality001600_AR2011N145_htSampleSize.setSize( 14 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCustQuality001600_AR2011N145_htSampleSize, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N145" ); // AZJFRM2C.2450
	labelTabCustQuality001600_AR2011N145_htSampleSize.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCustQualityhpane006001.add( labelTabCustQuality001600_AR2011N145_htSampleSize, new AbsoluteConstraints( // AZJFRM2C.2505
			83 *Global.fontWidth - labelTabCustQuality001600_AR2011N145_htSampleSize.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			2 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			14 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCustQuality001700_AR2011N146_zincSampleSize.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabCustQuality001700_AR2011N146_zincSampleSize.setDocument( new limitInputDocument( 2 ) ); // AZJFRM2C.1404
	textFieldTabCustQuality001700_AR2011N146_zincSampleSize.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCustQuality001700_AR2011N146_zincSampleSize.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabCustQuality001700_AR2011N146_zincSampleSize.isVisible() ) // AZJFRM2C.1816
		TabCustQualityhpane006001.add( textFieldTabCustQuality001700_AR2011N146_zincSampleSize, new AbsoluteConstraints( // AZJFRM2C.1828
				83 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCustQuality001700_AR2011N146_zincSampleSize.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCustQuality001700_AR2011N146_zincSampleSize.setName( "labelTabCustQuality001700_AR2011N146_zincSampleSize" ); // AZJFRM2C.2250
	labelTabCustQuality001700_AR2011N146_zincSampleSize.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabCustQuality001700_AR2011N146_zincSampleSize.setText( "Zinc Sample Size" );// AZJFRM2C.2385
	labelTabCustQuality001700_AR2011N146_zincSampleSize.setSize( 16 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCustQuality001700_AR2011N146_zincSampleSize, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N146" ); // AZJFRM2C.2450
	labelTabCustQuality001700_AR2011N146_zincSampleSize.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCustQualityhpane006001.add( labelTabCustQuality001700_AR2011N146_zincSampleSize, new AbsoluteConstraints( // AZJFRM2C.2505
			83 *Global.fontWidth - labelTabCustQuality001700_AR2011N146_zincSampleSize.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			16 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabCustQuality001800_AR2011N147_isSendSamples.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	checkBoxTabCustQuality001800_AR2011N147_isSendSamples.setPreferredSize( sizeToReflect( checkBoxTabCustQuality001800_AR2011N147_isSendSamples.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabCustQuality001800_AR2011N147_isSendSamples.isVisible() ) // AZJFRM2C.1816
		TabCustQualityhpane006001.add( checkBoxTabCustQuality001800_AR2011N147_isSendSamples, new AbsoluteConstraints( // AZJFRM2C.1828
				83 *Global.fontWidth +0, // AZJFRM2C.1840
				4 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabCustQuality001800_AR2011N147_isSendSamples.getPreferredSize().height, checkBoxTabCustQuality001800_AR2011N147_isSendSamples.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabCustQuality001800_AR2011N147_isSendSamples.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCustQuality001800_AR2011N147_isSendSamples.setName( "labelTabCustQuality001800_AR2011N147_isSendSamples" ); // AZJFRM2C.2250
	labelTabCustQuality001800_AR2011N147_isSendSamples.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabCustQuality001800_AR2011N147_isSendSamples.setText( "Send Samples" );// AZJFRM2C.2385
	labelTabCustQuality001800_AR2011N147_isSendSamples.setSize( 12 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCustQuality001800_AR2011N147_isSendSamples, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N147" ); // AZJFRM2C.2450
	labelTabCustQuality001800_AR2011N147_isSendSamples.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCustQualityhpane006001.add( labelTabCustQuality001800_AR2011N147_isSendSamples, new AbsoluteConstraints( // AZJFRM2C.2505
			83 *Global.fontWidth - labelTabCustQuality001800_AR2011N147_isSendSamples.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			4 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			12 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabCustQuality001900_AR2011N148_isSendMounts.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	checkBoxTabCustQuality001900_AR2011N148_isSendMounts.setPreferredSize( sizeToReflect( checkBoxTabCustQuality001900_AR2011N148_isSendMounts.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabCustQuality001900_AR2011N148_isSendMounts.isVisible() ) // AZJFRM2C.1816
		TabCustQualityhpane006001.add( checkBoxTabCustQuality001900_AR2011N148_isSendMounts, new AbsoluteConstraints( // AZJFRM2C.1828
				83 *Global.fontWidth +0, // AZJFRM2C.1840
				5 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabCustQuality001900_AR2011N148_isSendMounts.getPreferredSize().height, checkBoxTabCustQuality001900_AR2011N148_isSendMounts.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabCustQuality001900_AR2011N148_isSendMounts.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCustQuality001900_AR2011N148_isSendMounts.setName( "labelTabCustQuality001900_AR2011N148_isSendMounts" ); // AZJFRM2C.2250
	labelTabCustQuality001900_AR2011N148_isSendMounts.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabCustQuality001900_AR2011N148_isSendMounts.setText( "Send Mounts" );// AZJFRM2C.2385
	labelTabCustQuality001900_AR2011N148_isSendMounts.setSize( 11 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCustQuality001900_AR2011N148_isSendMounts, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N148" ); // AZJFRM2C.2450
	labelTabCustQuality001900_AR2011N148_isSendMounts.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCustQualityhpane006001.add( labelTabCustQuality001900_AR2011N148_isSendMounts, new AbsoluteConstraints( // AZJFRM2C.2505
			83 *Global.fontWidth - labelTabCustQuality001900_AR2011N148_isSendMounts.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			11 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCustQuality002000_AR2011N171_quantityPerBox.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabCustQuality002000_AR2011N171_quantityPerBox.setDocument( new limitInputDocument( 12 ) ); // AZJFRM2C.1404
	textFieldTabCustQuality002000_AR2011N171_quantityPerBox.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCustQuality002000_AR2011N171_quantityPerBox.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabCustQuality002000_AR2011N171_quantityPerBox.isVisible() ) // AZJFRM2C.1816
		TabCustQualityhpane006001.add( textFieldTabCustQuality002000_AR2011N171_quantityPerBox, new AbsoluteConstraints( // AZJFRM2C.1828
				83 *Global.fontWidth +0, // AZJFRM2C.1840
				9 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCustQuality002000_AR2011N171_quantityPerBox.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCustQuality002000_AR2011N171_quantityPerBox.setName( "labelTabCustQuality002000_AR2011N171_quantityPerBox" ); // AZJFRM2C.2250
	labelTabCustQuality002000_AR2011N171_quantityPerBox.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabCustQuality002000_AR2011N171_quantityPerBox.setText( "Quantity per Box" );// AZJFRM2C.2385
	labelTabCustQuality002000_AR2011N171_quantityPerBox.setSize( 16 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCustQuality002000_AR2011N171_quantityPerBox, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N171" ); // AZJFRM2C.2450
	labelTabCustQuality002000_AR2011N171_quantityPerBox.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCustQualityhpane006001.add( labelTabCustQuality002000_AR2011N171_quantityPerBox, new AbsoluteConstraints( // AZJFRM2C.2505
			83 *Global.fontWidth - labelTabCustQuality002000_AR2011N171_quantityPerBox.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			9 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			16 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCustQuality002100_AR2011N170_boxesPerPallet.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabCustQuality002100_AR2011N170_boxesPerPallet.setDocument( new limitInputDocument( 12 ) ); // AZJFRM2C.1404
	textFieldTabCustQuality002100_AR2011N170_boxesPerPallet.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCustQuality002100_AR2011N170_boxesPerPallet.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabCustQuality002100_AR2011N170_boxesPerPallet.isVisible() ) // AZJFRM2C.1816
		TabCustQualityhpane006001.add( textFieldTabCustQuality002100_AR2011N170_boxesPerPallet, new AbsoluteConstraints( // AZJFRM2C.1828
				83 *Global.fontWidth +0, // AZJFRM2C.1840
				10 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCustQuality002100_AR2011N170_boxesPerPallet.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCustQuality002100_AR2011N170_boxesPerPallet.setName( "labelTabCustQuality002100_AR2011N170_boxesPerPallet" ); // AZJFRM2C.2250
	labelTabCustQuality002100_AR2011N170_boxesPerPallet.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabCustQuality002100_AR2011N170_boxesPerPallet.setText( "Boxes per Pallet" );// AZJFRM2C.2385
	labelTabCustQuality002100_AR2011N170_boxesPerPallet.setSize( 16 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCustQuality002100_AR2011N170_boxesPerPallet, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N170" ); // AZJFRM2C.2450
	labelTabCustQuality002100_AR2011N170_boxesPerPallet.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCustQualityhpane006001.add( labelTabCustQuality002100_AR2011N170_boxesPerPallet, new AbsoluteConstraints( // AZJFRM2C.2505
			83 *Global.fontWidth - labelTabCustQuality002100_AR2011N170_boxesPerPallet.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			10 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			16 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabCustQuality002200_AR2011N172_lbsPerPallet.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabCustQuality002200_AR2011N172_lbsPerPallet.setDocument( new limitInputDocument( 12 ) ); // AZJFRM2C.1404
	textFieldTabCustQuality002200_AR2011N172_lbsPerPallet.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabCustQuality002200_AR2011N172_lbsPerPallet.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabCustQuality002200_AR2011N172_lbsPerPallet.isVisible() ) // AZJFRM2C.1816
		TabCustQualityhpane006001.add( textFieldTabCustQuality002200_AR2011N172_lbsPerPallet, new AbsoluteConstraints( // AZJFRM2C.1828
				83 *Global.fontWidth +0, // AZJFRM2C.1840
				11 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabCustQuality002200_AR2011N172_lbsPerPallet.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabCustQuality002200_AR2011N172_lbsPerPallet.setName( "labelTabCustQuality002200_AR2011N172_lbsPerPallet" ); // AZJFRM2C.2250
	labelTabCustQuality002200_AR2011N172_lbsPerPallet.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabCustQuality002200_AR2011N172_lbsPerPallet.setText( "LBS per Pallet" );// AZJFRM2C.2385
	labelTabCustQuality002200_AR2011N172_lbsPerPallet.setSize( 14 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabCustQuality002200_AR2011N172_lbsPerPallet, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N172" ); // AZJFRM2C.2450
	labelTabCustQuality002200_AR2011N172_lbsPerPallet.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCustQualityhpane006001.add( labelTabCustQuality002200_AR2011N172_lbsPerPallet, new AbsoluteConstraints( // AZJFRM2C.2505
			83 *Global.fontWidth - labelTabCustQuality002200_AR2011N172_lbsPerPallet.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			11 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			14 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	} // AZJFRM2C.410
	public void initTabChargeLimit() { // AZJFRM2C.425
		JComponent currComponent; String featureId; // AZJFRM2C.440
		MouseAdapterForBrFrame mouseClickListener =new MouseAdapterForBrFrame(); // AZJFRM2C.455
		mouseAdapters.add( mouseClickListener ); // AZJFRM2C.470
	GroupLayout TabChargeLimithPaneScrollLayout001200 = new GroupLayout( TabChargeLimitHpaneScroll001200 ); // AZJFRM2C.4550
	JLabel TabChargeLimitLabel001200 = new JLabel( "Billto Charge Limit" ); // AZJFRM2C.4570
	TabChargeLimitHpaneScroll001200.setLayout( TabChargeLimithPaneScrollLayout001200 ); // AZJFRM2C.4590
	TabChargeLimithPaneScrollLayout001200.setHorizontalGroup( // AZJFRM2C.4605
	TabChargeLimithPaneScrollLayout001200.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2C.4620
		.addGroup( TabChargeLimithPaneScrollLayout001200.createSequentialGroup()// AZJFRM2C.4635
		.addGroup( TabChargeLimithPaneScrollLayout001200.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2C.4650
		.addGroup( TabChargeLimithPaneScrollLayout001200.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2C.4665
		.addComponent( scrollTabChargeLimit001200.combinedPanel, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2C.4680
		.addGroup( TabChargeLimithPaneScrollLayout001200.createSequentialGroup()// AZJFRM2C.4695
		.addComponent( scrollTabChargeLimit001200.filterPane, 0, GroupLayout.DEFAULT_SIZE,  Short.MAX_VALUE )// AZJFRM2C.4710
		.addContainerGap() ) ) // AZJFRM2C.4725
		.addGroup( GroupLayout.Alignment.TRAILING, TabChargeLimithPaneScrollLayout001200.createSequentialGroup() // AZJFRM2C.4750
		.addComponent( TabChargeLimitLabel001200 ) // AZJFRM2C.4785
		.addComponent( TabChargeLimitAdd ) // AZJFRM2C.4800
		.addComponent( TabChargeLimitInsert ) // AZJFRM2C.4815
		.addComponent( TabChargeLimitEdit ) // AZJFRM2C.4830
		.addComponent( TabChargeLimitDelete ) // AZJFRM2C.4845
		) ) ) ); // AZJFRM2C.4860
	TabChargeLimithPaneScrollLayout001200.setVerticalGroup( // AZJFRM2C.4880
	TabChargeLimithPaneScrollLayout001200.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2C.4895
		.addGroup( TabChargeLimithPaneScrollLayout001200.createSequentialGroup() // AZJFRM2C.4910
		.addGroup( TabChargeLimithPaneScrollLayout001200.createParallelGroup( GroupLayout.Alignment.BASELINE ) // AZJFRM2C.4930
		.addComponent( TabChargeLimitLabel001200 ) // AZJFRM2C.4945
		.addComponent( TabChargeLimitAdd ) // AZJFRM2C.4960
		.addComponent( TabChargeLimitInsert ) // AZJFRM2C.4975
		.addComponent( TabChargeLimitEdit ) // AZJFRM2C.4990
		.addComponent( TabChargeLimitDelete ) // AZJFRM2C.5005
		).addComponent( scrollTabChargeLimit001200.combinedPanel, 60, 60, Short.MAX_VALUE ) // AZJFRM2C.5020
		.addComponent( scrollTabChargeLimit001200.filterPane, 60, 60, GroupLayout.PREFERRED_SIZE ) ) ); // AZJFRM2C.5030
	currComponent = TabChargeLimitAdd; // AZJFRM2C.4015
	currComponent.setName( "TabChargeLimitAdd" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Add" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	currComponent.setVisible( true && Global.checkSecurity( "AZ","1439", new varArray<>( "AR", "2011", "MASTER", "001600", "Add" ), false, javaEditFrame ) ); // AZJFRM2C.4155
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { TabChargeLimitAdd( evt ); } } ); // AZJFRM2C.4195
		TabChargeLimitAdd.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
// AZJFRM2C.4245
	// AZJFRM2C.4260
	currComponent = TabChargeLimitInsert; // AZJFRM2C.4015
	currComponent.setName( "TabChargeLimitInsert" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Insert" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	currComponent.setVisible( true && Global.checkSecurity( "AZ","1439", new varArray<>( "AR", "2011", "MASTER", "001600", "Add" ), false, javaEditFrame ) ); // AZJFRM2C.4155
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { TabChargeLimitInsert( evt ); } } ); // AZJFRM2C.4195
		TabChargeLimitInsert.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
// AZJFRM2C.4245
	// AZJFRM2C.4260
	currComponent = TabChargeLimitEdit; // AZJFRM2C.4015
	currComponent.setName( "TabChargeLimitEdit" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Edit" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	currComponent.setVisible( true && Global.checkSecurity( "AZ","1439", new varArray<>( "AR", "2011", "MASTER", "001600", "Edit" ), false, javaEditFrame ) ); // AZJFRM2C.4155
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { TabChargeLimitEdit( evt ); } } ); // AZJFRM2C.4195
		TabChargeLimitEdit.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
// AZJFRM2C.4245
	// AZJFRM2C.4260
	currComponent = TabChargeLimitDelete; // AZJFRM2C.4015
	currComponent.setName( "TabChargeLimitDelete" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Delete" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	currComponent.setVisible( true && Global.checkSecurity( "AZ","1439", new varArray<>( "AR", "2011", "MASTER", "001600", "Delete" ), false, javaEditFrame ) ); // AZJFRM2C.4155
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { TabChargeLimitDelete( evt ); } } ); // AZJFRM2C.4195
		TabChargeLimitDelete.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
// AZJFRM2C.4245
	// AZJFRM2C.4260
	} // AZJFRM2C.410
	public void initTabPriceIncrease() { // AZJFRM2C.425
		JComponent currComponent; String featureId; // AZJFRM2C.440
		MouseAdapterForBrFrame mouseClickListener =new MouseAdapterForBrFrame(); // AZJFRM2C.455
		mouseAdapters.add( mouseClickListener ); // AZJFRM2C.470
	textFieldTabPriceIncrease001000_AR2011A060_priceListId.setDocument( new limitInputDocument( 6 ) ); // AZJFRM2C.1404
	textFieldTabPriceIncrease001000_AR2011A060_priceListId.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabPriceIncrease001000_AR2011A060_priceListId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 16 ) ); // AZJFRM2C.1430
	if ( textFieldTabPriceIncrease001000_AR2011A060_priceListId.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006001.add( textFieldTabPriceIncrease001000_AR2011A060_priceListId, new AbsoluteConstraints( // AZJFRM2C.1828
				12 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	currComponent = buttonLUTabPriceIncrease001000_AR2011A060_priceListId; // AZJFRM2C.4015
	currComponent.setName( "buttonLUTabPriceIncrease001000_AR2011A060_priceListId" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Choose Price List ID" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 16 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { buttonLUTabPriceIncrease001000_AR2011A060_priceListId( evt ); } } ); // AZJFRM2C.4195
		buttonLUTabPriceIncrease001000_AR2011A060_priceListId.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
	TabPriceIncreasehpane006001.add( currComponent, new AbsoluteConstraints( 12 *Global.fontWidth+textFieldTabPriceIncrease001000_AR2011A060_priceListId.getPreferredSize().width +0 + currComponent.getPreferredSize().height /3, 1 *Global.fontHeight +0, currComponent.getPreferredSize().height, currComponent.getPreferredSize().height ) ); // AZJFRM2C.4245
	// AZJFRM2C.4260
	labelTabPriceIncrease001000_AR2011A060_priceListId.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease001000_AR2011A060_priceListId.setName( "labelTabPriceIncrease001000_AR2011A060_priceListId" ); // AZJFRM2C.2250
	labelTabPriceIncrease001000_AR2011A060_priceListId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 16 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease001000_AR2011A060_priceListId.setText( "Price List" );// AZJFRM2C.2385
	labelTabPriceIncrease001000_AR2011A060_priceListId.setSize( 10 *16, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease001000_AR2011A060_priceListId, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A060" ); // AZJFRM2C.2450
	labelTabPriceIncrease001000_AR2011A060_priceListId.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006001.add( labelTabPriceIncrease001000_AR2011A060_priceListId, new AbsoluteConstraints( // AZJFRM2C.2505
			12 *Global.fontWidth - labelTabPriceIncrease001000_AR2011A060_priceListId.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			10 *16, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelDescTabPriceIncrease001000_AR2011A060_priceListId.setName( "labelDescTabPriceIncrease001000_AR2011A060_priceListId" ); // AZJFRM2C.2820
	labelDescTabPriceIncrease001000_AR2011A060_priceListId.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 16 ) ); // AZJFRM2C.2905
	TabPriceIncreasehpane006001.add( labelDescTabPriceIncrease001000_AR2011A060_priceListId, new AbsoluteConstraints( 12 *Global.fontWidth+textFieldTabPriceIncrease001000_AR2011A060_priceListId.getPreferredSize().width + dataDescMargin( 16 ) +0, 1 *Global.fontHeight+3 +0, -1, -1 ) ); // AZJFRM2C.2950
	labelDescTabPriceIncrease001000_AR2011A060_priceListId.setFont( FontCache.find.with("Tahoma", Font.PLAIN, 16 ) ); // AZJFRM2C.3000
	checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 16 ) ); // AZJFRM2C.1430
	checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices.setPreferredSize( sizeToReflect( checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006001.add( checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices, new AbsoluteConstraints( // AZJFRM2C.1828
				32 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices.getPreferredSize().height, checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabPriceIncrease001100_AR2011N138_isIncreasePrices.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease001100_AR2011N138_isIncreasePrices.setName( "labelTabPriceIncrease001100_AR2011N138_isIncreasePrices" ); // AZJFRM2C.2250
	labelTabPriceIncrease001100_AR2011N138_isIncreasePrices.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 16 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease001100_AR2011N138_isIncreasePrices.setForeground( ColorCache.find.with( 255,0,0 ) ); // AZJFRM2C.2355
	labelTabPriceIncrease001100_AR2011N138_isIncreasePrices.setText( "Include This BillTo" );// AZJFRM2C.2385
	labelTabPriceIncrease001100_AR2011N138_isIncreasePrices.setSize( 19 *16, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease001100_AR2011N138_isIncreasePrices, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N138" ); // AZJFRM2C.2450
	labelTabPriceIncrease001100_AR2011N138_isIncreasePrices.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006001.add( labelTabPriceIncrease001100_AR2011N138_isIncreasePrices, new AbsoluteConstraints( // AZJFRM2C.2505
			32 *Global.fontWidth - labelTabPriceIncrease001100_AR2011N138_isIncreasePrices.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			19 *16, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.setDocument( new limitInputDocument( 12 ) ); // AZJFRM2C.1404
	textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006002.add( textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.setName( "labelTabPriceIncrease001200_AR2011N162_unitPriceChangeValue" ); // AZJFRM2C.2250
	labelTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.setText( "Unit Price Value" );// AZJFRM2C.2385
	labelTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.setSize( 16 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease001200_AR2011N162_unitPriceChangeValue, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N162" ); // AZJFRM2C.2450
	labelTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006002.add( labelTabPriceIncrease001200_AR2011N162_unitPriceChangeValue, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			16 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.setPreferredSize( sizeToReflect( radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006002.add( radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent, new AbsoluteConstraints( // AZJFRM2C.1828
				53 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.getPreferredSize().height, radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.setName( "labelTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent" ); // AZJFRM2C.2250
	labelTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.setText( "Percent" );// AZJFRM2C.2385
	labelTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.setSize( 7 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N184" ); // AZJFRM2C.2450
	labelTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006002.add( labelTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent, new AbsoluteConstraints( // AZJFRM2C.2505
			53 *Global.fontWidth - labelTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.setPreferredSize( sizeToReflect( radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006002.add( radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust, new AbsoluteConstraints( // AZJFRM2C.1828
				68 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.getPreferredSize().height, radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.setName( "labelTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust" ); // AZJFRM2C.2250
	labelTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.setText( "Adjustment" );// AZJFRM2C.2385
	labelTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.setSize( 10 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N185" ); // AZJFRM2C.2450
	labelTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006002.add( labelTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust, new AbsoluteConstraints( // AZJFRM2C.2505
			68 *Global.fontWidth - labelTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			10 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.setPreferredSize( sizeToReflect( radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006002.add( radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet, new AbsoluteConstraints( // AZJFRM2C.1828
				83 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.getPreferredSize().height, radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.setName( "labelTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet" ); // AZJFRM2C.2250
	labelTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.setText( "Set Amount" );// AZJFRM2C.2385
	labelTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.setSize( 10 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N196" ); // AZJFRM2C.2450
	labelTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006002.add( labelTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet, new AbsoluteConstraints( // AZJFRM2C.2505
			83 *Global.fontWidth - labelTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			10 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.setDocument( new limitInputDocument( 12 ) ); // AZJFRM2C.1404
	textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006002.add( textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.setName( "labelTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue" ); // AZJFRM2C.2250
	labelTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.setText( "Minimum Value" );// AZJFRM2C.2385
	labelTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.setSize( 13 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N163" ); // AZJFRM2C.2450
	labelTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006002.add( labelTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			13 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.setPreferredSize( sizeToReflect( radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006002.add( radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent, new AbsoluteConstraints( // AZJFRM2C.1828
				53 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.getPreferredSize().height, radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.setName( "labelTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent" ); // AZJFRM2C.2250
	labelTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.setText( "Percent" );// AZJFRM2C.2385
	labelTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.setSize( 7 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N186" ); // AZJFRM2C.2450
	labelTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006002.add( labelTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent, new AbsoluteConstraints( // AZJFRM2C.2505
			53 *Global.fontWidth - labelTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.setPreferredSize( sizeToReflect( radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006002.add( radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust, new AbsoluteConstraints( // AZJFRM2C.1828
				68 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.getPreferredSize().height, radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.setName( "labelTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust" ); // AZJFRM2C.2250
	labelTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.setText( "Adjustment" );// AZJFRM2C.2385
	labelTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.setSize( 10 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N187" ); // AZJFRM2C.2450
	labelTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006002.add( labelTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust, new AbsoluteConstraints( // AZJFRM2C.2505
			68 *Global.fontWidth - labelTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			10 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.setPreferredSize( sizeToReflect( radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006002.add( radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet, new AbsoluteConstraints( // AZJFRM2C.1828
				83 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.getPreferredSize().height, radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.setName( "labelTabPriceIncrease001900_AR2011N197_isChangeMinimumSet" ); // AZJFRM2C.2250
	labelTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.setText( "Set Amount" );// AZJFRM2C.2385
	labelTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.setSize( 10 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease001900_AR2011N197_isChangeMinimumSet, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N197" ); // AZJFRM2C.2450
	labelTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006002.add( labelTabPriceIncrease001900_AR2011N197_isChangeMinimumSet, new AbsoluteConstraints( // AZJFRM2C.2505
			83 *Global.fontWidth - labelTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			10 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.1354
	textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.setDocument( new limitInputDocument( 12 ) ); // AZJFRM2C.1404
	textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006002.add( textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue, new AbsoluteConstraints( // AZJFRM2C.1828
				18 *Global.fontWidth +0, // AZJFRM2C.1840
				5 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.setName( "labelTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue" ); // AZJFRM2C.2250
	labelTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.setText( "PO Minimum Value" );// AZJFRM2C.2385
	labelTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.setSize( 16 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N164" ); // AZJFRM2C.2450
	labelTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006002.add( labelTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue, new AbsoluteConstraints( // AZJFRM2C.2505
			18 *Global.fontWidth - labelTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			16 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.setPreferredSize( sizeToReflect( radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006002.add( radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent, new AbsoluteConstraints( // AZJFRM2C.1828
				53 *Global.fontWidth +0, // AZJFRM2C.1840
				5 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.getPreferredSize().height, radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.setName( "labelTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent" ); // AZJFRM2C.2250
	labelTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.setText( "Percent" );// AZJFRM2C.2385
	labelTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.setSize( 7 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N188" ); // AZJFRM2C.2450
	labelTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006002.add( labelTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent, new AbsoluteConstraints( // AZJFRM2C.2505
			53 *Global.fontWidth - labelTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.setPreferredSize( sizeToReflect( radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006002.add( radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust, new AbsoluteConstraints( // AZJFRM2C.1828
				68 *Global.fontWidth +0, // AZJFRM2C.1840
				5 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.getPreferredSize().height, radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.setName( "labelTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust" ); // AZJFRM2C.2250
	labelTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.setText( "Adjustment" );// AZJFRM2C.2385
	labelTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.setSize( 10 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N189" ); // AZJFRM2C.2450
	labelTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006002.add( labelTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust, new AbsoluteConstraints( // AZJFRM2C.2505
			68 *Global.fontWidth - labelTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			10 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.setPreferredSize( sizeToReflect( radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.getFont() ) ); // AZJFRM2C.1708
	if ( radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006002.add( radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet, new AbsoluteConstraints( // AZJFRM2C.1828
				83 *Global.fontWidth +0, // AZJFRM2C.1840
				5 *Global.fontHeight +0, // AZJFRM2C.1852
				radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.getPreferredSize().height, radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.setName( "labelTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet" ); // AZJFRM2C.2250
	labelTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.setText( "Set Amount" );// AZJFRM2C.2385
	labelTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.setSize( 10 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N198" ); // AZJFRM2C.2450
	labelTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006002.add( labelTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet, new AbsoluteConstraints( // AZJFRM2C.2505
			83 *Global.fontWidth - labelTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			10 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006003.add( dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate, new AbsoluteConstraints( // AZJFRM2C.1828
				16 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.setName( "labelTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate" ); // AZJFRM2C.2250
	labelTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.setText( "Effective Date" );// AZJFRM2C.2385
	labelTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.setSize( 14 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N152" ); // AZJFRM2C.2450
	labelTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006003.add( labelTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate, new AbsoluteConstraints( // AZJFRM2C.2505
			16 *Global.fontWidth - labelTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			14 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.setPreferredSize( sizeToReflect( checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006004.add( checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode, new AbsoluteConstraints( // AZJFRM2C.1828
				41 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.getPreferredSize().height, checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.setName( "labelTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode" ); // AZJFRM2C.2250
	labelTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.setText( "Include Only for Selected Product Codes" );// AZJFRM2C.2385
	labelTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.setSize( 39 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N158" ); // AZJFRM2C.2450
	labelTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006004.add( labelTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode, new AbsoluteConstraints( // AZJFRM2C.2505
			41 *Global.fontWidth - labelTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			39 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabPriceIncrease002600_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabPriceIncrease002600_AZ9999A999_universalLabel.setName( "labelTabPriceIncrease002600_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabPriceIncrease002600_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease002600_AZ9999A999_universalLabel.setForeground( ColorCache.find.with( 125,125,255 ) ); // AZJFRM2C.2355
	labelTabPriceIncrease002600_AZ9999A999_universalLabel.setText( "SPC? on the Browser" );// AZJFRM2C.2385
	labelTabPriceIncrease002600_AZ9999A999_universalLabel.setSize( 19 *14, -1 ); // AZJFRM2C.2405
	TabPriceIncreasehpane006004.add( labelTabPriceIncrease002600_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			51 *Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			19 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.setPreferredSize( sizeToReflect( checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.getFont() ) ); // AZJFRM2C.1708
	if ( checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006004.add( checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices, new AbsoluteConstraints( // AZJFRM2C.1828
				41 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.getPreferredSize().height, checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.getPreferredSize().height  ) ); // AZJFRM2C.1864
	labelTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.setName( "labelTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices" ); // AZJFRM2C.2250
	labelTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.setText( "Update Technique Prices" );// AZJFRM2C.2385
	labelTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.setSize( 23 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N154" ); // AZJFRM2C.2450
	labelTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006004.add( labelTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices, new AbsoluteConstraints( // AZJFRM2C.2505
			41 *Global.fontWidth - labelTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			23 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	labelTabPriceIncrease002800_AZ9999A999_universalLabel.setHorizontalAlignment( SwingConstants.LEFT ); // AZJFRM2C.2235
	labelTabPriceIncrease002800_AZ9999A999_universalLabel.setName( "labelTabPriceIncrease002800_AZ9999A999_universalLabel" ); // AZJFRM2C.2250
	labelTabPriceIncrease002800_AZ9999A999_universalLabel.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease002800_AZ9999A999_universalLabel.setForeground( ColorCache.find.with( 125,125,255 ) ); // AZJFRM2C.2355
	labelTabPriceIncrease002800_AZ9999A999_universalLabel.setText( "TP? on the Browser" );// AZJFRM2C.2385
	labelTabPriceIncrease002800_AZ9999A999_universalLabel.setSize( 18 *14, -1 ); // AZJFRM2C.2405
	TabPriceIncreasehpane006004.add( labelTabPriceIncrease002800_AZ9999A999_universalLabel, new AbsoluteConstraints( // AZJFRM2C.2505
			51 *Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			18 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.1430
	if ( dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.isVisible() ) // AZJFRM2C.1816
		TabPriceIncreasehpane006004.add( dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate, new AbsoluteConstraints( // AZJFRM2C.1828
				31 *Global.fontWidth +0, // AZJFRM2C.1840
				5 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.setName( "labelTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate" ); // AZJFRM2C.2250
	labelTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.2330
	labelTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.setText( "Effective Date" );// AZJFRM2C.2385
	labelTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.setSize( 14 *14, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "N152" ); // AZJFRM2C.2450
	labelTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabPriceIncreasehpane006004.add( labelTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate, new AbsoluteConstraints( // AZJFRM2C.2505
			31 *Global.fontWidth - labelTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			5 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			14 *14, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	} // AZJFRM2C.410
	public void initTabSurCharges() { // AZJFRM2C.425
		JComponent currComponent; String featureId; // AZJFRM2C.440
		MouseAdapterForBrFrame mouseClickListener =new MouseAdapterForBrFrame(); // AZJFRM2C.455
		mouseAdapters.add( mouseClickListener ); // AZJFRM2C.470
	GroupLayout TabSurChargeshPaneScrollLayout001000 = new GroupLayout( TabSurChargesHpaneScroll001000 ); // AZJFRM2C.4550
	JLabel TabSurChargesLabel001000 = new JLabel( "Surcharge" ); // AZJFRM2C.4570
	TabSurChargesHpaneScroll001000.setLayout( TabSurChargeshPaneScrollLayout001000 ); // AZJFRM2C.4590
	TabSurChargeshPaneScrollLayout001000.setHorizontalGroup( // AZJFRM2C.4605
	TabSurChargeshPaneScrollLayout001000.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2C.4620
		.addGroup( TabSurChargeshPaneScrollLayout001000.createSequentialGroup()// AZJFRM2C.4635
		.addGroup( TabSurChargeshPaneScrollLayout001000.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2C.4650
		.addGroup( TabSurChargeshPaneScrollLayout001000.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2C.4665
		.addComponent( scrollTabSurCharges001000.combinedPanel, 0, GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE ) // AZJFRM2C.4680
		.addGroup( TabSurChargeshPaneScrollLayout001000.createSequentialGroup()// AZJFRM2C.4695
		.addComponent( scrollTabSurCharges001000.filterPane, 0, GroupLayout.DEFAULT_SIZE,  Short.MAX_VALUE )// AZJFRM2C.4710
		.addContainerGap() ) ) // AZJFRM2C.4725
		.addGroup( GroupLayout.Alignment.TRAILING, TabSurChargeshPaneScrollLayout001000.createSequentialGroup() // AZJFRM2C.4750
		.addComponent( TabSurChargesLabel001000 ) // AZJFRM2C.4785
		.addComponent( TabSurChargesAdd ) // AZJFRM2C.4800
		.addComponent( TabSurChargesInsert ) // AZJFRM2C.4815
		.addComponent( TabSurChargesEdit ) // AZJFRM2C.4830
		.addComponent( TabSurChargesDelete ) // AZJFRM2C.4845
		) ) ) ); // AZJFRM2C.4860
	TabSurChargeshPaneScrollLayout001000.setVerticalGroup( // AZJFRM2C.4880
	TabSurChargeshPaneScrollLayout001000.createParallelGroup( GroupLayout.Alignment.LEADING ) // AZJFRM2C.4895
		.addGroup( TabSurChargeshPaneScrollLayout001000.createSequentialGroup() // AZJFRM2C.4910
		.addGroup( TabSurChargeshPaneScrollLayout001000.createParallelGroup( GroupLayout.Alignment.BASELINE ) // AZJFRM2C.4930
		.addComponent( TabSurChargesLabel001000 ) // AZJFRM2C.4945
		.addComponent( TabSurChargesAdd ) // AZJFRM2C.4960
		.addComponent( TabSurChargesInsert ) // AZJFRM2C.4975
		.addComponent( TabSurChargesEdit ) // AZJFRM2C.4990
		.addComponent( TabSurChargesDelete ) // AZJFRM2C.5005
		).addComponent( scrollTabSurCharges001000.combinedPanel, 60, 60, Short.MAX_VALUE ) // AZJFRM2C.5020
		.addComponent( scrollTabSurCharges001000.filterPane, 60, 60, GroupLayout.PREFERRED_SIZE ) ) ); // AZJFRM2C.5030
	currComponent = TabSurChargesAdd; // AZJFRM2C.4015
	currComponent.setName( "TabSurChargesAdd" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Add" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	currComponent.setVisible( true && Global.checkSecurity( "AZ","1439", new varArray<>( "AR", "2011", "MASTER", "001800", "Add" ), false, javaEditFrame ) ); // AZJFRM2C.4155
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { TabSurChargesAdd( evt ); } } ); // AZJFRM2C.4195
		TabSurChargesAdd.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
// AZJFRM2C.4245
	// AZJFRM2C.4260
	currComponent = TabSurChargesInsert; // AZJFRM2C.4015
	currComponent.setName( "TabSurChargesInsert" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Insert" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	currComponent.setVisible( true && Global.checkSecurity( "AZ","1439", new varArray<>( "AR", "2011", "MASTER", "001800", "Add" ), false, javaEditFrame ) ); // AZJFRM2C.4155
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { TabSurChargesInsert( evt ); } } ); // AZJFRM2C.4195
		TabSurChargesInsert.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
// AZJFRM2C.4245
	// AZJFRM2C.4260
	currComponent = TabSurChargesEdit; // AZJFRM2C.4015
	currComponent.setName( "TabSurChargesEdit" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Edit" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	currComponent.setVisible( true && Global.checkSecurity( "AZ","1439", new varArray<>( "AR", "2011", "MASTER", "001800", "Edit" ), false, javaEditFrame ) ); // AZJFRM2C.4155
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { TabSurChargesEdit( evt ); } } ); // AZJFRM2C.4195
		TabSurChargesEdit.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
// AZJFRM2C.4245
	// AZJFRM2C.4260
	currComponent = TabSurChargesDelete; // AZJFRM2C.4015
	currComponent.setName( "TabSurChargesDelete" ); // AZJFRM2C.4030
	currComponent.setToolTipText( "Delete" ); // AZJFRM2C.4040
	currComponent.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, 14 ) ); // AZJFRM2C.4055
	currComponent.setPreferredSize( sizeToReflect( currComponent.getFont() ) ); // AZJFRM2C.4070
	currComponent.setVisible( true && Global.checkSecurity( "AZ","1439", new varArray<>( "AR", "2011", "MASTER", "001800", "Delete" ), false, javaEditFrame ) ); // AZJFRM2C.4155
	if ( currComponent.isVisible() ) { // AZJFRM2C.4180
		addedActionListeners.add( new ActionListener() { public void actionPerformed( ActionEvent evt ) { TabSurChargesDelete( evt ); } } ); // AZJFRM2C.4195
		TabSurChargesDelete.addActionListener( addedActionListeners.get( addedActionListeners.size() -1 ) ); // AZJFRM2C.4210
	} // AZJFRM2C.4225
// AZJFRM2C.4245
	// AZJFRM2C.4260
	} // AZJFRM2C.410
	public void initTabComment() { // AZJFRM2C.425
		JComponent currComponent; String featureId; // AZJFRM2C.440
		MouseAdapterForBrFrame mouseClickListener =new MouseAdapterForBrFrame(); // AZJFRM2C.455
		mouseAdapters.add( mouseClickListener ); // AZJFRM2C.470
	textFieldTabComment001000_AR2011A001_customerBilltoDesc.setDocument( new limitInputDocument( 90 ) ); // AZJFRM2C.1404
	textFieldTabComment001000_AR2011A001_customerBilltoDesc.setDisabledTextColor( Global.disabledColor ); // AZJFRM2C.1410
	textFieldTabComment001000_AR2011A001_customerBilltoDesc.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
	if ( textFieldTabComment001000_AR2011A001_customerBilltoDesc.isVisible() ) // AZJFRM2C.1816
		TabCommenthpane006001.add( textFieldTabComment001000_AR2011A001_customerBilltoDesc, new AbsoluteConstraints( // AZJFRM2C.1828
				9 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				 -1, -1 ) ); // AZJFRM2C.1864
	labelTabComment001000_AR2011A001_customerBilltoDesc.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabComment001000_AR2011A001_customerBilltoDesc.setName( "labelTabComment001000_AR2011A001_customerBilltoDesc" ); // AZJFRM2C.2250
	labelTabComment001000_AR2011A001_customerBilltoDesc.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabComment001000_AR2011A001_customerBilltoDesc.setText( "Name" );// AZJFRM2C.2385
	labelTabComment001000_AR2011A001_customerBilltoDesc.setSize( 4 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabComment001000_AR2011A001_customerBilltoDesc, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A001" ); // AZJFRM2C.2450
	labelTabComment001000_AR2011A001_customerBilltoDesc.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCommenthpane006001.add( labelTabComment001000_AR2011A001_customerBilltoDesc, new AbsoluteConstraints( // AZJFRM2C.2505
			9 *Global.fontWidth - labelTabComment001000_AR2011A001_customerBilltoDesc.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			4 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textAreaTabComment001100_AR2011A030_commentBox.setFont( FontCache.find.with( "Courier", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
// AZJFRM2C.1444
	textAreaTabComment001100_AR2011A030_commentBox.setLineWrap( true ); // AZJFRM2C.1448
	textAreaTabComment001100_AR2011A030_commentBox.setWrapStyleWord( true ); // AZJFRM2C.1454
	textAreaTabComment001100_AR2011A030_commentBox.setPreferredSize( DimensionCache.find.with( 80 * Global.fontWidth, 10 * Global.fontHeight ) ); // AZJFRM2C.1490
	if ( ! textAreaTabComment001100_AR2011A030_commentBox.isEnabled() ) { textAreaTabComment001100_AR2011A030_commentBox.setBackground( Global.disabledBackColor ); } // AZJFRM2C.1496
	if ( textAreaTabComment001100_AR2011A030_commentBox.isVisible() ) // AZJFRM2C.1816
		TabCommenthpane006001.add( scrollPaneTabComment001100_AR2011A030_commentBox, new AbsoluteConstraints( // AZJFRM2C.1828
				9 *Global.fontWidth +0, // AZJFRM2C.1840
				3 *Global.fontHeight +0, // AZJFRM2C.1852
				80 *Global.fontWidth, 10 *Global.fontHeight ) ); // AZJFRM2C.1864
	labelTabComment001100_AR2011A030_commentBox.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabComment001100_AR2011A030_commentBox.setName( "labelTabComment001100_AR2011A030_commentBox" ); // AZJFRM2C.2250
	labelTabComment001100_AR2011A030_commentBox.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabComment001100_AR2011A030_commentBox.setText( "Comment" );// AZJFRM2C.2385
	labelTabComment001100_AR2011A030_commentBox.setSize( 7 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabComment001100_AR2011A030_commentBox, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A030" ); // AZJFRM2C.2450
	labelTabComment001100_AR2011A030_commentBox.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCommenthpane006001.add( labelTabComment001100_AR2011A030_commentBox, new AbsoluteConstraints( // AZJFRM2C.2505
			9 *Global.fontWidth - labelTabComment001100_AR2011A030_commentBox.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			3 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	textAreaTabComment001200_AR2011A079_billtoBillingNotes.setFont( FontCache.find.with( "Courier", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.1430
// AZJFRM2C.1444
	textAreaTabComment001200_AR2011A079_billtoBillingNotes.setLineWrap( true ); // AZJFRM2C.1448
	textAreaTabComment001200_AR2011A079_billtoBillingNotes.setWrapStyleWord( true ); // AZJFRM2C.1454
	textAreaTabComment001200_AR2011A079_billtoBillingNotes.setPreferredSize( DimensionCache.find.with( 80 * Global.fontWidth, 10 * Global.fontHeight ) ); // AZJFRM2C.1490
	if ( ! textAreaTabComment001200_AR2011A079_billtoBillingNotes.isEnabled() ) { textAreaTabComment001200_AR2011A079_billtoBillingNotes.setBackground( Global.disabledBackColor ); } // AZJFRM2C.1496
	if ( textAreaTabComment001200_AR2011A079_billtoBillingNotes.isVisible() ) // AZJFRM2C.1816
		TabCommenthpane006002.add( scrollPaneTabComment001200_AR2011A079_billtoBillingNotes, new AbsoluteConstraints( // AZJFRM2C.1828
				9 *Global.fontWidth +0, // AZJFRM2C.1840
				1 *Global.fontHeight +0, // AZJFRM2C.1852
				80 *Global.fontWidth, 10 *Global.fontHeight ) ); // AZJFRM2C.1864
	labelTabComment001200_AR2011A079_billtoBillingNotes.setHorizontalAlignment( SwingConstants.RIGHT ); // AZJFRM2C.2235
	labelTabComment001200_AR2011A079_billtoBillingNotes.setName( "labelTabComment001200_AR2011A079_billtoBillingNotes" ); // AZJFRM2C.2250
	labelTabComment001200_AR2011A079_billtoBillingNotes.setFont( FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize ) ); // AZJFRM2C.2330
	labelTabComment001200_AR2011A079_billtoBillingNotes.setText( "Billing" );// AZJFRM2C.2385
	labelTabComment001200_AR2011A079_billtoBillingNotes.setSize( 7 *Global.fontSize, -1 ); // AZJFRM2C.2405
	mouseClickListener.add( labelTabComment001200_AR2011A079_billtoBillingNotes, // AZJFRM2C.2430
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, "A079" ); // AZJFRM2C.2450
	labelTabComment001200_AR2011A079_billtoBillingNotes.addMouseListener( mouseClickListener ); // AZJFRM2C.2465
	TabCommenthpane006002.add( labelTabComment001200_AR2011A079_billtoBillingNotes, new AbsoluteConstraints( // AZJFRM2C.2505
			9 *Global.fontWidth - labelTabComment001200_AR2011A079_billtoBillingNotes.getWidth() - Global.fontWidth +0, // AZJFRM2C.2520
			1 *Global.fontHeight +3 +0, // AZJFRM2C.2535
			7 *Global.fontSize, // AZJFRM2C.2550
			-1 ) ); // AZJFRM2C.2560
	// AZJFRMC0.150
	// AZJFRMC0 Screen Object Initialization // AZJFRMC0.180
	textFieldDataHeader001000_AR2011C000_customerId.setName( "textFieldDataHeader001000_AR2011C000_customerId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldDataHeader001000_AR2011C000_customerId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldDataHeader001000_AR2011C000_customerId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldDataHeader001000_AR2011C000_customerIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldDataHeader001100_AR2011C001_customerBilltoId.setName( "textFieldDataHeader001100_AR2011C001_customerBilltoId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldDataHeader001100_AR2011C001_customerBilltoId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldDataHeader001100_AR2011C001_customerBilltoId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldDataHeader001100_AR2011C001_customerBilltoIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldDataHeader001200_AR2011A001_customerBilltoDesc.setName( "textFieldDataHeader001200_AR2011A001_customerBilltoDesc" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldDataHeader001200_AR2011A001_customerBilltoDesc ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldDataHeader001200_AR2011A001_customerBilltoDesc, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldDataHeader001200_AR2011A001_customerBilltoDescFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldDataHeader001300_AR2011A002_nickname.setName( "textFieldDataHeader001300_AR2011A002_nickname" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldDataHeader001300_AR2011A002_nickname ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldDataHeader001300_AR2011A002_nickname, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldDataHeader001300_AR2011A002_nicknameFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldDataHeader001400_AR2010A032_customerTypeId.setName( "textFieldDataHeader001400_AR2010A032_customerTypeId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldDataHeader001400_AR2010A032_customerTypeId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldDataHeader001400_AR2010A032_customerTypeId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldDataHeader001400_AR2010A032_customerTypeIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldDataHeader001500_AR2011A044_defaultLocation.setName( "textFieldDataHeader001500_AR2011A044_defaultLocation" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldDataHeader001500_AR2011A044_defaultLocation ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldDataHeader001500_AR2011A044_defaultLocation, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldDataHeader001500_AR2011A044_defaultLocationFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	checkBoxDataHeader001600_AR2011N126_isSurchargeSet.setName( "checkBoxDataHeader001600_AR2011N126_isSurchargeSet" ); // AZJFRMC0.5015
	checkBoxDataHeader001600_AR2011N126_isSurchargeSet.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxDataHeader001600_AR2011N126_isSurchargeSet.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxDataHeader001600_AR2011N126_isSurchargeSetFocusLost( evt ); } });// AZJFRMC0.5070
	textFieldDataHeader001700_AR2011A014_companyPhone1.setName( "textFieldDataHeader001700_AR2011A014_companyPhone1" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldDataHeader001700_AR2011A014_companyPhone1 ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldDataHeader001700_AR2011A014_companyPhone1, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldDataHeader001700_AR2011A014_companyPhone1FocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldDataHeader001800_AR2011A016_companyFax.setName( "textFieldDataHeader001800_AR2011A016_companyFax" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldDataHeader001800_AR2011A016_companyFax ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldDataHeader001800_AR2011A016_companyFax, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldDataHeader001800_AR2011A016_companyFaxFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldDataHeader001900_AR2011A023_contactName.setName( "textFieldDataHeader001900_AR2011A023_contactName" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldDataHeader001900_AR2011A023_contactName ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldDataHeader001900_AR2011A023_contactName, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldDataHeader001900_AR2011A023_contactNameFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	comboBoxTabAddress001000_AR2011A008_countryId.setName( "comboBoxTabAddress001000_AR2011A008_countryId" ); // AZJFRMC0.7015
	comboBoxTabAddress001000_AR2011A008_countryId.addFocusListener( this ); // AZJFRMC0.7030
	comboBoxTabAddress001000_AR2011A008_countryId.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { comboBoxTabAddress001000_AR2011A008_countryIdFocusLost( evt ); } } ); // AZJFRMC0.7070
	comboBoxTabAddress001000_AR2011A008_countryId.addFocusListener( new FocusAdapter() { public void focusGained( FocusEvent evt ) { comboBoxTabAddress001000_AR2011A008_countryIdFocusGained( evt ); } } ); // AZJFRMC0.7115
	textFieldTabAddress001100_AR2011A003_addressLine1.setName( "textFieldTabAddress001100_AR2011A003_addressLine1" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress001100_AR2011A003_addressLine1 ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress001100_AR2011A003_addressLine1, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress001100_AR2011A003_addressLine1FocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress001200_AR2011A004_addressLine2.setName( "textFieldTabAddress001200_AR2011A004_addressLine2" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress001200_AR2011A004_addressLine2 ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress001200_AR2011A004_addressLine2, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress001200_AR2011A004_addressLine2FocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress001300_AR2011A005_addressLine3.setName( "textFieldTabAddress001300_AR2011A005_addressLine3" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress001300_AR2011A005_addressLine3 ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress001300_AR2011A005_addressLine3, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress001300_AR2011A005_addressLine3FocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress001400_AR2011A007_city.setName( "textFieldTabAddress001400_AR2011A007_city" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress001400_AR2011A007_city ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress001400_AR2011A007_city, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress001400_AR2011A007_cityFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	comboBoxTabAddress001500_AR2011A009_countryStateId.setName( "comboBoxTabAddress001500_AR2011A009_countryStateId" ); // AZJFRMC0.7015
	comboBoxTabAddress001500_AR2011A009_countryStateId.addFocusListener( this ); // AZJFRMC0.7030
	comboBoxTabAddress001500_AR2011A009_countryStateId.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { comboBoxTabAddress001500_AR2011A009_countryStateIdFocusLost( evt ); } } ); // AZJFRMC0.7070
	comboBoxTabAddress001500_AR2011A009_countryStateId.addFocusListener( new FocusAdapter() { public void focusGained( FocusEvent evt ) { comboBoxTabAddress001500_AR2011A009_countryStateIdFocusGained( evt ); } } ); // AZJFRMC0.7115
	textFieldTabAddress001600_AR2011A011_postalCode.setName( "textFieldTabAddress001600_AR2011A011_postalCode" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress001600_AR2011A011_postalCode ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress001600_AR2011A011_postalCode, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress001600_AR2011A011_postalCodeFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress001700_AR2011A010_cityStateAndZip.setName( "textFieldTabAddress001700_AR2011A010_cityStateAndZip" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress001700_AR2011A010_cityStateAndZip ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress001700_AR2011A010_cityStateAndZip, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress001700_AR2011A010_cityStateAndZipFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress001800_AR2011A035_manager.setName( "textFieldTabAddress001800_AR2011A035_manager" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress001800_AR2011A035_manager ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress001800_AR2011A035_manager, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress001800_AR2011A035_managerFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress001900_AR2011A020_attention.setName( "textFieldTabAddress001900_AR2011A020_attention" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress001900_AR2011A020_attention ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress001900_AR2011A020_attention, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress001900_AR2011A020_attentionFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress002000_AR2011A021_contact.setName( "textFieldTabAddress002000_AR2011A021_contact" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress002000_AR2011A021_contact ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress002000_AR2011A021_contact, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress002000_AR2011A021_contactFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress002100_AR2011A049_salesGroup.setName( "textFieldTabAddress002100_AR2011A049_salesGroup" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress002100_AR2011A049_salesGroup ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress002100_AR2011A049_salesGroup, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress002100_AR2011A049_salesGroupFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	radioButtonTabAddress002200_AR2011N077_isActive.setName( "radioButtonTabAddress002200_AR2011N077_isActive" ); // AZJFRMC0.6015
	groupACTIVE.add( radioButtonTabAddress002200_AR2011N077_isActive ); // AZJFRMC0.6030
	radioButtonTabAddress002200_AR2011N077_isActive.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabAddress002200_AR2011N077_isActive.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabAddress002200_AR2011N077_isActiveFocusLost( evt ); } } ); // AZJFRMC0.6085
	radioButtonTabAddress002300_AR2011N078_isInActive.setName( "radioButtonTabAddress002300_AR2011N078_isInActive" ); // AZJFRMC0.6015
	groupACTIVE.add( radioButtonTabAddress002300_AR2011N078_isInActive ); // AZJFRMC0.6030
	radioButtonTabAddress002300_AR2011N078_isInActive.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabAddress002300_AR2011N078_isInActive.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabAddress002300_AR2011N078_isInActiveFocusLost( evt ); } } ); // AZJFRMC0.6085
	radioButtonTabAddress002400_AR2011N079_isVoid.setName( "radioButtonTabAddress002400_AR2011N079_isVoid" ); // AZJFRMC0.6015
	groupACTIVE.add( radioButtonTabAddress002400_AR2011N079_isVoid ); // AZJFRMC0.6030
	radioButtonTabAddress002400_AR2011N079_isVoid.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabAddress002400_AR2011N079_isVoid.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabAddress002400_AR2011N079_isVoidFocusLost( evt ); } } ); // AZJFRMC0.6085
	textFieldTabAddress002500_AR2011A028_invoiceEmail.setName( "textFieldTabAddress002500_AR2011A028_invoiceEmail" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress002500_AR2011A028_invoiceEmail ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress002500_AR2011A028_invoiceEmail, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress002500_AR2011A028_invoiceEmailFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress002600_AR2011A027_certificationEmail.setName( "textFieldTabAddress002600_AR2011A027_certificationEmail" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress002600_AR2011A027_certificationEmail ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress002600_AR2011A027_certificationEmail, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress002600_AR2011A027_certificationEmailFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress002700_AR2011A029_statementEmail.setName( "textFieldTabAddress002700_AR2011A029_statementEmail" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress002700_AR2011A029_statementEmail ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress002700_AR2011A029_statementEmail, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress002700_AR2011A029_statementEmailFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress002800_AR2011A048_packageTypeId.setName( "textFieldTabAddress002800_AR2011A048_packageTypeId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress002800_AR2011A048_packageTypeId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress002800_AR2011A048_packageTypeId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress002800_AR2011A048_packageTypeIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress002900_AR2011A031_packagingTypeId.setName( "textFieldTabAddress002900_AR2011A031_packagingTypeId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress002900_AR2011A031_packagingTypeId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress002900_AR2011A031_packagingTypeId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress002900_AR2011A031_packagingTypeIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress003000_AR2011A032_unitOfPrice.setName( "textFieldTabAddress003000_AR2011A032_unitOfPrice" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress003000_AR2011A032_unitOfPrice ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress003000_AR2011A032_unitOfPrice, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress003000_AR2011A032_unitOfPriceFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress003100_AR2011A060_priceListId.setName( "textFieldTabAddress003100_AR2011A060_priceListId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress003100_AR2011A060_priceListId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress003100_AR2011A060_priceListId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress003100_AR2011A060_priceListIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabAddress003200_AR2011A045_arTermsId.setName( "textFieldTabAddress003200_AR2011A045_arTermsId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabAddress003200_AR2011A045_arTermsId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabAddress003200_AR2011A045_arTermsId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabAddress003200_AR2011A045_arTermsIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	dateChooserTabDetails001000_AR2011N000_customerSince.setName( "dateChooserTabDetails001000_AR2011N000_customerSince" ); // AZJFRMC0.4015
	addedRiseDateFields.add( dateChooserTabDetails001000_AR2011N000_customerSince ); // AZJFRMC0.4035
	dateChooserTabDetails001000_AR2011N000_customerSince.addFocusListener( this ); // AZJFRMC0.4050
	dateChooserTabDetails001000_AR2011N000_customerSince.setDateFormatString( "M/d/yyyy" ); // AZJFRMC0.4070
	dateChooserTabDetails001000_AR2011N000_customerSince.addPropertyChangeListener( evt -> // AZJFRMC0.4085
			dateChooserTabDetails001000_AR2011N000_customerSincePropertyChange( // AZJFRMC0.4100
					dateChooserTabDetails001000_AR2011N000_customerSince.getDateEditor().getDate() ) ); // AZJFRMC0.4115
	textFieldTabDetails001100_AR2011A055_customerLevelId.setName( "textFieldTabDetails001100_AR2011A055_customerLevelId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabDetails001100_AR2011A055_customerLevelId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabDetails001100_AR2011A055_customerLevelId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabDetails001100_AR2011A055_customerLevelIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabDetails001200_AR2011A054_customerGroupId.setName( "textFieldTabDetails001200_AR2011A054_customerGroupId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabDetails001200_AR2011A054_customerGroupId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabDetails001200_AR2011A054_customerGroupId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabDetails001200_AR2011A054_customerGroupIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabDetails001300_AR2011A056_customerClassId.setName( "textFieldTabDetails001300_AR2011A056_customerClassId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabDetails001300_AR2011A056_customerClassId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabDetails001300_AR2011A056_customerClassId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabDetails001300_AR2011A056_customerClassIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabDetails001400_AR2011A061_salesTerritoryId.setName( "textFieldTabDetails001400_AR2011A061_salesTerritoryId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabDetails001400_AR2011A061_salesTerritoryId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabDetails001400_AR2011A061_salesTerritoryId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabDetails001400_AR2011A061_salesTerritoryIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabDetails001500_AR2011A062_salesTax.setName( "textFieldTabDetails001500_AR2011A062_salesTax" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabDetails001500_AR2011A062_salesTax ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabDetails001500_AR2011A062_salesTax, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabDetails001500_AR2011A062_salesTaxFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabDetails001600_AR2011A063_taxExemptId.setName( "textFieldTabDetails001600_AR2011A063_taxExemptId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabDetails001600_AR2011A063_taxExemptId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabDetails001600_AR2011A063_taxExemptId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabDetails001600_AR2011A063_taxExemptIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.setName( "textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowanceFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	textFieldTabDetails001800_AR2011N160_statementDays.setName( "textFieldTabDetails001800_AR2011N160_statementDays_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabDetails001800_AR2011N160_statementDays ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabDetails001800_AR2011N160_statementDays, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabDetails001800_AR2011N160_statementDaysFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	checkBoxTabDetails001900_AR2011N135_isPoRequired.setName( "checkBoxTabDetails001900_AR2011N135_isPoRequired" ); // AZJFRMC0.5015
	checkBoxTabDetails001900_AR2011N135_isPoRequired.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabDetails001900_AR2011N135_isPoRequired.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabDetails001900_AR2011N135_isPoRequiredFocusLost( evt ); } });// AZJFRMC0.5070
	textFieldTabDetails002000_AR2011A058_blanketPo.setName( "textFieldTabDetails002000_AR2011A058_blanketPo" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabDetails002000_AR2011A058_blanketPo ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabDetails002000_AR2011A058_blanketPo, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabDetails002000_AR2011A058_blanketPoFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabDetails002100_AR2011N054_quotesGoodForDays.setName( "textFieldTabDetails002100_AR2011N054_quotesGoodForDays_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabDetails002100_AR2011N054_quotesGoodForDays ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabDetails002100_AR2011N054_quotesGoodForDays, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabDetails002100_AR2011N054_quotesGoodForDaysFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	textFieldTabDetails002300_AR2011N110_quoteFollowUpDays.setName( "textFieldTabDetails002300_AR2011N110_quoteFollowUpDays_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabDetails002300_AR2011N110_quoteFollowUpDays ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabDetails002300_AR2011N110_quoteFollowUpDays, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabDetails002300_AR2011N110_quoteFollowUpDaysFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	textFieldTabDetails002500_AR2011N055_retentionYears.setName( "textFieldTabDetails002500_AR2011N055_retentionYears_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabDetails002500_AR2011N055_retentionYears ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabDetails002500_AR2011N055_retentionYears, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabDetails002500_AR2011N055_retentionYearsFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos.setName( "checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos" ); // AZJFRMC0.5015
	checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePosFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.setName( "checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal" ); // AZJFRMC0.5015
	checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotalFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling001000_AR2011N177_isWasteTreatment.setName( "checkBoxTabBilling001000_AR2011N177_isWasteTreatment" ); // AZJFRMC0.5015
	checkBoxTabBilling001000_AR2011N177_isWasteTreatment.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling001000_AR2011N177_isWasteTreatment.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling001000_AR2011N177_isWasteTreatmentFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling001200_AR2011N176_isEnergyCharge.setName( "checkBoxTabBilling001200_AR2011N176_isEnergyCharge" ); // AZJFRMC0.5015
	checkBoxTabBilling001200_AR2011N176_isEnergyCharge.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling001200_AR2011N176_isEnergyCharge.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling001200_AR2011N176_isEnergyChargeFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling001300_AR2011N071_isPriceReview.setName( "checkBoxTabBilling001300_AR2011N071_isPriceReview" ); // AZJFRMC0.5015
	checkBoxTabBilling001300_AR2011N071_isPriceReview.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling001300_AR2011N071_isPriceReview.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling001300_AR2011N071_isPriceReviewFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling001400_AR2011N223_isOePriceCheck.setName( "checkBoxTabBilling001400_AR2011N223_isOePriceCheck" ); // AZJFRMC0.5015
	checkBoxTabBilling001400_AR2011N223_isOePriceCheck.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling001400_AR2011N223_isOePriceCheck.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling001400_AR2011N223_isOePriceCheckFocusLost( evt ); } });// AZJFRMC0.5070
	textFieldTabBilling001500_AR2011N173_priceVarianceAllowance.setName( "textFieldTabBilling001500_AR2011N173_priceVarianceAllowance_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabBilling001500_AR2011N173_priceVarianceAllowance ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabBilling001500_AR2011N173_priceVarianceAllowance, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabBilling001500_AR2011N173_priceVarianceAllowanceFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.setName( "checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault" ); // AZJFRMC0.5015
	checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefaultFocusLost( evt ); } });// AZJFRMC0.5070
	textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum.setName( "textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabBilling001800_AR2011N105_customerInvoiceMinimumFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	checkBoxTabBilling001900_AR2011N127_isNoPriceOk.setName( "checkBoxTabBilling001900_AR2011N127_isNoPriceOk" ); // AZJFRMC0.5015
	checkBoxTabBilling001900_AR2011N127_isNoPriceOk.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling001900_AR2011N127_isNoPriceOk.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling001900_AR2011N127_isNoPriceOkFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling002000_AR2011N191_isBillPartialShipments.setName( "checkBoxTabBilling002000_AR2011N191_isBillPartialShipments" ); // AZJFRMC0.5015
	checkBoxTabBilling002000_AR2011N191_isBillPartialShipments.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling002000_AR2011N191_isBillPartialShipments.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling002000_AR2011N191_isBillPartialShipmentsFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts.setName( "checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts" ); // AZJFRMC0.5015
	checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling002100_AR2011N192_isBillMultipleCertsFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS.setName( "checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS" ); // AZJFRMC0.5015
	checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPSFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling002300_AR2011N218_isEmailInvoices.setName( "checkBoxTabBilling002300_AR2011N218_isEmailInvoices" ); // AZJFRMC0.5015
	checkBoxTabBilling002300_AR2011N218_isEmailInvoices.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling002300_AR2011N218_isEmailInvoices.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling002300_AR2011N218_isEmailInvoicesFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail.setName( "checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail" ); // AZJFRMC0.5015
	checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmailFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.setName( "checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice" ); // AZJFRMC0.5015
	checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoiceFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation.setName( "checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation" ); // AZJFRMC0.5015
	checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmationFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling002700_AR2011N118_isGroupedInvoice.setName( "checkBoxTabBilling002700_AR2011N118_isGroupedInvoice" ); // AZJFRMC0.5015
	checkBoxTabBilling002700_AR2011N118_isGroupedInvoice.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling002700_AR2011N118_isGroupedInvoice.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling002700_AR2011N118_isGroupedInvoiceFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling002800_AR2011N120_isBatchInvoice.setName( "checkBoxTabBilling002800_AR2011N120_isBatchInvoice" ); // AZJFRMC0.5015
	checkBoxTabBilling002800_AR2011N120_isBatchInvoice.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling002800_AR2011N120_isBatchInvoice.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling002800_AR2011N120_isBatchInvoiceFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice.setName( "checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice" ); // AZJFRMC0.5015
	checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoiceFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.setName( "checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately" ); // AZJFRMC0.5015
	checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparatelyFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.setName( "checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder" ); // AZJFRMC0.5015
	checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrderFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.setName( "checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder" ); // AZJFRMC0.5015
	checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrderFocusLost( evt ); } });// AZJFRMC0.5070
	textFieldTabCredit001000_AR2011A045_arTermsId.setName( "textFieldTabCredit001000_AR2011A045_arTermsId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabCredit001000_AR2011A045_arTermsId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabCredit001000_AR2011A045_arTermsId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabCredit001000_AR2011A045_arTermsIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabCredit001100_AR2011A046_creditLimitId.setName( "textFieldTabCredit001100_AR2011A046_creditLimitId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabCredit001100_AR2011A046_creditLimitId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabCredit001100_AR2011A046_creditLimitId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabCredit001100_AR2011A046_creditLimitIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabCredit001200_AR2011N035_creditLimit.setName( "textFieldTabCredit001200_AR2011N035_creditLimit_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabCredit001200_AR2011N035_creditLimit ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabCredit001200_AR2011N035_creditLimit, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabCredit001200_AR2011N035_creditLimitFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	textFieldTabCredit001300_AR2011A090_creditStatus.setName( "textFieldTabCredit001300_AR2011A090_creditStatus" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabCredit001300_AR2011A090_creditStatus ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabCredit001300_AR2011A090_creditStatus, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabCredit001300_AR2011A090_creditStatusFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	checkBoxTabCredit001400_AR2011N130_isCreditHold.setName( "checkBoxTabCredit001400_AR2011N130_isCreditHold" ); // AZJFRMC0.5015
	checkBoxTabCredit001400_AR2011N130_isCreditHold.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabCredit001400_AR2011N130_isCreditHold.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabCredit001400_AR2011N130_isCreditHoldFocusLost( evt ); } });// AZJFRMC0.5070
	dateChooserTabCredit001500_AR2011N151_creditHoldDate.setName( "dateChooserTabCredit001500_AR2011N151_creditHoldDate" ); // AZJFRMC0.4015
	addedRiseDateFields.add( dateChooserTabCredit001500_AR2011N151_creditHoldDate ); // AZJFRMC0.4035
	dateChooserTabCredit001500_AR2011N151_creditHoldDate.addFocusListener( this ); // AZJFRMC0.4050
	dateChooserTabCredit001500_AR2011N151_creditHoldDate.setDateFormatString( "M/d/yyyy" ); // AZJFRMC0.4070
	dateChooserTabCredit001500_AR2011N151_creditHoldDate.addPropertyChangeListener( evt -> // AZJFRMC0.4085
			dateChooserTabCredit001500_AR2011N151_creditHoldDatePropertyChange( // AZJFRMC0.4100
					dateChooserTabCredit001500_AR2011N151_creditHoldDate.getDateEditor().getDate() ) ); // AZJFRMC0.4115
	checkBoxTabCredit001700_AR2011N131_isOrderEntryHold.setName( "checkBoxTabCredit001700_AR2011N131_isOrderEntryHold" ); // AZJFRMC0.5015
	checkBoxTabCredit001700_AR2011N131_isOrderEntryHold.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabCredit001700_AR2011N131_isOrderEntryHold.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabCredit001700_AR2011N131_isOrderEntryHoldFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabCredit001900_AR2011N132_isShippingHold.setName( "checkBoxTabCredit001900_AR2011N132_isShippingHold" ); // AZJFRMC0.5015
	checkBoxTabCredit001900_AR2011N132_isShippingHold.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabCredit001900_AR2011N132_isShippingHold.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabCredit001900_AR2011N132_isShippingHoldFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabCredit002100_AR2011N133_isAutoCreditHold.setName( "checkBoxTabCredit002100_AR2011N133_isAutoCreditHold" ); // AZJFRMC0.5015
	checkBoxTabCredit002100_AR2011N133_isAutoCreditHold.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabCredit002100_AR2011N133_isAutoCreditHold.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabCredit002100_AR2011N133_isAutoCreditHoldFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation.setName( "checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation" ); // AZJFRMC0.5015
	checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmationFocusLost( evt ); } });// AZJFRMC0.5070
	textFieldTabCredit002500_AR2011N035_creditLimit.setName( "textFieldTabCredit002500_AR2011N035_creditLimit_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabCredit002500_AR2011N035_creditLimit ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabCredit002500_AR2011N035_creditLimit, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabCredit002500_AR2011N035_creditLimitFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	textFieldTabCredit002700_AR2011N036_highCreditBalance.setName( "textFieldTabCredit002700_AR2011N036_highCreditBalance_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabCredit002700_AR2011N036_highCreditBalance ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabCredit002700_AR2011N036_highCreditBalance, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabCredit002700_AR2011N036_highCreditBalanceFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	checkBoxTabCredit002900_AR2011N135_isPoRequired.setName( "checkBoxTabCredit002900_AR2011N135_isPoRequired" ); // AZJFRMC0.5015
	checkBoxTabCredit002900_AR2011N135_isPoRequired.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabCredit002900_AR2011N135_isPoRequired.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabCredit002900_AR2011N135_isPoRequiredFocusLost( evt ); } });// AZJFRMC0.5070
	textFieldTabCredit003100_AR2011A058_blanketPo.setName( "textFieldTabCredit003100_AR2011A058_blanketPo" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabCredit003100_AR2011A058_blanketPo ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabCredit003100_AR2011A058_blanketPo, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabCredit003100_AR2011A058_blanketPoFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabCredit003300_AR2011N054_quotesGoodForDays.setName( "textFieldTabCredit003300_AR2011N054_quotesGoodForDays_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabCredit003300_AR2011N054_quotesGoodForDays ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabCredit003300_AR2011N054_quotesGoodForDays, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabCredit003300_AR2011N054_quotesGoodForDaysFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned.setName( "checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned" ); // AZJFRMC0.5015
	checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabCredit003500_AR2011N091_isCreditApplicationSignedFocusLost( evt ); } });// AZJFRMC0.5070
	textFieldTabCredit003600_AR2011A018_currencyId.setName( "textFieldTabCredit003600_AR2011A018_currencyId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabCredit003600_AR2011A018_currencyId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabCredit003600_AR2011A018_currencyId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabCredit003600_AR2011A018_currencyIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabCredit003700_AR2011A059_federalTaxId.setName( "textFieldTabCredit003700_AR2011A059_federalTaxId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabCredit003700_AR2011A059_federalTaxId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabCredit003700_AR2011A059_federalTaxId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabCredit003700_AR2011A059_federalTaxIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabCredit003800_AR2011A063_taxExemptId.setName( "textFieldTabCredit003800_AR2011A063_taxExemptId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabCredit003800_AR2011A063_taxExemptId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabCredit003800_AR2011A063_taxExemptId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabCredit003800_AR2011A063_taxExemptIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	checkBoxTabQuality001000_AR2011N128_isAllowWoItemList.setName( "checkBoxTabQuality001000_AR2011N128_isAllowWoItemList" ); // AZJFRMC0.5015
	checkBoxTabQuality001000_AR2011N128_isAllowWoItemList.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabQuality001000_AR2011N128_isAllowWoItemList.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabQuality001000_AR2011N128_isAllowWoItemListFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabQuality001200_AR2011N080_isReview.setName( "checkBoxTabQuality001200_AR2011N080_isReview" ); // AZJFRMC0.5015
	checkBoxTabQuality001200_AR2011N080_isReview.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabQuality001200_AR2011N080_isReview.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabQuality001200_AR2011N080_isReviewFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabQuality001400_AR2011N116_isSkipQualityReview.setName( "checkBoxTabQuality001400_AR2011N116_isSkipQualityReview" ); // AZJFRMC0.5015
	checkBoxTabQuality001400_AR2011N116_isSkipQualityReview.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabQuality001400_AR2011N116_isSkipQualityReview.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabQuality001400_AR2011N116_isSkipQualityReviewFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabQuality001600_AR2011N117_isSkipContractReview.setName( "checkBoxTabQuality001600_AR2011N117_isSkipContractReview" ); // AZJFRMC0.5015
	checkBoxTabQuality001600_AR2011N117_isSkipContractReview.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabQuality001600_AR2011N117_isSkipContractReview.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabQuality001600_AR2011N117_isSkipContractReviewFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setName( "checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem" ); // AZJFRMC0.5015
	checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItemFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabQuality002000_AR2011N082_isNadcap.setName( "checkBoxTabQuality002000_AR2011N082_isNadcap" ); // AZJFRMC0.5015
	checkBoxTabQuality002000_AR2011N082_isNadcap.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabQuality002000_AR2011N082_isNadcap.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabQuality002000_AR2011N082_isNadcapFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabQuality002200_AR2011N043_isCertify.setName( "checkBoxTabQuality002200_AR2011N043_isCertify" ); // AZJFRMC0.5015
	checkBoxTabQuality002200_AR2011N043_isCertify.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabQuality002200_AR2011N043_isCertify.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabQuality002200_AR2011N043_isCertifyFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabQuality002400_AR2011N115_isLotControl.setName( "checkBoxTabQuality002400_AR2011N115_isLotControl" ); // AZJFRMC0.5015
	checkBoxTabQuality002400_AR2011N115_isLotControl.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabQuality002400_AR2011N115_isLotControl.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabQuality002400_AR2011N115_isLotControlFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabQuality002600_AR2011N129_isQualityHold.setName( "checkBoxTabQuality002600_AR2011N129_isQualityHold" ); // AZJFRMC0.5015
	checkBoxTabQuality002600_AR2011N129_isQualityHold.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabQuality002600_AR2011N129_isQualityHold.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabQuality002600_AR2011N129_isQualityHoldFocusLost( evt ); } });// AZJFRMC0.5070
	textFieldTabQuality002800_AR2011N049_turnaroundDays.setName( "textFieldTabQuality002800_AR2011N049_turnaroundDays_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabQuality002800_AR2011N049_turnaroundDays ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabQuality002800_AR2011N049_turnaroundDays, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabQuality002800_AR2011N049_turnaroundDaysFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	textFieldTabQuality003000_AR2011A037_priority.setName( "textFieldTabQuality003000_AR2011A037_priority" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabQuality003000_AR2011A037_priority ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabQuality003000_AR2011A037_priority, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabQuality003000_AR2011A037_priorityFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabQuality003200_AR2011A033_productionSortOrder.setName( "textFieldTabQuality003200_AR2011A033_productionSortOrder" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabQuality003200_AR2011A033_productionSortOrder ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabQuality003200_AR2011A033_productionSortOrder, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabQuality003200_AR2011A033_productionSortOrderFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	checkBoxTabQuality003400_AR2011N195_isEmailCertifications.setName( "checkBoxTabQuality003400_AR2011N195_isEmailCertifications" ); // AZJFRMC0.5015
	checkBoxTabQuality003400_AR2011N195_isEmailCertifications.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabQuality003400_AR2011N195_isEmailCertifications.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabQuality003400_AR2011N195_isEmailCertificationsFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabQuality003600_AR2011N119_isDoNotEtch.setName( "checkBoxTabQuality003600_AR2011N119_isDoNotEtch" ); // AZJFRMC0.5015
	checkBoxTabQuality003600_AR2011N119_isDoNotEtch.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabQuality003600_AR2011N119_isDoNotEtch.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabQuality003600_AR2011N119_isDoNotEtchFocusLost( evt ); } });// AZJFRMC0.5070
	radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer.setName( "radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer" ); // AZJFRMC0.6015
	groupSCRAP.add( radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer ); // AZJFRMC0.6030
	radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomerFocusLost( evt ); } } ); // AZJFRMC0.6085
	radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer.setName( "radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer" ); // AZJFRMC0.6015
	groupSCRAP.add( radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer ); // AZJFRMC0.6030
	radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturerFocusLost( evt ); } } ); // AZJFRMC0.6085
	radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap.setName( "radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap" ); // AZJFRMC0.6015
	groupSCRAP.add( radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap ); // AZJFRMC0.6030
	radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabQuality004000_AR2011N157_isDisposeOfScrapFocusLost( evt ); } } ); // AZJFRMC0.6085
	checkBoxTabCustQuality001000_AR2011N043_isCertify.setName( "checkBoxTabCustQuality001000_AR2011N043_isCertify" ); // AZJFRMC0.5015
	checkBoxTabCustQuality001000_AR2011N043_isCertify.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabCustQuality001000_AR2011N043_isCertify.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabCustQuality001000_AR2011N043_isCertifyFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.setName( "checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe" ); // AZJFRMC0.5015
	checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOeFocusLost( evt ); } });// AZJFRMC0.5070
	textFieldTabCustQuality001200_AR2011N049_turnaroundDays.setName( "textFieldTabCustQuality001200_AR2011N049_turnaroundDays_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabCustQuality001200_AR2011N049_turnaroundDays ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabCustQuality001200_AR2011N049_turnaroundDays, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabCustQuality001200_AR2011N049_turnaroundDaysFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	textFieldTabCustQuality001300_AR2011A037_priority.setName( "textFieldTabCustQuality001300_AR2011A037_priority" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabCustQuality001300_AR2011A037_priority ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabCustQuality001300_AR2011A037_priority, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabCustQuality001300_AR2011A037_priorityFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textFieldTabCustQuality001400_AR2011A033_productionSortOrder.setName( "textFieldTabCustQuality001400_AR2011A033_productionSortOrder" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabCustQuality001400_AR2011A033_productionSortOrder ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabCustQuality001400_AR2011A033_productionSortOrder, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabCustQuality001400_AR2011A033_productionSortOrderFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications.setName( "checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications" ); // AZJFRMC0.5015
	checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabCustQuality001500_AR2011N195_isEmailCertificationsFocusLost( evt ); } });// AZJFRMC0.5070
	textFieldTabCustQuality001600_AR2011N145_htSampleSize.setName( "textFieldTabCustQuality001600_AR2011N145_htSampleSize_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabCustQuality001600_AR2011N145_htSampleSize ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabCustQuality001600_AR2011N145_htSampleSize, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabCustQuality001600_AR2011N145_htSampleSizeFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	textFieldTabCustQuality001700_AR2011N146_zincSampleSize.setName( "textFieldTabCustQuality001700_AR2011N146_zincSampleSize_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabCustQuality001700_AR2011N146_zincSampleSize ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabCustQuality001700_AR2011N146_zincSampleSize, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabCustQuality001700_AR2011N146_zincSampleSizeFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	checkBoxTabCustQuality001800_AR2011N147_isSendSamples.setName( "checkBoxTabCustQuality001800_AR2011N147_isSendSamples" ); // AZJFRMC0.5015
	checkBoxTabCustQuality001800_AR2011N147_isSendSamples.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabCustQuality001800_AR2011N147_isSendSamples.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabCustQuality001800_AR2011N147_isSendSamplesFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabCustQuality001900_AR2011N148_isSendMounts.setName( "checkBoxTabCustQuality001900_AR2011N148_isSendMounts" ); // AZJFRMC0.5015
	checkBoxTabCustQuality001900_AR2011N148_isSendMounts.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabCustQuality001900_AR2011N148_isSendMounts.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabCustQuality001900_AR2011N148_isSendMountsFocusLost( evt ); } });// AZJFRMC0.5070
	textFieldTabCustQuality002000_AR2011N171_quantityPerBox.setName( "textFieldTabCustQuality002000_AR2011N171_quantityPerBox_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabCustQuality002000_AR2011N171_quantityPerBox ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabCustQuality002000_AR2011N171_quantityPerBox, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabCustQuality002000_AR2011N171_quantityPerBoxFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	textFieldTabCustQuality002100_AR2011N170_boxesPerPallet.setName( "textFieldTabCustQuality002100_AR2011N170_boxesPerPallet_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabCustQuality002100_AR2011N170_boxesPerPallet ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabCustQuality002100_AR2011N170_boxesPerPallet, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabCustQuality002100_AR2011N170_boxesPerPalletFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	textFieldTabCustQuality002200_AR2011N172_lbsPerPallet.setName( "textFieldTabCustQuality002200_AR2011N172_lbsPerPallet_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabCustQuality002200_AR2011N172_lbsPerPallet ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabCustQuality002200_AR2011N172_lbsPerPallet, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabCustQuality002200_AR2011N172_lbsPerPalletFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	textFieldTabChargeLimit001000_AR2411C001_customerBilltoId.setName( "textFieldTabChargeLimit001000_AR2411C001_customerBilltoId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabChargeLimit001000_AR2411C001_customerBilltoId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabChargeLimit001000_AR2411C001_customerBilltoId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabChargeLimit001000_AR2411C001_customerBilltoIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	scrollTabChargeLimit001200.dataTable.addMouseListener( new MouseAdapter() { // AZJFRMC0.680
			public void mousePressed( MouseEvent evt ) { scrollTabChargeLimit001200MouseClickedPressed( evt ); } // AZJFRMC0.700
			public void mouseReleased( MouseEvent evt ) { scrollTabChargeLimit001200MouseClickedReleased( evt ); } } ); // AZJFRMC0.720
	addedLookups.add( scrollTabChargeLimit001200 ); // AZJFRMC0.735
	textFieldTabPriceIncrease001000_AR2011A060_priceListId.setName( "textFieldTabPriceIncrease001000_AR2011A060_priceListId" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabPriceIncrease001000_AR2011A060_priceListId ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabPriceIncrease001000_AR2011A060_priceListId, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabPriceIncrease001000_AR2011A060_priceListIdFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices.setName( "checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices" ); // AZJFRMC0.5015
	checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePricesFocusLost( evt ); } });// AZJFRMC0.5070
	textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.setName( "textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValueFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.setName( "radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent" ); // AZJFRMC0.6015
	groupUNIT_IN.add( radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent ); // AZJFRMC0.6030
	radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercentFocusLost( evt ); } } ); // AZJFRMC0.6085
	radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.setName( "radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust" ); // AZJFRMC0.6015
	groupUNIT_IN.add( radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust ); // AZJFRMC0.6030
	radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjustFocusLost( evt ); } } ); // AZJFRMC0.6085
	radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.setName( "radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet" ); // AZJFRMC0.6015
	groupUNIT_IN.add( radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet ); // AZJFRMC0.6030
	radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSetFocusLost( evt ); } } ); // AZJFRMC0.6085
	textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.setName( "textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValueFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.setName( "radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent" ); // AZJFRMC0.6015
	groupMIN_IN.add( radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent ); // AZJFRMC0.6030
	radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercentFocusLost( evt ); } } ); // AZJFRMC0.6085
	radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.setName( "radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust" ); // AZJFRMC0.6015
	groupMIN_IN.add( radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust ); // AZJFRMC0.6030
	radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjustFocusLost( evt ); } } ); // AZJFRMC0.6085
	radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.setName( "radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet" ); // AZJFRMC0.6015
	groupMIN_IN.add( radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet ); // AZJFRMC0.6030
	radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSetFocusLost( evt ); } } ); // AZJFRMC0.6085
	textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.setName( "textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue_INPUTN" ); // AZJFRMC0.3015
	addedTextFields.add( textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue ); // AZJFRMC0.3030
	addFocusAdapterTo( textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue, new FocusAdapter() { // AZJFRMC0.3045
			public void focusLost( FocusEvent evt ) { textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValueFocusLost( evt ); } // AZJFRMC0.3065
			} ); // AZJFRMC0.3115
	radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.setName( "radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent" ); // AZJFRMC0.6015
	groupPO_MIN_IN.add( radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent ); // AZJFRMC0.6030
	radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercentFocusLost( evt ); } } ); // AZJFRMC0.6085
	radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.setName( "radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust" ); // AZJFRMC0.6015
	groupPO_MIN_IN.add( radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust ); // AZJFRMC0.6030
	radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjustFocusLost( evt ); } } ); // AZJFRMC0.6085
	radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.setName( "radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet" ); // AZJFRMC0.6015
	groupPO_MIN_IN.add( radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet ); // AZJFRMC0.6030
	radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.addFocusListener( this ); // AZJFRMC0.6045
	radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSetFocusLost( evt ); } } ); // AZJFRMC0.6085
	dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.setName( "dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate" ); // AZJFRMC0.4015
	addedRiseDateFields.add( dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate ); // AZJFRMC0.4035
	dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.addFocusListener( this ); // AZJFRMC0.4050
	dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.setDateFormatString( "M/d/yyyy" ); // AZJFRMC0.4070
	dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.addPropertyChangeListener( evt -> // AZJFRMC0.4085
			dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDatePropertyChange( // AZJFRMC0.4100
					dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.getDateEditor().getDate() ) ); // AZJFRMC0.4115
	checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.setName( "checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode" ); // AZJFRMC0.5015
	checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCodeFocusLost( evt ); } });// AZJFRMC0.5070
	checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.setName( "checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices" ); // AZJFRMC0.5015
	checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.addFocusListener( this ); // AZJFRMC0.5030
	checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.addFocusListener( new FocusAdapter() { public void focusLost( FocusEvent evt ) { checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePricesFocusLost( evt ); } });// AZJFRMC0.5070
	dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.setName( "dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate" ); // AZJFRMC0.4015
	addedRiseDateFields.add( dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate ); // AZJFRMC0.4035
	dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.addFocusListener( this ); // AZJFRMC0.4050
	dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.setDateFormatString( "M/d/yyyy" ); // AZJFRMC0.4070
	dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.addPropertyChangeListener( evt -> // AZJFRMC0.4085
			dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDatePropertyChange( // AZJFRMC0.4100
					dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.getDateEditor().getDate() ) ); // AZJFRMC0.4115
	scrollTabSurCharges001000.dataTable.addMouseListener( new MouseAdapter() { // AZJFRMC0.680
			public void mousePressed( MouseEvent evt ) { scrollTabSurCharges001000MouseClickedPressed( evt ); } // AZJFRMC0.700
			public void mouseReleased( MouseEvent evt ) { scrollTabSurCharges001000MouseClickedReleased( evt ); } } ); // AZJFRMC0.720
	addedLookups.add( scrollTabSurCharges001000 ); // AZJFRMC0.735
	textFieldTabComment001000_AR2011A001_customerBilltoDesc.setName( "textFieldTabComment001000_AR2011A001_customerBilltoDesc" ); // AZJFRMC0.2015
	addedTextFields.add( textFieldTabComment001000_AR2011A001_customerBilltoDesc ); // AZJFRMC0.2030
	addFocusAdapterTo( textFieldTabComment001000_AR2011A001_customerBilltoDesc, new FocusAdapter() { // AZJFRMC0.2045
			public void focusLost( FocusEvent evt ) { textFieldTabComment001000_AR2011A001_customerBilltoDescFocusLost( evt ); } // AZJFRMC0.2065
			} ); // AZJFRMC0.2120
	textAreaTabComment001100_AR2011A030_commentBox.setName( "textAreaTabComment001100_AR2011A030_commentBox" ); // AZJFRMC0.2515
	addedTextAreas.add( textAreaTabComment001100_AR2011A030_commentBox ); // AZJFRMC0.2530
	textAreaTabComment001100_AR2011A030_commentBox.addFocusListener( this ); // AZJFRMC0.2545
	addedFocusAdapters.add( new FocusAdapter() { public void focusLost( FocusEvent evt ) { textAreaTabComment001100_AR2011A030_commentBoxFocusLost( evt ); } } ); // AZJFRMC0.2570
	textAreaTabComment001100_AR2011A030_commentBox.addFocusListener( addedFocusAdapters.get( addedFocusAdapters.size() -1 ) ); // AZJFRMC0.2580
	textAreaTabComment001200_AR2011A079_billtoBillingNotes.setName( "textAreaTabComment001200_AR2011A079_billtoBillingNotes" ); // AZJFRMC0.2515
	addedTextAreas.add( textAreaTabComment001200_AR2011A079_billtoBillingNotes ); // AZJFRMC0.2530
	textAreaTabComment001200_AR2011A079_billtoBillingNotes.addFocusListener( this ); // AZJFRMC0.2545
	addedFocusAdapters.add( new FocusAdapter() { public void focusLost( FocusEvent evt ) { textAreaTabComment001200_AR2011A079_billtoBillingNotesFocusLost( evt ); } } ); // AZJFRMC0.2570
	textAreaTabComment001200_AR2011A079_billtoBillingNotes.addFocusListener( addedFocusAdapters.get( addedFocusAdapters.size() -1 ) ); // AZJFRMC0.2580
	} // AZJFRM00.1270
	private void wrapUpInit() { // AZJFRM00.1285
	pack(); // AZJFRM00.1300
	focusChecker.setLast( 0, true ); // AZJFRM00.1315
} // AZJFRM00.1330
	/** become maximized, if appropriate */ // AZJFRM30.150
	public void reflectDefaultMaximumSize() { // AZJFRM30.165
		reflectDefaultMaximizationPreference( "AR", "2011", "MASTER" ); // AZJFRM30.210
	} // AZJFRM30.225
	/** AZJFRM30 Repaint Screen Objects */ // AZJFRM30.245
	@Override public void repaint_screen() { // AZJFRM30.260
		repaint_screen( false ); // AZJFRM30.275
		if ( FeatureCache.find.isEnabled( AaFeature.SITE_LOCATION ) ) { // AZJFRM30.290
			Status4.setText( "Site: "+ AR2011.getSiteId() ); } // AZJFRM30.310
	} // AZJFRM30.325
public void repaint_screen( boolean repaintAll ) { // AZJFRM30.340
	if (alwaysRepaint) repaintAll = true;// AZJFRM30.355
	if ( isClosed ) { return; } // caller closed frame // AZJFRM30.370
	boolean forSessionLog = Global.levelIsOkayFor( Level.FINEST ); // AZJFRM30.385
	repaintDataHeader( repaintAll ); // AZJFRM30.445
	if ( forSessionLog ) Global.writeToEntireSessionLog( "frame "+ javaEditFrame +" repainted header " ); // AZJFRM30.465
	repaintTabAddress( repaintAll ); // AZJFRM30.510
	if ( forSessionLog ) Global.writeToEntireSessionLog( "frame "+ javaEditFrame +" repaint TabAddress " ); // AZJFRM30.525
	repaintTabDetails( repaintAll ); // AZJFRM30.510
	if ( forSessionLog ) Global.writeToEntireSessionLog( "frame "+ javaEditFrame +" repaint TabDetails " ); // AZJFRM30.525
	repaintTabBilling( repaintAll ); // AZJFRM30.510
	if ( forSessionLog ) Global.writeToEntireSessionLog( "frame "+ javaEditFrame +" repaint TabBilling " ); // AZJFRM30.525
	repaintTabCredit( repaintAll ); // AZJFRM30.510
	if ( forSessionLog ) Global.writeToEntireSessionLog( "frame "+ javaEditFrame +" repaint TabCredit " ); // AZJFRM30.525
	repaintTabQuality( repaintAll ); // AZJFRM30.510
	if ( forSessionLog ) Global.writeToEntireSessionLog( "frame "+ javaEditFrame +" repaint TabQuality " ); // AZJFRM30.525
	repaintTabCustQuality( repaintAll ); // AZJFRM30.510
	if ( forSessionLog ) Global.writeToEntireSessionLog( "frame "+ javaEditFrame +" repaint TabCustQuality " ); // AZJFRM30.525
	repaintTabChargeLimit( repaintAll ); // AZJFRM30.510
	if ( forSessionLog ) Global.writeToEntireSessionLog( "frame "+ javaEditFrame +" repaint TabChargeLimit " ); // AZJFRM30.525
	repaintTabPriceIncrease( repaintAll ); // AZJFRM30.510
	if ( forSessionLog ) Global.writeToEntireSessionLog( "frame "+ javaEditFrame +" repaint TabPriceIncrease " ); // AZJFRM30.525
	repaintTabSurCharges( repaintAll ); // AZJFRM30.510
	if ( forSessionLog ) Global.writeToEntireSessionLog( "frame "+ javaEditFrame +" repaint TabSurCharges " ); // AZJFRM30.525
	repaintTabComment( repaintAll ); // AZJFRM30.510
	if ( forSessionLog ) Global.writeToEntireSessionLog( "frame "+ javaEditFrame +" repaint TabComment " ); // AZJFRM30.525
	focusChecker.requestFocus( getFocusOwner() ); // AZJFRM30.555
}// AZJFRM30.570
private void repaintDataHeader( boolean repaintAll ) { // screenId AR2020 TABPAY // AZJFRM30.1520
	AR2011.C000 = AR2010.C000; // AZJFRM30.1555
	if ( ( DataHeaderScroll.isShowing() && true ) || repaintAll ) { // AZJFRM30.1590
		textFieldDataHeader001000_AR2011C000_customerId.setEnabled(  true && DataHeaderEditable ); // AZJFRM30.2195
		buttonLUDataHeader001000_AR2011C000_customerId.setEnabled(  true && DataHeaderEditable ); // AZJFRM30.2210
	focusChecker.check( textFieldDataHeader001000_AR2011C000_customerId, 99001 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() )textFieldDataHeader001000_AR2011C000_customerId.setText( AR2011.C000 ); // AZJFRM30.2260
		labelDescDataHeader001000_AR2011C000_customerId.setText( AR2011.getCollumn( "SELECT * FROM aparCustomer WHERE customerId = '"+AR2011.C000+"'", "arCustomerDesc" )[ 1 ] ); // AZJFRM30.2315
		textFieldDataHeader001100_AR2011C001_customerBilltoId.setEnabled( ! AR2011.C000.trim().isEmpty() &&  true && DataHeaderEditable ); // AZJFRM30.2195
		buttonLUDataHeader001100_AR2011C001_customerBilltoId.setEnabled( ! AR2011.C000.trim().isEmpty() &&  true && DataHeaderEditable ); // AZJFRM30.2210
	focusChecker.check( textFieldDataHeader001100_AR2011C001_customerBilltoId, 99002 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() )textFieldDataHeader001100_AR2011C001_customerBilltoId.setText( AR2011.C001 ); // AZJFRM30.2260
	if ( textFieldDataHeader001200_AR2011A001_customerBilltoDesc.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A001 == null || AR2011.A001.isEmpty() ) // AZJFRM30.8350
		AR2011.A001 = AR2010.A001; // AZJFRM30.8415
	textFieldDataHeader001200_AR2011A001_customerBilltoDesc.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && DataHeaderEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldDataHeader001200_AR2011A001_customerBilltoDesc, 99003 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldDataHeader001200_AR2011A001_customerBilltoDesc.setText( AR2011.A001 ); // AZJFRM30.2560
	textFieldDataHeader001300_AR2011A002_nickname.setVisible( FeatureCache.find.isEnabled( "NICKNAME" ) && true /*A064*/ ); // AZJFRM30.8755
	labelDataHeader001300_AR2011A002_nickname.setVisible( FeatureCache.find.isEnabled( "NICKNAME" ) && true /*A064*/ ); // AZJFRM30.8770
	labelDescDataHeader001300_AR2011A002_nickname.setVisible( FeatureCache.find.isEnabled( "NICKNAME" ) && true /*A064*/ ); // AZJFRM30.8790
	if ( textFieldDataHeader001300_AR2011A002_nickname.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A002 == null || AR2011.A002.isEmpty() ) // AZJFRM30.8350
		AR2011.A002 = AR2010.A002; // AZJFRM30.8415
	textFieldDataHeader001300_AR2011A002_nickname.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && DataHeaderEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldDataHeader001300_AR2011A002_nickname, 99004 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldDataHeader001300_AR2011A002_nickname.setText( AR2011.A002 ); // AZJFRM30.2560
	textFieldDataHeader001400_AR2010A032_customerTypeId.setEnabled( ! AR2010.C000.trim().isEmpty() && true && DataHeaderEditable ); // AZJFRM30.2520
	buttonLUDataHeader001400_AR2010A032_customerTypeId.setEnabled( ! AR2010.C000.trim().isEmpty() && true && DataHeaderEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldDataHeader001400_AR2010A032_customerTypeId, 99005 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldDataHeader001400_AR2010A032_customerTypeId.setText( AR2010.A032 ); // AZJFRM30.2560
	if ( textFieldDataHeader001500_AR2011A044_defaultLocation.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A044 == null || AR2011.A044.isEmpty() ) // AZJFRM30.8350
		AR2011.A044 = AR2010.A044; // AZJFRM30.8415
	textFieldDataHeader001500_AR2011A044_defaultLocation.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && false && DataHeaderEditable ); // AZJFRM30.2520
	buttonLUDataHeader001500_AR2011A044_defaultLocation.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && false && DataHeaderEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldDataHeader001500_AR2011A044_defaultLocation, 99006 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldDataHeader001500_AR2011A044_defaultLocation.setText( AR2011.A044 ); // AZJFRM30.2560
	checkBoxDataHeader001600_AR2011N126_isSurchargeSet.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && false && DataHeaderEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxDataHeader001600_AR2011N126_isSurchargeSet, 99007 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxDataHeader001600_AR2011N126_isSurchargeSet.setSelected( AR2011.N126 ); // AZJFRM30.5050
	if ( textFieldDataHeader001700_AR2011A014_companyPhone1.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A014 == null || AR2011.A014.isEmpty() ) // AZJFRM30.8350
		AR2011.A014 = AR2010.A014; // AZJFRM30.8415
	textFieldDataHeader001700_AR2011A014_companyPhone1.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && DataHeaderEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldDataHeader001700_AR2011A014_companyPhone1, 99008 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldDataHeader001700_AR2011A014_companyPhone1.setText( AR2011.A014 ); // AZJFRM30.2560
	if ( textFieldDataHeader001800_AR2011A016_companyFax.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A016 == null || AR2011.A016.isEmpty() ) // AZJFRM30.8350
		AR2011.A016 = AR2010.A016; // AZJFRM30.8415
	textFieldDataHeader001800_AR2011A016_companyFax.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && DataHeaderEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldDataHeader001800_AR2011A016_companyFax, 99009 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldDataHeader001800_AR2011A016_companyFax.setText( AR2011.A016 ); // AZJFRM30.2560
	textFieldDataHeader001900_AR2011A023_contactName.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && DataHeaderEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldDataHeader001900_AR2011A023_contactName, 99010 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldDataHeader001900_AR2011A023_contactName.setText( AR2011.A023 ); // AZJFRM30.2560
	} } // AZJFRM30.2135
private void repaintTabAddress( boolean repaintAll ) { // screenId AR2011 TAB001 // AZJFRM30.1520
	AR2011.C000 = AR2010.C000; // AZJFRM30.1555
	if ( ( TabAddressScroll.isShowing() && true ) || repaintAll ) { // AZJFRM30.1590
	if ( comboBoxTabAddress001000_AR2011A008_countryId.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A008 == null || AR2011.A008.isEmpty() ) // AZJFRM30.8350
		AR2011.A008 = AR2010.A008; // AZJFRM30.8415
	if( ! comboBoxTabAddress001000_AR2011A008_countryIdfocusOn && focusChecker.isSafeToSet() ) { // AZJFRM30.7525
		comboBoxTabAddress001000_AR2011A008_countryId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.7540
		comboBoxTabAddress001000_AR2011A008_countryId.setModel( new DefaultComboBoxModel<>( AR2011.getColumn( // AZJFRM30.7595
			"SELECT DISTINCT apaaCountry.countryId FROM apaaCountry " + "" + " WHERE " + "1=1   AND (apaaCountry.isHidden =0)"// AZJFRM30.7630
			// AZJFRM30.7655
			// AZJFRM30.7675
			// AZJFRM30.7695
			+ " ORDER BY apaaCountry.countryId", "countryId" // AZJFRM30.7710
		 ) ) ); // AZJFRM30.7725
		comboBoxTabAddress001000_AR2011A008_countryId.setSelectedItem( AR2011.A008 ); // AZJFRM30.7740
	} // AZJFRM30.7755
	labelDescTabAddress001000_AR2011A008_countryId.setText( AR2011.getCollumn( "SELECT * FROM apaaCountry WHERE countryId = '"+AR2011.A008+"'", Global.getSqlName( "AA9016", "A001" ) )[ 1 ] ); // AZJFRM30.7825
	focusChecker.check( comboBoxTabAddress001000_AR2011A008_countryId, 99011 ); // AZJFRM30.8615
	if ( textFieldTabAddress001100_AR2011A003_addressLine1.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A003 == null || AR2011.A003.isEmpty() ) // AZJFRM30.8350
		AR2011.A003 = AR2010.A003; // AZJFRM30.8415
	textFieldTabAddress001100_AR2011A003_addressLine1.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabAddress001100_AR2011A003_addressLine1, 99012 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress001100_AR2011A003_addressLine1.setText( AR2011.A003 ); // AZJFRM30.2560
	if ( textFieldTabAddress001200_AR2011A004_addressLine2.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A004 == null || AR2011.A004.isEmpty() ) // AZJFRM30.8350
		AR2011.A004 = AR2010.A004; // AZJFRM30.8415
	textFieldTabAddress001200_AR2011A004_addressLine2.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabAddress001200_AR2011A004_addressLine2, 99013 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress001200_AR2011A004_addressLine2.setText( AR2011.A004 ); // AZJFRM30.2560
	if ( textFieldTabAddress001300_AR2011A005_addressLine3.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A005 == null || AR2011.A005.isEmpty() ) // AZJFRM30.8350
		AR2011.A005 = AR2010.A005; // AZJFRM30.8415
	textFieldTabAddress001300_AR2011A005_addressLine3.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabAddress001300_AR2011A005_addressLine3, 99014 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress001300_AR2011A005_addressLine3.setText( AR2011.A005 ); // AZJFRM30.2560
	if ( textFieldTabAddress001400_AR2011A007_city.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A007 == null || AR2011.A007.isEmpty() ) // AZJFRM30.8350
		AR2011.A007 = AR2010.A007; // AZJFRM30.8415
	textFieldTabAddress001400_AR2011A007_city.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabAddress001400_AR2011A007_city, 99015 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress001400_AR2011A007_city.setText( AR2011.A007 ); // AZJFRM30.2560
	if ( comboBoxTabAddress001500_AR2011A009_countryStateId.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A009 == null || AR2011.A009.isEmpty() ) // AZJFRM30.8350
		AR2011.A009 = AR2010.A009; // AZJFRM30.8415
	if( ! comboBoxTabAddress001500_AR2011A009_countryStateIdfocusOn && focusChecker.isSafeToSet() ) { // AZJFRM30.7525
		comboBoxTabAddress001500_AR2011A009_countryStateId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && ! AR2011.A008.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.7540
		comboBoxTabAddress001500_AR2011A009_countryStateId.setModel( new DefaultComboBoxModel<>( AR2011.getColumn( // AZJFRM30.7595
			"SELECT DISTINCT apaaCountryState.countryStateId FROM apaaCountryState " + "" + " WHERE " + "1=1   AND (apaaCountryState.isHidden =0)"// AZJFRM30.7630
			+" AND apaaCountryState.countryId = '"+AR2011.A008 + "' "// AZJFRM30.7655
			// AZJFRM30.7675
			// AZJFRM30.7695
			+ " ORDER BY apaaCountryState.countryStateId", "countryStateId" // AZJFRM30.7710
		 ) ) ); // AZJFRM30.7725
		comboBoxTabAddress001500_AR2011A009_countryStateId.setSelectedItem( AR2011.A009 ); // AZJFRM30.7740
	} // AZJFRM30.7755
	if ( textFieldTabAddress001600_AR2011A011_postalCode.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A011 == null || AR2011.A011.isEmpty() ) // AZJFRM30.8350
		AR2011.A011 = AR2010.A011; // AZJFRM30.8415
	textFieldTabAddress001600_AR2011A011_postalCode.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabAddress001600_AR2011A011_postalCode, 99017 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress001600_AR2011A011_postalCode.setText( AR2011.A011 ); // AZJFRM30.2560
	if ( textFieldTabAddress001700_AR2011A010_cityStateAndZip.isVisible() ) // AZJFRM30.8325
		AR2011.A010 = rise.services.TransformsText.combineAsCityStateZip( AR2011.A007, AR2011.A009, AR2011.A011); // AZJFRM30.8415
	textFieldTabAddress001700_AR2011A010_cityStateAndZip.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && false && TabAddressEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabAddress001700_AR2011A010_cityStateAndZip, 99018 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress001700_AR2011A010_cityStateAndZip.setText( AR2011.A010 ); // AZJFRM30.2560
	if ( textFieldTabAddress001800_AR2011A035_manager.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A035 == null || AR2011.A035.isEmpty() ) // AZJFRM30.8350
		AR2011.A035 = AR2010.A024; // AZJFRM30.8415
	textFieldTabAddress001800_AR2011A035_manager.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	buttonLUTabAddress001800_AR2011A035_manager.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabAddress001800_AR2011A035_manager, 99019 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress001800_AR2011A035_manager.setText( AR2011.A035 ); // AZJFRM30.2560
	labelDescTabAddress001800_AR2011A035_manager.setText( beanAR2011.getColumn( "SELECT * FROM aphrPerson WHERE personId = '"+ AR2011.A035 +"'", Global.getSqlName( "HR7020", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	textFieldTabAddress001900_AR2011A020_attention.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && ! AR2011.C000.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	buttonLUTabAddress001900_AR2011A020_attention.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && ! AR2011.C000.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabAddress001900_AR2011A020_attention, 99020 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress001900_AR2011A020_attention.setText( AR2011.A020 ); // AZJFRM30.2560
	labelDescTabAddress001900_AR2011A020_attention.setText( beanAR2011.getColumn( "SELECT * FROM aparCustomerContacts WHERE customerId = '"+ AR2011.C000 +"' AND customerContactsId = '"+ AR2011.A020 +"'", Global.getSqlName( "AR2014", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	textFieldTabAddress002000_AR2011A021_contact.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && ! AR2011.C000.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	buttonLUTabAddress002000_AR2011A021_contact.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && ! AR2011.C000.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabAddress002000_AR2011A021_contact, 99021 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress002000_AR2011A021_contact.setText( AR2011.A021 ); // AZJFRM30.2560
	labelDescTabAddress002000_AR2011A021_contact.setText( beanAR2011.getColumn( "SELECT * FROM aparCustomerContacts WHERE customerId = '"+ AR2011.C000 +"' AND customerContactsId = '"+ AR2011.A021 +"'", Global.getSqlName( "AR2014", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	if ( textFieldTabAddress002100_AR2011A049_salesGroup.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A049 == null || AR2011.A049.isEmpty() ) // AZJFRM30.8350
		AR2011.A049 = AR2010.A028; // AZJFRM30.8415
	textFieldTabAddress002100_AR2011A049_salesGroup.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	buttonLUTabAddress002100_AR2011A049_salesGroup.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabAddress002100_AR2011A049_salesGroup, 99022 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress002100_AR2011A049_salesGroup.setText( AR2011.A049 ); // AZJFRM30.2560
	labelDescTabAddress002100_AR2011A049_salesGroup.setText( beanAR2011.getColumn( "SELECT * FROM aphrSalesGroup WHERE salesGroupId = '"+ AR2011.A049 +"'", Global.getSqlName( "HR7055", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	radioButtonTabAddress002200_AR2011N077_isActive.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabAddress002200_AR2011N077_isActive, 99023 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabAddress002200_AR2011N077_isActive.setSelected( AR2011.N077 ); // AZJFRM30.7040
	radioButtonTabAddress002300_AR2011N078_isInActive.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabAddress002300_AR2011N078_isInActive, 99024 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabAddress002300_AR2011N078_isInActive.setSelected( AR2011.N078 ); // AZJFRM30.7040
	radioButtonTabAddress002400_AR2011N079_isVoid.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabAddress002400_AR2011N079_isVoid, 99025 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabAddress002400_AR2011N079_isVoid.setSelected( AR2011.N079 ); // AZJFRM30.7040
	textFieldTabAddress002500_AR2011A028_invoiceEmail.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabAddress002500_AR2011A028_invoiceEmail, 99026 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress002500_AR2011A028_invoiceEmail.setText( AR2011.A028 ); // AZJFRM30.2560
	textFieldTabAddress002600_AR2011A027_certificationEmail.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabAddress002600_AR2011A027_certificationEmail, 99027 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress002600_AR2011A027_certificationEmail.setText( AR2011.A027 ); // AZJFRM30.2560
	textFieldTabAddress002700_AR2011A029_statementEmail.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabAddress002700_AR2011A029_statementEmail, 99028 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress002700_AR2011A029_statementEmail.setText( AR2011.A029 ); // AZJFRM30.2560
	if ( textFieldTabAddress002800_AR2011A048_packageTypeId.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A048 == null || AR2011.A048.isEmpty() ) // AZJFRM30.8350
		AR2011.A048 = AR2010.A035; // AZJFRM30.8415
	textFieldTabAddress002800_AR2011A048_packageTypeId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	buttonLUTabAddress002800_AR2011A048_packageTypeId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabAddress002800_AR2011A048_packageTypeId, 99029 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress002800_AR2011A048_packageTypeId.setText( AR2011.A048 ); // AZJFRM30.2560
	labelDescTabAddress002800_AR2011A048_packageTypeId.setText( beanAR2011.getColumn( "SELECT * FROM apmfPackageType WHERE packageTypeId = '"+ AR2011.A048 +"'", Global.getSqlName( "MF4072", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	textFieldTabAddress002900_AR2011A031_packagingTypeId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	buttonLUTabAddress002900_AR2011A031_packagingTypeId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabAddress002900_AR2011A031_packagingTypeId, 99030 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress002900_AR2011A031_packagingTypeId.setText( AR2011.A031 ); // AZJFRM30.2560
	labelDescTabAddress002900_AR2011A031_packagingTypeId.setText( beanAR2011.getColumn( "SELECT * FROM apm3PackagingType WHERE packagingTypeId = '"+ AR2011.A031 +"'", Global.getSqlName( "M34061", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	textFieldTabAddress003000_AR2011A032_unitOfPrice.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	buttonLUTabAddress003000_AR2011A032_unitOfPrice.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabAddress003000_AR2011A032_unitOfPrice, 99031 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress003000_AR2011A032_unitOfPrice.setText( AR2011.A032 ); // AZJFRM30.2560
	labelDescTabAddress003000_AR2011A032_unitOfPrice.setText( beanAR2011.getColumn( "SELECT * FROM apaaUnitOfPrice WHERE unitOfPriceId = '"+ AR2011.A032 +"'", Global.getSqlName( "AA9033", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	textFieldTabAddress003100_AR2011A060_priceListId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	buttonLUTabAddress003100_AR2011A060_priceListId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabAddress003100_AR2011A060_priceListId, 99032 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress003100_AR2011A060_priceListId.setText( AR2011.A060 ); // AZJFRM30.2560
	labelDescTabAddress003100_AR2011A060_priceListId.setText( beanAR2011.getColumn( "SELECT * FROM apmfPriceList WHERE priceListId = '"+ AR2011.A060 +"'", Global.getSqlName( "MF4091", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	if ( textFieldTabAddress003200_AR2011A045_arTermsId.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A045 == null || AR2011.A045.isEmpty() ) // AZJFRM30.8350
		AR2011.A045 = AR2010.A045; // AZJFRM30.8415
	textFieldTabAddress003200_AR2011A045_arTermsId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2520
	buttonLUTabAddress003200_AR2011A045_arTermsId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabAddressEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabAddress003200_AR2011A045_arTermsId, 99033 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabAddress003200_AR2011A045_arTermsId.setText( AR2011.A045 ); // AZJFRM30.2560
	labelDescTabAddress003200_AR2011A045_arTermsId.setText( beanAR2011.getColumn( "SELECT * FROM aparCustomerTerms WHERE customerTermsId = '"+ AR2011.A045 +"'", Global.getSqlName( "AR2091", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	} } // AZJFRM30.2135
private void repaintTabDetails( boolean repaintAll ) { // screenId AR2011 TAB002 // AZJFRM30.1520
	AR2011.C000 = AR2010.C000; // AZJFRM30.1555
	if ( ( TabDetailsScroll.isShowing() && true ) || repaintAll ) { // AZJFRM30.1590
	if ( AR2011.N000 != null ) // AZJFRM30.4040
	utilDate = new java.util.Date( AR2011.N000.getTime() ); // AZJFRM30.4055
	else utilDate = null; // AZJFRM30.4070
	if ( focusChecker.isSafeToSet() ) { dateChooserTabDetails001000_AR2011N000_customerSince.setDate( utilDate ); // AZJFRM30.4085
	dateChooserTabDetails001000_AR2011N000_customerSince.updateUI(); // AZJFRM30.4100
	dateChooserTabDetails001000_AR2011N000_customerSince.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.4115
	dateChooserTabDetails001000_AR2011N000_customerSince.updateUI(); } // AZJFRM30.4130
	textFieldTabDetails001100_AR2011A055_customerLevelId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.2520
	buttonLUTabDetails001100_AR2011A055_customerLevelId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabDetails001100_AR2011A055_customerLevelId, 99035 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabDetails001100_AR2011A055_customerLevelId.setText( AR2011.A055 ); // AZJFRM30.2560
	labelDescTabDetails001100_AR2011A055_customerLevelId.setText( beanAR2011.getColumn( "SELECT * FROM aparCustomerLevel WHERE customerLevelId = '"+ AR2011.A055 +"'", Global.getSqlName( "AR2085", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	textFieldTabDetails001200_AR2011A054_customerGroupId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.2520
	buttonLUTabDetails001200_AR2011A054_customerGroupId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabDetails001200_AR2011A054_customerGroupId, 99036 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabDetails001200_AR2011A054_customerGroupId.setText( AR2011.A054 ); // AZJFRM30.2560
	labelDescTabDetails001200_AR2011A054_customerGroupId.setText( beanAR2011.getColumn( "SELECT * FROM aparCustomerGroup WHERE customerGroupId = '"+ AR2011.A054 +"'", Global.getSqlName( "AR2088", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	textFieldTabDetails001300_AR2011A056_customerClassId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.2520
	buttonLUTabDetails001300_AR2011A056_customerClassId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabDetails001300_AR2011A056_customerClassId, 99037 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabDetails001300_AR2011A056_customerClassId.setText( AR2011.A056 ); // AZJFRM30.2560
	labelDescTabDetails001300_AR2011A056_customerClassId.setText( beanAR2011.getColumn( "SELECT * FROM aparCustomerClass WHERE customerClassId = '"+ AR2011.A056 +"'", Global.getSqlName( "AR2093", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	textFieldTabDetails001400_AR2011A061_salesTerritoryId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.2520
	buttonLUTabDetails001400_AR2011A061_salesTerritoryId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabDetails001400_AR2011A061_salesTerritoryId, 99038 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabDetails001400_AR2011A061_salesTerritoryId.setText( AR2011.A061 ); // AZJFRM30.2560
	labelDescTabDetails001400_AR2011A061_salesTerritoryId.setText( beanAR2011.getColumn( "SELECT * FROM aparSalesTerritory WHERE salesTerritoryId = '"+ AR2011.A061 +"'", Global.getSqlName( "AR2096", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	textFieldTabDetails001500_AR2011A062_salesTax.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.2520
	buttonLUTabDetails001500_AR2011A062_salesTax.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabDetails001500_AR2011A062_salesTax, 99039 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabDetails001500_AR2011A062_salesTax.setText( AR2011.A062 ); // AZJFRM30.2560
	labelDescTabDetails001500_AR2011A062_salesTax.setText( beanAR2011.getColumn( "SELECT * FROM apmfProductCode WHERE productCodeId = '"+ AR2011.A062 +"'", Global.getSqlName( "MF4093", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	textFieldTabDetails001600_AR2011A063_taxExemptId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabDetails001600_AR2011A063_taxExemptId, 99040 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabDetails001600_AR2011A063_taxExemptId.setText( AR2011.A063 ); // AZJFRM30.2560
	textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance, 99041 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N216, 2, textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.getText().isEmpty() ) ); // AZJFRM30.3430
	textFieldTabDetails001800_AR2011N160_statementDays.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabDetails001800_AR2011N160_statementDays, 99042 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabDetails001800_AR2011N160_statementDays.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N160, 0, textFieldTabDetails001800_AR2011N160_statementDays.getText().isEmpty() ) ); // AZJFRM30.3430
	checkBoxTabDetails001900_AR2011N135_isPoRequired.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabDetails001900_AR2011N135_isPoRequired, 99043 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabDetails001900_AR2011N135_isPoRequired.setSelected( AR2011.N135 ); // AZJFRM30.5050
	textFieldTabDetails002000_AR2011A058_blanketPo.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabDetails002000_AR2011A058_blanketPo, 99044 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabDetails002000_AR2011A058_blanketPo.setText( AR2011.A058 ); // AZJFRM30.2560
	textFieldTabDetails002100_AR2011N054_quotesGoodForDays.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabDetails002100_AR2011N054_quotesGoodForDays, 99045 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabDetails002100_AR2011N054_quotesGoodForDays.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N054, 0, textFieldTabDetails002100_AR2011N054_quotesGoodForDays.getText().isEmpty() ) ); // AZJFRM30.3430
	textFieldTabDetails002300_AR2011N110_quoteFollowUpDays.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabDetails002300_AR2011N110_quoteFollowUpDays, 99046 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabDetails002300_AR2011N110_quoteFollowUpDays.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N110, 0, textFieldTabDetails002300_AR2011N110_quoteFollowUpDays.getText().isEmpty() ) ); // AZJFRM30.3430
	textFieldTabDetails002500_AR2011N055_retentionYears.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabDetails002500_AR2011N055_retentionYears, 99047 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabDetails002500_AR2011N055_retentionYears.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N055, 0, textFieldTabDetails002500_AR2011N055_retentionYears.getText().isEmpty() ) ); // AZJFRM30.3430
	checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos, 99048 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos.setSelected( AR2011.N194 ); // AZJFRM30.5050
	checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabDetailsEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal, 99049 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.setSelected( AR2011.N114 ); // AZJFRM30.5050
	} } // AZJFRM30.2135
private void repaintTabBilling( boolean repaintAll ) { // screenId AR2011 TAB005 // AZJFRM30.1520
	AR2011.C000 = AR2010.C000; // AZJFRM30.1555
	if ( ( TabBillingScroll.isShowing() && true ) || repaintAll ) { // AZJFRM30.1590
	checkBoxTabBilling001000_AR2011N177_isWasteTreatment.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling001000_AR2011N177_isWasteTreatment, 99050 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling001000_AR2011N177_isWasteTreatment.setSelected( AR2011.N177 ); // AZJFRM30.5050
	checkBoxTabBilling001200_AR2011N176_isEnergyCharge.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling001200_AR2011N176_isEnergyCharge, 99051 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling001200_AR2011N176_isEnergyCharge.setSelected( AR2011.N176 ); // AZJFRM30.5050
	checkBoxTabBilling001300_AR2011N071_isPriceReview.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling001300_AR2011N071_isPriceReview, 99052 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling001300_AR2011N071_isPriceReview.setSelected( AR2011.N071 ); // AZJFRM30.5050
	checkBoxTabBilling001400_AR2011N223_isOePriceCheck.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling001400_AR2011N223_isOePriceCheck, 99053 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling001400_AR2011N223_isOePriceCheck.setSelected( AR2011.N223 ); // AZJFRM30.5050
	textFieldTabBilling001500_AR2011N173_priceVarianceAllowance.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabBilling001500_AR2011N173_priceVarianceAllowance, 99054 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabBilling001500_AR2011N173_priceVarianceAllowance.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N173, 2, textFieldTabBilling001500_AR2011N173_priceVarianceAllowance.getText().isEmpty() ) ); // AZJFRM30.3430
	checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault, 99055 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.setSelected( AR2011.N106 ); // AZJFRM30.5050
	textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum, 99056 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N105, 2, textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum.getText().isEmpty() ) ); // AZJFRM30.3430
	checkBoxTabBilling001900_AR2011N127_isNoPriceOk.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling001900_AR2011N127_isNoPriceOk, 99057 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling001900_AR2011N127_isNoPriceOk.setSelected( AR2011.N127 ); // AZJFRM30.5050
	checkBoxTabBilling002000_AR2011N191_isBillPartialShipments.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling002000_AR2011N191_isBillPartialShipments, 99058 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling002000_AR2011N191_isBillPartialShipments.setSelected( AR2011.N191 ); // AZJFRM30.5050
	checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts, 99059 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts.setSelected( AR2011.N192 ); // AZJFRM30.5050
	checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS, 99060 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS.setSelected( AR2011.N057 ); // AZJFRM30.5050
	checkBoxTabBilling002300_AR2011N218_isEmailInvoices.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling002300_AR2011N218_isEmailInvoices, 99061 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling002300_AR2011N218_isEmailInvoices.setSelected( AR2011.N218 ); // AZJFRM30.5050
	checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail, 99062 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail.setSelected( AR2011.N190 ); // AZJFRM30.5050
	checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice, 99063 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.setSelected( AR2011.N112 ); // AZJFRM30.5050
	checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation, 99064 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation.setSelected( AR2011.N098 ); // AZJFRM30.5050
	checkBoxTabBilling002700_AR2011N118_isGroupedInvoice.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling002700_AR2011N118_isGroupedInvoice, 99065 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling002700_AR2011N118_isGroupedInvoice.setSelected( AR2011.N118 ); // AZJFRM30.5050
	checkBoxTabBilling002800_AR2011N120_isBatchInvoice.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling002800_AR2011N120_isBatchInvoice, 99066 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling002800_AR2011N120_isBatchInvoice.setSelected( AR2011.N120 ); // AZJFRM30.5050
	checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice, 99067 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice.setSelected( AR2011.N193 ); // AZJFRM30.5050
	checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately, 99068 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.setSelected( AR2011.N097 ); // AZJFRM30.5050
	checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder, 99069 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.setSelected( AR2011.N108 ); // AZJFRM30.5050
	checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabBillingEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder, 99070 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.setSelected( AR2011.N109 ); // AZJFRM30.5050
	} } // AZJFRM30.2135
private void repaintTabCredit( boolean repaintAll ) { // screenId AR2011 TAB006 // AZJFRM30.1520
	AR2011.C000 = AR2010.C000; // AZJFRM30.1555
	if ( ( TabCreditScroll.isShowing() && true ) || repaintAll ) { // AZJFRM30.1590
	if ( textFieldTabCredit001000_AR2011A045_arTermsId.isVisible() ) // AZJFRM30.8325
		if ( AR2011.A045 == null || AR2011.A045.isEmpty() ) // AZJFRM30.8350
		AR2011.A045 = AR2010.A045; // AZJFRM30.8415
	textFieldTabCredit001000_AR2011A045_arTermsId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.2520
	buttonLUTabCredit001000_AR2011A045_arTermsId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabCredit001000_AR2011A045_arTermsId, 99071 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabCredit001000_AR2011A045_arTermsId.setText( AR2011.A045 ); // AZJFRM30.2560
	labelDescTabCredit001000_AR2011A045_arTermsId.setText( beanAR2011.getColumn( "SELECT * FROM aparCustomerTerms WHERE customerTermsId = '"+ AR2011.A045 +"'", Global.getSqlName( "AR2091", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	textFieldTabCredit001100_AR2011A046_creditLimitId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.2520
	buttonLUTabCredit001100_AR2011A046_creditLimitId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabCredit001100_AR2011A046_creditLimitId, 99072 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabCredit001100_AR2011A046_creditLimitId.setText( AR2011.A046 ); // AZJFRM30.2560
	labelDescTabCredit001100_AR2011A046_creditLimitId.setText( beanAR2011.getColumn( "SELECT * FROM aparCreditLimit WHERE creditLimitId = '"+ AR2011.A046 +"'", Global.getSqlName( "AR2086", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	textFieldTabCredit001200_AR2011N035_creditLimit.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabCredit001200_AR2011N035_creditLimit, 99073 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabCredit001200_AR2011N035_creditLimit.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N035, 2, textFieldTabCredit001200_AR2011N035_creditLimit.getText().isEmpty() ) ); // AZJFRM30.3430
	textFieldTabCredit001300_AR2011A090_creditStatus.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.2520
	buttonLUTabCredit001300_AR2011A090_creditStatus.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabCredit001300_AR2011A090_creditStatus, 99074 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabCredit001300_AR2011A090_creditStatus.setText( AR2011.A090 ); // AZJFRM30.2560
	labelDescTabCredit001300_AR2011A090_creditStatus.setText( beanAR2011.getColumn( "SELECT * FROM apaaGenericStatus WHERE genericStatusId = '"+ AR2011.A090 +"'", Global.getSqlName( "AA9096", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	checkBoxTabCredit001400_AR2011N130_isCreditHold.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabCredit001400_AR2011N130_isCreditHold, 99075 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabCredit001400_AR2011N130_isCreditHold.setSelected( AR2011.N130 ); // AZJFRM30.5050
	if ( AR2011.N151 != null ) // AZJFRM30.4040
	utilDate = new java.util.Date( AR2011.N151.getTime() ); // AZJFRM30.4055
	else utilDate = null; // AZJFRM30.4070
	if ( focusChecker.isSafeToSet() ) { dateChooserTabCredit001500_AR2011N151_creditHoldDate.setDate( utilDate ); // AZJFRM30.4085
	dateChooserTabCredit001500_AR2011N151_creditHoldDate.updateUI(); // AZJFRM30.4100
	dateChooserTabCredit001500_AR2011N151_creditHoldDate.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.4115
	dateChooserTabCredit001500_AR2011N151_creditHoldDate.updateUI(); } // AZJFRM30.4130
	checkBoxTabCredit001700_AR2011N131_isOrderEntryHold.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabCredit001700_AR2011N131_isOrderEntryHold, 99077 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabCredit001700_AR2011N131_isOrderEntryHold.setSelected( AR2011.N131 ); // AZJFRM30.5050
	checkBoxTabCredit001900_AR2011N132_isShippingHold.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabCredit001900_AR2011N132_isShippingHold, 99078 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabCredit001900_AR2011N132_isShippingHold.setSelected( AR2011.N132 ); // AZJFRM30.5050
	checkBoxTabCredit002100_AR2011N133_isAutoCreditHold.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabCredit002100_AR2011N133_isAutoCreditHold, 99079 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabCredit002100_AR2011N133_isAutoCreditHold.setSelected( AR2011.N133 ); // AZJFRM30.5050
	checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation, 99080 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation.setSelected( AR2011.N098 ); // AZJFRM30.5050
	textFieldTabCredit002500_AR2011N035_creditLimit.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabCredit002500_AR2011N035_creditLimit, 99081 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabCredit002500_AR2011N035_creditLimit.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N035, 2, textFieldTabCredit002500_AR2011N035_creditLimit.getText().isEmpty() ) ); // AZJFRM30.3430
	textFieldTabCredit002700_AR2011N036_highCreditBalance.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabCredit002700_AR2011N036_highCreditBalance, 99082 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabCredit002700_AR2011N036_highCreditBalance.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N036, 2, textFieldTabCredit002700_AR2011N036_highCreditBalance.getText().isEmpty() ) ); // AZJFRM30.3430
	checkBoxTabCredit002900_AR2011N135_isPoRequired.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabCredit002900_AR2011N135_isPoRequired, 99083 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabCredit002900_AR2011N135_isPoRequired.setSelected( AR2011.N135 ); // AZJFRM30.5050
	textFieldTabCredit003100_AR2011A058_blanketPo.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabCredit003100_AR2011A058_blanketPo, 99084 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabCredit003100_AR2011A058_blanketPo.setText( AR2011.A058 ); // AZJFRM30.2560
	textFieldTabCredit003300_AR2011N054_quotesGoodForDays.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabCredit003300_AR2011N054_quotesGoodForDays, 99085 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabCredit003300_AR2011N054_quotesGoodForDays.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N054, 0, textFieldTabCredit003300_AR2011N054_quotesGoodForDays.getText().isEmpty() ) ); // AZJFRM30.3430
	checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned, 99086 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned.setSelected( AR2011.N091 ); // AZJFRM30.5050
	textFieldTabCredit003600_AR2011A018_currencyId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.2520
	buttonLUTabCredit003600_AR2011A018_currencyId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabCredit003600_AR2011A018_currencyId, 99087 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabCredit003600_AR2011A018_currencyId.setText( AR2011.A018 ); // AZJFRM30.2560
	labelDescTabCredit003600_AR2011A018_currencyId.setText( beanAR2011.getColumn( "SELECT * FROM apaaCurrency WHERE currencyId = '"+ AR2011.A018 +"'", Global.getSqlName( "AA9015", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	textFieldTabCredit003700_AR2011A059_federalTaxId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabCredit003700_AR2011A059_federalTaxId, 99088 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabCredit003700_AR2011A059_federalTaxId.setText( AR2011.A059 ); // AZJFRM30.2560
	textFieldTabCredit003800_AR2011A063_taxExemptId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCreditEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabCredit003800_AR2011A063_taxExemptId, 99089 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabCredit003800_AR2011A063_taxExemptId.setText( AR2011.A063 ); // AZJFRM30.2560
	} } // AZJFRM30.2135
private void repaintTabQuality( boolean repaintAll ) { // screenId AR2011 TAB003 // AZJFRM30.1520
	AR2011.C000 = AR2010.C000; // AZJFRM30.1555
	if ( ( TabQualityScroll.isShowing() && true ) || repaintAll ) { // AZJFRM30.1590
	checkBoxTabQuality001000_AR2011N128_isAllowWoItemList.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabQuality001000_AR2011N128_isAllowWoItemList, 99090 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabQuality001000_AR2011N128_isAllowWoItemList.setSelected( AR2011.N128 ); // AZJFRM30.5050
	checkBoxTabQuality001200_AR2011N080_isReview.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabQuality001200_AR2011N080_isReview, 99091 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabQuality001200_AR2011N080_isReview.setSelected( AR2011.N080 ); // AZJFRM30.5050
	checkBoxTabQuality001400_AR2011N116_isSkipQualityReview.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabQuality001400_AR2011N116_isSkipQualityReview, 99092 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabQuality001400_AR2011N116_isSkipQualityReview.setSelected( AR2011.N116 ); // AZJFRM30.5050
	checkBoxTabQuality001600_AR2011N117_isSkipContractReview.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabQuality001600_AR2011N117_isSkipContractReview, 99093 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabQuality001600_AR2011N117_isSkipContractReview.setSelected( AR2011.N117 ); // AZJFRM30.5050
	checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setVisible( FeatureCache.find.isEnabled( "SPLIT ITEMS AT PLANNING" ) && true /*A064*/ ); // AZJFRM30.8755
	labelTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setVisible( FeatureCache.find.isEnabled( "SPLIT ITEMS AT PLANNING" ) && true /*A064*/ ); // AZJFRM30.8770
	checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem, 99094 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.setSelected( AR2011.N104 ); // AZJFRM30.5050
	checkBoxTabQuality002000_AR2011N082_isNadcap.setVisible( FeatureCache.find.isEnabled( "NADCAP" ) && true /*A064*/ ); // AZJFRM30.8755
	labelTabQuality002000_AR2011N082_isNadcap.setVisible( FeatureCache.find.isEnabled( "NADCAP" ) && true /*A064*/ ); // AZJFRM30.8770
	if ( checkBoxTabQuality002000_AR2011N082_isNadcap.isVisible() ) // AZJFRM30.8325
		AR2011.N082 = AR2010.N013; // AZJFRM30.8415
	checkBoxTabQuality002000_AR2011N082_isNadcap.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && false && TabQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabQuality002000_AR2011N082_isNadcap, 99095 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabQuality002000_AR2011N082_isNadcap.setSelected( AR2011.N082 ); // AZJFRM30.5050
	if ( checkBoxTabQuality002200_AR2011N043_isCertify.isVisible() ) // AZJFRM30.8325
		AR2011.N043 = AR2010.N043; // AZJFRM30.8415
	checkBoxTabQuality002200_AR2011N043_isCertify.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && false && TabQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabQuality002200_AR2011N043_isCertify, 99096 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabQuality002200_AR2011N043_isCertify.setSelected( AR2011.N043 ); // AZJFRM30.5050
	checkBoxTabQuality002400_AR2011N115_isLotControl.setVisible( FeatureCache.find.isEnabled( "LOT CONTROL" ) && true /*A064*/ ); // AZJFRM30.8755
	labelTabQuality002400_AR2011N115_isLotControl.setVisible( FeatureCache.find.isEnabled( "LOT CONTROL" ) && true /*A064*/ ); // AZJFRM30.8770
	if ( checkBoxTabQuality002400_AR2011N115_isLotControl.isVisible() ) // AZJFRM30.8325
		AR2011.N115 = AR2010.N018; // AZJFRM30.8415
	checkBoxTabQuality002400_AR2011N115_isLotControl.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && false && TabQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabQuality002400_AR2011N115_isLotControl, 99097 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabQuality002400_AR2011N115_isLotControl.setSelected( AR2011.N115 ); // AZJFRM30.5050
	checkBoxTabQuality002600_AR2011N129_isQualityHold.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabQuality002600_AR2011N129_isQualityHold, 99098 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabQuality002600_AR2011N129_isQualityHold.setSelected( AR2011.N129 ); // AZJFRM30.5050
	textFieldTabQuality002800_AR2011N049_turnaroundDays.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabQuality002800_AR2011N049_turnaroundDays, 99099 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabQuality002800_AR2011N049_turnaroundDays.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N049, 0, textFieldTabQuality002800_AR2011N049_turnaroundDays.getText().isEmpty() ) ); // AZJFRM30.3430
	textFieldTabQuality003000_AR2011A037_priority.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabQuality003000_AR2011A037_priority, 99100 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabQuality003000_AR2011A037_priority.setText( AR2011.A037 ); // AZJFRM30.2560
	textFieldTabQuality003200_AR2011A033_productionSortOrder.setVisible( FeatureCache.find.isEnabled( "BROWSER STOP PSO" ) && true /*A064*/ ); // AZJFRM30.8755
	labelTabQuality003200_AR2011A033_productionSortOrder.setVisible( FeatureCache.find.isEnabled( "BROWSER STOP PSO" ) && true /*A064*/ ); // AZJFRM30.8770
	labelDescTabQuality003200_AR2011A033_productionSortOrder.setVisible( FeatureCache.find.isEnabled( "BROWSER STOP PSO" ) && true /*A064*/ ); // AZJFRM30.8790
	textFieldTabQuality003200_AR2011A033_productionSortOrder.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabQuality003200_AR2011A033_productionSortOrder, 99101 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabQuality003200_AR2011A033_productionSortOrder.setText( AR2011.A033 ); // AZJFRM30.2560
	checkBoxTabQuality003400_AR2011N195_isEmailCertifications.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabQuality003400_AR2011N195_isEmailCertifications, 99102 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabQuality003400_AR2011N195_isEmailCertifications.setSelected( AR2011.N195 ); // AZJFRM30.5050
	checkBoxTabQuality003600_AR2011N119_isDoNotEtch.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabQuality003600_AR2011N119_isDoNotEtch, 99103 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabQuality003600_AR2011N119_isDoNotEtch.setSelected( AR2011.N119 ); // AZJFRM30.5050
	radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer, 99104 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer.setSelected( AR2011.N155 ); // AZJFRM30.7040
	radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer, 99105 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer.setSelected( AR2011.N156 ); // AZJFRM30.7040
	radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabQualityEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap, 99106 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap.setSelected( AR2011.N157 ); // AZJFRM30.7040
	} } // AZJFRM30.2135
private void repaintTabCustQuality( boolean repaintAll ) { // screenId AR2011 TAB009 // AZJFRM30.1520
	AR2011.C000 = AR2010.C000; // AZJFRM30.1555
	if ( ( TabCustQualityScroll.isShowing() && true ) || repaintAll ) { // AZJFRM30.1590
	checkBoxTabCustQuality001000_AR2011N043_isCertify.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCustQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabCustQuality001000_AR2011N043_isCertify, 99107 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabCustQuality001000_AR2011N043_isCertify.setSelected( AR2011.N043 ); // AZJFRM30.5050
	checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCustQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe, 99108 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.setSelected( AR2011.N149 ); // AZJFRM30.5050
	textFieldTabCustQuality001200_AR2011N049_turnaroundDays.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCustQualityEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabCustQuality001200_AR2011N049_turnaroundDays, 99109 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabCustQuality001200_AR2011N049_turnaroundDays.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N049, 0, textFieldTabCustQuality001200_AR2011N049_turnaroundDays.getText().isEmpty() ) ); // AZJFRM30.3430
	textFieldTabCustQuality001300_AR2011A037_priority.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCustQualityEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabCustQuality001300_AR2011A037_priority, 99110 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabCustQuality001300_AR2011A037_priority.setText( AR2011.A037 ); // AZJFRM30.2560
	textFieldTabCustQuality001400_AR2011A033_productionSortOrder.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCustQualityEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabCustQuality001400_AR2011A033_productionSortOrder, 99111 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabCustQuality001400_AR2011A033_productionSortOrder.setText( AR2011.A033 ); // AZJFRM30.2560
	checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCustQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications, 99112 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications.setSelected( AR2011.N195 ); // AZJFRM30.5050
	textFieldTabCustQuality001600_AR2011N145_htSampleSize.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCustQualityEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabCustQuality001600_AR2011N145_htSampleSize, 99113 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabCustQuality001600_AR2011N145_htSampleSize.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N145, 0, textFieldTabCustQuality001600_AR2011N145_htSampleSize.getText().isEmpty() ) ); // AZJFRM30.3430
	textFieldTabCustQuality001700_AR2011N146_zincSampleSize.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCustQualityEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabCustQuality001700_AR2011N146_zincSampleSize, 99114 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabCustQuality001700_AR2011N146_zincSampleSize.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N146, 0, textFieldTabCustQuality001700_AR2011N146_zincSampleSize.getText().isEmpty() ) ); // AZJFRM30.3430
	checkBoxTabCustQuality001800_AR2011N147_isSendSamples.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCustQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabCustQuality001800_AR2011N147_isSendSamples, 99115 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabCustQuality001800_AR2011N147_isSendSamples.setSelected( AR2011.N147 ); // AZJFRM30.5050
	checkBoxTabCustQuality001900_AR2011N148_isSendMounts.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCustQualityEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabCustQuality001900_AR2011N148_isSendMounts, 99116 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabCustQuality001900_AR2011N148_isSendMounts.setSelected( AR2011.N148 ); // AZJFRM30.5050
	textFieldTabCustQuality002000_AR2011N171_quantityPerBox.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCustQualityEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabCustQuality002000_AR2011N171_quantityPerBox, 99117 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabCustQuality002000_AR2011N171_quantityPerBox.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N171, 2, textFieldTabCustQuality002000_AR2011N171_quantityPerBox.getText().isEmpty() ) ); // AZJFRM30.3430
	if ( textFieldTabCustQuality002100_AR2011N170_boxesPerPallet.isVisible() ) // AZJFRM30.8325
		if ( AR2011.N170 == null || AR2011.N170 == 0 ) // AZJFRM30.8365
		AR2011.N170 = 27.0; // AZJFRM30.8415
	textFieldTabCustQuality002100_AR2011N170_boxesPerPallet.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCustQualityEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabCustQuality002100_AR2011N170_boxesPerPallet, 99118 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabCustQuality002100_AR2011N170_boxesPerPallet.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N170, 2, textFieldTabCustQuality002100_AR2011N170_boxesPerPallet.getText().isEmpty() ) ); // AZJFRM30.3430
	textFieldTabCustQuality002200_AR2011N172_lbsPerPallet.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCustQualityEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabCustQuality002200_AR2011N172_lbsPerPallet, 99119 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabCustQuality002200_AR2011N172_lbsPerPallet.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N172, 2, textFieldTabCustQuality002200_AR2011N172_lbsPerPallet.getText().isEmpty() ) ); // AZJFRM30.3430
	} } // AZJFRM30.2135
private void repaintTabChargeLimit( boolean repaintAll ) { // screenId AR2411 TABMEN // AZJFRM30.1520
	AR2411.C000 = AR2010.C000; // AZJFRM30.1555
	AR2411.C001 = AR2011.C001; // AZJFRM30.1555
	if ( ( TabChargeLimitScroll.isShowing() && true ) || repaintAll ) { // AZJFRM30.1590
		textFieldTabChargeLimit001000_AR2411C001_customerBilltoId.setEnabled( ! AR2411.C000.trim().isEmpty() &&  true && TabChargeLimitEditable ); // AZJFRM30.2195
		buttonLUTabChargeLimit001000_AR2411C001_customerBilltoId.setEnabled( ! AR2411.C000.trim().isEmpty() &&  true && TabChargeLimitEditable ); // AZJFRM30.2210
	focusChecker.check( textFieldTabChargeLimit001000_AR2411C001_customerBilltoId, 99120 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() )textFieldTabChargeLimit001000_AR2411C001_customerBilltoId.setText( AR2411.C001 ); // AZJFRM30.2260
	if ( TabbedPane.getSelectedComponent().equals( TabChargeLimitScroll ) || alwaysRepaint ) { // AZJFRM30.1845
		AR2411.reindex(); // AZJFRM30.1860
		scrollTabChargeLimit001200.conditions = AR2411.MASTER_index.where+" AND "; // AZJFRM30.1875
		scrollTabChargeLimit001200.conditions += "aparBilltoChargeLimit.customerId = '" + AR2411.C000 + "' AND "; // AZJFRM30.1920
	if ( ! AR2411.C001.isEmpty() ) scrollTabChargeLimit001200.conditions += "aparBilltoChargeLimit.customerBilltoId = '" + AR2411.C001 + "' AND "; // AZJFRM30.1920
		scrollTabChargeLimit001200.refresh(); // AZJFRM30.1940
		TabChargeLimitEdit.setEnabled( scrollTabChargeLimit001200.selectedKey.size() > 0 ); } // AZJFRM30.1955
	} } // AZJFRM30.2135
private void repaintTabPriceIncrease( boolean repaintAll ) { // screenId AR2011 TAB010 // AZJFRM30.1520
	AR2011.C000 = AR2010.C000; // AZJFRM30.1555
	if ( ( TabPriceIncreaseScroll.isShowing() && true ) || repaintAll ) { // AZJFRM30.1590
	textFieldTabPriceIncrease001000_AR2011A060_priceListId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.2520
	buttonLUTabPriceIncrease001000_AR2011A060_priceListId.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.2535
	focusChecker.check( textFieldTabPriceIncrease001000_AR2011A060_priceListId, 99121 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabPriceIncrease001000_AR2011A060_priceListId.setText( AR2011.A060 ); // AZJFRM30.2560
	labelDescTabPriceIncrease001000_AR2011A060_priceListId.setText( beanAR2011.getColumn( "SELECT * FROM apmfPriceList WHERE priceListId = '"+ AR2011.A060 +"'", Global.getSqlName( "MF4091", "A001" ) )[ 1 ] ); // AZJFRM30.2630
	checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices, 99122 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices.setSelected( AR2011.N138 ); // AZJFRM30.5050
	textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue, 99123 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N162, 2, textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.getText().isEmpty() ) ); // AZJFRM30.3430
	radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent, 99124 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.setSelected( AR2011.N184 ); // AZJFRM30.7040
	radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust, 99125 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.setSelected( AR2011.N185 ); // AZJFRM30.7040
	radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet, 99126 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.setSelected( AR2011.N196 ); // AZJFRM30.7040
	textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue, 99127 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N163, 2, textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.getText().isEmpty() ) ); // AZJFRM30.3430
	radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent, 99128 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.setSelected( AR2011.N186 ); // AZJFRM30.7040
	radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust, 99129 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.setSelected( AR2011.N187 ); // AZJFRM30.7040
	radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet, 99130 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.setSelected( AR2011.N197 ); // AZJFRM30.7040
	textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.3350
	focusChecker.check( textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue, 99131 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) // AZJFRM30.3395
	textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.setText( Global.numberToString.withPrecision( // AZJFRM30.3410
			AR2011.N164, 2, textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.getText().isEmpty() ) ); // AZJFRM30.3430
	radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent, 99132 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.setSelected( AR2011.N188 ); // AZJFRM30.7040
	radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust, 99133 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.setSelected( AR2011.N189 ); // AZJFRM30.7040
	radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.7020
	focusChecker.check( radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet, 99134 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.setSelected( AR2011.N198 ); // AZJFRM30.7040
	if ( AR2011.N152 != null ) // AZJFRM30.4040
	utilDate = new java.util.Date( AR2011.N152.getTime() ); // AZJFRM30.4055
	else utilDate = null; // AZJFRM30.4070
	if ( focusChecker.isSafeToSet() ) { dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.setDate( utilDate ); // AZJFRM30.4085
	dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.updateUI(); // AZJFRM30.4100
	dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.4115
	dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDate.updateUI(); } // AZJFRM30.4130
	checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode, 99136 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.setSelected( AR2011.N158 ); // AZJFRM30.5050
	checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.5020
	focusChecker.check( checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices, 99137 ); // AZJFRM30.8615
	if ( focusChecker.isSafeToSet() ) checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.setSelected( AR2011.N154 ); // AZJFRM30.5050
	if ( AR2011.N152 != null ) // AZJFRM30.4040
	utilDate = new java.util.Date( AR2011.N152.getTime() ); // AZJFRM30.4055
	else utilDate = null; // AZJFRM30.4070
	if ( focusChecker.isSafeToSet() ) { dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.setDate( utilDate ); // AZJFRM30.4085
	dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.updateUI(); // AZJFRM30.4100
	dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabPriceIncreaseEditable ); // AZJFRM30.4115
	dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDate.updateUI(); } // AZJFRM30.4130
	} } // AZJFRM30.2135
private void repaintTabSurCharges( boolean repaintAll ) { // screenId AR2311 TABMEN // AZJFRM30.1520
	AR2311.C000 = AR2010.C000; // AZJFRM30.1555
	AR2311.C001 = AR2011.C001; // AZJFRM30.1555
	if ( ( TabSurChargesScroll.isShowing() && true ) || repaintAll ) { // AZJFRM30.1590
	if ( TabbedPane.getSelectedComponent().equals( TabSurChargesScroll ) || alwaysRepaint ) { // AZJFRM30.1845
		AR2311.reindex(); // AZJFRM30.1860
		scrollTabSurCharges001000.conditions = AR2311.MASTER_index.where+" AND "; // AZJFRM30.1875
		scrollTabSurCharges001000.conditions += "aparSurcharge.customerId = '" + AR2311.C000 + "' AND "; // AZJFRM30.1920
	if ( ! AR2311.C001.isEmpty() ) scrollTabSurCharges001000.conditions += "aparSurcharge.customerBilltoId = '" + AR2311.C001 + "' AND "; // AZJFRM30.1920
		scrollTabSurCharges001000.refresh(); // AZJFRM30.1940
		TabSurChargesEdit.setEnabled( scrollTabSurCharges001000.selectedKey.size() > 0 ); } // AZJFRM30.1955
	} } // AZJFRM30.2135
private void repaintTabComment( boolean repaintAll ) { // screenId AR2011 TAB050 // AZJFRM30.1520
	AR2011.C000 = AR2010.C000; // AZJFRM30.1555
	if ( ( TabCommentScroll.isShowing() && true ) || repaintAll ) { // AZJFRM30.1590
	textFieldTabComment001000_AR2011A001_customerBilltoDesc.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCommentEditable ); // AZJFRM30.2520
	focusChecker.check( textFieldTabComment001000_AR2011A001_customerBilltoDesc, 99139 ); // AZJFRM30.8615
		if ( focusChecker.isSafeToSet() ) textFieldTabComment001000_AR2011A001_customerBilltoDesc.setText( AR2011.A001 ); // AZJFRM30.2560
	textAreaTabComment001100_AR2011A030_commentBox.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCommentEditable ); // AZJFRM30.2920
	focusChecker.check( textAreaTabComment001100_AR2011A030_commentBox, 99140 ); // AZJFRM30.8615
	if ( textAreaTabComment001100_AR2011A030_commentBox.getRows() < AR2011.A030.split( "\n", -1 ).length -1 ) // AZJFRM30.2945
		textAreaTabComment001100_AR2011A030_commentBox.setRows( AR2011.A030.split( "\n", -1 ).length -1 + 20 ); // AZJFRM30.2960
	if ( focusChecker.isSafeToSet() ) textAreaTabComment001100_AR2011A030_commentBox.setText( AR2011.A030 ); // AZJFRM30.2975
	textAreaTabComment001200_AR2011A079_billtoBillingNotes.setEnabled( ! AR2011.C000.trim().isEmpty() && ! AR2011.C001.trim().isEmpty() && true && TabCommentEditable ); // AZJFRM30.2920
	focusChecker.check( textAreaTabComment001200_AR2011A079_billtoBillingNotes, 99141 ); // AZJFRM30.8615
	if ( textAreaTabComment001200_AR2011A079_billtoBillingNotes.getRows() < AR2011.A079.split( "\n", -1 ).length -1 ) // AZJFRM30.2945
		textAreaTabComment001200_AR2011A079_billtoBillingNotes.setRows( AR2011.A079.split( "\n", -1 ).length -1 + 20 ); // AZJFRM30.2960
	if ( focusChecker.isSafeToSet() ) textAreaTabComment001200_AR2011A079_billtoBillingNotes.setText( AR2011.A079 ); // AZJFRM30.2975
	} } // AZJFRM30.2135
	// AZJFRM40.190
// AZJFRM40 Get Required Objects for screen // AZJFRM40.205
private void globalize() { // AZJFRM40.235
	Global.beans().AR2011 = AR2011; // AZJFRM40.260
	try { AR2011.setArray(); } catch ( Exception e ){ AR2011 = new beanAR2011(); } // AZJFRM40.275
	Global.beans().AZ1030 = AZ1030; // AZJFRM40.260
	try { AZ1030.setArray(); } catch ( Exception e ){ AZ1030 = new beanAZ1030(); } // AZJFRM40.275
	Global.beans().AR2010 = AR2010; // AZJFRM40.260
	try { AR2010.setArray(); } catch ( Exception e ){ AR2010 = new beanAR2010(); } // AZJFRM40.275
	Global.beans().AR2411 = AR2411; // AZJFRM40.260
	try { AR2411.setArray(); } catch ( Exception e ){ AR2411 = new beanAR2411(); } // AZJFRM40.275
	Global.beans().AR2311 = AR2311; // AZJFRM40.260
	try { AR2311.setArray(); } catch ( Exception e ){ AR2311 = new beanAR2311(); } // AZJFRM40.275
	Global.currentEditorBean = new beanAll( "AR", "2011" ); // AZJFRM40.295
	if ( AR2011.activeData ) Global.currentEditorBean.readData( new varArray<String>( AR2011.C000, AR2011.C001 ) ); // AZJFRM40.335
} // AZJFRM40.350
 // AZJFRM4B.215
 // AZJFRM4B Screen Object Declaration // AZJFRM4B.224
public void initAction() { // AZJFRM4B.257
	globalize(); // AZJFRM4B.263
} // AZJFRM4B.281
public void close() { // AZJFRM4B.290
	for ( lookupAll curLookup : addedLookups ) { if (curLookup != null ) curLookup.dispose(); } // AZJFRM4B.302
	for ( MouseAdapterForBrFrame mouseListener : mouseAdapters ) mouseListener.destroy(); // AZJFRM4B.314
	for ( ShowsAttachments someAttachmentPane : addedAttachmentPanes ) { someAttachmentPane.wrapUpIfUsed(); } // AZJFRM4B.326
	Global.cleanScreen( this ); Global.removeFrame( this ); // AZJFRM4B.335
} // AZJFRM4B.344
public void closeAction() { // AZJFRM4B.353
	globalize(); // AZJFRM4B.359
} // AZJFRM4B.380
public void FIRST_RECORD( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-001100" ); // AZJFRM4B.1095
	AR2011.first(); // AZJFRM4B.1305
	initAction(); // AZJFRM4B.1320
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void PREVIOUS_RECORD( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-001200" ); // AZJFRM4B.1095
	AR2011.previous(); // AZJFRM4B.1345
	initAction(); // AZJFRM4B.1360
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void NEXT_RECORD( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-001300" ); // AZJFRM4B.1095
	AR2011.next(); // AZJFRM4B.1385
	initAction(); // AZJFRM4B.1400
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void LAST_RECORD( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-001400" ); // AZJFRM4B.1095
	AR2011.last(); // AZJFRM4B.1425
	initAction(); // AZJFRM4B.1440
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void ADD_RECORD( boolean confirm ) { // AZJFRM4B.1030
	ADD_RECORD( confirm, false ); } // AZJFRM4B.1045
public void ADD_RECORD( boolean confirm, boolean showCopyLookupIfNew ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-001600" ); // AZJFRM4B.1095
	if ( confirm && JOptionPane.showConfirmDialog( this, "Create new aparCustomerBillto record?" ) != JOptionPane.YES_OPTION ) return; // AZJFRM4B.2335
	beanAR2011 chanAR2011 = new beanAR2011(); // AZJFRM4B.2350
		AR2011.padData(); // AZJFRM4B.2385
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void SAVE_RECORD( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-001700" ); // AZJFRM4B.1095
	SavesRecordChanges.logChangesBetweenShadowAndRealFields( true  /* complain visually */, AR2011 );// AZJFRM4B.2695
	globalize(); // AZJFRM4B.2710
	new rise.handcode.SCREEN_CODE().ON_SAVE( AR2011 ); // AZJCALLS.3050
	{ // AZJFRM4B.2750
		AR2011.formatFields(); // AZJFRM4B.2795
		if ( AR2011.writeData() ) { // AZJFRM4B.2810
			Global.writeTrace( beanAR2011.bdkModuleId, beanAR2011.bdkTableId, new varArray<>( AR2011.C000,AR2011.C001 ), "Saved", "editAR2011MASTER" ); // AZJFRM4B.2850
			AR2011.activeData = true; // AZJFRM4B.2865
		} // AZJFRM4B.2880
	new rise.handcode.PRICING().SURCHARGEINIT( AR2011 ); // AZJCALLS.3050
		if ( javaEditFrame.N003 ) { try { setClosed( true ); } catch( PropertyVetoException pve){} close(); dispose(); return; } // AZJFRM4B.2915
	} // AZJFRM4B.2930
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void NOTES( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-001800" ); // AZJFRM4B.1095
	if ( ! AR2011.activeData && AR2011.writeData() ) AR2011.activeData = true; // AZJFRM4B.4170
	globalize(); // AZJFRM4B.4185
	notesEditor notesObject = new notesEditor( "aparCustomerBillto", "customerId = '"+ AR2011.C000 +"' " ); // AZJFRM4B.4225
	if ( ! notesObject.isClosed() ) { // AZJFRM4B.4240
		SCREEN_CODE.addScreenToMainFrame( notesObject ); // AZJFRM4B.4255
		notesObject.setFrameBean( AR2011 ); // AZJFRM4B.4270
		notesObject.setLocation( getLocation() ); } // AZJFRM4B.4285
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TRACE( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-001900" ); // AZJFRM4B.1095
	traceViewer traceView = new traceViewer( "AR", "2011", AR2011.C000, AR2011.C001 ); // AZJFRM4B.4345
	SCREEN_CODE.addScreenToMainFrame( traceView ); // AZJFRM4B.4360
	traceView.setLocation( getLocation() ); // AZJFRM4B.4370
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void OUTPUT( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-002200" ); // AZJFRM4B.1095
	PrinterJob printJob = PrinterJob.getPrinterJob(); // AZJFRM4B.4400
	String [][][] keyString = new String [ 1 ][ 5 ][ 1 ]; // AZJFRM4B.4410
	keyString[ 0 ][ 0 ][ 0 ] = AR2011.C000; // AZJFRM4B.4430
	keyString[ 0 ][ 1 ][ 0 ] = AR2011.C001; // AZJFRM4B.4430
	printJob.setPrintable( new printAll( new String[]{ "AR" }, new String[]{ "2011" }, new String[]{ "MASTER" }, keyString  ) ); // AZJFRM4B.4450
	if ( printJob.printDialog() ) { try { printJob.print(); } catch ( PrinterException pe ) { Global.exceptionOut( pe ); } } // AZJFRM4B.4460
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void PREVIEW( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-002300" ); // AZJFRM4B.1095
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void BROWSER( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-002400" ); // AZJFRM4B.1095
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void DEBUGGER( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-002500" ); // AZJFRM4B.1095
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void QUIT_PROGRAM( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-002600" ); // AZJFRM4B.1095
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void ABORT_EDIT( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-003000" ); // AZJFRM4B.1095
	if ( ! isClosable() ) { Global.momLog.logConsoleMessage( "Must close "+ javaEditFrame.getJavaFrameDesc() +" with buttons" ); return; } // AZJFRM4B.3595
	if ( JOptionPane.showConfirmDialog( this, "Abort aparCustomerBillto record edit?") == JOptionPane.YES_OPTION ) { // AZJFRM4B.3615
		AR2011.padData(); // AZJFRM4B.3630
		try { setClosed( true ); } catch( java.beans.PropertyVetoException pve ){} close(); dispose(); return; // AZJFRM4B.3650
	} // AZJFRM4B.3665
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void FIND_LINKS( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-003600" ); // AZJFRM4B.1095
	varArray<String> key = new varArray<>(); // AZJFRM4B.1465
	key.add( AR2011.C000 ); // AZJFRM4B.1485
	key.add( AR2011.C001 ); // AZJFRM4B.1485
	new rise.handcode.findLinks().displayLinks( // AZJFRM4B.1505
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, key ); // AZJFRM4B.1515
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void HELP( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-003800" ); // AZJFRM4B.1095
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void EMPTY( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-004200" ); // AZJFRM4B.1095
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void SHOW_MESSAGE_EDITOR( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button AR-2011-MASTER-004300" ); // AZJFRM4B.1095
	globalize();// AZJFRM4B.1195
	new rise.handcode.logging.PopupBus().showEditor( "AR2011", AR2011.C000, AR2011.C001 ); // AZJCALLS.3050
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void buttonLUDataHeader001000_AR2011C000_customerId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldDataHeader001000_AR2011C000_customerId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldDataHeader001000_AR2011C000_customerId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAR2010.bdkModuleId, beanAR2010.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1  AND(aparCustomer.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aparCustomer.customerId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.C000 = dataLookup.getReturnValue(); // AZJFRM4B.3980
		AR2010.readData( AR2011.C000, ! javaEditFrame.N006 ); // AZJFRM4B.4055
		initAction(); // AZJFRM4B.4070
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUDataHeader001100_AR2011C001_customerBilltoId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldDataHeader001100_AR2011C001_customerBilltoId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldDataHeader001100_AR2011C001_customerBilltoId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aparCustomerBillto.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aparCustomerBillto.customerId, aparCustomerBillto.customerBilltoId" ), // AZJFRM4B.3865
		"aparCustomerBillto.customerId = '" + // AZJFRM4B.3895
		AR2011.C000 + "' AND " + // AZJFRM4B.3905
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.C001 = dataLookup.getReturnValue(); // AZJFRM4B.3980
		AR2011.readData( AR2011.C000, AR2011.C001, ! javaEditFrame.N006 ); // AZJFRM4B.4055
		initAction(); // AZJFRM4B.4070
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUDataHeader001400_AR2010A032_customerTypeId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldDataHeader001400_AR2010A032_customerTypeId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldDataHeader001400_AR2010A032_customerTypeId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAR2090.bdkModuleId, beanAR2090.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aparCustomerType.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aparCustomerType.customerTypeId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2010.A032 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUDataHeader001500_AR2011A044_defaultLocation( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldDataHeader001500_AR2011A044_defaultLocation.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldDataHeader001500_AR2011A044_defaultLocation.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAA9069.bdkModuleId, beanAA9069.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (apaaLocationCode.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  apaaLocationCode.locationCodeId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A044 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabAddress001800_AR2011A035_manager( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabAddress001800_AR2011A035_manager.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabAddress001800_AR2011A035_manager.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanHR7020.bdkModuleId, beanHR7020.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aphrPerson.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aphrPerson.personId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A035 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabAddress001900_AR2011A020_attention( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabAddress001900_AR2011A020_attention.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabAddress001900_AR2011A020_attention.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAR2014.bdkModuleId, beanAR2014.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aparCustomerContacts.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aparCustomerContacts.customerId, aparCustomerContacts.customerContactsId" ), // AZJFRM4B.3865
		"aparCustomerContacts.customerId = '" + // AZJFRM4B.3895
		AR2011.C000 + "' AND " + // AZJFRM4B.3905
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A020 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabAddress002000_AR2011A021_contact( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabAddress002000_AR2011A021_contact.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabAddress002000_AR2011A021_contact.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAR2014.bdkModuleId, beanAR2014.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aparCustomerContacts.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aparCustomerContacts.customerId, aparCustomerContacts.customerContactsId" ), // AZJFRM4B.3865
		"aparCustomerContacts.customerId = '" + // AZJFRM4B.3895
		AR2011.C000 + "' AND " + // AZJFRM4B.3905
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A021 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabAddress002100_AR2011A049_salesGroup( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabAddress002100_AR2011A049_salesGroup.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabAddress002100_AR2011A049_salesGroup.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanHR7055.bdkModuleId, beanHR7055.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aphrSalesGroup.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aphrSalesGroup.salesGroupId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A049 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabAddress002800_AR2011A048_packageTypeId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabAddress002800_AR2011A048_packageTypeId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabAddress002800_AR2011A048_packageTypeId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanMF4072.bdkModuleId, beanMF4072.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (apmfPackageType.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  apmfPackageType.packageTypeId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A048 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabAddress002900_AR2011A031_packagingTypeId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabAddress002900_AR2011A031_packagingTypeId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabAddress002900_AR2011A031_packagingTypeId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanM34061.bdkModuleId, beanM34061.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (apm3PackagingType.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  apm3PackagingType.packagingTypeId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A031 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabAddress003000_AR2011A032_unitOfPrice( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabAddress003000_AR2011A032_unitOfPrice.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabAddress003000_AR2011A032_unitOfPrice.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAA9033.bdkModuleId, beanAA9033.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (apaaUnitOfPrice.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  apaaUnitOfPrice.unitOfPriceId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A032 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabAddress003100_AR2011A060_priceListId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabAddress003100_AR2011A060_priceListId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabAddress003100_AR2011A060_priceListId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanMF4091.bdkModuleId, beanMF4091.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (apmfPriceList.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  apmfPriceList.priceListId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A060 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabAddress003200_AR2011A045_arTermsId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabAddress003200_AR2011A045_arTermsId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabAddress003200_AR2011A045_arTermsId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAR2091.bdkModuleId, beanAR2091.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aparCustomerTerms.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aparCustomerTerms.customerTermsId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A045 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void TabAddressAncestorAdded( AncestorEvent evt ) { // AZJFRM4B.527
	globalize(); // AZJFRM4B.536
	repaint_screen(); // AZJFRM4B.572
} // AZJFRM4B.584
public void TabAddressAncestorRemoved( AncestorEvent evt ) { // AZJFRM4B.590
	globalize();// AZJFRM4B.596
	if ( ! isClosed ) repaint_screen(); } // AZJFRM4B.614
public void TabAddressEdit( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabAddressEdit" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabAddressAdd( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabAddressAdd" ); // AZJFRM4B.1095
AR2011.C001 = ""; // AZJFRM4B.1980
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabAddressInsert( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabAddressInsert" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabAddressDelete( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabAddressDelete" ); // AZJFRM4B.1095
	if ( JOptionPane.showConfirmDialog( this, "Delete aparCustomerBillto record?" ) == JOptionPane.YES_OPTION ) { // AZJFRM4B.3440
		Global.writeTrace( beanAR2011.bdkModuleId, beanAR2011.bdkTableId, new varArray<>( AR2011.C000,AR2011.C001 ), "Deleted "+AR2011.A001, "editAR2011MASTER" ); // AZJFRM4B.3460
		if ( AR2011.deleteData( AR2011.C000,AR2011.C001 ) ) // AZJFRM4B.3515
			Global.lineOut( "Deleted record", Level.FINE ); // AZJFRM4B.3545
	} // AZJFRM4B.3560
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void buttonLUTabDetails001100_AR2011A055_customerLevelId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabDetails001100_AR2011A055_customerLevelId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabDetails001100_AR2011A055_customerLevelId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAR2085.bdkModuleId, beanAR2085.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aparCustomerLevel.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aparCustomerLevel.customerLevelId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A055 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabDetails001200_AR2011A054_customerGroupId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabDetails001200_AR2011A054_customerGroupId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabDetails001200_AR2011A054_customerGroupId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAR2088.bdkModuleId, beanAR2088.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aparCustomerGroup.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aparCustomerGroup.customerGroupId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A054 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabDetails001300_AR2011A056_customerClassId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabDetails001300_AR2011A056_customerClassId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabDetails001300_AR2011A056_customerClassId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAR2093.bdkModuleId, beanAR2093.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aparCustomerClass.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aparCustomerClass.customerClassId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A056 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabDetails001400_AR2011A061_salesTerritoryId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabDetails001400_AR2011A061_salesTerritoryId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabDetails001400_AR2011A061_salesTerritoryId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAR2096.bdkModuleId, beanAR2096.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aparSalesTerritory.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aparSalesTerritory.salesTerritoryId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A061 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabDetails001500_AR2011A062_salesTax( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabDetails001500_AR2011A062_salesTax.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabDetails001500_AR2011A062_salesTax.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanMF4093.bdkModuleId, beanMF4093.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (apmfProductCode.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  apmfProductCode.productCodeId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A062 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void TabDetailsAncestorAdded( AncestorEvent evt ) { // AZJFRM4B.527
	globalize(); // AZJFRM4B.536
	repaint_screen(); // AZJFRM4B.572
} // AZJFRM4B.584
public void TabDetailsAncestorRemoved( AncestorEvent evt ) { // AZJFRM4B.590
	globalize();// AZJFRM4B.596
	if ( ! isClosed ) repaint_screen(); } // AZJFRM4B.614
public void TabDetailsEdit( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabDetailsEdit" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabDetailsAdd( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabDetailsAdd" ); // AZJFRM4B.1095
AR2011.C001 = ""; // AZJFRM4B.1980
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabDetailsInsert( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabDetailsInsert" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabDetailsDelete( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabDetailsDelete" ); // AZJFRM4B.1095
	if ( JOptionPane.showConfirmDialog( this, "Delete aparCustomerBillto record?" ) == JOptionPane.YES_OPTION ) { // AZJFRM4B.3440
		Global.writeTrace( beanAR2011.bdkModuleId, beanAR2011.bdkTableId, new varArray<>( AR2011.C000,AR2011.C001 ), "Deleted "+AR2011.A001, "editAR2011MASTER" ); // AZJFRM4B.3460
		if ( AR2011.deleteData( AR2011.C000,AR2011.C001 ) ) // AZJFRM4B.3515
			Global.lineOut( "Deleted record", Level.FINE ); // AZJFRM4B.3545
	} // AZJFRM4B.3560
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabBillingAncestorAdded( AncestorEvent evt ) { // AZJFRM4B.527
	globalize(); // AZJFRM4B.536
	repaint_screen(); // AZJFRM4B.572
} // AZJFRM4B.584
public void TabBillingAncestorRemoved( AncestorEvent evt ) { // AZJFRM4B.590
	globalize();// AZJFRM4B.596
	if ( ! isClosed ) repaint_screen(); } // AZJFRM4B.614
public void TabBillingEdit( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabBillingEdit" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabBillingAdd( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabBillingAdd" ); // AZJFRM4B.1095
AR2011.C001 = ""; // AZJFRM4B.1980
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabBillingInsert( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabBillingInsert" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabBillingDelete( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabBillingDelete" ); // AZJFRM4B.1095
	if ( JOptionPane.showConfirmDialog( this, "Delete aparCustomerBillto record?" ) == JOptionPane.YES_OPTION ) { // AZJFRM4B.3440
		Global.writeTrace( beanAR2011.bdkModuleId, beanAR2011.bdkTableId, new varArray<>( AR2011.C000,AR2011.C001 ), "Deleted "+AR2011.A001, "editAR2011MASTER" ); // AZJFRM4B.3460
		if ( AR2011.deleteData( AR2011.C000,AR2011.C001 ) ) // AZJFRM4B.3515
			Global.lineOut( "Deleted record", Level.FINE ); // AZJFRM4B.3545
	} // AZJFRM4B.3560
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void buttonLUTabCredit001000_AR2011A045_arTermsId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabCredit001000_AR2011A045_arTermsId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabCredit001000_AR2011A045_arTermsId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAR2091.bdkModuleId, beanAR2091.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aparCustomerTerms.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aparCustomerTerms.customerTermsId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A045 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabCredit001100_AR2011A046_creditLimitId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabCredit001100_AR2011A046_creditLimitId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabCredit001100_AR2011A046_creditLimitId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAR2086.bdkModuleId, beanAR2086.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aparCreditLimit.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aparCreditLimit.creditLimitId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A046 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabCredit001300_AR2011A090_creditStatus( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabCredit001300_AR2011A090_creditStatus.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabCredit001300_AR2011A090_creditStatus.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAA9096.bdkModuleId, beanAA9096.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (apaaGenericStatus.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  apaaGenericStatus.genericStatusId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A090 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void buttonLUTabCredit003600_AR2011A018_currencyId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabCredit003600_AR2011A018_currencyId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabCredit003600_AR2011A018_currencyId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAA9015.bdkModuleId, beanAA9015.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (apaaCurrency.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  apaaCurrency.currencyId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A018 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void TabCreditAncestorAdded( AncestorEvent evt ) { // AZJFRM4B.527
	globalize(); // AZJFRM4B.536
	repaint_screen(); // AZJFRM4B.572
} // AZJFRM4B.584
public void TabCreditAncestorRemoved( AncestorEvent evt ) { // AZJFRM4B.590
	globalize();// AZJFRM4B.596
	if ( ! isClosed ) repaint_screen(); } // AZJFRM4B.614
public void TabCreditEdit( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabCreditEdit" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabCreditAdd( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabCreditAdd" ); // AZJFRM4B.1095
AR2011.C001 = ""; // AZJFRM4B.1980
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabCreditInsert( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabCreditInsert" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabCreditDelete( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabCreditDelete" ); // AZJFRM4B.1095
	if ( JOptionPane.showConfirmDialog( this, "Delete aparCustomerBillto record?" ) == JOptionPane.YES_OPTION ) { // AZJFRM4B.3440
		Global.writeTrace( beanAR2011.bdkModuleId, beanAR2011.bdkTableId, new varArray<>( AR2011.C000,AR2011.C001 ), "Deleted "+AR2011.A001, "editAR2011MASTER" ); // AZJFRM4B.3460
		if ( AR2011.deleteData( AR2011.C000,AR2011.C001 ) ) // AZJFRM4B.3515
			Global.lineOut( "Deleted record", Level.FINE ); // AZJFRM4B.3545
	} // AZJFRM4B.3560
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabQualityAncestorAdded( AncestorEvent evt ) { // AZJFRM4B.527
	globalize(); // AZJFRM4B.536
	repaint_screen(); // AZJFRM4B.572
} // AZJFRM4B.584
public void TabQualityAncestorRemoved( AncestorEvent evt ) { // AZJFRM4B.590
	globalize();// AZJFRM4B.596
	if ( ! isClosed ) repaint_screen(); } // AZJFRM4B.614
public void TabQualityEdit( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabQualityEdit" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabQualityAdd( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabQualityAdd" ); // AZJFRM4B.1095
AR2011.C001 = ""; // AZJFRM4B.1980
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabQualityInsert( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabQualityInsert" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabQualityDelete( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabQualityDelete" ); // AZJFRM4B.1095
	if ( JOptionPane.showConfirmDialog( this, "Delete aparCustomerBillto record?" ) == JOptionPane.YES_OPTION ) { // AZJFRM4B.3440
		Global.writeTrace( beanAR2011.bdkModuleId, beanAR2011.bdkTableId, new varArray<>( AR2011.C000,AR2011.C001 ), "Deleted "+AR2011.A001, "editAR2011MASTER" ); // AZJFRM4B.3460
		if ( AR2011.deleteData( AR2011.C000,AR2011.C001 ) ) // AZJFRM4B.3515
			Global.lineOut( "Deleted record", Level.FINE ); // AZJFRM4B.3545
	} // AZJFRM4B.3560
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabCustQualityAncestorAdded( AncestorEvent evt ) { // AZJFRM4B.527
	globalize(); // AZJFRM4B.536
	repaint_screen(); // AZJFRM4B.572
} // AZJFRM4B.584
public void TabCustQualityAncestorRemoved( AncestorEvent evt ) { // AZJFRM4B.590
	globalize();// AZJFRM4B.596
	if ( ! isClosed ) repaint_screen(); } // AZJFRM4B.614
public void TabCustQualityEdit( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabCustQualityEdit" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabCustQualityAdd( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabCustQualityAdd" ); // AZJFRM4B.1095
AR2011.C001 = ""; // AZJFRM4B.1980
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabCustQualityInsert( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabCustQualityInsert" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabCustQualityDelete( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabCustQualityDelete" ); // AZJFRM4B.1095
	if ( JOptionPane.showConfirmDialog( this, "Delete aparCustomerBillto record?" ) == JOptionPane.YES_OPTION ) { // AZJFRM4B.3440
		Global.writeTrace( beanAR2011.bdkModuleId, beanAR2011.bdkTableId, new varArray<>( AR2011.C000,AR2011.C001 ), "Deleted "+AR2011.A001, "editAR2011MASTER" ); // AZJFRM4B.3460
		if ( AR2011.deleteData( AR2011.C000,AR2011.C001 ) ) // AZJFRM4B.3515
			Global.lineOut( "Deleted record", Level.FINE ); // AZJFRM4B.3545
	} // AZJFRM4B.3560
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void buttonLUTabChargeLimit001000_AR2411C001_customerBilltoId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabChargeLimit001000_AR2411C001_customerBilltoId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabChargeLimit001000_AR2411C001_customerBilltoId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanAR2011.bdkModuleId, beanAR2011.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (aparCustomerBillto.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  aparCustomerBillto.customerId, aparCustomerBillto.customerBilltoId" ), // AZJFRM4B.3865
		"aparCustomerBillto.customerId = '" + // AZJFRM4B.3895
		AR2411.C000 + "' AND " + // AZJFRM4B.3905
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2411.C001 = dataLookup.getReturnValue(); // AZJFRM4B.3980
		AR2011.readData( AR2411.C000, AR2411.C001, ! javaEditFrame.N006 ); // AZJFRM4B.4055
		initAction(); // AZJFRM4B.4070
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void TabChargeLimitAncestorAdded( AncestorEvent evt ) { // AZJFRM4B.527
	globalize(); // AZJFRM4B.536
	repaint_screen(); // AZJFRM4B.572
} // AZJFRM4B.584
public void TabChargeLimitAncestorRemoved( AncestorEvent evt ) { // AZJFRM4B.590
	globalize();// AZJFRM4B.596
	if ( ! isClosed ) repaint_screen(); } // AZJFRM4B.614
public void TabChargeLimitEdit( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabChargeLimitEdit" ); // AZJFRM4B.1095
	editAR2411MASTER editObject = new editAR2411MASTER( AR2411.C000, AR2411.C001, AR2411.C002 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabChargeLimitAdd( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabChargeLimitAdd" ); // AZJFRM4B.1095
	String key0 = AR2411.C000; // AZJFRM4B.1565
	String key1 = AR2411.C001; // AZJFRM4B.1565
	String key2 = AR2411.C002; // AZJFRM4B.1565
	beanAR2411 tmpAR2411 = new beanAR2411(); // AZJFRM4B.1590
	tmpAR2411.readData( AR2411.C000, AR2411.C001, AR2411.C002, true ); // AZJFRM4B.1620
	AR2411.next(); // AZJFRM4B.1635
	if ( ! tmpAR2411.activeData // AZJFRM4B.1650
			&& ! tmpAR2411.read( Global.getSqlName( "AR2411", "C000")+" = '"+key0+"' AND "+Global.getSqlName( "AR2411", "C001")+" = '"+key1+"' AND "+" 1=1 ORDER BY "+ Global.getSqlName( "AR2411", "C002")+" DESC" ) ) { // AZJFRM4B.1690
		tmpAR2411.C000 = key0; // AZJFRM4B.1705
		tmpAR2411.C001 = key1; // AZJFRM4B.1705
		tmpAR2411.C002 = String.format( "%04d", 0 ); // AZJFRM4B.1720
	 } // AZJFRM4B.1735
	if ( Integer.parseInt( tmpAR2411.C002)==0 || AR2411.C002.equals( tmpAR2411.C002) || AR2411.C002.isEmpty()  || ! AR2411.C000.equals( tmpAR2411.C000 )  || ! AR2411.C001.equals( tmpAR2411.C001 )  ) // AZJFRM4B.1770
		AR2411.C002 = String.format( "%04d", (int)Math.pow( 10, 1 ) *2 + Integer.parseInt( tmpAR2411.C002 ) ); // AZJFRM4B.1790
	String tmpKey = String.format( "%04d", (int)( ( Integer.parseInt( tmpAR2411.C002 ) + Integer.parseInt( AR2411.C002 ) ) /2 ) ); // AZJFRM4B.1810
	AR2411.readData( key0, key1, tmpKey, true ); // AZJFRM4B.1850
	AR2411.C000 = key0; // AZJFRM4B.1870
	AR2411.C001 = key1; // AZJFRM4B.1870
	AR2411.C002 = key2; // AZJFRM4B.1870
	AR2411.C002 = tmpKey; // AZJFRM4B.1890
	AR2411.writeData(); // AZJFRM4B.1910
	Global.writeTrace( "AR", "2411", new varArray<>(AR2411.C000,AR2411.C001,AR2411.C002), "Added by screen", "editAR2011MASTER" ); // AZJFRM4B.1925
	SCREEN_CODE.showFrame( beanAR2411.bdkModuleId, beanAR2411.bdkTableId, "MASTER", new varArray<>( AR2411.C000,AR2411.C001,AR2411.C002 ) ); // AZJFRM4B.1950
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabChargeLimitInsert( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabChargeLimitInsert" ); // AZJFRM4B.1095
	beanAR2411 tmpAR2411 = new beanAR2411(); // AZJFRM4B.2045
	tmpAR2411.readData( AR2411.C000, AR2411.C001, AR2411.C002, false ); // AZJFRM4B.2075
	AR2411.previous(); // AZJFRM4B.2090
	String tmpKey = String.format( "%04d", (int)( ( Integer.parseInt( tmpAR2411.C002 ) + Integer.parseInt( AR2411.C002 ) ) /2 ) ); // AZJFRM4B.2105
	if ( tmpAR2411.C002.equals( AR2411.C002 )  || ! AR2411.C000.equals( tmpAR2411.C000 )  || ! AR2411.C001.equals( tmpAR2411.C001 ) ) // AZJFRM4B.2140
		tmpKey = String.format( "%0" + tmpAR2411.C002.length() + "d", Math.max( Integer.parseInt( tmpAR2411.C002 ) - (int)Math.pow( 10, Math.max( 1, tmpAR2411.C002.length() -2 ) ), 1 ) ); // AZJFRM4B.2155
	AR2411.readData( tmpAR2411.C000, tmpAR2411.C001, tmpKey, true ); // AZJFRM4B.2190
	AR2411.C000 = tmpAR2411.C000; // AZJFRM4B.2210
	AR2411.C001 = tmpAR2411.C001; // AZJFRM4B.2210
	AR2411.C002 = tmpAR2411.C002; // AZJFRM4B.2210
	AR2411.C002 = tmpKey; // AZJFRM4B.2230
	AR2411.writeData(); // AZJFRM4B.2245
	Global.writeTrace( "AR", "2411", new varArray<>( AR2411.C000,AR2411.C001,AR2411.C002 ), "Added by screen", "editAR2011MASTER" ); // AZJFRM4B.2260
	SCREEN_CODE.showFrame( beanAR2411.bdkModuleId, beanAR2411.bdkTableId, "MASTER", new varArray<>( AR2411.C000,AR2411.C001,AR2411.C002 ) ); // AZJFRM4B.2285
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabChargeLimitDelete( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabChargeLimitDelete" ); // AZJFRM4B.1095
	scrollTabChargeLimit001200.setSelectedKey(); // AZJFRM4B.3370
	if ( ! scrollTabChargeLimit001200.validSelection || ! AR2411.C000.equals( scrollTabChargeLimit001200.selectedKey.get( 0 ).toString() ) || ! AR2411.C001.equals( scrollTabChargeLimit001200.selectedKey.get( 1 ).toString() ) || ! AR2411.C002.equals( scrollTabChargeLimit001200.selectedKey.get( 2 ).toString() ) ) return; // AZJFRM4B.3415
	if ( JOptionPane.showConfirmDialog( this, "Delete aparBilltoChargeLimit record?" ) == JOptionPane.YES_OPTION ) { // AZJFRM4B.3440
		Global.writeTrace( beanAR2411.bdkModuleId, beanAR2411.bdkTableId, new varArray<>( AR2411.C000,AR2411.C001,AR2411.C002 ), "Deleted "+AR2411.A001, "editAR2011MASTER" ); // AZJFRM4B.3460
		if ( AR2411.deleteData( AR2411.C000,AR2411.C001,AR2411.C002 ) ) // AZJFRM4B.3515
			Global.lineOut( "Deleted record", Level.FINE ); // AZJFRM4B.3545
	} // AZJFRM4B.3560
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void buttonLUTabPriceIncrease001000_AR2011A060_priceListId( ActionEvent evt ) { // AZJFRM4B.1065
	globalize(); // AZJFRM4B.3700
	dataLookup = new lookupAll( Global.mainWindow, true /*modal*/, // AZJFRM4B.3760
		textFieldTabPriceIncrease001000_AR2011A060_priceListId.getLocationOnScreen().x, // AZJFRM4B.3775
		textFieldTabPriceIncrease001000_AR2011A060_priceListId.getLocationOnScreen().y +20, // AZJFRM4B.3785
		beanMF4091.bdkModuleId, beanMF4091.bdkTableId, // AZJFRM4B.3800
		"MASTER", new BeanIndex( "", // AZJFRM4B.3835
			"1=1   AND (apmfPriceList.isHidden =0)", // AZJFRM4B.3850
			" ORDER BY  apmfPriceList.priceListId" ), // AZJFRM4B.3865
		"" ); // AZJFRM4B.3935
	dataLookup.setVisible( true ); // AZJFRM4B.3950
	try { if ( dataLookup.validSelection ) { // AZJFRM4B.3965
		AR2011.A060 = dataLookup.getReturnValue(); // AZJFRM4B.3980
	} } catch ( NullPointerException npe ) { /* person canceled */ } // AZJFRM4B.4095
	dataLookup.dispose(); // AZJFRM4B.4110
	repaint_screen(); // AZJFRM4B.1240
}// AZJFRM4B.1275
public void TabPriceIncreaseAncestorAdded( AncestorEvent evt ) { // AZJFRM4B.527
	globalize(); // AZJFRM4B.536
	repaint_screen(); // AZJFRM4B.572
} // AZJFRM4B.584
public void TabPriceIncreaseAncestorRemoved( AncestorEvent evt ) { // AZJFRM4B.590
	globalize();// AZJFRM4B.596
	if ( ! isClosed ) repaint_screen(); } // AZJFRM4B.614
public void TabPriceIncreaseEdit( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabPriceIncreaseEdit" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabPriceIncreaseAdd( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabPriceIncreaseAdd" ); // AZJFRM4B.1095
AR2011.C001 = ""; // AZJFRM4B.1980
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabPriceIncreaseInsert( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabPriceIncreaseInsert" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabPriceIncreaseDelete( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabPriceIncreaseDelete" ); // AZJFRM4B.1095
	if ( JOptionPane.showConfirmDialog( this, "Delete aparCustomerBillto record?" ) == JOptionPane.YES_OPTION ) { // AZJFRM4B.3440
		Global.writeTrace( beanAR2011.bdkModuleId, beanAR2011.bdkTableId, new varArray<>( AR2011.C000,AR2011.C001 ), "Deleted "+AR2011.A001, "editAR2011MASTER" ); // AZJFRM4B.3460
		if ( AR2011.deleteData( AR2011.C000,AR2011.C001 ) ) // AZJFRM4B.3515
			Global.lineOut( "Deleted record", Level.FINE ); // AZJFRM4B.3545
	} // AZJFRM4B.3560
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabSurChargesAncestorAdded( AncestorEvent evt ) { // AZJFRM4B.527
	globalize(); // AZJFRM4B.536
	new rise.handcode.PRICING().SURCHARGEINIT( AR2011 ); // AZJCALLS.3050
	repaint_screen(); // AZJFRM4B.572
} // AZJFRM4B.584
public void TabSurChargesAncestorRemoved( AncestorEvent evt ) { // AZJFRM4B.590
	globalize();// AZJFRM4B.596
	if ( ! isClosed ) repaint_screen(); } // AZJFRM4B.614
public void TabSurChargesEdit( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabSurChargesEdit" ); // AZJFRM4B.1095
	editAR2311MASTER editObject = new editAR2311MASTER( AR2311.C000, AR2311.C001, AR2311.C002 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabSurChargesAdd( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabSurChargesAdd" ); // AZJFRM4B.1095
	String key0 = AR2311.C000; // AZJFRM4B.1565
	String key1 = AR2311.C001; // AZJFRM4B.1565
	String key2 = AR2311.C002; // AZJFRM4B.1565
	beanAR2311 tmpAR2311 = new beanAR2311(); // AZJFRM4B.1590
	tmpAR2311.readData( AR2311.C000, AR2311.C001, AR2311.C002, true ); // AZJFRM4B.1620
	AR2311.next(); // AZJFRM4B.1635
	if ( ! tmpAR2311.activeData // AZJFRM4B.1650
			&& ! tmpAR2311.read( Global.getSqlName( "AR2311", "C000")+" = '"+key0+"' AND "+Global.getSqlName( "AR2311", "C001")+" = '"+key1+"' AND "+" 1=1 ORDER BY "+ Global.getSqlName( "AR2311", "C002")+" DESC" ) ) { // AZJFRM4B.1690
		tmpAR2311.C000 = key0; // AZJFRM4B.1705
		tmpAR2311.C001 = key1; // AZJFRM4B.1705
		tmpAR2311.C002 = String.format( "%06d", 0 ); // AZJFRM4B.1720
	 } // AZJFRM4B.1735
	if ( Integer.parseInt( tmpAR2311.C002)==0 || AR2311.C002.equals( tmpAR2311.C002) || AR2311.C002.isEmpty()  || ! AR2311.C000.equals( tmpAR2311.C000 )  || ! AR2311.C001.equals( tmpAR2311.C001 )  ) // AZJFRM4B.1770
		AR2311.C002 = String.format( "%06d", (int)Math.pow( 10, 3 ) *2 + Integer.parseInt( tmpAR2311.C002 ) ); // AZJFRM4B.1790
	String tmpKey = String.format( "%06d", (int)( ( Integer.parseInt( tmpAR2311.C002 ) + Integer.parseInt( AR2311.C002 ) ) /2 ) ); // AZJFRM4B.1810
	AR2311.readData( key0, key1, tmpKey, true ); // AZJFRM4B.1850
	AR2311.C000 = key0; // AZJFRM4B.1870
	AR2311.C001 = key1; // AZJFRM4B.1870
	AR2311.C002 = key2; // AZJFRM4B.1870
	AR2311.C002 = tmpKey; // AZJFRM4B.1890
	AR2311.writeData(); // AZJFRM4B.1910
	Global.writeTrace( "AR", "2311", new varArray<>(AR2311.C000,AR2311.C001,AR2311.C002), "Added by screen", "editAR2011MASTER" ); // AZJFRM4B.1925
	SCREEN_CODE.showFrame( beanAR2311.bdkModuleId, beanAR2311.bdkTableId, "MASTER", new varArray<>( AR2311.C000,AR2311.C001,AR2311.C002 ) ); // AZJFRM4B.1950
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabSurChargesInsert( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabSurChargesInsert" ); // AZJFRM4B.1095
	beanAR2311 tmpAR2311 = new beanAR2311(); // AZJFRM4B.2045
	tmpAR2311.readData( AR2311.C000, AR2311.C001, AR2311.C002, false ); // AZJFRM4B.2075
	AR2311.previous(); // AZJFRM4B.2090
	String tmpKey = String.format( "%06d", (int)( ( Integer.parseInt( tmpAR2311.C002 ) + Integer.parseInt( AR2311.C002 ) ) /2 ) ); // AZJFRM4B.2105
	if ( tmpAR2311.C002.equals( AR2311.C002 )  || ! AR2311.C000.equals( tmpAR2311.C000 )  || ! AR2311.C001.equals( tmpAR2311.C001 ) ) // AZJFRM4B.2140
		tmpKey = String.format( "%0" + tmpAR2311.C002.length() + "d", Math.max( Integer.parseInt( tmpAR2311.C002 ) - (int)Math.pow( 10, Math.max( 1, tmpAR2311.C002.length() -2 ) ), 1 ) ); // AZJFRM4B.2155
	AR2311.readData( tmpAR2311.C000, tmpAR2311.C001, tmpKey, true ); // AZJFRM4B.2190
	AR2311.C000 = tmpAR2311.C000; // AZJFRM4B.2210
	AR2311.C001 = tmpAR2311.C001; // AZJFRM4B.2210
	AR2311.C002 = tmpAR2311.C002; // AZJFRM4B.2210
	AR2311.C002 = tmpKey; // AZJFRM4B.2230
	AR2311.writeData(); // AZJFRM4B.2245
	Global.writeTrace( "AR", "2311", new varArray<>( AR2311.C000,AR2311.C001,AR2311.C002 ), "Added by screen", "editAR2011MASTER" ); // AZJFRM4B.2260
	SCREEN_CODE.showFrame( beanAR2311.bdkModuleId, beanAR2311.bdkTableId, "MASTER", new varArray<>( AR2311.C000,AR2311.C001,AR2311.C002 ) ); // AZJFRM4B.2285
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabSurChargesDelete( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabSurChargesDelete" ); // AZJFRM4B.1095
	scrollTabSurCharges001000.setSelectedKey(); // AZJFRM4B.3370
	if ( ! scrollTabSurCharges001000.validSelection || ! AR2311.C000.equals( scrollTabSurCharges001000.selectedKey.get( 0 ).toString() ) || ! AR2311.C001.equals( scrollTabSurCharges001000.selectedKey.get( 1 ).toString() ) || ! AR2311.C002.equals( scrollTabSurCharges001000.selectedKey.get( 2 ).toString() ) ) return; // AZJFRM4B.3415
	if ( JOptionPane.showConfirmDialog( this, "Delete aparSurcharge record?" ) == JOptionPane.YES_OPTION ) { // AZJFRM4B.3440
		Global.writeTrace( beanAR2311.bdkModuleId, beanAR2311.bdkTableId, new varArray<>( AR2311.C000,AR2311.C001,AR2311.C002 ), "Deleted "+AR2311.A001, "editAR2011MASTER" ); // AZJFRM4B.3460
		if ( AR2311.deleteData( AR2311.C000,AR2311.C001,AR2311.C002 ) ) // AZJFRM4B.3515
			Global.lineOut( "Deleted record", Level.FINE ); // AZJFRM4B.3545
	} // AZJFRM4B.3560
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabCommentAncestorAdded( AncestorEvent evt ) { // AZJFRM4B.527
	globalize(); // AZJFRM4B.536
	repaint_screen(); // AZJFRM4B.572
} // AZJFRM4B.584
public void TabCommentAncestorRemoved( AncestorEvent evt ) { // AZJFRM4B.590
	globalize();// AZJFRM4B.596
	if ( ! isClosed ) repaint_screen(); } // AZJFRM4B.614
public void TabCommentEdit( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabCommentEdit" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabCommentAdd( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabCommentAdd" ); // AZJFRM4B.1095
AR2011.C001 = ""; // AZJFRM4B.1980
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabCommentInsert( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabCommentInsert" ); // AZJFRM4B.1095
	editAR2011MASTER editObject = new editAR2011MASTER( AR2011.C000, AR2011.C001 ); // AZJFRM4B.2620
	SCREEN_CODE.addScreenToMainFrame( editObject ); // AZJFRM4B.2635
	editObject.repaint_screen(); // AZJFRM4B.2645
	editObject.setLocation( getLocation() ); // AZJFRM4B.2655
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
public void TabCommentDelete( ActionEvent evt ) { // AZJFRM4B.1065
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Pressed frame button TabCommentDelete" ); // AZJFRM4B.1095
	if ( JOptionPane.showConfirmDialog( this, "Delete aparCustomerBillto record?" ) == JOptionPane.YES_OPTION ) { // AZJFRM4B.3440
		Global.writeTrace( beanAR2011.bdkModuleId, beanAR2011.bdkTableId, new varArray<>( AR2011.C000,AR2011.C001 ), "Deleted "+AR2011.A001, "editAR2011MASTER" ); // AZJFRM4B.3460
		if ( AR2011.deleteData( AR2011.C000,AR2011.C001 ) ) // AZJFRM4B.3515
			Global.lineOut( "Deleted record", Level.FINE ); // AZJFRM4B.3545
	} // AZJFRM4B.3560
	repaint_screen(); // AZJFRM4B.1240
	if ( Global.levelIsOkayFor( Level.FINEST ) ) Global.writeToEntireSessionLog( "Frame Button Finished" ); // AZJFRM4B.1260
}// AZJFRM4B.1275
// AZJFRM4C Data Object Method Getters // AZJFRM4C.150
private void textFieldDataHeader001000_AR2011C000_customerIdFocusLost( FocusEvent evt ) { // AZJFRM4C.7330
	if ( ! textFieldDataHeader001000_AR2011C000_customerId.getText().equals( AR2011.C000 ) && textFieldDataHeader001000_AR2011C000_customerId.isEnabled() ) { // AZJFRM4C.7350
		AR2011.C000 = textFieldDataHeader001000_AR2011C000_customerId.getText().toUpperCase(); // AZJFRM4C.7385
		String tmpID0 = AR2011.C000; String tmpID1 = AR2011.C001; AR2011.padData(); // AZJFRM4C.7420
		AR2011.C000 = tmpID0; AR2011.C001 = tmpID1; } // AZJFRM4C.7600
	focusChecker.setLast( 99001 ); // AZJFRM4C.7630
	repaint_screen(); // AZJFRM4C.7645
} // AZJFRM4C.7660
private void textFieldDataHeader001100_AR2011C001_customerBilltoIdFocusLost( FocusEvent evt ) { // AZJFRM4C.7330
	if ( ! textFieldDataHeader001100_AR2011C001_customerBilltoId.getText().equals( AR2011.C001 ) && textFieldDataHeader001100_AR2011C001_customerBilltoId.isEnabled() ) { // AZJFRM4C.7350
		AR2011.C001 = textFieldDataHeader001100_AR2011C001_customerBilltoId.getText().toUpperCase(); String tmpID0 = AR2011.C000; String tmpID1 = AR2011.C001; // AZJFRM4C.7505
		try { AR2011.readData( tmpID0,tmpID1, ! javaEditFrame.N006 ); } catch ( Exception e ) { AR2011.padData(); } // AZJFRM4C.7540
		AR2011.C000 = tmpID0; AR2011.C001 = tmpID1; initAction(); } // AZJFRM4C.7600
	focusChecker.setLast( 99002 ); // AZJFRM4C.7630
	repaint_screen(); // AZJFRM4C.7645
} // AZJFRM4C.7660
private void textFieldDataHeader001200_AR2011A001_customerBilltoDescFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldDataHeader001200_AR2011A001_customerBilltoDesc.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A001.equals( inputText ) && textFieldDataHeader001200_AR2011A001_customerBilltoDesc.isEnabled(); // AZJFRM4C.2665
	AR2011.A001 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99003 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldDataHeader001300_AR2011A002_nicknameFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldDataHeader001300_AR2011A002_nickname.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A002.equals( inputText ) && textFieldDataHeader001300_AR2011A002_nickname.isEnabled(); // AZJFRM4C.2665
	AR2011.A002 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99004 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldDataHeader001400_AR2010A032_customerTypeIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldDataHeader001400_AR2010A032_customerTypeId.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "aparCustomerType" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "customerTypeId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldDataHeader001400_AR2010A032_customerTypeId.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2010.A032.equals( inputText ) && textFieldDataHeader001400_AR2010A032_customerTypeId.isEnabled(); // AZJFRM4C.2665
	AR2010.A032 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99005 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldDataHeader001500_AR2011A044_defaultLocationFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldDataHeader001500_AR2011A044_defaultLocation.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "apaaLocationCode" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "locationCodeId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldDataHeader001500_AR2011A044_defaultLocation.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A044.equals( inputText ) && textFieldDataHeader001500_AR2011A044_defaultLocation.isEnabled(); // AZJFRM4C.2665
	AR2011.A044 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99006 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void checkBoxDataHeader001600_AR2011N126_isSurchargeSetFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N126 = checkBoxDataHeader001600_AR2011N126_isSurchargeSet.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99007 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void textFieldDataHeader001700_AR2011A014_companyPhone1FocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldDataHeader001700_AR2011A014_companyPhone1.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A014.equals( inputText ) && textFieldDataHeader001700_AR2011A014_companyPhone1.isEnabled(); // AZJFRM4C.2665
	AR2011.A014 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99008 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldDataHeader001800_AR2011A016_companyFaxFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldDataHeader001800_AR2011A016_companyFax.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A016.equals( inputText ) && textFieldDataHeader001800_AR2011A016_companyFax.isEnabled(); // AZJFRM4C.2665
	AR2011.A016 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99009 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldDataHeader001900_AR2011A023_contactNameFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldDataHeader001900_AR2011A023_contactName.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A023.equals( inputText ) && textFieldDataHeader001900_AR2011A023_contactName.isEnabled(); // AZJFRM4C.2665
	AR2011.A023 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99010 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void comboBoxTabAddress001000_AR2011A008_countryIdFocusLost( FocusEvent evt ) { // AZJFRM4C.7020
	AR2011.A008 = comboBoxTabAddress001000_AR2011A008_countryId.getSelectedItem().toString(); // AZJFRM4C.7030
	comboBoxTabAddress001000_AR2011A008_countryIdfocusOn = false; // AZJFRM4C.7045
	if ( true ) { focusChecker.setLast( 99011 ); // AZJFRM4C.7075
	repaint_screen(); } // AZJFRM4C.7090
} // AZJFRM4C.7110
private void comboBoxTabAddress001000_AR2011A008_countryIdFocusGained( FocusEvent evt ) { // AZJFRM4C.7135
	comboBoxTabAddress001000_AR2011A008_countryId.setPopupVisible( true ); // AZJFRM4C.7150
	comboBoxTabAddress001000_AR2011A008_countryIdfocusOn = true;// AZJFRM4C.7165
} // AZJFRM4C.7190
private void textFieldTabAddress001100_AR2011A003_addressLine1FocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress001100_AR2011A003_addressLine1.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A003.equals( inputText ) && textFieldTabAddress001100_AR2011A003_addressLine1.isEnabled(); // AZJFRM4C.2665
	AR2011.A003 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99012 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress001200_AR2011A004_addressLine2FocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress001200_AR2011A004_addressLine2.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A004.equals( inputText ) && textFieldTabAddress001200_AR2011A004_addressLine2.isEnabled(); // AZJFRM4C.2665
	AR2011.A004 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99013 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress001300_AR2011A005_addressLine3FocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress001300_AR2011A005_addressLine3.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A005.equals( inputText ) && textFieldTabAddress001300_AR2011A005_addressLine3.isEnabled(); // AZJFRM4C.2665
	AR2011.A005 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99014 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress001400_AR2011A007_cityFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress001400_AR2011A007_city.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A007.equals( inputText ) && textFieldTabAddress001400_AR2011A007_city.isEnabled(); // AZJFRM4C.2665
	AR2011.A007 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99015 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void comboBoxTabAddress001500_AR2011A009_countryStateIdFocusLost( FocusEvent evt ) { // AZJFRM4C.7020
	AR2011.A009 = comboBoxTabAddress001500_AR2011A009_countryStateId.getSelectedItem().toString(); // AZJFRM4C.7030
	comboBoxTabAddress001500_AR2011A009_countryStateIdfocusOn = false; // AZJFRM4C.7045
	if ( true ) { focusChecker.setLast( 99016 ); // AZJFRM4C.7075
	repaint_screen(); } // AZJFRM4C.7090
} // AZJFRM4C.7110
private void comboBoxTabAddress001500_AR2011A009_countryStateIdFocusGained( FocusEvent evt ) { // AZJFRM4C.7135
	comboBoxTabAddress001500_AR2011A009_countryStateId.setPopupVisible( true ); // AZJFRM4C.7150
	comboBoxTabAddress001500_AR2011A009_countryStateIdfocusOn = true;// AZJFRM4C.7165
} // AZJFRM4C.7190
private void textFieldTabAddress001600_AR2011A011_postalCodeFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress001600_AR2011A011_postalCode.getText().toUpperCase(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A011.equals( inputText ) && textFieldTabAddress001600_AR2011A011_postalCode.isEnabled(); // AZJFRM4C.2665
	AR2011.A011 = inputText; // AZJFRM4C.2680
	textFieldTabAddress001600_AR2011A011_postalCodeAfter( evt ); // AZJFRM4C.2695
	if ( repaintRequired ) { focusChecker.setLast( 99017 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress001600_AR2011A011_postalCodeAfter( FocusEvent evt ) { // AZJFRM4C.8020
	globalize(); // AZJFRM4C.8035
	rise.handcode.ArUtilities.combineAsCsz( AR2011.getCity(), AR2011.getCountryStateId(), AR2011.getPostalCode(), AR2011 ); // AZJCALLS.3050
} // AZJFRM4C.8065
private void textFieldTabAddress001700_AR2011A010_cityStateAndZipFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress001700_AR2011A010_cityStateAndZip.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A010.equals( inputText ) && textFieldTabAddress001700_AR2011A010_cityStateAndZip.isEnabled(); // AZJFRM4C.2665
	AR2011.A010 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99018 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress001800_AR2011A035_managerFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress001800_AR2011A035_manager.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "aphrPerson" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "personId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabAddress001800_AR2011A035_manager.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A035.equals( inputText ) && textFieldTabAddress001800_AR2011A035_manager.isEnabled(); // AZJFRM4C.2665
	AR2011.A035 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99019 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress001900_AR2011A020_attentionFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress001900_AR2011A020_attention.getText(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "aparCustomerContacts" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "customerId", AR2011.C000 ) // AZJFRM4C.2570
			.AND().equalQri( "customerContactsId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabAddress001900_AR2011A020_attention.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A020.equals( inputText ) && textFieldTabAddress001900_AR2011A020_attention.isEnabled(); // AZJFRM4C.2665
	AR2011.A020 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99020 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress002000_AR2011A021_contactFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress002000_AR2011A021_contact.getText(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "aparCustomerContacts" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "customerId", AR2011.C000 ) // AZJFRM4C.2570
			.AND().equalQri( "customerContactsId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabAddress002000_AR2011A021_contact.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A021.equals( inputText ) && textFieldTabAddress002000_AR2011A021_contact.isEnabled(); // AZJFRM4C.2665
	AR2011.A021 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99021 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress002100_AR2011A049_salesGroupFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress002100_AR2011A049_salesGroup.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "aphrSalesGroup" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "salesGroupId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabAddress002100_AR2011A049_salesGroup.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A049.equals( inputText ) && textFieldTabAddress002100_AR2011A049_salesGroup.isEnabled(); // AZJFRM4C.2665
	AR2011.A049 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99022 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void radioButtonTabAddress002200_AR2011N077_isActiveFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N077 = false; // AZJFRM4C.6060
	AR2011.N078 = false; // AZJFRM4C.6060
	AR2011.N079 = false; // AZJFRM4C.6060
	AR2011.N077 = radioButtonTabAddress002200_AR2011N077_isActive.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99023 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void radioButtonTabAddress002300_AR2011N078_isInActiveFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N077 = false; // AZJFRM4C.6060
	AR2011.N078 = false; // AZJFRM4C.6060
	AR2011.N079 = false; // AZJFRM4C.6060
	AR2011.N078 = radioButtonTabAddress002300_AR2011N078_isInActive.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99024 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void radioButtonTabAddress002400_AR2011N079_isVoidFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N077 = false; // AZJFRM4C.6060
	AR2011.N078 = false; // AZJFRM4C.6060
	AR2011.N079 = false; // AZJFRM4C.6060
	AR2011.N079 = radioButtonTabAddress002400_AR2011N079_isVoid.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99025 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void textFieldTabAddress002500_AR2011A028_invoiceEmailFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress002500_AR2011A028_invoiceEmail.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A028.equals( inputText ) && textFieldTabAddress002500_AR2011A028_invoiceEmail.isEnabled(); // AZJFRM4C.2665
	AR2011.A028 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99026 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress002600_AR2011A027_certificationEmailFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress002600_AR2011A027_certificationEmail.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A027.equals( inputText ) && textFieldTabAddress002600_AR2011A027_certificationEmail.isEnabled(); // AZJFRM4C.2665
	AR2011.A027 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99027 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress002700_AR2011A029_statementEmailFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress002700_AR2011A029_statementEmail.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A029.equals( inputText ) && textFieldTabAddress002700_AR2011A029_statementEmail.isEnabled(); // AZJFRM4C.2665
	AR2011.A029 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99028 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress002800_AR2011A048_packageTypeIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress002800_AR2011A048_packageTypeId.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "apmfPackageType" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "packageTypeId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabAddress002800_AR2011A048_packageTypeId.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A048.equals( inputText ) && textFieldTabAddress002800_AR2011A048_packageTypeId.isEnabled(); // AZJFRM4C.2665
	AR2011.A048 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99029 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress002900_AR2011A031_packagingTypeIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress002900_AR2011A031_packagingTypeId.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "apm3PackagingType" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "packagingTypeId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabAddress002900_AR2011A031_packagingTypeId.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A031.equals( inputText ) && textFieldTabAddress002900_AR2011A031_packagingTypeId.isEnabled(); // AZJFRM4C.2665
	AR2011.A031 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99030 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress003000_AR2011A032_unitOfPriceFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress003000_AR2011A032_unitOfPrice.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "apaaUnitOfPrice" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "unitOfPriceId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabAddress003000_AR2011A032_unitOfPrice.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A032.equals( inputText ) && textFieldTabAddress003000_AR2011A032_unitOfPrice.isEnabled(); // AZJFRM4C.2665
	AR2011.A032 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99031 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress003100_AR2011A060_priceListIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress003100_AR2011A060_priceListId.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "apmfPriceList" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "priceListId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabAddress003100_AR2011A060_priceListId.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A060.equals( inputText ) && textFieldTabAddress003100_AR2011A060_priceListId.isEnabled(); // AZJFRM4C.2665
	AR2011.A060 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99032 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabAddress003200_AR2011A045_arTermsIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabAddress003200_AR2011A045_arTermsId.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "aparCustomerTerms" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "customerTermsId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabAddress003200_AR2011A045_arTermsId.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A045.equals( inputText ) && textFieldTabAddress003200_AR2011A045_arTermsId.isEnabled(); // AZJFRM4C.2665
	AR2011.A045 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99033 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void dateChooserTabDetails001000_AR2011N000_customerSincePropertyChange( java.util.Date passedDate ) { // AZJFRM4C.4020
	if ( TabDetailsScroll.isShowing() ) { // AZJFRM4C.4035
		if ( passedDate == null ) AR2011.N000 = null; // AZJFRM4C.4050
		else if ( AR2011.N000 == null ) AR2011.N000 = new java.sql.Date( passedDate.getTime() ); // AZJFRM4C.4070
		else AR2011.N000.setTime( passedDate.getTime() ); // AZJFRM4C.4085
	} // AZJFRM4C.4100
} // AZJFRM4C.4315
private void textFieldTabDetails001100_AR2011A055_customerLevelIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabDetails001100_AR2011A055_customerLevelId.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "aparCustomerLevel" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "customerLevelId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabDetails001100_AR2011A055_customerLevelId.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A055.equals( inputText ) && textFieldTabDetails001100_AR2011A055_customerLevelId.isEnabled(); // AZJFRM4C.2665
	AR2011.A055 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99035 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabDetails001200_AR2011A054_customerGroupIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabDetails001200_AR2011A054_customerGroupId.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "aparCustomerGroup" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "customerGroupId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabDetails001200_AR2011A054_customerGroupId.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A054.equals( inputText ) && textFieldTabDetails001200_AR2011A054_customerGroupId.isEnabled(); // AZJFRM4C.2665
	AR2011.A054 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99036 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabDetails001300_AR2011A056_customerClassIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabDetails001300_AR2011A056_customerClassId.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "aparCustomerClass" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "customerClassId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabDetails001300_AR2011A056_customerClassId.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A056.equals( inputText ) && textFieldTabDetails001300_AR2011A056_customerClassId.isEnabled(); // AZJFRM4C.2665
	AR2011.A056 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99037 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabDetails001400_AR2011A061_salesTerritoryIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabDetails001400_AR2011A061_salesTerritoryId.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "aparSalesTerritory" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "salesTerritoryId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabDetails001400_AR2011A061_salesTerritoryId.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A061.equals( inputText ) && textFieldTabDetails001400_AR2011A061_salesTerritoryId.isEnabled(); // AZJFRM4C.2665
	AR2011.A061 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99038 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabDetails001500_AR2011A062_salesTaxFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabDetails001500_AR2011A062_salesTax.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "apmfProductCode" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "productCodeId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabDetails001500_AR2011A062_salesTax.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A062.equals( inputText ) && textFieldTabDetails001500_AR2011A062_salesTax.isEnabled(); // AZJFRM4C.2665
	AR2011.A062 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99039 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabDetails001600_AR2011A063_taxExemptIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabDetails001600_AR2011A063_taxExemptId.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A063.equals( inputText ) && textFieldTabDetails001600_AR2011A063_taxExemptId.isEnabled(); // AZJFRM4C.2665
	AR2011.A063 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99040 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowanceFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabDetails001700_AR2011N216_qtyDiscrepancyAllowance.getText(); // AZJFRM4C.3330
	try { AR2011.N216 = Double.parseDouble( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N216 = Double.parseDouble( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99041 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void textFieldTabDetails001800_AR2011N160_statementDaysFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabDetails001800_AR2011N160_statementDays.getText(); // AZJFRM4C.3330
	try { AR2011.N160 = Integer.parseInt( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N160 = Integer.parseInt( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99042 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void checkBoxTabDetails001900_AR2011N135_isPoRequiredFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N135 = checkBoxTabDetails001900_AR2011N135_isPoRequired.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99043 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void textFieldTabDetails002000_AR2011A058_blanketPoFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabDetails002000_AR2011A058_blanketPo.getText().toUpperCase(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A058.equals( inputText ) && textFieldTabDetails002000_AR2011A058_blanketPo.isEnabled(); // AZJFRM4C.2665
	AR2011.A058 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99044 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabDetails002100_AR2011N054_quotesGoodForDaysFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabDetails002100_AR2011N054_quotesGoodForDays.getText(); // AZJFRM4C.3330
	try { AR2011.N054 = Integer.parseInt( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N054 = Integer.parseInt( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99045 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void textFieldTabDetails002300_AR2011N110_quoteFollowUpDaysFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabDetails002300_AR2011N110_quoteFollowUpDays.getText(); // AZJFRM4C.3330
	try { AR2011.N110 = Integer.parseInt( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N110 = Integer.parseInt( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99046 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void textFieldTabDetails002500_AR2011N055_retentionYearsFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabDetails002500_AR2011N055_retentionYears.getText(); // AZJFRM4C.3330
	try { AR2011.N055 = Integer.parseInt( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N055 = Integer.parseInt( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99047 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePosFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N194 = checkBoxTabDetails002600_AR2011N194_isIgnoreDuplicatePos.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99048 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotalFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N114 = checkBoxTabDetails002800_AR2011N114_isQuoteShowsNonSurchargeSubtotal.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99049 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling001000_AR2011N177_isWasteTreatmentFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N177 = checkBoxTabBilling001000_AR2011N177_isWasteTreatment.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99050 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling001200_AR2011N176_isEnergyChargeFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N176 = checkBoxTabBilling001200_AR2011N176_isEnergyCharge.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99051 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling001300_AR2011N071_isPriceReviewFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N071 = checkBoxTabBilling001300_AR2011N071_isPriceReview.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99052 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling001400_AR2011N223_isOePriceCheckFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N223 = checkBoxTabBilling001400_AR2011N223_isOePriceCheck.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99053 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void textFieldTabBilling001500_AR2011N173_priceVarianceAllowanceFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabBilling001500_AR2011N173_priceVarianceAllowance.getText(); // AZJFRM4C.3330
	try { AR2011.N173 = Double.parseDouble( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N173 = Double.parseDouble( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99054 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefaultFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N106 = checkBoxTabBilling001600_AR2011N106_isIgnoreMinimumsByDefault.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99055 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void textFieldTabBilling001800_AR2011N105_customerInvoiceMinimumFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabBilling001800_AR2011N105_customerInvoiceMinimum.getText(); // AZJFRM4C.3330
	try { AR2011.N105 = Double.parseDouble( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N105 = Double.parseDouble( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99056 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void checkBoxTabBilling001900_AR2011N127_isNoPriceOkFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N127 = checkBoxTabBilling001900_AR2011N127_isNoPriceOk.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99057 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling002000_AR2011N191_isBillPartialShipmentsFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N191 = checkBoxTabBilling002000_AR2011N191_isBillPartialShipments.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99058 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling002100_AR2011N192_isBillMultipleCertsFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N192 = checkBoxTabBilling002100_AR2011N192_isBillMultipleCerts.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99059 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPSFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N057 = checkBoxTabBilling002200_AR2011N057_isPrintPriceOnPS.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99060 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling002300_AR2011N218_isEmailInvoicesFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N218 = checkBoxTabBilling002300_AR2011N218_isEmailInvoices.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99061 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmailFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N190 = checkBoxTabBilling002400_AR2011N190_isOneInvoicePerEmail.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99062 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoiceFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N112 = checkBoxTabBilling002500_AR2011N112_isPrintBarcodeOnInvoice.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99063 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmationFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N098 = checkBoxTabBilling002600_AR2011N098_isSendPriceConfirmation.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99064 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling002700_AR2011N118_isGroupedInvoiceFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N118 = checkBoxTabBilling002700_AR2011N118_isGroupedInvoice.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99065 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling002800_AR2011N120_isBatchInvoiceFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N120 = checkBoxTabBilling002800_AR2011N120_isBatchInvoice.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99066 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoiceFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N193 = checkBoxTabBilling002900_AR2011N193_isShowExpediteOnInvoice.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99067 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparatelyFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N097 = checkBoxTabBilling003000_AR2011N097_isWorkOrdersForPoPricedSeparately.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99068 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrderFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N108 = checkBoxTabBilling003100_AR2011N108_isOneInvoiceForAWorkOrder.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99069 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrderFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N109 = checkBoxTabBilling003200_AR2011N109_isOneInvoiceForAPurchaseOrder.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99070 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void textFieldTabCredit001000_AR2011A045_arTermsIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabCredit001000_AR2011A045_arTermsId.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "aparCustomerTerms" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "customerTermsId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabCredit001000_AR2011A045_arTermsId.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A045.equals( inputText ) && textFieldTabCredit001000_AR2011A045_arTermsId.isEnabled(); // AZJFRM4C.2665
	AR2011.A045 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99071 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabCredit001100_AR2011A046_creditLimitIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabCredit001100_AR2011A046_creditLimitId.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "aparCreditLimit" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "creditLimitId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabCredit001100_AR2011A046_creditLimitId.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A046.equals( inputText ) && textFieldTabCredit001100_AR2011A046_creditLimitId.isEnabled(); // AZJFRM4C.2665
	AR2011.A046 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99072 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabCredit001200_AR2011N035_creditLimitFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabCredit001200_AR2011N035_creditLimit.getText(); // AZJFRM4C.3330
	try { AR2011.N035 = Double.parseDouble( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N035 = Double.parseDouble( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99073 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void textFieldTabCredit001300_AR2011A090_creditStatusFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabCredit001300_AR2011A090_creditStatus.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "apaaGenericStatus" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "genericStatusId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabCredit001300_AR2011A090_creditStatus.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A090.equals( inputText ) && textFieldTabCredit001300_AR2011A090_creditStatus.isEnabled(); // AZJFRM4C.2665
	AR2011.A090 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99074 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void checkBoxTabCredit001400_AR2011N130_isCreditHoldFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N130 = checkBoxTabCredit001400_AR2011N130_isCreditHold.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99075 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void dateChooserTabCredit001500_AR2011N151_creditHoldDatePropertyChange( java.util.Date passedDate ) { // AZJFRM4C.4020
	if ( TabCreditScroll.isShowing() ) { // AZJFRM4C.4035
		if ( passedDate == null ) AR2011.N151 = null; // AZJFRM4C.4050
		else if ( AR2011.N151 == null ) AR2011.N151 = new java.sql.Date( passedDate.getTime() ); // AZJFRM4C.4070
		else AR2011.N151.setTime( passedDate.getTime() ); // AZJFRM4C.4085
	} // AZJFRM4C.4100
} // AZJFRM4C.4315
private void checkBoxTabCredit001700_AR2011N131_isOrderEntryHoldFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N131 = checkBoxTabCredit001700_AR2011N131_isOrderEntryHold.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99077 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabCredit001900_AR2011N132_isShippingHoldFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N132 = checkBoxTabCredit001900_AR2011N132_isShippingHold.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99078 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabCredit002100_AR2011N133_isAutoCreditHoldFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N133 = checkBoxTabCredit002100_AR2011N133_isAutoCreditHold.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99079 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmationFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N098 = checkBoxTabCredit002300_AR2011N098_isSendPriceConfirmation.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99080 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void textFieldTabCredit002500_AR2011N035_creditLimitFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabCredit002500_AR2011N035_creditLimit.getText(); // AZJFRM4C.3330
	try { AR2011.N035 = Double.parseDouble( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N035 = Double.parseDouble( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99081 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void textFieldTabCredit002700_AR2011N036_highCreditBalanceFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabCredit002700_AR2011N036_highCreditBalance.getText(); // AZJFRM4C.3330
	try { AR2011.N036 = Double.parseDouble( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N036 = Double.parseDouble( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99082 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void checkBoxTabCredit002900_AR2011N135_isPoRequiredFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N135 = checkBoxTabCredit002900_AR2011N135_isPoRequired.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99083 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void textFieldTabCredit003100_AR2011A058_blanketPoFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabCredit003100_AR2011A058_blanketPo.getText().toUpperCase(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A058.equals( inputText ) && textFieldTabCredit003100_AR2011A058_blanketPo.isEnabled(); // AZJFRM4C.2665
	AR2011.A058 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99084 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabCredit003300_AR2011N054_quotesGoodForDaysFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabCredit003300_AR2011N054_quotesGoodForDays.getText(); // AZJFRM4C.3330
	try { AR2011.N054 = Integer.parseInt( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N054 = Integer.parseInt( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99085 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void checkBoxTabCredit003500_AR2011N091_isCreditApplicationSignedFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N091 = checkBoxTabCredit003500_AR2011N091_isCreditApplicationSigned.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99086 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void textFieldTabCredit003600_AR2011A018_currencyIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabCredit003600_AR2011A018_currencyId.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "apaaCurrency" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "currencyId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabCredit003600_AR2011A018_currencyId.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A018.equals( inputText ) && textFieldTabCredit003600_AR2011A018_currencyId.isEnabled(); // AZJFRM4C.2665
	AR2011.A018 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99087 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabCredit003700_AR2011A059_federalTaxIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabCredit003700_AR2011A059_federalTaxId.getText().toUpperCase(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A059.equals( inputText ) && textFieldTabCredit003700_AR2011A059_federalTaxId.isEnabled(); // AZJFRM4C.2665
	AR2011.A059 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99088 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabCredit003800_AR2011A063_taxExemptIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabCredit003800_AR2011A063_taxExemptId.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A063.equals( inputText ) && textFieldTabCredit003800_AR2011A063_taxExemptId.isEnabled(); // AZJFRM4C.2665
	AR2011.A063 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99089 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void checkBoxTabQuality001000_AR2011N128_isAllowWoItemListFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N128 = checkBoxTabQuality001000_AR2011N128_isAllowWoItemList.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99090 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabQuality001200_AR2011N080_isReviewFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N080 = checkBoxTabQuality001200_AR2011N080_isReview.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99091 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabQuality001400_AR2011N116_isSkipQualityReviewFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N116 = checkBoxTabQuality001400_AR2011N116_isSkipQualityReview.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99092 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabQuality001600_AR2011N117_isSkipContractReviewFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N117 = checkBoxTabQuality001600_AR2011N117_isSkipContractReview.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99093 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItemFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N104 = checkBoxTabQuality001800_AR2011N104_isCreateOrderForEachOpItem.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99094 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabQuality002000_AR2011N082_isNadcapFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N082 = checkBoxTabQuality002000_AR2011N082_isNadcap.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99095 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabQuality002200_AR2011N043_isCertifyFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N043 = checkBoxTabQuality002200_AR2011N043_isCertify.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99096 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabQuality002400_AR2011N115_isLotControlFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N115 = checkBoxTabQuality002400_AR2011N115_isLotControl.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99097 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabQuality002600_AR2011N129_isQualityHoldFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N129 = checkBoxTabQuality002600_AR2011N129_isQualityHold.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99098 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void textFieldTabQuality002800_AR2011N049_turnaroundDaysFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabQuality002800_AR2011N049_turnaroundDays.getText(); // AZJFRM4C.3330
	try { AR2011.N049 = Integer.parseInt( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N049 = Integer.parseInt( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99099 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void textFieldTabQuality003000_AR2011A037_priorityFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabQuality003000_AR2011A037_priority.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A037.equals( inputText ) && textFieldTabQuality003000_AR2011A037_priority.isEnabled(); // AZJFRM4C.2665
	AR2011.A037 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99100 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabQuality003200_AR2011A033_productionSortOrderFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabQuality003200_AR2011A033_productionSortOrder.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A033.equals( inputText ) && textFieldTabQuality003200_AR2011A033_productionSortOrder.isEnabled(); // AZJFRM4C.2665
	AR2011.A033 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99101 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void checkBoxTabQuality003400_AR2011N195_isEmailCertificationsFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N195 = checkBoxTabQuality003400_AR2011N195_isEmailCertifications.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99102 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabQuality003600_AR2011N119_isDoNotEtchFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N119 = checkBoxTabQuality003600_AR2011N119_isDoNotEtch.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99103 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomerFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N155 = false; // AZJFRM4C.6060
	AR2011.N156 = false; // AZJFRM4C.6060
	AR2011.N157 = false; // AZJFRM4C.6060
	AR2011.N155 = radioButtonTabQuality003800_AR2011N155_isReturnScrapToCustomer.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99104 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturerFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N155 = false; // AZJFRM4C.6060
	AR2011.N156 = false; // AZJFRM4C.6060
	AR2011.N157 = false; // AZJFRM4C.6060
	AR2011.N156 = radioButtonTabQuality003900_AR2011N156_isReturnScrapToManufacturer.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99105 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void radioButtonTabQuality004000_AR2011N157_isDisposeOfScrapFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N155 = false; // AZJFRM4C.6060
	AR2011.N156 = false; // AZJFRM4C.6060
	AR2011.N157 = false; // AZJFRM4C.6060
	AR2011.N157 = radioButtonTabQuality004000_AR2011N157_isDisposeOfScrap.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99106 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void checkBoxTabCustQuality001000_AR2011N043_isCertifyFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N043 = checkBoxTabCustQuality001000_AR2011N043_isCertify.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99107 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOeFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N149 = checkBoxTabCustQuality001100_AR2011N149_isDefaultDefectsAtOe.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99108 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void textFieldTabCustQuality001200_AR2011N049_turnaroundDaysFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabCustQuality001200_AR2011N049_turnaroundDays.getText(); // AZJFRM4C.3330
	try { AR2011.N049 = Integer.parseInt( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N049 = Integer.parseInt( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99109 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void textFieldTabCustQuality001300_AR2011A037_priorityFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabCustQuality001300_AR2011A037_priority.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A037.equals( inputText ) && textFieldTabCustQuality001300_AR2011A037_priority.isEnabled(); // AZJFRM4C.2665
	AR2011.A037 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99110 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textFieldTabCustQuality001400_AR2011A033_productionSortOrderFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabCustQuality001400_AR2011A033_productionSortOrder.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A033.equals( inputText ) && textFieldTabCustQuality001400_AR2011A033_productionSortOrder.isEnabled(); // AZJFRM4C.2665
	AR2011.A033 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99111 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void checkBoxTabCustQuality001500_AR2011N195_isEmailCertificationsFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N195 = checkBoxTabCustQuality001500_AR2011N195_isEmailCertifications.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99112 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void textFieldTabCustQuality001600_AR2011N145_htSampleSizeFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabCustQuality001600_AR2011N145_htSampleSize.getText(); // AZJFRM4C.3330
	try { AR2011.N145 = Integer.parseInt( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N145 = Integer.parseInt( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99113 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void textFieldTabCustQuality001700_AR2011N146_zincSampleSizeFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabCustQuality001700_AR2011N146_zincSampleSize.getText(); // AZJFRM4C.3330
	try { AR2011.N146 = Integer.parseInt( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N146 = Integer.parseInt( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99114 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void checkBoxTabCustQuality001800_AR2011N147_isSendSamplesFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N147 = checkBoxTabCustQuality001800_AR2011N147_isSendSamples.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99115 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabCustQuality001900_AR2011N148_isSendMountsFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N148 = checkBoxTabCustQuality001900_AR2011N148_isSendMounts.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99116 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void textFieldTabCustQuality002000_AR2011N171_quantityPerBoxFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabCustQuality002000_AR2011N171_quantityPerBox.getText(); // AZJFRM4C.3330
	try { AR2011.N171 = Double.parseDouble( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N171 = Double.parseDouble( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99117 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void textFieldTabCustQuality002100_AR2011N170_boxesPerPalletFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabCustQuality002100_AR2011N170_boxesPerPallet.getText(); // AZJFRM4C.3330
	try { AR2011.N170 = Double.parseDouble( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N170 = Double.parseDouble( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99118 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void textFieldTabCustQuality002200_AR2011N172_lbsPerPalletFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabCustQuality002200_AR2011N172_lbsPerPallet.getText(); // AZJFRM4C.3330
	try { AR2011.N172 = Double.parseDouble( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N172 = Double.parseDouble( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99119 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void textFieldTabChargeLimit001000_AR2411C001_customerBilltoIdFocusLost( FocusEvent evt ) { // AZJFRM4C.7330
	if ( ! textFieldTabChargeLimit001000_AR2411C001_customerBilltoId.getText().equals( AR2411.C001 ) && textFieldTabChargeLimit001000_AR2411C001_customerBilltoId.isEnabled() ) { // AZJFRM4C.7350
		AR2411.C001 = textFieldTabChargeLimit001000_AR2411C001_customerBilltoId.getText().toUpperCase(); // AZJFRM4C.7385
		String tmpID0 = AR2411.C000; String tmpID1 = AR2411.C001; String tmpID2 = AR2411.C002; AR2411.padData(); // AZJFRM4C.7420
		AR2411.C000 = tmpID0; AR2411.C001 = tmpID1; AR2411.C002 = tmpID2; } // AZJFRM4C.7600
	focusChecker.setLast( 99120 ); // AZJFRM4C.7630
	repaint_screen(); // AZJFRM4C.7645
} // AZJFRM4C.7660
private boolean scrollTabChargeLimit001200MouseClickedReleased( MouseEvent evt ) { // AZJFRM4C.725
	scrollTabChargeLimit001200.setSelectedKey(); // AZJFRM4C.740
	if ( scrollTabChargeLimit001200.validSelection ) { // AZJFRM4C.755
		AR2411.C000 = scrollTabChargeLimit001200.selectedKey.get( 0 ); // AZJFRM4C.780
		AR2411.C001 = scrollTabChargeLimit001200.selectedKey.get( 1 ); // AZJFRM4C.780
		AR2411.C002 = scrollTabChargeLimit001200.selectedKey.get( 2 ); // AZJFRM4C.780
		String tmpID0 = AR2411.C000; // AZJFRM4C.805
		String tmpID1 = AR2411.C001; // AZJFRM4C.805
		String tmpID2 = AR2411.C002; // AZJFRM4C.805
		try { AR2411.readData( tmpID0, tmpID1, tmpID2, true ); } catch ( Exception any ) { Global.exceptionOut( any ); AR2411.padData(); } // AZJFRM4C.855
		AR2010.C000 = tmpID0; // AZJFRM4C.875
		AR2011.C001 = tmpID1; // AZJFRM4C.875
		AR2411.C002 = tmpID2; // AZJFRM4C.875
	} // AZJFRM4C.900
	return scrollTabChargeLimit001200.validSelection; } // AZJFRM4C.915
private void scrollTabChargeLimit001200MouseClickedPressed( MouseEvent evt ) { // AZJFRM4C.930
	scrollTabChargeLimit001200.setSelectedKey(); // AZJFRM4C.945
	if ( ( evt.getClickCount() > 1 || evt.isControlDown() ) // AZJFRM4C.960
			&& scrollTabChargeLimit001200MouseClickedReleased( evt )) // AZJFRM4C.975
		TabChargeLimitEdit( new ActionEvent( evt.getSource(), 0, "" ) ); // AZJFRM4C.990
	TabChargeLimitEdit.setEnabled( true ); // AZJFRM4C.1005
	} // AZJFRM4C.1015
private void textFieldTabPriceIncrease001000_AR2011A060_priceListIdFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabPriceIncrease001000_AR2011A060_priceListId.getText().toUpperCase(); // AZJFRM4C.2345
	String columnName = "anyRecord"; // AZJFRM4C.2490
	if (  SCREEN_CODE.showComponentWhen( "GLOBAL VALIDATION" ) &&  ! inputText.isEmpty() && Global.getColumn( new SqlStr() // AZJFRM4C.2515
			.SELECT( "0" ).AS( columnName ).FROM( "apmfPriceList" ).WHERE().trueExpression() // AZJFRM4C.2540
			.AND().equalQri( "priceListId", inputText ) // AZJFRM4C.2605
			.toString(), columnName ).length < 1 ) { // AZJFRM4C.2620
		inputText = ""; textFieldTabPriceIncrease001000_AR2011A060_priceListId.setText( inputText ); } // AZJFRM4C.2635
	boolean repaintRequired = ! AR2011.A060.equals( inputText ) && textFieldTabPriceIncrease001000_AR2011A060_priceListId.isEnabled(); // AZJFRM4C.2665
	AR2011.A060 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99121 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePricesFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N138 = checkBoxTabPriceIncrease001100_AR2011N138_isIncreasePrices.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99122 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValueFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabPriceIncrease001200_AR2011N162_unitPriceChangeValue.getText(); // AZJFRM4C.3330
	try { AR2011.N162 = Double.parseDouble( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N162 = Double.parseDouble( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99123 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercentFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N184 = false; // AZJFRM4C.6060
	AR2011.N185 = false; // AZJFRM4C.6060
	AR2011.N196 = false; // AZJFRM4C.6060
	AR2011.N184 = radioButtonTabPriceIncrease001300_AR2011N184_isChangeUnitPricePercent.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99124 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjustFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N184 = false; // AZJFRM4C.6060
	AR2011.N185 = false; // AZJFRM4C.6060
	AR2011.N196 = false; // AZJFRM4C.6060
	AR2011.N185 = radioButtonTabPriceIncrease001400_AR2011N185_isChangeUnitPriceAdjust.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99125 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSetFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N184 = false; // AZJFRM4C.6060
	AR2011.N185 = false; // AZJFRM4C.6060
	AR2011.N196 = false; // AZJFRM4C.6060
	AR2011.N196 = radioButtonTabPriceIncrease001500_AR2011N196_isChangeUnitPriceSet.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99126 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValueFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabPriceIncrease001600_AR2011N163_minimumPriceChangeValue.getText(); // AZJFRM4C.3330
	try { AR2011.N163 = Double.parseDouble( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N163 = Double.parseDouble( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99127 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercentFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N186 = false; // AZJFRM4C.6060
	AR2011.N187 = false; // AZJFRM4C.6060
	AR2011.N197 = false; // AZJFRM4C.6060
	AR2011.N186 = radioButtonTabPriceIncrease001700_AR2011N186_isChangeMinimumPercent.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99128 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjustFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N186 = false; // AZJFRM4C.6060
	AR2011.N187 = false; // AZJFRM4C.6060
	AR2011.N197 = false; // AZJFRM4C.6060
	AR2011.N187 = radioButtonTabPriceIncrease001800_AR2011N187_isChangeMinimumAdjust.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99129 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSetFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N186 = false; // AZJFRM4C.6060
	AR2011.N187 = false; // AZJFRM4C.6060
	AR2011.N197 = false; // AZJFRM4C.6060
	AR2011.N197 = radioButtonTabPriceIncrease001900_AR2011N197_isChangeMinimumSet.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99130 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValueFocusLost( FocusEvent evt ) { // AZJFRM4C.3315
	String textVal = textFieldTabPriceIncrease002000_AR2011N164_poMinimumPriceChangeValue.getText(); // AZJFRM4C.3330
	try { AR2011.N164 = Double.parseDouble( textVal.replace( ",", "" ) ); }// AZJFRM4C.3365
	catch ( NumberFormatException nfe ) { // AZJFRM4C.3380
		if ( textVal.trim().isEmpty() ) AR2011.N164 = Double.parseDouble( "0" ); } // AZJFRM4C.3400
	focusChecker.setLast( 99131 ); // AZJFRM4C.3430
	repaint_screen(); // AZJFRM4C.3445
	} // AZJFRM4C.3465
private void radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercentFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N188 = false; // AZJFRM4C.6060
	AR2011.N189 = false; // AZJFRM4C.6060
	AR2011.N198 = false; // AZJFRM4C.6060
	AR2011.N188 = radioButtonTabPriceIncrease002100_AR2011N188_isChangePoMinimumPercent.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99132 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjustFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N188 = false; // AZJFRM4C.6060
	AR2011.N189 = false; // AZJFRM4C.6060
	AR2011.N198 = false; // AZJFRM4C.6060
	AR2011.N189 = radioButtonTabPriceIncrease002200_AR2011N189_isChangePoMinimumAdjust.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99133 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSetFocusLost( FocusEvent evt ) { // AZJFRM4C.6020
	AR2011.N188 = false; // AZJFRM4C.6060
	AR2011.N189 = false; // AZJFRM4C.6060
	AR2011.N198 = false; // AZJFRM4C.6060
	AR2011.N198 = radioButtonTabPriceIncrease002300_AR2011N198_isChangePoMinimumSet.isSelected(); // AZJFRM4C.6090
	focusChecker.setLast( 99134 ); // AZJFRM4C.6120
	repaint_screen(); // AZJFRM4C.6135
} // AZJFRM4C.6155
private void dateChooserTabPriceIncrease002400_AR2011N152_priceIncreaseEffectiveDatePropertyChange( java.util.Date passedDate ) { // AZJFRM4C.4020
	if ( TabPriceIncreaseScroll.isShowing() ) { // AZJFRM4C.4035
		if ( passedDate == null ) AR2011.N152 = null; // AZJFRM4C.4050
		else if ( AR2011.N152 == null ) AR2011.N152 = new java.sql.Date( passedDate.getTime() ); // AZJFRM4C.4070
		else AR2011.N152.setTime( passedDate.getTime() ); // AZJFRM4C.4085
	} // AZJFRM4C.4100
} // AZJFRM4C.4315
private void checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCodeFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N158 = checkBoxTabPriceIncrease002500_AR2011N158_isIncreaseForProductCode.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99136 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePricesFocusLost( FocusEvent evt ) { // AZJFRM4C.5020
	AR2011.N154 = checkBoxTabPriceIncrease002700_AR2011N154_isChangeTechniquePrices.isSelected(); // AZJFRM4C.5040
	focusChecker.setLast( 99137 ); // AZJFRM4C.5070
	repaint_screen(); // AZJFRM4C.5085
} // AZJFRM4C.5105
private void dateChooserTabPriceIncrease002900_AR2011N152_priceIncreaseEffectiveDatePropertyChange( java.util.Date passedDate ) { // AZJFRM4C.4020
	if ( TabPriceIncreaseScroll.isShowing() ) { // AZJFRM4C.4035
		if ( passedDate == null ) AR2011.N152 = null; // AZJFRM4C.4050
		else if ( AR2011.N152 == null ) AR2011.N152 = new java.sql.Date( passedDate.getTime() ); // AZJFRM4C.4070
		else AR2011.N152.setTime( passedDate.getTime() ); // AZJFRM4C.4085
	} // AZJFRM4C.4100
} // AZJFRM4C.4315
private boolean scrollTabSurCharges001000MouseClickedReleased( MouseEvent evt ) { // AZJFRM4C.725
	scrollTabSurCharges001000.setSelectedKey(); // AZJFRM4C.740
	if ( scrollTabSurCharges001000.validSelection ) { // AZJFRM4C.755
		AR2311.C000 = scrollTabSurCharges001000.selectedKey.get( 0 ); // AZJFRM4C.780
		AR2311.C001 = scrollTabSurCharges001000.selectedKey.get( 1 ); // AZJFRM4C.780
		AR2311.C002 = scrollTabSurCharges001000.selectedKey.get( 2 ); // AZJFRM4C.780
		String tmpID0 = AR2311.C000; // AZJFRM4C.805
		String tmpID1 = AR2311.C001; // AZJFRM4C.805
		String tmpID2 = AR2311.C002; // AZJFRM4C.805
		try { AR2311.readData( tmpID0, tmpID1, tmpID2, true ); } catch ( Exception any ) { Global.exceptionOut( any ); AR2311.padData(); } // AZJFRM4C.855
		AR2010.C000 = tmpID0; // AZJFRM4C.875
		AR2011.C001 = tmpID1; // AZJFRM4C.875
		AR2311.C002 = tmpID2; // AZJFRM4C.875
	} // AZJFRM4C.900
	return scrollTabSurCharges001000.validSelection; } // AZJFRM4C.915
private void scrollTabSurCharges001000MouseClickedPressed( MouseEvent evt ) { // AZJFRM4C.930
	scrollTabSurCharges001000.setSelectedKey(); // AZJFRM4C.945
	if ( ( evt.getClickCount() > 1 || evt.isControlDown() ) // AZJFRM4C.960
			&& scrollTabSurCharges001000MouseClickedReleased( evt )) // AZJFRM4C.975
		TabSurChargesEdit( new ActionEvent( evt.getSource(), 0, "" ) ); // AZJFRM4C.990
	TabSurChargesEdit.setEnabled( true ); // AZJFRM4C.1005
	} // AZJFRM4C.1015
private void textFieldTabComment001000_AR2011A001_customerBilltoDescFocusLost( FocusEvent evt ) { // AZJFRM4C.2330
	String inputText = textFieldTabComment001000_AR2011A001_customerBilltoDesc.getText(); // AZJFRM4C.2345
	boolean repaintRequired = ! AR2011.A001.equals( inputText ) && textFieldTabComment001000_AR2011A001_customerBilltoDesc.isEnabled(); // AZJFRM4C.2665
	AR2011.A001 = inputText; // AZJFRM4C.2680
	if ( repaintRequired ) { focusChecker.setLast( 99139 ); // AZJFRM4C.2725
		repaint_screen(); } } // AZJFRM4C.2740
private void textAreaTabComment001100_AR2011A030_commentBoxFocusLost( FocusEvent evt ) { // AZJFRM4C.3015
	AR2011.A030 = textAreaTabComment001100_AR2011A030_commentBox.getText(); // AZJFRM4C.3030
	focusChecker.setLast( 99140 ); // AZJFRM4C.3060
	repaint_screen(); } // AZJFRM4C.3075
private void textAreaTabComment001200_AR2011A079_billtoBillingNotesFocusLost( FocusEvent evt ) { // AZJFRM4C.3015
	AR2011.A079 = textAreaTabComment001200_AR2011A079_billtoBillingNotes.getText(); // AZJFRM4C.3030
	focusChecker.setLast( 99141 ); // AZJFRM4C.3060
	repaint_screen(); } // AZJFRM4C.3075
} // AZJFRM00.1390
