
/* © beyondRelations, LLC */

package rise;
import java.util.regex.Pattern;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.font.FontRenderContext;
import java.beans.PropertyChangeListener;
import java.io.BufferedWriter;
import java.io.File;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import javax.swing.*;
import javax.swing.event.MenuDragMouseListener;

import com.beyondrelations.microworx.core.model.interfaces.DataSourcesEnum;
import com.beyondrelations.microworx.core.model.interfaces.WorxDatasourceProperties;
import com.beyondrelations.microworx.core.model.interfaces.WorxProperties;
import com.beyondrelations.microworx.core.servlet.model.BirtRenderer;
import com.beyondrelations.render.birt.BirtFrame;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import rise.handcode.INTERPRET;
import rise.handcode.MfPartServices;
import rise.handcode.SCREEN_CODE;
import rise.handcode.USER_SEC;
import rise.handcode.getKey;
import rise.handcode.logging.PlanningLogger;
import rise.handcode.logging.RoughProfiler;
import rise.handcode.reports.ProxyForBirtDependencies;
import rise.handcode.reports.RunReportQueue;
import rise.handcode.screenServices.*;
import rise.handcode.serverInterface.MicroworxResponse;
import rise.handcode.serverInterface.PrintingResponseManager;
import rise.handcode.serverInterface.ScreenServerResponseConsole;
import rise.handcode.tracking.TimeClock;
import rise.handcode.view.WindowEscrow;
import rise.jndi.*;
import rise.model.AA.AaFeature;
import rise.model.BrBean;
import rise.model.Startup;
import rise.services.AdjustsTime;
import rise.services.FormatsDecimals;
import rise.services.ThreadLocalVariables;
import rise.services.TransformsText;
import rise.services.FeatureCache;
import rise.services.fileIO;
import rise.view.BrFrame;
import rise.view.ColorCache;
import rise.view.FontCache;
import rise.view.MenuType;


/** A static clearinghouse for connection, common save area,
 * text transformation, and various functions. */
public class Global
{

	public static final String KEY_TIMESTAMP = "timeStamp", KEY_DATESTAMP = "dateStampYMD";

	public static int numberOfSegmentsForStatus=1;

	public static boolean					backgroundOff		= false;
	public static boolean					customIntegration	= false;
	public static boolean					debugMode			= false;
	public static Level debugLevel = Level.INFO;
	public static boolean debugIncludesSql = true;
	public static boolean guiMode = true;
	public static Startup sessionType = Startup.UNKNOWN;

	public static fileIO					fileUtil				= new fileIO();

	public static final String MASTER_ID = "MASTER";
	private static BufferedWriter	queryOutput;
	private boolean							writeQuery			= false;
	public static String queryOutputFile = "";
	public static String					username			= USER_SEC.fallbackUserId;
	public static String					userGroup			= USER_SEC.SECURITY_LEVEL_LOWEST;
	public static String					userLevel			= "1";
	public static String					userLocation		= MASTER_ID;
	public static boolean					isUserAccountManager= false;
	public static String sessionSiteId = "";
	public static boolean					partMaintenance		= false;
	public static boolean isShowRecordsOfAllSites = true;

	public String							autoPlanId			= "";
	public static final int						fontSize			= 11;
	public static final Font screenLayoutFont = FontCache.find.with( "Tahoma", Font.PLAIN, Global.fontSize );
	public static final int						fontWidth			= 8;
	public static final int						fontHeight			= 19;
	public static boolean					maximize			= true;

	private static Map< String, BrFrame> intermediaryPlanScreens = new HashMap<>();

	public static beanAll					currentEditorBean;
	public static browserAll				currentBrowserAll;
	public static varArray					currentSelectedKeys	= new varArray();
	public static String					currentBrowser		= "";
	public static String					resourcePath		= "rise/resources/";

	public static readXML					readXML				= new readXML();

	public static boolean					debugFileMode	= false;
	static String					debugFile		= "";
	static boolean					outputOpened	= false;
	static PrintStream debugFileStream;

	public static String					newLine				= System.getProperty( "line.separator" );

	public static String[] FilterValues = new String[ 99 ];

	public static boolean					erp					= false;
	public static boolean					production			= false;
	public static boolean					orderEntry			= false;
	public static MenuType mainMenuType = MenuType.FLOW_VERSION_3;
	public static int						x					= 0;
	public static JDesktopPane	mainFrame;
	public static Main					mainWindow			= null;

	private static Map<Long,ThreadLocalVariables> threadVars = new ConcurrentHashMap<>();

	public static autoPlanFrameList			frames;

	public static beanAZ1001				tables;
	public static beanAZ1002				fields;
	public static beanAll allFieldAZ1002;
	public static beanMF4000 settings;
	public static beanHR7020				hrPerson;

	private static ConnectionPool connector;

	private static Map<String, String> 	sqlNameCache = new HashMap<>(1200);

	public static Map<String, BrFrame> 	partScreensPlanned = new HashMap<>();

	private static int					sessionId		= 0;
	// ¶ globals used in passing to ap
	public static String					planSequence		= "0";
	public static String					passedSequence		= "",
			passedCustomer = "", passedPart = "", passedPartType = "",
			passedMaterial = "", passedMaterialCondition = "",
			passedOrder = "";
	public static String dbUser = "",
			dbPass = "",
			dbName = "",
			dbServer = "",
			dbCollation = "",
			timezoneForJdbc = "";
	public static String deviceGuid = "";
	public static imagePanel				headerImage;
	public static String					headerImageString	= "";
	public static boolean					headerImageInJar	= false;
	final static String						cl					= "G.";

	private static Log							log;
	public static BirtRenderer bLaunch;
	private static boolean					dbVendorIsMs		= true;
	public static rise.jndi.VendorSql		sqlSyntax;
	private static boolean validSubscription = true;
	private static ScriptEngine scriptInterpreter
			= new ScriptEngineManager().getEngineByName( "JavaScript" );
	public static FormatsDecimals numberToString = new FormatsDecimals();
	public static WindowEscrow windowEscrow = new WindowEscrow();
	private static String lastTimeStamp = "";

	static boolean stackContactFailed = false;
	public static varArray<String> serverSubscriptionIdList= new varArray<>();
	public static varArray<MicroworxResponse> displayedResponses= new varArray<>();
	public static ScreenServerResponseConsole momLog;

	public static PrintingResponseManager printingManager = new PrintingResponseManager();
	public static imagePanel				backgroundPanel;
	public static varArray<javax.swing.JLabel> StatusLabels = new varArray<>();
	public static varArray<javax.swing.JLabel> ClockLabels = new varArray<>();

	public static Color disabledForeColor = ColorCache.find.with( 40, 50, 60 );
	public static Color disabledBackColor = ColorCache.find.with( 225, 235, 240 );
	public static Color disabledColor = ColorCache.find.with( 40, 50, 60 );

	private static BasicDialog blankModalDialog = null;

	private static WorxProperties startupProperties;


	public static String getDatabaseCollation(
	) {
		return dbCollation;
	}


	public static Boolean isLinuxContext(
	) {
		return System.getProperty("os.name").contains("Linux")
				|| ( ! System.getProperty("os.name").startsWith( "Windows" )
					&& getStartupProperties() != null
					&& getStartupProperties().isHeadless() );
	}


	public static boolean readSettings(
	) {
		if ( settings == null ) {
			return false;
		}

		if ( settings.getSettingsId().isEmpty() ) {
			settings.setSettingsId(
					MASTER_ID );
		}

		return settings.readData(
				settings.getSettingsId() );
	}


	public static BasicDialog getBlankModalDialog()
	{
		if (blankModalDialog == null)
			blankModalDialog = new BasicDialog(
				new JFrame(), true );
		return blankModalDialog;
	}


	public static void addIntermediaryPlanScreenToCloseLater(
			String planKey, BrFrame screenToClose
	) {
		if (hasPlanScreenInEscrow(planKey))
			intermediaryPlanScreens.remove(planKey);
		intermediaryPlanScreens.put( planKey, screenToClose );
	}


	public static boolean hasPlanScreenInEscrow( String planId )
	{
		return intermediaryPlanScreens.containsKey( planId );
	}


	public static void closeIntermediaryPlanScreen(String planKey)
	{
		if (intermediaryPlanScreens.containsKey(planKey))
		{
			SCREEN_CODE.removeScreenFromMainFrame(intermediaryPlanScreens.get(planKey));
			intermediaryPlanScreens.remove(planKey);
		}
	}


	public static Container getMainFrameParent(
	) {
		return mainFrame.getParent();
	}

	public static JDesktopPane getMainFrame(
	) {
		return mainFrame;
	}


	public static List<Component> getAllComponents(
			final Container c
	) {
	    Component[] comps = c.getComponents();
	    List<Component> compList = new ArrayList<Component>();
	    for (Component comp : comps) {
	        compList.add(comp);
	        if (comp instanceof Container)
	            compList.addAll(getAllComponents((Container) comp));
	    }
	    return compList;
	}


	public static void cleanScreen(
			JInternalFrame editScreen
	) {
		for (Component curComponent : getAllComponents(editScreen))
		{
			for (java.awt.event.FocusListener curFocusListener : curComponent.getFocusListeners())
				curComponent.removeFocusListener(curFocusListener);

			for (java.awt.event.ComponentListener curComponentListener : curComponent.getComponentListeners())
				curComponent.removeComponentListener(curComponentListener);

			for (java.awt.event.MouseListener curMouseListener : curComponent.getMouseListeners())
				curComponent.removeMouseListener(curMouseListener);

			for (java.awt.event.KeyListener curKeyListener : curComponent.getKeyListeners())
				curComponent.removeKeyListener(curKeyListener);

			for (PropertyChangeListener curPropertyChange : curComponent.getPropertyChangeListeners())
				curComponent.removePropertyChangeListener(curPropertyChange);

			if (curComponent instanceof JMenuItem)
			{
				JMenuItem curMenuItem=(JMenuItem) curComponent;

				for (MenuDragMouseListener curDragListener : curMenuItem.getMenuDragMouseListeners())
					curMenuItem.removeMenuDragMouseListener(curDragListener);
			}
			else if (curComponent instanceof javax.swing.JButton)
			{
				javax.swing.JButton curButton=(javax.swing.JButton) curComponent;

				for (ActionListener curActionListener : curButton.getActionListeners())
					curButton.removeActionListener(curActionListener);
			}
			else if( curComponent instanceof JTextField)
			{
				JTextField curTextField=(JTextField) curComponent;
				curTextField.setCaret(null);

				for (javax.swing.event.CaretListener curCaretListener : curTextField.getCaretListeners())
					curTextField.removeCaretListener(curCaretListener);

				for (java.awt.event.ContainerListener curContainerListener : curTextField.getContainerListeners())
					curTextField.removeContainerListener(curContainerListener);
			}
			else if (curComponent instanceof javax.swing.JMenuBar) {
				JMenuBar curMenuBar = (JMenuBar) curComponent;
				curMenuBar.removeAll();
			}
			else if ( curComponent instanceof imagePanel )
			{
				imagePanel hasPic = (imagePanel)curComponent;
				hasPic.dispose();
			}
		}

		editScreen.setJMenuBar(null);
		editScreen.removeAll();

		try {
			editScreen.setIcon( true );
			editScreen.setClosed( true );
		}
		catch (Exception e){
			//
		}

		KeyboardFocusManager.getCurrentKeyboardFocusManager().clearGlobalFocusOwner();
	}


	public static void removeFrame(
			JInternalFrame editScreen
	) {
		mainFrame.remove( editScreen );
		mainFrame.revalidate();
	}


	public static autoPlanBeanList beans()
	{
		return getThreadLocalVars().getDataBeans();
	}


	public static void removeSavedThreadLocalVars(
			ThreadLocalVariables pVars
	) {
		long threadId = Thread.currentThread().getId(); // ASK is this prototype code ? does it have a side-effect ?
		threadVars.remove(pVars.getThreadId());
	}


	public static void useSavedThreadLocalVars(
			ThreadLocalVariables pVars
	) {
		long threadId = Thread.currentThread().getId();
		pVars.setThreadId(threadId);
		threadVars.put(threadId,pVars);
	}


	public static ThreadLocalVariables getThreadLocalVars()
	{
		long threadId = Thread.currentThread().getId();
		return getThreadLocalVars(threadId);
	}


	public static ThreadLocalVariables getThreadLocalVars(
			long pThreadId
	) {
		if ( ! threadVars.containsKey( pThreadId ) )
		{
			ThreadLocalVariables newSpace = new ThreadLocalVariables();
			threadVars.put(pThreadId,newSpace);
			newSpace.initThread();
		}
		return threadVars.get(pThreadId);
	}


	private static void initThreadLocalVars()
	{
		//this code will cause the thread var to init twice... could be improved
		ThreadLocalVariables threadSpace = getThreadLocalVars();
		threadSpace.initThread();
	}


	/** prefer beans()
	@return static beans
	*/
	@Deprecated
	public static autoPlanBeanList getThreadDataBeans(
	) {
		return beans();
	}


