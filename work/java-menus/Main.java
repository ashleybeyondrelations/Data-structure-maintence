
/* © beyondRelations, LLC */

package rise;


import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.PropertyVetoException;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import java.io.OutputStreamWriter;
import java.io.PrintStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.List;
import java.util.Map.Entry;

import javax.swing.*;
import javax.swing.Timer;

import com.formdev.flatlaf.FlatLightLaf;
import org.apache.commons.io.output.NullOutputStream;

import java.util.jar.Attributes;
import java.util.jar.Manifest;
import java.util.logging.Level;

import org.json.JSONException;
import org.json.JSONObject;
import rise.handcode.INTERPRET;
import rise.handcode.P_INIT;
import rise.handcode.PlanServices;
import rise.handcode.SCREEN_CODE;
import rise.handcode.USER_SEC;
import rise.handcode.logging.OffThreadFileWriter;
import rise.handcode.logging.PopupBus;
import rise.handcode.logging.RoughProfiler;
import rise.handcode.reports.ReportServices;
import rise.handcode.reports.RunReportQueue;
import rise.handcode.screenServices.PanelService;
import rise.handcode.serverInterface.MicroworxConnector;
import rise.handcode.storedPrograms.DeduplicatesDependencyLicenses;
import rise.handcode.tracking.PersistsClockFiles;
import rise.handcode.tracking.TimeClock;
import rise.handcode.tracking.TimeTrackUI;
import rise.model.AA.AaDialogContent;
import rise.model.AA.AaFeature;
import rise.model.Startup;
import rise.services.AdjustsTime;
import rise.services.Errand;
import rise.services.FeatureCache;
import rise.view.ColorCache;
import rise.view.DimensionCache;
import rise.view.IconCache;
import rise.view.KeyPressIntention;
import rise.view.KeyboardMap;
import rise.view.MenuType;
import com.beyondrelations.microworx.core.model.interfaces.*;
import rise.view.popup.DebugOut;

import static rise.services.AdjustsTime.minuteAsMillisec;


/** Parses the argument string to initialize Autoplan */
public class Main extends JFrame
{
	static final long	serialVersionUID	= 0L;
	/** cli flags; f_ must be a single char; this is how a.cli ids the options */
	/** property file keys */
	public static final String
			FLAG_WEBSWING = "webswing_session",
			FLAG_HIDE_CREATE_4050 = "hide_create_4050",
			FLAG_HIDE_RECEIVE_4088 = "hide_receive_4088";
	public static final String locationOfDeviceFile =
			System.getProperty( "user.home" )
			+ File.separator +".workflo"
			+ File.separator +"device_authentication.json";
	public static String lookAndFeel = SCREEN_CODE.LAF_CLASSPATH_METAL;
	private static final String cl = "m.";
	private static final String menuPageIdAdminv3 = "AAAA";
	private static int pollAdjustmentPort = 20202;
	private static double pollingMinutes = 1;
	private static final int aLittleBelowTheTop = 20;
	private static final int firstMenuXxPosition = 50;
	private final Collection<Timer> recurringVisualErrands = new LinkedList<>();


	private final LocalDateTime whenSessionStarted;


	/** Prep gui Workflo with db connection and user id */
	public Main(
			WorxProperties properties
	) {
		whenSessionStarted = Global.gNowAsLdt();
		adopt( properties, true );
		setUiColors();
		Global.deviceGuid = findOrGenDeviceId();
		// ¶ repurposed pased company. 2016 wf used this with some xml from rise/resources/ini.xml; now used for default site
		String passedCompany = properties.getWorkflo().getCompany();

		if ( passedCompany != null && ! passedCompany.isEmpty() )
			Global.sessionSiteId = passedCompany;

		String APuser = properties.getWorkflo().getPersonId();
		String APpass = properties.getWorkflo().getPassword();

		if ( APuser == null ) { APuser = ""; }

		Global.mainFrame = jDesktopPane1;
		Global.mainWindow = this;

		if ( Global.sessionType != Startup.WEBSWING )
		{
			// ¶ may have been set via properties, too
			Global.sessionType = Startup.SWING_GUI;
		}

		Global.initGlobal();
		initializeCaches();

		setPreferredSize( DimensionCache.find.with( 1524, 900 ) );

		Global.readSettings();

		Global.setDebugFileMode( Global.settings.N176 );

		initComponents();

		if ( Global.passedSequence.isEmpty() )
			Global.passedSequence = String.valueOf( Global.settings.getNextLogin() );

		Global.setSessionId( Global.settings.getNextLogin() );
		Global.settings.setNextLogin( Global.settings.getNextLogin() -1 );

		if ( Global.settings.activeData )
			Global.settings.writeData();

		Global.readSettings();

		if ( APuser.trim().isEmpty() )
			APuser = USER_SEC.fallbackUserId;

		if ( Global.orderEntry || Global.partMaintenance )
		{
			Global.sessionType = Startup.SWING_PLUGIN;
			initOeComponents();
		}
		else
		{
			// preload the screens to keep in memory
			String group = Global.userGroup;
			Global.userGroup = USER_SEC.SECURITY_LEVEL_HIGHEST;
			beanAZ1039 chanAZ1039 = new beanAZ1039();

			if ( chanAZ1039.read( beanAZ1039.snIsLoadOnStart +" = "+ Global.sqlBool( true ) ) )
			{
				do
				{
					if ( (chanAZ1039.C000 + chanAZ1039.C001).trim().isEmpty() )
						continue;
					String editScreen = "edit" + chanAZ1039.C000
							+ chanAZ1039.C001 + chanAZ1039.C002;
					Global.lineOut( "launching a copy of " + editScreen );
					String code = "import rise.*; "
							+ "public void main()"
							+ "\n{\n"
							+ editScreen + " editObject = new " + editScreen
							+ "();"
							+ "\neditObject.setVisible(false);"
							+ "\n}";
					INTERPRET.RUN_CODE( code, INTERPRET.METHOD_NAME_MAIN, new Object[]{} );

				}
				while ( chanAZ1039.readNext() );
			}

			Global.userGroup = group;
		}

		final Boolean rememberThisLogin = null; // ¶ using null as a trinary flag to indicate initial startup
		new USER_SEC().LOGIN( APuser, APpass, rememberThisLogin );
		Global.readSettings();
		woMenu1.adoptClientButtonPreferences( properties.getMenu() );

		if ( Global.mainMenuType == MenuType.FLOW_VERSION_3
				|| Global.mainMenuType == MenuType.MAIN_MENU_CLOUD_AUTOPLAN ) {
			repositionMenus();
			Global.mainWindow.setMenuVisibility( MenuType.INITIAL, PopupBus.DisplayMode.SHOWING );
			SCREEN_CODE.ensureLoginFrameIsFocusedIfPresent();
		}

		Global.setStartupProperties( properties );

		Global.maximize = properties.getWorkflo().isMaximized();

		if ( Global.maximize ) {
			GraphicsConfiguration monitorAwareConfiguration = getGraphicsConfiguration();
			Rectangle boundryAsDeviceCoordinates = monitorAwareConfiguration.getBounds();
			setLocation(
					boundryAsDeviceCoordinates.x, boundryAsDeviceCoordinates.y );

			setExtendedState( // ¶ bitwise OR to set maximization bits but not affect cursor or other bits
					getExtendedState() | Frame.MAXIMIZED_BOTH );
		}

		if ( ! properties.isHeadless() )
			startVisualRecurringErrands();

		if ( ! Global.subscriptionIsValid() )
			SCREEN_CODE.offerToRenewSubscription();

		// MWResponseUtil.Companion.startTimer();

		//new rise.test.DoOnInit(); // ¶ toggle for local testing only; not compilable for production
	}


	/** launch a gui-less Workflo */
	public static void startHeadless(
			WorxProperties properties, boolean amServer
	) {
		adopt( properties, false );
		Global.customIntegration = false;

		String apUser = properties.getWorkflo().getPersonId();
		String apPass = properties.getWorkflo().getPassword();

		if ( apUser == null )
			apUser = "";

		if ( apPass == null )
			apPass = "";

		if ( Global.sessionType == Startup.UNKNOWN )
			Global.sessionType = Startup.HEADLESS;

		// ¶ intentionally not starting Birt, relying on a render request to do so, if one happens
		Global.initGlobal();
		Global.setSessionId( Global.settings.getNextLogin() );
		Global.setStartupProperties( properties );

		if ( Global.settings.activeData )
			Global.settings.writeData();

		Global.readSettings();
		new USER_SEC().LOGIN( apUser, apPass, Boolean.FALSE );
	}


