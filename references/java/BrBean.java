
/** &copy; beyondRelations, LLC */

package rise.model;

import java.sql.ResultSet;
import java.util.List;

import rise.Global;
import rise.jndi.SqlStr;

/** Common methods for our dao-beans */
public abstract class BrBean
{
	public static final String EIGHT_ZEROS = "0000"+"0000";
	public static final String SIX_ZEROS = "00"+"0000";
	public static final String FOUR_ZEROS = "0000";
	public static final String TWO_ZEROS = "00";
	/** When using the sqlName of an azTable record, which elides our prefix */
	public static final String apTablePrefix = "ap";
	/** sqlname of column for notes */
	public static final String snNotes = "notes";
	public static final String bdkFirstId = "C000",
			bdkSecondId = "C001",
			bdkThirdId = "C002",
			bdkDesc = "A001";
	public String notes;


	/** The moduleId of this record */
	public abstract String bdkModuleId(
	);


	/** The tableId of this record */
	public abstract String bdkTableId(
	);


	/** any real child will have segments, ex MF 4051 : 2 (C000,C001) */
	public abstract int segmentsInId(
	);


	/** Store the stringified values of this record in 'global space', keyed by field id. */
	public abstract void setArray(
	);


	public String getNotes()
	{
		return notes;
	}


	public void setNotes( String someText )
	{
		if ( someText == null )
		{
			notes = "";
		}
		else
		{
			notes = someText;
		}
	}


	/** a means of replacing the value of the specified string attribute of this record */
	public abstract boolean set( String colIdOrName, String value );


	/** Adopt attributes of corresponding record, if it exists */
	public abstract boolean read( String whereClause );


	@Deprecated
	/** Adopt record, even with partial id */
	public boolean adopt( List<String> someOfId )
	{
		return false;
	}


	@Deprecated // for heap's sake and less noise
	/** Adopt record, even with partial id; children supply the id names */
	protected boolean adopt( List<String> someOfId, String[] idSqlNames )
	{
		if ( someOfId == null || someOfId.isEmpty() )
		{
			padData();
			return false;
		}
		else
		{
			String whereClause = "1=1";
			int idInd = 0;
			for ( String supplied : someOfId )
			{
				if ( idInd >= idSqlNames.length )
				{
					break;
				}
				else
				{
					whereClause += " AND " + idSqlNames[ idInd++ ]
							+ " = '" + supplied + "'";
				}
			}
			return read( whereClause );
		}
	}


	/** Adopt record, even with partial id; children should override */
	public abstract boolean readAllOf( String... someOfId );


	/** Adopt record, even with partial id; children supply the id names */
	public boolean readAllOf(
			String[] someOfId, String[] idSqlNames
	) {
		if ( someOfId == null || someOfId.length < 1 || someOfId[ 0 ] == null || someOfId[ 0 ].isEmpty() ) {
			padData();
			return false;
		}
		else {
			SqlStr whereClause = new SqlStr().trueExpression();

			int idInd = 0;
			for ( String idValue : someOfId ) {
				if ( idInd >= idSqlNames.length )
					break;
				else
					whereClause
							.AND().equalQri( idSqlNames[ idInd++ ], idValue );
			}

			whereClause.ORDER_BY( "", SqlStr.Arg.ASC, idSqlNames );

			return read( whereClause.toString() );
		}
	}


	/** Adopt blank or default values for this record type */
    public abstract void padData();


	/** Persist entire record, report whether that succeeded */
    public abstract boolean writeData();


    /** Present arbitrary data, failures are blank strings */
	public Object[][] readTable(
			String sql, String[] cols
	) {
		ResultSet results = Global.executeQuery( sql );

		if ( results == null )
			return new Object[ 0 ][ 0 ];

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
		}

		Object tableArray[][] = new Object[ rowcount ][ colcount ];

		try
		{
			for ( int j = 0; j < rowcount; j++ )
			{
				results.next();

				for ( int i = 0; i < colcount; i++ )
				{
					tableArray[ j ][ i ] = results.getObject( cols[ i ] );

					if ( results.getObject( cols[ i ] ) == null )
						tableArray[ j ][ i ] = "";
				}
			}

			results.close();
		}
		catch ( Exception e )
		{
		}

		return tableArray;
	}


	/*
	public abstract String gBdkModuleId();


	public abstract String gBdkTableId();
	*/


	@Deprecated
	/** alias of @link rise.model.BrBean#getColumn(
	 * java.lang.String,java.lang.String)} */
	public String[] getCollumn(
			String query, String desiredField
	) {
		return getColumn( query, desiredField );
	}


	/** returns String[] with empty first and last spots */
	public static String[] getColumn(
			String sql, String field
	) {
		boolean countedAny = false;
		String[] column = null;

		try
		( ResultSet results = Global.executeQuery( sql ) ) {
			int count = 0;
			results.last();
			count = results.getRow();
			results.beforeFirst();
			countedAny = true;
			column = new String[ count + 2 ];
			column[ 0 ] = "";

			for ( int ind = 1; results.next(); ind++  ) {
				column[ ind ] = results.getString( field );
			}
		}
		catch ( Exception se )
		{
			if ( ! countedAny )
				return new String[ 2 ];
			else
				return column;
		}

		return column;
	}

}


