	/** Run on startup and every login */
	public static void initGlobal(
	) {
		if ( sqlSyntax == null )
			sqlSyntax = dbVendorIsMs ? new SqlServerSubstitutes() : new MySqlSubstitutes();

		int jndiType = dbVendorIsMs ? ConnectionPool.MICROSOFT_SQL : ConnectionPool.MY_SQL;

		if ( settings == null )
			settings = new beanMF4000();

		settings.padData();

		initThreadLocalVars();

		connector = new ConnectionPool( jndiType, dbServer, dbName, dbUser, dbPass );

		tables = new beanAZ1001();
		fields = new beanAZ1002();
		hrPerson = new beanHR7020();

		allFieldAZ1002 = new beanAll( "AZ", "1002" );

		prepGetSqlName();
		Global.readSettings();
		ensureStartupDataIntegrity();
		initLog4J();
		initGuiElements();
		momLog = new ScreenServerResponseConsole();
		momLog.initFrameComponents();

		validSubscription = new USER_SEC().checkSubscription( false );
		numberToString.ensureZeroPrecisionPeriodReflectsFeature();

		if ( bLaunch == null )
			startBirtFramework();

		RunReportQueue.instance.startQueue();

		if ( sessionType.isVisual() )
		{
			try {
				JTextField exampleTextSize = new JTextField(20);
				exampleTextSize.setFont(screenLayoutFont);

				FontRenderContext frc = new FontRenderContext(screenLayoutFont.getTransform(),true,true);

				double estWidth = (screenLayoutFont.getStringBounds("aBcDeFgHiJkLmNoPqRsTuVwXyZ0123",frc).getWidth()/30);
				double estHeight = (screenLayoutFont.getStringBounds("|",frc).getHeight());

				if ( levelIsOkayFor( Level.FINEST ) )
					lineOut("estimated font size w"+estWidth+",h"+estHeight +"\ngrid size set to w"+fontWidth+",h"+fontHeight);
			}
			catch(Exception e)
			{
				exceptionOut("Failed trying to determine font size, might be headless", e);
			}
		}
	}


	/** pass in action
		Runnable action = new Runnable()
		{
			@Override
			public void run() {
				Global.removeSavedThreadLocalVars(Global.getThreadLocalVars());
			}
		};
	 */
	public static void executeBackgroundProcess( Runnable action )
	{
		Thread t = new Thread( action );
		t.start();
	}


	public static void setSessionId( int pVal )
	{
		sessionId = pVal;
	}


	public static int getSessionId()
	{
		return sessionId;
	}


	public static void initLog4J()
	{
		try
		{
			final String haveInitLog4jId = "haveInitLog4jId";
			if ( getVar( haveInitLog4jId ) == null )
			{
				log = LogFactory.getLog(Global.class);
				setVar( haveInitLog4jId, "yes" );
			}
		}
		catch (Exception e)
		{
			exceptionOut( e );
		}
	}


	private static void initGuiElements(
	) {
		final String haveInitGuiId = "haveInitGui";
		if ( guiMode && getVar( haveInitGuiId ) == null )
		{
			try
			{
				if ( new File( resourcePath + "header.jpg" ).exists() )
				{
					headerImageString = resourcePath + "header.jpg";
					headerImageInJar = false;
					lineOut( "header image found externally:" + resourcePath
							+ "header.jpg" );
				}
				else
				{
					headerImageString = "/rise/resources/header.jpg";
					headerImageInJar = true;
				}
			}
			catch ( Exception e )
			{
				headerImageString = "/rise/resources/header.jpg";
				headerImageInJar = true;
			}
			backgroundPanel = new imagePanel(
					resourcePath +"DesktopBackground.JPG",
					false, true );
			headerImage = new imagePanel( headerImageString, headerImageInJar );
			setVar( haveInitGuiId, "yes" );
		}
	}


	public static String jsEval(
			String arbitraryText, String passPhraseToAllow
	) throws ScriptException {
		if ( ! passPhraseToAllow.equals( TransformsText.GARBAGE_AA ) ) {
			return "I would rather not eval just anyone's arbitrary text";
		}

		Object result = scriptInterpreter.eval( arbitraryText );

		if ( result instanceof String ) {
			return (String) result;
		}
		else {
			return result.toString();
		}
	}


	/** changes whether Rise thinks it's connecting to an ms db */
	public static void setDatabaseType(DataSourcesEnum dbType)
	{
		if (dbType.equals(DataSourcesEnum.MICROSOFT_SQL))
			dbVendorIsMs = true;
		else
			dbVendorIsMs = false;
	}

	/** launches Birt report renderer on a separate thread */
	public static void startBirtFramework()
	{
		final String here = cl + "sbf ";
		if ( settings == null ) // ¶ BEY 1448 given that birt will check for a feature on startup, avoid npe
			settings = new beanMF4000();
		else
			settings.padData();
		readSettings();
		try
		{
			if ( bLaunch == null )
			{
				boolean threadVersion = true;
				bLaunch = new BirtFrame( threadVersion );
				ProxyForBirtDependencies staticMethods = new ProxyForBirtDependencies();
				bLaunch.injectDependencies(
						staticMethods,
						staticMethods,
						staticMethods,
						staticMethods,
						staticMethods,
						staticMethods );
				lineOut( here + "birt renderer created" );
				new Thread( bLaunch, "Wf Birt Renderer "+ AdjustsTime.bdkRevisedTimeNow() ).start();
			}
		}
		catch ( Exception cheating )
		{
			// ¶ any exception, to avoid importing BirtException, and hence all of birt
			exceptionOut( here +"problem initializing birt framework", cheating );
		}
	}


	/** fill our list implemented map from the db */
	private static void prepGetSqlName(
	) {
		String here = cl +"pgsn ";

		if ( sqlNameCache == null )
			sqlNameCache = new HashMap<>( 1200 );
		else
			sqlNameCache.clear();

		// fill the sql name array
		ResultSet results = executeQuery( "SELECT moduleId, tableId, sqlName\nFROM apazTable" );

		try
		{
			String tempMod, tempTable, tempName;

			while ( results.next() )
			{
				tempMod = results.getString( "moduleId" );
				tempTable = results.getString( "tableId" );
				tempName = results.getString( "sqlName" );

				if ( tempMod == null )
					tempMod = "";

				if ( tempTable == null )
					tempTable = "";

				if ( tempName == null )
					tempName = "";

				if (tempName.length()>60)
					tempName=tempName.substring(0, 60);

				sqlNameCache.put( tempMod + tempTable, BrBean.apTablePrefix + tempName );
			}

			results.close();
		}
		catch ( Exception e )
		{
			exceptionOut( here + "couldn't preload sqlNames because", e );
		}

		if ( Global.sessionType.isVisual() ) { // ¶ only BrFrames use SRC.cache at this time
			SwingWorker<Void, Void> backgroundThread = new SwingWorker<>()
			{
				@Override
				protected Void doInBackground(
				) {
					SavesRecordChanges.cache.wakeUp();
					return null;
				}
			};

			backgroundThread.execute(); // ¶ BEY-4833 counting on person to take 10-30 seconds to save the first record
		}
	}


	/** removes invalid records from db */
	private static void ensureStartupDataIntegrity(
	) {
		List<String> removeBlanks = new varArray<>(3);
		removeBlanks.add( new SqlStr()
				.DELETE( beanMF4050.fullSqlTableName )
				.WHERE().equalQri( beanMF4050.snWorkOrderId, "" )
				.endStatement().toString() );
		removeBlanks.add( new SqlStr()
				.DELETE( beanMF4040.fullSqlTableName )
				.WHERE().equalQri( beanMF4040.snPartPlanId, "" )
				.endStatement().toString() );
		removeBlanks.add( new SqlStr()
				.DELETE( beanMF4037.fullSqlTableName )
				.WHERE()
				.equalQri( beanMF4037.snWorkOrderId, "" )
				.AND().equalQri( beanMF4037.snCustomerId, "" )
				.AND().equalQri( beanMF4037.snPartId, "" )
				.endStatement().toString() );
		executeUpdate(removeBlanks);
	}


	/** clear global vars and force gc */
	public static void collectGarbage(
	) {
		getThreadLocalVars().collectGarbage();
		settings.setArray();
		System.gc();
	}


	/** Adds callee title to branded frame title */
	public static void setMainTitle(
			String title
	) {
		if ( debugMode ) {
			int jdbcLen = 5; // ¶ "jdbc:".length();
			title += " - "+ sqlSyntax.getFullConnection( dbServer, dbName ).substring( jdbcLen );

			if ( Global.getStartupProperties().getWorkflo().isMicroworxActive() )
				title += " (rmq)";

			title += " - start "+ AdjustsTime.formatterWithDateTimeSpaceSeparator
					.format( mainWindow.getWhenSessionStarted() );
		}

		if ( levelIsOkayFor( Level.FINE ) )
			title += " - "+ System.getProperty( "user.dir" );

		mainWindow.setTitle( "Workflo - "+ title );
	}


	public static boolean levelIsOkayFor( Level urgency )
	{
		return debugLevel.intValue() <= urgency.intValue();
	}


	/** changes whether all output goes to a file */
	public static void setDebugFileMode( boolean shouldOutputToFile )
	{
		debugFileMode = shouldOutputToFile;

		// ¶ if not file exists, setup
		if ( shouldOutputToFile )
			setupDebugFile();
	}


	/** put value, similar to Map.put( id, val ) */
	public static void setExpiringVar(
			String id, Object value, Long when
	) {
		getThreadLocalVars().setExpiringVar( id, value, when );
	}


	/** creates the debug filename to use today */
	public static void setupDebugFile()
	{
		if ( debugFile.isEmpty() )
		{
			/*
			String sp_ = "_";
			java.util.GregorianCalendar calNow = new java.util.GregorianCalendar();
			String dateStamp =
					Integer.toString( calNow.get( Calendar.YEAR ) ) + sp_ +
							Integer.toString( calNow.get( Calendar.MONTH ) + 1 )
							+ sp_ +
							Integer.toString( calNow.get( Calendar.DAY_OF_MONTH ) );
			// ¶ month is zero indexed */
			debugFile = "logs/out"+ sessionId +".txt";
			fileIO.createFile( debugFile ); // ¶ deletes a pre-existing file
			out( "Session for "+ username +" begun at "+ System.currentTimeMillis() / 1000 );
		}

		if ( queryOutputFile.isEmpty() )
		{
			queryOutputFile = "logs/sqlQueries"+ sessionId +".txt";
			fileIO.createFile( queryOutputFile );
		}

	}

	@Deprecated
	/** legacy debug logging as an html file */
	public static void setupDebugFile(boolean showFile)
	{
		if ( true )
			return;
		debugFileMode = true;
		if ( !outputOpened )
		{
			try
			{
				createFile( resourcePath + "debug/" );
				debugFile = resourcePath + "debug/"
						+ dbServer.replace( ":", "_" )
						+ getNow().getTime() + ".html";

				debugFileStream = new java.io.PrintStream(
						new java.io.BufferedOutputStream(
								new java.io.FileOutputStream(
										createFile( debugFile ) ) ) );

				System.setOut( debugFileStream );
				System.out.println( "<meta http-equiv=\"refresh\""
						+ " content=\"1\"/><pre><code>" );
				System.setErr( debugFileStream );

				outputOpened = true;
				if ( showFile )
					showDebugFile();
			}
			catch ( Exception e )
			{
				debugFileMode=false;
				//lineOut( "unable to open file:" + e );
			}
		}

	}


	public static void showDebugFile()
	{
		try
		{
			File f = new File( debugFile );
			java.awt.Desktop.getDesktop().open( f );

			File qof = new File( queryOutputFile );
			java.awt.Desktop.getDesktop().open( qof );
		}
		catch ( Exception e )
		{
			lineOut( e );
		}
	}


	/** Sql should be a prepared statement with one replacement */
	public static void writeNotes(
			String sql, String notes
	) {
		try
		{
			PreparedStatement stm = getThreadLocalVars().getConnection().prepareStatement( sql );
			stm.setString( 1, notes );
			stm.executeUpdate();
			stm.close();
		}
		catch ( Exception e )
		{
			exceptionOut( e );
		}
	}


	public static void launchFile(String file)
	{
        File f=new File(file);
        try
        {
            if (f.exists())
            	java.awt.Desktop.getDesktop().open(f);
        }
        catch (Exception e)
        {
        	exceptionOut(e);
        }

	}

	public static File openFile(String file)
	{
		return fileIO.openFile( file );

	}

	public static File createFile(String file)
	{
		return fileIO.createFile( file );

	}


	public static Timestamp getNow()
	{
		return new Timestamp( new java.util.Date().getTime() );
	}


	// ¶ in case we ever want to control 'now' intentionally, as for a test
	public static LocalDate gNowAsLd()
	{
		return LocalDate.now();
	}


	public static LocalDateTime gNowAsLdt()
	{
		return LocalDateTime.now();
	}


	public static LocalTime gNowAsLt()
	{
		return LocalTime.now();
	}


	public static Timestamp getNow( Timestamp Date )
	{
		return getNow( Date, 0 );
	}


