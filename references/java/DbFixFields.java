/* &copy; BeyondRelations, LLC */

package rise.jndi;

import java.awt.Font;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

import com.beyondrelations.microworx.core.model.interfaces.WorxProperties;
import java.util.logging.Level;

import javax.swing.JLabel;
import javax.swing.JOptionPane;

import org.apache.commons.lang3.tuple.ImmutableTriple;
import org.apache.commons.lang3.tuple.Pair;

import org.apache.commons.lang3.tuple.Triple;
import rise.*;
import rise.handcode.getKey;
import rise.services.AdjustsTime;
import rise.handcode.SCREEN_CODE;
import rise.jndi.SqlStr.Arg;
import rise.model.BrBean;
import rise.model.FieldDataType;

public class DbFixFields
{

	private static final String cl = "dbf.";
	private static final String ACTION_ADD = "ADD";
	private static final String ACTION_DROP = "DROP";
	private static final String WHETHER_UPDATE_LOG_KEY = "WHETHER_UPDATE_LOG_KEY";
	private static final String UPDATE_LOG_CANARY_ID = "00";

	private boolean exerciseAllRecords = false;
	private List<Pair<String, String>> limitTableScopeTo = new varArray<>();
	private String beanProblems = "";


	/* entry method; succeeded by r.v.p.ManagesDbValidity */
	public void main(
	) {
		JLabel message = new JLabel(
				"<html>Also correct the column <b>sizes</b> ?</html>" );
		message.setFont( new Font( "serif", Font.PLAIN, 14 ) );
		// ¶ current font didn't show bold above, this one does
		int choice = JOptionPane.showConfirmDialog(
				Global.getMainFrame(), message,
				"Adds new tables and fields",
				JOptionPane.YES_NO_CANCEL_OPTION );

		if ( choice != JOptionPane.CANCEL_OPTION )
		{
			beanAZ1026 chanUlogAZ1026 = new beanAZ1026();
			chanUlogAZ1026.setUpdateLogId( getKey.get(
					beanAZ1026.bdkModuleId, beanAZ1026.bdkTableId ) );
			chanUlogAZ1026.setUpdateDate( Global.getDay() );
			chanUlogAZ1026.setUpdatedBy( Global.username );
			chanUlogAZ1026.setUpdateLogDesc( "Deprecated db fix field script" );
			chanUlogAZ1026.writeData();
			syncDbAndAzFields( choice == JOptionPane.YES_OPTION,
					chanUlogAZ1026.getUpdateLogId() );
		}
	}


	public void syncDbAndAzFields(
			boolean resizeColumns, String updateLogId
	) {
		String whichTables = getTableReadConditions();
		ensureExpectedTablesAndFieldsExist(
				whichTables, updateLogId );

		beanAZ1001 chanTableAZ1001 = new beanAZ1001();
		beanAZ1002 chanFieldAZ1002 = new beanAZ1002();

		if ( chanTableAZ1001.read(
				whichTables ) ) {
			if ( resizeColumns ) {
				acknowledgeResizeButNotActuallyChecking(
						updateLogId );
			}

			do {
				if ( ! chanTableAZ1001.getIsJava() ) {
					continue;
				}
				else if ( resizeColumns ) {
					if ( chanFieldAZ1002.read(
							new SqlStr().trueExpression()
									.AND().equalQri(
											beanAZ1002.snTableId, chanTableAZ1001.getTableId() )
									.AND().equalQri(
											beanAZ1002.snModuleId, chanTableAZ1001.getModuleId() )
									.AND().notEqualQri(
											beanAZ1002.snSqlName, "" )
									.AND().notEqualQri(
											beanAZ1002.snFieldId, "A000" )
									.toString() ) ) {
						String changeColumn = Global.sqlSyntax.getChangeColumnTypeKeyword() + " COLUMN";

						do
						{
							upsertField(
									chanTableAZ1001, chanFieldAZ1002, changeColumn );
							// IMPROVE mS fails when resizing keys without drop pk constraint, first
						}
						while ( chanFieldAZ1002.readNext() );
					}
				}

				addKeyConstraints(
						chanTableAZ1001 );
			}
			while ( chanTableAZ1001.readNext() );

			chanTableAZ1001.read(
					whichTables ); // ¶ separate pass for validation, to allow resize to be unattended

			do {
				if ( ! chanTableAZ1001.getIsJava() )
					continue;

				if ( exerciseAllRecords ) {
					writeRecordFor(
							chanTableAZ1001, chanFieldAZ1002 );
				}
			}
			while ( chanTableAZ1001.readNext() );
		}

		showResults();
	}


	private String getTableReadConditions()
	{
		SqlStr where = new SqlStr()
				.equalQno( beanAZ1001.snIsJava, Global.sqlBool( true ) );
		if ( ! limitTableScopeTo.isEmpty() )
		{
			where = where.AND().lPar().falseExpression();
			for ( Pair<String, String> compoundId : limitTableScopeTo )
			{
				where = where
					.OR().lPar().equalQri( beanAZ1001.snModuleId, compoundId.getLeft() )
							.AND().equalQri( beanAZ1001.snTableId, compoundId.getRight() )
						.rPar();
			}
			where = where.rPar();
		}
		return where.toString();
	}


	private void ensureExpectedTablesAndFieldsExist(
			String whichTables, String updateLogId
	) {
		final String here = cl + "eetafe ";
		beanAZ1001 chanAZ1001 = new beanAZ1001();
		beanAZ1002 chanAZ1002 = new beanAZ1002();
		beanAll testerBean;

		if ( ! chanAZ1001.read( whichTables ) ) {
			SCREEN_CODE.showInfoDialog( "Invalid state", "No tables exist" );
			return;
		}

		do {
			testerBean = new beanAll( chanAZ1001.getModuleId(), chanAZ1001.getTableId() );
			testerBean.forceRead = true;
			testerBean.readData( "", new varArray<>(), "", "", 1 );

			if ( ! testerBean.tableExists ) {
				createTable( testerBean );
				updateDetailFor(
						updateLogId,
						"Create table "+ testerBean.tableName,
						"create table",
						chanAZ1001.getModuleId(),
						chanAZ1001.getTableId(),
						"" );
				beanProblems += "creating table " + testerBean.tableId + "/"
						+ testerBean.tableName + " \n";
				testerBean = new beanAll( chanAZ1001.getModuleId(), chanAZ1001.getTableId() );
				testerBean.forceRead = true;
				testerBean.readData( "", new varArray<String>(), "", "", 1 );
			}
			else if ( testerBean.exceptions.contains( "review this table:" ) ) {
				beanProblems += "!Table "
						+ testerBean.tableId
						+ "/"
						+ testerBean.tableName
						+ " has problems, if this repeats, review it manually\n";
				updateDetailFor(
						updateLogId,
						"Problem with table "+ testerBean.tableName,
						"couldn`t create table",
						chanAZ1001.getModuleId(),
						chanAZ1001.getTableId(),
						"" );
			}

			for ( int ind = 0; ind < testerBean.problemFields.size(); ind++ )
			{
				String currProblem = "  creating field: "
						+ testerBean.tableName + " "
						+ testerBean.problemFields.get( ind )[ 2 ] + "/"
						+ testerBean.problemFields.get( ind )[ 3 ] + " \n";
				updateDetailFor( updateLogId,
						currProblem.substring( 0, currProblem.length() -1 ),
						"create field",
						testerBean.moduleId,
						testerBean.tableId,
						testerBean.problemFields.get( ind )[ 2 ] );
				beanProblems += currProblem;
				Global.lineOut( here + currProblem, Level.INFO );

				if ( chanAZ1002.readData(
						testerBean.problemFields.get( ind )[ 0 ],
						testerBean.problemFields.get( ind )[ 1 ],
						testerBean.problemFields.get( ind )[ 2 ] ) )
				{
					upsertField( chanAZ1001, chanAZ1002, ACTION_ADD );
				}

				if ( testerBean.problemFields.get( ind )[ 3 ].equals( BrBean.snNotes ) )
				{
					chanAZ1002.setFieldId( BrBean.snNotes );
					chanAZ1002.setFieldTypeId( "CT" );
					upsertField( chanAZ1001, chanAZ1002, ACTION_ADD );
				}
			}
		}
		while ( chanAZ1001.readNext() );
	}