	/** This method is called from within the constructor to
	 * initialize the form.
	 * WARNING: Do NOT modify this code. The content of this method is
	 * always regenerated by the Form Editor. */
	@SuppressWarnings("unchecked")
	// <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
	private void initComponents(
	) {
		menu1 = new Menu();
		woMenu1 = new WoMenu();
		accountingMenu = new AccountingMenu();
		productionMenu = new ProductionMenu();
		paintMenu = new PaintMenu();
		planningMenu = new PlanningMenu();
		inventoryMenu = new InventoryMenu();
		billingMenu = new BillingMenu();
		reportMenu = new ReportMenu();
		worxMenu = new WorxMenu();
		adminPanelMenu = new AdministrationMenu();
		flow2020Menu = new Workflow3();
		mainMenuAutoplan = new AutoplanMenu();
		mainMenuCloud = new Cloud1();
		inventoryMenuWire = new SpoolInventoryMenu();

		if ( lookAndFeel.equals( SCREEN_CODE.LAF_CLASSPATH_FLATLAF ) )
			flow2020Menu.setPreferredSize( DimensionCache.find.with( 867, 803 ) ); // IMPROVE adjust numerically, not absolutely

		Timer flushesGlobalVariables = new Timer(
				(int) minuteAsMillisec,
				( ActionEvent e ) -> { Global.flushExpiringVars(); } );
		recurringVisualErrands.add( flushesGlobalVariables );

		Timer flushesAcceptanceRequests = new Timer(
				(int) minuteAsMillisec * 5,
				( ActionEvent e ) -> { PlanServices.queue.flushPostAcceptanceRequests(); } );
		recurringVisualErrands.add( flushesAcceptanceRequests );

		addWindowListener( new WindowAdapter() {
			public void windowClosing(WindowEvent we) {
				RunReportQueue.instance.stopQueue( true );

				TimeClock.autoClock( TimeClock.ACT_CLOCK_OUT );

				for ( Timer errand : recurringVisualErrands )
					errand.stop();

				OffThreadFileWriter.log.quit();

				System.exit(0); // ASK do we need to do this ? Are we skipping other graceful shutdown steps ?
			}
			//
			public void windowDeiconified(WindowEvent we) {
				SCREEN_CODE.toggleOpenBrowsersRefresh( false );
				for ( Timer errand : recurringVisualErrands )
					errand.start();
			}
			//
			public void windowIconified(WindowEvent we) {
				  SCREEN_CODE.toggleOpenBrowsersRefresh( true );
				  for ( Timer errand : recurringVisualErrands )
					  errand.stop();
			  }
			});

		// ¶ assumes we've already used G.initGlobal();
		Global.setMainTitle( Global.username );

		jDesktopPane1.setOpaque( false );

		Global.StatusLabels=new varArray<>();
		for (int index=0;index<Global.numberOfSegmentsForStatus;index++)
		{
			JLabel curLabel=new JLabel();
			curLabel.setHorizontalAlignment(SwingConstants.LEFT);
			curLabel.setVerticalAlignment(SwingConstants.CENTER);
			curLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, Global.fontSize));
			Global.StatusLabels.add(curLabel);
		}

		for ( Timer errand : recurringVisualErrands )
			errand.start();

		Global.ClockLabels=new varArray<>();

		for (int index=0;index<2;index++)
		{
			JLabel curLabel=new JLabel();
			curLabel.setHorizontalAlignment(SwingConstants.RIGHT);
    		curLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, Global.fontSize));
			Global.ClockLabels.add(curLabel);
		}

		StatusBar.setBorder(BorderFactory.createEtchedBorder());
		StatusBar.setName("StatusBar");

		PanelService StatusBarPanel = new PanelService();
		StatusBarPanel.setUseGaps(
				false);
		StatusBarPanel.newCol(
				PanelService.GROW );
		StatusBarPanel.newCol(
				PanelService.SHRINK );
		StatusBarPanel.newRow(
				30 );

		JPanel gutterBuffer = new JPanel();
		gutterBuffer.setPreferredSize(
				DimensionCache.find.with(
						300, 10 ) );

		StatusBarPanel.addColToRow(
				gutterBuffer );
		StatusBarPanel.addColToRow(
				Global.momLog.getStatusPanel() );

		StatusBarPanel.buildPanel(
				StatusBar);
		jDesktopPane1.add(
				accountingMenu );
		jDesktopPane1.add(
				productionMenu );
		jDesktopPane1.add(
				paintMenu );
		jDesktopPane1.add(
				planningMenu );
		jDesktopPane1.add(
				billingMenu );
		jDesktopPane1.add(
				reportMenu );
		jDesktopPane1.add(
				worxMenu );

		if ( Global.mainMenuType == MenuType.FLOW_VERSION_3 ) {
			jDesktopPane1.add( flow2020Menu );
			jDesktopPane1.add( adminPanelMenu );
			jDesktopPane1.add( inventoryMenu );
		}
		else if ( Global.mainMenuType == MenuType.MAIN_MENU_CLOUD_AUTOPLAN ) {
			jDesktopPane1.add( mainMenuAutoplan );
			jDesktopPane1.add( adminPanelMenu );
			jDesktopPane1.add( inventoryMenu );
		}
		else {
			jDesktopPane1.add( menu1 );
			jDesktopPane1.add( woMenu1 );
			jDesktopPane1.add( inventoryMenu );
		}

		jDesktopPane1.setMinimumSize( DimensionCache.find.with(0,0) );
		hideAllMenus();

		initFrameMenu();

    	PanelService bgPanelServ=new PanelService();
    	bgPanelServ.setUseGaps(false);

    	bgPanelServ.newCol(
				PanelService.GROW );
    	bgPanelServ.newRow(
				PanelService.GROW );
    	bgPanelServ.addColToRow(
				Global.backgroundPanel );

    	JPanel bgPanel = bgPanelServ.buildPanel();

    	PanelService ContentPanelServ=new PanelService();
    	ContentPanelServ.setUseGaps(false);

    	ContentPanelServ.newCol(PanelService.GROW);
    	ContentPanelServ.newRow(PanelService.GROW);
    	ContentPanelServ.addColToRow(jDesktopPane1);

    	ContentPanelServ.newRow(
				new Short[]{ 30, 30, 30 } );
    	ContentPanelServ.addColToRow(
				StatusBar );

    	JPanel ContentPanel = ContentPanelServ.buildPanel();
    	ContentPanel.setOpaque(
				false);

		GroupLayout layout = new GroupLayout(
				getContentPane() );
		getContentPane().setLayout( layout );

		layout.setHorizontalGroup(
				layout.createParallelGroup(
						GroupLayout.Alignment.LEADING )
						.addComponent( ContentPanel,
								0, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE )
						.addGroup(
								layout.createParallelGroup(
										GroupLayout.Alignment.LEADING )
										.addComponent(
												bgPanel,
												0, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE))
				);
		layout.setVerticalGroup(
				layout.createParallelGroup(
						GroupLayout.Alignment.LEADING )
						.addComponent( ContentPanel,
								0, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE)
						.addGroup(
								layout.createParallelGroup(
										GroupLayout.Alignment.LEADING )
										.addComponent(
												bgPanel,
												0, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE) )
				);
		pack();
	}// </editor-fold>//GEN-END:initComponents


	/** choose look and feel; set disabled colors; set iconified length */
	private void setUiColors(
	) {
		Color disabledForeColor = Global.disabledForeColor;
		Color disabledBackColor = Global.disabledBackColor;
		try
		{
			UIManager.put( "ComboBox.disabledBackground", disabledBackColor );
			UIManager.put( "ComboBox.disabledForeground", disabledForeColor );
			UIManager.put( "CheckBox.disabledBackground", disabledBackColor );
			UIManager.put( "CheckBox.disabledForeground", disabledForeColor );
			UIManager.put( "TextField.disabledBackground", disabledBackColor );
			UIManager.put( "TextField.disabledForeground", disabledForeColor );
			UIManager.put( "TextField.inactiveForeground", disabledBackColor );
			UIManager.put( "TextField.inactiveForeground", disabledForeColor );
			UIManager.put( "TextArea.inactiveForeground", disabledBackColor );
			UIManager.put( "TextArea.inactiveForeground", disabledForeColor );
			// ¶ the next affect MsgSplash and DatetimeChooser
			UIManager.put( "FormattedTextField.inactiveForeground", disabledBackColor );
			UIManager.put( "FormattedTextField.inactiveForeground", disabledForeColor );
			// ¶ for flatlaf
			UIManager.put( "Table.consistentHomeEndKeyBehavior", false );

			String currentLaf = UIManager.getLookAndFeel().getClass().getName();
			if ( ! lookAndFeel.isEmpty() && ! currentLaf.equals( lookAndFeel ) )
				UIManager.setLookAndFeel( lookAndFeel );
		}
		catch ( Exception e )
		{
			Global.exceptionOut( "M.m unable to set ui manager info because ", e );
		}
		GraphicsEnvironment env = GraphicsEnvironment.getLocalGraphicsEnvironment();
		int iconfifiedFrameWidthToAccomodateLongTitles = 300;
		UIManager.put( "DesktopIcon.width", iconfifiedFrameWidthToAccomodateLongTitles );
		env.getAllFonts();
	}


	private void displayUIManagerColors()
	{
		List<String> colorKeys = new ArrayList<>();
		List<String> colorRgb = new ArrayList<>();
		Set<Entry<Object, Object>> entries = UIManager.getLookAndFeelDefaults()
				.entrySet();
		for ( Entry<Object, Object> entry : entries )
		{
			if ( entry.getKey().toString().contains( "disabled" ) )
				Global.lineOut( entry.getKey().toString() );
			if ( entry.getValue() instanceof Color )
			{
				Color curColor = (Color) entry.getValue();
				colorKeys.add( (String) entry.getKey() );
				colorRgb.add( curColor.getRed() + "," + curColor.getGreen()
						+ "," + curColor.getBlue() + "," );
			}
		}

		Collections.sort( colorKeys );
	}


	private void jcbMenuDebugActionPerformed(
			ActionEvent evt
	) {
		String command = evt.getActionCommand();

		if ( command == null || ! command.equals( cl ) )
		{
			Global.debugMode = jCheckBoxMenuItem1.isSelected();
			Global.debugLevel = ( Global.debugMode ) ? Level.INFO : Level.SEVERE;

			if ( Global.levelIsOkayFor( Level.INFO ) )
				Global.lineOut( "debugMode = " + Global.debugMode );
		}
		else
			// ¶ other debug dialog handled level already
			jCheckBoxMenuItem1.setSelected( Global.debugMode );

		Global.setMainTitle( new beanHR7020( Global.username ).getPersonDesc() );
	}

	private void jMenuItem2ActionPerformed(ActionEvent evt)
	{// GEN-FIRST:event_jMenuItem2ActionPerformed
		Global.setupDebugFile();
		Global.showDebugFile();
	}// GEN-LAST:event_jMenuItem2ActionPerformed

	private void initOeComponents()
	{

		setDefaultCloseOperation( WindowConstants.EXIT_ON_CLOSE );

		Global.maximize = true;
		menu1.setVisible( true );

		if ( Global.customIntegration )
		{
			new P_INIT().customIntegration();
		}
		else
		{
			new P_INIT().VISUAL_SHOP();
		}
		pack();
	}// </editor-fold>


	/** Decide which Errands apply for this session */
	private static  List<Errand>  gatherErrands(
			final List<WorxErrandProperties> errands
	) {
		List<Errand> chores = new varArray<>();
		if (!Global.getStartupProperties().getPolling().isPoll())
			return chores;
		if ( errands == null || errands.isEmpty() )
		{
			chores.add( new rise.handcode.email.PollEmails() );
			chores.add( new rise.jndi.DbCleanup() );
			chores.add( new rise.handcode.logging.Heartbeat() );
			chores.add( new rise.handcode.orders.PollHoldFolder() );
			chores.add( new rise.handcode.orders.GenerateCustomerReports() );
		}
		else
		{
			for ( WorxErrandProperties curErrand : errands )
			{
				switch ( curErrand.getName().trim() )
				{
					case PersistsClockFiles.ERRAND_NAME :
					{
						chores.add( new PersistsClockFiles() );
						break;
					}
					case "PollEmails" :
					{
						chores.add( new rise.handcode.email.PollEmails() );
						break;
					}
					case "AggregatesOrderMetrics" :
					{
						chores.add( new rise.handcode.logging.AggregatesOrderMetrics() );
						break;
					}
					case "Heartbeat" :
					{
						chores.add( new rise.handcode.logging.Heartbeat() );
						break;
					}
					case rise.jndi.DbBackup.ERRAND_NAME :
					{
						chores.add( new rise.jndi.DbBackup() );
						break;
					}
					case "DbCleanup" :
					{
						chores.add( new rise.jndi.DbCleanup() );
						break;
					}
					case rise.handcode.storedPrograms.PeriodicStoredProcedures.ERRAND_NAME :
					{
						chores.add( new rise.handcode.storedPrograms.PeriodicStoredProcedures() );
						break;
					}
					case "AdjustsHeadlessPolling" :
					{
						chores.add( new rise.handcode
								.serverInterface.AdjustsHeadlessPolling() );
						break;
					}
					case "PollHoldFolder" :
					{
						chores.add( new rise.handcode.orders.PollHoldFolder() );
						break;
					}
					case "GenerateCustomerReports" :
					{
						chores.add( new rise.handcode.orders.GenerateCustomerReports() );
						break;
					}
					case rise.handcode.logging.PoisonPill.ERRAND_NAME :
					{
						chores.add( new rise.handcode.logging.PoisonPill() );
						break;
					}
					case rise.handcode.attachments.FileCleanup.ERRAND_NAME :
					{
						chores.add( new rise.handcode.attachments.FileCleanup() );
						break;
					}
				}
			}
		}
		return chores;
	}


	/** Run errands at fixed intervals until Interrupted.
	 * @throws RuntimeException when preconditions aren't met for Errands */
	private static void runErrands(
			List<Errand> sessionTasks
	) {
		String here = cl +"re ";
		if ( sessionTasks == null || sessionTasks.isEmpty()
				|| ! Global.getStartupProperties().getPolling().isPoll())
		{
			Global.exceptionOut( here +"no Errands to run, quitting" );
			return;
		}
		List<Errand> unqualifiedTasks = new varArray<>();
		for ( Errand habit : sessionTasks )
		{
			if ( ! habit.preconditionsMet() )
			{
				Global.exceptionOut( "Environment isn't ready for"
						+ habit.getClass().getSimpleName() +". It needs "
						+ habit.descriptionOfPreconditions() );
				unqualifiedTasks.add(habit);
			}
		}
		for ( Errand habit : unqualifiedTasks )
			sessionTasks.remove(habit);

		try {
			long delayBetweenRuns = Math.round( pollingMinutes * minuteAsMillisec ); // millisec
			while ( true ) {
				for ( Errand habit : sessionTasks ) {
					try {
						Global.lineOut( here +"running "+ habit.toString(), Level.FINER );
						habit.execute();
					}
					catch ( Throwable everything ) {
						Global.exceptionOut(
								here +"Errand "+ habit.getClass().getSimpleName() +" didn't handle",
								everything );
						everything.printStackTrace();
					}
				}
				Global.lineOut( here +"idle time between errands at "+ Global.gNowAsLdt(), Level.FINER );
				synchronized( sessionTasks ) {
					sessionTasks.wait( delayBetweenRuns );
				}
				Global.getThreadLocalVars().close();
			}
		}
		catch ( InterruptedException ie ) {
			Global.exceptionOut( here +"Asked to quit", ie );
			for ( Errand habit : sessionTasks ) {
				habit.quit();
			}
		}
	}


	/** save properties to Global */
	private static void adopt(
			WorxProperties properties, boolean includeClient
	) {
		if ( properties == null )
			return;

		String here = cl +"a:p ";
		Global.guiMode = ! properties.isHeadless();

		if ( properties.getWorkflo().isMicroworxActive()
				&& ( properties.getAccessRegistryMQ() == null || properties.getSharedHash().isEmpty() ) )
			properties.getWorkflo().setMicroworxActive( false );

		if ( properties.getDatabase() != null ) {
			WorxDatasourceProperties dbProperties = properties.getDatabase();
			// DataSourcesEnum.MICROSOFT_SQL
			Global.setDatabaseType(dbProperties.getTypeDef());
			Global.dbServer = dbProperties.getIpAddress().toString();
			Global.dbName = dbProperties.getTargetName();
			Global.dbUser = dbProperties.getUser();
			Global.dbPass = dbProperties.getPass();

			if (dbProperties.getCollation()!=null)
				Global.dbCollation = dbProperties.getCollation();
			else
				Global.dbCollation = "";

			Global.timezoneForJdbc = ! dbProperties.getTimezone().isEmpty()
					? dbProperties.getTimezone() : ZoneId.systemDefault().getId();

			if ( Global.levelIsOkayFor( Level.FINEST ) )
				Global.lineOut( here +"using database in properties file : "
						+ dbProperties.getTypeDef().name() +" "
						+ dbProperties.getIpAddress() +" "
						+ dbProperties.getTargetName() +" "
						+" and so on" );
		}

		if ( properties.isWebSwing() )
			Global.sessionType = Startup.WEBSWING;

		try{
			Global.debugMode = properties.getDebug().isDebug();
			Global.debugIncludesSql = ! properties.getDebug().isSuppressSql();
			Global.debugLevel = Level.parse( properties.getDebug().getLevel() );
		}
		catch (Exception e)
		{
			if (properties.getDebug() != null)
				Global.lineOut("Level "+properties.getDebug().getLevel()+" is invalid. defaulting to FINER");
			else
				Global.lineOut("No debug properties found!");

			Global.debugLevel = Level.FINER;
		}

		Global.isShowRecordsOfAllSites = properties.getWorkflo().isShowRecordsOfAllSites();

		if (includeClient)
		{
			Global.customIntegration = properties.getWorkflo().isCustomIntegration();

			if ( properties.getMenu().isShowFlowMenuV3() ) {
				Global.mainMenuType = MenuType.FLOW_VERSION_3;
			}
			else if ( properties.getMenu().isShowFlowMenuCloudAutoplan() ) {
				Global.mainMenuType = MenuType.MAIN_MENU_CLOUD_AUTOPLAN;
			}
			else {
				Global.mainMenuType = MenuType.UNKNOWN;
			}

			Global.orderEntry = ! properties.getMenu().isMaintenance();
			Global.partMaintenance = properties.getMenu().isPartMaintenance();
			Global.erp = properties.getMenu().isErp();

			if ( ! Global.guiMode ) {
				Global.mainMenuType = MenuType.UNKNOWN;
				Global.orderEntry = false;
				Global.partMaintenance = false;
			}

			Global.setDebugFileMode(properties.getDebug().isUseFile());

			Global.backgroundOff = properties.getWorkflo().isDisableBackground();

			if (Global.backgroundOff)
				Global.backgroundPanel = new imagePanel( "", true, false);

			if (properties.isHeadless())
			{
				pollAdjustmentPort = properties.getPolling().getPort();
				pollingMinutes = properties.getPolling().getMinutes();
			}

			if ( properties.getWorkflo().getLookAndFeel() != null )
				lookAndFeel = properties.getWorkflo().getLookAndFeel();
		}
	}


	/** Convenience to toggle that menu, if conditions allow it. */
	public void setMenuVisibility(
			MenuType which
	) {
		setMenuVisibility( which, PopupBus.DisplayMode.RESOLVE );
	}


	public boolean allowedToSeeAnyMenu(
			beanHR7020 pPersonHR7020
	) {
		return ! pPersonHR7020.getIsHideMenu()
				|| ( pPersonHR7020.getIsHideMenu()
					&& pPersonHR7020.getLaunchBrowser().isEmpty()
					&& pPersonHR7020.getLaunchProductionBrowser().isEmpty() );

	}


	/** Change that menu's visibility to suit the effect, provided the user
	 * and startup permit it. Using displaymode's Resolve as 'toggle'. */
	public void setMenuVisibility(
			MenuType which, PopupBus.DisplayMode effect
	) {
		if ( ! Global.username.equals( Global.hrPerson.getPersonId() ) ) {
			Global.hrPerson.readData( Global.username );
		}

		JInternalFrame livingVersion = null;
		boolean startupAllowsShowing = true;
		boolean personAllowedSpecificMenu = false;

		switch ( which )
		{
			case ACCOUNTING :
			{
				livingVersion = accountingMenu;
				personAllowedSpecificMenu = Global.hrPerson.getIsShowAccountingMenu();
				break;
			}
			case ADMINISTRATION :
			case ADMINISTRATION_VERSION_3 :
			{
				if ( Global.mainMenuType == MenuType.FLOW_VERSION_3
						|| Global.mainMenuType == MenuType.MAIN_MENU_CLOUD_AUTOPLAN )
					livingVersion = adminPanelMenu;
				else
					livingVersion = menu1;

				personAllowedSpecificMenu = Global.hrPerson.getIsShowAdministrationMenu();
				break;
			}
			case BILLING :
			{
				livingVersion = billingMenu;
				personAllowedSpecificMenu = Global.hrPerson.getIsShowBillingMenu();
				break;
			}
			case CLOUD_MAIN_MENU : {
				hideAllMenus();
				livingVersion = mainMenuCloud;
				personAllowedSpecificMenu = true;
				break;
			}
			case FLOW_VERSION_3 :
			{
				livingVersion = flow2020Menu;
				personAllowedSpecificMenu = Global.mainMenuType == MenuType.FLOW_VERSION_3;
				startupAllowsShowing = Global.mainMenuType == MenuType.FLOW_VERSION_3;
				break;
			}
			case INITIAL :
			{
				hideAllMenus();

				if ( Global.mainMenuType == MenuType.FLOW_VERSION_3 ) {
					livingVersion = flow2020Menu;
				}
				else if ( Global.mainMenuType == MenuType.MAIN_MENU_CLOUD_AUTOPLAN ) {
					livingVersion = mainMenuAutoplan;
				}
				else {
					livingVersion = menu1;
				}

				personAllowedSpecificMenu = true;

				break;
			}
			case INVENTORY : {
				livingVersion = inventoryMenu;
				personAllowedSpecificMenu = true;
				break;
			}
			case MAIN_MENU_CLOUD_AUTOPLAN : {
				hideAllMenus();
				livingVersion = mainMenuAutoplan;
				personAllowedSpecificMenu = Global.mainMenuType == MenuType.MAIN_MENU_CLOUD_AUTOPLAN;
				break;
			}
			case PAINT :
			{
				livingVersion = paintMenu;
				personAllowedSpecificMenu = Global.hrPerson.getIsShowPaintShopMenu()
						&& FeatureCache.find.isEnabled(
								AaFeature.UI_MENU_PAINT );
				break;
			}
			case PLANNING : {
				livingVersion = planningMenu;
				personAllowedSpecificMenu = true;
				break;
			}
			case PRODUCTION :
			{
				livingVersion = productionMenu;
				personAllowedSpecificMenu = Global.hrPerson.getIsShowEquipmentLoads();
				break;
			}
			case REPORT :
			{
				livingVersion = reportMenu;
				personAllowedSpecificMenu = FeatureCache.find.isEnabled( AaFeature.UI_MENU_REPORTS );
				break;
			}
			case WORK_IN_PROGRESS :
			{
				livingVersion = woMenu1;
				personAllowedSpecificMenu = Global.hrPerson.getIsShowWorkOrderMenu();
				startupAllowsShowing = Global.erp;
				break;
			}
			case WORX :
			{
				livingVersion = worxMenu;
				personAllowedSpecificMenu = FeatureCache.find.isEnabled( AaFeature.UI_MENU_WORX_DEMO );
				break;
			}
			default :
			{
				throw new UnsupportedOperationException( "Main only contains known menus, not "+ which );
			}
		}

		if ( livingVersion != null )
		{
			boolean allowed = startupAllowsShowing && personAllowedSpecificMenu
					&& allowedToSeeAnyMenu( Global.hrPerson );

			if ( livingVersion.isIcon() )
			{
				try
				{
					livingVersion.setIcon( false );
				}
				catch ( PropertyVetoException pve )
				{
					Global.exceptionOut( cl +"smv can't de-icon menu", pve );
				}
			}

			if ( allowed && effect == PopupBus.DisplayMode.SHOWING )
				livingVersion.setVisible( true );
			else if ( allowed && effect == PopupBus.DisplayMode.RESOLVE )
				livingVersion.setVisible( ! livingVersion.isVisible() );
			else
				livingVersion.setVisible( false );

			if ( livingVersion.isVisible() )
				livingVersion.requestFocusInWindow();
		}
	}


	public LocalDateTime getWhenSessionStarted(
	) {
		return whenSessionStarted;
	}


	public void hideAllMenus(
	) {
		menu1.setVisible(
				false );
		accountingMenu.setVisible(
				false );
		mainMenuAutoplan.setVisible(
				false );
		productionMenu.setVisible(
				false );
		paintMenu.setVisible(
				false );
		planningMenu.setVisible(
				false );
		inventoryMenu.setVisible(
				false );
		billingMenu.setVisible(
				false );
		reportMenu.setVisible(
				false );
		worxMenu.setVisible(
				false );
		flow2020Menu.setVisible(
				false );
		mainMenuCloud.setVisible(
				false );
		inventoryMenuWire.setVisible(
				false );
		adminPanelMenu.setVisible(
				false );
		woMenu1.setVisible(
				false );
	}


	public void inflexiblyShowMenu(
			MenuType which
	) {
		JInternalFrame livingVersion = null;

		switch ( which )
		{
			case ADMINISTRATION : {
				if ( Global.mainMenuType == MenuType.FLOW_VERSION_3 )
					livingVersion = adminPanelMenu;
				else
					livingVersion = menu1;

				break;
			}
			case ACCOUNTING : {
				livingVersion = accountingMenu;
				break;
			}
			case BILLING : {
				livingVersion = billingMenu;
				break;
			}
			case CLOUD_MAIN_MENU : {
				livingVersion = mainMenuCloud;
				break;
			}
			case INITIAL : {
				if ( Global.mainMenuType == MenuType.FLOW_VERSION_3 )
					livingVersion = flow2020Menu;
				else if ( Global.mainMenuType == MenuType.MAIN_MENU_CLOUD_AUTOPLAN )
					livingVersion = mainMenuAutoplan;
				else
					livingVersion = menu1;

				break;
			}
			case INVENTORY : {
				livingVersion = inventoryMenu;

				break;
			}
			case MAIN_MENU_CLOUD_AUTOPLAN : {
				livingVersion = mainMenuAutoplan;
				break;
			}
			case PAINT : {
				livingVersion = paintMenu;
				break;
			}
			case PLANNING : {
				livingVersion = planningMenu;
				break;
			}
			case PRODUCTION : {
				livingVersion = productionMenu;
				break;
			}
			case REPORT : {
				livingVersion = reportMenu;
				break;
			}
			case WORK_IN_PROGRESS : {
				livingVersion = woMenu1;
				break;
			}
			case WORX : {
				livingVersion = worxMenu;
				break;
			}
			default : {
				throw new UnsupportedOperationException(
						"Main only contains known menus, not "+ which );
			}
		}

		if ( livingVersion != null )
		{
			if ( livingVersion.isIcon() )
			{
				try
				{
					livingVersion.setIcon( false );
				}
				catch ( PropertyVetoException pve )
				{
					Global.exceptionOut( cl +"smv can't icon menu", pve );
				}
			}

			livingVersion.setVisible( true );
			livingVersion.requestFocusInWindow();
		}
	}


	/** Determine the leftmost menus, which should be fully visible,
	 * and cascade the rest. */
	public void repositionMenus()
	{
		int xxOffset = firstMenuXxPosition,
				xxAmount = 25,
				yyOffset = aLittleBelowTheTop,
				yyAmount = 25;

		if ( Global.mainMenuType == MenuType.FLOW_VERSION_3 )
		{
			flow2020Menu.setLocation( xxOffset, yyOffset );
			mainMenuCloud.setLocation( xxOffset, yyOffset );
			xxOffset += xxAmount + flow2020Menu.getWidth();
			JInternalFrame[] remainingCascade = {
					adminPanelMenu,
					reportMenu,
					worxMenu,
					accountingMenu,
					productionMenu,
					paintMenu,
					planningMenu,
					inventoryMenu,
					billingMenu
			};

			// ¶ corner overlap the rest
			for ( JInternalFrame currMenu : remainingCascade )
				currMenu.setLocation( xxOffset, yyOffset );
		}
		else if ( Global.mainMenuType == MenuType.MAIN_MENU_CLOUD_AUTOPLAN )
		{
			mainMenuAutoplan.setLocation( xxOffset, yyOffset );
			xxOffset += xxAmount + mainMenuAutoplan.getWidth();
			JInternalFrame[] remainingCascade = {
					adminPanelMenu,
					reportMenu,
					worxMenu,
					accountingMenu,
					productionMenu,
					paintMenu,
					planningMenu,
					inventoryMenu,
					billingMenu
			};

			// ¶ corner overlap the rest
			for ( JInternalFrame currMenu : remainingCascade )
				currMenu.setLocation( xxOffset, yyOffset );
		}
		else
		{
			menu1.setLocation( xxOffset, yyOffset );
			xxOffset += xxAmount + menu1.getWidth();
			woMenu1.setLocation( xxOffset, yyOffset );
			xxOffset += xxAmount + woMenu1.getWidth();
			JInternalFrame[] remainingCascade = {
					accountingMenu,
					productionMenu,
					paintMenu,
					planningMenu,
					inventoryMenu,
					billingMenu,
					reportMenu,
					worxMenu,
					adminPanelMenu,
					flow2020Menu
			};

			// ¶ corner overlap the rest
			for ( JInternalFrame currMenu : remainingCascade )
			{
				currMenu.setLocation( xxOffset, yyOffset );
				xxOffset += xxAmount;
				yyOffset += yyAmount;
			}
		}

		SCREEN_CODE.ensureLoginFrameIsFocusedIfPresent();
	}


	public boolean showingBrowserFor(
			String browserModuleId, String browserTableId, String browserId
	) {
		for ( JInternalFrame visible : Global.mainFrame.getAllFrames() )
			if ( visible instanceof browserAll )
			{
				browserAll browser = (browserAll)visible;

				if ( browser.getBrowserModuleId().equals( browserModuleId )
						&& browser.getBrowserTableId().equals( browserTableId )
						&& browser.getBrowserId().equals( browserId ) )
					return true;
			}

		return false;
	}


	public void syncMenusWithSite(
	) {
		if ( Global.mainMenuType == MenuType.FLOW_VERSION_3 )
			flow2020Menu.syncWithSite();
	}


	public boolean closeAllBrowsersOf(
			String browserModuleId, String browserTableId, String browserId
	) {
		Collection<JInternalFrame> framesToClose = new ArrayList<>( 1 );
		for ( JInternalFrame visible : Global.mainFrame.getAllFrames() )
			if ( visible instanceof browserAll )
			{
				browserAll browser = (browserAll)visible;
				if ( browser.getBrowserModuleId().equals( browserModuleId )
						&& browser.getBrowserTableId().equals( browserTableId )
						&& browser.getBrowserId().equals( browserId ) )
					framesToClose.add( visible );
			}
		for ( JInternalFrame browser : framesToClose )
			SCREEN_CODE.removeScreenFromMainFrame( browser );
		return false;
	}


	/** Find property file in user's home folder and pull out the device guid.
	 * If that doesn't exist, write such a file with a guid. */
	public static String findOrGenDeviceId(
	) {
		final String here = cl +"fogdi ";
		final String devicePropertyKey = "deviceGuid";
		String deviceId = "";
		Path whereDeviceIs = Paths.get( locationOfDeviceFile );
		Path whereWorkfloFolderIs = whereDeviceIs.getParent();
		File workfloUserFolder = whereWorkfloFolderIs.toFile();

		try
		{
			beanHR7035 chanDevAuthHR7035 = new beanHR7035();

			if ( ! workfloUserFolder.exists() )
			{
				Files.createDirectory( whereWorkfloFolderIs );

				if ( Global.levelIsOkayFor( Level.FINEST ) )
					Global.lineOut( here +"created "+ whereWorkfloFolderIs );
			}
			File containsId = whereDeviceIs.toFile();

			if ( ! containsId.exists() )
			{
				String nowAsLocalDateTime = Global.gNowAsLdt().toString();
				chanDevAuthHR7035.setDeviceUid( nowAsLocalDateTime
							.substring( 0, Math.min( 23, nowAsLocalDateTime.length() ) )
						+"_"+ String.format( "%03d", new Random().nextInt( 999 ) ) );
				deviceId = chanDevAuthHR7035.getDeviceUid(); // ¶ avoiding width mismatch
				JSONObject jFile = new JSONObject();
				jFile.put( devicePropertyKey, deviceId );
				jFile.put( USER_SEC.deviceAuthenticationLeaseKey, new JSONObject() );

				String deviceFileContent = jFile.toString();
				Files.write( whereDeviceIs, deviceFileContent.getBytes() );

				if ( Global.levelIsOkayFor( Level.FINEST ) )
					Global.lineOut( here +"created "+ locationOfDeviceFile
							+" with device guid "+ deviceId );
			}
			else
			{
				String deviceFileContents = new String( Files.readAllBytes( whereDeviceIs ) );

				// if null blank, complain
				try {
					JSONObject jFile = new JSONObject( deviceFileContents );
					deviceId = jFile.optString( devicePropertyKey );

					if ( Global.levelIsOkayFor( Level.FINEST ) )
						Global.lineOut( here +"read own device guid "+ deviceId );

					int allowableLenOfDeviceGid = 30;

					if ( deviceId.length() > allowableLenOfDeviceGid )
					{
						deviceId = deviceId.substring( 0, allowableLenOfDeviceGid );
						jFile.put( devicePropertyKey, deviceId );
						String deviceFileContent = jFile.toString();
						Files.write( whereDeviceIs, deviceFileContent.getBytes() );

						if ( Global.levelIsOkayFor( Level.FINEST ) )
							Global.lineOut( here +"fixed long device guid to "+ deviceId );
					}
				}
				catch ( JSONException je )
				{
					Global.lineOut( here +"malformed json in device file"+ je, Level.FINE );
					// Improve extract method with above, but handle the two things to return
					String nowAsLocalDateTime = Global.gNowAsLdt().toString();
					chanDevAuthHR7035.setDeviceUid( nowAsLocalDateTime
							.substring( 0, Math.min( 23, nowAsLocalDateTime.length() ) )
							+"_"+ String.format( "%03d", new Random().nextInt( 999 ) ) );
					deviceId = chanDevAuthHR7035.getDeviceUid(); // ¶ avoiding width mismatch
					JSONObject jFile = new JSONObject();
					jFile.put( devicePropertyKey, deviceId );
					jFile.put( USER_SEC.deviceAuthenticationLeaseKey, new JSONObject() );
					String deviceFileContent = jFile.toString();
					Files.write( whereDeviceIs, deviceFileContent.getBytes() );

					if ( Global.levelIsOkayFor( Level.FINEST ) )
						Global.lineOut( here +"rewrote "+ locationOfDeviceFile
								+" with device guid "+ deviceId );
				}
			}
		}
		catch ( IOException ie )
		{
			Global.exceptionOut( here +"couldn't create user workflo folder or maybe file", ie );
		}
		return deviceId;
	}


	private void honorDesiredDebug(
			ActionEvent whoPressed
	) {
		String[] validLoggingLevels = {
				Level.OFF.getName(),
				Level.SEVERE.getName(),
				Level.WARNING.getName(),
				Level.INFO.getName(),
				Level.FINE.getName(),
				Level.FINER.getName(),
				Level.FINEST.getName()
		};
		JCheckBox cbDebugMode = new JCheckBox();
		JCheckBox cbIncludeSql = new JCheckBox();
		JComboBox<String> cxLevels = new JComboBox<>( validLoggingLevels );
		cbDebugMode.setSelected( Global.debugMode );
		cbIncludeSql.setSelected( Global.debugIncludesSql );
		cxLevels.setSelectedItem( Global.debugLevel.getName() );
		final int leftWidth = 100, rightWidth = 125;
		PanelService layoutFactory = new PanelService()
				.newCol( leftWidth ).newCol( rightWidth )
				.newRow()
				.addColToRow( new JLabel( "Debug" ) ).addColToRow(cbDebugMode)
				.addColToRow( new JLabel( "Show sql" )).addColToRow(cbIncludeSql)
				.addColToRow( new JLabel( "Level" ) ).addColToRow(cxLevels);
		JOptionPane builtDialog = new JOptionPane(
				layoutFactory.buildPanel(),
				JOptionPane.PLAIN_MESSAGE,
				JOptionPane.OK_CANCEL_OPTION
		);
		JDialog launcher = builtDialog.createDialog( "Info for group" );
		launcher.setVisible( true );

		if ( builtDialog.getValue() == null
				|| JOptionPane.OK_OPTION != ((int)builtDialog.getValue()) )
			return; // ¶ user closed frame

		Level chosen;
		try {
			chosen = Level.parse( (String) cxLevels.getSelectedItem() );
		} catch ( IllegalArgumentException e ) {
			chosen = Global.debugLevel; // ¶ unlikely
		}

		Global.debugLevel = chosen;
		Global.debugMode = cbDebugMode.isSelected();
		Global.debugIncludesSql = cbIncludeSql.isSelected();

		if ( chosen == Level.OFF || chosen == Level.SEVERE )
			Global.debugMode = false;

		jcbMenuDebugActionPerformed( new ActionEvent(
				whoPressed.getSource(), whoPressed.getID(), cl ) );
	}


	public static void setupBackend(
			WorxProperties properties
	) {
		setupBackend( properties, Optional.empty() );
	}


	public static void setupBackend(
			WorxProperties properties, Optional<Runnable> callback
	) {
		adopt(properties, false);
		Global.setStartupProperties(properties);

		//silence the output.  iirc, this is used for incertec since console output breaks whatever they are using for the java call
		final boolean staySilent = properties.isSilent();
		if (staySilent)
		{
			// ¶ expect streams to last the lifetime of the program, hence not closing them is not a resource leak
			System.setOut(new PrintStream(new NullOutputStream(), true));
			System.setErr(new PrintStream(new NullOutputStream(), true));
		}
		Runnable doAfterRegistration = new Runnable() {
			@Override
			public void run() {
				startClient(properties);
				if ( callback.isPresent() )
					callback.get().run();
			}
		};
		MicroworxConnector.setup( properties, doAfterRegistration );
	}


	public void startVisualRecurringErrands(
	) {
		final int millisecondsToRefreshFeatureCache = (int) minuteAsMillisec * 10;
		recurringVisualErrands.add( new Timer(
				millisecondsToRefreshFeatureCache,
				( ignoredEvent ) -> FeatureCache.find.refreshAll() ) );

		final int millisecondsToFlushFileLogs = (int) minuteAsMillisec;
		recurringVisualErrands.add( new Timer(
				millisecondsToFlushFileLogs,
				( ignoredEvent ) -> OffThreadFileWriter.log.flush() ) );

		for ( Timer errand : recurringVisualErrands )
			errand.start();
	}


	private static void startClient(
			WorxProperties properties
	) {
		if ( properties.isHeadless() )
		{
			closeSplashScreen();
			startHeadless(properties, true);
			/* alternatively, headless uses a no arg constructor,
			 is set up afterward and returns the properties from that */
			runErrands( gatherErrands( properties.getPolling().getErrands() ) );
		}
		else {
			try {
				SwingUtilities.invokeAndWait(new Runnable() {
					public void run() {
						if ( lookAndFeel.equals( SCREEN_CODE.LAF_CLASSPATH_FLATLAF ) )
							FlatLightLaf.setup();
						new Main(properties).setVisible(true);

					}
				});
			} catch (Throwable t) {
				try {
					boolean appendToFile = true;
					File out = new File("debug.txt");
					BufferedWriter wOut = new BufferedWriter(
							new OutputStreamWriter(
									new FileOutputStream(out, appendToFile)));
					wOut.write(new java.util.Date().toString()
							+ " Error on startup: " + t.getMessage() + "\t" + t);
					for (StackTraceElement stackLine : t.getStackTrace())
						wOut.write(stackLine.getClassName() + ":" + stackLine.getMethodName()
								+ " - line " + stackLine.getLineNumber() + "\r\n");
					wOut.flush();
					wOut.close();
				} catch (Throwable e) {
					Global.exceptionOut(
							"Couldn't log error " + t.toString()
									+ "\n compounded with error ", e);
				}
				Global.exceptionOut("Problem starting up ", t);
				t.printStackTrace();
				System.exit(ERROR);
			}
		}
	}


	/** Ensure headless clients close the splash image */
	private static void closeSplashScreen()
	{
		if ( java.awt.GraphicsEnvironment.isHeadless() )
			return;
		final java.awt.SplashScreen startupImage
				= java.awt.SplashScreen.getSplashScreen();
		if ( startupImage != null )
		{
			// ¶ avoid showing the startup image entire headless lifetime
			try
			{
				startupImage.close();
			}
			catch ( IllegalStateException ise )
			{
				// ¶ that's fine, it's already been closed somehow
			}
		}
	}


	public static int getStaticPollingPort()
	{
		return pollAdjustmentPort;
	}

	public static void setStaticPollingPort( int port )
	{
		pollAdjustmentPort = port; // ¶ yngni
	}


	private void reportKeyCommands(
	) {
		StringBuilder keyCommandText = new StringBuilder(
				200 );

		keyCommandText
				.append(
						"Browser\n-----------\n" )
				.append(
						"ctrl " )
				.append(
						KeyboardMap.map.mnemonic(
								KeyPressIntention.SWITCH_TAB_TOOLBAR ) )
				.append(
						" - tool buttons\n" )
				.append(
						"ctrl " )
				.append(
						KeyboardMap.map.mnemonic(
								KeyPressIntention.SWITCH_TAB_FIND ) )
				.append(
						" - filter\n" );
		keyCommandText
				.append(
						"ctrl " )
				.append(
						KeyboardMap.map.mnemonic(
								KeyPressIntention.NOTES_OF_RECORD ) )
				.append(
						" - notes for record\n" )
				.append(
						"ctrl " )
				.append(
						KeyboardMap.map.mnemonic(
								KeyPressIntention.SWITCH_TAB_SUMMARY ) )
				.append(
						" - summary\n" );
		keyCommandText
				.append(
						"ctrl " )
				.append(
						KeyboardMap.map.mnemonic(
								KeyPressIntention.SWITCH_TAB_BROWSER_TOOLS ) )
				.append(
						" - browser settings\n" )
				.append(
						"ctrl " )
				.append(
						KeyboardMap.map.mnemonic(
								KeyPressIntention.CLEAR_SELECTION ) )
				.append(
						" - clear selection\n" );
		keyCommandText
				.append(
						"ctrl " )
				.append(
						KeyboardMap.map.mnemonic(
								KeyPressIntention.REPEAT_QUERY_WITH_INDEX_ENTIRE ) )
				.append(
						" - entire index\n" )
				.append(
						"ctrl " )
				.append(
						KeyboardMap.map.mnemonic(
								KeyPressIntention.CLOSE_EDITOR ) )
				.append(
						" - close browser\n" );

		notesEditor showsCommands = new notesEditor();
		showsCommands.setTitle(
				"Keyboard input" );
		showsCommands.setText(
				keyCommandText.toString() );
		SCREEN_CODE.addScreenToMainFrame( showsCommands );
	}


	private void reportLibraryLicenses(
	) {
		String licensesUsedByDependencies = DeduplicatesDependencyLicenses.fromRiseFolderFormattedByLicense();

		if ( licensesUsedByDependencies.isEmpty() ) {
			SCREEN_CODE.showInfoDialog(
					"Using fallback method",
					"For up to date reply, fill "+ DeduplicatesDependencyLicenses.saysPathToLicenseJsonFolder );

			licensesUsedByDependencies += "Apache v2.0\n-----------\n" +
					"com.github.doyaaaaaken:kotlin-csv-jvm:1.4.0\n"+
					"com.hierynomus:smbj\n" +
					"commons-collections:commons-collections\n" +
					"commons-io:commons-io\n" +
					"commons-cli:commons-cli\n" +
					"io.github.microutils:kotlin-logging\n" +
					"net.sf.barcode4j:barcode4j\n" +
					"org.apache.commons:commons-lang3\n" +
					"org.apache.pdfbox:pdfbox-app\n" +
					"org.imgscalr:imgscalr-lib\n" +
					"org.jetbrains.kotlin:kotlin-reflect\n" +
					"org.jetbrains.kotlinx:kotlinx-serialization-runtime\n" +
					"org.jetbrains.kotlin:kotlin-stdlib-jdk8\n" +
					"org.jetbrains.kotlinx:kotlinx-coroutines-core\n" +
					"org.netbeans.external:AbsoluteLayout\n" +
					"org.springframework.amqp:spring-rabbit\n" +
					"\n";
			licensesUsedByDependencies += "BSD (2-Clause)\n--------------\n" +
					"com.jgoodies:looks\n" +
					"\n" +
					"Eclipse Public v1.0\n-------------------\n" +
					"junit:junit\n" +
					"\n" +
					"Eclipse Public v2.0\n-------------------\n" +
					"javax.ws.rs:javax.ws.rs-api\n" +
					"\n" +
					"Gnu Public v2.0 + Classpath Exception || Common Development and Distribution v1.0\n" +
					"---------------------------------------------------------------------------------\n" +
					"com.sun.mail:javax.mail\n" +
					"mysql:mysql-connector-java\n" +
					"\n";
			licensesUsedByDependencies += "JSON v1.0\n---------\n" +
					"org.json:json\n" +
					"\n" +
					"Lesser Gnu Public v(latest)\n---------------------------\n" +
					"com.toedter:jcalendar\n" +
					"net.sourceforge.jexcelapi:jxl\n" +
					"net.sourceforge.jtds:jtds\n" +
					"org.beanshell:bsh\n" +
					"org.jdesktop:beansbinding\n" +
					"\n" +
					"MIT v1.0\n--------\n" +
					"com.microsoft.sqlserver:mssql-jdbc\n" +
					"free 3of9 barcode font - Paul A LeBlanc\n" +
					"org.slf4j:slf4j-api\n" +
					"\n";
			licensesUsedByDependencies += "(transitively)\n\n" +
					"Apache v2.0\n-----------\n" +
					"io.github.microutils:kotlin-logging\n" +
					"io.ktor:ktor-client-apache\n" +
					"io.ktor:ktor-client-jackson\n" +
					"io.ktor:ktor-client-json" +
					"org.jooq:jooq\n" +
					"\n" +
					"Eclipse Public v1.0\n-------------------\n" +
					"org.eclipse.birt.runtime:org.eclipse.birt.runtime\n";
		}

		notesEditor showsLicenses = new notesEditor();
		showsLicenses.setTitle(
				"Libraries used" );
		showsLicenses.setText(
				licensesUsedByDependencies );
		SCREEN_CODE.addScreenToMainFrame(
				showsLicenses );
		ReportServices.openPdf(
				"rise/licenses" );
	}


	public static double getPollingMinutes()
	{
		return pollingMinutes;
	}


	public static void setPollingMinutes( double pollingMinutes )
	{
		Main.pollingMinutes = pollingMinutes;
	}


	/** Initializes and lays out the frame menu and menu items. */
	private void initFrameMenu(
	) {
		jMenuBar = new JMenuBar();
		jmOptionsMenu = new JMenu();
		jmTrackMenu = new JMenu();
		jCheckBoxMenuItem1 = new JCheckBoxMenuItem();
		miShowFile = new JMenuItem();
		JMenuItem miShowLicenses = new JMenuItem();
		JMenuItem miToChangeLogLevel = new JMenuItem();
		JMenu jmGroupUser = new JMenu();
		JMenuItem miLogin = new JMenuItem();
		JMenuItem miLogout = new JMenuItem();
		JMenuItem miKeyboard = new JMenuItem();
		JMenuItem miGarbageCollect = new JMenuItem();
		JMenuItem miConsoleTest = new JMenuItem();
		JMenuItem miShowConsole = new JMenuItem();
		JMenuItem miShowJarManifest = new JMenuItem();
		JMenuItem miShowOutput = new JMenuItem();
		JMenuItem miShowSubscription = new JMenuItem();

		jmGroupUser.setText( "Session" );
		miLogin.setText( "Login" );
		miLogout.setText( "Logout" );

		jmGroupUser.add( miLogin );
		jmGroupUser.add( miLogout );

		jMenuBar.add( jmGroupUser );

		jmOptionsMenu.setText( "Options" );

		jCheckBoxMenuItem1.setSelected( Global.debugMode );
		jCheckBoxMenuItem1.setText( "Debug Mode" );

		jmOptionsMenu.add( jCheckBoxMenuItem1 );

		JCheckBoxMenuItem miChangesSiteFilter = new JCheckBoxMenuItem(
				"Show all sites", Global.isShowRecordsOfAllSites );
		jmOptionsMenu.add( miChangesSiteFilter );

		miToChangeLogLevel.setText( "Change log level" );
		jmOptionsMenu.add( miToChangeLogLevel );

		miShowOutput.setText( "Debug output" );
		jmOptionsMenu.add( miShowOutput );

		miShowFile.setText( "View Debug File" );
		miShowFile.setToolTipText( "" );
		jmOptionsMenu.add( miShowFile );

		miGarbageCollect.setText( "Garbage Collect" );
		jmOptionsMenu.add( miGarbageCollect );

		miConsoleTest.setText( "Log Response" );
		jmOptionsMenu.add( miConsoleTest );

		miShowConsole.setText( "Show Console" );
		jmOptionsMenu.add( miShowConsole );

		miShowSubscription.setText( "Subscription" );
		jmOptionsMenu.add( miShowSubscription );

		miKeyboard.setText( "Key Help" );
		jmOptionsMenu.add( miKeyboard );

		miShowLicenses.setText( "Licenses" );
		jmOptionsMenu.add( miShowLicenses );

		miShowJarManifest.setText( "Jar version" );
		jmOptionsMenu.add( miShowJarManifest );


		jMenuBar.add( jmOptionsMenu );

		jmTrackMenu.setText( "Clock" );
		JMenuItem miTrackUtil = new JMenuItem();
		miTrackUtil.setText( "Track Util" );
		jmTrackMenu.add( miTrackUtil );

		if ( FeatureCache.find.isEnabled( AaFeature.BEYCUBE_TIME_TRACKING ) )
			jMenuBar.add( jmTrackMenu );

		ActionListener handlesMenuItems = new ActionListener()
		{
			@Override
			public void actionPerformed(
					ActionEvent evt
			) {
				Object initiatingComponent = evt.getSource();
				if ( initiatingComponent.equals( jCheckBoxMenuItem1 ) )
					jcbMenuDebugActionPerformed( evt );
				else if ( initiatingComponent.equals( miChangesSiteFilter ) )
				{
					Global.isShowRecordsOfAllSites = miChangesSiteFilter.isSelected();
					if ( Global.levelIsOkayFor( Level.INFO ) )
						Global.lineOut( cl +"ic isroas = "+ Global.isShowRecordsOfAllSites );
				}
				else if ( initiatingComponent.equals( miToChangeLogLevel ) )
					honorDesiredDebug( evt );
				else if ( initiatingComponent.equals( miGarbageCollect ) )
					Global.collectGarbage();
				else if ( initiatingComponent.equals( miShowFile ) )
					jMenuItem2ActionPerformed( evt );
				else if ( initiatingComponent.equals( miShowConsole ) )
					Global.momLog.showConsolePanel();
				else if ( initiatingComponent.equals( miConsoleTest ) ) {
					Global.lineOut(
							"\n\n\n" );
					Global.momLog.logConsoleMessage(
							"It's a test" );
					if ( Global.levelIsOkayFor(
							Level.FINEST ) ) {
						Global.writeToEntireSessionLog(
								"Person pressed console test of Main" ); }
				}
				else if ( initiatingComponent.equals( miShowLicenses ) )
					reportLibraryLicenses();
				else if ( initiatingComponent.equals( miLogin ) )
					SCREEN_CODE.addScreenToMainFrame( new editHR7020LOGINS() );
				else if ( initiatingComponent.equals( miLogout ) )
					new USER_SEC().LOGOUT();
				else if ( initiatingComponent.equals( miKeyboard ) )
					reportKeyCommands();
				else if ( initiatingComponent.equals( miShowSubscription ) )
					SCREEN_CODE.offerToRenewSubscription();
				else if ( initiatingComponent.equals( miShowOutput ) )
				{
					DebugOut output = new DebugOut( Global.getMainFrame(), Global.username, false );
					output.pr( RoughProfiler.retrieveAndRemoveAllDebuggingOutput() );
				}
				else if ( initiatingComponent.equals( miShowJarManifest ) )
					showJarManifest();
				else if ( initiatingComponent.equals( miTrackUtil ) )
					TimeTrackUI.trackUI.setVisible(true);

				else
					Global.lineOut( cl +"ic huh ?" );
			}
		};
		jCheckBoxMenuItem1.addActionListener( handlesMenuItems );
		miChangesSiteFilter.addActionListener( handlesMenuItems );
		miConsoleTest.addActionListener( handlesMenuItems );
		miGarbageCollect.addActionListener( handlesMenuItems );
		miKeyboard.addActionListener( handlesMenuItems );
		miLogin.addActionListener( handlesMenuItems );
		miLogout.addActionListener( handlesMenuItems );
		miShowConsole.addActionListener( handlesMenuItems );
		miShowFile.addActionListener( handlesMenuItems );
		miShowLicenses.addActionListener( handlesMenuItems );
		miShowSubscription.addActionListener( handlesMenuItems );
		miToChangeLogLevel.addActionListener( handlesMenuItems );
		miShowOutput.addActionListener( handlesMenuItems );
		miShowJarManifest.addActionListener( handlesMenuItems );
		miTrackUtil.addActionListener( handlesMenuItems );

		setJMenuBar( jMenuBar );

		jMenuBar.setName("main menubar");
	}


	private void initializeCaches(
	) {
		ColorCache.find.initialize();
		DimensionCache.find.initialize();
		IconCache.find.initialize();
		KeyboardMap.map.initialize();
	}


	/** Visually presents the (first) version and time of the jar manifest. */
	private void showJarManifest(
	) {
		StringBuilder description = new StringBuilder();
		final String manifestKeyBuildRevision = "Build-Revision", manifestKeyBuildTime = "Built-When";
		try {
			Enumeration<URL> resources = getClass().getClassLoader().getResources( "META-INF/MANIFEST.MF" );
			while (resources.hasMoreElements()) {
				Manifest manifest = new Manifest( resources.nextElement().openStream() );
				Attributes jarManifestAttributes = manifest.getMainAttributes();

				String maybeManifestBuildRevision = jarManifestAttributes.getValue( manifestKeyBuildRevision );
				if ( maybeManifestBuildRevision != null )
					description.append( maybeManifestBuildRevision );

				String maybeManifestBuildTime = jarManifestAttributes.getValue( manifestKeyBuildTime );
				if ( maybeManifestBuildTime != null )
					description.append( "\n" ).append( maybeManifestBuildTime );

				if ( description.length() > 0 ) {
					Global.lineOut( description.toString() );
					break;
				}
			}
		}
		catch ( IOException ie ) {
			description = new StringBuilder( "Problem reading jar manifest : " + ie );
		}

		SCREEN_CODE.showInfoDialog( "Jar version", description.toString(), AaDialogContent.TYPICAL_OK );
	}



	// Variables declaration - do not modify//GEN-BEGIN:variables
	private JCheckBoxMenuItem	jCheckBoxMenuItem1;
	private JDesktopPane		jDesktopPane1= new JDesktopPane();
	private JMenu jmOptionsMenu;
	private JMenu jmTrackMenu;
	private JMenuBar jMenuBar;
	private JMenuItem miShowFile;
	private Menu						menu1;
	private WoMenu						woMenu1;
	private AccountingMenu accountingMenu;
	private AutoplanMenu mainMenuAutoplan;
	private BillingMenu billingMenu;
	private Cloud1 mainMenuCloud;
	private InventoryMenu inventoryMenu;
	private ProductionMenu productionMenu;
	private PaintMenu paintMenu;
	private PlanningMenu planningMenu;
	private ReportMenu reportMenu;
	private SpoolInventoryMenu inventoryMenuWire;
	/** iot */
	private WorxMenu worxMenu;
	private AdministrationMenu adminPanelMenu;
	private Workflow3 flow2020Menu;
	private JPanel StatusBar = new JPanel();//AZJFRM1A.700
	// End of variables declaration//GEN-END:variables

}