	public static java.sql.Date getNow( java.sql.Date Date )
	{
		return getNow( Date, 0 );
	}


	public static Timestamp getNow( Timestamp Date,
			long milliSecToAdd )
	{
		return new Timestamp( System.currentTimeMillis()
				+ milliSecToAdd );
	}


	public static java.sql.Date getNow( java.sql.Date Date, long milliSecToAdd )
	{
		return new java.sql.Date( System.currentTimeMillis()
				+ milliSecToAdd );
	}


	public static Timestamp getDate( Timestamp Date )
	{
		return new Timestamp( System.currentTimeMillis() );
	}


	public static java.sql.Date getDate( java.sql.Date Date )
	{
		return new java.sql.Date( System.currentTimeMillis() );
	}


	public static java.sql.Date getDay()
	{
		return new java.sql.Date( System.currentTimeMillis() );
	}


	public static Timestamp getDay( Timestamp Date )
	{
		java.util.GregorianCalendar gcNow = new java.util.GregorianCalendar();
		gcNow.set( Calendar.HOUR_OF_DAY, 0 );
		gcNow.set( Calendar.MINUTE, 0 );
		gcNow.set( Calendar.SECOND, 0 );
		gcNow.set( Calendar.MILLISECOND, 0 );
		return ( new Timestamp( gcNow.getTime().getTime() ) );
	}


	public static String getTimestamp()
	{
		String tsString = gNowAsLdt().toString();
		// ¶ restrict to one digit year to capture more nano digits
		int indThatSkipsYYY = 3, nameLim = 20 + indThatSkipsYYY;
		tsString = tsString.substring(
				indThatSkipsYYY, Math.min( tsString.length(), nameLim ) );
		return tsString;
	}


	public static String getTimeVar()
	{
		// ¶ zero indexed
		setVar( KEY_DATESTAMP, LocalDate.now().toString() );

		String tsString = getTimestamp();
		if (tsString.equals(lastTimeStamp))
		{
			try{TimeUnit.MILLISECONDS.sleep(1);}
			catch (Exception exp){}
			tsString = getTimestamp();
		}
		setVar( KEY_TIMESTAMP, tsString );
		lastTimeStamp = tsString;
		return tsString;
	}


	/** null or the date corresponding to udt */
	public static java.sql.Date getTsFrom( java.sql.Date dateType,
			String userDateTime )
	{
		Long when = getTsFrom( userDateTime );
		if ( when == null )
		{
			return null;
		}
		else
		{
			return new java.sql.Date( when );
		}
	}


	/** null or the timestamp corresponding to udt */
	public static Timestamp getTsFrom(
			Timestamp dateType, String userDateTime
	) {
		Long when = getTsFrom( userDateTime );

		if ( when == null )
			return null;
		else
			return new Timestamp( when );
	}


	/** timestamp from format like " dd/MM/yy h:mm a ".
	 * null for blanks, 1970 for unparseable, your ts for valid */
	public static Long getTsFrom(
			String userDateTime
	) {
		if ( userDateTime == null || userDateTime.isEmpty() )
		{
			return null;
		}
		userDateTime = gtfPreprocessDate( userDateTime );
		String thinFormat = "MMddyy";
		String dmyFormat = "M/d/yy";
		String dMonYearFormat = "MMM/d/yy";
		String timeFormat = " h:mmaa";
		String thinTimeFormat = " h.mmaa";
		/* supported formats
		MMddyy || MMddyy h.mma
		M/d/yy || M/d/yy h:mma
		MMM/d/yy || MMM/d/yy h:mma

		SimpleDateFormat is greedy, checking hours first to avoid stripping time
		*/
		// IMPROVE initialize just once, but with visibility of no hour indicies
		SimpleDateFormat[] supportedFormats = new SimpleDateFormat[] {
				new SimpleDateFormat( thinFormat + thinTimeFormat ),
				new SimpleDateFormat( thinFormat ),
				new SimpleDateFormat( dmyFormat + timeFormat ),
				new SimpleDateFormat( dmyFormat ),
				new SimpleDateFormat( dMonYearFormat + timeFormat ),
				new SimpleDateFormat( dMonYearFormat )
		};
		int[] indWithNoTime = new int[]{ 1, 3, 5 }; // ¶ match with above indicies
		java.util.Date userDate = null;
		int currFormatInd = 0;

		for ( SimpleDateFormat currFormat : supportedFormats ) {
			try {
				userDate = currFormat.parse(
						userDateTime );
				break;
			}
			catch ( ParseException pe ) {
				// reporting failed parses is too noisy
			}

			currFormatInd++;
		}

		if ( userDate == null ) {
			// didn't match an accepted format
			long badFormatMs = 1L; // jan '70
			return badFormatMs;
		}
		else
		{
			// ¶ add a formatting flag for getTsStrFor()
			long offsetWhenNoHourFormat = 0;
			for ( int indOfFormat : indWithNoTime )
			{
				if ( indOfFormat == currFormatInd )
				{
					offsetWhenNoHourFormat = 1_000L; // 1 second as ms
					break;
				}
			}
			return userDate.getTime() + offsetWhenNoHourFormat;
		}
	}

	/** ensure meridian, cut space before meridian, for getTsFrom( Str ) */
	private static String gtfPreprocessDate( String userDate )
	{
		if ( userDate == null || userDate.length() < 4 )
		{
			return userDate; // probably garbage
		}
		char dtSuffix = userDate.charAt( userDate.length() -1 );
		if ( dtSuffix == 'A' || dtSuffix == 'P' )
		{
			userDate += "M";
			// if left as 4:33a || 4:33p, Sdf will abort the version with hours
		}
		else if ( dtSuffix == 'a' || dtSuffix == 'p' )
		{
			userDate += "m";
			// meridian must match case
		}
		int indOfMaybeSpace = userDate.length() -3;
		char finalChar = userDate.charAt( userDate.length() -1 );
		if ( ( finalChar == 'M' || finalChar == 'm'  )
				&& userDate.charAt( userDate.length() -3 ) == ' ' )
		{
			userDate = userDate.substring( 0, indOfMaybeSpace )
					+ userDate.substring( indOfMaybeSpace +1 );
		}
		return userDate;
	}


	/** null : blank ;; date ends with 1sec : dmy ;; else dmy_hm */
	public static String getTsFor( java.sql.Date when )
	{
		if ( when == null )
		{
			return "";
		}
		else
		{
			String tStr = getTsFor( when.getTime() );
			if ( tStr.length() > 8 )
			{
				return tStr.substring( 0, 8 );
			}
			else
			{
				return tStr;
			}
		}
	}


	/** null : blank ;; date ends with 1sec : dmy ;; else dmy_hm */
	public static String getTsFor( Timestamp when )
	{
		if ( when == null )
		{
			return "";
		}
		else
		{
			return getTsFor( when.getTime() );
		}
	}


	/** d/m/y for this epoc millisec, adds h:mm unless seconds is 01 */
	public static String getTsFor( long when )
	{
		// it added a second, for some reason
		if ( when < 1002L )
		{
			return "M/d/yy"; // indicates bad format
		}
		GregorianCalendar dateStandin = new GregorianCalendar();
		dateStandin.setTimeInMillis(when);
		if ( dateStandin.get( Calendar.SECOND ) == 1 )
		{
			// ¶ one second indicates that the user entered/wants no h:mm
			return new SimpleDateFormat( "MM/dd/yy" )
					.format( dateStandin.getTime() );
		}
		else
		{
			return new SimpleDateFormat( "MM/dd/yy h:mma" )
					.format( dateStandin.getTime() );
		}
	}


	/** sugar to access rise.jndi.VendorSql#getBoolLiteral() */
	public static String sqlBool(
			boolean which
	) {
		return which ? "1" : "0";
	}


	public static ResultSet executeQuery(
			String sql
	) {
		return getThreadLocalVars().executeQuery(sql,0);
	}


	public static ResultSet executeQuery(
			String sql,int tries
	) {
		return getThreadLocalVars().executeQuery(sql,tries);
	}


	/** execute a batch statement, hopefully just one line */
	public static boolean executeUpdate(
			String sql
	) {
		return executeUpdate(
				new varArray<>(
						sql ),
				0 );
	}


	/** execute separated statements as a batch */
	public static boolean executeUpdate(
			List<String> sqlStatements
	) {
		return executeUpdate( sqlStatements, 0 );
	}


	/** execute separated statements and retry on failures */
	public static boolean executeUpdate(
			List<String> sqlStatements, int tries
	) {
		int[] dbmsReply = executeUpdate(
				tries, sqlStatements );
		return dbmsReply != null;
	}

	/** execute separated statements, return the results of each.
	 * @param tries 1-5 how many times already tried
	 * @return result of each statment, in order
	*/
	public static int[] executeUpdate(
			int tries, List<String> sqlStatements
	) {
		return getThreadLocalVars().executeUpdate(
				tries, sqlStatements );
	}

	/** stutter on db access if the subscription expired */
	public static void pauseForExpiredSubscription(
			String tokenOfThisThread
	) {
		final String here = cl +"eu ";

		if ( validSubscription ) {
			return;
		}

		try {
			synchronized( tokenOfThisThread ) {
				tokenOfThisThread.wait(
						70L );
			}
		}
		catch ( Exception exc ) {
			exceptionOut(
					here +"could not stutter because\n\t", exc );
		}
	}


	/** not all vendors support conditional rollbacks, so we have to manage it */
	public static boolean execTransactionOrRollback(
			String statemBody
	) {
		return getThreadLocalVars().execTransactionOrRollback( statemBody );
	}


	/** not all vendors support conditional rollbacks, so we have to manage it */
	public static boolean execTransactionOrRollback(
			List<String> individualSql
	) {
		return getThreadLocalVars().execTransactionOrRollback( individualSql, Optional.empty() );
	}


	/** not all vendors support conditional rollbacks, so we have to manage it */
	public static boolean execTransactionOrRollback(
			List<String> individualSql, Optional<SQLException> forgivableException
	) {
		return getThreadLocalVars().execTransactionOrRollback( individualSql, forgivableException );
	}


	/** error logging */
	public static void exceptionOut(
			String exception
	) {
		if ( debugFileMode ) {
			fileIO.appendToFile(
					debugFile, "(E) "+ exception +"\r\n" );
		}
		else if ( log == null ) {
			System.err.println(
					exception );
		}
		else {
			/*log.error*/System.err.println(
					exception );
		}

		if ( sessionType == Startup.SWING_GUI
				|| sessionType == Startup.SWING_PLUGIN
				|| sessionType == Startup.WEBSWING ) {
			RoughProfiler.enqueDebuggingOutput(
					exception );
		}
	}


	public static void exceptionOut(String exception, Throwable t)
	{
		if ( log == null )
		{
			exceptionOut( exception +" "+ t );
		}
		else
		{
			exceptionOut( exception + "\n\t"+ t );
		}
	}


	public static void exceptionOut( Throwable bad )
	{
		if ( log == null )
		{
			exceptionOut( bad.toString() );
		}
		else
		{
			exceptionOut( bad.toString() );
		}
	}


	/** convenience for printing messages */
	public static void out(String info)
	{
		if ( debugFileMode )
		{
			fileIO.appendToFile( debugFile, "(I) "+ info +"\r\n" );
		}
		else
		{
			lineOut( info, false );
		}
	}


	/** print (finer) messages when debugging */
	public static void lineOut(
			String bla
	) {
		lineOut( bla, false );
	}


	/** print (finer) messages when debugging */
	public static void lineOut(
			String bla, boolean debugModeImpliedEvenIfNotEnabledBecauseOfAdministrativeRelevance
	) {
		if ( debugMode || debugModeImpliedEvenIfNotEnabledBecauseOfAdministrativeRelevance )
		{
			if ( debugFileMode )
			{
				fileIO.appendToFile( debugFile, "(D) "+ bla +"\r\n" );
			}
			else if ( log == null )
			{
				System.out.println( bla );
				RoughProfiler.enqueDebuggingOutput( bla );
			}
			else
			{
				/*log.info*/System.out.println( bla );
				RoughProfiler.enqueDebuggingOutput( bla );
			}
		}
	}


	public static void lineOut( String bla, Level urgency )
	{
		/* ¶ according to spec, NONE > SEVERE > INFO > FINE > FINER > FINEST
		According to spec, FATAL > ERROR > INFO > DEBUG > TRACE > ALL */
		if ( urgency.intValue() >= debugLevel.intValue() )
		{
			lineOut( bla );
		}
	}


	public static void lineOut(Object line)
	{
		lineOut( line.toString() );
	}


	@Deprecated
	public static void lineOut(Object line, boolean detailedOutput)
	{
		if ( debugFileMode )
			line = line.toString().replace( "<", "&lt;" );
		// not going to sanitize > and & too?
		/* if (debugMode||!detailedOutput) try debugDirect.write(
		 * "<meta http-equiv=\"refresh\" content=\"1\"/><pre><code>");
		 * debugDirect.newLine(); catch (Exception e)
		 * System.out.println("error putting line to file:"+e);
		 * System.out.println(line); */
		if ( debugMode || ! detailedOutput )
			out( line.toString() );
	}