	/** Write an update detail record indicating that we will
	 * try to resize, but not actually checking whether it will have any effect */
	private static void updateDetailFor(
			String updateLogId, String whatHappened, String contextNickname
	) {
		updateDetailFor( updateLogId, whatHappened, contextNickname, "", "", "" );
	}


	/** Write an update detail record indicating that we will
	 * try to resize, but not actually checking whether it will have any effect */
	private static void updateDetailFor(
			String updateLogId,
			String whatHappened,
			String contextNickname,
			String resultModuleId,
			String resultTableId,
			String resultFieldId
	) {
		if ( updateLogId.isEmpty() )
		{
			Global.lineOut( contextNickname + whatHappened );
			return; // ¶ a signal that this is the bootstrap of our table, not guaranteed to exist
		}
		beanAZ1326 chanUdetailAZ1326 = new beanAZ1326();

		chanUdetailAZ1326.setUpdateLogId( updateLogId );
		chanUdetailAZ1326.setUpdateDetailsId( getKey.get(
				beanAZ1326.bdkModuleId, beanAZ1326.bdkTableId, new varArray<>( updateLogId ) ) );

		chanUdetailAZ1326.setDbFixDescription( whatHappened );
		chanUdetailAZ1326.setRevisedTime( AdjustsTime.bdkRevisedTimeNow() );
		chanUdetailAZ1326.setUpdateDetailsDesc( contextNickname );

		if ( ! resultFieldId.isEmpty() )
			chanUdetailAZ1326.setFieldId( resultFieldId );
		if ( ! resultModuleId.isEmpty() )
			chanUdetailAZ1326.setModuleId( resultModuleId );
		if ( ! resultTableId.isEmpty() )
			chanUdetailAZ1326.setTableId( resultTableId );

		chanUdetailAZ1326.writeData();
	}


	/** Write an update detail record indicating that we will
	 * try to resize, but not actually checking whether it will have any effect */
	private void acknowledgeResizeButNotActuallyChecking(
			String updateLogId
	) {
		updateDetailFor( updateLogId, "Will try to resize columns", "resize columns" );
	}


	public static List<String> primaryKeyConstraintFor(
			beanAZ1001 pTableAZ1001, boolean asAlterTable
	) {
		String here = cl +"pkcf ";
		List<String> statements = new LinkedList<>();
		StringBuilder statement = new StringBuilder( 50 );
		beanAZ1002 chanFieldAZ1002 = new beanAZ1002();

		if ( ! chanFieldAZ1002.read( new SqlStr().trueExpression()
				.AND().equalQri( beanAZ1002.snModuleId, pTableAZ1001.getModuleId() )
				.AND().equalQri( beanAZ1002.snTableId, pTableAZ1001.getTableId() )
				.AND().LIKE( beanAZ1002.snFieldId, "C%", Arg.RIGHT )
				.toString() ) )
		{
			if ( Global.levelIsOkayFor( Level.INFO ) )
				Global.lineOut( here +"no primary key fields for "+ pTableAZ1001.getSqlName() +"; skipping" );

			return statements;
		}
		else if ( ! asAlterTable ) { // ¶ for create table definition
			statement.append( "CONSTRAINT PK_" ).append( pTableAZ1001.getSqlName() )
					.append( " PRIMARY KEY ( " );

			do
			{
				statement.append( chanFieldAZ1002.getSqlName() );
				statement.append( "," );
			}
			while ( chanFieldAZ1002.readNext() );

			statement.deleteCharAt( statement.length() -1 ); // ¶ remove trailing comma
			statement.append( " ) " );
			statements.add( statement.toString() );
			return statements;
		}
		else if ( alreadyHasValidConstraint( pTableAZ1001, chanFieldAZ1002 ) ) {
			if ( Global.levelIsOkayFor( Level.INFO ) )
				Global.lineOut( here +"has valid key fields for "+ pTableAZ1001.getSqlName() +"; skipping" );

			return statements;
		}

		/*
		http://www.w3schools.com/sql/sql_primarykey.asp
		-- ¶ mS
		ALTER TABLE apaaSite DROP CONSTRAINT if exists PK_aaSite
		-- ¶ mY
		ALTER TABLE apaaSite DROP PRIMARY KEY

		-- ¶ both
		ALTER TABLE apaaSite ADD CONSTRAINT PK_aaSite PRIMARY KEY ( siteId, otherColumn )
		 */
		// ¶ drop, in case we changed the primary key columns, BEY 4124
		statement.append( "ALTER TABLE " )
				.append( BrBean.apTablePrefix )
				.append( pTableAZ1001.getSqlName() )
				.append( " " )
				.append( ACTION_DROP )
				.append( " " );

		if ( Global.sqlSyntax.dbIsMs() )
			statement.append( "CONSTRAINT IF EXISTS PK_" ).append( pTableAZ1001.getSqlName() );
		else {
			statement.append( "PRIMARY KEY" );
		}

		statements.add( statement.toString() );
		statement = new StringBuilder( 50 );

		statement.append( "ALTER TABLE " )
				.append( BrBean.apTablePrefix )
				.append( pTableAZ1001.getSqlName() )
				.append( " " )
				.append( ACTION_ADD )
				.append( " " )
				.append( "CONSTRAINT PK_" ).append( pTableAZ1001.getSqlName() )
				.append( " PRIMARY KEY ( " );

		do
		{
			statement.append( chanFieldAZ1002.getSqlName() );
			statement.append( "," );
		}
		while ( chanFieldAZ1002.readNext() );

		statement.deleteCharAt( statement.length() -1 ); // ¶ remove trailing comma
		statement.append( " ) " );
		statements.add( statement.toString() );
		return statements;
	}


	private void addKeyConstraints(
			beanAZ1001 pTableAZ1001
	) {
		List<String> dropAndCreate = primaryKeyConstraintFor(
				pTableAZ1001, true );

		if ( dropAndCreate.isEmpty() ) {
			if ( Global.levelIsOkayFor(
					Level.FINER ) )
				Global.lineOut(
						cl +"akc already has valid primary key" );

			return;
		}

		int indexForDrop = 0, indexForAdd = indexForDrop +1;

		if ( Global.levelIsOkayFor(
				Level.INFO ) )
			Global.lineOut(
					cl +"akc "+ dropAndCreate.get(
							indexForAdd ) );

		try
		{
			boolean ableToDropOrIgnoreDrop = Global.executeUpdate(
					dropAndCreate.get(
							indexForDrop ) ); // ¶ separate transactions to so drop finishes before adding
			dropAndCreate.remove(
					indexForDrop );
			int triesAlreadyUsed = Integer.MAX_VALUE;
			int[] results = Global.executeUpdate(
					triesAlreadyUsed, dropAndCreate);

			if ( results[ 0 ] < 0 ) { // ¶ BEY 5257 mS replied -2 when creating fresh primary key
				SCREEN_CODE.showInfoDialog(
						"Problem with "+ pTableAZ1001,
						"Unable to add primary key for "+ pTableAZ1001.getSqlName() +" atdoid? "+ ableToDropOrIgnoreDrop );
			}
		}
		catch ( Exception e )
		{
			// ¶ silent because G.eU() already complained, likely because it already exists
		}
	}