	public static boolean shouldLogEntireSession(
	) {
		return levelIsOkayFor(
					Level.FINEST )
				&& Global.sessionType.isVisual()
				&& ( FeatureCache.find.isEnabled(
						AaFeature.WRITE_SESSION_LOG ) || true);
	}


	/** for callers that want to avoid something if too granular for the log level */
	public static boolean urgentEnough( Level threshold )
	{
		// according to spec, ERROR > INFO > DEBUG > TRACE
		return threshold.intValue() >= debugLevel.intValue();
	}


	public static void writeToEntireSessionLog(
			String something
	){
		if ( shouldLogEntireSession() )
		{
			PlanningLogger listener = (PlanningLogger)getVar( AaFeature.WRITE_SESSION_LOG.name() );

			if ( listener == null )
			{
				listener = new PlanningLogger( "logs"+ File.separator +"out"+ sessionId +".txt" );
				listener.setNeeded( true );
			}

			listener.appendSimplyHack( something );
		}
	}


	/** Clear any global data that has expired */
	public static void flushExpiringVars(
	) {
		getThreadLocalVars().flushExpiringVars();
	}


	public static String format(
			String formatString, String dataString
	) {
		String formattedString = formatAll( formatString, dataString );
		if ( !formattedString.trim().isEmpty() )
			return formattedString;
		return dataString;
	}


	public static String format(beanAZ1002 chanAZ1002, String dataString)
	{
		return (format( chanAZ1002, dataString, "" ));
	}


	public static String format(
			beanAZ1002 chanAZ1002,
			String dataString,
			String formatString
	) {
		beanAZ1028 chanAZ1028 = new beanAZ1028();
		chanAZ1028.readData( chanAZ1002.A002, false );
		formatString = formatString.trim();
		String formattedString = dataString;
		if ( !formatString.isEmpty() )
			if ( !formatAll( formatString, dataString ).trim().isEmpty() )
				return formatAll( formatString, dataString );
		if ( !chanAZ1002.A035.isEmpty() )
			if ( !formatAll( chanAZ1002.A035, dataString ).trim().isEmpty() )
				return formatAll( chanAZ1002.A035, dataString );
		if ( !chanAZ1028.A021.isEmpty() )
			if ( !formatAll( chanAZ1028.A021, dataString ).trim().isEmpty() )
				return formatAll( chanAZ1028.A021, dataString );
		return dataString;
	}

	public static String formatAll(String formatString, String dataString)
	{
		String intFormats = "doxX", floatFormats = "eEfgGaA", boolFormats = "bB", dateFormats = "tT";

		if ( formatString.startsWith( "r" ) )
		{
			beanAZ1028 chanAZ1028 = new beanAZ1028();
			chanAZ1028.readData( formatString.substring( 1 ), false );
			formatString = chanAZ1028.getJavaFormatMask();
		}

		if ( intFormats.indexOf( formatString.charAt( 0 ) ) > -1 )
		{
			try
			{
				return String.format( formatString.substring( 1 ),
						(int) Float.parseFloat( dataString ) );
			}
			catch ( Exception e )
			{
				lineOut( "format error:" + e + "\n" );
			}
		}
		else if ( floatFormats.indexOf( formatString.charAt( 0 ) ) > -1 )
		{
			try
			{
				if ( dataString.toUpperCase().contains( "E" ) )
					dataString = asUnsummarizedValueFromScientificNotation( dataString );

				return String.format( formatString.substring( 1 ),
						Float.parseFloat( dataString ) );
			}
			catch ( Exception e )
			{
				lineOut( "format error:" + e + "\n" );
			}
		}
		else if ( dateFormats.indexOf( formatString.charAt( 0 ) ) > -1 )
		{
			lineOut( formatString.substring( 3 ) + " " + dataString );

			try
			{
				return new SimpleDateFormat(
						formatString.substring( 3 ) )
						.format( new java.util.Date( Long.parseLong( dataString ) ) );
			}
			catch ( Exception e )
			{
				lineOut( "format error:" + e + "\n" );
			}
		}

		return "";
	}


	/** whatever is in the field ids; usually modId+tableId */
	public static String getSqlName(
			String moduleAndTable
	) {
		final String here = cl +"gsn2 ";

		if ( moduleAndTable.isEmpty()
				|| BrBean.FOUR_ZEROS.equals(
						moduleAndTable ) ) {
			return "";
		}
		else if ( sqlNameCache.containsKey( moduleAndTable ) )
			return sqlNameCache.get( moduleAndTable );

		int lenOfModId = 2;
		String mod = moduleAndTable.substring( 0, lenOfModId );
		String table = moduleAndTable.substring( lenOfModId );
		String tableName = "";
		String sqlNameCol = "sqlName";
		String tableDesc = "SELECT "+ sqlNameCol +""
				+ "\nFROM apazTable"
				+ "\nWHERE moduleId = '"+ mod +"'"
				+ "\nAND tableId = '"+ table +"' ";

		try
		{
			ResultSet tableInfo = executeQuery( tableDesc );

			if ( tableInfo.next() )
			{
				String temp = tableInfo.getString( sqlNameCol );

				if ( temp == null )
					exceptionOut( here + moduleAndTable +"isn't a valid mod table name" );
				else
					tableName = BrBean.apTablePrefix + temp;
			}
			else
				exceptionOut( here + tableDesc +"couldn't find a table name" );

			tableInfo.close();
			sqlNameCache.put( moduleAndTable, tableName );
		}
		catch ( Throwable sqlE ) {
			exceptionOut( here +"Sqlname not found for "+ moduleAndTable +" ", sqlE );
		}

		return tableName;
	}


	/** convenience for gsn( mod table field ) */
	public static String getSqlName( String modTable, String fieldId )
	{
		int lenOfModId = 2;
		return getSqlName( modTable.substring( 0, lenOfModId ),
				modTable.substring( lenOfModId ), fieldId );
	}


	/** sqlName of a field, provided the metadata id, ex AZ 1001 A002 => odbcName */
	public static String getSqlName(
			String module, String table, String fieldId
	) {
		final String here = cl +"gsn3 ";
		String modTableField = module + table + fieldId;
		if ( sqlNameCache.containsKey( modTableField ) )
		{
			return sqlNameCache.get( modTableField );
		} // else
		String fieldName = "";
		String getFieldName = "SELECT sqlName"
				+ "\nFROM apazField"
				+ "\nWHERE moduleId = '"
				+ module
				+ "'\nAND tableId = '"
				+ table
				+ "'\nAND fieldId = '"
				+ fieldId
				+ "' ";
		try
		{
			ResultSet results = executeQuery( getFieldName );
			if ( results.next() )
			{
				String temp = results.getString( "sqlName" );
				if ( temp != null )
				{
					fieldName = temp;
				}
				else
				{
					exceptionOut( here +"Sqlname not found for: " + modTableField );
				}
			}
			else
			{
				exceptionOut( here +"Sqlname not found for: " + modTableField );
			}
			results.close();
		}
		catch ( Exception e )
		{
			exceptionOut( here +"Sqlname not found for: " + modTableField + ": ", e );
		}
		sqlNameCache.put( modTableField, fieldName );
		//connector
		return fieldName;
	}


	public static void updateSecurity(
			String module,
			String table,
			varArray<String> key,
			String defaultGroup
	) {
		String here = cl +"us ";
		// confirm that we have the right number of keys, dont want to
		// accidentally clear settings
		beanAZ1001 chanAZ1001 = new beanAZ1001();
		chanAZ1001.readData( module, table );

		lineOut( here + key.size() + " < " + chanAZ1001.N052 );

		if ( key.size() < chanAZ1001.N052 )
			return;
		String read = getSqlName( "AA9086", "A010" ) + " = '" + module
				+ "' and "
				+ getSqlName( "AA9086", "A011" ) + " = '" + table + "' ";
		for ( int i = 0; i < key.size(); i++ )
		{
			read += "\nAND " + getSqlName( "AA9086", "A00"
					+ String.valueOf( i + 3 ) ) + " = '" + key.get( i ) + "' ";
		}
		executeUpdate( "DELETE FROM " + getSqlName( "AA9086" )
				+ "\nWHERE " + read );

		checkSecurity( module, table, key, defaultGroup, false );
	}


	public static boolean checkGroupedSecurity(
			String moduleId,
			String tableId,
			varArray<String> keyOfRecord,
			String securityGroupOfRecord,
			boolean whetherVisualWarning
	) {
		if ( ! username.equals( hrPerson.getPersonId() ) )
			hrPerson.readData( username );
		if ( ! userGroup.equals( hrPerson.getSecurityGroupId() ) )
			hrPerson.setSecurityGroupId( userGroup );

		return checkGroupedSecurity(
				moduleId, tableId, keyOfRecord, securityGroupOfRecord, whetherVisualWarning, hrPerson );
	}


	public static boolean checkGroupedSecurity(
			String module,
			String table,
			varArray<String> key,
			String defaultGroup,
			boolean warning,
			beanHR7020 pPersonHR7020
	) {
		String here = cl +"cgs ";
		boolean allow = false;
		lineOut( here +"checkGroupSec", Level.FINEST );

		// create based off default group if record not there
		beanAA9086 chanAA9086 = new beanAA9086();
		if ( ! defaultGroup.trim().isEmpty()
				&& ! chanAA9086.read( "securityGroupId = " + "'" + defaultGroup + "'" ) )
		{
			chanAA9086.C000 =  getKey.get( "AA", "9086", new varArray<>() );
			chanAA9086.A002 = getSqlName( module + table );
			if ( key.size() > 0 )
				chanAA9086.A003 = key.get( 0 );
			if ( key.size() > 1 )
				chanAA9086.A004 = key.get( 1 );
			if ( key.size() > 2 )
				chanAA9086.A005 = key.get( 2 );
			if ( key.size() > 3 )
				chanAA9086.A006 = key.get( 3 );
			if ( key.size() > 4 )
				chanAA9086.A007 = key.get( 4 );
			chanAA9086.A009 = defaultGroup;
			chanAA9086.A010 = module;
			chanAA9086.A011 = table;
			chanAA9086.N001 = false;
			chanAA9086.writeData();
		}

		String keyRead = " ";
		if ( key.size() > 0 )
			keyRead += "key1 = '" + key.get( 0 ).toUpperCase() + "' and ";
		if ( key.size() > 1 )
			keyRead += "key2 = '" + key.get( 1 ).toUpperCase() + "' and ";
		if ( key.size() > 2 )
			keyRead += "key3 = '" + key.get( 2 ).toUpperCase() + "' and ";
		if ( key.size() > 3 )
			keyRead += "key4 = '" + key.get( 3 ).toUpperCase() + "' and ";
		if ( key.size() > 4 )
			keyRead += "key5 = '" + key.get( 4 ).toUpperCase() + "' and ";
		beanHR7315 chanHR7315 = new beanHR7315();
		String acceptedGroups = "";

		if ( ! chanAA9086.read( keyRead + "moduleId = '" + module + "' and "
				+ "tableId = '" + table + "' " ) )
			return true;
		else
		{
			do
			{
				if ( !chanAA9086.N001 )
				{
					acceptedGroups += " >= " + chanAA9086.A009 + ":";
					if ( chanHR7315.read( getSqlName( "HR7315", "C000" )
							+ ">='" + chanAA9086.A009 + "' and "
							+ getSqlName( "HR7315", "A002" ) + " = '"
							+ pPersonHR7020.getPersonId() + "' " ) )
						allow = true;
					if ( pPersonHR7020.getSecurityGroupId().compareTo( chanAA9086.A009 ) >= 0 )
						allow = true;

				}
				else
				{
					acceptedGroups += "==" + chanAA9086.A009 + ":";
					if ( chanHR7315.read( getSqlName( "HR7315", "C000" )
							+ " = '" + chanAA9086.A009 + "' and "
							+ getSqlName( "HR7315", "A002" ) + " = '"
							+ pPersonHR7020.getPersonId() + "' " )
						|| pPersonHR7020.getSecurityGroupId().compareTo(chanAA9086.A009)==0)
						allow = true;

				}

			}
			while ( chanAA9086.readNext() && ! allow );
		}

		if ( warning && ! allow )
		{
			String userGroups = "";
			if ( chanHR7315.read( getSqlName( "HR7315", "A002" ) +" = '"+ pPersonHR7020.getPersonId() + "' " ) )
			{
				do
				{
					userGroups += chanHR7315.C000 + ":";
				}
				while ( chanHR7315.readNext() );
			}
			userGroups += pPersonHR7020.getSecurityGroupId();

			SCREEN_CODE.showInfoDialog( "Higher Security required",
					"This object (" + key + " of type "
							+ getSqlName( module + table )
							+ ") accepts groups: \n" + acceptedGroups
							+ "\nYou belong to the following groups:\n"
							+ userGroups + chanAA9086.A009 );
		}
		return allow;
	}


	public static boolean checkSecurity(
			String module,
			String table,
			varArray<String> key,
			boolean warning
	) {
		return checkSecurity( module, table, key, warning, null );
	}


		public static boolean checkSecurity(
				String module,
				String table,
				varArray<String> key,
				boolean warning,
				beanAZ1039 pJframeAZ1039
	) {
		if ( pJframeAZ1039 != null && ! pJframeAZ1039.getIsEnforceSecurity() )
			return true; // ¶ avoid checking for specific components if client trusts the frame

		String defaultGroup = "";

		if ( (module + table).equals( "AZ1018" ) ) {
			beanAZ1018 chanAZ1018 = new beanAZ1018();
			chanAZ1018.readData( key.get( 0 ), key.get( 1 ), key.get( 2 ) );
			defaultGroup = chanAZ1018.getSecurityGroupId();
		}
		else if ( (module + table).equals( "AZ1039" ) ) {
			if ( pJframeAZ1039 == null ) {
				pJframeAZ1039 = new beanAZ1039();
				pJframeAZ1039.readData( key.get( 0 ), key.get( 1 ), key.get( 2 ) );
			}

			defaultGroup = pJframeAZ1039.getSecurityGroupId();
		}
		else if ( (module + table).equals( "AZ1312" ) ) {
			beanAZ1312 chanAZ1312 = new beanAZ1312();
			chanAZ1312.readData( key.get( 0 ), key.get( 1 ), key.get( 2 ),
					key.get( 3 ) );
			defaultGroup = chanAZ1312.getSecurityGroupId();
		}

		return checkSecurity( module, table, key, defaultGroup, warning );
	}


	public static boolean checkSecurity(
			String moduleId,
			String tableId,
			varArray<String> keyOfRecord,
			String securityGroupOfRecord,
			boolean whetherVisualWarning
	) {
		if ( ! username.equalsIgnoreCase(
				hrPerson.getPersonId() ) )
			hrPerson.readData(
					username );

		if ( ! userGroup.equals( hrPerson.getSecurityGroupId() ) )
			hrPerson.setSecurityGroupId(
					userGroup );

		return checkSecurity(
				moduleId, tableId, keyOfRecord, securityGroupOfRecord, whetherVisualWarning, hrPerson );
	}


	public static boolean checkSecurity(
			String module,
			String table,
			varArray<String> key,
			String defaultGroup,
			boolean warning,
			beanHR7020 pPersonHR7020
	) {
		String here = cl + "cs ";

		if ( Global.levelIsOkayFor( Level.FINEST ) )
			lineOut( here + "checkSec: " + module + table + " key = " + key.toStringList() );

		// ¶ always allow login frame
		if ( module.equals( beanAZ1039.bdkModuleId )
				&& table.equals( beanAZ1039.bdkTableId )
				&& key.toStringList().equals( "HR,7020,LOGINS" ) )
			return true;
		else if ( settings.getIsSecurityByGroup() )
			return checkGroupedSecurity( module, table, key, defaultGroup, warning );
		else if ( ( module + table ).equals( "AZ1339" ) ) // ¶ assuming frame buttons are equivalent to the frame
			return true;

		beanAA9086 chanAA9086 = new beanAA9086();
		boolean allow = false;

		varArray<String> groupConditions = new varArray<>();

		for ( int i = 0; i < key.size(); i++ ) {
			groupConditions.add( getSqlName( "AA9086", "A00" + ( i + 3 ) ) + " = '"+ key.get( i ).toUpperCase() + "'" );
		}

		groupConditions.add( getSqlName( "AA9086", "A010" ) + " = '" + module + "'" );
		groupConditions.add( getSqlName( "AA9086", "A011" ) + " = '" + table + "'" );

		String qRelevantGroup = groupConditions.toStringList( " AND " );

		if ( debugIncludesSql && Global.levelIsOkayFor( Level.FINEST ) )
			lineOut( here + qRelevantGroup );

		if ( ! chanAA9086.read( qRelevantGroup )
				&& ! defaultGroup.trim().isEmpty() ) {
			chanAA9086.padData();
			chanAA9086.C000 = getKey.get( beanAA9086.bdkModuleId, beanAA9086.bdkTableId );
			chanAA9086.A009 = defaultGroup;
			chanAA9086.A010 = module;
			chanAA9086.A011 = table;

			if ( key.size() > 0 )
				chanAA9086.A003 = key.get( 0 );
			if ( key.size() > 1 )
				chanAA9086.A004 = key.get( 1 );
			if ( key.size() > 2 )
				chanAA9086.A005 = key.get( 2 );
			if ( key.size() > 3 )
				chanAA9086.A006 = key.get( 3 );
			if ( key.size() > 4 )
				chanAA9086.A007 = key.get( 4 );

			chanAA9086.writeData();
		}

		String chosenSecurityGroup = "UNDEFINED";
		chanAA9086.read( qRelevantGroup ); // ¶ deliberately allowing undefined security to pass through and become allow

		do {
			String secGroup = chanAA9086.getSecurityGroupId();

			if ( secGroup.trim().isEmpty() )
				secGroup = USER_SEC.SECURITY_LEVEL_LOWEST;

			if ( Global.levelIsOkayFor( Level.FINEST ) )
				lineOut( here + "checkSec2: user = " + userGroup + " needs = " + secGroup );

			int groupComparison = pPersonHR7020.getSecurityGroupId().compareTo( secGroup );

			if ( groupComparison == 0
					|| ( groupComparison > 0 && ! chanAA9086.getIsIgnoreHigherLevelGroups() ) )
				allow = true;
			else
				chosenSecurityGroup = secGroup;
		} while ( chanAA9086.readNext() );

		if ( warning && ! allow ) {
			SCREEN_CODE.showInfoDialog(
					"Higher Security required",
					"This " + getSqlName( module + table ).substring( 4 )
							+ " requires a security Group level of "
							+ chosenSecurityGroup );
		}

		return allow;
	}


	/** Determine whether subscription is valid. */
	public static void checkSubscription(
	) {
		validSubscription = new USER_SEC().checkSubscription( false );
	}


	public static boolean writeTrace(
			beanAll bean,
			String whatHappened,
			String generatingClass
	) {
		return writeTrace( bean.moduleId, bean.tableId, bean.keyValues,
				whatHappened,generatingClass);
	}


	@Deprecated
	/** handles those generated in between */
	public static boolean writeTrace(
			String module,
			String table,
			String key1,
			String whatHappened
	) {
		final String user = "", asset = "";
		final boolean skipLog = true;
		String withWhat = whatHappened.replace("saved by ","").replace(".", "");
		return writeTrace(
				module,
				table,
				new varArray<>(key1),
				whatHappened,
				user,
				asset,
				withWhat,
				! skipLog );
	}


	public static boolean writeTrace(
			String module,
			String table,
			String key1,
			String whatHappened,
			String withWhat
	) {
		final String user = "", asset = "";
		final boolean skipLog = true;
		return writeTrace( module, table, new varArray<>(key1),
				whatHappened, user, asset, withWhat, ! skipLog );
	}


	public static boolean writeTrace(
			String module,
			String table,
			String key1,
			String key2,
			String whatHappened,
			String withWhat
	) {
		final String user = "", asset = "";
		final boolean skipLog = true;
		return writeTrace( module, table, new varArray<>(key1,key2),
				whatHappened, user, asset, withWhat, ! skipLog );
	}


	public static boolean writeTrace(
			String module,
			String table,
			String key1,
			String key2,
			String key3,
			String whatHappened,
			String withWhat
	) {
		final String user = "", asset = "";
		final boolean skipLog = true;
		return writeTrace( module, table, new varArray<>(key1,key2,key3),
				whatHappened, user, asset, withWhat, ! skipLog );
	}

	public static boolean writeTrace(
			String module,
			String table,
			String key1,
			String key2,
			String key3,
			String key4,
			String whatHappened,
			String withWhat
	) {
		final String user = "", asset = "";
		final boolean skipLog = true;
		return writeTrace( module, table, new varArray<>(key1,key2,key3,key4),
				whatHappened, user, asset, withWhat, ! skipLog );
	}

	public static boolean writeTrace(
			String module,
			String table,
			varArray<String> key,
			String whatHappened,
			String generatingClass
	) {
		final String user = "", asset = "";
		final boolean skipLog = true;
		return writeTrace(
				module,table,key, whatHappened, user, asset, generatingClass, ! skipLog );
	}

	public static boolean writeTrace(
			String module,
			String table,
			varArray<String> key,
			String whatHappened,
			String generatingClass,
			boolean skipLogCheck
	) {
		final String user = "", asset = "";
		return writeTrace(module,table,key,whatHappened, user, asset, generatingClass, skipLogCheck );
	}


	public static boolean writeTrace(
			String module,
			String table,
			varArray<String> key,
			String whatHappened,
			String reportedUser,
			String assetId,
			String generatingClass,
			boolean contextSaysAlwaysWriteRatherThanDeferToTableTable
	) {
		if ( ! contextSaysAlwaysWriteRatherThanDeferToTableTable ) {
			tables.readData( module, table, false );

			if ( tables.getIsDisableTrace() )
				return false;
		}

		if ( reportedUser.isEmpty() )
			reportedUser = username;

		if ( reportedUser.isEmpty() && module.equals("MF")
				&& (table.equals("4051") || table.equals("4050")))
		{
			beanMF4050 userMF4050 = new beanMF4050();
			userMF4050.readData(key.get(0));
			reportedUser = userMF4050.getPlannerId();
		}

		final int gcLen = 59, keyLen = 40, whLen = 89;

		if ( generatingClass != null && generatingClass.length() > gcLen )
			generatingClass = generatingClass.substring( 0, gcLen -1 );

		if ( key.get( 0 ) != null && key.get( 0 ).length() > keyLen )
			key.set( 0, key.get( 0 ).substring( 0, keyLen -1 ) );

		if ( whatHappened != null && whatHappened.length() > whLen )
			whatHappened = whatHappened.substring( 0, whLen -1 );

		varArray<String> fieldsToWrite = new varArray<>();
		fieldsToWrite.add( beanAA9088.snApplicationTraceId );
		fieldsToWrite.add("moduleId");
		fieldsToWrite.add("tableId");
		fieldsToWrite.add("key1");
		fieldsToWrite.add("key2");
		fieldsToWrite.add("key3");
		fieldsToWrite.add("key4");
		fieldsToWrite.add("key5");
		fieldsToWrite.add("revisedBy");
		fieldsToWrite.add("whatHappened");
		fieldsToWrite.add("reportedUser");
		fieldsToWrite.add("assetId");
		fieldsToWrite.add("generatingClass");
		fieldsToWrite.add("eventDate");
		fieldsToWrite.add("isHidden");
		fieldsToWrite.add("savedPartUnitPrice");
		fieldsToWrite.add("savedPartPoMinimum");

		String insertQuery=
				"INSERT INTO "
				+ " "+ beanAA9088.fullSqlTableName +" "
				+ "(" +
				fieldsToWrite.toStringList(",")+
				")"+
				"\nVALUES (";
		for (int i=0;i<fieldsToWrite.size()-1;i++)
			insertQuery+="?,";
		insertQuery+="?);";

		try
		{
			BigDecimal savedPartUnitPrice = new BigDecimal(0);
			BigDecimal savedPartPoMinimum = new BigDecimal(0);

			if ("MF4040".equals(module+table))
			{
				beanMF4040 partMF4040 = new beanMF4040();
				partMF4040.readData(key.get(0));
				savedPartUnitPrice = BigDecimal.valueOf( partMF4040.getUnitPrice() );
				savedPartPoMinimum = BigDecimal.valueOf( partMF4040.getPoMinimum() );
			}
			PreparedStatement stm = getThreadLocalVars().getConnection().prepareStatement(insertQuery);
			int index=1;
			for (String currField: fieldsToWrite)
			{
				if ( currField.equals( beanAA9088.snApplicationTraceId ) )
					stm.setString( index, getKey.get( beanAA9088.bdkModuleId, beanAA9088.bdkTableId ) );
				else if ( currField.equals( beanAA9088.snModuleId ) )
					stm.setString( index, module.trim() );
				else if ( currField.equals( beanAA9088.snTableId ) )
					stm.setString( index, table.trim() );
				else if ( currField.equals( beanAA9088.snKey1 ) )
					stm.setString( index, ( key.size() < 1 ? "" : key.get( 0 ).trim() ) );
				else if ( currField.equals( beanAA9088.snKey2 ) )
					stm.setString( index, ( key.size() < 2 ? "" : key.get( 1 ).trim() ) );
				else if ( currField.equals( beanAA9088.snKey3 ) )
					stm.setString( index, ( key.size() < 3 ? "" : key.get( 2 ).trim() ) );
				else if ( currField.equals( beanAA9088.snKey4 ) )
					stm.setString( index, ( key.size() < 4 ? "" : key.get( 3 ).trim() ) );
				else if ( currField.equals( beanAA9088.snKey5 ) )
					stm.setString( index, ( key.size() < 5 ? "" : key.get( 4 ).trim() ) );
				else if ( currField.equals( beanAA9088.snRevisedBy ) )
					stm.setString( index, username );
				else if ( currField.equals( beanAA9088.snWhatHappened ) )
					stm.setString( index, whatHappened );
				else if ( currField.equals( beanAA9088.snReportedUser ) )
					stm.setString( index, reportedUser );
				else if ( currField.equals( beanAA9088.snAssetId) )
					stm.setString( index, assetId );
				else if ( currField.equals( beanAA9088.snGeneratingClass ) )
					stm.setString( index, generatingClass );
				else if ( currField.equals( beanAA9088.snEventDate ) )
					stm.setTimestamp( index, getNow() );
				else if ( currField.equals( beanAA9088.snIsHidden ) )
					stm.setBoolean( index, false );
				else if ( currField.equals( beanAA9088.snSavedPartUnitPrice ) )
					stm.setBigDecimal( index, savedPartUnitPrice );
				else if ( currField.equals( beanAA9088.snSavedPartPoMinimum ) )
					stm.setBigDecimal( index, savedPartPoMinimum );
				else
					stm.setString( index, "" );
				index++;
			}
			stm.executeUpdate();
		}
		catch (Exception e)
		{
			exceptionOut( cl +"wt couldn't write trace because", e);
			return false;
		}

		return true;
	}