	/** Whether this table already has reified a primary key constraint that matches the fields selected.
	 @param pTableAZ1001 table to check
	 @param pFieldAZ1002 fields that should be keys, preserved
	 @return whether information_schema agrees that the field records are the primary keys of this tablek
	 */
	private static boolean alreadyHasValidConstraint(
			beanAZ1001 pTableAZ1001,
			beanAZ1002 pFieldAZ1002
	) {
		if ( pTableAZ1001.getTableId().isEmpty() || ! pFieldAZ1002.getFieldId().startsWith( "C" ) )
			return true; // ¶ invalid request has a valid constraint, whatever; assert unlikely, rather than throw iae

		Set<String> fieldRecordPrimaryKeyColumns = new TreeSet<>();
		Set<String> infoSchemaPrimaryKeyColumns = new TreeSet<>();
		String tableSchema = Global.sqlSyntax.dbIsMs()
				? Global.sqlSyntax.getSchemaName().replace( ".", "" )
				: Global.dbName;
		String columnName = Global.sqlSyntax.iscSnColumnName;
		/* ¶
		SELECT COLUMN_NAME
		FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE
		WHERE 1=1
		AND TABLE_NAME = 'apmfWorkOrderSteps'
		AND TABLE_SCHEMA = [[ 'dbo', 'workflo' ]] -- based on mS | mY
		AND TABLE_CATALOG = 'autoplan'
		 */
		SqlStr queryColumnsOfInformationSchema = new SqlStr()
				.SELECT( columnName )
				.FROM( Global.sqlSyntax.isSchema +"."+ Global.sqlSyntax.isTnKeyColumnUsage )
				.WHERE().trueExpression()
				.AND().equalQri( Global.sqlSyntax.iscSnTableName, BrBean.apTablePrefix + pTableAZ1001.getSqlName() )
				.AND().equalQri( Global.sqlSyntax.iscSnTableSchema, tableSchema );

		if ( Global.sqlSyntax.dbIsMs() ) {
			queryColumnsOfInformationSchema
					.AND().equalQri(
							"TABLE_CATALOG", Global.dbName );
		}

		String[] columnsFromInformationSchema = Global.getColumn(
				queryColumnsOfInformationSchema.toString(), columnName );

		if ( columnsFromInformationSchema.length < 1 )
			return false; // ¶ has no primary key, assert unlikely

		for ( int index = 0; index < columnsFromInformationSchema.length; index += 1 ) {
			String name = columnsFromInformationSchema[ index ];
			infoSchemaPrimaryKeyColumns.add( name );
		}

		beanAZ1002 chanFieldAZ1002 = new beanAZ1002();

		for ( List<String> wrappedFieldId : pFieldAZ1002.selectedKeys ) {
			if ( chanFieldAZ1002.readData(
					wrappedFieldId.get( 0 ), wrappedFieldId.get( 1 ), wrappedFieldId.get( 2 ) ) )
				fieldRecordPrimaryKeyColumns.add( chanFieldAZ1002.getSqlName() );
		}

		for ( String sqlNameOfFieldRecord : fieldRecordPrimaryKeyColumns )
			if ( ! infoSchemaPrimaryKeyColumns.contains( sqlNameOfFieldRecord ) )
				return false;

		for ( String sqlNameOfInfoSchema : infoSchemaPrimaryKeyColumns )
			if ( ! fieldRecordPrimaryKeyColumns.contains( sqlNameOfInfoSchema ) )
				return false; // ¶ alternatively, we could have added to third set and checked size, but sets are n <= 5

		return true;
	}


	private void upsertField(
			beanAZ1001 pTableAZ1001,
			beanAZ1002 pFieldAZ1002,
			String action
	) {
		if ( ! pFieldAZ1002.getIsJava()
				&& ! pFieldAZ1002.getFieldId().equals(
						BrBean.snNotes ) )
			return;

		final String here = cl +"uf ";
		String sql = "";

		beanAZ1028 bdkTypeAZ1028 = new beanAZ1028();
		bdkTypeAZ1028.readData(pFieldAZ1002.getFieldTypeId());

		beanAZ1021 chanAZ1021 = new beanAZ1021();
		chanAZ1021.readData( bdkTypeAZ1028.getSqlDataTypeId() );

		String dataType = chanAZ1021.getSqlDataTypeDesc();

		if ( chanAZ1021.getSqlDataTypeId().equals( "TIME" ) )
			dataType = "DECIMAL";
		else if ( chanAZ1021.getSqlDataTypeId().equals( "BOOL" ) )
			dataType = "TINYINT";
		else if ( chanAZ1021.getSqlDataTypeId().equals( "DOUBLE" ) )
			dataType = Global.sqlSyntax.floatDoubleColumnType();

		if ( dataType.contains( "char" ) )
			dataType += "(" + pFieldAZ1002.getMaximumLength() + ")";
		else if ( dataType.equals( "numeric" )
				|| dataType.equals( "decimal" )
				|| ( dataType.equals( "DOUBLE" ) && ! Global.sqlSyntax.dbIsMs() ) )
			dataType += "(" + (pFieldAZ1002.getMaximumLength() + 1)
					+ "," + pFieldAZ1002.getDataPrecision() + ")";
		else if ( dataType.equals( "DOUBLE" ) )
			dataType += "(" + pFieldAZ1002.getDataPrecision() + ")";

		if ( pFieldAZ1002.getFieldId().equals( BrBean.snNotes ) ) {
			pFieldAZ1002.setSqlName( BrBean.snNotes );
			dataType = " TEXT ";
		}

		if (pFieldAZ1002.getFieldTypeId().equals("CT"))
			dataType = " TEXT ";
		if ( pFieldAZ1002.getFieldId().startsWith( "C" ) )
			dataType += " NOT NULL";

		String columnName = pFieldAZ1002.getSqlName();
		String tableName = BrBean.apTablePrefix + pTableAZ1001.getSqlName();

		sql += "ALTER TABLE "+ tableName + " " + action + " "
				+ columnName + " " + dataType;

		if ( action.equals( ACTION_ADD ) && ! dataType.toUpperCase().contains( "TEXT" ) )
			sql += " "+ newColumnDefaultValue( pFieldAZ1002 );

		if ( Global.sqlSyntax.dbIsMs()
				&& ! sql.endsWith( "NULL" )
				&& ACTION_ADD.equals( action )
				 && ! dataType.toUpperCase().contains( "TEXT" ) )
			sql += " WITH VALUES";

		if ( pFieldAZ1002.getSqlName().trim().isEmpty() )
			Global.exceptionOut( here +"still got a blank field for "
					+ pFieldAZ1002.getModuleId() + pFieldAZ1002.getTableId()
					+ pFieldAZ1002.getFieldId());

		boolean debugIs = Global.debugMode;
		Global.debugMode = true;
		PrintStream stdErr = System.err;
		ByteArrayOutputStream errorSink = new ByteArrayOutputStream();
		PrintStream captureRigamarole = new PrintStream(
				errorSink );

		// ¶ redirect error stream, so we can analyze it ; thread risky
		try {
			System.setErr(
					captureRigamarole );
		}
		catch( SecurityException se ) {
			captureRigamarole.print(
					"couldn't capture stderr, unable to recapture swallowed exception" );
			Global.exceptionOut(
					here +"couldn't redirect stderr, to ourselves", se );
		}

		List<String> statements = new ArrayList<>();
		String howToDropConstraint = "ALTER TABLE %s DROP CONSTRAINT %s";
		statements.add(
				sql );

		try {
			boolean worked = Global.executeUpdate(
					statements );
			System.err.flush();

			if ( ! worked ) {
				String hoardedException = errorSink.toString();

				if ( Global.sqlSyntax.dbIsMs()
						&& hoardedException.contains(
								"code 5074" ) ) {
					/* ¶ expecting- java.sql.BatchUpdateException: The object 'DF__apmfWorkO__quali__6AE1F39F'
					 * is dependent on column 'qualityClausesId'. */
					int startInd = hoardedException.indexOf( "'" );
					int endInd = hoardedException.indexOf( "'", startInd +1 );
					String constraintName = hoardedException.substring( startInd +1, endInd );
					String dropInitialConstraint = String.format(
							howToDropConstraint,
							tableName,
							constraintName );
					statements.clear();
					statements.add(
							dropInitialConstraint );
					statements.add(
							sql );

					worked = Global.executeUpdate(
							statements );
					System.err.flush();

					if ( ! worked ) {
						beanProblems += tableName +"."+ Global.sqlSyntax.getReservedWordColumn(
								columnName );
					}
				}
			}
		}
		catch ( Exception e ) {
			beanProblems += "unable to " + action + " " + pFieldAZ1002.getModuleId()
					+ pFieldAZ1002.getTableId() +"."+ pFieldAZ1002.getFieldId() + "\n\t" + sql;
		}

		Global.debugMode = debugIs;
		System.setErr(
				stdErr );
	}