	public static String mask(String data, String mask)
	{
		String maskedData = "";
		int dataPlace = 0;
		if ( data.length() > 0 )
			for ( int k = 0; k < mask.length(); k++ )
			{
				if ( data.length() >= dataPlace )
				{
					if ( mask.charAt( k ) == '#' || mask.charAt( k ) == '0' )
						maskedData += data.charAt( dataPlace++ );
					else
						maskedData += mask.charAt( k );
				}
			}
		return maskedData;
	}


	public static void launchBrowserSettings(String mod, String tab,
			String browserId )
	{
		int whereever = 10;
		launchBrowserSettings( mod, tab, browserId, whereever, whereever );
	}


	public static void launchBrowserSettings(String mod, String tab,
			String browserId, int xxPos, int yyPos )
	{
		editAZ1018JAVA00 javaObject = new editAZ1018JAVA00( mod, tab, browserId );
		javaObject.AZ1018.C000 = mod;
		javaObject.AZ1018.C001 = tab;
		javaObject.AZ1018.C002 = browserId;
		SCREEN_CODE.addScreenToMainFrame( javaObject );
	}


	public static void launchEditSettings(String mod, String tab, String screen)
	{
		editAZ1039JAVA00 javaObject = new editAZ1039JAVA00( mod, tab, screen );
		mainFrame
				.add( javaObject, javax.swing.JLayeredPane.DEFAULT_LAYER );
		javaObject.requestFocusInWindow();
		javaObject.setVisible( true );
		javaObject.AZ1039.C000 = mod;
		javaObject.AZ1039.C001 = tab;
		javaObject.AZ1039.C002 = screen;
	}

	public static boolean writePlanningTrace(String desc1, String desc2,
			String desc3, String lineNumber)
	{
		String insert = "INSERT INTO aaApplicationTrace"
				+ "\n(applicationTraceDesc, desc2, desc3,\nrevisedBy, lineNumber) "
				+ "\nVALUES ('"
				+ desc1.trim()
				+ "', '"
				+ desc2.trim()
				+ "', '"
				+ desc3.trim()
				+ "',\n'"
				+ username.trim()
				+ "', '"
				+ lineNumber.trim() + "');";
		executeUpdate(insert);

		return true;
	}


	/** put value, similar to Map.put( id, val ) */
	public static void setVar(
			String id, Object value
	) {
		getThreadLocalVars().setVar(id, value);
	}


	public static void removeVar( String id )
	{
		getThreadLocalVars().removeVar( id );
	}


	public static void removeExpiringVar(
			String id
	) {
		getThreadLocalVars().removeExpiringVarEarly( id );
	}


	public static String getString(
			String id
	) {
		String retVal = "";

		if ( id.equals( "Global.username" ) )
			return username;
		else if ( id.equals( "pi" ) )
			return MfPartServices.partAttachmentFolderName + fileIO.FILE_SEPARATOR_RIGHT;

		else if (id.equals("dateStampYMD"))
		{
			GregorianCalendar gcNow = new GregorianCalendar();
			return Integer.toString( gcNow.get( Calendar.YEAR ) ) + "-" +
					Integer.toString( gcNow.get( Calendar.MONTH ) + 1 )
					+ "-" +
					Integer.toString( gcNow.get( Calendar.DAY_OF_MONTH ) );
		}
		else if (id.equals("timeStamp"))
		{
			GregorianCalendar gcNow = new GregorianCalendar();

			String tsString =
					Integer.toString( gcNow.get( Calendar.MONTH ) + 1 ) + "-" +
							Integer.toString( gcNow.get( Calendar.DAY_OF_MONTH ) ) + "-"+
							Integer.toString( gcNow.get( Calendar.YEAR ) ) + "-" +
							Integer.toString( gcNow.get( Calendar.HOUR_OF_DAY ) )
							+ "-" +
							Integer.toString( gcNow.get( Calendar.MINUTE ) ) + "-" +
							Integer.toString( gcNow.get( Calendar.SECOND ) );
			int nameLim = 20;
			tsString = tsString.substring(
					0, Math.min( tsString.length(), nameLim ) );
			return tsString;
		}

		return getThreadLocalVars().getString(id);

	}


	/** Your value, or null if it does not exist. */
	public static Object getVar(String id)
	{
		if ( id.equals( "Global.username" ) )
			return getString(id);
		else if ( id.equals( "pi" ) )
			return getString(id);
		else if (id.equals("timeStamp"))
			return getString(id);
		else if (id.equals("dateStampYMD"))
			return getString(id);

		return getThreadLocalVars().getVar(id);
	}


	public static PlanningLogger getPlanningLog(
	) {
		PlanningLogger ruleListener = (PlanningLogger)Global.getVar( PlanningLogger.globalVarKey );

		if ( ruleListener == null )
		{
			ruleListener = new PlanningLogger();
			Global.setVar( PlanningLogger.globalVarKey, ruleListener );
		}

		return ruleListener;

	}

	public static void mainFrameadd(
			Component editObject,
			Integer Layer
	) {
		if ( maximize )
		{
			try
			{
				editObject.setBounds(
						0,
						0,
						editObject.getMaximumSize().width,
						editObject.getMaximumSize().height );
			}
			catch ( Exception e )
			{
			}
		}

		mainFrame.add( editObject, Layer );
	}

	private static final String JAVA_START_TAG = "[java ";
	private static final String JAVA_END_TAG = " /java]";
	private static final String SET_TAG = "[set ";
	private static final String IF_TAG = "[if ";
	private static final String IF_END_TAG = "[/if]";
	private static final String AT_TAG = "[@";
	private static final String FORMAT_PREFIX = ".format(\"";
	private static final Pattern ZERO_TO_ZERO_F_PATTERN =
			Pattern.compile(" 0 *to *0 *F");

	public static String evaluateExpression(String text) {
		return evaluateExpression(text, true, false);
	}

	public static String evaluateExpression(
			String text,
			boolean allowBlanks,
			boolean contextAlreadyRead
	) {
		if ( text == null || text.isEmpty() ) {
			return "";
		}

		// Preserve original leading "|" sentinel behavior.
		String workingText = "|" + text;

		workingText = processJavaBlocks(workingText);
		workingText = processSetBlocks(workingText, allowBlanks, contextAlreadyRead);
		workingText = processIfBlocks(workingText, allowBlanks, contextAlreadyRead);
		workingText = processExpressionBlocks(workingText, allowBlanks, contextAlreadyRead);

		workingText = evaluateExpressionVars(
				workingText,
				true,
				allowBlanks,
				contextAlreadyRead,
				false
		);

		workingText = processAtBlocks(workingText);

		workingText = ZERO_TO_ZERO_F_PATTERN
				.matcher(workingText)
				.replaceAll(settings.getTemperatureRange0To0());

		workingText = stripCommentLines(workingText);
		workingText = removeLeadingPipeSafely(workingText);

		workingText = workingText.replace("<br>", newLine);
		workingText = workingText.replace("\\\n", "\n");

		return workingText;
	}

	private static String processJavaBlocks(String text) {
		int searchFrom = 0;

		while (true) {
			int startIndex = text.indexOf(JAVA_START_TAG, searchFrom);
			if (startIndex < 0) {
				return text;
			}

			int endIndex = text.indexOf(JAVA_END_TAG, startIndex + JAVA_START_TAG.length());
			if (endIndex < 0 || startIndex >= endIndex) {
				return text;
			}

			String codeBody = text.substring(startIndex + JAVA_START_TAG.length(), endIndex);
			String wrappedCode =
					codeBody
							+ "import rise.*;\npublic String main()\n{\n"
							+ "String returnValue=\"\";\n"
							+ codeBody
							+ "\nreturn returnValue;\n}\n";

			Object ret = INTERPRET.RUN_CODE(
					wrappedCode,
					INTERPRET.METHOD_NAME_MAIN,
					new Object[0]
			);

			String returnValue = ret == null ? "" : ret.toString();

			StringBuilder rebuilt = new StringBuilder(
					text.length() - (endIndex + JAVA_END_TAG.length() - startIndex) + returnValue.length()
			);
			rebuilt.append(text, 0, startIndex);
			rebuilt.append(returnValue);
			rebuilt.append(text, endIndex + JAVA_END_TAG.length(), text.length());
			text = rebuilt.toString();

			searchFrom = Math.max(0, startIndex + returnValue.length());
		}
	}

	private static String processSetBlocks(
			String text,
			boolean allowBlanks,
			boolean contextAlreadyRead
	) {
		int searchFrom = 0;

		while (true) {
			int setIndex = text.indexOf(SET_TAG, searchFrom);
			if (setIndex < 0) {
				return text;
			}

			int closeIndex = text.indexOf(']', setIndex);
			if (closeIndex < 0 || setIndex >= closeIndex) {
				return text;
			}

			int equalsIndex = text.indexOf('=', setIndex);
			if (equalsIndex < 0 || equalsIndex > closeIndex) {
				searchFrom = setIndex + SET_TAG.length();
				continue;
			}

			String expression = evaluateExpressionVars(
					text.substring(equalsIndex + 1, closeIndex),
					false,
					allowBlanks,
					contextAlreadyRead,
					false
			);

			String varName = text.substring(setIndex + SET_TAG.length(), equalsIndex);
			String value = "";

			if (!expression.isEmpty()) {
				try {
					value = scriptInterpreter.eval("parseFloat(" + expression + ")").toString();

					if ((expression.startsWith("0")
							&& !expression.contains(".")
							&& expression.length() > 1)
							|| value.equalsIgnoreCase("NAN")) {
						value = expression;
					}
				} catch (Exception e) {
					value = expression;
				}
			}

			int suffixStart = closeIndex + 1;
			FormatSuffix formatSuffix = parseFormatSuffix(text, suffixStart, value);
			value = formatSuffix.valueAfterFormat;
			int removeUntil = formatSuffix.nextIndexAfterSuffix;

			setVar(varName, value);

			StringBuilder rebuilt = new StringBuilder(text.length() - (removeUntil - setIndex));
			rebuilt.append(text, 0, setIndex);
			rebuilt.append(text, removeUntil, text.length());
			text = rebuilt.toString();

			searchFrom = setIndex;
		}
	}

	private static String processIfBlocks(
			String text,
			boolean allowBlanks,
			boolean contextAlreadyRead
	) {
		int searchFrom = 0;

		while (true) {
			int ifIndex = text.indexOf(IF_TAG, searchFrom);
			if (ifIndex < 0) {
				return text;
			}

			int closeIndex = text.indexOf(']', ifIndex);
			if (closeIndex < 0) {
				return text;
			}

			String expression = evaluateExpressionVars(
					text.substring(ifIndex + 3, closeIndex),
					false,
					allowBlanks,
					contextAlreadyRead,
					true
			).replace("\n", "\\\n");

			String value;
			try {
				Object evalResult = scriptInterpreter.eval(expression);
				value = evalResult == null ? expression : evalResult.toString();
			} catch (Exception e) {
				value = expression;
			}

			String textPart3 = text.substring(closeIndex + 1);

			int nextIfInPart3 = textPart3.indexOf(IF_TAG);
			int endIfInPart3 = textPart3.indexOf(IF_END_TAG);

			boolean hasResolvableEnd =
					((endIfInPart3 >= 0)
							&& (nextIfInPart3 < 0 || endIfInPart3 < nextIfInPart3))
							|| (endIfInPart3 >= 0 && nextIfInPart3 < 0);

			if (hasResolvableEnd) {
				if ("true".equals(value)) {
					// Preserve original "replaceFirst('/if]', ']')" behavior without regex.
					int slashIfIndex = textPart3.indexOf("/if]");
					if (slashIfIndex >= 0) {
						StringBuilder suffixBuilder = new StringBuilder(textPart3.length() - 3);
						suffixBuilder.append(textPart3, 0, slashIfIndex);
						suffixBuilder.append(']');
						suffixBuilder.append(textPart3, slashIfIndex + 4, textPart3.length());
						textPart3 = suffixBuilder.toString();
					}
				} else {
					textPart3 = textPart3.substring(endIfInPart3 + IF_END_TAG.length());
				}
			} else if (!"true".equals(value)) {
				textPart3 = "//" + textPart3;
			}

			StringBuilder rebuilt = new StringBuilder(ifIndex + textPart3.length());
			rebuilt.append(text, 0, ifIndex);
			rebuilt.append(textPart3);
			text = rebuilt.toString();

			searchFrom = ifIndex;
		}
	}

	private static String processExpressionBlocks(
			String text,
			boolean allowBlanks,
			boolean contextAlreadyRead
	) {
		int searchFrom = 0;

		while (true) {
			int openIndex = text.indexOf('[', searchFrom);
			if (openIndex < 0) {
				return text;
			}

			int closeIndex = text.indexOf(']', openIndex);
			if (closeIndex < 0 || openIndex >= closeIndex) {
				return text;
			}

			String expression = evaluateExpressionVars(
					text.substring(openIndex + 1, closeIndex),
					false,
					allowBlanks,
					contextAlreadyRead,
					false
			).replace("\n", "\\\n");

			String value;
			try {
				Object evaluationResult = scriptInterpreter.eval(expression);
				value = evaluationResult == null ? expression : evaluationResult.toString();
			} catch (Exception e) {
				value = expression;
			}

			int suffixStart = closeIndex + 1;
			FormatSuffix formatSuffix = parseFormatSuffix(text, suffixStart, value);
			value = formatSuffix.valueAfterFormat;
			int removeUntil = formatSuffix.nextIndexAfterSuffix;

			StringBuilder rebuilt = new StringBuilder(
					text.length() - (removeUntil - openIndex) + value.length()
			);
			rebuilt.append(text, 0, openIndex);
			rebuilt.append(value);
			rebuilt.append(text, removeUntil, text.length());
			text = rebuilt.toString();

			searchFrom = Math.max(0, openIndex + value.length());
		}
	}

	private static String processAtBlocks(String text) {
		int searchFrom = 0;

		while (true) {
			int atIndex = text.indexOf(AT_TAG, searchFrom);
			if (atIndex < 0) {
				return text;
			}

			int closeIndex = text.indexOf(']', atIndex + 1);
			if (closeIndex < 0) {
				return text;
			}

			String value = text.substring(atIndex + 1, closeIndex);
			int lineOffset = Integer.parseInt(value.substring(value.lastIndexOf('@') + 1));
			int baseLineIndex = text.lastIndexOf('\n', atIndex + 1);
			int insertPosition = lineOffset + baseLineIndex;

			String left = text.substring(0, atIndex);
			String right = text.substring(closeIndex + 1);

			text = subLine(left, insertPosition, right);
			searchFrom = Math.max(0, insertPosition);
		}
	}

	private static FormatSuffix parseFormatSuffix(
			String text,
			int startIndex,
			String value
	) {
		if (startIndex < 0 || startIndex >= text.length()) {
			return new FormatSuffix(value, startIndex);
		}

		if (!text.startsWith(FORMAT_PREFIX, startIndex)) {
			return new FormatSuffix(value, startIndex);
		}

		int formatStart = startIndex + FORMAT_PREFIX.length();
		int endQuoteParen = text.indexOf("\")", formatStart);
		if (endQuoteParen < 0) {
			return new FormatSuffix(value, startIndex);
		}

		String formatMask = text.substring(formatStart, endQuoteParen);
		String formattedValue = format(formatMask, value);
		int nextIndex = endQuoteParen + 2;

		return new FormatSuffix(formattedValue, nextIndex);
	}


	/** Remove text after //; if the line was just a comment, remove the entire line.
	This also handles the presence of the preceding pipe sentinel.
	@param text some text that could have single line comments or comments on lines with text
	@return the given text with comments stripped and no blank lines from lines that were solely a comment (probably a command)
	*/
	private static String stripCommentLines(
			String text
	) {
		if ( text.isEmpty() ) {
			return text;
		}

		StringBuilder out = new StringBuilder(
				text.length() +1 );
		int cursor = 0;
		int length = text.length();
		String comment = "//", pipe = "|";

		if ( text.startsWith( // ¶ BEY 4822 avoid treating our prefix sentinel as input text, retaining an extra line
				pipe ) ) {
			cursor += 1;
			out.append(
					pipe );
		}

		while ( cursor < length ) {
			int lineEnd = text.indexOf(
					'\n', cursor );

			if ( lineEnd < 0 ) { // ¶ text without a trailing newline
				lineEnd = length;
			}

			int commentIndex = text.indexOf(
					comment, cursor );

			if ( commentIndex > cursor && commentIndex < lineEnd ) { // ¶ only append text preceding the comment symbol
				out.append(
						text, cursor, commentIndex );
			}
			else if ( commentIndex < 0 || commentIndex > lineEnd ) { // ¶ this line has no comment (though one could be farther away)
				out.append(
						text, cursor, lineEnd );
			}

			if ( lineEnd < length
					&& cursor != commentIndex ) { // ¶ ignore lines that were just a comment
				out.append(
						'\n' ); // ¶ will trim trailing newline outside of the loop
			}

			cursor = lineEnd + 1;
		}

		int lastIndexOfProcessedText = out.length() -1;
		char lastCharacter = out.charAt(
				lastIndexOfProcessedText );

		if ( out.length() > 0 && lastCharacter == '\n' ) {
			out.setLength(
					lastIndexOfProcessedText );
		}

		return out.toString();
	}

	private static String removeLeadingPipeSafely(String text) {
		if (text == null || text.isEmpty()) {
			return text == null ? "" : text;
		}

		if (text.charAt(0) == '|') {
			return text.substring(1);
		}

		return text;
	}

	private static final class FormatSuffix {
		final String valueAfterFormat;
		final int nextIndexAfterSuffix;

		FormatSuffix(String valueAfterFormat, int nextIndexAfterSuffix) {
			this.valueAfterFormat = valueAfterFormat;
			this.nextIndexAfterSuffix = nextIndexAfterSuffix;
		}
	}

	/* send a line string, an int and an add string: this routine will place the
     add text at the given position of the line string, if the line isnt
     long enough it will pad it with spaces */
	public static String subLine(String line, int position, String addString) {
		position++;

		String baseLine = line == null ? "" : line;

		StringBuilder padded = new StringBuilder(baseLine.length() + position + 2 + addString.length());
		padded.append(baseLine);

		int targetLength = position + 1;
		while (padded.length() < targetLength) {
			padded.append(' ');
		}

		int cutIndex = Math.max(position, 0);

		StringBuilder rebuilt = new StringBuilder(1 + cutIndex + addString.length());
		rebuilt.append('|');
		rebuilt.append(padded, 0, cutIndex);
		rebuilt.append(addString);

		String result = rebuilt.toString().trim();
		return result.substring(1);
	}


	/** Whether the subscription is active for this installation. */
	public static boolean subscriptionIsValid(
	) {
		return validSubscription;
	}

	public static String evaluateExpressionVars(
			String text,
			boolean useFieldMasks,
			boolean allowBlanks,
			boolean contextAlreadyRead,
			boolean escapeQuotes
	) {
		final String here = cl + "eev ";
		try {
			if (text == null || text.isEmpty()) {
				return text == null ? "" : text;
			}

			while (true) {
				int openIndex = text.indexOf('{');
				if (openIndex < 0) {
					return text;
				}

				int closeIndex = text.indexOf('}', openIndex + 1);
				if (closeIndex < 0 || openIndex >= closeIndex) {
					return text;
				}

				String value = text.substring(openIndex + 1, closeIndex);

				if (value.startsWith("@")) {
					String replacement = "[" + value + "]";
					text = replaceRange(text, openIndex, closeIndex + 1, replacement);
					continue;
				}

				boolean gBeanRead = false;
				boolean isLookup = false;

				if (value.startsWith("lookUp")) {
					value = value.replace("lookUp", "");
					isLookup = true;
				}

				if (value.indexOf("::") > -1) {
					String readKeys = "," + value.substring(value.indexOf("::") + 2) + ", ";
					value = value.substring(0, value.indexOf("::"));

					if (!contextAlreadyRead) {
						int k = 0;
						String[] keys = {"", "", "", "", "", "", "", "", "", ""};
						String conditions = " 1=1 ";

						while (true) {
							int firstComma = readKeys.indexOf(',');
							int secondComma = readKeys.indexOf(',', firstComma + 1);
							if (firstComma < 0 || secondComma < 0) {
								break;
							}

							keys[k] = readKeys.substring(firstComma + 1, secondComma);
							String fullStatement = readKeys.substring(1);
							readKeys = readKeys.substring(secondComma);

							if (keys[k].length() >= 5 && keys[k].substring(0, 5).equals("where")) {
								conditions = fullStatement.substring(6, fullStatement.length() - 2);
								keys[k] = "";

								while (true) {
									int openExpr = conditions.indexOf("((");
									int closeExpr = conditions.indexOf("))");
									if (openExpr < 0 || closeExpr < 0 || openExpr >= closeExpr) {
										break;
									}

									conditions = conditions.substring(0, openExpr)
											+ getString(conditions.substring(openExpr + 2, closeExpr))
											+ conditions.substring(closeExpr + 2);
								}
								break;
							}

							k++;
							if (readKeys.lastIndexOf(',') <= readKeys.indexOf(',')) {
								break;
							}
						}

						if (debugMode) {
							lineOut(
									here + " reading gbean:" + value.substring(0, 6)
											+ "-" + getString(keys[0])
											+ "-" + getString(keys[1])
											+ "-" + getString(keys[2])
											+ "-" + getString(keys[3])
											+ "-" + getString(keys[4])
											+ "-" + conditions,
									Level.FINER
							);
							lineOut(value, Level.FINER);
						}

						String table = value.substring(0, 6);
						if (!Global.sqlSyntax.dbIsMs()) {
							conditions += " limit 1";
						}

						boolean emptyKeys = keys[0].trim().isEmpty()
								&& keys[1].trim().isEmpty()
								&& keys[2].trim().isEmpty()
								&& keys[3].trim().isEmpty()
								&& keys[4].trim().isEmpty();

						if (table.equals("M24020") && !keys[ 0 ].trim().isEmpty())
						{
							beanM24020 curM24020 = getThreadLocalVars().threadCache.readM24020(keys[ 0 ]);
							beans().M24020 = curM24020;
							gBeanRead = curM24020.activeData;
						}
						else if (table.equals("M24020") && !keys[0].trim().isEmpty()) {
							beanM24020 curM24020 = getThreadLocalVars().threadCache.readM24020(keys[0]);
							beans().M24020 = curM24020;
							gBeanRead = curM24020.activeData;
						}
						else if (table.equals("M14005") && !keys[0].trim().isEmpty()) {
							beanM14005 curM14005 = getThreadLocalVars().threadCache.readM14005(keys[0]);
							beans().M14005 = curM14005;
							gBeanRead = curM14005.activeData;
						}
						else if (table.equals("M24005") && !keys[0].trim().isEmpty()) {
							beanM24005 curM24005 = getThreadLocalVars().threadCache.readM24005(keys[0]);
							beans().M24005 = curM24005;
							gBeanRead = curM24005.activeData;
						}
						else if (!conditions.trim().equals("1=1") || !table.equals("MF4050") || !emptyKeys) {
							gBeanRead = beans().readGbean(
									table,
									getString(keys[0]),
									getString(keys[1]),
									getString(keys[2]),
									getString(keys[3]),
									getString(keys[4]),
									conditions + " "
							);
						}
					}
				}

				String replacement;

				if (isLookup) {
					replacement = buildLookupReplacementOriginalStyle(value, gBeanRead);
				} else {
					replacement = getString(value);

					if (replacement != null && !replacement.isEmpty() && escapeQuotes) {
						replacement = replacement.replace("\"", "\\\"");
						replacement = replacement.replace("'", "\\'");
					}
				}

				if (replacement == null) {
					replacement = "";
				}

				replacement = replacement.replace("\n", "\\\n");

				int replaceEndExclusive = closeIndex + 1;

				if (replaceEndExclusive < text.length() && text.startsWith(".format(", replaceEndExclusive)) {
					int formatClose = text.indexOf("\")", replaceEndExclusive);
					if (formatClose > -1) {
						replacement = format(
								text.substring(replaceEndExclusive + 9, formatClose),
								Global.getString(value)
						);
						replaceEndExclusive = formatClose + 2;
					}
				} else if (useFieldMasks && value.length() == 10) {
					replacement = getString(value);
					if (replacement == null) {
						replacement = "";
					}

					replacement = replacement.replace("\n", "\\\n");

					try {
						String formatMask = fields.getCollumn(
								"select apazFieldType.javaFormatMask as typeFormat"
										+ " from apazField inner join apazFieldType"
										+ " on apazField.fieldTypeId=apazFieldType.fieldTypeId"
										+ " where apazField.moduleId = '"
										+ value.substring(0, 2)
										+ "' AND apazField.tableId = '"
										+ value.substring(2, 4)
										+ "' AND apazField.fieldId = '"
										+ value.substring(6)
										+ "' ",
								"typeFormat"
						)[1];

						if (!(formatMask == null || formatMask.trim().isEmpty())) {
							replacement = format(formatMask, replacement);
						}
					} catch (Exception e) {
						// preserve original behavior
					}
				}

				if (replacement.trim().isEmpty() && !allowBlanks) {
					replacement = value;
				}

				text = replaceRange(text, openIndex, replaceEndExclusive, replacement);
			}
		} catch (Exception e) {
			exceptionOut(here, e);
		}
		return "";
	}