	/** 'default-keyphrase value' with some interpretation of value so
	 * invalid defaults don't prevent adding columns */
	private String newColumnDefaultValue( beanAZ1002 pFieldAZ1002 )
	{
		final String here = cl +" ncdv ", nullIsFine = " NULL";
		if ( pFieldAZ1002 == null || ! pFieldAZ1002.activeData )
		{
			return nullIsFine;
		}
		beanAll typeMapAware = new beanAll(
				pFieldAZ1002.getModuleId(), pFieldAZ1002.getTableId() );
		String keyword = "DEFAULT ";
		switch ( typeMapAware.getTypeById( pFieldAZ1002.getFieldId() ) )
		{
			case STRING :
			{
				if ( pFieldAZ1002.getDefaultValue() == null
						|| pFieldAZ1002.getDefaultValue().isEmpty() )
				{
					return keyword +"''";
				}
				else
				{
					return keyword +" '"+ pFieldAZ1002.getDefaultValue()
							.replaceAll( "'", "" ) +"'";
				}
			}
			case INTEGER :
			case TIME :
			{
				if ( pFieldAZ1002.getDefaultValue() == null
						|| pFieldAZ1002.getDefaultValue().isEmpty() )
				{
					return keyword +"0";
				}
				else
				{
					try
					{
						return keyword + Integer.parseInt(
								pFieldAZ1002.getDefaultValue() );
					}
					catch ( NumberFormatException nfe )
					{
						Global.exceptionOut( here +"invalid int default "
								+ pFieldAZ1002.getDefaultValue() +" for "
								+ pFieldAZ1002.getSqlName() );
						return keyword +"0";
					}
				}
			}
			case DOUBLE :
			case FLOAT :
			{
				if ( pFieldAZ1002.getDefaultValue() == null
						|| pFieldAZ1002.getDefaultValue().isEmpty() )
				{
					return keyword +"0";
				}
				else
				{
					try
					{
						return keyword + Double.parseDouble(
								pFieldAZ1002.getDefaultValue() );
					}
					catch ( NumberFormatException nfe )
					{
						Global.exceptionOut( here +"invalid float default "
								+ pFieldAZ1002.getDefaultValue() +" for "
								+ pFieldAZ1002.getTableId() +"-"
								+ pFieldAZ1002.getSqlName() );
						return keyword +"0";
					}
				}
			}
			case BOOLEAN_MS :
			case BOOLEAN_MY :
			{
				if ( pFieldAZ1002.getDefaultValue() == null
						|| pFieldAZ1002.getDefaultValue().isEmpty()
						|| pFieldAZ1002.getDefaultValue()
							.toLowerCase().equals( "false" ) )
				{
					return keyword + Global.sqlBool( false );
				}
				else if ( pFieldAZ1002.getDefaultValue()
						.toLowerCase().equals( "true" ) )
				{
					return keyword + Global.sqlBool( true );
				}
				else if ( pFieldAZ1002.getDefaultValue().equals( "0" )
						|| pFieldAZ1002.getDefaultValue().equals( "1" ) )
				{
					return keyword + pFieldAZ1002.getDefaultValue(); // ¶ 1 or 0
				}
				else
				{
					return nullIsFine;
				}
			}
			case DATE_UTIL :
			case DATE_SQL_BONUS :
			case DATE_SQL :
			{
				if ( pFieldAZ1002.getDefaultValue() != null
						&& pFieldAZ1002.getDefaultValue()
							.toLowerCase().contains( "today" ) )
				{
					if ( typeMapAware.getTypeById( pFieldAZ1002.getFieldTypeId() )
							== FieldDataType.DATE_SQL || Global.sqlSyntax.dbIsMs() )
					{
						return keyword + Global.sqlSyntax.getCurrentDate();
						// ¶ mY only allowed literals, not expressions, before v8.0.13
					}
					else
					{
						return nullIsFine;
					}
				}
				else
				{
					return nullIsFine;
				}
			}
			default :
			{
				return nullIsFine;
			}
		}
	}


	private void createTable( beanAll testerBean )
	{
		Global.executeUpdate( "DROP table " + testerBean.tableName );

		beanAZ1002 chanAZ1002 = new beanAZ1002();
		final String constraintColumn = "CONSTRAINT_NAME",
				informationSchema = "INFORMATION_SCHEMA",
				tableNameColumn = "Table_Name";
		String keyconstraint = ", PK_" + testerBean.tableName + ",";
		String dropConstraintList = "";
		String columnUsageTable, dbNameColumn ;
		if ( Global.sqlSyntax.dbIsMs() )
		{
			columnUsageTable = "CONSTRAINT_COLUMN_USAGE";
			dbNameColumn = "CONSTRAINT_CATALOG";
		}
		else
		{
			columnUsageTable = "KEY_COLUMN_USAGE";
			dbNameColumn = "CONSTRAINT_SCHEMA";
		}
		String  findPkConstraints = new SqlStr()
				.SELECT( constraintColumn )
				.FROM( informationSchema +"."+ columnUsageTable )
				.WHERE().equalQri( tableNameColumn, testerBean.tableName )
				.AND().equalQri( dbNameColumn, Global.dbName )
				.toString();
		Set<String> constraintNames = new HashSet<>( 2 );
		try 
		( ResultSet existingConstraints = Global.executeQuery( findPkConstraints ); )
		{
			while ( existingConstraints.next() )
			{
				constraintNames.add( existingConstraints.getString( constraintColumn ) );
			}
		}
		catch ( Exception e )
		{
			// failing is a non event here
		}
		if ( ! constraintNames.isEmpty() )
		{
			SqlStr removeConstraints = new SqlStr()
					.hack( "ALTER TABLE" )
					.hack( testerBean.tableName )
					.hack( "DROP CONSTRAINT" );
			for ( String currConstraint : constraintNames )
			{
				removeConstraints = removeConstraints
						.hack( currConstraint ).c();
			}
			removeConstraints = removeConstraints.removeTrailingComma();
			Global.executeUpdate( removeConstraints.toString() );
		}
		String keyParts = "";
		for ( int ind = 0; ind < testerBean.keyNames.size(); ind++ )
		{
			chanAZ1002.readData( testerBean.moduleId, testerBean.tableId,
					testerBean.keyIds.get( ind ) );
			String constraint = "";
			// if (Global.sqlSyntax.dbIsMs())
			// constraint="CONSTRAINT "+testerBean.moduleId+testerBean.tableId+testerBean.keyIds.get(i)+"default";

			keyParts += testerBean.keyNames.get( ind ) + " VARCHAR("
					+ chanAZ1002.getFieldLength() + ") " + constraint
					+ " DEFAULT '' not null, ";
		}
		String createTable = "CREATE TABLE " + testerBean.tableName + " (" +
				keyParts +"CONSTRAINT PK_" + testerBean.tableName + " PRIMARY KEY ("
				+ testerBean.keyNames.toStringList() + ")) ";
		Global.executeUpdate( createTable );
		Global.lineOut( createTable, Level.INFO );
	}


	private void showResults()
	{
		String here = cl + "sr ";
		if ( beanProblems.isEmpty() )
		{
			SCREEN_CODE.showExpiringDialog( "", "Encountered no problems" );
			Global.lineOut( here + "found no problems" );
		}
		else
		{
			Global.exceptionOut( here + beanProblems );
			notesEditor notesObject = new notesEditor();
			notesObject.setText( beanProblems );
			SCREEN_CODE.addScreenToMainFrame( notesObject );
		}
	}


	/** Field records in one but not the other, not living column definitions. @return [ field sql name ] */
	public static Collection<String> fieldsExistInNewDbButNotOldDb(
			String dbWithFreshFields, String dbWithStaleFields, beanAZ1001 pTableAZ1001
	) {
		final String here = cl +"feindbnod ";
		String freshAlias = "newD",  staleAlias = "oldD";
		SqlStr relevantFieldTemplate = new SqlStr(), subselectAcrossDb = new SqlStr();
		WorxProperties startupStyle = Global.getStartupProperties();
		if ( startupStyle != null )
		{
			relevantFieldTemplate.setCollationStyle( Global.getDatabaseCollation() );
			subselectAcrossDb.setCollationStyle( Global.getDatabaseCollation() );
		}
		String sqlOfNewFields = relevantFieldTemplate
				.SELECT()
				.col( freshAlias, beanAZ1002.snSqlName )
				.FROM( dbWithFreshFields +"."+ Global.sqlSyntax.getSchemaName()
						+ beanAZ1002.fullSqlTableName ).AS( freshAlias )
				.WHERE().trueExpression()
				.AND().equal( freshAlias, beanAZ1002.snModuleId, pTableAZ1001.getModuleId(), Arg.RIGHT, true )
				.AND().equal( freshAlias, beanAZ1002.snTableId, pTableAZ1001.getTableId(), Arg.RIGHT, true )
				.AND().equalQno( freshAlias, beanAZ1002.snIsJava, SqlStr.trueV )
				// ¶ using this version of notEqual to tell it to check collation
				.AND().notEqual( freshAlias, beanAZ1002.snFieldId, "A000", Arg.RIGHT, true )
				.AND().notEqual( freshAlias, beanAZ1002.snSqlName, "", Arg.RIGHT, true )
				.AND().notEqual( freshAlias, beanAZ1002.snFieldTypeId, "CR", Arg.RIGHT, true )
				.AND().NOT_IN( freshAlias, beanAZ1002.snFieldId, Arg.NEITHER, true, subselectAcrossDb
						.SELECT().col( staleAlias, beanAZ1002.snFieldId )
						.FROM( dbWithStaleFields +"."+ Global.sqlSyntax.getSchemaName()
								+ beanAZ1002.fullSqlTableName ).AS( staleAlias )
						.WHERE().trueExpression()
						// ¶ collation aware, as we're comparing across db/schema
						.AND().equal( staleAlias, beanAZ1002.snModuleId, pTableAZ1001.getModuleId(), Arg.RIGHT, true )
						.AND().equal( staleAlias, beanAZ1002.snTableId, pTableAZ1001.getTableId(), Arg.RIGHT, true )
						.AND().equalQno( freshAlias, beanAZ1002.snIsJava, SqlStr.trueV )
						.AND().notEqual( freshAlias, beanAZ1002.snFieldId, "A000", Arg.RIGHT, true )
						.AND().notEqual( freshAlias, beanAZ1002.snSqlName, "", Arg.RIGHT, true )
						.AND().notEqual( freshAlias, beanAZ1002.snFieldTypeId, "CR", Arg.RIGHT, true )
						.toString() )
				.toString();
		Collection<String> fieldsThatDoNotYetExist = new HashSet<>();
		String[] fieldsWrapped = beanAZ1002.getColumn( sqlOfNewFields, beanAZ1002.snSqlName );
		if ( beanAll.getColumnWasEmpty( fieldsWrapped ) )
			return fieldsThatDoNotYetExist;
		else
			for ( String maybeName : fieldsWrapped )
				if ( maybeName != null && ! maybeName.isEmpty() )
					fieldsThatDoNotYetExist.add( maybeName );
		return fieldsThatDoNotYetExist;
	}


	/** Lists the deprecated columns of all the tables indicated.
	 * Empty suspectTables implies &quot;check all tables of db&quot;.
	 * Arg format is [0-bdkModule 1-bdkTable]
	 * Return format is {sqlName(of table) : [sqlName](of column) } */
	public static Map<String, List<String>> getExtraneousColumnsOfDb(
			List<String[]> suspectTables
	) {
		final String here = cl +"gecod ";
		Map<String, List<String>> deprecatedColumnsOfTables = new TreeMap<>();
		if ( suspectTables.isEmpty() )
		{
			suspectTables = getBdkModuleTableOfAll( suspectTables );
			if ( suspectTables.isEmpty() )
			{
				throw new RuntimeException( "No table records in the table table" );
			}
		}
		List<String> deprecatedColumns;
		String sqlTableName, columnQuestion;
		final int modInd = 0, tableInd = modInd +1, expectedSize = tableInd +1;
		final int rsColInd = 1;
		for ( String[] fullTableId : suspectTables )
		{
			if ( fullTableId.length < expectedSize )
			{
				continue; // le sigh
			}
			deprecatedColumns = new varArray<>();
			sqlTableName = "";
			columnQuestion = Global.sqlSyntax.queryExtraneousColumnsOf(
					fullTableId[ modInd ], fullTableId[ tableInd ] );
			try ( ResultSet columnInfo = Global.executeQuery( columnQuestion ) )
			{
				if ( columnInfo != null && columnInfo.next() )
				{
					sqlTableName = Global.getSqlName(
							fullTableId[ modInd ] + fullTableId[ tableInd ] );
					do
					{
						String tempForCol = columnInfo.getString( rsColInd );
						if ( ! ( tempForCol == null || tempForCol.isEmpty() ) )
						{
							deprecatedColumns.add( new String( tempForCol ) );
						}
					}
					while ( columnInfo.next() );
				}
			}
			catch ( SQLException se )
			{
				Global.exceptionOut( here +"couldn't get extraneous columns"
						+ "for "+ fullTableId[ modInd ] + fullTableId[ tableInd ], se );
			}
			if ( ! deprecatedColumns.isEmpty() )
			{
				deprecatedColumnsOfTables.put( sqlTableName, deprecatedColumns );
			}
		}
		return deprecatedColumnsOfTables;
	}