	private static String replaceRange(
			String text,
			int startIndex,
			int endIndexExclusive,
			String replacement
	) {
		String safeReplacement = replacement == null ? "" : replacement;
		StringBuilder sb = new StringBuilder(
				text.length() - (endIndexExclusive - startIndex) + safeReplacement.length()
		);
		sb.append(text, 0, startIndex);
		sb.append(safeReplacement);
		sb.append(text, endIndexExclusive, text.length());
		return sb.toString();
	}

	private static String buildLookupReplacementOriginalStyle(String value, boolean gBeanRead) {
		beanAZ1303 luAZ1303 = new beanAZ1303();

		varArray<String> luCond = new varArray<>();
		String luTable = "";

		if (value.length() >= 12) {
			luCond.add("moduleId='" + value.substring(0, 2) + "'");
			luCond.add("tableId='" + value.substring(2, 6) + "'");
			luTable = value.substring(0, 6);
			luCond.add("lookupId='" + value.substring(6, 12) + "'");
		} else {
			luCond.add("0=1");
		}

		if (!(gBeanRead && luAZ1303.read(luCond.toStringList(" and ")))) {
			return "";
		}

		StringBuilder out = new StringBuilder(256);

		do {
			if (luAZ1303.getFieldModule().equals(luAZ1303.getModuleId())
					&& luAZ1303.getFieldTable().equals(luAZ1303.getTableId())
					&& luAZ1303.getDataColumn() > 0) {
				out.append("[@")
						.append(luAZ1303.getDataColumn())
						.append("]")
						.append(luAZ1303.getLabel());
			}
		} while (luAZ1303.readNext());

		out.append('\n');

		do {
			luAZ1303.read(luCond.toStringList(" and "));

			do {
				if (luAZ1303.getFieldModule().equals(luAZ1303.getModuleId())
						&& luAZ1303.getFieldTable().equals(luAZ1303.getTableId())
						&& luAZ1303.getDataColumn() > 0) {

					String dataVal = getString(
							luAZ1303.getFieldModule()
									+ luAZ1303.getFieldTable()
									+ luAZ1303.getFieldId()
					);

					if (luAZ1303.getFieldId().startsWith("N")) {
						if ("true".equals(dataVal)) {
							dataVal = "y";
						} else if ("false".equals(dataVal)) {
							dataVal = "n";
						}
					}

					out.append("[@")
							.append(luAZ1303.getDataColumn())
							.append("]")
							.append(dataVal);
				}
			} while (luAZ1303.readNext());

			out.append('\n');
		} while (beans().readNextGbean(luTable));

		return out.toString();
	}

	/** calculate a wildcard's expression */
	public static boolean evaluateWildCard(
			String anotherWildCardId, beanMF4075 pWildCardMF4075)
	{
		// BDK wc.variable
		if ( pWildCardMF4075.A002.isEmpty() )
		{
			return anotherWildCardId.equals( pWildCardMF4075.C000 );
		}
		else
		{
			String variableValue = evaluateExpression( pWildCardMF4075.A002 );
				// BDK s( wc.operand )
			switch ( pWildCardMF4075.A003 )
			{
				case "=" :
				case "==" :
				{
					// BDK r.eic( wc.value )
					return variableValue.equalsIgnoreCase( pWildCardMF4075.A004 );
				}
				case "!=" :
				case "<>" :
				{
					return ! variableValue.equalsIgnoreCase( pWildCardMF4075.A004 );
				}
				case "<" :
				case "<<" :
				{
					return Double.parseDouble( variableValue )
							< Double.parseDouble( pWildCardMF4075.A004 );
				}
				case ">" :
				case ">>" :
				{
					return Double.parseDouble( variableValue )
							> Double.parseDouble( pWildCardMF4075.A004 );
				}
				default :
				{
					return true;
				}
			}
		}
	}


	public static varArray<Object[][]> readTables(
			varArray<String> sqlQueries, varArray<String[]> sqlCols
	) {
		varArray<DataConnection> concurrentDc = new varArray<>();
		varArray<ResultSet> concurrentResults = new varArray<>();
		varArray<Object[][]> retTableArray = new varArray<>();

		for (int index=0; index<sqlQueries.size();index++)
		{
			concurrentDc.add( connector.getConnection() );

			concurrentResults.add(concurrentDc.get(index).executeQuery(sqlQueries.get(index)));
			retTableArray.add (new Object[0][0]);
		}

		for (int index=0; index<sqlQueries.size();index++)
		{
			if (concurrentResults.get(index)!=null)
			{
				Object[][] tableArray;
				int rowcount = 0, colcount = 0;
				try
				{
					concurrentResults.get(index).last();
					rowcount = concurrentResults.get(index).getRow();
					colcount = sqlCols.get(index).length;
					concurrentResults.get(index).beforeFirst();
				}
				catch ( Exception e )
				{
					exceptionOut( "couldn't count rows because ", e );
				}

				tableArray = new Object[ rowcount ][ colcount+1 ];

				try
				{
					for ( int j = 0; j < rowcount; j++ )
					{
						if ( concurrentResults.get(index).next() )
						{
							for ( int i = 0; i < colcount; i++ )
							{
								tableArray[ j ][ i ] = concurrentResults.get(index).getObject( sqlCols.get(index)[ i ] );

								if ( concurrentResults.get(index).getObject( sqlCols.get(index)[ i ] ) == null )
									tableArray[ j ][ i ] = "";
							}
						}
						tableArray[ j ][colcount]=j;
					}
				}
				catch ( Exception e )
				{
					exceptionOut(  "couldn't fill array because ", e );
				}

				retTableArray.set( index, tableArray );
			}

			concurrentDc.get(index).closeConnection();
		}

		return retTableArray;
	}


	/** Similar to bean____.readTable() , returns a result set as an object[][].
	 * Includes the row number in the final column.
	 * @param columnNamesToExtracts column names to extract from the result set
	 * @param sqlQuery query to get the result set of
	 */
	public static Object[][] readTable(
			String sqlQuery, String[] columnNamesToExtracts
	) {
		return readTable(
				sqlQuery, columnNamesToExtracts, true );
	}


	/** Similar to bean____.readTable() , returns a result set as an object[][].
	 * Includes the row number in the final column.
	 * @param cols column names to extract from the result set
	 * @param sql query to get the result set of
	*/
	public static Object[][] readTable(
			String sql, String[] cols, boolean useBlankStringInsteadOfNull
	) {
		final String here = cl +"rt ";
		Object[][] tableArray = null;

		try
			( ResultSet results = executeQuery(
					sql ) ) {
			if ( results == null ) {
				exceptionOut(
						here +"query failed" );
				return new Object[ 0 ][ 0 ];
			}

			int rowcount = 0, colcount = 0;

			try
			{
				results.last();
				rowcount = results.getRow();
				colcount = cols.length;
				results.beforeFirst();
			}
			catch ( Exception e )
			{
				exceptionOut(
						here + "couldn't count rows because ", e );
			}

			tableArray = new Object[ rowcount ][ colcount+1 ];

			try {
				for ( int j = 0; j < rowcount; j++ ) {
					if ( results.next() ) {
						for ( int i = 0; i < colcount; i++ ) {
							Object something = results.getObject(
									cols[ i ] );
							tableArray[ j ][ i ] = something;

							if ( useBlankStringInsteadOfNull && something == null ) {
								tableArray[ j ][ i ] = "";
							}
						}
					}

					tableArray[ j ][ colcount ] = j;
				}
			}
			catch ( Exception e ) {
				exceptionOut( here + "couldn't fill array because ", e );
			}
		}
		catch( SQLException se ) {
			exceptionOut( here + "couldn't manage resultset because ", se );
		}

		if ( tableArray == null ) {
			tableArray = new Object[ 0 ][ 0 ];
		}

		return tableArray;
	}


	/** Similar to @link rise.model.BrBean#getCollumn(
	 * java.lang.String,java.lang.String) ,
	 * but <em>doesn't</em> add empty indices above and below */
	public static String[] getColumn(
			String sql, String field
	) {
		final String here = cl +"gc ";
		int count = 0;
		String[] values = new String[]{};
		try ( ResultSet results = executeQuery( sql ) )
		{
			try
			{
				if ( results == null )
				{
					exceptionOut( here +"null result set; check the query and field" );
					return values;
				}
				results.last();
				count = results.getRow();
				results.beforeFirst();
			}
			catch ( SQLException e )
			{
				return values;
			}
			values = new String[ count ];
			int k = 0;
			try
			{
				while ( results.next() )
				{
					values[ k++ ] = results.getString( field );
				}
			}
			catch ( SQLException se )
			{
				exceptionOut( here +"couldn't get field "+ field, se ); // ¶ perhaps it's invalid
			}
		}
		catch ( Exception anyE )
		{
			exceptionOut( here +"couldn't get requested array of "+ field, anyE );
		}
		return values;
	}


	 public static void updateDisplay(
	 ) {
		 beanMF4049 registeredClocksMF4049 = new beanMF4049();
		 if (registeredClocksMF4049.read( new SqlStr()
					.IS_NOT_NULL( beanMF4049.snClockStartDateTime )
					.AND().IS_NOT_NULL( beanMF4049.snClockStopDateTime )
					.AND().equalQri( beanMF4049.snOperator, username )
					.AND().NOT_LIKE_Qri( beanMF4049.snOperatorActivityId, "%CLOCK%" )
					.ORDER_BY( beanMF4049.snClockStopDateTime, SqlStr.Arg.DESC )
					.toString() )
		 		&& ! ClockLabels.isEmpty() )
			TimeClock.displayClock(ClockLabels.get(0),registeredClocksMF4049);
		 if (registeredClocksMF4049.read("not clockStartDateTime is null and clockStopDateTime is null and " +
			 		"operator='"+username+"' order by clockStartDateTime desc ")
		 		&& ClockLabels.size()>1)
			TimeClock.displayClock(ClockLabels.get(1),registeredClocksMF4049);
		 Global.readSettings();
	 }


	 public static void updateStatusText(
			 String pText
	 ) {
		 updateStatusText(pText,0);
	 }


	 public static void updateStatusText(
			 String pText,int pos
	 ) {
		 if (StatusLabels.size()>pos&&pos>-1)
			 StatusLabels.get(pos).setText(pText);
	 }


	public static Connection getConnection(
	) {
		return getThreadLocalVars().getConnection();
	}


	public static Statement getStatement(
	) {
		return getThreadLocalVars().getStatement();
	}


	public static WorxProperties getStartupProperties(
	) {
		return startupProperties;
	}


	public static void setStartupProperties(
			WorxProperties startupProperties
	) {
		WorxDatasourceProperties connectionInformation = startupProperties.getDatabase();
		if ( connectionInformation == null )
		{
			connectionInformation = startupProperties.getAccessRegistryMQ();
			if ( connectionInformation == null )
				throw new IllegalArgumentException( "G.ssp workflo startup config lacks connection information" );
		}
		String timezone = connectionInformation.getTimezone();
		if ( timezone == null )
			timezone = "";
		if ( timezone.isEmpty() )
			connectionInformation.setTimezone( TimeZone.getDefault().getID() );
		Global.startupProperties = startupProperties;
	}


	public static String asUnsummarizedValueFromScientificNotation(
			String maybeScientificNotationNumber
	) {
		final String separator = "E";

		if ( maybeScientificNotationNumber.isEmpty() )
			return maybeScientificNotationNumber;

		String uppercasedInput = maybeScientificNotationNumber.toUpperCase();

		if ( ! uppercasedInput.contains( separator ) )
			return maybeScientificNotationNumber;

		String[] mantissaAndExponent = maybeScientificNotationNumber.split( separator );

		if ( mantissaAndExponent.length != 2 )
			return maybeScientificNotationNumber;

		String mantissaString = mantissaAndExponent[ 0 ];
		String exponentString = mantissaAndExponent[ 1 ];
		boolean negativeExponent = exponentString.startsWith( "-" );

		if ( exponentString.startsWith( "+" ) || exponentString.startsWith( "-" ) )
			exponentString = exponentString.substring( 1 );

		try {
			double unsignedExponentValue = Double.parseDouble( exponentString );
			double exponentValue = unsignedExponentValue;
			double mantissaValue = Double.parseDouble( mantissaString );

			if ( negativeExponent )
				exponentValue *= -1;

			double entireValue = mantissaValue * Math.pow( 10, exponentValue );
			String maybePeriod = negativeExponent ? "." : "";
			String formattingDigits = Integer.toString( (int)Math.round( unsignedExponentValue ) +1 );

			return String.format( "%"+ maybePeriod + formattingDigits +"f", entireValue );
		} catch ( NumberFormatException nfe ) {
			// ¶ not interesting, just bad input
		}

		return maybeScientificNotationNumber;
	}

}