	/** list with array of [ module, table ] for all bdk noted tables */
	private static List<String[]> getBdkModuleTableOfAll(
			List<String[]> suspectTables
	) {
		beanAZ1001 chanTable = new beanAZ1001();
		String allTables = "1 = 1";
		if ( chanTable.read( allTables ) )
		{
			int modInd = 0, tableInd = modInd +1;
			for ( List<String> compoundId : chanTable.selectedKeys )
			{
				suspectTables.add( new String[]{ compoundId.get( modInd ),
						compoundId.get( tableInd ) } );
			}
		}
		return suspectTables;
	}


	/** Removes the columns of the tables indicated.
	 * columnsOfTables format is { sqlName(of table) : [ sqlName(of column) ] }
	 * Returns list of failures */
	public static List<String> removeColumnsOf(
			Map<String, List<String>> columnsOfTables, String updateLogId
	) {
		final String here = cl +"rco ";
		List<String> problems = new varArray<>(), statements = new ArrayList<>();
		String howToDropColumn = "ALTER TABLE %s DROP COLUMN %s",
				howToDropConstraint = "ALTER TABLE %s DROP CONSTRAINT %s";
		boolean wantsFeedback = Global.levelIsOkayFor( Level.INFO );
		int columnsRemoved, columnsTotal;
		// ¶ mS guidance is courtesy stack overflow user pvolders, in https://stackoverflow.com/a/4117406

		for ( String tableName : columnsOfTables.keySet() )
		{
			List<String> unwantedColumns = columnsOfTables.get( tableName );
			columnsRemoved = 0;
			columnsTotal = unwantedColumns.size();

			for ( String columnName : unwantedColumns ) {
				statements.clear();
		    	// ¶ ensuring we capture any error, since it isn't typically accessible outside
		    	boolean debugIs = Global.debugMode;
		    	Global.debugMode = true;
		    	PrintStream stdErr = System.err;
		    	ByteArrayOutputStream errorSink = new ByteArrayOutputStream();
		    	PrintStream captureRigamarole = new PrintStream(
						errorSink );

				// ¶ redirect error stream ; thread risky
		    	try
		    	{
		    		System.setErr(
							captureRigamarole );
			    }
			    catch( SecurityException se )
			    {
			    	captureRigamarole.print(
							"couldn't capture stderr, unable to recapture swallowed exception" );
			    	Global.exceptionOut(
							here +"couldn't redirect stderr, to ourselves", se );
			    }

				Global.sqlSyntax.constraintsToRemoveBeforeDroppingColumn(
						statements, columnName, tableName );

				String dropColumnStatement = String.format(
						howToDropColumn,
						tableName,
						Global.sqlSyntax.getReservedWordColumn(
								columnName ) );
		    	statements.add(
						dropColumnStatement );
				boolean worked = Global.executeUpdate(
						statements );
				System.err.flush();

				if ( ! worked ) {
					String hoardedException = errorSink.toString();

					if ( Global.sqlSyntax.dbIsMs() && hoardedException.contains( "code 5074" ) ) {
						/* ¶ expecting- java.sql.BatchUpdateException: The object 'DF__apmfWorkO__quali__6AE1F39F'
						 * is dependent on column 'qualityClausesId'. */
						int startInd = hoardedException.indexOf( "'" );
						int endInd = hoardedException.indexOf( "'", startInd +1 );
						String constraintName = hoardedException.substring( startInd +1, endInd );
						String dropInitialConstraint = String.format(
								howToDropConstraint,
								tableName,
								constraintName );
						statements.set(
								0, dropInitialConstraint );
						worked = Global.executeUpdate(
								statements );
						System.err.flush();

						if ( ! worked ) {
							problems.add(
									tableName +"."+ Global.sqlSyntax.getReservedWordColumn( columnName ) );
						}
					}
				}
				else
				{
					if ( wantsFeedback )
						Global.lineOut( cl +"rco deleted "+ tableName +"."+ columnName
								+" n"+ columnsRemoved++ +"/"+ columnsTotal );
					updateDetailFor( updateLogId, "Removed col "+ tableName +"."+ columnName, "remove columns" );
				}

		    	Global.debugMode = debugIs;
				System.setErr( stdErr );
			}
		}

		return problems;
	}


	/** Presents user with list of field records in metadata db that aren't in
	 * db of current context. This involves showing how many fields are new
	 * for tables over a threshhold (1e5 records), as these take a noticable
	 * time to Alter. */
	public void showEstimateOfAddingFields(
	) {
		final String here = cl +"seoaf ";
		String metaDataDb = "metadata", mdAlias = "newD",
				replace = "%s", wfAlias = "old";
		SqlStr relevantFieldTemplate = new SqlStr(),
			subselectAcrossDb = new SqlStr(),
			resizeFieldTemplate = new SqlStr();
		WorxProperties startupStyle = Global.getStartupProperties();
		if ( startupStyle != null )
		{
			relevantFieldTemplate.setCollationStyle( Global.getDatabaseCollation() );
			subselectAcrossDb.setCollationStyle( Global.getDatabaseCollation() );
			resizeFieldTemplate.setCollationStyle( Global.getDatabaseCollation() );
		}
		// ¶ 2 format replacements: mod,table
		String sqlOfNewFields = relevantFieldTemplate
				.SELECT().COUNT( "1" )
				.FROM( metaDataDb +"."+ Global.sqlSyntax.getSchemaName()
						+ beanAZ1002.fullSqlTableName ).AS( mdAlias )
				.WHERE().trueExpression()
				.AND().equal( SqlStr.al( mdAlias, beanAZ1002.snModuleId ), replace, Arg.RIGHT, true )
				.AND().equal( SqlStr.al( mdAlias, beanAZ1002.snTableId ), replace, Arg.RIGHT, true )
				.AND().equalQno( mdAlias, beanAZ1002.snIsJava, SqlStr.trueV )
				.AND().notEqual( SqlStr.al( mdAlias, beanAZ1002.snFieldId ), "A000", Arg.RIGHT, true )
				.AND().notEqual( SqlStr.al( mdAlias, beanAZ1002.snSqlName ), "", Arg.RIGHT, true )
				.AND().notEqual( SqlStr.al( mdAlias, beanAZ1002.snFieldTypeId ), "CR", Arg.RIGHT, true )
				.AND().NOT_IN(
						SqlStr.al( mdAlias, beanAZ1002.snFieldId ),
						Arg.NEITHER,
						true,
						subselectAcrossDb
							.SELECT().col( wfAlias, beanAZ1002.snFieldId )
							.FROM( Global.dbName +"."+ Global.sqlSyntax.getSchemaName()
									+ beanAZ1002.fullSqlTableName ).AS( wfAlias )
							.WHERE().trueExpression()
							// ¶ collation aware as we're comparing across db/schema
							.AND().equal( SqlStr.al( mdAlias, beanAZ1002.snModuleId ),
									SqlStr.al( wfAlias, beanAZ1002.snModuleId ),
									Arg.NEITHER,
									true )
							.AND().equal( SqlStr.al( mdAlias, beanAZ1002.snTableId ),
									SqlStr.al( wfAlias, beanAZ1002.snTableId ),
									Arg.NEITHER,
									true )
						.toString() )
				.toString();
		// ¶ 2 format replacements: mod,table
		String sqlOfResizableFields = resizeFieldTemplate
				.SELECT().COUNT( "1" )
				.FROM( metaDataDb +"."+ Global.sqlSyntax.getSchemaName() + beanAZ1002.fullSqlTableName ).AS( mdAlias )
				.JOIN( SqlStr.Arg.INNER.op(),
						beanAZ1002.fullSqlTableName,
						wfAlias,
						mdAlias,
						beanAZ1002.snModuleId,
						beanAZ1002.snModuleId,
						true )
				.AND().equal( SqlStr.al( mdAlias, beanAZ1002.snTableId ),
						SqlStr.al( wfAlias, beanAZ1002.snTableId ),
						Arg.NEITHER,
						true )
				.AND().equal( SqlStr.al( mdAlias, beanAZ1002.snFieldId ),
						SqlStr.al( wfAlias, beanAZ1002.snFieldId ),
						Arg.NEITHER,
						true )
				.WHERE().trueExpression()
				.AND().equal( SqlStr.al( mdAlias, beanAZ1002.snModuleId ), replace, Arg.RIGHT, true )
				.AND().equal( SqlStr.al( mdAlias, beanAZ1002.snTableId ), replace, Arg.RIGHT, true )
				.AND().notEqual(
						SqlStr.al( mdAlias, beanAZ1002.snMaximumLength ),
						SqlStr.al( wfAlias, beanAZ1002.snMaximumLength ),
						Arg.NEITHER,
						false )
				.toString();
		String recordsOfTable = new SqlStr()
				.SELECT().COUNT( Integer.toString( 1 ) )
				.FROM( "" ).toString();
		Map<String, Triple<Integer, Integer, Integer>> tableDelta = new TreeMap<>();
				// ¶ { tableId : < newFields, resizeFields, recordCount > }
		beanAZ1001 chanTableAZ1001 = new beanAZ1001(); 
		chanTableAZ1001.read( new SqlStr().trueExpression()
				.AND().NOT_LIKE_Qri( beanAZ1002.snTableId, "_1__" ) // ¶ excluding bdk internal note tables
				.AND().NOT_LIKE_Qri( beanAZ1002.snTableId, "_2__" ) // ¶ excluding bdk internal other tables
				.toString());
		String tableName;
		int onlyColumnInd = 1; // 1 indexed, le sigh
		int tiMod = 0, tiTable = tiMod +1;
		int lotsOfRecordsThreshold = 10_000 -1;
		for ( varArray<String> tableId : chanTableAZ1001.selectedKeys )
		{
			Integer newFields = Integer.valueOf( 0 );
			Integer resizeFields = Integer.valueOf( 0 );
			tableName = Global.getSqlName( tableId.get( tiMod ) + tableId.get( tiTable ) );

			try ( ResultSet newFieldInfo = Global.executeQuery(
					String.format( sqlOfNewFields,
							tableId.get( tiMod ), tableId.get( tiTable ),
							tableId.get( tiMod ), tableId.get( tiTable ) ) ); )
			{
				if ( newFieldInfo.next() )
					newFields = newFieldInfo.getInt( onlyColumnInd );
			}
			catch ( SQLException se )
			{
				Global.exceptionOut( here +"couldn't get new fields of "+ tableName, se );
			}
			catch( NullPointerException npe )
			{
				SCREEN_CODE.showExpiringDialog(
						"Check for sql (collation?) problem in output, from DbFixFields" );
				return;
			}

			try ( ResultSet resizeFieldInfo = Global.executeQuery(
						  String.format( sqlOfResizableFields,
								  tableId.get( tiMod ), tableId.get( tiTable ) ) ); )
			{
				if ( resizeFieldInfo.next() )
					resizeFields = resizeFieldInfo.getInt( onlyColumnInd );
			}
			catch ( SQLException se )
			{
				Global.exceptionOut( here +"couldn't get resize needed fields of "+ tableName, se );
			}
			catch( NullPointerException npe )
			{
				SCREEN_CODE.showExpiringDialog(
						"Check for sql (collation?) problem in output, from DbFixFields" );
				return;
			}

			if ( newFields > 0 || resizeFields > 0 )
			{
				try ( ResultSet recordInfo = Global.executeQuery( recordsOfTable + tableName ); )
				{
					if ( recordInfo.next() )
					{
						tableDelta.put( tableName,
								new ImmutableTriple<>( newFields, resizeFields, recordInfo.getInt( onlyColumnInd ) ) );
					}
				}
				catch ( SQLException se )
				{
					Global.exceptionOut( here +"couldn't count records of "+ tableName, se );
				}
				catch( NullPointerException npe )
				{
					SCREEN_CODE.showExpiringDialog(
							"Check for sql (collation?) problem in output, from DbFixFields" );
					return;
				}
			}
		}
		if ( tableDelta.isEmpty() )
			SCREEN_CODE.showExpiringDialog( "No db changes" );
		else
		{
			StringBuilder wordVector = new StringBuilder( "Fields in metadata that don't match this db\n" );
			for ( String tableNameToPrint : tableDelta.keySet() )
			{
				wordVector.append( Global.newLine );
				wordVector.append( tableNameToPrint );
				Triple<Integer, Integer, Integer> newFields_resizeFields_recordCount = tableDelta.get( tableNameToPrint );
				if ( newFields_resizeFields_recordCount.getLeft() > 0 )
				{
					wordVector.append( "; new-" );
					wordVector.append( newFields_resizeFields_recordCount.getLeft() );
				}
				if ( newFields_resizeFields_recordCount.getMiddle() > 0 )
				{
					wordVector.append( "; resize-" );
					wordVector.append( newFields_resizeFields_recordCount.getMiddle() );
				}
				if ( newFields_resizeFields_recordCount.getRight() > lotsOfRecordsThreshold )
				{
					wordVector.append( ". records-" );
					wordVector.append( String.format( "%,d", newFields_resizeFields_recordCount.getRight() ) );
				}
			}
			notesEditor frame = new notesEditor();
			frame.setText( wordVector.toString() );
			SCREEN_CODE.addScreenToMainFrame( frame );
		}
	}


	public void setExerciseAllRecords(
			boolean exerciseAllRecords
	) {
		this.exerciseAllRecords = exerciseAllRecords;
	}


	/** A means of restricting to selected tables by moduleId : tableId pairs. */
	public void setTableScope(
			List<Pair<String, String>> pScopeAsModTable
	) {
		if ( pScopeAsModTable != null )
		{
			limitTableScopeTo = pScopeAsModTable;
		}
	}


	/** Probes whether the update log tables are writable */
	public static boolean updateLogTableExists(
	) {
		String here = cl +"ule ";
		Boolean whetherDid = (Boolean)Global.getVar( WHETHER_UPDATE_LOG_KEY );
		if ( whetherDid != null && whetherDid )
			return whetherDid;
		beanAZ1026 chanUlogAZ1026 = new beanAZ1026();
		beanAZ1326 chanUdetailAZ1326 = new beanAZ1326();
		final String detailCanaryId = "0010";
		if ( chanUlogAZ1026.readData( UPDATE_LOG_CANARY_ID ) )
		{
			// ¶ writing to check whether we've resized columns
			if ( ! chanUdetailAZ1326.readData( UPDATE_LOG_CANARY_ID, detailCanaryId ) )
			{
				chanUdetailAZ1326.setUpdateLogId( UPDATE_LOG_CANARY_ID );
				chanUdetailAZ1326.setUpdateDetailsId( detailCanaryId );
				withValuesForCanary( chanUdetailAZ1326 );
			}
		}
		else
		{
			// ¶ maybe the table exists, but we've not written it yet (unlikely)
			chanUlogAZ1026.setUpdateLogId( UPDATE_LOG_CANARY_ID );
			chanUlogAZ1026.setUpdateDate( Global.getDay() );
			chanUlogAZ1026.setUpdatedBy( Global.username );
			chanUlogAZ1026.setUpdateLogDesc( "Canary record to ensure we can verify this table exists" );
			chanUlogAZ1026.setReasonForTheUpdate( "Just a preparatory check" );
			chanUdetailAZ1326.setUpdateLogId( UPDATE_LOG_CANARY_ID );
			chanUdetailAZ1326.setUpdateDetailsId( detailCanaryId );
			chanUdetailAZ1326 = withValuesForCanary( chanUdetailAZ1326 );
		}
		whetherDid = chanUlogAZ1026.writeData() && chanUdetailAZ1326.writeData();
		Global.setVar( WHETHER_UPDATE_LOG_KEY, whetherDid );
		return whetherDid;
	}


	private static beanAZ1326 withValuesForCanary(
			beanAZ1326 pUdetailAZ1326
	) {
		pUdetailAZ1326.setDbFixDescription( "Just a prepatory check" );
		pUdetailAZ1326.setRevisedBy( Global.username );
		pUdetailAZ1326.setRevisedDate( Global.getDay() );
		pUdetailAZ1326.setRevisedTime( AdjustsTime.bdkRevisedTimeNow() );
		pUdetailAZ1326.setSiteId( Global.sessionSiteId );
		pUdetailAZ1326.setUpdateDetailsDesc( "Canary record validates we can write u detail records" );
		return pUdetailAZ1326;
	}


	/** Write an arbitrary record for this table, to ensure that the schema matches the bean.
	 @param pTableAZ1001 table record to write for
	 @param pFieldAZ1002 field record to find the first key of this table
	 */
	private void writeRecordFor(
			beanAZ1001 pTableAZ1001, beanAZ1002 pFieldAZ1002
	) {
		if ( pTableAZ1001.getTableId().isEmpty()
				|| ! pFieldAZ1002.read(
						new SqlStr().trueExpression()
								.AND().equalQri(
										beanAZ1002.snModuleId, pTableAZ1001.getModuleId() )
								.AND().equalQri(
										beanAZ1002.snTableId, pTableAZ1001.getTableId() )
								.AND().LIKE_Qri(
										beanAZ1002.snFieldId, "C___" )
								.ORDER_BY(
										beanAZ1002.snFieldId, SqlStr.Arg.ASC )
								.toString() ) )
			return;

		/* ¶
		check for a record
		if a record does not exist
			create a record

		create an instance of BrBean
		write the record as is with BrBean

		if a record did not exist
			delete it
		*/

		boolean foundSomeRecord = false;
		String[] sqlNamesAsArray = new String[ pFieldAZ1002.selectedKeys.size() ];
		int snaIndex = 0;

		do {
			sqlNamesAsArray[ snaIndex ] = pFieldAZ1002.getSqlName();
			snaIndex += 1;
		} while ( pFieldAZ1002.readNext() );

		String fallbackId = "y";
		String fullTableName = beanAZ1001.apTablePrefix + pTableAZ1001.getSqlName();
		String[] idsOfTable = new String[ sqlNamesAsArray.length ];
		String queryForSomeRecord = new SqlStr()
				.SELECT(
						false, SqlStr.Arg.NEITHER, 0, Arrays.asList( sqlNamesAsArray ) )
				.FROM( fullTableName )
				.WHERE().trueExpression()
				.limitEnd( 1 )
				.toString();
		Object[][] rawIdsOfTable = Global.readTable(
				queryForSomeRecord, sqlNamesAsArray );

		if ( rawIdsOfTable.length > 0 && rawIdsOfTable[ 0 ].length > 0 ) {
			foundSomeRecord = true;
			Object[] rawRecordIdRow = rawIdsOfTable[ 0 ];

			for ( int columnIndex = 0; columnIndex < sqlNamesAsArray.length; columnIndex += 1 ) {
				idsOfTable[ columnIndex ] = (String)rawRecordIdRow[ columnIndex ];
			}
		}
		else {
			SqlStr statementInsertTemporaryRecord = new SqlStr()
					.INSERT_INTO(
							fullTableName )
					.lPar();

			for ( String s : sqlNamesAsArray ) {
				statementInsertTemporaryRecord
						.col(
								"", s ).c();
			}

			statementInsertTemporaryRecord.removeTrailingComma();
			statementInsertTemporaryRecord
					.rPar()
					.VALUES()
					.lPar();

			for ( int columnIndex = 0; columnIndex < sqlNamesAsArray.length; columnIndex += 1 ) {
				statementInsertTemporaryRecord
						.col(
								"", "'"+ fallbackId +"'" ).c();
				idsOfTable[ columnIndex ] = fallbackId;
			}

			statementInsertTemporaryRecord.removeTrailingComma();
			statementInsertTemporaryRecord
					.rPar();

			Global.executeUpdate(
					statementInsertTemporaryRecord.toString() );
		}

		String classpath = "rise.bean"+ pTableAZ1001.getModuleId() + pTableAZ1001.getTableId();

		try {
			Class<?> recordSkeleton = Class.forName(
					classpath );
			BrBean maskedRecord = (BrBean)recordSkeleton.getDeclaredConstructor().newInstance();
			maskedRecord.readAllOf(
					idsOfTable, sqlNamesAsArray );
			maskedRecord.writeData();
		}
		catch ( NoSuchMethodException cnfe ) {
			if ( Global.levelIsOkayFor(
					Level.INFO ) )
				Global.exceptionOut(
						"no constructor for "+ classpath, cnfe );
		}
		catch ( ClassNotFoundException | IllegalAccessException cnfe ) {
			if ( Global.levelIsOkayFor(
					Level.INFO ) )
				Global.exceptionOut(
						"class "+ classpath +" does not exist", cnfe );
		}
		catch ( InvocationTargetException ite ) {
			if ( Global.levelIsOkayFor(
					Level.INFO ) )
				Global.exceptionOut(
						"class "+ classpath +" not allowed to invoke default constructor", ite );
		}
		catch ( InstantiationException ie ) {
			if ( Global.levelIsOkayFor(
					Level.INFO ) )
				Global.exceptionOut(
						"class "+ classpath +" not allowed to instantiate with default constructor", ie );
		}

		if ( ! foundSomeRecord ) {
			SqlStr statementDeleteTemporaryRecord = new SqlStr()
					.DELETE(
							fullTableName )
					.WHERE().trueExpression();

			for ( int columnIndex = 0; columnIndex < sqlNamesAsArray.length; columnIndex += 1 ) {
				statementDeleteTemporaryRecord
						.AND().equalQri(
								sqlNamesAsArray[ columnIndex ], idsOfTable[ columnIndex ] );
			}

			Global.executeUpdate(
					statementDeleteTemporaryRecord.toString() );
		}
	}


	/** Allow checking whether the table exists again.
	 * @implNote A session should only check once, but a new session (after one that
	 * ensures the update log table exists) can check again. */
	public static void clearUpdateLogTableAwareness()
	{
		Global.setVar( WHETHER_UPDATE_LOG_KEY, null );
	}


}
















































