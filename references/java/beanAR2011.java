 /*//BEAN00.5020
 This class connects the database and the presentation and logic //BEAN00.5035
 Generated 09/23/26 by PET010//BEAN00.5050
*///BEAN00.5065
 //BEAN00.5080
package rise;//BEAN00.5095
import java.sql.*;//BEAN00.5110
import java.text.*;//BEAN00.5125
/** arCustomerBillto *///BEAN00.1040
public class beanAR2011 extends rise.model.BrBean { // AZBEAN00.1055
    // AZBEAN01.1020
    // AZBEAN01 Declare Common Bean Vars // AZBEAN01.1040
    // objects for database linking // AZBEAN01.1055
    public int numResults = 0; // AZBEAN01.1085
    public String notes = ""; // AZBEAN01.1100
    public varArray<varArray<String>> selectedKeys = new varArray<>(); // AZBEAN01.1150
    public int currentKey = 0; // AZBEAN01.1160
    // Date Format for reading and writing sql dates // AZBEAN01.1175
    public boolean activeData = false; // AZBEAN01.1190
    private SimpleDateFormat gVarDateFormat = new SimpleDateFormat( "MM/dd/yyyy" ); // AZBEAN01.1210
    private java.util.Date utilDate = new java.util.Date(); // AZBEAN01.1225
    public static final String bdkModuleId = "AR", bdkTableId = "2011"; // AZBEAN01.1245
    public static final String fullSqlTableName = "aparCustomerBillto"; // AZBEAN01.1260
    // AZBEAN02 Radio Button Groups // AZBEAN02.1022
    // initialize radio button groups // AZBEAN02.1050
    public javax.swing.ButtonGroup CUST_TYPEGroup = new javax.swing.ButtonGroup(); // AZBEAN02.1180
    public javax.swing.ButtonGroup RELATIONSHIPGroup = new javax.swing.ButtonGroup(); // AZBEAN02.1180
    public javax.swing.ButtonGroup ACTIVEGroup = new javax.swing.ButtonGroup(); // AZBEAN02.1180
    public javax.swing.ButtonGroup SCRAPGroup = new javax.swing.ButtonGroup(); // AZBEAN02.1180
    public javax.swing.ButtonGroup UNIT_INGroup = new javax.swing.ButtonGroup(); // AZBEAN02.1180
    public javax.swing.ButtonGroup MIN_INGroup = new javax.swing.ButtonGroup(); // AZBEAN02.1180
    public javax.swing.ButtonGroup PO_MIN_INGroup = new javax.swing.ButtonGroup(); // AZBEAN02.1180
    // AZBEANA1.130
    // AZBEANA1 Index Strings // AZBEANA1.145
    public BeanIndex AZA001_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.customerBilltoDesc" ); // AZBEANA1.1135
    public BeanIndex AZA008_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.countryId" ); // AZBEANA1.1135
    public BeanIndex AZA009_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.countryId, aparCustomerBillto.countryStateId" ); // AZBEANA1.1135
    public BeanIndex AZA011_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.postalCode" ); // AZBEANA1.1135
    public BeanIndex AZA012_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.imageId" ); // AZBEANA1.1135
    public BeanIndex AZA018_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.currencyId" ); // AZBEANA1.1135
    public BeanIndex AZA020_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.customerId, aparCustomerBillto.attention" ); // AZBEANA1.1135
    public BeanIndex AZA021_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.customerId, aparCustomerBillto.contact" ); // AZBEANA1.1135
    public BeanIndex AZA035_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.manager" ); // AZBEANA1.1135
    public BeanIndex AZA043_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.customerShipToId" ); // AZBEANA1.1135
    public BeanIndex AZA044_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.defaultLocation" ); // AZBEANA1.1135
    public BeanIndex AZA045_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.arTermsId" ); // AZBEANA1.1135
    public BeanIndex AZA046_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.creditLimitId" ); // AZBEANA1.1135
    public BeanIndex AZA047_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.financeChargeId" ); // AZBEANA1.1135
    public BeanIndex AZA049_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.salesGroup" ); // AZBEANA1.1135
    public BeanIndex AZA050_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.shipZoneId" ); // AZBEANA1.1135
    public BeanIndex AZA051_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.shipMethodId" ); // AZBEANA1.1135
    public BeanIndex AZA054_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.customerGroupId" ); // AZBEANA1.1135
    public BeanIndex AZA055_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.customerLevelId" ); // AZBEANA1.1135
    public BeanIndex AZA056_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.customerClassId" ); // AZBEANA1.1135
    public BeanIndex AZA060_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.priceListId" ); // AZBEANA1.1135
    public BeanIndex AZA061_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.salesTerritoryId" ); // AZBEANA1.1135
    public BeanIndex AZA099_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.siteId" ); // AZBEANA1.1135
    public BeanIndex CREDIT_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.customerId, aparCustomerBillto.customerBilltoId" ); // AZBEANA1.1135
    public BeanIndex ENTIRE_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.customerId, aparCustomerBillto.customerBilltoId" ); // AZBEANA1.1135
    public BeanIndex HIDDEN_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.customerId, aparCustomerBillto.customerBilltoId" ); // AZBEANA1.1135
    public BeanIndex MASTER_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.customerId, aparCustomerBillto.customerBilltoId" ); // AZBEANA1.1135
    public BeanIndex SELECT_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aparCustomerBillto.customerId, aparCustomerBillto.customerBilltoId" ); // AZBEANA1.1135
    public void reindex() { // AZBEANA1.1170
    	AZA001_index.where = "1=1 "; // AZBEANA1.2060
    	AZA008_index.where = "1=1 "; // AZBEANA1.2060
    	AZA009_index.where = "1=1 "; // AZBEANA1.2060
    	AZA011_index.where = "1=1 "; // AZBEANA1.2060
    	AZA012_index.where = "1=1 "; // AZBEANA1.2060
    	AZA018_index.where = "1=1 "; // AZBEANA1.2060
    	AZA020_index.where = "1=1 "; // AZBEANA1.2060
    	AZA021_index.where = "1=1 "; // AZBEANA1.2060
    	AZA035_index.where = "1=1 "; // AZBEANA1.2060
    	AZA043_index.where = "1=1 "; // AZBEANA1.2060
    	AZA044_index.where = "1=1 "; // AZBEANA1.2060
    	AZA045_index.where = "1=1 "; // AZBEANA1.2060
    	AZA046_index.where = "1=1 "; // AZBEANA1.2060
    	AZA047_index.where = "1=1 "; // AZBEANA1.2060
    	AZA049_index.where = "1=1 "; // AZBEANA1.2060
    	AZA050_index.where = "1=1 "; // AZBEANA1.2060
    	AZA051_index.where = "1=1 "; // AZBEANA1.2060
    	AZA054_index.where = "1=1 "; // AZBEANA1.2060
    	AZA055_index.where = "1=1 "; // AZBEANA1.2060
    	AZA056_index.where = "1=1 "; // AZBEANA1.2060
    	AZA060_index.where = "1=1 "; // AZBEANA1.2060
    	AZA061_index.where = "1=1 "; // AZBEANA1.2060
    	AZA099_index.where = "1=1 "; // AZBEANA1.2060
    	CREDIT_index.where = "1=1  AND(aparCustomerBillto.isCreditHold =1)"; // AZBEANA1.2060
    	ENTIRE_index.where = "1=1 "; // AZBEANA1.2060
    	HIDDEN_index.where = "1=1   AND (aparCustomerBillto.isHidden =1)"; // AZBEANA1.2060
    	MASTER_index.where = "1=1   AND (aparCustomerBillto.isHidden =0)"; // AZBEANA1.2060
    	SELECT_index.where = "1=1   AND (aparCustomerBillto.isSelectTick >0)"; // AZBEANA1.2060
    } // AZBEANA1.2090
    public BeanIndex getIndex( String indexId ) { // AZBEANA1.2115
    	if ( indexId == null || indexId.isEmpty() ) return new BeanIndex(); // AZBEANA1.2130
    	else if ( indexId.equals( "AZA001" ) ) return AZA001_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA008" ) ) return AZA008_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA009" ) ) return AZA009_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA011" ) ) return AZA011_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA012" ) ) return AZA012_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA018" ) ) return AZA018_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA020" ) ) return AZA020_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA021" ) ) return AZA021_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA035" ) ) return AZA035_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA043" ) ) return AZA043_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA044" ) ) return AZA044_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA045" ) ) return AZA045_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA046" ) ) return AZA046_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA047" ) ) return AZA047_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA049" ) ) return AZA049_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA050" ) ) return AZA050_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA051" ) ) return AZA051_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA054" ) ) return AZA054_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA055" ) ) return AZA055_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA056" ) ) return AZA056_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA060" ) ) return AZA060_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA061" ) ) return AZA061_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA099" ) ) return AZA099_index; // AZBEANA1.2175
    	else if ( indexId.equals( "CREDIT" ) ) return CREDIT_index; // AZBEANA1.2175
    	else if ( indexId.equals( "ENTIRE" ) ) return ENTIRE_index; // AZBEANA1.2175
    	else if ( indexId.equals( "HIDDEN" ) ) return HIDDEN_index; // AZBEANA1.2175
    	else if ( indexId.equals( "MASTER" ) ) return MASTER_index; // AZBEANA1.2175
    	else if ( indexId.equals( "SELECT" ) ) return SELECT_index; // AZBEANA1.2175
    	else return new BeanIndex(); } // AZBEANA1.2205
     // AZBEANB1 Variable Declaration B1 // AZBEANB1.135
    @Override public int segmentsInId() { return 2; } // AZBEANB1.150
    protected String[] idSqlNames = {  "customerId",  "customerBilltoId" }; // AZBEANB1.190
    @Override public String toString() { return "(id) "+ C000 +" "+ C001 +" "+ "(desc) "+ A001; } // AZBEANB1.225
    @Override public String bdkModuleId() { return bdkModuleId; } // AZBEANB1.240
    @Override public String bdkTableId() { return bdkTableId; } // AZBEANB1.255
    public String[] getIdColNames() { return idSqlNames; } // AZBEANB1.270
    /** customerBilltoDesc; len 90 */ // AZBEANB1.1525
    public String A001 = "", SA001 = ""; // AZBEANB1.2040
    /** nickname; len 20 */ // AZBEANB1.1525
    public String A002 = "", SA002 = ""; // AZBEANB1.2040
    /** addressLine1; len 30 */ // AZBEANB1.1525
    public String A003 = "", SA003 = ""; // AZBEANB1.2040
    /** addressLine2; len 30 */ // AZBEANB1.1525
    public String A004 = "", SA004 = ""; // AZBEANB1.2040
    /** addressLine3; len 30 */ // AZBEANB1.1525
    public String A005 = "", SA005 = ""; // AZBEANB1.2040
    /** alphaKey; len 12 */ // AZBEANB1.1525
    public String A006 = "", SA006 = ""; // AZBEANB1.2040
    /** city; len 30 */ // AZBEANB1.1525
    public String A007 = "", SA007 = ""; // AZBEANB1.2040
    /** countryId; len 3 */ // AZBEANB1.1525
    public String A008 = "", SA008 = ""; // AZBEANB1.2040
    /** countryStateId; len 3 */ // AZBEANB1.1525
    public String A009 = "", SA009 = ""; // AZBEANB1.2040
    /** cityStateAndZip; len 40 */ // AZBEANB1.1525
    public String A010 = "", SA010 = ""; // AZBEANB1.2040
    /** postalCode; len 12 */ // AZBEANB1.1525
    public String A011 = "", SA011 = ""; // AZBEANB1.2040
    /** imageId; len 6 */ // AZBEANB1.1525
    public String A012 = "", SA012 = ""; // AZBEANB1.2040
    /** timeZone; len 3 */ // AZBEANB1.1525
    public String A013 = "", SA013 = ""; // AZBEANB1.2040
    /** companyPhone1; len 20 */ // AZBEANB1.1525
    public String A014 = "", SA014 = ""; // AZBEANB1.2040
    /** companyPhone2; len 20 */ // AZBEANB1.1525
    public String A015 = "", SA015 = ""; // AZBEANB1.2040
    /** companyFax; len 20 */ // AZBEANB1.1525
    public String A016 = "", SA016 = ""; // AZBEANB1.2040
    /** companyPhone3; len 20 */ // AZBEANB1.1525
    public String A017 = "", SA017 = ""; // AZBEANB1.2040
    /** currencyId; len 3 */ // AZBEANB1.1525
    public String A018 = "", SA018 = ""; // AZBEANB1.2040
    /** webAddress; len 80 */ // AZBEANB1.1525
    public String A019 = "", SA019 = ""; // AZBEANB1.2040
    /** attention; len 6 */ // AZBEANB1.1525
    public String A020 = "", SA020 = ""; // AZBEANB1.2040
    /** contact; len 6 */ // AZBEANB1.1525
    public String A021 = "", SA021 = ""; // AZBEANB1.2040
    /** attentionName; len 30 */ // AZBEANB1.1525
    public String A022 = "", SA022 = ""; // AZBEANB1.2040
    /** contactName; len 30 */ // AZBEANB1.1525
    public String A023 = "", SA023 = ""; // AZBEANB1.2040
    /** attentionEmail; len 50 */ // AZBEANB1.1525
    public String A024 = "", SA024 = ""; // AZBEANB1.2040
    /** contactEmail; len 50 */ // AZBEANB1.1525
    public String A025 = "", SA025 = ""; // AZBEANB1.2040
    /** contactPhone; len 20 */ // AZBEANB1.1525
    public String A026 = "", SA026 = ""; // AZBEANB1.2040
    /** certificationEmail; len 50 */ // AZBEANB1.1525
    public String A027 = "", SA027 = ""; // AZBEANB1.2040
    /** invoiceEmail; len 50 */ // AZBEANB1.1525
    public String A028 = "", SA028 = ""; // AZBEANB1.2040
    /** statementEmail; len 50 */ // AZBEANB1.1525
    public String A029 = "", SA029 = ""; // AZBEANB1.2040
    /** commentBox; len 60 */ // AZBEANB1.1525
    public String A030 = "", SA030 = ""; // AZBEANB1.2240
    /** packagingTypeId; len 20 */ // AZBEANB1.1525
    public String A031 = "", SA031 = ""; // AZBEANB1.2040
    /** unitOfPrice; len 6 */ // AZBEANB1.1525
    public String A032 = "", SA032 = ""; // AZBEANB1.2040
    /** productionSortOrder; len 3 */ // AZBEANB1.1525
    public String A033 = "", SA033 = ""; // AZBEANB1.2040
    /** paymentsAppliedBy; len 6 */ // AZBEANB1.1525
    public String A034 = "", SA034 = ""; // AZBEANB1.2040
    /** manager; len 6 */ // AZBEANB1.1525
    public String A035 = "", SA035 = ""; // AZBEANB1.2040
    /** ouraccount; len 25 */ // AZBEANB1.1525
    public String A036 = "", SA036 = ""; // AZBEANB1.2040
    /** priority; len 3 */ // AZBEANB1.1525
    public String A037 = "", SA037 = ""; // AZBEANB1.2040
    /** lastInvoice; len 8 */ // AZBEANB1.1525
    public String A038 = "", SA038 = ""; // AZBEANB1.2040
    /** lastWorkOrder; len 8 */ // AZBEANB1.1525
    public String A039 = "", SA039 = ""; // AZBEANB1.2040
    /** lastPaymentCheck; len 8 */ // AZBEANB1.1525
    public String A040 = "", SA040 = ""; // AZBEANB1.2040
    /** upsAccount; len 30 */ // AZBEANB1.1525
    public String A041 = "", SA041 = ""; // AZBEANB1.2040
    /** fedExAccount; len 30 */ // AZBEANB1.1525
    public String A042 = "", SA042 = ""; // AZBEANB1.2040
    /** customerShipToId; len 6 */ // AZBEANB1.1525
    public String A043 = "", SA043 = ""; // AZBEANB1.2040
    /** defaultLocation; len 6 */ // AZBEANB1.1525
    public String A044 = "", SA044 = ""; // AZBEANB1.2040
    /** arTermsId; len 6 */ // AZBEANB1.1525
    public String A045 = "", SA045 = ""; // AZBEANB1.2040
    /** creditLimitId; len 20 */ // AZBEANB1.1525
    public String A046 = "", SA046 = ""; // AZBEANB1.2040
    /** financeChargeId; len 6 */ // AZBEANB1.1525
    public String A047 = "", SA047 = ""; // AZBEANB1.2040
    /** packageTypeId; len 12 */ // AZBEANB1.1525
    public String A048 = "", SA048 = ""; // AZBEANB1.2040
    /** salesGroup; len 6 */ // AZBEANB1.1525
    public String A049 = "", SA049 = ""; // AZBEANB1.2040
    /** shipZoneId; len 20 */ // AZBEANB1.1525
    public String A050 = "", SA050 = ""; // AZBEANB1.2040
    /** shipMethodId; len 20 */ // AZBEANB1.1525
    public String A051 = "", SA051 = ""; // AZBEANB1.2040
    /** qbCompanyName; len 40 */ // AZBEANB1.1525
    public String A052 = "", SA052 = ""; // AZBEANB1.2040
    /** quickbooksCustomerName; len 30 */ // AZBEANB1.1525
    public String A053 = "", SA053 = ""; // AZBEANB1.2040
    /** customerGroupId; len 20 */ // AZBEANB1.1525
    public String A054 = "", SA054 = ""; // AZBEANB1.2040
    /** customerLevelId; len 20 */ // AZBEANB1.1525
    public String A055 = "", SA055 = ""; // AZBEANB1.2040
    /** customerClassId; len 20 */ // AZBEANB1.1525
    public String A056 = "", SA056 = ""; // AZBEANB1.2040
    /** quickbooksCustomerClass; len 12 */ // AZBEANB1.1525
    public String A057 = "", SA057 = ""; // AZBEANB1.2040
    /** blanketPo; len 20 */ // AZBEANB1.1525
    public String A058 = "", SA058 = ""; // AZBEANB1.2040
    /** federalTaxId; len 30 */ // AZBEANB1.1525
    public String A059 = "", SA059 = ""; // AZBEANB1.2040
    /** priceListId; len 6 */ // AZBEANB1.1525
    public String A060 = "", SA060 = ""; // AZBEANB1.2040
    /** salesTerritoryId; len 20 */ // AZBEANB1.1525
    public String A061 = "", SA061 = ""; // AZBEANB1.2040
    /** salesTax; len 6 */ // AZBEANB1.1525
    public String A062 = "", SA062 = ""; // AZBEANB1.2040
    /** taxExemptId; len 30 */ // AZBEANB1.1525
    public String A063 = "", SA063 = ""; // AZBEANB1.2040
    /** certificationChargeCode; len 6 */ // AZBEANB1.1525
    public String A064 = "", SA064 = ""; // AZBEANB1.2040
    /** packChargeCode; len 6 */ // AZBEANB1.1525
    public String A065 = "", SA065 = ""; // AZBEANB1.2040
    /** unpackChargeCode; len 6 */ // AZBEANB1.1525
    public String A066 = "", SA066 = ""; // AZBEANB1.2040
    /** wastetreatmentChargeCode; len 6 */ // AZBEANB1.1525
    public String A067 = "", SA067 = ""; // AZBEANB1.2040
    /** energychargecode; len 6 */ // AZBEANB1.1525
    public String A068 = "", SA068 = ""; // AZBEANB1.2040
    /** chargeCode1; len 6 */ // AZBEANB1.1525
    public String A069 = "", SA069 = ""; // AZBEANB1.2040
    /** chargeCode2; len 6 */ // AZBEANB1.1525
    public String A070 = "", SA070 = ""; // AZBEANB1.2040
    /** productCodeId; len 6 */ // AZBEANB1.1525
    public String A071 = "", SA071 = ""; // AZBEANB1.2040
    /** nadcapcertCode; len 6 */ // AZBEANB1.1525
    public String A072 = "", SA072 = ""; // AZBEANB1.2040
    /** taxResalesNumber; len 16 */ // AZBEANB1.1525
    public String A073 = "", SA073 = ""; // AZBEANB1.2040
    /** salutationId; len 6 */ // AZBEANB1.1525
    public String A074 = "", SA074 = ""; // AZBEANB1.2040
    /** firstName; len 30 */ // AZBEANB1.1525
    public String A075 = "", SA075 = ""; // AZBEANB1.2040
    /** middleInitial; len 1 */ // AZBEANB1.1525
    public String A076 = "", SA076 = ""; // AZBEANB1.2040
    /** lastName; len 30 */ // AZBEANB1.1525
    public String A077 = "", SA077 = ""; // AZBEANB1.2040
    /** billtoBillingNotes; len 60 */ // AZBEANB1.1525
    public String A079 = "", SA079 = ""; // AZBEANB1.2240
    /** priceChangedBy; len 6 */ // AZBEANB1.1525
    public String A080 = "", SA080 = ""; // AZBEANB1.2040
    /** qbSalutation; len 6 */ // AZBEANB1.1525
    public String A081 = "", SA081 = ""; // AZBEANB1.2040
    /** qbFirstName; len 30 */ // AZBEANB1.1525
    public String A082 = "", SA082 = ""; // AZBEANB1.2040
    /** qbMiddleName; len 30 */ // AZBEANB1.1525
    public String A083 = "", SA083 = ""; // AZBEANB1.2040
    /** qbLastName; len 30 */ // AZBEANB1.1525
    public String A084 = "", SA084 = ""; // AZBEANB1.2040
    /** qbCellPhone; len 20 */ // AZBEANB1.1525
    public String A085 = "", SA085 = ""; // AZBEANB1.2040
    /** qbEmail; len 50 */ // AZBEANB1.1525
    public String A086 = "", SA086 = ""; // AZBEANB1.2040
    /** qbClass; len 12 */ // AZBEANB1.1525
    public String A087 = "", SA087 = ""; // AZBEANB1.2040
    /** qbCustomerTitle; len 30 */ // AZBEANB1.1525
    public String A088 = "", SA088 = ""; // AZBEANB1.2040
    /** creditStatus; len 10 */ // AZBEANB1.1525
    public String A090 = "", SA090 = ""; // AZBEANB1.2040
    /** siteId; len 6 */ // AZBEANB1.1525
    public String A099 = "", SA099 = ""; // AZBEANB1.2040
    /** revisedBy; len 6 */ // AZBEANB1.1525
    public String A101 = "", SA101 = ""; // AZBEANB1.2040
    /** customerId; len 8 */ // AZBEANB1.1525
    public String C000 = "", SC000 = ""; // AZBEANB1.2040
    /** customerBilltoId; len 6 */ // AZBEANB1.1525
    public String C001 = "", SC001 = ""; // AZBEANB1.2040
    /** customerSince; len 7 */ // AZBEANB1.1525
    public java.sql.Date N000 = new java.sql.Date( utilDate.getTime() ), SN000 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** firstOrderDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N001 = new java.sql.Date( utilDate.getTime() ), SN001 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** firstPaymentDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N002 = new java.sql.Date( utilDate.getTime() ), SN002 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** firstContactDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N003 = new java.sql.Date( utilDate.getTime() ), SN003 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** firstStatementDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N004 = new java.sql.Date( utilDate.getTime() ), SN004 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** historyStartDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N005 = new java.sql.Date( utilDate.getTime() ), SN005 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** lastOrderDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N006 = new java.sql.Date( utilDate.getTime() ), SN006 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** lastPaymentDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N007 = new java.sql.Date( utilDate.getTime() ), SN007 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** lastContactDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N008 = new java.sql.Date( utilDate.getTime() ), SN008 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** lastStatementDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N009 = new java.sql.Date( utilDate.getTime() ), SN009 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** firstInvoiceDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N010 = new java.sql.Date( utilDate.getTime() ), SN010 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** lastInvoiceDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N011 = new java.sql.Date( utilDate.getTime() ), SN011 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** arTicklerDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N012 = new java.sql.Date( utilDate.getTime() ), SN012 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** agingDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N013 = new java.sql.Date( utilDate.getTime() ), SN013 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** paymentPromiseDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N014 = new java.sql.Date( utilDate.getTime() ), SN014 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** isTaxable; len 1 */ // AZBEANB1.1525
    public Boolean N015 = false, SN015 = false; // AZBEANB1.5030
    /** isFinanceCharge; len 1 */ // AZBEANB1.1525
    public Boolean N016 = false, SN016 = false; // AZBEANB1.5030
    /** isBillable; len 1 */ // AZBEANB1.1525
    public Boolean N017 = true, SN017 = true; // AZBEANB1.5030
    /** paymentPromiseAmount; len 10 */ // AZBEANB1.1525
    public Double N018 = 0D, SN018 = 0D; // AZBEANB1.3035
    /** financeChargeDaysLimit; len 3 */ // AZBEANB1.1525
    public Integer N019 = 0, SN019 = 0; // AZBEANB1.3035
    /** currentDue; len 12 */ // AZBEANB1.1525
    public Double N020 = 0D, SN020 = 0D; // AZBEANB1.3035
    /** balance3160Days; len 12 */ // AZBEANB1.1525
    public Double N021 = 0D, SN021 = 0D; // AZBEANB1.3035
    /** balance6190Days; len 12 */ // AZBEANB1.1525
    public Double N022 = 0D, SN022 = 0D; // AZBEANB1.3035
    /** balance91120Days; len 12 */ // AZBEANB1.1525
    public Double N023 = 0D, SN023 = 0D; // AZBEANB1.3035
    /** balance121150Days; len 12 */ // AZBEANB1.1525
    public Double N024 = 0D, SN024 = 0D; // AZBEANB1.3035
    /** balance151180Days; len 12 */ // AZBEANB1.1525
    public Double N025 = 0D, SN025 = 0D; // AZBEANB1.3035
    /** balance181210Days; len 12 */ // AZBEANB1.1525
    public Double N026 = 0D, SN026 = 0D; // AZBEANB1.3035
    /** balance211240Days; len 12 */ // AZBEANB1.1525
    public Double N027 = 0D, SN027 = 0D; // AZBEANB1.3035
    /** balance241Days; len 12 */ // AZBEANB1.1525
    public Double N028 = 0D, SN028 = 0D; // AZBEANB1.3035
    /** newFinanceCharge; len 12 */ // AZBEANB1.1525
    public Double N029 = 0D, SN029 = 0D; // AZBEANB1.3035
    /** unpaidFinanceCharges; len 12 */ // AZBEANB1.1525
    public Double N030 = 0D, SN030 = 0D; // AZBEANB1.3035
    /** onAccount; len 12 */ // AZBEANB1.1525
    public Double N031 = 0D, SN031 = 0D; // AZBEANB1.3035
    /** ytdFinanceCharge; len 12 */ // AZBEANB1.1525
    public Double N032 = 0D, SN032 = 0D; // AZBEANB1.3035
    /** lyFinanceCharge; len 12 */ // AZBEANB1.1525
    public Double N033 = 0D, SN033 = 0D; // AZBEANB1.3035
    /** balanceDue; len 12 */ // AZBEANB1.1525
    public Double N034 = 0D, SN034 = 0D; // AZBEANB1.3035
    /** creditLimit; len 10 */ // AZBEANB1.1525
    public Double N035 = 0D, SN035 = 0D; // AZBEANB1.3035
    /** highCreditBalance; len 10 */ // AZBEANB1.1525
    public Double N036 = 0D, SN036 = 0D; // AZBEANB1.3035
    /** oldInvoiceDaysAllow; len 3 */ // AZBEANB1.1525
    public Integer N037 = 0, SN037 = 0; // AZBEANB1.3035
    /** backlogDollars; len 12 */ // AZBEANB1.1525
    public Double N038 = 0D, SN038 = 0D; // AZBEANB1.3035
    /** daysSinceLastWo; len 3 */ // AZBEANB1.1525
    public Integer N039 = 0, SN039 = 0; // AZBEANB1.3035
    /** isDisplayBilltoNotes; len 1 */ // AZBEANB1.1525
    public Boolean N040 = false, SN040 = false; // AZBEANB1.5030
    /** isDoubleCover; len 1 */ // AZBEANB1.1525
    public Boolean N041 = false, SN041 = false; // AZBEANB1.5030
    /** isReworkOk; len 1 */ // AZBEANB1.1525
    public Boolean N042 = true, SN042 = true; // AZBEANB1.5030
    /** isCertify; len 1 */ // AZBEANB1.1525
    public Boolean N043 = true, SN043 = true; // AZBEANB1.5030
    /** amountOfLastOrder; len 12 */ // AZBEANB1.1525
    public Double N044 = 0D, SN044 = 0D; // AZBEANB1.3035
    /** amountOfLastInvoice; len 12 */ // AZBEANB1.1525
    public Double N045 = 0D, SN045 = 0D; // AZBEANB1.3035
    /** amountOfLastPayment; len 12 */ // AZBEANB1.1525
    public Double N046 = 0D, SN046 = 0D; // AZBEANB1.3035
    /** amountOfLastStatement; len 12 */ // AZBEANB1.1525
    public Double N047 = 0D, SN047 = 0D; // AZBEANB1.3035
    /** amountOfLastContact; len 12 */ // AZBEANB1.1525
    public Double N048 = 0D, SN048 = 0D; // AZBEANB1.3035
    /** turnaroundDays; len 2 */ // AZBEANB1.1525
    public Integer N049 = 0, SN049 = 0; // AZBEANB1.3035
    /** over90Days; len 12 */ // AZBEANB1.1525
    public Double N050 = 0D, SN050 = 0D; // AZBEANB1.3035
    /** percentOver90; len 7 */ // AZBEANB1.1525
    public Double N051 = 0D, SN051 = 0D; // AZBEANB1.3035
    /** over120Days; len 12 */ // AZBEANB1.1525
    public Double N052 = 0D, SN052 = 0D; // AZBEANB1.3035
    /** over120Percent; len 7 */ // AZBEANB1.1525
    public Double N053 = 0D, SN053 = 0D; // AZBEANB1.3035
    /** quotesGoodForDays; len 3 */ // AZBEANB1.1525
    public Integer N054 = 365, SN054 = 365; // AZBEANB1.3035
    /** retentionYears; len 2 */ // AZBEANB1.1525
    public Integer N055 = 0, SN055 = 0; // AZBEANB1.3035
    /** quantityThreshold; len 16 */ // AZBEANB1.1525
    public Integer N056 = 0, SN056 = 0; // AZBEANB1.3035
    /** isPrintPriceOnPS; len 1 */ // AZBEANB1.1525
    public Boolean N057 = false, SN057 = false; // AZBEANB1.5030
    /** isPrintInvoiceDetail; len 1 */ // AZBEANB1.1525
    public Boolean N058 = false, SN058 = false; // AZBEANB1.5030
    /** freeExpedites; len 3 */ // AZBEANB1.1525
    public Integer N059 = 0, SN059 = 0; // AZBEANB1.3035
    /** salesToday; len 12 */ // AZBEANB1.1525
    public Double N060 = 0D, SN060 = 0D; // AZBEANB1.3035
    /** salesPtd; len 12 */ // AZBEANB1.1525
    public Double N061 = 0D, SN061 = 0D; // AZBEANB1.3035
    /** salesQtd; len 12 */ // AZBEANB1.1525
    public Double N062 = 0D, SN062 = 0D; // AZBEANB1.3035
    /** salesYtd; len 12 */ // AZBEANB1.1525
    public Double N063 = 0D, SN063 = 0D; // AZBEANB1.3035
    /** salesLy; len 12 */ // AZBEANB1.1525
    public Double N064 = 0D, SN064 = 0D; // AZBEANB1.3035
    /** expeditesUsed; len 3 */ // AZBEANB1.1525
    public Integer N065 = 0, SN065 = 0; // AZBEANB1.3035
    /** isBillForRework; len 1 */ // AZBEANB1.1525
    public Boolean N066 = false, SN066 = false; // AZBEANB1.5030
    /** prospect; len 1 */ // AZBEANB1.1525
    public Boolean N067 = false, SN067 = false; // AZBEANB1.6035
    /** customer; len 1 */ // AZBEANB1.1525
    public Boolean N068 = true, SN068 = true; // AZBEANB1.6035
    /** formerCustomer; len 1 */ // AZBEANB1.1525
    public Boolean N069 = false, SN069 = false; // AZBEANB1.6035
    /** isContractReview; len 1 */ // AZBEANB1.1525
    public Boolean N070 = true, SN070 = true; // AZBEANB1.5030
    /** isPriceReview; len 1 */ // AZBEANB1.1525
    public Boolean N071 = false, SN071 = false; // AZBEANB1.5030
    /** isInspectionSheet; len 1 */ // AZBEANB1.1525
    public Boolean N072 = false, SN072 = false; // AZBEANB1.5030
    /** isFinalInspection; len 1 */ // AZBEANB1.1525
    public Boolean N073 = true, SN073 = true; // AZBEANB1.5030
    /** isReceivingInspection; len 1 */ // AZBEANB1.1525
    public Boolean N074 = false, SN074 = false; // AZBEANB1.5030
    /** isDetailJobCard; len 1 */ // AZBEANB1.1525
    public Boolean N075 = false, SN075 = false; // AZBEANB1.5030
    /** isPrintResultsForm; len 1 */ // AZBEANB1.1525
    public Boolean N076 = false, SN076 = false; // AZBEANB1.5030
    /** isActive; len 1 */ // AZBEANB1.1525
    public Boolean N077 = true, SN077 = true; // AZBEANB1.6035
    /** isInActive; len 1 */ // AZBEANB1.1525
    public Boolean N078 = false, SN078 = false; // AZBEANB1.6035
    /** isVoid; len 1 */ // AZBEANB1.1525
    public Boolean N079 = false, SN079 = false; // AZBEANB1.6035
    /** isReview; len 1 */ // AZBEANB1.1525
    public Boolean N080 = true, SN080 = true; // AZBEANB1.5030
    /** isSchedule; len 1 */ // AZBEANB1.1525
    public Boolean N081 = false, SN081 = false; // AZBEANB1.5030
    /** isNadcap; len 1 */ // AZBEANB1.1525
    public Boolean N082 = true, SN082 = true; // AZBEANB1.5030
    /** isHandleWithCare; len 1 */ // AZBEANB1.1525
    public Boolean N083 = false, SN083 = false; // AZBEANB1.5030
    /** isNoFod; len 1 */ // AZBEANB1.1525
    public Boolean N084 = false, SN084 = false; // AZBEANB1.5030
    /** paymentsToday; len 12 */ // AZBEANB1.1525
    public Double N085 = 0D, SN085 = 0D; // AZBEANB1.3035
    /** paymentsPeriodToDate; len 12 */ // AZBEANB1.1525
    public Double N086 = 0D, SN086 = 0D; // AZBEANB1.3035
    /** paymentsQuarterToDate; len 12 */ // AZBEANB1.1525
    public Double N087 = 0D, SN087 = 0D; // AZBEANB1.3035
    /** paymentsYearToDate; len 12 */ // AZBEANB1.1525
    public Double N088 = 0D, SN088 = 0D; // AZBEANB1.3035
    /** paymentsLastYear; len 12 */ // AZBEANB1.1525
    public Double N089 = 0D, SN089 = 0D; // AZBEANB1.3035
    /** wasteTreatmentPercent; len 7 */ // AZBEANB1.1525
    public Double N090 = 0D, SN090 = 0D; // AZBEANB1.3035
    /** isCreditApplicationSigned; len 1 */ // AZBEANB1.1525
    public Boolean N091 = false, SN091 = false; // AZBEANB1.5030
    /** priceChangedDate; len 7 */ // AZBEANB1.1525
    public java.sql.Timestamp N093 = new java.sql.Timestamp( utilDate.getTime() ), SN093 = new java.sql.Timestamp( utilDate.getTime() ); // AZBEANB1.4035
    /** isSendPartialCerts; len 1 */ // AZBEANB1.1525
    public Boolean N094 = false, SN094 = false; // AZBEANB1.5030
    /** certificationCopies; len 2 */ // AZBEANB1.1525
    public Integer N095 = 0, SN095 = 0; // AZBEANB1.3035
    /** isOutsideVendorApprovalRequired; len 1 */ // AZBEANB1.1525
    public Boolean N096 = false, SN096 = false; // AZBEANB1.5030
    /** isWorkOrdersForPoPricedSeparately; len 1 */ // AZBEANB1.1525
    public Boolean N097 = false, SN097 = false; // AZBEANB1.5030
    /** isSendPriceConfirmation; len 1 */ // AZBEANB1.1525
    public Boolean N098 = false, SN098 = false; // AZBEANB1.5030
    /** creditsToday; len 12 */ // AZBEANB1.1525
    public Double N099 = 0D, SN099 = 0D; // AZBEANB1.3035
    /** creditsPeriodToDate; len 12 */ // AZBEANB1.1525
    public Double N100 = 0D, SN100 = 0D; // AZBEANB1.3035
    /** creditsQuarterToDate; len 12 */ // AZBEANB1.1525
    public Double N101 = 0D, SN101 = 0D; // AZBEANB1.3035
    /** creditsYearToDate; len 12 */ // AZBEANB1.1525
    public Double N102 = 0D, SN102 = 0D; // AZBEANB1.3035
    /** creditsLastYear; len 12 */ // AZBEANB1.1525
    public Double N103 = 0D, SN103 = 0D; // AZBEANB1.3035
    /** isCreateOrderForEachOpItem; len 1 */ // AZBEANB1.1525
    public Boolean N104 = false, SN104 = false; // AZBEANB1.5030
    /** customerInvoiceMinimum; len 12 */ // AZBEANB1.1525
    public Double N105 = 0D, SN105 = 0D; // AZBEANB1.3035
    /** isIgnoreMinimumsByDefault; len 1 */ // AZBEANB1.1525
    public Boolean N106 = false, SN106 = false; // AZBEANB1.5030
    /** isItemizedQuote; len 1 */ // AZBEANB1.1525
    public Boolean N107 = false, SN107 = false; // AZBEANB1.5030
    /** isOneInvoiceForAWorkOrder; len 1 */ // AZBEANB1.1525
    public Boolean N108 = false, SN108 = false; // AZBEANB1.5030
    /** isOneInvoiceForAPurchaseOrder; len 1 */ // AZBEANB1.1525
    public Boolean N109 = false, SN109 = false; // AZBEANB1.5030
    /** quoteFollowUpDays; len 3 */ // AZBEANB1.1525
    public Integer N110 = 0, SN110 = 0; // AZBEANB1.3035
    /** isControlIdApplies; len 1 */ // AZBEANB1.1525
    public Boolean N111 = false, SN111 = false; // AZBEANB1.5030
    /** isPrintBarcodeOnInvoice; len 1 */ // AZBEANB1.1525
    public Boolean N112 = false, SN112 = false; // AZBEANB1.5030
    /** isControlledUnclassifiedInformation; len 1 */ // AZBEANB1.1525
    public Boolean N113 = false, SN113 = false; // AZBEANB1.5030
    /** isQuoteShowsNonSurchargeSubtotal; len 1 */ // AZBEANB1.1525
    public Boolean N114 = false, SN114 = false; // AZBEANB1.5030
    /** isLotControl; len 1 */ // AZBEANB1.1525
    public Boolean N115 = false, SN115 = false; // AZBEANB1.5030
    /** isSkipQualityReview; len 1 */ // AZBEANB1.1525
    public Boolean N116 = false, SN116 = false; // AZBEANB1.5030
    /** isSkipContractReview; len 1 */ // AZBEANB1.1525
    public Boolean N117 = false, SN117 = false; // AZBEANB1.5030
    /** isGroupedInvoice; len 1 */ // AZBEANB1.1525
    public Boolean N118 = false, SN118 = false; // AZBEANB1.5030
    /** isDoNotEtch; len 1 */ // AZBEANB1.1525
    public Boolean N119 = false, SN119 = false; // AZBEANB1.5030
    /** isBatchInvoice; len 1 */ // AZBEANB1.1525
    public Boolean N120 = false, SN120 = false; // AZBEANB1.5030
    /** isCertificationSignOff; len 1 */ // AZBEANB1.1525
    public Boolean N121 = false, SN121 = false; // AZBEANB1.5030
    /** isRequireThickness; len 1 */ // AZBEANB1.1525
    public Boolean N122 = false, SN122 = false; // AZBEANB1.5030
    /** ignorePartsQuotedForDays; len 3 */ // AZBEANB1.1525
    public Integer N123 = 0, SN123 = 0; // AZBEANB1.3035
    /** isHideWasteTreatment; len 1 */ // AZBEANB1.1525
    public Boolean N124 = false, SN124 = false; // AZBEANB1.5030
    /** isDisplayMrb; len 1 */ // AZBEANB1.1525
    public Boolean N125 = false, SN125 = false; // AZBEANB1.5030
    /** isSurchargeSet; len 1 */ // AZBEANB1.1525
    public Boolean N126 = false, SN126 = false; // AZBEANB1.5030
    /** isNoPriceOk; len 1 */ // AZBEANB1.1525
    public Boolean N127 = false, SN127 = false; // AZBEANB1.5030
    /** isAllowWoItemList; len 1 */ // AZBEANB1.1525
    public Boolean N128 = true, SN128 = true; // AZBEANB1.5030
    /** isQualityHold; len 1 */ // AZBEANB1.1525
    public Boolean N129 = false, SN129 = false; // AZBEANB1.5030
    /** isCreditHold; len 1 */ // AZBEANB1.1525
    public Boolean N130 = false, SN130 = false; // AZBEANB1.5030
    /** isOrderEntryHold; len 1 */ // AZBEANB1.1525
    public Boolean N131 = false, SN131 = false; // AZBEANB1.5030
    /** isShippingHold; len 1 */ // AZBEANB1.1525
    public Boolean N132 = false, SN132 = false; // AZBEANB1.5030
    /** isAutoCreditHold; len 1 */ // AZBEANB1.1525
    public Boolean N133 = false, SN133 = false; // AZBEANB1.5030
    /** isSendTerms; len 1 */ // AZBEANB1.1525
    public Boolean N134 = false, SN134 = false; // AZBEANB1.5030
    /** isPoRequired; len 1 */ // AZBEANB1.1525
    public Boolean N135 = false, SN135 = false; // AZBEANB1.5030
    /** isInvoice; len 1 */ // AZBEANB1.1525
    public Boolean N136 = false, SN136 = false; // AZBEANB1.5030
    /** isStatements; len 1 */ // AZBEANB1.1525
    public Boolean N137 = false, SN137 = false; // AZBEANB1.5030
    /** isIncreasePrices; len 1 */ // AZBEANB1.1525
    public Boolean N138 = false, SN138 = false; // AZBEANB1.5030
    /** isChargeForCerts; len 1 */ // AZBEANB1.1525
    public Boolean N139 = false, SN139 = false; // AZBEANB1.5030
    /** minimumBilling; len 10 */ // AZBEANB1.1525
    public Double N140 = 0D, SN140 = 0D; // AZBEANB1.3035
    /** isSalesCommission; len 1 */ // AZBEANB1.1525
    public Boolean N141 = false, SN141 = false; // AZBEANB1.5030
    /** isSalesTerritorySplit; len 1 */ // AZBEANB1.1525
    public Boolean N142 = false, SN142 = false; // AZBEANB1.5030
    /** isCountAtReceiving; len 1 */ // AZBEANB1.1525
    public Boolean N143 = false, SN143 = false; // AZBEANB1.5030
    /** isCountAtShipping; len 1 */ // AZBEANB1.1525
    public Boolean N144 = false, SN144 = false; // AZBEANB1.5030
    /** htSampleSize; len 2 */ // AZBEANB1.1525
    public Integer N145 = 5, SN145 = 5; // AZBEANB1.3035
    /** zincSampleSize; len 2 */ // AZBEANB1.1525
    public Integer N146 = 5, SN146 = 5; // AZBEANB1.3035
    /** isSendSamples; len 1 */ // AZBEANB1.1525
    public Boolean N147 = false, SN147 = false; // AZBEANB1.5030
    /** isSendMounts; len 1 */ // AZBEANB1.1525
    public Boolean N148 = false, SN148 = false; // AZBEANB1.5030
    /** isDefaultDefectsAtOe; len 1 */ // AZBEANB1.1525
    public Boolean N149 = false, SN149 = false; // AZBEANB1.5030
    /** surchargeEffectiveDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N150 = new java.sql.Date( utilDate.getTime() ), SN150 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** creditHoldDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N151 = new java.sql.Date( utilDate.getTime() ), SN151 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** priceIncreaseEffectiveDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N152 = new java.sql.Date( utilDate.getTime() ), SN152 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** isExecutePriceIncrease; len 1 */ // AZBEANB1.1525
    public Boolean N153 = false, SN153 = false; // AZBEANB1.5030
    /** isChangeTechniquePrices; len 1 */ // AZBEANB1.1525
    public Boolean N154 = false, SN154 = false; // AZBEANB1.5030
    /** isReturnScrapToCustomer; len 1 */ // AZBEANB1.1525
    public Boolean N155 = true, SN155 = true; // AZBEANB1.6035
    /** isReturnScrapToManufacturer; len 1 */ // AZBEANB1.1525
    public Boolean N156 = false, SN156 = false; // AZBEANB1.6035
    /** isDisposeOfScrap; len 1 */ // AZBEANB1.1525
    public Boolean N157 = false, SN157 = false; // AZBEANB1.6035
    /** isIncreaseForProductCode; len 1 */ // AZBEANB1.1525
    public Boolean N158 = false, SN158 = false; // AZBEANB1.5030
    /** isRollBackThePrices; len 1 */ // AZBEANB1.1525
    public Boolean N159 = false, SN159 = false; // AZBEANB1.5030
    /** statementDays; len 3 */ // AZBEANB1.1525
    public Integer N160 = 0, SN160 = 0; // AZBEANB1.3035
    /** holdDays; len 3 */ // AZBEANB1.1525
    public Integer N161 = 0, SN161 = 0; // AZBEANB1.3035
    /** unitPriceChangeValue; len 12 */ // AZBEANB1.1525
    public Double N162 = 0D, SN162 = 0D; // AZBEANB1.3035
    /** minimumPriceChangeValue; len 12 */ // AZBEANB1.1525
    public Double N163 = 0D, SN163 = 0D; // AZBEANB1.3035
    /** poMinimumPriceChangeValue; len 12 */ // AZBEANB1.1525
    public Double N164 = 0D, SN164 = 0D; // AZBEANB1.3035
    /** isPackCharge; len 1 */ // AZBEANB1.1525
    public Boolean N165 = false, SN165 = false; // AZBEANB1.5030
    /** isUnpackCharge; len 1 */ // AZBEANB1.1525
    public Boolean N166 = false, SN166 = false; // AZBEANB1.5030
    /** isAutoSendAsnEmail; len 1 */ // AZBEANB1.1525
    public Boolean N167 = false, SN167 = false; // AZBEANB1.5030
    /** isIncludeAsnAttachment; len 1 */ // AZBEANB1.1525
    public Boolean N168 = false, SN168 = false; // AZBEANB1.5030
    /** boxesPerPallet; len 12 */ // AZBEANB1.1525
    public Double N170 = 0D, SN170 = 0D; // AZBEANB1.3035
    /** quantityPerBox; len 12 */ // AZBEANB1.1525
    public Double N171 = 0D, SN171 = 0D; // AZBEANB1.3035
    /** lbsPerPallet; len 12 */ // AZBEANB1.1525
    public Double N172 = 0D, SN172 = 0D; // AZBEANB1.3035
    /** priceVarianceAllowance; len 7 */ // AZBEANB1.1525
    public Double N173 = 0D, SN173 = 0D; // AZBEANB1.3035
    /** unpostedAppliedCredits; len 12 */ // AZBEANB1.1525
    public Double N174 = 0D, SN174 = 0D; // AZBEANB1.3035
    /** isFuelSurcharge; len 1 */ // AZBEANB1.1525
    public Boolean N175 = false, SN175 = false; // AZBEANB1.5030
    /** isEnergyCharge; len 1 */ // AZBEANB1.1525
    public Boolean N176 = false, SN176 = false; // AZBEANB1.5030
    /** isWasteTreatment; len 1 */ // AZBEANB1.1525
    public Boolean N177 = false, SN177 = false; // AZBEANB1.5030
    /** isMetalSurcharge; len 1 */ // AZBEANB1.1525
    public Boolean N178 = false, SN178 = false; // AZBEANB1.5030
    /** isBoxCharge; len 1 */ // AZBEANB1.1525
    public Boolean N179 = false, SN179 = false; // AZBEANB1.5030
    /** isPackageCharge; len 1 */ // AZBEANB1.1525
    public Boolean N180 = false, SN180 = false; // AZBEANB1.5030
    /** minimumLot1; len 10 */ // AZBEANB1.1525
    public Double N181 = 0D, SN181 = 0D; // AZBEANB1.3035
    /** minimumLot2; len 10 */ // AZBEANB1.1525
    public Double N182 = 0D, SN182 = 0D; // AZBEANB1.3035
    /** minimumLot3; len 10 */ // AZBEANB1.1525
    public Double N183 = 0D, SN183 = 0D; // AZBEANB1.3035
    /** isChangeUnitPricePercent; len 1 */ // AZBEANB1.1525
    public Boolean N184 = true, SN184 = true; // AZBEANB1.6035
    /** isChangeUnitPriceAdjust; len 1 */ // AZBEANB1.1525
    public Boolean N185 = false, SN185 = false; // AZBEANB1.6035
    /** isChangeMinimumPercent; len 1 */ // AZBEANB1.1525
    public Boolean N186 = false, SN186 = false; // AZBEANB1.6035
    /** isChangeMinimumAdjust; len 1 */ // AZBEANB1.1525
    public Boolean N187 = false, SN187 = false; // AZBEANB1.6035
    /** isChangePoMinimumPercent; len 1 */ // AZBEANB1.1525
    public Boolean N188 = false, SN188 = false; // AZBEANB1.6035
    /** isChangePoMinimumAdjust; len 1 */ // AZBEANB1.1525
    public Boolean N189 = false, SN189 = false; // AZBEANB1.6035
    /** isOneInvoicePerEmail; len 1 */ // AZBEANB1.1525
    public Boolean N190 = false, SN190 = false; // AZBEANB1.5030
    /** isBillPartialShipments; len 1 */ // AZBEANB1.1525
    public Boolean N191 = false, SN191 = false; // AZBEANB1.5030
    /** isBillMultipleCerts; len 1 */ // AZBEANB1.1525
    public Boolean N192 = false, SN192 = false; // AZBEANB1.5030
    /** isShowExpediteOnInvoice; len 1 */ // AZBEANB1.1525
    public Boolean N193 = false, SN193 = false; // AZBEANB1.5030
    /** isIgnoreDuplicatePos; len 1 */ // AZBEANB1.1525
    public Boolean N194 = false, SN194 = false; // AZBEANB1.5030
    /** isEmailCertifications; len 1 */ // AZBEANB1.1525
    public Boolean N195 = false, SN195 = false; // AZBEANB1.5030
    /** isChangeUnitPriceSet; len 1 */ // AZBEANB1.1525
    public Boolean N196 = false, SN196 = false; // AZBEANB1.6035
    /** isChangeMinimumSet; len 1 */ // AZBEANB1.1525
    public Boolean N197 = true, SN197 = true; // AZBEANB1.6035
    /** isChangePoMinimumSet; len 1 */ // AZBEANB1.1525
    public Boolean N198 = true, SN198 = true; // AZBEANB1.6035
    /** isBluePrintsRequired; len 1 */ // AZBEANB1.1525
    public Boolean N215 = false, SN215 = false; // AZBEANB1.5030
    /** qtyDiscrepancyAllowance; len 7 */ // AZBEANB1.1525
    public Double N216 = 0D, SN216 = 0D; // AZBEANB1.3035
    /** isInvoiceSubtotals; len 1 */ // AZBEANB1.1525
    public Boolean N217 = false, SN217 = false; // AZBEANB1.5030
    /** isEmailInvoices; len 1 */ // AZBEANB1.1525
    public Boolean N218 = false, SN218 = false; // AZBEANB1.5030
    /** isRollSurchargesForward; len 1 */ // AZBEANB1.1525
    public Boolean N219 = false, SN219 = false; // AZBEANB1.5030
    /** isPrintInvoices; len 1 */ // AZBEANB1.1525
    public Boolean N220 = false, SN220 = false; // AZBEANB1.5030
    /** invoicePercentAllow; len 7 */ // AZBEANB1.1525
    public Double N222 = 0D, SN222 = 0D; // AZBEANB1.3035
    /** isOePriceCheck; len 1 */ // AZBEANB1.1525
    public Boolean N223 = false, SN223 = false; // AZBEANB1.5030
    /** totalPartPlans; len 5 */ // AZBEANB1.1525
    public Integer N225 = 0, SN225 = 0; // AZBEANB1.3035
    /** activePartPlans; len 5 */ // AZBEANB1.1525
    public Integer N226 = 0, SN226 = 0; // AZBEANB1.3035
    /** plansNeverRun; len 5 */ // AZBEANB1.1525
    public Integer N227 = 0, SN227 = 0; // AZBEANB1.3035
    /** oldPartPlans; len 5 */ // AZBEANB1.1525
    public Integer N228 = 0, SN228 = 0; // AZBEANB1.3035
    /** fuelCharge; len 10 */ // AZBEANB1.1525
    public Double N230 = 0D, SN230 = 0D; // AZBEANB1.3035
    /** boxCharge; len 10 */ // AZBEANB1.1525
    public Double N231 = 0D, SN231 = 0D; // AZBEANB1.3035
    /** certCharge; len 10 */ // AZBEANB1.1525
    public Double N232 = 0D, SN232 = 0D; // AZBEANB1.3035
    /** deliveryChargeAmount; len 10 */ // AZBEANB1.1525
    public Double N233 = 0D, SN233 = 0D; // AZBEANB1.3035
    /** isDeliveryCharge; len 1 */ // AZBEANB1.1525
    public Boolean N234 = false, SN234 = false; // AZBEANB1.5030
    /** openInvoiceDays; len 8 */ // AZBEANB1.1525
    public Integer N237 = 0, SN237 = 0; // AZBEANB1.3035
    /** openInvoices; len 6 */ // AZBEANB1.1525
    public Integer N238 = 0, SN238 = 0; // AZBEANB1.3035
    /** openInvoicesAverageAge; len 6 */ // AZBEANB1.1525
    public Integer N239 = 0, SN239 = 0; // AZBEANB1.3035
    /** averagePayDays; len 6 */ // AZBEANB1.1525
    public Integer N240 = 0, SN240 = 0; // AZBEANB1.3035
    /** invoicesYtdPlusLastyear; len 6 */ // AZBEANB1.1525
    public Integer N241 = 0, SN241 = 0; // AZBEANB1.3035
    /** averageInvoiceAmount; len 10 */ // AZBEANB1.1525
    public Double N242 = 0D, SN242 = 0D; // AZBEANB1.3035
    /** highestInvoiceAmount; len 10 */ // AZBEANB1.1525
    public Double N243 = 0D, SN243 = 0D; // AZBEANB1.3035
    /** highestOpenBalance; len 10 */ // AZBEANB1.1525
    public Double N244 = 0D, SN244 = 0D; // AZBEANB1.3035
    /** highestOpenInvoice; len 10 */ // AZBEANB1.1525
    public Double N245 = 0D, SN245 = 0D; // AZBEANB1.3035
    /** isHidden; len 1 */ // AZBEANB1.1525
    public Boolean N247 = false, SN247 = false; // AZBEANB1.5030
    /** isSelectTick; len 1 */ // AZBEANB1.1525
    public Boolean N248 = false, SN248 = false; // AZBEANB1.5030
    /** isSelectFlag; len 1 */ // AZBEANB1.1525
    public Boolean N249 = false, SN249 = false; // AZBEANB1.5030
    /** revisedTime; len 6 */ // AZBEANB1.1525
    public Double N250 = 0D, SN250 = 0D; // AZBEANB1.3035
    /** revisedDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N251 = new java.sql.Date( utilDate.getTime() ), SN251 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    public boolean set( String pId, String pData ) { // AZBEANB1.1595
    	if ( pId == null || pId.isEmpty() ) { return false; } // AZBEANB1.1605
    	else if ( pId.equals( "A001" ) || pId.equals( "customerBilltoDesc" ) ) { setCustomerBilltoDesc(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A002" ) || pId.equals( "nickname" ) ) { setNickname(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A003" ) || pId.equals( "addressLine1" ) ) { setAddressLine1(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A004" ) || pId.equals( "addressLine2" ) ) { setAddressLine2(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A005" ) || pId.equals( "addressLine3" ) ) { setAddressLine3(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A006" ) || pId.equals( "alphaKey" ) ) { setAlphaKey(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A007" ) || pId.equals( "city" ) ) { setCity(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A008" ) || pId.equals( "countryId" ) ) { setCountryId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A009" ) || pId.equals( "countryStateId" ) ) { setCountryStateId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A010" ) || pId.equals( "cityStateAndZip" ) ) { setCityStateAndZip(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A011" ) || pId.equals( "postalCode" ) ) { setPostalCode(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A012" ) || pId.equals( "imageId" ) ) { setImageId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A013" ) || pId.equals( "timeZone" ) ) { setTimeZone(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A014" ) || pId.equals( "companyPhone1" ) ) { setCompanyPhone1(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A015" ) || pId.equals( "companyPhone2" ) ) { setCompanyPhone2(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A016" ) || pId.equals( "companyFax" ) ) { setCompanyFax(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A017" ) || pId.equals( "companyPhone3" ) ) { setCompanyPhone3(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A018" ) || pId.equals( "currencyId" ) ) { setCurrencyId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A019" ) || pId.equals( "webAddress" ) ) { setWebAddress(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A020" ) || pId.equals( "attention" ) ) { setAttention(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A021" ) || pId.equals( "contact" ) ) { setContact(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A022" ) || pId.equals( "attentionName" ) ) { setAttentionName(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A023" ) || pId.equals( "contactName" ) ) { setContactName(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A024" ) || pId.equals( "attentionEmail" ) ) { setAttentionEmail(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A025" ) || pId.equals( "contactEmail" ) ) { setContactEmail(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A026" ) || pId.equals( "contactPhone" ) ) { setContactPhone(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A027" ) || pId.equals( "certificationEmail" ) ) { setCertificationEmail(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A028" ) || pId.equals( "invoiceEmail" ) ) { setInvoiceEmail(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A029" ) || pId.equals( "statementEmail" ) ) { setStatementEmail(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A030" ) || pId.equals( "commentBox" ) ) { setCommentBox(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A031" ) || pId.equals( "packagingTypeId" ) ) { setPackagingTypeId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A032" ) || pId.equals( "unitOfPrice" ) ) { setUnitOfPrice(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A033" ) || pId.equals( "productionSortOrder" ) ) { setProductionSortOrder(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A034" ) || pId.equals( "paymentsAppliedBy" ) ) { setPaymentsAppliedBy(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A035" ) || pId.equals( "manager" ) ) { setManager(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A036" ) || pId.equals( "ouraccount" ) ) { setOuraccount(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A037" ) || pId.equals( "priority" ) ) { setPriority(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A038" ) || pId.equals( "lastInvoice" ) ) { setLastInvoice(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A039" ) || pId.equals( "lastWorkOrder" ) ) { setLastWorkOrder(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A040" ) || pId.equals( "lastPaymentCheck" ) ) { setLastPaymentCheck(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A041" ) || pId.equals( "upsAccount" ) ) { setUpsAccount(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A042" ) || pId.equals( "fedExAccount" ) ) { setFedExAccount(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A043" ) || pId.equals( "customerShipToId" ) ) { setCustomerShipToId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A044" ) || pId.equals( "defaultLocation" ) ) { setDefaultLocation(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A045" ) || pId.equals( "arTermsId" ) ) { setArTermsId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A046" ) || pId.equals( "creditLimitId" ) ) { setCreditLimitId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A047" ) || pId.equals( "financeChargeId" ) ) { setFinanceChargeId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A048" ) || pId.equals( "packageTypeId" ) ) { setPackageTypeId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A049" ) || pId.equals( "salesGroup" ) ) { setSalesGroup(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A050" ) || pId.equals( "shipZoneId" ) ) { setShipZoneId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A051" ) || pId.equals( "shipMethodId" ) ) { setShipMethodId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A052" ) || pId.equals( "qbCompanyName" ) ) { setQbCompanyName(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A053" ) || pId.equals( "quickbooksCustomerName" ) ) { setQuickbooksCustomerName(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A054" ) || pId.equals( "customerGroupId" ) ) { setCustomerGroupId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A055" ) || pId.equals( "customerLevelId" ) ) { setCustomerLevelId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A056" ) || pId.equals( "customerClassId" ) ) { setCustomerClassId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A057" ) || pId.equals( "quickbooksCustomerClass" ) ) { setQuickbooksCustomerClass(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A058" ) || pId.equals( "blanketPo" ) ) { setBlanketPo(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A059" ) || pId.equals( "federalTaxId" ) ) { setFederalTaxId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A060" ) || pId.equals( "priceListId" ) ) { setPriceListId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A061" ) || pId.equals( "salesTerritoryId" ) ) { setSalesTerritoryId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A062" ) || pId.equals( "salesTax" ) ) { setSalesTax(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A063" ) || pId.equals( "taxExemptId" ) ) { setTaxExemptId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A064" ) || pId.equals( "certificationChargeCode" ) ) { setCertificationChargeCode(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A065" ) || pId.equals( "packChargeCode" ) ) { setPackChargeCode(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A066" ) || pId.equals( "unpackChargeCode" ) ) { setUnpackChargeCode(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A067" ) || pId.equals( "wastetreatmentChargeCode" ) ) { setWastetreatmentChargeCode(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A068" ) || pId.equals( "energychargecode" ) ) { setEnergychargecode(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A069" ) || pId.equals( "chargeCode1" ) ) { setChargeCode1(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A070" ) || pId.equals( "chargeCode2" ) ) { setChargeCode2(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A071" ) || pId.equals( "productCodeId" ) ) { setProductCodeId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A072" ) || pId.equals( "nadcapcertCode" ) ) { setNadcapcertCode(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A073" ) || pId.equals( "taxResalesNumber" ) ) { setTaxResalesNumber(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A074" ) || pId.equals( "salutationId" ) ) { setSalutationId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A075" ) || pId.equals( "firstName" ) ) { setFirstName(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A076" ) || pId.equals( "middleInitial" ) ) { setMiddleInitial(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A077" ) || pId.equals( "lastName" ) ) { setLastName(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A079" ) || pId.equals( "billtoBillingNotes" ) ) { setBilltoBillingNotes(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A080" ) || pId.equals( "priceChangedBy" ) ) { setPriceChangedBy(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A081" ) || pId.equals( "qbSalutation" ) ) { setQbSalutation(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A082" ) || pId.equals( "qbFirstName" ) ) { setQbFirstName(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A083" ) || pId.equals( "qbMiddleName" ) ) { setQbMiddleName(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A084" ) || pId.equals( "qbLastName" ) ) { setQbLastName(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A085" ) || pId.equals( "qbCellPhone" ) ) { setQbCellPhone(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A086" ) || pId.equals( "qbEmail" ) ) { setQbEmail(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A087" ) || pId.equals( "qbClass" ) ) { setQbClass(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A088" ) || pId.equals( "qbCustomerTitle" ) ) { setQbCustomerTitle(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A090" ) || pId.equals( "creditStatus" ) ) { setCreditStatus(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A099" ) || pId.equals( "siteId" ) ) { setSiteId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A101" ) || pId.equals( "revisedBy" ) ) { setRevisedBy(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "C000" ) || pId.equals( "customerId" ) ) { setCustomerId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "C001" ) || pId.equals( "customerBilltoId" ) ) { setCustomerBilltoId(pData);return true; } // AZBEANB1.1620
    	return false; } // AZBEANB1.1635
     // AZBEANB2 Set Getters and Setters // AZBEANB2.135
    /** sql column name of A001 */ // AZBEANB2.3010
    public static final String snCustomerBilltoDesc = "customerBilltoDesc"; // AZBEANB2.3025
    /** A001 */ // AZBEANB2.2020
    public String getCustomerBilltoDesc() { // AZBEANB2.2050
    	return A001; } // AZBEANB2.2080
    public void setCustomerBilltoDesc( String _A001 ) { // AZBEANB2.2110
    	A001 = _A001; } // AZBEANB2.2260
    /** whether A001 changed since read from db */ // AZBEANB2.3060
    public boolean customerBilltoDescChanged() { // AZBEANB2.3075
    	if ( SA001 == null ) return A001 != null; // AZBEANB2.3090
    	else return ! SA001.equals( A001 ); } // AZBEANB2.3105
    /** sql column name of A002 */ // AZBEANB2.3010
    public static final String snNickname = "nickname"; // AZBEANB2.3025
    /** A002 */ // AZBEANB2.2020
    public String getNickname() { // AZBEANB2.2050
    	return A002; } // AZBEANB2.2080
    public void setNickname( String _A002 ) { // AZBEANB2.2110
    	A002 = _A002; } // AZBEANB2.2260
    /** whether A002 changed since read from db */ // AZBEANB2.3060
    public boolean nicknameChanged() { // AZBEANB2.3075
    	if ( SA002 == null ) return A002 != null; // AZBEANB2.3090
    	else return ! SA002.equals( A002 ); } // AZBEANB2.3105
    /** sql column name of A003 */ // AZBEANB2.3010
    public static final String snAddressLine1 = "addressLine1"; // AZBEANB2.3025
    /** A003 */ // AZBEANB2.2020
    public String getAddressLine1() { // AZBEANB2.2050
    	return A003; } // AZBEANB2.2080
    public void setAddressLine1( String _A003 ) { // AZBEANB2.2110
    	A003 = _A003; } // AZBEANB2.2260
    /** whether A003 changed since read from db */ // AZBEANB2.3060
    public boolean addressLine1Changed() { // AZBEANB2.3075
    	if ( SA003 == null ) return A003 != null; // AZBEANB2.3090
    	else return ! SA003.equals( A003 ); } // AZBEANB2.3105
    /** sql column name of A004 */ // AZBEANB2.3010
    public static final String snAddressLine2 = "addressLine2"; // AZBEANB2.3025
    /** A004 */ // AZBEANB2.2020
    public String getAddressLine2() { // AZBEANB2.2050
    	return A004; } // AZBEANB2.2080
    public void setAddressLine2( String _A004 ) { // AZBEANB2.2110
    	A004 = _A004; } // AZBEANB2.2260
    /** whether A004 changed since read from db */ // AZBEANB2.3060
    public boolean addressLine2Changed() { // AZBEANB2.3075
    	if ( SA004 == null ) return A004 != null; // AZBEANB2.3090
    	else return ! SA004.equals( A004 ); } // AZBEANB2.3105
    /** sql column name of A005 */ // AZBEANB2.3010
    public static final String snAddressLine3 = "addressLine3"; // AZBEANB2.3025
    /** A005 */ // AZBEANB2.2020
    public String getAddressLine3() { // AZBEANB2.2050
    	return A005; } // AZBEANB2.2080
    public void setAddressLine3( String _A005 ) { // AZBEANB2.2110
    	A005 = _A005; } // AZBEANB2.2260
    /** whether A005 changed since read from db */ // AZBEANB2.3060
    public boolean addressLine3Changed() { // AZBEANB2.3075
    	if ( SA005 == null ) return A005 != null; // AZBEANB2.3090
    	else return ! SA005.equals( A005 ); } // AZBEANB2.3105
    /** sql column name of A006 */ // AZBEANB2.3010
    public static final String snAlphaKey = "alphaKey"; // AZBEANB2.3025
    /** A006 */ // AZBEANB2.2020
    public String getAlphaKey() { // AZBEANB2.2050
    	return A006; } // AZBEANB2.2080
    public void setAlphaKey( String _A006 ) { // AZBEANB2.2110
    	A006 = _A006; } // AZBEANB2.2260
    /** whether A006 changed since read from db */ // AZBEANB2.3060
    public boolean alphaKeyChanged() { // AZBEANB2.3075
    	if ( SA006 == null ) return A006 != null; // AZBEANB2.3090
    	else return ! SA006.equals( A006 ); } // AZBEANB2.3105
    /** sql column name of A007 */ // AZBEANB2.3010
    public static final String snCity = "city"; // AZBEANB2.3025
    /** A007 */ // AZBEANB2.2020
    public String getCity() { // AZBEANB2.2050
    	return A007; } // AZBEANB2.2080
    public void setCity( String _A007 ) { // AZBEANB2.2110
    	A007 = _A007; } // AZBEANB2.2260
    /** whether A007 changed since read from db */ // AZBEANB2.3060
    public boolean cityChanged() { // AZBEANB2.3075
    	if ( SA007 == null ) return A007 != null; // AZBEANB2.3090
    	else return ! SA007.equals( A007 ); } // AZBEANB2.3105
    /** sql column name of A008 */ // AZBEANB2.3010
    public static final String snCountryId = "countryId"; // AZBEANB2.3025
    /** A008 */ // AZBEANB2.2020
    public String getCountryId() { // AZBEANB2.2050
    	return A008; } // AZBEANB2.2080
    public void setCountryId( String _A008 ) { // AZBEANB2.2110
    	A008 = _A008; } // AZBEANB2.2260
    /** whether A008 changed since read from db */ // AZBEANB2.3060
    public boolean countryIdChanged() { // AZBEANB2.3075
    	if ( SA008 == null ) return A008 != null; // AZBEANB2.3090
    	else return ! SA008.equals( A008 ); } // AZBEANB2.3105
    /** sql column name of A009 */ // AZBEANB2.3010
    public static final String snCountryStateId = "countryStateId"; // AZBEANB2.3025
    /** A009 */ // AZBEANB2.2020
    public String getCountryStateId() { // AZBEANB2.2050
    	return A009; } // AZBEANB2.2080
    public void setCountryStateId( String _A009 ) { // AZBEANB2.2110
    	A009 = _A009; } // AZBEANB2.2260
    /** whether A009 changed since read from db */ // AZBEANB2.3060
    public boolean countryStateIdChanged() { // AZBEANB2.3075
    	if ( SA009 == null ) return A009 != null; // AZBEANB2.3090
    	else return ! SA009.equals( A009 ); } // AZBEANB2.3105
    /** sql column name of A010 */ // AZBEANB2.3010
    public static final String snCityStateAndZip = "cityStateAndZip"; // AZBEANB2.3025
    /** A010 */ // AZBEANB2.2020
    public String getCityStateAndZip() { // AZBEANB2.2050
    	return A010; } // AZBEANB2.2080
    public void setCityStateAndZip( String _A010 ) { // AZBEANB2.2110
    	A010 = _A010; } // AZBEANB2.2260
    /** whether A010 changed since read from db */ // AZBEANB2.3060
    public boolean cityStateAndZipChanged() { // AZBEANB2.3075
    	if ( SA010 == null ) return A010 != null; // AZBEANB2.3090
    	else return ! SA010.equals( A010 ); } // AZBEANB2.3105
    /** sql column name of A011 */ // AZBEANB2.3010
    public static final String snPostalCode = "postalCode"; // AZBEANB2.3025
    /** A011 */ // AZBEANB2.2020
    public String getPostalCode() { // AZBEANB2.2050
    	return A011; } // AZBEANB2.2080
    public void setPostalCode( String _A011 ) { // AZBEANB2.2110
    	A011 = _A011; } // AZBEANB2.2260
    /** whether A011 changed since read from db */ // AZBEANB2.3060
    public boolean postalCodeChanged() { // AZBEANB2.3075
    	if ( SA011 == null ) return A011 != null; // AZBEANB2.3090
    	else return ! SA011.equals( A011 ); } // AZBEANB2.3105
    /** sql column name of A012 */ // AZBEANB2.3010
    public static final String snImageId = "imageId"; // AZBEANB2.3025
    /** A012 */ // AZBEANB2.2020
    public String getImageId() { // AZBEANB2.2050
    	return A012; } // AZBEANB2.2080
    public void setImageId( String _A012 ) { // AZBEANB2.2110
    	A012 = _A012; } // AZBEANB2.2260
    /** whether A012 changed since read from db */ // AZBEANB2.3060
    public boolean imageIdChanged() { // AZBEANB2.3075
    	if ( SA012 == null ) return A012 != null; // AZBEANB2.3090
    	else return ! SA012.equals( A012 ); } // AZBEANB2.3105
    /** sql column name of A013 */ // AZBEANB2.3010
    public static final String snTimeZone = "timeZone"; // AZBEANB2.3025
    /** A013 */ // AZBEANB2.2020
    public String getTimeZone() { // AZBEANB2.2050
    	return A013; } // AZBEANB2.2080
    public void setTimeZone( String _A013 ) { // AZBEANB2.2110
    	A013 = _A013; } // AZBEANB2.2260
    /** whether A013 changed since read from db */ // AZBEANB2.3060
    public boolean timeZoneChanged() { // AZBEANB2.3075
    	if ( SA013 == null ) return A013 != null; // AZBEANB2.3090
    	else return ! SA013.equals( A013 ); } // AZBEANB2.3105
    /** sql column name of A014 */ // AZBEANB2.3010
    public static final String snCompanyPhone1 = "companyPhone1"; // AZBEANB2.3025
    /** A014 */ // AZBEANB2.2020
    public String getCompanyPhone1() { // AZBEANB2.2050
    	return A014; } // AZBEANB2.2080
    public void setCompanyPhone1( String _A014 ) { // AZBEANB2.2110
    	A014 = _A014; } // AZBEANB2.2260
    /** whether A014 changed since read from db */ // AZBEANB2.3060
    public boolean companyPhone1Changed() { // AZBEANB2.3075
    	if ( SA014 == null ) return A014 != null; // AZBEANB2.3090
    	else return ! SA014.equals( A014 ); } // AZBEANB2.3105
    /** sql column name of A015 */ // AZBEANB2.3010
    public static final String snCompanyPhone2 = "companyPhone2"; // AZBEANB2.3025
    /** A015 */ // AZBEANB2.2020
    public String getCompanyPhone2() { // AZBEANB2.2050
    	return A015; } // AZBEANB2.2080
    public void setCompanyPhone2( String _A015 ) { // AZBEANB2.2110
    	A015 = _A015; } // AZBEANB2.2260
    /** whether A015 changed since read from db */ // AZBEANB2.3060
    public boolean companyPhone2Changed() { // AZBEANB2.3075
    	if ( SA015 == null ) return A015 != null; // AZBEANB2.3090
    	else return ! SA015.equals( A015 ); } // AZBEANB2.3105
    /** sql column name of A016 */ // AZBEANB2.3010
    public static final String snCompanyFax = "companyFax"; // AZBEANB2.3025
    /** A016 */ // AZBEANB2.2020
    public String getCompanyFax() { // AZBEANB2.2050
    	return A016; } // AZBEANB2.2080
    public void setCompanyFax( String _A016 ) { // AZBEANB2.2110
    	A016 = _A016; } // AZBEANB2.2260
    /** whether A016 changed since read from db */ // AZBEANB2.3060
    public boolean companyFaxChanged() { // AZBEANB2.3075
    	if ( SA016 == null ) return A016 != null; // AZBEANB2.3090
    	else return ! SA016.equals( A016 ); } // AZBEANB2.3105
    /** sql column name of A017 */ // AZBEANB2.3010
    public static final String snCompanyPhone3 = "companyPhone3"; // AZBEANB2.3025
    /** A017 */ // AZBEANB2.2020
    public String getCompanyPhone3() { // AZBEANB2.2050
    	return A017; } // AZBEANB2.2080
    public void setCompanyPhone3( String _A017 ) { // AZBEANB2.2110
    	A017 = _A017; } // AZBEANB2.2260
    /** whether A017 changed since read from db */ // AZBEANB2.3060
    public boolean companyPhone3Changed() { // AZBEANB2.3075
    	if ( SA017 == null ) return A017 != null; // AZBEANB2.3090
    	else return ! SA017.equals( A017 ); } // AZBEANB2.3105
    /** sql column name of A018 */ // AZBEANB2.3010
    public static final String snCurrencyId = "currencyId"; // AZBEANB2.3025
    /** A018 */ // AZBEANB2.2020
    public String getCurrencyId() { // AZBEANB2.2050
    	return A018; } // AZBEANB2.2080
    public void setCurrencyId( String _A018 ) { // AZBEANB2.2110
    	A018 = _A018; } // AZBEANB2.2260
    /** whether A018 changed since read from db */ // AZBEANB2.3060
    public boolean currencyIdChanged() { // AZBEANB2.3075
    	if ( SA018 == null ) return A018 != null; // AZBEANB2.3090
    	else return ! SA018.equals( A018 ); } // AZBEANB2.3105
    /** sql column name of A019 */ // AZBEANB2.3010
    public static final String snWebAddress = "webAddress"; // AZBEANB2.3025
    /** A019 */ // AZBEANB2.2020
    public String getWebAddress() { // AZBEANB2.2050
    	return A019; } // AZBEANB2.2080
    public void setWebAddress( String _A019 ) { // AZBEANB2.2110
    	A019 = _A019; } // AZBEANB2.2260
    /** whether A019 changed since read from db */ // AZBEANB2.3060
    public boolean webAddressChanged() { // AZBEANB2.3075
    	if ( SA019 == null ) return A019 != null; // AZBEANB2.3090
    	else return ! SA019.equals( A019 ); } // AZBEANB2.3105
    /** sql column name of A020 */ // AZBEANB2.3010
    public static final String snAttention = "attention"; // AZBEANB2.3025
    /** A020 */ // AZBEANB2.2020
    public String getAttention() { // AZBEANB2.2050
    	return A020; } // AZBEANB2.2080
    public void setAttention( String _A020 ) { // AZBEANB2.2110
    	A020 = _A020; } // AZBEANB2.2260
    /** whether A020 changed since read from db */ // AZBEANB2.3060
    public boolean attentionChanged() { // AZBEANB2.3075
    	if ( SA020 == null ) return A020 != null; // AZBEANB2.3090
    	else return ! SA020.equals( A020 ); } // AZBEANB2.3105
    /** sql column name of A021 */ // AZBEANB2.3010
    public static final String snContact = "contact"; // AZBEANB2.3025
    /** A021 */ // AZBEANB2.2020
    public String getContact() { // AZBEANB2.2050
    	return A021; } // AZBEANB2.2080
    public void setContact( String _A021 ) { // AZBEANB2.2110
    	A021 = _A021; } // AZBEANB2.2260
    /** whether A021 changed since read from db */ // AZBEANB2.3060
    public boolean contactChanged() { // AZBEANB2.3075
    	if ( SA021 == null ) return A021 != null; // AZBEANB2.3090
    	else return ! SA021.equals( A021 ); } // AZBEANB2.3105
    /** sql column name of A022 */ // AZBEANB2.3010
    public static final String snAttentionName = "attentionName"; // AZBEANB2.3025
    /** A022 */ // AZBEANB2.2020
    public String getAttentionName() { // AZBEANB2.2050
    	return A022; } // AZBEANB2.2080
    public void setAttentionName( String _A022 ) { // AZBEANB2.2110
    	A022 = _A022; } // AZBEANB2.2260
    /** whether A022 changed since read from db */ // AZBEANB2.3060
    public boolean attentionNameChanged() { // AZBEANB2.3075
    	if ( SA022 == null ) return A022 != null; // AZBEANB2.3090
    	else return ! SA022.equals( A022 ); } // AZBEANB2.3105
    /** sql column name of A023 */ // AZBEANB2.3010
    public static final String snContactName = "contactName"; // AZBEANB2.3025
    /** A023 */ // AZBEANB2.2020
    public String getContactName() { // AZBEANB2.2050
    	return A023; } // AZBEANB2.2080
    public void setContactName( String _A023 ) { // AZBEANB2.2110
    	A023 = _A023; } // AZBEANB2.2260
    /** whether A023 changed since read from db */ // AZBEANB2.3060
    public boolean contactNameChanged() { // AZBEANB2.3075
    	if ( SA023 == null ) return A023 != null; // AZBEANB2.3090
    	else return ! SA023.equals( A023 ); } // AZBEANB2.3105
    /** sql column name of A024 */ // AZBEANB2.3010
    public static final String snAttentionEmail = "attentionEmail"; // AZBEANB2.3025
    /** A024 */ // AZBEANB2.2020
    public String getAttentionEmail() { // AZBEANB2.2050
    	return A024; } // AZBEANB2.2080
    public void setAttentionEmail( String _A024 ) { // AZBEANB2.2110
    	A024 = _A024; } // AZBEANB2.2260
    /** whether A024 changed since read from db */ // AZBEANB2.3060
    public boolean attentionEmailChanged() { // AZBEANB2.3075
    	if ( SA024 == null ) return A024 != null; // AZBEANB2.3090
    	else return ! SA024.equals( A024 ); } // AZBEANB2.3105
    /** sql column name of A025 */ // AZBEANB2.3010
    public static final String snContactEmail = "contactEmail"; // AZBEANB2.3025
    /** A025 */ // AZBEANB2.2020
    public String getContactEmail() { // AZBEANB2.2050
    	return A025; } // AZBEANB2.2080
    public void setContactEmail( String _A025 ) { // AZBEANB2.2110
    	A025 = _A025; } // AZBEANB2.2260
    /** whether A025 changed since read from db */ // AZBEANB2.3060
    public boolean contactEmailChanged() { // AZBEANB2.3075
    	if ( SA025 == null ) return A025 != null; // AZBEANB2.3090
    	else return ! SA025.equals( A025 ); } // AZBEANB2.3105
    /** sql column name of A026 */ // AZBEANB2.3010
    public static final String snContactPhone = "contactPhone"; // AZBEANB2.3025
    /** A026 */ // AZBEANB2.2020
    public String getContactPhone() { // AZBEANB2.2050
    	return A026; } // AZBEANB2.2080
    public void setContactPhone( String _A026 ) { // AZBEANB2.2110
    	A026 = _A026; } // AZBEANB2.2260
    /** whether A026 changed since read from db */ // AZBEANB2.3060
    public boolean contactPhoneChanged() { // AZBEANB2.3075
    	if ( SA026 == null ) return A026 != null; // AZBEANB2.3090
    	else return ! SA026.equals( A026 ); } // AZBEANB2.3105
    /** sql column name of A027 */ // AZBEANB2.3010
    public static final String snCertificationEmail = "certificationEmail"; // AZBEANB2.3025
    /** A027 */ // AZBEANB2.2020
    public String getCertificationEmail() { // AZBEANB2.2050
    	return A027; } // AZBEANB2.2080
    public void setCertificationEmail( String _A027 ) { // AZBEANB2.2110
    	A027 = _A027; } // AZBEANB2.2260
    /** whether A027 changed since read from db */ // AZBEANB2.3060
    public boolean certificationEmailChanged() { // AZBEANB2.3075
    	if ( SA027 == null ) return A027 != null; // AZBEANB2.3090
    	else return ! SA027.equals( A027 ); } // AZBEANB2.3105
    /** sql column name of A028 */ // AZBEANB2.3010
    public static final String snInvoiceEmail = "invoiceEmail"; // AZBEANB2.3025
    /** A028 */ // AZBEANB2.2020
    public String getInvoiceEmail() { // AZBEANB2.2050
    	return A028; } // AZBEANB2.2080
    public void setInvoiceEmail( String _A028 ) { // AZBEANB2.2110
    	A028 = _A028; } // AZBEANB2.2260
    /** whether A028 changed since read from db */ // AZBEANB2.3060
    public boolean invoiceEmailChanged() { // AZBEANB2.3075
    	if ( SA028 == null ) return A028 != null; // AZBEANB2.3090
    	else return ! SA028.equals( A028 ); } // AZBEANB2.3105
    /** sql column name of A029 */ // AZBEANB2.3010
    public static final String snStatementEmail = "statementEmail"; // AZBEANB2.3025
    /** A029 */ // AZBEANB2.2020
    public String getStatementEmail() { // AZBEANB2.2050
    	return A029; } // AZBEANB2.2080
    public void setStatementEmail( String _A029 ) { // AZBEANB2.2110
    	A029 = _A029; } // AZBEANB2.2260
    /** whether A029 changed since read from db */ // AZBEANB2.3060
    public boolean statementEmailChanged() { // AZBEANB2.3075
    	if ( SA029 == null ) return A029 != null; // AZBEANB2.3090
    	else return ! SA029.equals( A029 ); } // AZBEANB2.3105
    /** sql column name of A030 */ // AZBEANB2.3010
    public static final String snCommentBox = "commentBox"; // AZBEANB2.3025
    /** A030 */ // AZBEANB2.2020
    public String getCommentBox() { // AZBEANB2.2050
    	return A030; } // AZBEANB2.2080
    public void setCommentBox( String _A030 ) { // AZBEANB2.2110
    	A030 = _A030; } // AZBEANB2.2260
    /** whether A030 changed since read from db */ // AZBEANB2.3060
    public boolean commentBoxChanged() { // AZBEANB2.3075
    	if ( SA030 == null ) return A030 != null; // AZBEANB2.3090
    	else return ! SA030.equals( A030 ); } // AZBEANB2.3105
    /** sql column name of A031 */ // AZBEANB2.3010
    public static final String snPackagingTypeId = "packagingTypeId"; // AZBEANB2.3025
    /** A031 */ // AZBEANB2.2020
    public String getPackagingTypeId() { // AZBEANB2.2050
    	return A031; } // AZBEANB2.2080
    public void setPackagingTypeId( String _A031 ) { // AZBEANB2.2110
    	A031 = _A031; } // AZBEANB2.2260
    /** whether A031 changed since read from db */ // AZBEANB2.3060
    public boolean packagingTypeIdChanged() { // AZBEANB2.3075
    	if ( SA031 == null ) return A031 != null; // AZBEANB2.3090
    	else return ! SA031.equals( A031 ); } // AZBEANB2.3105
    /** sql column name of A032 */ // AZBEANB2.3010
    public static final String snUnitOfPrice = "unitOfPrice"; // AZBEANB2.3025
    /** A032 */ // AZBEANB2.2020
    public String getUnitOfPrice() { // AZBEANB2.2050
    	return A032; } // AZBEANB2.2080
    public void setUnitOfPrice( String _A032 ) { // AZBEANB2.2110
    	A032 = _A032; } // AZBEANB2.2260
    /** whether A032 changed since read from db */ // AZBEANB2.3060
    public boolean unitOfPriceChanged() { // AZBEANB2.3075
    	if ( SA032 == null ) return A032 != null; // AZBEANB2.3090
    	else return ! SA032.equals( A032 ); } // AZBEANB2.3105
    /** sql column name of A033 */ // AZBEANB2.3010
    public static final String snProductionSortOrder = "productionSortOrder"; // AZBEANB2.3025
    /** A033 */ // AZBEANB2.2020
    public String getProductionSortOrder() { // AZBEANB2.2050
    	return A033; } // AZBEANB2.2080
    public void setProductionSortOrder( String _A033 ) { // AZBEANB2.2110
    	A033 = _A033; } // AZBEANB2.2260
    /** whether A033 changed since read from db */ // AZBEANB2.3060
    public boolean productionSortOrderChanged() { // AZBEANB2.3075
    	if ( SA033 == null ) return A033 != null; // AZBEANB2.3090
    	else return ! SA033.equals( A033 ); } // AZBEANB2.3105
    /** sql column name of A034 */ // AZBEANB2.3010
    public static final String snPaymentsAppliedBy = "paymentsAppliedBy"; // AZBEANB2.3025
    /** A034 */ // AZBEANB2.2020
    public String getPaymentsAppliedBy() { // AZBEANB2.2050
    	return A034; } // AZBEANB2.2080
    public void setPaymentsAppliedBy( String _A034 ) { // AZBEANB2.2110
    	A034 = _A034; } // AZBEANB2.2260
    /** whether A034 changed since read from db */ // AZBEANB2.3060
    public boolean paymentsAppliedByChanged() { // AZBEANB2.3075
    	if ( SA034 == null ) return A034 != null; // AZBEANB2.3090
    	else return ! SA034.equals( A034 ); } // AZBEANB2.3105
    /** sql column name of A035 */ // AZBEANB2.3010
    public static final String snManager = "manager"; // AZBEANB2.3025
    /** A035 */ // AZBEANB2.2020
    public String getManager() { // AZBEANB2.2050
    	return A035; } // AZBEANB2.2080
    public void setManager( String _A035 ) { // AZBEANB2.2110
    	A035 = _A035; } // AZBEANB2.2260
    /** whether A035 changed since read from db */ // AZBEANB2.3060
    public boolean managerChanged() { // AZBEANB2.3075
    	if ( SA035 == null ) return A035 != null; // AZBEANB2.3090
    	else return ! SA035.equals( A035 ); } // AZBEANB2.3105
    /** sql column name of A036 */ // AZBEANB2.3010
    public static final String snOuraccount = "ouraccount"; // AZBEANB2.3025
    /** A036 */ // AZBEANB2.2020
    public String getOuraccount() { // AZBEANB2.2050
    	return A036; } // AZBEANB2.2080
    public void setOuraccount( String _A036 ) { // AZBEANB2.2110
    	A036 = _A036; } // AZBEANB2.2260
    /** whether A036 changed since read from db */ // AZBEANB2.3060
    public boolean ouraccountChanged() { // AZBEANB2.3075
    	if ( SA036 == null ) return A036 != null; // AZBEANB2.3090
    	else return ! SA036.equals( A036 ); } // AZBEANB2.3105
    /** sql column name of A037 */ // AZBEANB2.3010
    public static final String snPriority = "priority"; // AZBEANB2.3025
    /** A037 */ // AZBEANB2.2020
    public String getPriority() { // AZBEANB2.2050
    	return A037; } // AZBEANB2.2080
    public void setPriority( String _A037 ) { // AZBEANB2.2110
    	A037 = _A037; } // AZBEANB2.2260
    /** whether A037 changed since read from db */ // AZBEANB2.3060
    public boolean priorityChanged() { // AZBEANB2.3075
    	if ( SA037 == null ) return A037 != null; // AZBEANB2.3090
    	else return ! SA037.equals( A037 ); } // AZBEANB2.3105
    /** sql column name of A038 */ // AZBEANB2.3010
    public static final String snLastInvoice = "lastInvoice"; // AZBEANB2.3025
    /** A038 */ // AZBEANB2.2020
    public String getLastInvoice() { // AZBEANB2.2050
    	return A038; } // AZBEANB2.2080
    public void setLastInvoice( String _A038 ) { // AZBEANB2.2110
    	A038 = _A038; } // AZBEANB2.2260
    /** whether A038 changed since read from db */ // AZBEANB2.3060
    public boolean lastInvoiceChanged() { // AZBEANB2.3075
    	if ( SA038 == null ) return A038 != null; // AZBEANB2.3090
    	else return ! SA038.equals( A038 ); } // AZBEANB2.3105
    /** sql column name of A039 */ // AZBEANB2.3010
    public static final String snLastWorkOrder = "lastWorkOrder"; // AZBEANB2.3025
    /** A039 */ // AZBEANB2.2020
    public String getLastWorkOrder() { // AZBEANB2.2050
    	return A039; } // AZBEANB2.2080
    public void setLastWorkOrder( String _A039 ) { // AZBEANB2.2110
    	A039 = _A039; } // AZBEANB2.2260
    /** whether A039 changed since read from db */ // AZBEANB2.3060
    public boolean lastWorkOrderChanged() { // AZBEANB2.3075
    	if ( SA039 == null ) return A039 != null; // AZBEANB2.3090
    	else return ! SA039.equals( A039 ); } // AZBEANB2.3105
    /** sql column name of A040 */ // AZBEANB2.3010
    public static final String snLastPaymentCheck = "lastPaymentCheck"; // AZBEANB2.3025
    /** A040 */ // AZBEANB2.2020
    public String getLastPaymentCheck() { // AZBEANB2.2050
    	return A040; } // AZBEANB2.2080
    public void setLastPaymentCheck( String _A040 ) { // AZBEANB2.2110
    	A040 = _A040; } // AZBEANB2.2260
    /** whether A040 changed since read from db */ // AZBEANB2.3060
    public boolean lastPaymentCheckChanged() { // AZBEANB2.3075
    	if ( SA040 == null ) return A040 != null; // AZBEANB2.3090
    	else return ! SA040.equals( A040 ); } // AZBEANB2.3105
    /** sql column name of A041 */ // AZBEANB2.3010
    public static final String snUpsAccount = "upsAccount"; // AZBEANB2.3025
    /** A041 */ // AZBEANB2.2020
    public String getUpsAccount() { // AZBEANB2.2050
    	return A041; } // AZBEANB2.2080
    public void setUpsAccount( String _A041 ) { // AZBEANB2.2110
    	A041 = _A041; } // AZBEANB2.2260
    /** whether A041 changed since read from db */ // AZBEANB2.3060
    public boolean upsAccountChanged() { // AZBEANB2.3075
    	if ( SA041 == null ) return A041 != null; // AZBEANB2.3090
    	else return ! SA041.equals( A041 ); } // AZBEANB2.3105
    /** sql column name of A042 */ // AZBEANB2.3010
    public static final String snFedExAccount = "fedExAccount"; // AZBEANB2.3025
    /** A042 */ // AZBEANB2.2020
    public String getFedExAccount() { // AZBEANB2.2050
    	return A042; } // AZBEANB2.2080
    public void setFedExAccount( String _A042 ) { // AZBEANB2.2110
    	A042 = _A042; } // AZBEANB2.2260
    /** whether A042 changed since read from db */ // AZBEANB2.3060
    public boolean fedExAccountChanged() { // AZBEANB2.3075
    	if ( SA042 == null ) return A042 != null; // AZBEANB2.3090
    	else return ! SA042.equals( A042 ); } // AZBEANB2.3105
    /** sql column name of A043 */ // AZBEANB2.3010
    public static final String snCustomerShipToId = "customerShipToId"; // AZBEANB2.3025
    /** A043 */ // AZBEANB2.2020
    public String getCustomerShipToId() { // AZBEANB2.2050
    	return A043; } // AZBEANB2.2080
    public void setCustomerShipToId( String _A043 ) { // AZBEANB2.2110
    	A043 = _A043; } // AZBEANB2.2260
    /** whether A043 changed since read from db */ // AZBEANB2.3060
    public boolean customerShipToIdChanged() { // AZBEANB2.3075
    	if ( SA043 == null ) return A043 != null; // AZBEANB2.3090
    	else return ! SA043.equals( A043 ); } // AZBEANB2.3105
    /** sql column name of A044 */ // AZBEANB2.3010
    public static final String snDefaultLocation = "defaultLocation"; // AZBEANB2.3025
    /** A044 */ // AZBEANB2.2020
    public String getDefaultLocation() { // AZBEANB2.2050
    	return A044; } // AZBEANB2.2080
    public void setDefaultLocation( String _A044 ) { // AZBEANB2.2110
    	A044 = _A044; } // AZBEANB2.2260
    /** whether A044 changed since read from db */ // AZBEANB2.3060
    public boolean defaultLocationChanged() { // AZBEANB2.3075
    	if ( SA044 == null ) return A044 != null; // AZBEANB2.3090
    	else return ! SA044.equals( A044 ); } // AZBEANB2.3105
    /** sql column name of A045 */ // AZBEANB2.3010
    public static final String snArTermsId = "arTermsId"; // AZBEANB2.3025
    /** A045 */ // AZBEANB2.2020
    public String getArTermsId() { // AZBEANB2.2050
    	return A045; } // AZBEANB2.2080
    public void setArTermsId( String _A045 ) { // AZBEANB2.2110
    	A045 = _A045; } // AZBEANB2.2260
    /** whether A045 changed since read from db */ // AZBEANB2.3060
    public boolean arTermsIdChanged() { // AZBEANB2.3075
    	if ( SA045 == null ) return A045 != null; // AZBEANB2.3090
    	else return ! SA045.equals( A045 ); } // AZBEANB2.3105
    /** sql column name of A046 */ // AZBEANB2.3010
    public static final String snCreditLimitId = "creditLimitId"; // AZBEANB2.3025
    /** A046 */ // AZBEANB2.2020
    public String getCreditLimitId() { // AZBEANB2.2050
    	return A046; } // AZBEANB2.2080
    public void setCreditLimitId( String _A046 ) { // AZBEANB2.2110
    	A046 = _A046; } // AZBEANB2.2260
    /** whether A046 changed since read from db */ // AZBEANB2.3060
    public boolean creditLimitIdChanged() { // AZBEANB2.3075
    	if ( SA046 == null ) return A046 != null; // AZBEANB2.3090
    	else return ! SA046.equals( A046 ); } // AZBEANB2.3105
    /** sql column name of A047 */ // AZBEANB2.3010
    public static final String snFinanceChargeId = "financeChargeId"; // AZBEANB2.3025
    /** A047 */ // AZBEANB2.2020
    public String getFinanceChargeId() { // AZBEANB2.2050
    	return A047; } // AZBEANB2.2080
    public void setFinanceChargeId( String _A047 ) { // AZBEANB2.2110
    	A047 = _A047; } // AZBEANB2.2260
    /** whether A047 changed since read from db */ // AZBEANB2.3060
    public boolean financeChargeIdChanged() { // AZBEANB2.3075
    	if ( SA047 == null ) return A047 != null; // AZBEANB2.3090
    	else return ! SA047.equals( A047 ); } // AZBEANB2.3105
    /** sql column name of A048 */ // AZBEANB2.3010
    public static final String snPackageTypeId = "packageTypeId"; // AZBEANB2.3025
    /** A048 */ // AZBEANB2.2020
    public String getPackageTypeId() { // AZBEANB2.2050
    	return A048; } // AZBEANB2.2080
    public void setPackageTypeId( String _A048 ) { // AZBEANB2.2110
    	A048 = _A048; } // AZBEANB2.2260
    /** whether A048 changed since read from db */ // AZBEANB2.3060
    public boolean packageTypeIdChanged() { // AZBEANB2.3075
    	if ( SA048 == null ) return A048 != null; // AZBEANB2.3090
    	else return ! SA048.equals( A048 ); } // AZBEANB2.3105
    /** sql column name of A049 */ // AZBEANB2.3010
    public static final String snSalesGroup = "salesGroup"; // AZBEANB2.3025
    /** A049 */ // AZBEANB2.2020
    public String getSalesGroup() { // AZBEANB2.2050
    	return A049; } // AZBEANB2.2080
    public void setSalesGroup( String _A049 ) { // AZBEANB2.2110
    	A049 = _A049; } // AZBEANB2.2260
    /** whether A049 changed since read from db */ // AZBEANB2.3060
    public boolean salesGroupChanged() { // AZBEANB2.3075
    	if ( SA049 == null ) return A049 != null; // AZBEANB2.3090
    	else return ! SA049.equals( A049 ); } // AZBEANB2.3105
    /** sql column name of A050 */ // AZBEANB2.3010
    public static final String snShipZoneId = "shipZoneId"; // AZBEANB2.3025
    /** A050 */ // AZBEANB2.2020
    public String getShipZoneId() { // AZBEANB2.2050
    	return A050; } // AZBEANB2.2080
    public void setShipZoneId( String _A050 ) { // AZBEANB2.2110
    	A050 = _A050; } // AZBEANB2.2260
    /** whether A050 changed since read from db */ // AZBEANB2.3060
    public boolean shipZoneIdChanged() { // AZBEANB2.3075
    	if ( SA050 == null ) return A050 != null; // AZBEANB2.3090
    	else return ! SA050.equals( A050 ); } // AZBEANB2.3105
    /** sql column name of A051 */ // AZBEANB2.3010
    public static final String snShipMethodId = "shipMethodId"; // AZBEANB2.3025
    /** A051 */ // AZBEANB2.2020
    public String getShipMethodId() { // AZBEANB2.2050
    	return A051; } // AZBEANB2.2080
    public void setShipMethodId( String _A051 ) { // AZBEANB2.2110
    	A051 = _A051; } // AZBEANB2.2260
    /** whether A051 changed since read from db */ // AZBEANB2.3060
    public boolean shipMethodIdChanged() { // AZBEANB2.3075
    	if ( SA051 == null ) return A051 != null; // AZBEANB2.3090
    	else return ! SA051.equals( A051 ); } // AZBEANB2.3105
    /** sql column name of A052 */ // AZBEANB2.3010
    public static final String snQbCompanyName = "qbCompanyName"; // AZBEANB2.3025
    /** A052 */ // AZBEANB2.2020
    public String getQbCompanyName() { // AZBEANB2.2050
    	return A052; } // AZBEANB2.2080
    public void setQbCompanyName( String _A052 ) { // AZBEANB2.2110
    	A052 = _A052; } // AZBEANB2.2260
    /** whether A052 changed since read from db */ // AZBEANB2.3060
    public boolean qbCompanyNameChanged() { // AZBEANB2.3075
    	if ( SA052 == null ) return A052 != null; // AZBEANB2.3090
    	else return ! SA052.equals( A052 ); } // AZBEANB2.3105
    /** sql column name of A053 */ // AZBEANB2.3010
    public static final String snQuickbooksCustomerName = "quickbooksCustomerName"; // AZBEANB2.3025
    /** A053 */ // AZBEANB2.2020
    public String getQuickbooksCustomerName() { // AZBEANB2.2050
    	return A053; } // AZBEANB2.2080
    public void setQuickbooksCustomerName( String _A053 ) { // AZBEANB2.2110
    	A053 = _A053; } // AZBEANB2.2260
    /** whether A053 changed since read from db */ // AZBEANB2.3060
    public boolean quickbooksCustomerNameChanged() { // AZBEANB2.3075
    	if ( SA053 == null ) return A053 != null; // AZBEANB2.3090
    	else return ! SA053.equals( A053 ); } // AZBEANB2.3105
    /** sql column name of A054 */ // AZBEANB2.3010
    public static final String snCustomerGroupId = "customerGroupId"; // AZBEANB2.3025
    /** A054 */ // AZBEANB2.2020
    public String getCustomerGroupId() { // AZBEANB2.2050
    	return A054; } // AZBEANB2.2080
    public void setCustomerGroupId( String _A054 ) { // AZBEANB2.2110
    	A054 = _A054; } // AZBEANB2.2260
    /** whether A054 changed since read from db */ // AZBEANB2.3060
    public boolean customerGroupIdChanged() { // AZBEANB2.3075
    	if ( SA054 == null ) return A054 != null; // AZBEANB2.3090
    	else return ! SA054.equals( A054 ); } // AZBEANB2.3105
    /** sql column name of A055 */ // AZBEANB2.3010
    public static final String snCustomerLevelId = "customerLevelId"; // AZBEANB2.3025
    /** A055 */ // AZBEANB2.2020
    public String getCustomerLevelId() { // AZBEANB2.2050
    	return A055; } // AZBEANB2.2080
    public void setCustomerLevelId( String _A055 ) { // AZBEANB2.2110
    	A055 = _A055; } // AZBEANB2.2260
    /** whether A055 changed since read from db */ // AZBEANB2.3060
    public boolean customerLevelIdChanged() { // AZBEANB2.3075
    	if ( SA055 == null ) return A055 != null; // AZBEANB2.3090
    	else return ! SA055.equals( A055 ); } // AZBEANB2.3105
    /** sql column name of A056 */ // AZBEANB2.3010
    public static final String snCustomerClassId = "customerClassId"; // AZBEANB2.3025
    /** A056 */ // AZBEANB2.2020
    public String getCustomerClassId() { // AZBEANB2.2050
    	return A056; } // AZBEANB2.2080
    public void setCustomerClassId( String _A056 ) { // AZBEANB2.2110
    	A056 = _A056; } // AZBEANB2.2260
    /** whether A056 changed since read from db */ // AZBEANB2.3060
    public boolean customerClassIdChanged() { // AZBEANB2.3075
    	if ( SA056 == null ) return A056 != null; // AZBEANB2.3090
    	else return ! SA056.equals( A056 ); } // AZBEANB2.3105
    /** sql column name of A057 */ // AZBEANB2.3010
    public static final String snQuickbooksCustomerClass = "quickbooksCustomerClass"; // AZBEANB2.3025
    /** A057 */ // AZBEANB2.2020
    public String getQuickbooksCustomerClass() { // AZBEANB2.2050
    	return A057; } // AZBEANB2.2080
    public void setQuickbooksCustomerClass( String _A057 ) { // AZBEANB2.2110
    	A057 = _A057; } // AZBEANB2.2260
    /** whether A057 changed since read from db */ // AZBEANB2.3060
    public boolean quickbooksCustomerClassChanged() { // AZBEANB2.3075
    	if ( SA057 == null ) return A057 != null; // AZBEANB2.3090
    	else return ! SA057.equals( A057 ); } // AZBEANB2.3105
    /** sql column name of A058 */ // AZBEANB2.3010
    public static final String snBlanketPo = "blanketPo"; // AZBEANB2.3025
    /** A058 */ // AZBEANB2.2020
    public String getBlanketPo() { // AZBEANB2.2050
    	return A058; } // AZBEANB2.2080
    public void setBlanketPo( String _A058 ) { // AZBEANB2.2110
    	A058 = _A058; } // AZBEANB2.2260
    /** whether A058 changed since read from db */ // AZBEANB2.3060
    public boolean blanketPoChanged() { // AZBEANB2.3075
    	if ( SA058 == null ) return A058 != null; // AZBEANB2.3090
    	else return ! SA058.equals( A058 ); } // AZBEANB2.3105
    /** sql column name of A059 */ // AZBEANB2.3010
    public static final String snFederalTaxId = "federalTaxId"; // AZBEANB2.3025
    /** A059 */ // AZBEANB2.2020
    public String getFederalTaxId() { // AZBEANB2.2050
    	return A059; } // AZBEANB2.2080
    public void setFederalTaxId( String _A059 ) { // AZBEANB2.2110
    	A059 = _A059; } // AZBEANB2.2260
    /** whether A059 changed since read from db */ // AZBEANB2.3060
    public boolean federalTaxIdChanged() { // AZBEANB2.3075
    	if ( SA059 == null ) return A059 != null; // AZBEANB2.3090
    	else return ! SA059.equals( A059 ); } // AZBEANB2.3105
    /** sql column name of A060 */ // AZBEANB2.3010
    public static final String snPriceListId = "priceListId"; // AZBEANB2.3025
    /** A060 */ // AZBEANB2.2020
    public String getPriceListId() { // AZBEANB2.2050
    	return A060; } // AZBEANB2.2080
    public void setPriceListId( String _A060 ) { // AZBEANB2.2110
    	A060 = _A060; } // AZBEANB2.2260
    /** whether A060 changed since read from db */ // AZBEANB2.3060
    public boolean priceListIdChanged() { // AZBEANB2.3075
    	if ( SA060 == null ) return A060 != null; // AZBEANB2.3090
    	else return ! SA060.equals( A060 ); } // AZBEANB2.3105
    /** sql column name of A061 */ // AZBEANB2.3010
    public static final String snSalesTerritoryId = "salesTerritoryId"; // AZBEANB2.3025
    /** A061 */ // AZBEANB2.2020
    public String getSalesTerritoryId() { // AZBEANB2.2050
    	return A061; } // AZBEANB2.2080
    public void setSalesTerritoryId( String _A061 ) { // AZBEANB2.2110
    	A061 = _A061; } // AZBEANB2.2260
    /** whether A061 changed since read from db */ // AZBEANB2.3060
    public boolean salesTerritoryIdChanged() { // AZBEANB2.3075
    	if ( SA061 == null ) return A061 != null; // AZBEANB2.3090
    	else return ! SA061.equals( A061 ); } // AZBEANB2.3105
    /** sql column name of A062 */ // AZBEANB2.3010
    public static final String snSalesTax = "salesTax"; // AZBEANB2.3025
    /** A062 */ // AZBEANB2.2020
    public String getSalesTax() { // AZBEANB2.2050
    	return A062; } // AZBEANB2.2080
    public void setSalesTax( String _A062 ) { // AZBEANB2.2110
    	A062 = _A062; } // AZBEANB2.2260
    /** whether A062 changed since read from db */ // AZBEANB2.3060
    public boolean salesTaxChanged() { // AZBEANB2.3075
    	if ( SA062 == null ) return A062 != null; // AZBEANB2.3090
    	else return ! SA062.equals( A062 ); } // AZBEANB2.3105
    /** sql column name of A063 */ // AZBEANB2.3010
    public static final String snTaxExemptId = "taxExemptId"; // AZBEANB2.3025
    /** A063 */ // AZBEANB2.2020
    public String getTaxExemptId() { // AZBEANB2.2050
    	return A063; } // AZBEANB2.2080
    public void setTaxExemptId( String _A063 ) { // AZBEANB2.2110
    	A063 = _A063; } // AZBEANB2.2260
    /** whether A063 changed since read from db */ // AZBEANB2.3060
    public boolean taxExemptIdChanged() { // AZBEANB2.3075
    	if ( SA063 == null ) return A063 != null; // AZBEANB2.3090
    	else return ! SA063.equals( A063 ); } // AZBEANB2.3105
    /** sql column name of A064 */ // AZBEANB2.3010
    public static final String snCertificationChargeCode = "certificationChargeCode"; // AZBEANB2.3025
    /** A064 */ // AZBEANB2.2020
    public String getCertificationChargeCode() { // AZBEANB2.2050
    	return A064; } // AZBEANB2.2080
    public void setCertificationChargeCode( String _A064 ) { // AZBEANB2.2110
    	A064 = _A064; } // AZBEANB2.2260
    /** whether A064 changed since read from db */ // AZBEANB2.3060
    public boolean certificationChargeCodeChanged() { // AZBEANB2.3075
    	if ( SA064 == null ) return A064 != null; // AZBEANB2.3090
    	else return ! SA064.equals( A064 ); } // AZBEANB2.3105
    /** sql column name of A065 */ // AZBEANB2.3010
    public static final String snPackChargeCode = "packChargeCode"; // AZBEANB2.3025
    /** A065 */ // AZBEANB2.2020
    public String getPackChargeCode() { // AZBEANB2.2050
    	return A065; } // AZBEANB2.2080
    public void setPackChargeCode( String _A065 ) { // AZBEANB2.2110
    	A065 = _A065; } // AZBEANB2.2260
    /** whether A065 changed since read from db */ // AZBEANB2.3060
    public boolean packChargeCodeChanged() { // AZBEANB2.3075
    	if ( SA065 == null ) return A065 != null; // AZBEANB2.3090
    	else return ! SA065.equals( A065 ); } // AZBEANB2.3105
    /** sql column name of A066 */ // AZBEANB2.3010
    public static final String snUnpackChargeCode = "unpackChargeCode"; // AZBEANB2.3025
    /** A066 */ // AZBEANB2.2020
    public String getUnpackChargeCode() { // AZBEANB2.2050
    	return A066; } // AZBEANB2.2080
    public void setUnpackChargeCode( String _A066 ) { // AZBEANB2.2110
    	A066 = _A066; } // AZBEANB2.2260
    /** whether A066 changed since read from db */ // AZBEANB2.3060
    public boolean unpackChargeCodeChanged() { // AZBEANB2.3075
    	if ( SA066 == null ) return A066 != null; // AZBEANB2.3090
    	else return ! SA066.equals( A066 ); } // AZBEANB2.3105
    /** sql column name of A067 */ // AZBEANB2.3010
    public static final String snWastetreatmentChargeCode = "wastetreatmentChargeCode"; // AZBEANB2.3025
    /** A067 */ // AZBEANB2.2020
    public String getWastetreatmentChargeCode() { // AZBEANB2.2050
    	return A067; } // AZBEANB2.2080
    public void setWastetreatmentChargeCode( String _A067 ) { // AZBEANB2.2110
    	A067 = _A067; } // AZBEANB2.2260
    /** whether A067 changed since read from db */ // AZBEANB2.3060
    public boolean wastetreatmentChargeCodeChanged() { // AZBEANB2.3075
    	if ( SA067 == null ) return A067 != null; // AZBEANB2.3090
    	else return ! SA067.equals( A067 ); } // AZBEANB2.3105
    /** sql column name of A068 */ // AZBEANB2.3010
    public static final String snEnergychargecode = "energychargecode"; // AZBEANB2.3025
    /** A068 */ // AZBEANB2.2020
    public String getEnergychargecode() { // AZBEANB2.2050
    	return A068; } // AZBEANB2.2080
    public void setEnergychargecode( String _A068 ) { // AZBEANB2.2110
    	A068 = _A068; } // AZBEANB2.2260
    /** whether A068 changed since read from db */ // AZBEANB2.3060
    public boolean energychargecodeChanged() { // AZBEANB2.3075
    	if ( SA068 == null ) return A068 != null; // AZBEANB2.3090
    	else return ! SA068.equals( A068 ); } // AZBEANB2.3105
    /** sql column name of A069 */ // AZBEANB2.3010
    public static final String snChargeCode1 = "chargeCode1"; // AZBEANB2.3025
    /** A069 */ // AZBEANB2.2020
    public String getChargeCode1() { // AZBEANB2.2050
    	return A069; } // AZBEANB2.2080
    public void setChargeCode1( String _A069 ) { // AZBEANB2.2110
    	A069 = _A069; } // AZBEANB2.2260
    /** whether A069 changed since read from db */ // AZBEANB2.3060
    public boolean chargeCode1Changed() { // AZBEANB2.3075
    	if ( SA069 == null ) return A069 != null; // AZBEANB2.3090
    	else return ! SA069.equals( A069 ); } // AZBEANB2.3105
    /** sql column name of A070 */ // AZBEANB2.3010
    public static final String snChargeCode2 = "chargeCode2"; // AZBEANB2.3025
    /** A070 */ // AZBEANB2.2020
    public String getChargeCode2() { // AZBEANB2.2050
    	return A070; } // AZBEANB2.2080
    public void setChargeCode2( String _A070 ) { // AZBEANB2.2110
    	A070 = _A070; } // AZBEANB2.2260
    /** whether A070 changed since read from db */ // AZBEANB2.3060
    public boolean chargeCode2Changed() { // AZBEANB2.3075
    	if ( SA070 == null ) return A070 != null; // AZBEANB2.3090
    	else return ! SA070.equals( A070 ); } // AZBEANB2.3105
    /** sql column name of A071 */ // AZBEANB2.3010
    public static final String snProductCodeId = "productCodeId"; // AZBEANB2.3025
    /** A071 */ // AZBEANB2.2020
    public String getProductCodeId() { // AZBEANB2.2050
    	return A071; } // AZBEANB2.2080
    public void setProductCodeId( String _A071 ) { // AZBEANB2.2110
    	A071 = _A071; } // AZBEANB2.2260
    /** whether A071 changed since read from db */ // AZBEANB2.3060
    public boolean productCodeIdChanged() { // AZBEANB2.3075
    	if ( SA071 == null ) return A071 != null; // AZBEANB2.3090
    	else return ! SA071.equals( A071 ); } // AZBEANB2.3105
    /** sql column name of A072 */ // AZBEANB2.3010
    public static final String snNadcapcertCode = "nadcapcertCode"; // AZBEANB2.3025
    /** A072 */ // AZBEANB2.2020
    public String getNadcapcertCode() { // AZBEANB2.2050
    	return A072; } // AZBEANB2.2080
    public void setNadcapcertCode( String _A072 ) { // AZBEANB2.2110
    	A072 = _A072; } // AZBEANB2.2260
    /** whether A072 changed since read from db */ // AZBEANB2.3060
    public boolean nadcapcertCodeChanged() { // AZBEANB2.3075
    	if ( SA072 == null ) return A072 != null; // AZBEANB2.3090
    	else return ! SA072.equals( A072 ); } // AZBEANB2.3105
    /** sql column name of A073 */ // AZBEANB2.3010
    public static final String snTaxResalesNumber = "taxResalesNumber"; // AZBEANB2.3025
    /** A073 */ // AZBEANB2.2020
    public String getTaxResalesNumber() { // AZBEANB2.2050
    	return A073; } // AZBEANB2.2080
    public void setTaxResalesNumber( String _A073 ) { // AZBEANB2.2110
    	A073 = _A073; } // AZBEANB2.2260
    /** whether A073 changed since read from db */ // AZBEANB2.3060
    public boolean taxResalesNumberChanged() { // AZBEANB2.3075
    	if ( SA073 == null ) return A073 != null; // AZBEANB2.3090
    	else return ! SA073.equals( A073 ); } // AZBEANB2.3105
    /** sql column name of A074 */ // AZBEANB2.3010
    public static final String snSalutationId = "salutationId"; // AZBEANB2.3025
    /** A074 */ // AZBEANB2.2020
    public String getSalutationId() { // AZBEANB2.2050
    	return A074; } // AZBEANB2.2080
    public void setSalutationId( String _A074 ) { // AZBEANB2.2110
    	A074 = _A074; } // AZBEANB2.2260
    /** whether A074 changed since read from db */ // AZBEANB2.3060
    public boolean salutationIdChanged() { // AZBEANB2.3075
    	if ( SA074 == null ) return A074 != null; // AZBEANB2.3090
    	else return ! SA074.equals( A074 ); } // AZBEANB2.3105
    /** sql column name of A075 */ // AZBEANB2.3010
    public static final String snFirstName = "firstName"; // AZBEANB2.3025
    /** A075 */ // AZBEANB2.2020
    public String getFirstName() { // AZBEANB2.2050
    	return A075; } // AZBEANB2.2080
    public void setFirstName( String _A075 ) { // AZBEANB2.2110
    	A075 = _A075; } // AZBEANB2.2260
    /** whether A075 changed since read from db */ // AZBEANB2.3060
    public boolean firstNameChanged() { // AZBEANB2.3075
    	if ( SA075 == null ) return A075 != null; // AZBEANB2.3090
    	else return ! SA075.equals( A075 ); } // AZBEANB2.3105
    /** sql column name of A076 */ // AZBEANB2.3010
    public static final String snMiddleInitial = "middleInitial"; // AZBEANB2.3025
    /** A076 */ // AZBEANB2.2020
    public String getMiddleInitial() { // AZBEANB2.2050
    	return A076; } // AZBEANB2.2080
    public void setMiddleInitial( String _A076 ) { // AZBEANB2.2110
    	A076 = _A076; } // AZBEANB2.2260
    /** whether A076 changed since read from db */ // AZBEANB2.3060
    public boolean middleInitialChanged() { // AZBEANB2.3075
    	if ( SA076 == null ) return A076 != null; // AZBEANB2.3090
    	else return ! SA076.equals( A076 ); } // AZBEANB2.3105
    /** sql column name of A077 */ // AZBEANB2.3010
    public static final String snLastName = "lastName"; // AZBEANB2.3025
    /** A077 */ // AZBEANB2.2020
    public String getLastName() { // AZBEANB2.2050
    	return A077; } // AZBEANB2.2080
    public void setLastName( String _A077 ) { // AZBEANB2.2110
    	A077 = _A077; } // AZBEANB2.2260
    /** whether A077 changed since read from db */ // AZBEANB2.3060
    public boolean lastNameChanged() { // AZBEANB2.3075
    	if ( SA077 == null ) return A077 != null; // AZBEANB2.3090
    	else return ! SA077.equals( A077 ); } // AZBEANB2.3105
    /** sql column name of A079 */ // AZBEANB2.3010
    public static final String snBilltoBillingNotes = "billtoBillingNotes"; // AZBEANB2.3025
    /** A079 */ // AZBEANB2.2020
    public String getBilltoBillingNotes() { // AZBEANB2.2050
    	return A079; } // AZBEANB2.2080
    public void setBilltoBillingNotes( String _A079 ) { // AZBEANB2.2110
    	A079 = _A079; } // AZBEANB2.2260
    /** whether A079 changed since read from db */ // AZBEANB2.3060
    public boolean billtoBillingNotesChanged() { // AZBEANB2.3075
    	if ( SA079 == null ) return A079 != null; // AZBEANB2.3090
    	else return ! SA079.equals( A079 ); } // AZBEANB2.3105
    /** sql column name of A080 */ // AZBEANB2.3010
    public static final String snPriceChangedBy = "priceChangedBy"; // AZBEANB2.3025
    /** A080 */ // AZBEANB2.2020
    public String getPriceChangedBy() { // AZBEANB2.2050
    	return A080; } // AZBEANB2.2080
    public void setPriceChangedBy( String _A080 ) { // AZBEANB2.2110
    	A080 = _A080; } // AZBEANB2.2260
    /** whether A080 changed since read from db */ // AZBEANB2.3060
    public boolean priceChangedByChanged() { // AZBEANB2.3075
    	if ( SA080 == null ) return A080 != null; // AZBEANB2.3090
    	else return ! SA080.equals( A080 ); } // AZBEANB2.3105
    /** sql column name of A081 */ // AZBEANB2.3010
    public static final String snQbSalutation = "qbSalutation"; // AZBEANB2.3025
    /** A081 */ // AZBEANB2.2020
    public String getQbSalutation() { // AZBEANB2.2050
    	return A081; } // AZBEANB2.2080
    public void setQbSalutation( String _A081 ) { // AZBEANB2.2110
    	A081 = _A081; } // AZBEANB2.2260
    /** whether A081 changed since read from db */ // AZBEANB2.3060
    public boolean qbSalutationChanged() { // AZBEANB2.3075
    	if ( SA081 == null ) return A081 != null; // AZBEANB2.3090
    	else return ! SA081.equals( A081 ); } // AZBEANB2.3105
    /** sql column name of A082 */ // AZBEANB2.3010
    public static final String snQbFirstName = "qbFirstName"; // AZBEANB2.3025
    /** A082 */ // AZBEANB2.2020
    public String getQbFirstName() { // AZBEANB2.2050
    	return A082; } // AZBEANB2.2080
    public void setQbFirstName( String _A082 ) { // AZBEANB2.2110
    	A082 = _A082; } // AZBEANB2.2260
    /** whether A082 changed since read from db */ // AZBEANB2.3060
    public boolean qbFirstNameChanged() { // AZBEANB2.3075
    	if ( SA082 == null ) return A082 != null; // AZBEANB2.3090
    	else return ! SA082.equals( A082 ); } // AZBEANB2.3105
    /** sql column name of A083 */ // AZBEANB2.3010
    public static final String snQbMiddleName = "qbMiddleName"; // AZBEANB2.3025
    /** A083 */ // AZBEANB2.2020
    public String getQbMiddleName() { // AZBEANB2.2050
    	return A083; } // AZBEANB2.2080
    public void setQbMiddleName( String _A083 ) { // AZBEANB2.2110
    	A083 = _A083; } // AZBEANB2.2260
    /** whether A083 changed since read from db */ // AZBEANB2.3060
    public boolean qbMiddleNameChanged() { // AZBEANB2.3075
    	if ( SA083 == null ) return A083 != null; // AZBEANB2.3090
    	else return ! SA083.equals( A083 ); } // AZBEANB2.3105
    /** sql column name of A084 */ // AZBEANB2.3010
    public static final String snQbLastName = "qbLastName"; // AZBEANB2.3025
    /** A084 */ // AZBEANB2.2020
    public String getQbLastName() { // AZBEANB2.2050
    	return A084; } // AZBEANB2.2080
    public void setQbLastName( String _A084 ) { // AZBEANB2.2110
    	A084 = _A084; } // AZBEANB2.2260
    /** whether A084 changed since read from db */ // AZBEANB2.3060
    public boolean qbLastNameChanged() { // AZBEANB2.3075
    	if ( SA084 == null ) return A084 != null; // AZBEANB2.3090
    	else return ! SA084.equals( A084 ); } // AZBEANB2.3105
    /** sql column name of A085 */ // AZBEANB2.3010
    public static final String snQbCellPhone = "qbCellPhone"; // AZBEANB2.3025
    /** A085 */ // AZBEANB2.2020
    public String getQbCellPhone() { // AZBEANB2.2050
    	return A085; } // AZBEANB2.2080
    public void setQbCellPhone( String _A085 ) { // AZBEANB2.2110
    	A085 = _A085; } // AZBEANB2.2260
    /** whether A085 changed since read from db */ // AZBEANB2.3060
    public boolean qbCellPhoneChanged() { // AZBEANB2.3075
    	if ( SA085 == null ) return A085 != null; // AZBEANB2.3090
    	else return ! SA085.equals( A085 ); } // AZBEANB2.3105
    /** sql column name of A086 */ // AZBEANB2.3010
    public static final String snQbEmail = "qbEmail"; // AZBEANB2.3025
    /** A086 */ // AZBEANB2.2020
    public String getQbEmail() { // AZBEANB2.2050
    	return A086; } // AZBEANB2.2080
    public void setQbEmail( String _A086 ) { // AZBEANB2.2110
    	A086 = _A086; } // AZBEANB2.2260
    /** whether A086 changed since read from db */ // AZBEANB2.3060
    public boolean qbEmailChanged() { // AZBEANB2.3075
    	if ( SA086 == null ) return A086 != null; // AZBEANB2.3090
    	else return ! SA086.equals( A086 ); } // AZBEANB2.3105
    /** sql column name of A087 */ // AZBEANB2.3010
    public static final String snQbClass = "qbClass"; // AZBEANB2.3025
    /** A087 */ // AZBEANB2.2020
    public String getQbClass() { // AZBEANB2.2050
    	return A087; } // AZBEANB2.2080
    public void setQbClass( String _A087 ) { // AZBEANB2.2110
    	A087 = _A087; } // AZBEANB2.2260
    /** whether A087 changed since read from db */ // AZBEANB2.3060
    public boolean qbClassChanged() { // AZBEANB2.3075
    	if ( SA087 == null ) return A087 != null; // AZBEANB2.3090
    	else return ! SA087.equals( A087 ); } // AZBEANB2.3105
    /** sql column name of A088 */ // AZBEANB2.3010
    public static final String snQbCustomerTitle = "qbCustomerTitle"; // AZBEANB2.3025
    /** A088 */ // AZBEANB2.2020
    public String getQbCustomerTitle() { // AZBEANB2.2050
    	return A088; } // AZBEANB2.2080
    public void setQbCustomerTitle( String _A088 ) { // AZBEANB2.2110
    	A088 = _A088; } // AZBEANB2.2260
    /** whether A088 changed since read from db */ // AZBEANB2.3060
    public boolean qbCustomerTitleChanged() { // AZBEANB2.3075
    	if ( SA088 == null ) return A088 != null; // AZBEANB2.3090
    	else return ! SA088.equals( A088 ); } // AZBEANB2.3105
    /** sql column name of A090 */ // AZBEANB2.3010
    public static final String snCreditStatus = "creditStatus"; // AZBEANB2.3025
    /** A090 */ // AZBEANB2.2020
    public String getCreditStatus() { // AZBEANB2.2050
    	return A090; } // AZBEANB2.2080
    public void setCreditStatus( String _A090 ) { // AZBEANB2.2110
    	A090 = _A090; } // AZBEANB2.2260
    /** whether A090 changed since read from db */ // AZBEANB2.3060
    public boolean creditStatusChanged() { // AZBEANB2.3075
    	if ( SA090 == null ) return A090 != null; // AZBEANB2.3090
    	else return ! SA090.equals( A090 ); } // AZBEANB2.3105
    /** sql column name of A099 */ // AZBEANB2.3010
    public static final String snSiteId = "siteId"; // AZBEANB2.3025
    /** A099 */ // AZBEANB2.2020
    public String getSiteId() { // AZBEANB2.2050
    	return A099; } // AZBEANB2.2080
    public void setSiteId( String _A099 ) { // AZBEANB2.2110
    	A099 = _A099; } // AZBEANB2.2260
    /** whether A099 changed since read from db */ // AZBEANB2.3060
    public boolean siteIdChanged() { // AZBEANB2.3075
    	if ( SA099 == null ) return A099 != null; // AZBEANB2.3090
    	else return ! SA099.equals( A099 ); } // AZBEANB2.3105
    /** sql column name of A101 */ // AZBEANB2.3010
    public static final String snRevisedBy = "revisedBy"; // AZBEANB2.3025
    /** A101 */ // AZBEANB2.2020
    public String getRevisedBy() { // AZBEANB2.2050
    	return A101; } // AZBEANB2.2080
    public void setRevisedBy( String _A101 ) { // AZBEANB2.2110
    	A101 = _A101; } // AZBEANB2.2260
    /** whether A101 changed since read from db */ // AZBEANB2.3060
    public boolean revisedByChanged() { // AZBEANB2.3075
    	if ( SA101 == null ) return A101 != null; // AZBEANB2.3090
    	else return ! SA101.equals( A101 ); } // AZBEANB2.3105
    /** sql column name of C000 */ // AZBEANB2.3010
    public static final String snCustomerId = "customerId"; // AZBEANB2.3025
    /** C000 */ // AZBEANB2.2020
    public String getCustomerId() { // AZBEANB2.2050
    	return C000; } // AZBEANB2.2080
    public void setCustomerId( String _C000 ) { // AZBEANB2.2110
    	C000 = _C000; } // AZBEANB2.2260
    /** whether C000 changed since read from db */ // AZBEANB2.3060
    public boolean customerIdChanged() { // AZBEANB2.3075
    	if ( SC000 == null ) return C000 != null; // AZBEANB2.3090
    	else return ! SC000.equals( C000 ); } // AZBEANB2.3105
    /** sql column name of C001 */ // AZBEANB2.3010
    public static final String snCustomerBilltoId = "customerBilltoId"; // AZBEANB2.3025
    /** C001 */ // AZBEANB2.2020
    public String getCustomerBilltoId() { // AZBEANB2.2050
    	return C001; } // AZBEANB2.2080
    public void setCustomerBilltoId( String _C001 ) { // AZBEANB2.2110
    	C001 = _C001; } // AZBEANB2.2260
    /** whether C001 changed since read from db */ // AZBEANB2.3060
    public boolean customerBilltoIdChanged() { // AZBEANB2.3075
    	if ( SC001 == null ) return C001 != null; // AZBEANB2.3090
    	else return ! SC001.equals( C001 ); } // AZBEANB2.3105
    /** sql column name of N000 */ // AZBEANB2.3010
    public static final String snCustomerSince = "customerSince"; // AZBEANB2.3025
    /** N000 */ // AZBEANB2.2020
    public java.sql.Date getCustomerSince() { // AZBEANB2.2050
    	return N000; } // AZBEANB2.2080
    public void setCustomerSince( java.sql.Date _N000 ) { // AZBEANB2.2110
    	N000 = _N000; } // AZBEANB2.2260
    /** whether N000 changed since read from db */ // AZBEANB2.3060
    public boolean customerSinceChanged() { // AZBEANB2.3075
    	if ( SN000 == null ) return N000 != null; // AZBEANB2.3090
    	else return ! SN000.equals( N000 ); } // AZBEANB2.3105
    /** sql column name of N001 */ // AZBEANB2.3010
    public static final String snFirstOrderDate = "firstOrderDate"; // AZBEANB2.3025
    /** N001 */ // AZBEANB2.2020
    public java.sql.Date getFirstOrderDate() { // AZBEANB2.2050
    	return N001; } // AZBEANB2.2080
    public void setFirstOrderDate( java.sql.Date _N001 ) { // AZBEANB2.2110
    	N001 = _N001; } // AZBEANB2.2260
    /** whether N001 changed since read from db */ // AZBEANB2.3060
    public boolean firstOrderDateChanged() { // AZBEANB2.3075
    	if ( SN001 == null ) return N001 != null; // AZBEANB2.3090
    	else return ! SN001.equals( N001 ); } // AZBEANB2.3105
    /** sql column name of N002 */ // AZBEANB2.3010
    public static final String snFirstPaymentDate = "firstPaymentDate"; // AZBEANB2.3025
    /** N002 */ // AZBEANB2.2020
    public java.sql.Date getFirstPaymentDate() { // AZBEANB2.2050
    	return N002; } // AZBEANB2.2080
    public void setFirstPaymentDate( java.sql.Date _N002 ) { // AZBEANB2.2110
    	N002 = _N002; } // AZBEANB2.2260
    /** whether N002 changed since read from db */ // AZBEANB2.3060
    public boolean firstPaymentDateChanged() { // AZBEANB2.3075
    	if ( SN002 == null ) return N002 != null; // AZBEANB2.3090
    	else return ! SN002.equals( N002 ); } // AZBEANB2.3105
    /** sql column name of N003 */ // AZBEANB2.3010
    public static final String snFirstContactDate = "firstContactDate"; // AZBEANB2.3025
    /** N003 */ // AZBEANB2.2020
    public java.sql.Date getFirstContactDate() { // AZBEANB2.2050
    	return N003; } // AZBEANB2.2080
    public void setFirstContactDate( java.sql.Date _N003 ) { // AZBEANB2.2110
    	N003 = _N003; } // AZBEANB2.2260
    /** whether N003 changed since read from db */ // AZBEANB2.3060
    public boolean firstContactDateChanged() { // AZBEANB2.3075
    	if ( SN003 == null ) return N003 != null; // AZBEANB2.3090
    	else return ! SN003.equals( N003 ); } // AZBEANB2.3105
    /** sql column name of N004 */ // AZBEANB2.3010
    public static final String snFirstStatementDate = "firstStatementDate"; // AZBEANB2.3025
    /** N004 */ // AZBEANB2.2020
    public java.sql.Date getFirstStatementDate() { // AZBEANB2.2050
    	return N004; } // AZBEANB2.2080
    public void setFirstStatementDate( java.sql.Date _N004 ) { // AZBEANB2.2110
    	N004 = _N004; } // AZBEANB2.2260
    /** whether N004 changed since read from db */ // AZBEANB2.3060
    public boolean firstStatementDateChanged() { // AZBEANB2.3075
    	if ( SN004 == null ) return N004 != null; // AZBEANB2.3090
    	else return ! SN004.equals( N004 ); } // AZBEANB2.3105
    /** sql column name of N005 */ // AZBEANB2.3010
    public static final String snHistoryStartDate = "historyStartDate"; // AZBEANB2.3025
    /** N005 */ // AZBEANB2.2020
    public java.sql.Date getHistoryStartDate() { // AZBEANB2.2050
    	return N005; } // AZBEANB2.2080
    public void setHistoryStartDate( java.sql.Date _N005 ) { // AZBEANB2.2110
    	N005 = _N005; } // AZBEANB2.2260
    /** whether N005 changed since read from db */ // AZBEANB2.3060
    public boolean historyStartDateChanged() { // AZBEANB2.3075
    	if ( SN005 == null ) return N005 != null; // AZBEANB2.3090
    	else return ! SN005.equals( N005 ); } // AZBEANB2.3105
    /** sql column name of N006 */ // AZBEANB2.3010
    public static final String snLastOrderDate = "lastOrderDate"; // AZBEANB2.3025
    /** N006 */ // AZBEANB2.2020
    public java.sql.Date getLastOrderDate() { // AZBEANB2.2050
    	return N006; } // AZBEANB2.2080
    public void setLastOrderDate( java.sql.Date _N006 ) { // AZBEANB2.2110
    	N006 = _N006; } // AZBEANB2.2260
    /** whether N006 changed since read from db */ // AZBEANB2.3060
    public boolean lastOrderDateChanged() { // AZBEANB2.3075
    	if ( SN006 == null ) return N006 != null; // AZBEANB2.3090
    	else return ! SN006.equals( N006 ); } // AZBEANB2.3105
    /** sql column name of N007 */ // AZBEANB2.3010
    public static final String snLastPaymentDate = "lastPaymentDate"; // AZBEANB2.3025
    /** N007 */ // AZBEANB2.2020
    public java.sql.Date getLastPaymentDate() { // AZBEANB2.2050
    	return N007; } // AZBEANB2.2080
    public void setLastPaymentDate( java.sql.Date _N007 ) { // AZBEANB2.2110
    	N007 = _N007; } // AZBEANB2.2260
    /** whether N007 changed since read from db */ // AZBEANB2.3060
    public boolean lastPaymentDateChanged() { // AZBEANB2.3075
    	if ( SN007 == null ) return N007 != null; // AZBEANB2.3090
    	else return ! SN007.equals( N007 ); } // AZBEANB2.3105
    /** sql column name of N008 */ // AZBEANB2.3010
    public static final String snLastContactDate = "lastContactDate"; // AZBEANB2.3025
    /** N008 */ // AZBEANB2.2020
    public java.sql.Date getLastContactDate() { // AZBEANB2.2050
    	return N008; } // AZBEANB2.2080
    public void setLastContactDate( java.sql.Date _N008 ) { // AZBEANB2.2110
    	N008 = _N008; } // AZBEANB2.2260
    /** whether N008 changed since read from db */ // AZBEANB2.3060
    public boolean lastContactDateChanged() { // AZBEANB2.3075
    	if ( SN008 == null ) return N008 != null; // AZBEANB2.3090
    	else return ! SN008.equals( N008 ); } // AZBEANB2.3105
    /** sql column name of N009 */ // AZBEANB2.3010
    public static final String snLastStatementDate = "lastStatementDate"; // AZBEANB2.3025
    /** N009 */ // AZBEANB2.2020
    public java.sql.Date getLastStatementDate() { // AZBEANB2.2050
    	return N009; } // AZBEANB2.2080
    public void setLastStatementDate( java.sql.Date _N009 ) { // AZBEANB2.2110
    	N009 = _N009; } // AZBEANB2.2260
    /** whether N009 changed since read from db */ // AZBEANB2.3060
    public boolean lastStatementDateChanged() { // AZBEANB2.3075
    	if ( SN009 == null ) return N009 != null; // AZBEANB2.3090
    	else return ! SN009.equals( N009 ); } // AZBEANB2.3105
    /** sql column name of N010 */ // AZBEANB2.3010
    public static final String snFirstInvoiceDate = "firstInvoiceDate"; // AZBEANB2.3025
    /** N010 */ // AZBEANB2.2020
    public java.sql.Date getFirstInvoiceDate() { // AZBEANB2.2050
    	return N010; } // AZBEANB2.2080
    public void setFirstInvoiceDate( java.sql.Date _N010 ) { // AZBEANB2.2110
    	N010 = _N010; } // AZBEANB2.2260
    /** whether N010 changed since read from db */ // AZBEANB2.3060
    public boolean firstInvoiceDateChanged() { // AZBEANB2.3075
    	if ( SN010 == null ) return N010 != null; // AZBEANB2.3090
    	else return ! SN010.equals( N010 ); } // AZBEANB2.3105
    /** sql column name of N011 */ // AZBEANB2.3010
    public static final String snLastInvoiceDate = "lastInvoiceDate"; // AZBEANB2.3025
    /** N011 */ // AZBEANB2.2020
    public java.sql.Date getLastInvoiceDate() { // AZBEANB2.2050
    	return N011; } // AZBEANB2.2080
    public void setLastInvoiceDate( java.sql.Date _N011 ) { // AZBEANB2.2110
    	N011 = _N011; } // AZBEANB2.2260
    /** whether N011 changed since read from db */ // AZBEANB2.3060
    public boolean lastInvoiceDateChanged() { // AZBEANB2.3075
    	if ( SN011 == null ) return N011 != null; // AZBEANB2.3090
    	else return ! SN011.equals( N011 ); } // AZBEANB2.3105
    /** sql column name of N012 */ // AZBEANB2.3010
    public static final String snArTicklerDate = "arTicklerDate"; // AZBEANB2.3025
    /** N012 */ // AZBEANB2.2020
    public java.sql.Date getArTicklerDate() { // AZBEANB2.2050
    	return N012; } // AZBEANB2.2080
    public void setArTicklerDate( java.sql.Date _N012 ) { // AZBEANB2.2110
    	N012 = _N012; } // AZBEANB2.2260
    /** whether N012 changed since read from db */ // AZBEANB2.3060
    public boolean arTicklerDateChanged() { // AZBEANB2.3075
    	if ( SN012 == null ) return N012 != null; // AZBEANB2.3090
    	else return ! SN012.equals( N012 ); } // AZBEANB2.3105
    /** sql column name of N013 */ // AZBEANB2.3010
    public static final String snAgingDate = "agingDate"; // AZBEANB2.3025
    /** N013 */ // AZBEANB2.2020
    public java.sql.Date getAgingDate() { // AZBEANB2.2050
    	return N013; } // AZBEANB2.2080
    public void setAgingDate( java.sql.Date _N013 ) { // AZBEANB2.2110
    	N013 = _N013; } // AZBEANB2.2260
    /** whether N013 changed since read from db */ // AZBEANB2.3060
    public boolean agingDateChanged() { // AZBEANB2.3075
    	if ( SN013 == null ) return N013 != null; // AZBEANB2.3090
    	else return ! SN013.equals( N013 ); } // AZBEANB2.3105
    /** sql column name of N014 */ // AZBEANB2.3010
    public static final String snPaymentPromiseDate = "paymentPromiseDate"; // AZBEANB2.3025
    /** N014 */ // AZBEANB2.2020
    public java.sql.Date getPaymentPromiseDate() { // AZBEANB2.2050
    	return N014; } // AZBEANB2.2080
    public void setPaymentPromiseDate( java.sql.Date _N014 ) { // AZBEANB2.2110
    	N014 = _N014; } // AZBEANB2.2260
    /** whether N014 changed since read from db */ // AZBEANB2.3060
    public boolean paymentPromiseDateChanged() { // AZBEANB2.3075
    	if ( SN014 == null ) return N014 != null; // AZBEANB2.3090
    	else return ! SN014.equals( N014 ); } // AZBEANB2.3105
    /** sql column name of N015 */ // AZBEANB2.3010
    public static final String snIsTaxable = "isTaxable"; // AZBEANB2.3025
    /** N015 */ // AZBEANB2.2020
    public Boolean getIsTaxable() { // AZBEANB2.2050
    	return N015; } // AZBEANB2.2080
    public void setIsTaxable( Boolean _N015 ) { // AZBEANB2.2110
    	N015 = _N015; } // AZBEANB2.2260
    /** whether N015 changed since read from db */ // AZBEANB2.3060
    public boolean isTaxableChanged() { // AZBEANB2.3075
    	if ( SN015 == null ) return N015 != null; // AZBEANB2.3090
    	else return ! SN015.equals( N015 ); } // AZBEANB2.3105
    /** sql column name of N016 */ // AZBEANB2.3010
    public static final String snIsFinanceCharge = "isFinanceCharge"; // AZBEANB2.3025
    /** N016 */ // AZBEANB2.2020
    public Boolean getIsFinanceCharge() { // AZBEANB2.2050
    	return N016; } // AZBEANB2.2080
    public void setIsFinanceCharge( Boolean _N016 ) { // AZBEANB2.2110
    	N016 = _N016; } // AZBEANB2.2260
    /** whether N016 changed since read from db */ // AZBEANB2.3060
    public boolean isFinanceChargeChanged() { // AZBEANB2.3075
    	if ( SN016 == null ) return N016 != null; // AZBEANB2.3090
    	else return ! SN016.equals( N016 ); } // AZBEANB2.3105
    /** sql column name of N017 */ // AZBEANB2.3010
    public static final String snIsBillable = "isBillable"; // AZBEANB2.3025
    /** N017 */ // AZBEANB2.2020
    public Boolean getIsBillable() { // AZBEANB2.2050
    	return N017; } // AZBEANB2.2080
    public void setIsBillable( Boolean _N017 ) { // AZBEANB2.2110
    	N017 = _N017; } // AZBEANB2.2260
    /** whether N017 changed since read from db */ // AZBEANB2.3060
    public boolean isBillableChanged() { // AZBEANB2.3075
    	if ( SN017 == null ) return N017 != null; // AZBEANB2.3090
    	else return ! SN017.equals( N017 ); } // AZBEANB2.3105
    /** sql column name of N018 */ // AZBEANB2.3010
    public static final String snPaymentPromiseAmount = "paymentPromiseAmount"; // AZBEANB2.3025
    /** N018 */ // AZBEANB2.2020
    public Double getPaymentPromiseAmount() { // AZBEANB2.2050
    	return N018; } // AZBEANB2.2080
    public void setPaymentPromiseAmount( Double _N018 ) { // AZBEANB2.2110
    	N018 = _N018; } // AZBEANB2.2260
    /** whether N018 changed since read from db */ // AZBEANB2.3060
    public boolean paymentPromiseAmountChanged() { // AZBEANB2.3075
    	if ( SN018 == null ) return N018 != null; // AZBEANB2.3090
    	else return ! SN018.equals( N018 ); } // AZBEANB2.3105
    /** sql column name of N019 */ // AZBEANB2.3010
    public static final String snFinanceChargeDaysLimit = "financeChargeDaysLimit"; // AZBEANB2.3025
    /** N019 */ // AZBEANB2.2020
    public Integer getFinanceChargeDaysLimit() { // AZBEANB2.2050
    	return N019; } // AZBEANB2.2080
    public void setFinanceChargeDaysLimit( Integer _N019 ) { // AZBEANB2.2110
    	N019 = _N019; } // AZBEANB2.2260
    /** whether N019 changed since read from db */ // AZBEANB2.3060
    public boolean financeChargeDaysLimitChanged() { // AZBEANB2.3075
    	if ( SN019 == null ) return N019 != null; // AZBEANB2.3090
    	else return ! SN019.equals( N019 ); } // AZBEANB2.3105
    /** sql column name of N020 */ // AZBEANB2.3010
    public static final String snCurrentDue = "currentDue"; // AZBEANB2.3025
    /** N020 */ // AZBEANB2.2020
    public Double getCurrentDue() { // AZBEANB2.2050
    	return N020; } // AZBEANB2.2080
    public void setCurrentDue( Double _N020 ) { // AZBEANB2.2110
    	N020 = _N020; } // AZBEANB2.2260
    /** whether N020 changed since read from db */ // AZBEANB2.3060
    public boolean currentDueChanged() { // AZBEANB2.3075
    	if ( SN020 == null ) return N020 != null; // AZBEANB2.3090
    	else return ! SN020.equals( N020 ); } // AZBEANB2.3105
    /** sql column name of N021 */ // AZBEANB2.3010
    public static final String snBalance3160Days = "balance3160Days"; // AZBEANB2.3025
    /** N021 */ // AZBEANB2.2020
    public Double getBalance3160Days() { // AZBEANB2.2050
    	return N021; } // AZBEANB2.2080
    public void setBalance3160Days( Double _N021 ) { // AZBEANB2.2110
    	N021 = _N021; } // AZBEANB2.2260
    /** whether N021 changed since read from db */ // AZBEANB2.3060
    public boolean balance3160DaysChanged() { // AZBEANB2.3075
    	if ( SN021 == null ) return N021 != null; // AZBEANB2.3090
    	else return ! SN021.equals( N021 ); } // AZBEANB2.3105
    /** sql column name of N022 */ // AZBEANB2.3010
    public static final String snBalance6190Days = "balance6190Days"; // AZBEANB2.3025
    /** N022 */ // AZBEANB2.2020
    public Double getBalance6190Days() { // AZBEANB2.2050
    	return N022; } // AZBEANB2.2080
    public void setBalance6190Days( Double _N022 ) { // AZBEANB2.2110
    	N022 = _N022; } // AZBEANB2.2260
    /** whether N022 changed since read from db */ // AZBEANB2.3060
    public boolean balance6190DaysChanged() { // AZBEANB2.3075
    	if ( SN022 == null ) return N022 != null; // AZBEANB2.3090
    	else return ! SN022.equals( N022 ); } // AZBEANB2.3105
    /** sql column name of N023 */ // AZBEANB2.3010
    public static final String snBalance91120Days = "balance91120Days"; // AZBEANB2.3025
    /** N023 */ // AZBEANB2.2020
    public Double getBalance91120Days() { // AZBEANB2.2050
    	return N023; } // AZBEANB2.2080
    public void setBalance91120Days( Double _N023 ) { // AZBEANB2.2110
    	N023 = _N023; } // AZBEANB2.2260
    /** whether N023 changed since read from db */ // AZBEANB2.3060
    public boolean balance91120DaysChanged() { // AZBEANB2.3075
    	if ( SN023 == null ) return N023 != null; // AZBEANB2.3090
    	else return ! SN023.equals( N023 ); } // AZBEANB2.3105
    /** sql column name of N024 */ // AZBEANB2.3010
    public static final String snBalance121150Days = "balance121150Days"; // AZBEANB2.3025
    /** N024 */ // AZBEANB2.2020
    public Double getBalance121150Days() { // AZBEANB2.2050
    	return N024; } // AZBEANB2.2080
    public void setBalance121150Days( Double _N024 ) { // AZBEANB2.2110
    	N024 = _N024; } // AZBEANB2.2260
    /** whether N024 changed since read from db */ // AZBEANB2.3060
    public boolean balance121150DaysChanged() { // AZBEANB2.3075
    	if ( SN024 == null ) return N024 != null; // AZBEANB2.3090
    	else return ! SN024.equals( N024 ); } // AZBEANB2.3105
    /** sql column name of N025 */ // AZBEANB2.3010
    public static final String snBalance151180Days = "balance151180Days"; // AZBEANB2.3025
    /** N025 */ // AZBEANB2.2020
    public Double getBalance151180Days() { // AZBEANB2.2050
    	return N025; } // AZBEANB2.2080
    public void setBalance151180Days( Double _N025 ) { // AZBEANB2.2110
    	N025 = _N025; } // AZBEANB2.2260
    /** whether N025 changed since read from db */ // AZBEANB2.3060
    public boolean balance151180DaysChanged() { // AZBEANB2.3075
    	if ( SN025 == null ) return N025 != null; // AZBEANB2.3090
    	else return ! SN025.equals( N025 ); } // AZBEANB2.3105
    /** sql column name of N026 */ // AZBEANB2.3010
    public static final String snBalance181210Days = "balance181210Days"; // AZBEANB2.3025
    /** N026 */ // AZBEANB2.2020
    public Double getBalance181210Days() { // AZBEANB2.2050
    	return N026; } // AZBEANB2.2080
    public void setBalance181210Days( Double _N026 ) { // AZBEANB2.2110
    	N026 = _N026; } // AZBEANB2.2260
    /** whether N026 changed since read from db */ // AZBEANB2.3060
    public boolean balance181210DaysChanged() { // AZBEANB2.3075
    	if ( SN026 == null ) return N026 != null; // AZBEANB2.3090
    	else return ! SN026.equals( N026 ); } // AZBEANB2.3105
    /** sql column name of N027 */ // AZBEANB2.3010
    public static final String snBalance211240Days = "balance211240Days"; // AZBEANB2.3025
    /** N027 */ // AZBEANB2.2020
    public Double getBalance211240Days() { // AZBEANB2.2050
    	return N027; } // AZBEANB2.2080
    public void setBalance211240Days( Double _N027 ) { // AZBEANB2.2110
    	N027 = _N027; } // AZBEANB2.2260
    /** whether N027 changed since read from db */ // AZBEANB2.3060
    public boolean balance211240DaysChanged() { // AZBEANB2.3075
    	if ( SN027 == null ) return N027 != null; // AZBEANB2.3090
    	else return ! SN027.equals( N027 ); } // AZBEANB2.3105
    /** sql column name of N028 */ // AZBEANB2.3010
    public static final String snBalance241Days = "balance241Days"; // AZBEANB2.3025
    /** N028 */ // AZBEANB2.2020
    public Double getBalance241Days() { // AZBEANB2.2050
    	return N028; } // AZBEANB2.2080
    public void setBalance241Days( Double _N028 ) { // AZBEANB2.2110
    	N028 = _N028; } // AZBEANB2.2260
    /** whether N028 changed since read from db */ // AZBEANB2.3060
    public boolean balance241DaysChanged() { // AZBEANB2.3075
    	if ( SN028 == null ) return N028 != null; // AZBEANB2.3090
    	else return ! SN028.equals( N028 ); } // AZBEANB2.3105
    /** sql column name of N029 */ // AZBEANB2.3010
    public static final String snNewFinanceCharge = "newFinanceCharge"; // AZBEANB2.3025
    /** N029 */ // AZBEANB2.2020
    public Double getNewFinanceCharge() { // AZBEANB2.2050
    	return N029; } // AZBEANB2.2080
    public void setNewFinanceCharge( Double _N029 ) { // AZBEANB2.2110
    	N029 = _N029; } // AZBEANB2.2260
    /** whether N029 changed since read from db */ // AZBEANB2.3060
    public boolean newFinanceChargeChanged() { // AZBEANB2.3075
    	if ( SN029 == null ) return N029 != null; // AZBEANB2.3090
    	else return ! SN029.equals( N029 ); } // AZBEANB2.3105
    /** sql column name of N030 */ // AZBEANB2.3010
    public static final String snUnpaidFinanceCharges = "unpaidFinanceCharges"; // AZBEANB2.3025
    /** N030 */ // AZBEANB2.2020
    public Double getUnpaidFinanceCharges() { // AZBEANB2.2050
    	return N030; } // AZBEANB2.2080
    public void setUnpaidFinanceCharges( Double _N030 ) { // AZBEANB2.2110
    	N030 = _N030; } // AZBEANB2.2260
    /** whether N030 changed since read from db */ // AZBEANB2.3060
    public boolean unpaidFinanceChargesChanged() { // AZBEANB2.3075
    	if ( SN030 == null ) return N030 != null; // AZBEANB2.3090
    	else return ! SN030.equals( N030 ); } // AZBEANB2.3105
    /** sql column name of N031 */ // AZBEANB2.3010
    public static final String snOnAccount = "onAccount"; // AZBEANB2.3025
    /** N031 */ // AZBEANB2.2020
    public Double getOnAccount() { // AZBEANB2.2050
    	return N031; } // AZBEANB2.2080
    public void setOnAccount( Double _N031 ) { // AZBEANB2.2110
    	N031 = _N031; } // AZBEANB2.2260
    /** whether N031 changed since read from db */ // AZBEANB2.3060
    public boolean onAccountChanged() { // AZBEANB2.3075
    	if ( SN031 == null ) return N031 != null; // AZBEANB2.3090
    	else return ! SN031.equals( N031 ); } // AZBEANB2.3105
    /** sql column name of N032 */ // AZBEANB2.3010
    public static final String snYtdFinanceCharge = "ytdFinanceCharge"; // AZBEANB2.3025
    /** N032 */ // AZBEANB2.2020
    public Double getYtdFinanceCharge() { // AZBEANB2.2050
    	return N032; } // AZBEANB2.2080
    public void setYtdFinanceCharge( Double _N032 ) { // AZBEANB2.2110
    	N032 = _N032; } // AZBEANB2.2260
    /** whether N032 changed since read from db */ // AZBEANB2.3060
    public boolean ytdFinanceChargeChanged() { // AZBEANB2.3075
    	if ( SN032 == null ) return N032 != null; // AZBEANB2.3090
    	else return ! SN032.equals( N032 ); } // AZBEANB2.3105
    /** sql column name of N033 */ // AZBEANB2.3010
    public static final String snLyFinanceCharge = "lyFinanceCharge"; // AZBEANB2.3025
    /** N033 */ // AZBEANB2.2020
    public Double getLyFinanceCharge() { // AZBEANB2.2050
    	return N033; } // AZBEANB2.2080
    public void setLyFinanceCharge( Double _N033 ) { // AZBEANB2.2110
    	N033 = _N033; } // AZBEANB2.2260
    /** whether N033 changed since read from db */ // AZBEANB2.3060
    public boolean lyFinanceChargeChanged() { // AZBEANB2.3075
    	if ( SN033 == null ) return N033 != null; // AZBEANB2.3090
    	else return ! SN033.equals( N033 ); } // AZBEANB2.3105
    /** sql column name of N034 */ // AZBEANB2.3010
    public static final String snBalanceDue = "balanceDue"; // AZBEANB2.3025
    /** N034 */ // AZBEANB2.2020
    public Double getBalanceDue() { // AZBEANB2.2050
    	return N034; } // AZBEANB2.2080
    public void setBalanceDue( Double _N034 ) { // AZBEANB2.2110
    	N034 = _N034; } // AZBEANB2.2260
    /** whether N034 changed since read from db */ // AZBEANB2.3060
    public boolean balanceDueChanged() { // AZBEANB2.3075
    	if ( SN034 == null ) return N034 != null; // AZBEANB2.3090
    	else return ! SN034.equals( N034 ); } // AZBEANB2.3105
    /** sql column name of N035 */ // AZBEANB2.3010
    public static final String snCreditLimit = "creditLimit"; // AZBEANB2.3025
    /** N035 */ // AZBEANB2.2020
    public Double getCreditLimit() { // AZBEANB2.2050
    	return N035; } // AZBEANB2.2080
    public void setCreditLimit( Double _N035 ) { // AZBEANB2.2110
    	N035 = _N035; } // AZBEANB2.2260
    /** whether N035 changed since read from db */ // AZBEANB2.3060
    public boolean creditLimitChanged() { // AZBEANB2.3075
    	if ( SN035 == null ) return N035 != null; // AZBEANB2.3090
    	else return ! SN035.equals( N035 ); } // AZBEANB2.3105
    /** sql column name of N036 */ // AZBEANB2.3010
    public static final String snHighCreditBalance = "highCreditBalance"; // AZBEANB2.3025
    /** N036 */ // AZBEANB2.2020
    public Double getHighCreditBalance() { // AZBEANB2.2050
    	return N036; } // AZBEANB2.2080
    public void setHighCreditBalance( Double _N036 ) { // AZBEANB2.2110
    	N036 = _N036; } // AZBEANB2.2260
    /** whether N036 changed since read from db */ // AZBEANB2.3060
    public boolean highCreditBalanceChanged() { // AZBEANB2.3075
    	if ( SN036 == null ) return N036 != null; // AZBEANB2.3090
    	else return ! SN036.equals( N036 ); } // AZBEANB2.3105
    /** sql column name of N037 */ // AZBEANB2.3010
    public static final String snOldInvoiceDaysAllow = "oldInvoiceDaysAllow"; // AZBEANB2.3025
    /** N037 */ // AZBEANB2.2020
    public Integer getOldInvoiceDaysAllow() { // AZBEANB2.2050
    	return N037; } // AZBEANB2.2080
    public void setOldInvoiceDaysAllow( Integer _N037 ) { // AZBEANB2.2110
    	N037 = _N037; } // AZBEANB2.2260
    /** whether N037 changed since read from db */ // AZBEANB2.3060
    public boolean oldInvoiceDaysAllowChanged() { // AZBEANB2.3075
    	if ( SN037 == null ) return N037 != null; // AZBEANB2.3090
    	else return ! SN037.equals( N037 ); } // AZBEANB2.3105
    /** sql column name of N038 */ // AZBEANB2.3010
    public static final String snBacklogDollars = "backlogDollars"; // AZBEANB2.3025
    /** N038 */ // AZBEANB2.2020
    public Double getBacklogDollars() { // AZBEANB2.2050
    	return N038; } // AZBEANB2.2080
    public void setBacklogDollars( Double _N038 ) { // AZBEANB2.2110
    	N038 = _N038; } // AZBEANB2.2260
    /** whether N038 changed since read from db */ // AZBEANB2.3060
    public boolean backlogDollarsChanged() { // AZBEANB2.3075
    	if ( SN038 == null ) return N038 != null; // AZBEANB2.3090
    	else return ! SN038.equals( N038 ); } // AZBEANB2.3105
    /** sql column name of N039 */ // AZBEANB2.3010
    public static final String snDaysSinceLastWo = "daysSinceLastWo"; // AZBEANB2.3025
    /** N039 */ // AZBEANB2.2020
    public Integer getDaysSinceLastWo() { // AZBEANB2.2050
    	return N039; } // AZBEANB2.2080
    public void setDaysSinceLastWo( Integer _N039 ) { // AZBEANB2.2110
    	N039 = _N039; } // AZBEANB2.2260
    /** whether N039 changed since read from db */ // AZBEANB2.3060
    public boolean daysSinceLastWoChanged() { // AZBEANB2.3075
    	if ( SN039 == null ) return N039 != null; // AZBEANB2.3090
    	else return ! SN039.equals( N039 ); } // AZBEANB2.3105
    /** sql column name of N040 */ // AZBEANB2.3010
    public static final String snIsDisplayBilltoNotes = "isDisplayBilltoNotes"; // AZBEANB2.3025
    /** N040 */ // AZBEANB2.2020
    public Boolean getIsDisplayBilltoNotes() { // AZBEANB2.2050
    	return N040; } // AZBEANB2.2080
    public void setIsDisplayBilltoNotes( Boolean _N040 ) { // AZBEANB2.2110
    	N040 = _N040; } // AZBEANB2.2260
    /** whether N040 changed since read from db */ // AZBEANB2.3060
    public boolean isDisplayBilltoNotesChanged() { // AZBEANB2.3075
    	if ( SN040 == null ) return N040 != null; // AZBEANB2.3090
    	else return ! SN040.equals( N040 ); } // AZBEANB2.3105
    /** sql column name of N041 */ // AZBEANB2.3010
    public static final String snIsDoubleCover = "isDoubleCover"; // AZBEANB2.3025
    /** N041 */ // AZBEANB2.2020
    public Boolean getIsDoubleCover() { // AZBEANB2.2050
    	return N041; } // AZBEANB2.2080
    public void setIsDoubleCover( Boolean _N041 ) { // AZBEANB2.2110
    	N041 = _N041; } // AZBEANB2.2260
    /** whether N041 changed since read from db */ // AZBEANB2.3060
    public boolean isDoubleCoverChanged() { // AZBEANB2.3075
    	if ( SN041 == null ) return N041 != null; // AZBEANB2.3090
    	else return ! SN041.equals( N041 ); } // AZBEANB2.3105
    /** sql column name of N042 */ // AZBEANB2.3010
    public static final String snIsReworkOk = "isReworkOk"; // AZBEANB2.3025
    /** N042 */ // AZBEANB2.2020
    public Boolean getIsReworkOk() { // AZBEANB2.2050
    	return N042; } // AZBEANB2.2080
    public void setIsReworkOk( Boolean _N042 ) { // AZBEANB2.2110
    	N042 = _N042; } // AZBEANB2.2260
    /** whether N042 changed since read from db */ // AZBEANB2.3060
    public boolean isReworkOkChanged() { // AZBEANB2.3075
    	if ( SN042 == null ) return N042 != null; // AZBEANB2.3090
    	else return ! SN042.equals( N042 ); } // AZBEANB2.3105
    /** sql column name of N043 */ // AZBEANB2.3010
    public static final String snIsCertify = "isCertify"; // AZBEANB2.3025
    /** N043 */ // AZBEANB2.2020
    public Boolean getIsCertify() { // AZBEANB2.2050
    	return N043; } // AZBEANB2.2080
    public void setIsCertify( Boolean _N043 ) { // AZBEANB2.2110
    	N043 = _N043; } // AZBEANB2.2260
    /** whether N043 changed since read from db */ // AZBEANB2.3060
    public boolean isCertifyChanged() { // AZBEANB2.3075
    	if ( SN043 == null ) return N043 != null; // AZBEANB2.3090
    	else return ! SN043.equals( N043 ); } // AZBEANB2.3105
    /** sql column name of N044 */ // AZBEANB2.3010
    public static final String snAmountOfLastOrder = "amountOfLastOrder"; // AZBEANB2.3025
    /** N044 */ // AZBEANB2.2020
    public Double getAmountOfLastOrder() { // AZBEANB2.2050
    	return N044; } // AZBEANB2.2080
    public void setAmountOfLastOrder( Double _N044 ) { // AZBEANB2.2110
    	N044 = _N044; } // AZBEANB2.2260
    /** whether N044 changed since read from db */ // AZBEANB2.3060
    public boolean amountOfLastOrderChanged() { // AZBEANB2.3075
    	if ( SN044 == null ) return N044 != null; // AZBEANB2.3090
    	else return ! SN044.equals( N044 ); } // AZBEANB2.3105
    /** sql column name of N045 */ // AZBEANB2.3010
    public static final String snAmountOfLastInvoice = "amountOfLastInvoice"; // AZBEANB2.3025
    /** N045 */ // AZBEANB2.2020
    public Double getAmountOfLastInvoice() { // AZBEANB2.2050
    	return N045; } // AZBEANB2.2080
    public void setAmountOfLastInvoice( Double _N045 ) { // AZBEANB2.2110
    	N045 = _N045; } // AZBEANB2.2260
    /** whether N045 changed since read from db */ // AZBEANB2.3060
    public boolean amountOfLastInvoiceChanged() { // AZBEANB2.3075
    	if ( SN045 == null ) return N045 != null; // AZBEANB2.3090
    	else return ! SN045.equals( N045 ); } // AZBEANB2.3105
    /** sql column name of N046 */ // AZBEANB2.3010
    public static final String snAmountOfLastPayment = "amountOfLastPayment"; // AZBEANB2.3025
    /** N046 */ // AZBEANB2.2020
    public Double getAmountOfLastPayment() { // AZBEANB2.2050
    	return N046; } // AZBEANB2.2080
    public void setAmountOfLastPayment( Double _N046 ) { // AZBEANB2.2110
    	N046 = _N046; } // AZBEANB2.2260
    /** whether N046 changed since read from db */ // AZBEANB2.3060
    public boolean amountOfLastPaymentChanged() { // AZBEANB2.3075
    	if ( SN046 == null ) return N046 != null; // AZBEANB2.3090
    	else return ! SN046.equals( N046 ); } // AZBEANB2.3105
    /** sql column name of N047 */ // AZBEANB2.3010
    public static final String snAmountOfLastStatement = "amountOfLastStatement"; // AZBEANB2.3025
    /** N047 */ // AZBEANB2.2020
    public Double getAmountOfLastStatement() { // AZBEANB2.2050
    	return N047; } // AZBEANB2.2080
    public void setAmountOfLastStatement( Double _N047 ) { // AZBEANB2.2110
    	N047 = _N047; } // AZBEANB2.2260
    /** whether N047 changed since read from db */ // AZBEANB2.3060
    public boolean amountOfLastStatementChanged() { // AZBEANB2.3075
    	if ( SN047 == null ) return N047 != null; // AZBEANB2.3090
    	else return ! SN047.equals( N047 ); } // AZBEANB2.3105
    /** sql column name of N048 */ // AZBEANB2.3010
    public static final String snAmountOfLastContact = "amountOfLastContact"; // AZBEANB2.3025
    /** N048 */ // AZBEANB2.2020
    public Double getAmountOfLastContact() { // AZBEANB2.2050
    	return N048; } // AZBEANB2.2080
    public void setAmountOfLastContact( Double _N048 ) { // AZBEANB2.2110
    	N048 = _N048; } // AZBEANB2.2260
    /** whether N048 changed since read from db */ // AZBEANB2.3060
    public boolean amountOfLastContactChanged() { // AZBEANB2.3075
    	if ( SN048 == null ) return N048 != null; // AZBEANB2.3090
    	else return ! SN048.equals( N048 ); } // AZBEANB2.3105
    /** sql column name of N049 */ // AZBEANB2.3010
    public static final String snTurnaroundDays = "turnaroundDays"; // AZBEANB2.3025
    /** N049 */ // AZBEANB2.2020
    public Integer getTurnaroundDays() { // AZBEANB2.2050
    	return N049; } // AZBEANB2.2080
    public void setTurnaroundDays( Integer _N049 ) { // AZBEANB2.2110
    	N049 = _N049; } // AZBEANB2.2260
    /** whether N049 changed since read from db */ // AZBEANB2.3060
    public boolean turnaroundDaysChanged() { // AZBEANB2.3075
    	if ( SN049 == null ) return N049 != null; // AZBEANB2.3090
    	else return ! SN049.equals( N049 ); } // AZBEANB2.3105
    /** sql column name of N050 */ // AZBEANB2.3010
    public static final String snOver90Days = "over90Days"; // AZBEANB2.3025
    /** N050 */ // AZBEANB2.2020
    public Double getOver90Days() { // AZBEANB2.2050
    	return N050; } // AZBEANB2.2080
    public void setOver90Days( Double _N050 ) { // AZBEANB2.2110
    	N050 = _N050; } // AZBEANB2.2260
    /** whether N050 changed since read from db */ // AZBEANB2.3060
    public boolean over90DaysChanged() { // AZBEANB2.3075
    	if ( SN050 == null ) return N050 != null; // AZBEANB2.3090
    	else return ! SN050.equals( N050 ); } // AZBEANB2.3105
    /** sql column name of N051 */ // AZBEANB2.3010
    public static final String snPercentOver90 = "percentOver90"; // AZBEANB2.3025
    /** N051 */ // AZBEANB2.2020
    public Double getPercentOver90() { // AZBEANB2.2050
    	return N051; } // AZBEANB2.2080
    public void setPercentOver90( Double _N051 ) { // AZBEANB2.2110
    	N051 = _N051; } // AZBEANB2.2260
    /** whether N051 changed since read from db */ // AZBEANB2.3060
    public boolean percentOver90Changed() { // AZBEANB2.3075
    	if ( SN051 == null ) return N051 != null; // AZBEANB2.3090
    	else return ! SN051.equals( N051 ); } // AZBEANB2.3105
    /** sql column name of N052 */ // AZBEANB2.3010
    public static final String snOver120Days = "over120Days"; // AZBEANB2.3025
    /** N052 */ // AZBEANB2.2020
    public Double getOver120Days() { // AZBEANB2.2050
    	return N052; } // AZBEANB2.2080
    public void setOver120Days( Double _N052 ) { // AZBEANB2.2110
    	N052 = _N052; } // AZBEANB2.2260
    /** whether N052 changed since read from db */ // AZBEANB2.3060
    public boolean over120DaysChanged() { // AZBEANB2.3075
    	if ( SN052 == null ) return N052 != null; // AZBEANB2.3090
    	else return ! SN052.equals( N052 ); } // AZBEANB2.3105
    /** sql column name of N053 */ // AZBEANB2.3010
    public static final String snOver120Percent = "over120Percent"; // AZBEANB2.3025
    /** N053 */ // AZBEANB2.2020
    public Double getOver120Percent() { // AZBEANB2.2050
    	return N053; } // AZBEANB2.2080
    public void setOver120Percent( Double _N053 ) { // AZBEANB2.2110
    	N053 = _N053; } // AZBEANB2.2260
    /** whether N053 changed since read from db */ // AZBEANB2.3060
    public boolean over120PercentChanged() { // AZBEANB2.3075
    	if ( SN053 == null ) return N053 != null; // AZBEANB2.3090
    	else return ! SN053.equals( N053 ); } // AZBEANB2.3105
    /** sql column name of N054 */ // AZBEANB2.3010
    public static final String snQuotesGoodForDays = "quotesGoodForDays"; // AZBEANB2.3025
    /** N054 */ // AZBEANB2.2020
    public Integer getQuotesGoodForDays() { // AZBEANB2.2050
    	return N054; } // AZBEANB2.2080
    public void setQuotesGoodForDays( Integer _N054 ) { // AZBEANB2.2110
    	N054 = _N054; } // AZBEANB2.2260
    /** whether N054 changed since read from db */ // AZBEANB2.3060
    public boolean quotesGoodForDaysChanged() { // AZBEANB2.3075
    	if ( SN054 == null ) return N054 != null; // AZBEANB2.3090
    	else return ! SN054.equals( N054 ); } // AZBEANB2.3105
    /** sql column name of N055 */ // AZBEANB2.3010
    public static final String snRetentionYears = "retentionYears"; // AZBEANB2.3025
    /** N055 */ // AZBEANB2.2020
    public Integer getRetentionYears() { // AZBEANB2.2050
    	return N055; } // AZBEANB2.2080
    public void setRetentionYears( Integer _N055 ) { // AZBEANB2.2110
    	N055 = _N055; } // AZBEANB2.2260
    /** whether N055 changed since read from db */ // AZBEANB2.3060
    public boolean retentionYearsChanged() { // AZBEANB2.3075
    	if ( SN055 == null ) return N055 != null; // AZBEANB2.3090
    	else return ! SN055.equals( N055 ); } // AZBEANB2.3105
    /** sql column name of N056 */ // AZBEANB2.3010
    public static final String snQuantityThreshold = "quantityThreshold"; // AZBEANB2.3025
    /** N056 */ // AZBEANB2.2020
    public Integer getQuantityThreshold() { // AZBEANB2.2050
    	return N056; } // AZBEANB2.2080
    public void setQuantityThreshold( Integer _N056 ) { // AZBEANB2.2110
    	N056 = _N056; } // AZBEANB2.2260
    /** whether N056 changed since read from db */ // AZBEANB2.3060
    public boolean quantityThresholdChanged() { // AZBEANB2.3075
    	if ( SN056 == null ) return N056 != null; // AZBEANB2.3090
    	else return ! SN056.equals( N056 ); } // AZBEANB2.3105
    /** sql column name of N057 */ // AZBEANB2.3010
    public static final String snIsPrintPriceOnPS = "isPrintPriceOnPS"; // AZBEANB2.3025
    /** N057 */ // AZBEANB2.2020
    public Boolean getIsPrintPriceOnPS() { // AZBEANB2.2050
    	return N057; } // AZBEANB2.2080
    public void setIsPrintPriceOnPS( Boolean _N057 ) { // AZBEANB2.2110
    	N057 = _N057; } // AZBEANB2.2260
    /** whether N057 changed since read from db */ // AZBEANB2.3060
    public boolean isPrintPriceOnPSChanged() { // AZBEANB2.3075
    	if ( SN057 == null ) return N057 != null; // AZBEANB2.3090
    	else return ! SN057.equals( N057 ); } // AZBEANB2.3105
    /** sql column name of N058 */ // AZBEANB2.3010
    public static final String snIsPrintInvoiceDetail = "isPrintInvoiceDetail"; // AZBEANB2.3025
    /** N058 */ // AZBEANB2.2020
    public Boolean getIsPrintInvoiceDetail() { // AZBEANB2.2050
    	return N058; } // AZBEANB2.2080
    public void setIsPrintInvoiceDetail( Boolean _N058 ) { // AZBEANB2.2110
    	N058 = _N058; } // AZBEANB2.2260
    /** whether N058 changed since read from db */ // AZBEANB2.3060
    public boolean isPrintInvoiceDetailChanged() { // AZBEANB2.3075
    	if ( SN058 == null ) return N058 != null; // AZBEANB2.3090
    	else return ! SN058.equals( N058 ); } // AZBEANB2.3105
    /** sql column name of N059 */ // AZBEANB2.3010
    public static final String snFreeExpedites = "freeExpedites"; // AZBEANB2.3025
    /** N059 */ // AZBEANB2.2020
    public Integer getFreeExpedites() { // AZBEANB2.2050
    	return N059; } // AZBEANB2.2080
    public void setFreeExpedites( Integer _N059 ) { // AZBEANB2.2110
    	N059 = _N059; } // AZBEANB2.2260
    /** whether N059 changed since read from db */ // AZBEANB2.3060
    public boolean freeExpeditesChanged() { // AZBEANB2.3075
    	if ( SN059 == null ) return N059 != null; // AZBEANB2.3090
    	else return ! SN059.equals( N059 ); } // AZBEANB2.3105
    /** sql column name of N060 */ // AZBEANB2.3010
    public static final String snSalesToday = "salesToday"; // AZBEANB2.3025
    /** N060 */ // AZBEANB2.2020
    public Double getSalesToday() { // AZBEANB2.2050
    	return N060; } // AZBEANB2.2080
    public void setSalesToday( Double _N060 ) { // AZBEANB2.2110
    	N060 = _N060; } // AZBEANB2.2260
    /** whether N060 changed since read from db */ // AZBEANB2.3060
    public boolean salesTodayChanged() { // AZBEANB2.3075
    	if ( SN060 == null ) return N060 != null; // AZBEANB2.3090
    	else return ! SN060.equals( N060 ); } // AZBEANB2.3105
    /** sql column name of N061 */ // AZBEANB2.3010
    public static final String snSalesPtd = "salesPtd"; // AZBEANB2.3025
    /** N061 */ // AZBEANB2.2020
    public Double getSalesPtd() { // AZBEANB2.2050
    	return N061; } // AZBEANB2.2080
    public void setSalesPtd( Double _N061 ) { // AZBEANB2.2110
    	N061 = _N061; } // AZBEANB2.2260
    /** whether N061 changed since read from db */ // AZBEANB2.3060
    public boolean salesPtdChanged() { // AZBEANB2.3075
    	if ( SN061 == null ) return N061 != null; // AZBEANB2.3090
    	else return ! SN061.equals( N061 ); } // AZBEANB2.3105
    /** sql column name of N062 */ // AZBEANB2.3010
    public static final String snSalesQtd = "salesQtd"; // AZBEANB2.3025
    /** N062 */ // AZBEANB2.2020
    public Double getSalesQtd() { // AZBEANB2.2050
    	return N062; } // AZBEANB2.2080
    public void setSalesQtd( Double _N062 ) { // AZBEANB2.2110
    	N062 = _N062; } // AZBEANB2.2260
    /** whether N062 changed since read from db */ // AZBEANB2.3060
    public boolean salesQtdChanged() { // AZBEANB2.3075
    	if ( SN062 == null ) return N062 != null; // AZBEANB2.3090
    	else return ! SN062.equals( N062 ); } // AZBEANB2.3105
    /** sql column name of N063 */ // AZBEANB2.3010
    public static final String snSalesYtd = "salesYtd"; // AZBEANB2.3025
    /** N063 */ // AZBEANB2.2020
    public Double getSalesYtd() { // AZBEANB2.2050
    	return N063; } // AZBEANB2.2080
    public void setSalesYtd( Double _N063 ) { // AZBEANB2.2110
    	N063 = _N063; } // AZBEANB2.2260
    /** whether N063 changed since read from db */ // AZBEANB2.3060
    public boolean salesYtdChanged() { // AZBEANB2.3075
    	if ( SN063 == null ) return N063 != null; // AZBEANB2.3090
    	else return ! SN063.equals( N063 ); } // AZBEANB2.3105
    /** sql column name of N064 */ // AZBEANB2.3010
    public static final String snSalesLy = "salesLy"; // AZBEANB2.3025
    /** N064 */ // AZBEANB2.2020
    public Double getSalesLy() { // AZBEANB2.2050
    	return N064; } // AZBEANB2.2080
    public void setSalesLy( Double _N064 ) { // AZBEANB2.2110
    	N064 = _N064; } // AZBEANB2.2260
    /** whether N064 changed since read from db */ // AZBEANB2.3060
    public boolean salesLyChanged() { // AZBEANB2.3075
    	if ( SN064 == null ) return N064 != null; // AZBEANB2.3090
    	else return ! SN064.equals( N064 ); } // AZBEANB2.3105
    /** sql column name of N065 */ // AZBEANB2.3010
    public static final String snExpeditesUsed = "expeditesUsed"; // AZBEANB2.3025
    /** N065 */ // AZBEANB2.2020
    public Integer getExpeditesUsed() { // AZBEANB2.2050
    	return N065; } // AZBEANB2.2080
    public void setExpeditesUsed( Integer _N065 ) { // AZBEANB2.2110
    	N065 = _N065; } // AZBEANB2.2260
    /** whether N065 changed since read from db */ // AZBEANB2.3060
    public boolean expeditesUsedChanged() { // AZBEANB2.3075
    	if ( SN065 == null ) return N065 != null; // AZBEANB2.3090
    	else return ! SN065.equals( N065 ); } // AZBEANB2.3105
    /** sql column name of N066 */ // AZBEANB2.3010
    public static final String snIsBillForRework = "isBillForRework"; // AZBEANB2.3025
    /** N066 */ // AZBEANB2.2020
    public Boolean getIsBillForRework() { // AZBEANB2.2050
    	return N066; } // AZBEANB2.2080
    public void setIsBillForRework( Boolean _N066 ) { // AZBEANB2.2110
    	N066 = _N066; } // AZBEANB2.2260
    /** whether N066 changed since read from db */ // AZBEANB2.3060
    public boolean isBillForReworkChanged() { // AZBEANB2.3075
    	if ( SN066 == null ) return N066 != null; // AZBEANB2.3090
    	else return ! SN066.equals( N066 ); } // AZBEANB2.3105
    /** sql column name of N067 */ // AZBEANB2.3010
    public static final String snProspect = "prospect"; // AZBEANB2.3025
    /** N067 */ // AZBEANB2.2020
    public Boolean getProspect() { // AZBEANB2.2050
    	return N067; } // AZBEANB2.2080
    public void setProspect( Boolean _N067 ) { // AZBEANB2.2110
    	N067 = _N067; } // AZBEANB2.2260
    /** whether N067 changed since read from db */ // AZBEANB2.3060
    public boolean prospectChanged() { // AZBEANB2.3075
    	if ( SN067 == null ) return N067 != null; // AZBEANB2.3090
    	else return ! SN067.equals( N067 ); } // AZBEANB2.3105
    /** sql column name of N068 */ // AZBEANB2.3010
    public static final String snCustomer = "customer"; // AZBEANB2.3025
    /** N068 */ // AZBEANB2.2020
    public Boolean getCustomer() { // AZBEANB2.2050
    	return N068; } // AZBEANB2.2080
    public void setCustomer( Boolean _N068 ) { // AZBEANB2.2110
    	N068 = _N068; } // AZBEANB2.2260
    /** whether N068 changed since read from db */ // AZBEANB2.3060
    public boolean customerChanged() { // AZBEANB2.3075
    	if ( SN068 == null ) return N068 != null; // AZBEANB2.3090
    	else return ! SN068.equals( N068 ); } // AZBEANB2.3105
    /** sql column name of N069 */ // AZBEANB2.3010
    public static final String snFormerCustomer = "formerCustomer"; // AZBEANB2.3025
    /** N069 */ // AZBEANB2.2020
    public Boolean getFormerCustomer() { // AZBEANB2.2050
    	return N069; } // AZBEANB2.2080
    public void setFormerCustomer( Boolean _N069 ) { // AZBEANB2.2110
    	N069 = _N069; } // AZBEANB2.2260
    /** whether N069 changed since read from db */ // AZBEANB2.3060
    public boolean formerCustomerChanged() { // AZBEANB2.3075
    	if ( SN069 == null ) return N069 != null; // AZBEANB2.3090
    	else return ! SN069.equals( N069 ); } // AZBEANB2.3105
    /** sql column name of N070 */ // AZBEANB2.3010
    public static final String snIsContractReview = "isContractReview"; // AZBEANB2.3025
    /** N070 */ // AZBEANB2.2020
    public Boolean getIsContractReview() { // AZBEANB2.2050
    	return N070; } // AZBEANB2.2080
    public void setIsContractReview( Boolean _N070 ) { // AZBEANB2.2110
    	N070 = _N070; } // AZBEANB2.2260
    /** whether N070 changed since read from db */ // AZBEANB2.3060
    public boolean isContractReviewChanged() { // AZBEANB2.3075
    	if ( SN070 == null ) return N070 != null; // AZBEANB2.3090
    	else return ! SN070.equals( N070 ); } // AZBEANB2.3105
    /** sql column name of N071 */ // AZBEANB2.3010
    public static final String snIsPriceReview = "isPriceReview"; // AZBEANB2.3025
    /** N071 */ // AZBEANB2.2020
    public Boolean getIsPriceReview() { // AZBEANB2.2050
    	return N071; } // AZBEANB2.2080
    public void setIsPriceReview( Boolean _N071 ) { // AZBEANB2.2110
    	N071 = _N071; } // AZBEANB2.2260
    /** whether N071 changed since read from db */ // AZBEANB2.3060
    public boolean isPriceReviewChanged() { // AZBEANB2.3075
    	if ( SN071 == null ) return N071 != null; // AZBEANB2.3090
    	else return ! SN071.equals( N071 ); } // AZBEANB2.3105
    /** sql column name of N072 */ // AZBEANB2.3010
    public static final String snIsInspectionSheet = "isInspectionSheet"; // AZBEANB2.3025
    /** N072 */ // AZBEANB2.2020
    public Boolean getIsInspectionSheet() { // AZBEANB2.2050
    	return N072; } // AZBEANB2.2080
    public void setIsInspectionSheet( Boolean _N072 ) { // AZBEANB2.2110
    	N072 = _N072; } // AZBEANB2.2260
    /** whether N072 changed since read from db */ // AZBEANB2.3060
    public boolean isInspectionSheetChanged() { // AZBEANB2.3075
    	if ( SN072 == null ) return N072 != null; // AZBEANB2.3090
    	else return ! SN072.equals( N072 ); } // AZBEANB2.3105
    /** sql column name of N073 */ // AZBEANB2.3010
    public static final String snIsFinalInspection = "isFinalInspection"; // AZBEANB2.3025
    /** N073 */ // AZBEANB2.2020
    public Boolean getIsFinalInspection() { // AZBEANB2.2050
    	return N073; } // AZBEANB2.2080
    public void setIsFinalInspection( Boolean _N073 ) { // AZBEANB2.2110
    	N073 = _N073; } // AZBEANB2.2260
    /** whether N073 changed since read from db */ // AZBEANB2.3060
    public boolean isFinalInspectionChanged() { // AZBEANB2.3075
    	if ( SN073 == null ) return N073 != null; // AZBEANB2.3090
    	else return ! SN073.equals( N073 ); } // AZBEANB2.3105
    /** sql column name of N074 */ // AZBEANB2.3010
    public static final String snIsReceivingInspection = "isReceivingInspection"; // AZBEANB2.3025
    /** N074 */ // AZBEANB2.2020
    public Boolean getIsReceivingInspection() { // AZBEANB2.2050
    	return N074; } // AZBEANB2.2080
    public void setIsReceivingInspection( Boolean _N074 ) { // AZBEANB2.2110
    	N074 = _N074; } // AZBEANB2.2260
    /** whether N074 changed since read from db */ // AZBEANB2.3060
    public boolean isReceivingInspectionChanged() { // AZBEANB2.3075
    	if ( SN074 == null ) return N074 != null; // AZBEANB2.3090
    	else return ! SN074.equals( N074 ); } // AZBEANB2.3105
    /** sql column name of N075 */ // AZBEANB2.3010
    public static final String snIsDetailJobCard = "isDetailJobCard"; // AZBEANB2.3025
    /** N075 */ // AZBEANB2.2020
    public Boolean getIsDetailJobCard() { // AZBEANB2.2050
    	return N075; } // AZBEANB2.2080
    public void setIsDetailJobCard( Boolean _N075 ) { // AZBEANB2.2110
    	N075 = _N075; } // AZBEANB2.2260
    /** whether N075 changed since read from db */ // AZBEANB2.3060
    public boolean isDetailJobCardChanged() { // AZBEANB2.3075
    	if ( SN075 == null ) return N075 != null; // AZBEANB2.3090
    	else return ! SN075.equals( N075 ); } // AZBEANB2.3105
    /** sql column name of N076 */ // AZBEANB2.3010
    public static final String snIsPrintResultsForm = "isPrintResultsForm"; // AZBEANB2.3025
    /** N076 */ // AZBEANB2.2020
    public Boolean getIsPrintResultsForm() { // AZBEANB2.2050
    	return N076; } // AZBEANB2.2080
    public void setIsPrintResultsForm( Boolean _N076 ) { // AZBEANB2.2110
    	N076 = _N076; } // AZBEANB2.2260
    /** whether N076 changed since read from db */ // AZBEANB2.3060
    public boolean isPrintResultsFormChanged() { // AZBEANB2.3075
    	if ( SN076 == null ) return N076 != null; // AZBEANB2.3090
    	else return ! SN076.equals( N076 ); } // AZBEANB2.3105
    /** sql column name of N077 */ // AZBEANB2.3010
    public static final String snIsActive = "isActive"; // AZBEANB2.3025
    /** N077 */ // AZBEANB2.2020
    public Boolean getIsActive() { // AZBEANB2.2050
    	return N077; } // AZBEANB2.2080
    public void setIsActive( Boolean _N077 ) { // AZBEANB2.2110
    	N077 = _N077; } // AZBEANB2.2260
    /** whether N077 changed since read from db */ // AZBEANB2.3060
    public boolean isActiveChanged() { // AZBEANB2.3075
    	if ( SN077 == null ) return N077 != null; // AZBEANB2.3090
    	else return ! SN077.equals( N077 ); } // AZBEANB2.3105
    /** sql column name of N078 */ // AZBEANB2.3010
    public static final String snIsInActive = "isInActive"; // AZBEANB2.3025
    /** N078 */ // AZBEANB2.2020
    public Boolean getIsInActive() { // AZBEANB2.2050
    	return N078; } // AZBEANB2.2080
    public void setIsInActive( Boolean _N078 ) { // AZBEANB2.2110
    	N078 = _N078; } // AZBEANB2.2260
    /** whether N078 changed since read from db */ // AZBEANB2.3060
    public boolean isInActiveChanged() { // AZBEANB2.3075
    	if ( SN078 == null ) return N078 != null; // AZBEANB2.3090
    	else return ! SN078.equals( N078 ); } // AZBEANB2.3105
    /** sql column name of N079 */ // AZBEANB2.3010
    public static final String snIsVoid = "isVoid"; // AZBEANB2.3025
    /** N079 */ // AZBEANB2.2020
    public Boolean getIsVoid() { // AZBEANB2.2050
    	return N079; } // AZBEANB2.2080
    public void setIsVoid( Boolean _N079 ) { // AZBEANB2.2110
    	N079 = _N079; } // AZBEANB2.2260
    /** whether N079 changed since read from db */ // AZBEANB2.3060
    public boolean isVoidChanged() { // AZBEANB2.3075
    	if ( SN079 == null ) return N079 != null; // AZBEANB2.3090
    	else return ! SN079.equals( N079 ); } // AZBEANB2.3105
    /** sql column name of N080 */ // AZBEANB2.3010
    public static final String snIsReview = "isReview"; // AZBEANB2.3025
    /** N080 */ // AZBEANB2.2020
    public Boolean getIsReview() { // AZBEANB2.2050
    	return N080; } // AZBEANB2.2080
    public void setIsReview( Boolean _N080 ) { // AZBEANB2.2110
    	N080 = _N080; } // AZBEANB2.2260
    /** whether N080 changed since read from db */ // AZBEANB2.3060
    public boolean isReviewChanged() { // AZBEANB2.3075
    	if ( SN080 == null ) return N080 != null; // AZBEANB2.3090
    	else return ! SN080.equals( N080 ); } // AZBEANB2.3105
    /** sql column name of N081 */ // AZBEANB2.3010
    public static final String snIsSchedule = "isSchedule"; // AZBEANB2.3025
    /** N081 */ // AZBEANB2.2020
    public Boolean getIsSchedule() { // AZBEANB2.2050
    	return N081; } // AZBEANB2.2080
    public void setIsSchedule( Boolean _N081 ) { // AZBEANB2.2110
    	N081 = _N081; } // AZBEANB2.2260
    /** whether N081 changed since read from db */ // AZBEANB2.3060
    public boolean isScheduleChanged() { // AZBEANB2.3075
    	if ( SN081 == null ) return N081 != null; // AZBEANB2.3090
    	else return ! SN081.equals( N081 ); } // AZBEANB2.3105
    /** sql column name of N082 */ // AZBEANB2.3010
    public static final String snIsNadcap = "isNadcap"; // AZBEANB2.3025
    /** N082 */ // AZBEANB2.2020
    public Boolean getIsNadcap() { // AZBEANB2.2050
    	return N082; } // AZBEANB2.2080
    public void setIsNadcap( Boolean _N082 ) { // AZBEANB2.2110
    	N082 = _N082; } // AZBEANB2.2260
    /** whether N082 changed since read from db */ // AZBEANB2.3060
    public boolean isNadcapChanged() { // AZBEANB2.3075
    	if ( SN082 == null ) return N082 != null; // AZBEANB2.3090
    	else return ! SN082.equals( N082 ); } // AZBEANB2.3105
    /** sql column name of N083 */ // AZBEANB2.3010
    public static final String snIsHandleWithCare = "isHandleWithCare"; // AZBEANB2.3025
    /** N083 */ // AZBEANB2.2020
    public Boolean getIsHandleWithCare() { // AZBEANB2.2050
    	return N083; } // AZBEANB2.2080
    public void setIsHandleWithCare( Boolean _N083 ) { // AZBEANB2.2110
    	N083 = _N083; } // AZBEANB2.2260
    /** whether N083 changed since read from db */ // AZBEANB2.3060
    public boolean isHandleWithCareChanged() { // AZBEANB2.3075
    	if ( SN083 == null ) return N083 != null; // AZBEANB2.3090
    	else return ! SN083.equals( N083 ); } // AZBEANB2.3105
    /** sql column name of N084 */ // AZBEANB2.3010
    public static final String snIsNoFod = "isNoFod"; // AZBEANB2.3025
    /** N084 */ // AZBEANB2.2020
    public Boolean getIsNoFod() { // AZBEANB2.2050
    	return N084; } // AZBEANB2.2080
    public void setIsNoFod( Boolean _N084 ) { // AZBEANB2.2110
    	N084 = _N084; } // AZBEANB2.2260
    /** whether N084 changed since read from db */ // AZBEANB2.3060
    public boolean isNoFodChanged() { // AZBEANB2.3075
    	if ( SN084 == null ) return N084 != null; // AZBEANB2.3090
    	else return ! SN084.equals( N084 ); } // AZBEANB2.3105
    /** sql column name of N085 */ // AZBEANB2.3010
    public static final String snPaymentsToday = "paymentsToday"; // AZBEANB2.3025
    /** N085 */ // AZBEANB2.2020
    public Double getPaymentsToday() { // AZBEANB2.2050
    	return N085; } // AZBEANB2.2080
    public void setPaymentsToday( Double _N085 ) { // AZBEANB2.2110
    	N085 = _N085; } // AZBEANB2.2260
    /** whether N085 changed since read from db */ // AZBEANB2.3060
    public boolean paymentsTodayChanged() { // AZBEANB2.3075
    	if ( SN085 == null ) return N085 != null; // AZBEANB2.3090
    	else return ! SN085.equals( N085 ); } // AZBEANB2.3105
    /** sql column name of N086 */ // AZBEANB2.3010
    public static final String snPaymentsPeriodToDate = "paymentsPeriodToDate"; // AZBEANB2.3025
    /** N086 */ // AZBEANB2.2020
    public Double getPaymentsPeriodToDate() { // AZBEANB2.2050
    	return N086; } // AZBEANB2.2080
    public void setPaymentsPeriodToDate( Double _N086 ) { // AZBEANB2.2110
    	N086 = _N086; } // AZBEANB2.2260
    /** whether N086 changed since read from db */ // AZBEANB2.3060
    public boolean paymentsPeriodToDateChanged() { // AZBEANB2.3075
    	if ( SN086 == null ) return N086 != null; // AZBEANB2.3090
    	else return ! SN086.equals( N086 ); } // AZBEANB2.3105
    /** sql column name of N087 */ // AZBEANB2.3010
    public static final String snPaymentsQuarterToDate = "paymentsQuarterToDate"; // AZBEANB2.3025
    /** N087 */ // AZBEANB2.2020
    public Double getPaymentsQuarterToDate() { // AZBEANB2.2050
    	return N087; } // AZBEANB2.2080
    public void setPaymentsQuarterToDate( Double _N087 ) { // AZBEANB2.2110
    	N087 = _N087; } // AZBEANB2.2260
    /** whether N087 changed since read from db */ // AZBEANB2.3060
    public boolean paymentsQuarterToDateChanged() { // AZBEANB2.3075
    	if ( SN087 == null ) return N087 != null; // AZBEANB2.3090
    	else return ! SN087.equals( N087 ); } // AZBEANB2.3105
    /** sql column name of N088 */ // AZBEANB2.3010
    public static final String snPaymentsYearToDate = "paymentsYearToDate"; // AZBEANB2.3025
    /** N088 */ // AZBEANB2.2020
    public Double getPaymentsYearToDate() { // AZBEANB2.2050
    	return N088; } // AZBEANB2.2080
    public void setPaymentsYearToDate( Double _N088 ) { // AZBEANB2.2110
    	N088 = _N088; } // AZBEANB2.2260
    /** whether N088 changed since read from db */ // AZBEANB2.3060
    public boolean paymentsYearToDateChanged() { // AZBEANB2.3075
    	if ( SN088 == null ) return N088 != null; // AZBEANB2.3090
    	else return ! SN088.equals( N088 ); } // AZBEANB2.3105
    /** sql column name of N089 */ // AZBEANB2.3010
    public static final String snPaymentsLastYear = "paymentsLastYear"; // AZBEANB2.3025
    /** N089 */ // AZBEANB2.2020
    public Double getPaymentsLastYear() { // AZBEANB2.2050
    	return N089; } // AZBEANB2.2080
    public void setPaymentsLastYear( Double _N089 ) { // AZBEANB2.2110
    	N089 = _N089; } // AZBEANB2.2260
    /** whether N089 changed since read from db */ // AZBEANB2.3060
    public boolean paymentsLastYearChanged() { // AZBEANB2.3075
    	if ( SN089 == null ) return N089 != null; // AZBEANB2.3090
    	else return ! SN089.equals( N089 ); } // AZBEANB2.3105
    /** sql column name of N090 */ // AZBEANB2.3010
    public static final String snWasteTreatmentPercent = "wasteTreatmentPercent"; // AZBEANB2.3025
    /** N090 */ // AZBEANB2.2020
    public Double getWasteTreatmentPercent() { // AZBEANB2.2050
    	return N090; } // AZBEANB2.2080
    public void setWasteTreatmentPercent( Double _N090 ) { // AZBEANB2.2110
    	N090 = _N090; } // AZBEANB2.2260
    /** whether N090 changed since read from db */ // AZBEANB2.3060
    public boolean wasteTreatmentPercentChanged() { // AZBEANB2.3075
    	if ( SN090 == null ) return N090 != null; // AZBEANB2.3090
    	else return ! SN090.equals( N090 ); } // AZBEANB2.3105
    /** sql column name of N091 */ // AZBEANB2.3010
    public static final String snIsCreditApplicationSigned = "isCreditApplicationSigned"; // AZBEANB2.3025
    /** N091 */ // AZBEANB2.2020
    public Boolean getIsCreditApplicationSigned() { // AZBEANB2.2050
    	return N091; } // AZBEANB2.2080
    public void setIsCreditApplicationSigned( Boolean _N091 ) { // AZBEANB2.2110
    	N091 = _N091; } // AZBEANB2.2260
    /** whether N091 changed since read from db */ // AZBEANB2.3060
    public boolean isCreditApplicationSignedChanged() { // AZBEANB2.3075
    	if ( SN091 == null ) return N091 != null; // AZBEANB2.3090
    	else return ! SN091.equals( N091 ); } // AZBEANB2.3105
    /** sql column name of N093 */ // AZBEANB2.3010
    public static final String snPriceChangedDate = "priceChangedDate"; // AZBEANB2.3025
    /** N093 */ // AZBEANB2.2020
    public java.sql.Timestamp getPriceChangedDate() { // AZBEANB2.2050
    	return N093; } // AZBEANB2.2080
    public void setPriceChangedDate( java.sql.Timestamp _N093 ) { // AZBEANB2.2110
    	N093 = _N093; } // AZBEANB2.2260
    /** whether N093 changed since read from db */ // AZBEANB2.3060
    public boolean priceChangedDateChanged() { // AZBEANB2.3075
    	if ( SN093 == null ) return N093 != null; // AZBEANB2.3090
    	else return ! SN093.equals( N093 ); } // AZBEANB2.3105
    /** sql column name of N094 */ // AZBEANB2.3010
    public static final String snIsSendPartialCerts = "isSendPartialCerts"; // AZBEANB2.3025
    /** N094 */ // AZBEANB2.2020
    public Boolean getIsSendPartialCerts() { // AZBEANB2.2050
    	return N094; } // AZBEANB2.2080
    public void setIsSendPartialCerts( Boolean _N094 ) { // AZBEANB2.2110
    	N094 = _N094; } // AZBEANB2.2260
    /** whether N094 changed since read from db */ // AZBEANB2.3060
    public boolean isSendPartialCertsChanged() { // AZBEANB2.3075
    	if ( SN094 == null ) return N094 != null; // AZBEANB2.3090
    	else return ! SN094.equals( N094 ); } // AZBEANB2.3105
    /** sql column name of N095 */ // AZBEANB2.3010
    public static final String snCertificationCopies = "certificationCopies"; // AZBEANB2.3025
    /** N095 */ // AZBEANB2.2020
    public Integer getCertificationCopies() { // AZBEANB2.2050
    	return N095; } // AZBEANB2.2080
    public void setCertificationCopies( Integer _N095 ) { // AZBEANB2.2110
    	N095 = _N095; } // AZBEANB2.2260
    /** whether N095 changed since read from db */ // AZBEANB2.3060
    public boolean certificationCopiesChanged() { // AZBEANB2.3075
    	if ( SN095 == null ) return N095 != null; // AZBEANB2.3090
    	else return ! SN095.equals( N095 ); } // AZBEANB2.3105
    /** sql column name of N096 */ // AZBEANB2.3010
    public static final String snIsOutsideVendorApprovalRequired = "isOutsideVendorApprovalRequired"; // AZBEANB2.3025
    /** N096 */ // AZBEANB2.2020
    public Boolean getIsOutsideVendorApprovalRequired() { // AZBEANB2.2050
    	return N096; } // AZBEANB2.2080
    public void setIsOutsideVendorApprovalRequired( Boolean _N096 ) { // AZBEANB2.2110
    	N096 = _N096; } // AZBEANB2.2260
    /** whether N096 changed since read from db */ // AZBEANB2.3060
    public boolean isOutsideVendorApprovalRequiredChanged() { // AZBEANB2.3075
    	if ( SN096 == null ) return N096 != null; // AZBEANB2.3090
    	else return ! SN096.equals( N096 ); } // AZBEANB2.3105
    /** sql column name of N097 */ // AZBEANB2.3010
    public static final String snIsWorkOrdersForPoPricedSeparately = "isWorkOrdersForPoPricedSeparately"; // AZBEANB2.3025
    /** N097 */ // AZBEANB2.2020
    public Boolean getIsWorkOrdersForPoPricedSeparately() { // AZBEANB2.2050
    	return N097; } // AZBEANB2.2080
    public void setIsWorkOrdersForPoPricedSeparately( Boolean _N097 ) { // AZBEANB2.2110
    	N097 = _N097; } // AZBEANB2.2260
    /** whether N097 changed since read from db */ // AZBEANB2.3060
    public boolean isWorkOrdersForPoPricedSeparatelyChanged() { // AZBEANB2.3075
    	if ( SN097 == null ) return N097 != null; // AZBEANB2.3090
    	else return ! SN097.equals( N097 ); } // AZBEANB2.3105
    /** sql column name of N098 */ // AZBEANB2.3010
    public static final String snIsSendPriceConfirmation = "isSendPriceConfirmation"; // AZBEANB2.3025
    /** N098 */ // AZBEANB2.2020
    public Boolean getIsSendPriceConfirmation() { // AZBEANB2.2050
    	return N098; } // AZBEANB2.2080
    public void setIsSendPriceConfirmation( Boolean _N098 ) { // AZBEANB2.2110
    	N098 = _N098; } // AZBEANB2.2260
    /** whether N098 changed since read from db */ // AZBEANB2.3060
    public boolean isSendPriceConfirmationChanged() { // AZBEANB2.3075
    	if ( SN098 == null ) return N098 != null; // AZBEANB2.3090
    	else return ! SN098.equals( N098 ); } // AZBEANB2.3105
    /** sql column name of N099 */ // AZBEANB2.3010
    public static final String snCreditsToday = "creditsToday"; // AZBEANB2.3025
    /** N099 */ // AZBEANB2.2020
    public Double getCreditsToday() { // AZBEANB2.2050
    	return N099; } // AZBEANB2.2080
    public void setCreditsToday( Double _N099 ) { // AZBEANB2.2110
    	N099 = _N099; } // AZBEANB2.2260
    /** whether N099 changed since read from db */ // AZBEANB2.3060
    public boolean creditsTodayChanged() { // AZBEANB2.3075
    	if ( SN099 == null ) return N099 != null; // AZBEANB2.3090
    	else return ! SN099.equals( N099 ); } // AZBEANB2.3105
    /** sql column name of N100 */ // AZBEANB2.3010
    public static final String snCreditsPeriodToDate = "creditsPeriodToDate"; // AZBEANB2.3025
    /** N100 */ // AZBEANB2.2020
    public Double getCreditsPeriodToDate() { // AZBEANB2.2050
    	return N100; } // AZBEANB2.2080
    public void setCreditsPeriodToDate( Double _N100 ) { // AZBEANB2.2110
    	N100 = _N100; } // AZBEANB2.2260
    /** whether N100 changed since read from db */ // AZBEANB2.3060
    public boolean creditsPeriodToDateChanged() { // AZBEANB2.3075
    	if ( SN100 == null ) return N100 != null; // AZBEANB2.3090
    	else return ! SN100.equals( N100 ); } // AZBEANB2.3105
    /** sql column name of N101 */ // AZBEANB2.3010
    public static final String snCreditsQuarterToDate = "creditsQuarterToDate"; // AZBEANB2.3025
    /** N101 */ // AZBEANB2.2020
    public Double getCreditsQuarterToDate() { // AZBEANB2.2050
    	return N101; } // AZBEANB2.2080
    public void setCreditsQuarterToDate( Double _N101 ) { // AZBEANB2.2110
    	N101 = _N101; } // AZBEANB2.2260
    /** whether N101 changed since read from db */ // AZBEANB2.3060
    public boolean creditsQuarterToDateChanged() { // AZBEANB2.3075
    	if ( SN101 == null ) return N101 != null; // AZBEANB2.3090
    	else return ! SN101.equals( N101 ); } // AZBEANB2.3105
    /** sql column name of N102 */ // AZBEANB2.3010
    public static final String snCreditsYearToDate = "creditsYearToDate"; // AZBEANB2.3025
    /** N102 */ // AZBEANB2.2020
    public Double getCreditsYearToDate() { // AZBEANB2.2050
    	return N102; } // AZBEANB2.2080
    public void setCreditsYearToDate( Double _N102 ) { // AZBEANB2.2110
    	N102 = _N102; } // AZBEANB2.2260
    /** whether N102 changed since read from db */ // AZBEANB2.3060
    public boolean creditsYearToDateChanged() { // AZBEANB2.3075
    	if ( SN102 == null ) return N102 != null; // AZBEANB2.3090
    	else return ! SN102.equals( N102 ); } // AZBEANB2.3105
    /** sql column name of N103 */ // AZBEANB2.3010
    public static final String snCreditsLastYear = "creditsLastYear"; // AZBEANB2.3025
    /** N103 */ // AZBEANB2.2020
    public Double getCreditsLastYear() { // AZBEANB2.2050
    	return N103; } // AZBEANB2.2080
    public void setCreditsLastYear( Double _N103 ) { // AZBEANB2.2110
    	N103 = _N103; } // AZBEANB2.2260
    /** whether N103 changed since read from db */ // AZBEANB2.3060
    public boolean creditsLastYearChanged() { // AZBEANB2.3075
    	if ( SN103 == null ) return N103 != null; // AZBEANB2.3090
    	else return ! SN103.equals( N103 ); } // AZBEANB2.3105
    /** sql column name of N104 */ // AZBEANB2.3010
    public static final String snIsCreateOrderForEachOpItem = "isCreateOrderForEachOpItem"; // AZBEANB2.3025
    /** N104 */ // AZBEANB2.2020
    public Boolean getIsCreateOrderForEachOpItem() { // AZBEANB2.2050
    	return N104; } // AZBEANB2.2080
    public void setIsCreateOrderForEachOpItem( Boolean _N104 ) { // AZBEANB2.2110
    	N104 = _N104; } // AZBEANB2.2260
    /** whether N104 changed since read from db */ // AZBEANB2.3060
    public boolean isCreateOrderForEachOpItemChanged() { // AZBEANB2.3075
    	if ( SN104 == null ) return N104 != null; // AZBEANB2.3090
    	else return ! SN104.equals( N104 ); } // AZBEANB2.3105
    /** sql column name of N105 */ // AZBEANB2.3010
    public static final String snCustomerInvoiceMinimum = "customerInvoiceMinimum"; // AZBEANB2.3025
    /** N105 */ // AZBEANB2.2020
    public Double getCustomerInvoiceMinimum() { // AZBEANB2.2050
    	return N105; } // AZBEANB2.2080
    public void setCustomerInvoiceMinimum( Double _N105 ) { // AZBEANB2.2110
    	N105 = _N105; } // AZBEANB2.2260
    /** whether N105 changed since read from db */ // AZBEANB2.3060
    public boolean customerInvoiceMinimumChanged() { // AZBEANB2.3075
    	if ( SN105 == null ) return N105 != null; // AZBEANB2.3090
    	else return ! SN105.equals( N105 ); } // AZBEANB2.3105
    /** sql column name of N106 */ // AZBEANB2.3010
    public static final String snIsIgnoreMinimumsByDefault = "isIgnoreMinimumsByDefault"; // AZBEANB2.3025
    /** N106 */ // AZBEANB2.2020
    public Boolean getIsIgnoreMinimumsByDefault() { // AZBEANB2.2050
    	return N106; } // AZBEANB2.2080
    public void setIsIgnoreMinimumsByDefault( Boolean _N106 ) { // AZBEANB2.2110
    	N106 = _N106; } // AZBEANB2.2260
    /** whether N106 changed since read from db */ // AZBEANB2.3060
    public boolean isIgnoreMinimumsByDefaultChanged() { // AZBEANB2.3075
    	if ( SN106 == null ) return N106 != null; // AZBEANB2.3090
    	else return ! SN106.equals( N106 ); } // AZBEANB2.3105
    /** sql column name of N107 */ // AZBEANB2.3010
    public static final String snIsItemizedQuote = "isItemizedQuote"; // AZBEANB2.3025
    /** N107 */ // AZBEANB2.2020
    public Boolean getIsItemizedQuote() { // AZBEANB2.2050
    	return N107; } // AZBEANB2.2080
    public void setIsItemizedQuote( Boolean _N107 ) { // AZBEANB2.2110
    	N107 = _N107; } // AZBEANB2.2260
    /** whether N107 changed since read from db */ // AZBEANB2.3060
    public boolean isItemizedQuoteChanged() { // AZBEANB2.3075
    	if ( SN107 == null ) return N107 != null; // AZBEANB2.3090
    	else return ! SN107.equals( N107 ); } // AZBEANB2.3105
    /** sql column name of N108 */ // AZBEANB2.3010
    public static final String snIsOneInvoiceForAWorkOrder = "isOneInvoiceForAWorkOrder"; // AZBEANB2.3025
    /** N108 */ // AZBEANB2.2020
    public Boolean getIsOneInvoiceForAWorkOrder() { // AZBEANB2.2050
    	return N108; } // AZBEANB2.2080
    public void setIsOneInvoiceForAWorkOrder( Boolean _N108 ) { // AZBEANB2.2110
    	N108 = _N108; } // AZBEANB2.2260
    /** whether N108 changed since read from db */ // AZBEANB2.3060
    public boolean isOneInvoiceForAWorkOrderChanged() { // AZBEANB2.3075
    	if ( SN108 == null ) return N108 != null; // AZBEANB2.3090
    	else return ! SN108.equals( N108 ); } // AZBEANB2.3105
    /** sql column name of N109 */ // AZBEANB2.3010
    public static final String snIsOneInvoiceForAPurchaseOrder = "isOneInvoiceForAPurchaseOrder"; // AZBEANB2.3025
    /** N109 */ // AZBEANB2.2020
    public Boolean getIsOneInvoiceForAPurchaseOrder() { // AZBEANB2.2050
    	return N109; } // AZBEANB2.2080
    public void setIsOneInvoiceForAPurchaseOrder( Boolean _N109 ) { // AZBEANB2.2110
    	N109 = _N109; } // AZBEANB2.2260
    /** whether N109 changed since read from db */ // AZBEANB2.3060
    public boolean isOneInvoiceForAPurchaseOrderChanged() { // AZBEANB2.3075
    	if ( SN109 == null ) return N109 != null; // AZBEANB2.3090
    	else return ! SN109.equals( N109 ); } // AZBEANB2.3105
    /** sql column name of N110 */ // AZBEANB2.3010
    public static final String snQuoteFollowUpDays = "quoteFollowUpDays"; // AZBEANB2.3025
    /** N110 */ // AZBEANB2.2020
    public Integer getQuoteFollowUpDays() { // AZBEANB2.2050
    	return N110; } // AZBEANB2.2080
    public void setQuoteFollowUpDays( Integer _N110 ) { // AZBEANB2.2110
    	N110 = _N110; } // AZBEANB2.2260
    /** whether N110 changed since read from db */ // AZBEANB2.3060
    public boolean quoteFollowUpDaysChanged() { // AZBEANB2.3075
    	if ( SN110 == null ) return N110 != null; // AZBEANB2.3090
    	else return ! SN110.equals( N110 ); } // AZBEANB2.3105
    /** sql column name of N111 */ // AZBEANB2.3010
    public static final String snIsControlIdApplies = "isControlIdApplies"; // AZBEANB2.3025
    /** N111 */ // AZBEANB2.2020
    public Boolean getIsControlIdApplies() { // AZBEANB2.2050
    	return N111; } // AZBEANB2.2080
    public void setIsControlIdApplies( Boolean _N111 ) { // AZBEANB2.2110
    	N111 = _N111; } // AZBEANB2.2260
    /** whether N111 changed since read from db */ // AZBEANB2.3060
    public boolean isControlIdAppliesChanged() { // AZBEANB2.3075
    	if ( SN111 == null ) return N111 != null; // AZBEANB2.3090
    	else return ! SN111.equals( N111 ); } // AZBEANB2.3105
    /** sql column name of N112 */ // AZBEANB2.3010
    public static final String snIsPrintBarcodeOnInvoice = "isPrintBarcodeOnInvoice"; // AZBEANB2.3025
    /** N112 */ // AZBEANB2.2020
    public Boolean getIsPrintBarcodeOnInvoice() { // AZBEANB2.2050
    	return N112; } // AZBEANB2.2080
    public void setIsPrintBarcodeOnInvoice( Boolean _N112 ) { // AZBEANB2.2110
    	N112 = _N112; } // AZBEANB2.2260
    /** whether N112 changed since read from db */ // AZBEANB2.3060
    public boolean isPrintBarcodeOnInvoiceChanged() { // AZBEANB2.3075
    	if ( SN112 == null ) return N112 != null; // AZBEANB2.3090
    	else return ! SN112.equals( N112 ); } // AZBEANB2.3105
    /** sql column name of N113 */ // AZBEANB2.3010
    public static final String snIsControlledUnclassifiedInformation = "isControlledUnclassifiedInformation"; // AZBEANB2.3025
    /** N113 */ // AZBEANB2.2020
    public Boolean getIsControlledUnclassifiedInformation() { // AZBEANB2.2050
    	return N113; } // AZBEANB2.2080
    public void setIsControlledUnclassifiedInformation( Boolean _N113 ) { // AZBEANB2.2110
    	N113 = _N113; } // AZBEANB2.2260
    /** whether N113 changed since read from db */ // AZBEANB2.3060
    public boolean isControlledUnclassifiedInformationChanged() { // AZBEANB2.3075
    	if ( SN113 == null ) return N113 != null; // AZBEANB2.3090
    	else return ! SN113.equals( N113 ); } // AZBEANB2.3105
    /** sql column name of N114 */ // AZBEANB2.3010
    public static final String snIsQuoteShowsNonSurchargeSubtotal = "isQuoteShowsNonSurchargeSubtotal"; // AZBEANB2.3025
    /** N114 */ // AZBEANB2.2020
    public Boolean getIsQuoteShowsNonSurchargeSubtotal() { // AZBEANB2.2050
    	return N114; } // AZBEANB2.2080
    public void setIsQuoteShowsNonSurchargeSubtotal( Boolean _N114 ) { // AZBEANB2.2110
    	N114 = _N114; } // AZBEANB2.2260
    /** whether N114 changed since read from db */ // AZBEANB2.3060
    public boolean isQuoteShowsNonSurchargeSubtotalChanged() { // AZBEANB2.3075
    	if ( SN114 == null ) return N114 != null; // AZBEANB2.3090
    	else return ! SN114.equals( N114 ); } // AZBEANB2.3105
    /** sql column name of N115 */ // AZBEANB2.3010
    public static final String snIsLotControl = "isLotControl"; // AZBEANB2.3025
    /** N115 */ // AZBEANB2.2020
    public Boolean getIsLotControl() { // AZBEANB2.2050
    	return N115; } // AZBEANB2.2080
    public void setIsLotControl( Boolean _N115 ) { // AZBEANB2.2110
    	N115 = _N115; } // AZBEANB2.2260
    /** whether N115 changed since read from db */ // AZBEANB2.3060
    public boolean isLotControlChanged() { // AZBEANB2.3075
    	if ( SN115 == null ) return N115 != null; // AZBEANB2.3090
    	else return ! SN115.equals( N115 ); } // AZBEANB2.3105
    /** sql column name of N116 */ // AZBEANB2.3010
    public static final String snIsSkipQualityReview = "isSkipQualityReview"; // AZBEANB2.3025
    /** N116 */ // AZBEANB2.2020
    public Boolean getIsSkipQualityReview() { // AZBEANB2.2050
    	return N116; } // AZBEANB2.2080
    public void setIsSkipQualityReview( Boolean _N116 ) { // AZBEANB2.2110
    	N116 = _N116; } // AZBEANB2.2260
    /** whether N116 changed since read from db */ // AZBEANB2.3060
    public boolean isSkipQualityReviewChanged() { // AZBEANB2.3075
    	if ( SN116 == null ) return N116 != null; // AZBEANB2.3090
    	else return ! SN116.equals( N116 ); } // AZBEANB2.3105
    /** sql column name of N117 */ // AZBEANB2.3010
    public static final String snIsSkipContractReview = "isSkipContractReview"; // AZBEANB2.3025
    /** N117 */ // AZBEANB2.2020
    public Boolean getIsSkipContractReview() { // AZBEANB2.2050
    	return N117; } // AZBEANB2.2080
    public void setIsSkipContractReview( Boolean _N117 ) { // AZBEANB2.2110
    	N117 = _N117; } // AZBEANB2.2260
    /** whether N117 changed since read from db */ // AZBEANB2.3060
    public boolean isSkipContractReviewChanged() { // AZBEANB2.3075
    	if ( SN117 == null ) return N117 != null; // AZBEANB2.3090
    	else return ! SN117.equals( N117 ); } // AZBEANB2.3105
    /** sql column name of N118 */ // AZBEANB2.3010
    public static final String snIsGroupedInvoice = "isGroupedInvoice"; // AZBEANB2.3025
    /** N118 */ // AZBEANB2.2020
    public Boolean getIsGroupedInvoice() { // AZBEANB2.2050
    	return N118; } // AZBEANB2.2080
    public void setIsGroupedInvoice( Boolean _N118 ) { // AZBEANB2.2110
    	N118 = _N118; } // AZBEANB2.2260
    /** whether N118 changed since read from db */ // AZBEANB2.3060
    public boolean isGroupedInvoiceChanged() { // AZBEANB2.3075
    	if ( SN118 == null ) return N118 != null; // AZBEANB2.3090
    	else return ! SN118.equals( N118 ); } // AZBEANB2.3105
    /** sql column name of N119 */ // AZBEANB2.3010
    public static final String snIsDoNotEtch = "isDoNotEtch"; // AZBEANB2.3025
    /** N119 */ // AZBEANB2.2020
    public Boolean getIsDoNotEtch() { // AZBEANB2.2050
    	return N119; } // AZBEANB2.2080
    public void setIsDoNotEtch( Boolean _N119 ) { // AZBEANB2.2110
    	N119 = _N119; } // AZBEANB2.2260
    /** whether N119 changed since read from db */ // AZBEANB2.3060
    public boolean isDoNotEtchChanged() { // AZBEANB2.3075
    	if ( SN119 == null ) return N119 != null; // AZBEANB2.3090
    	else return ! SN119.equals( N119 ); } // AZBEANB2.3105
    /** sql column name of N120 */ // AZBEANB2.3010
    public static final String snIsBatchInvoice = "isBatchInvoice"; // AZBEANB2.3025
    /** N120 */ // AZBEANB2.2020
    public Boolean getIsBatchInvoice() { // AZBEANB2.2050
    	return N120; } // AZBEANB2.2080
    public void setIsBatchInvoice( Boolean _N120 ) { // AZBEANB2.2110
    	N120 = _N120; } // AZBEANB2.2260
    /** whether N120 changed since read from db */ // AZBEANB2.3060
    public boolean isBatchInvoiceChanged() { // AZBEANB2.3075
    	if ( SN120 == null ) return N120 != null; // AZBEANB2.3090
    	else return ! SN120.equals( N120 ); } // AZBEANB2.3105
    /** sql column name of N121 */ // AZBEANB2.3010
    public static final String snIsCertificationSignOff = "isCertificationSignOff"; // AZBEANB2.3025
    /** N121 */ // AZBEANB2.2020
    public Boolean getIsCertificationSignOff() { // AZBEANB2.2050
    	return N121; } // AZBEANB2.2080
    public void setIsCertificationSignOff( Boolean _N121 ) { // AZBEANB2.2110
    	N121 = _N121; } // AZBEANB2.2260
    /** whether N121 changed since read from db */ // AZBEANB2.3060
    public boolean isCertificationSignOffChanged() { // AZBEANB2.3075
    	if ( SN121 == null ) return N121 != null; // AZBEANB2.3090
    	else return ! SN121.equals( N121 ); } // AZBEANB2.3105
    /** sql column name of N122 */ // AZBEANB2.3010
    public static final String snIsRequireThickness = "isRequireThickness"; // AZBEANB2.3025
    /** N122 */ // AZBEANB2.2020
    public Boolean getIsRequireThickness() { // AZBEANB2.2050
    	return N122; } // AZBEANB2.2080
    public void setIsRequireThickness( Boolean _N122 ) { // AZBEANB2.2110
    	N122 = _N122; } // AZBEANB2.2260
    /** whether N122 changed since read from db */ // AZBEANB2.3060
    public boolean isRequireThicknessChanged() { // AZBEANB2.3075
    	if ( SN122 == null ) return N122 != null; // AZBEANB2.3090
    	else return ! SN122.equals( N122 ); } // AZBEANB2.3105
    /** sql column name of N123 */ // AZBEANB2.3010
    public static final String snIgnorePartsQuotedForDays = "ignorePartsQuotedForDays"; // AZBEANB2.3025
    /** N123 */ // AZBEANB2.2020
    public Integer getIgnorePartsQuotedForDays() { // AZBEANB2.2050
    	return N123; } // AZBEANB2.2080
    public void setIgnorePartsQuotedForDays( Integer _N123 ) { // AZBEANB2.2110
    	N123 = _N123; } // AZBEANB2.2260
    /** whether N123 changed since read from db */ // AZBEANB2.3060
    public boolean ignorePartsQuotedForDaysChanged() { // AZBEANB2.3075
    	if ( SN123 == null ) return N123 != null; // AZBEANB2.3090
    	else return ! SN123.equals( N123 ); } // AZBEANB2.3105
    /** sql column name of N124 */ // AZBEANB2.3010
    public static final String snIsHideWasteTreatment = "isHideWasteTreatment"; // AZBEANB2.3025
    /** N124 */ // AZBEANB2.2020
    public Boolean getIsHideWasteTreatment() { // AZBEANB2.2050
    	return N124; } // AZBEANB2.2080
    public void setIsHideWasteTreatment( Boolean _N124 ) { // AZBEANB2.2110
    	N124 = _N124; } // AZBEANB2.2260
    /** whether N124 changed since read from db */ // AZBEANB2.3060
    public boolean isHideWasteTreatmentChanged() { // AZBEANB2.3075
    	if ( SN124 == null ) return N124 != null; // AZBEANB2.3090
    	else return ! SN124.equals( N124 ); } // AZBEANB2.3105
    /** sql column name of N125 */ // AZBEANB2.3010
    public static final String snIsDisplayMrb = "isDisplayMrb"; // AZBEANB2.3025
    /** N125 */ // AZBEANB2.2020
    public Boolean getIsDisplayMrb() { // AZBEANB2.2050
    	return N125; } // AZBEANB2.2080
    public void setIsDisplayMrb( Boolean _N125 ) { // AZBEANB2.2110
    	N125 = _N125; } // AZBEANB2.2260
    /** whether N125 changed since read from db */ // AZBEANB2.3060
    public boolean isDisplayMrbChanged() { // AZBEANB2.3075
    	if ( SN125 == null ) return N125 != null; // AZBEANB2.3090
    	else return ! SN125.equals( N125 ); } // AZBEANB2.3105
    /** sql column name of N126 */ // AZBEANB2.3010
    public static final String snIsSurchargeSet = "isSurchargeSet"; // AZBEANB2.3025
    /** N126 */ // AZBEANB2.2020
    public Boolean getIsSurchargeSet() { // AZBEANB2.2050
    	return N126; } // AZBEANB2.2080
    public void setIsSurchargeSet( Boolean _N126 ) { // AZBEANB2.2110
    	N126 = _N126; } // AZBEANB2.2260
    /** whether N126 changed since read from db */ // AZBEANB2.3060
    public boolean isSurchargeSetChanged() { // AZBEANB2.3075
    	if ( SN126 == null ) return N126 != null; // AZBEANB2.3090
    	else return ! SN126.equals( N126 ); } // AZBEANB2.3105
    /** sql column name of N127 */ // AZBEANB2.3010
    public static final String snIsNoPriceOk = "isNoPriceOk"; // AZBEANB2.3025
    /** N127 */ // AZBEANB2.2020
    public Boolean getIsNoPriceOk() { // AZBEANB2.2050
    	return N127; } // AZBEANB2.2080
    public void setIsNoPriceOk( Boolean _N127 ) { // AZBEANB2.2110
    	N127 = _N127; } // AZBEANB2.2260
    /** whether N127 changed since read from db */ // AZBEANB2.3060
    public boolean isNoPriceOkChanged() { // AZBEANB2.3075
    	if ( SN127 == null ) return N127 != null; // AZBEANB2.3090
    	else return ! SN127.equals( N127 ); } // AZBEANB2.3105
    /** sql column name of N128 */ // AZBEANB2.3010
    public static final String snIsAllowWoItemList = "isAllowWoItemList"; // AZBEANB2.3025
    /** N128 */ // AZBEANB2.2020
    public Boolean getIsAllowWoItemList() { // AZBEANB2.2050
    	return N128; } // AZBEANB2.2080
    public void setIsAllowWoItemList( Boolean _N128 ) { // AZBEANB2.2110
    	N128 = _N128; } // AZBEANB2.2260
    /** whether N128 changed since read from db */ // AZBEANB2.3060
    public boolean isAllowWoItemListChanged() { // AZBEANB2.3075
    	if ( SN128 == null ) return N128 != null; // AZBEANB2.3090
    	else return ! SN128.equals( N128 ); } // AZBEANB2.3105
    /** sql column name of N129 */ // AZBEANB2.3010
    public static final String snIsQualityHold = "isQualityHold"; // AZBEANB2.3025
    /** N129 */ // AZBEANB2.2020
    public Boolean getIsQualityHold() { // AZBEANB2.2050
    	return N129; } // AZBEANB2.2080
    public void setIsQualityHold( Boolean _N129 ) { // AZBEANB2.2110
    	N129 = _N129; } // AZBEANB2.2260
    /** whether N129 changed since read from db */ // AZBEANB2.3060
    public boolean isQualityHoldChanged() { // AZBEANB2.3075
    	if ( SN129 == null ) return N129 != null; // AZBEANB2.3090
    	else return ! SN129.equals( N129 ); } // AZBEANB2.3105
    /** sql column name of N130 */ // AZBEANB2.3010
    public static final String snIsCreditHold = "isCreditHold"; // AZBEANB2.3025
    /** N130 */ // AZBEANB2.2020
    public Boolean getIsCreditHold() { // AZBEANB2.2050
    	return N130; } // AZBEANB2.2080
    public void setIsCreditHold( Boolean _N130 ) { // AZBEANB2.2110
    	N130 = _N130; } // AZBEANB2.2260
    /** whether N130 changed since read from db */ // AZBEANB2.3060
    public boolean isCreditHoldChanged() { // AZBEANB2.3075
    	if ( SN130 == null ) return N130 != null; // AZBEANB2.3090
    	else return ! SN130.equals( N130 ); } // AZBEANB2.3105
    /** sql column name of N131 */ // AZBEANB2.3010
    public static final String snIsOrderEntryHold = "isOrderEntryHold"; // AZBEANB2.3025
    /** N131 */ // AZBEANB2.2020
    public Boolean getIsOrderEntryHold() { // AZBEANB2.2050
    	return N131; } // AZBEANB2.2080
    public void setIsOrderEntryHold( Boolean _N131 ) { // AZBEANB2.2110
    	N131 = _N131; } // AZBEANB2.2260
    /** whether N131 changed since read from db */ // AZBEANB2.3060
    public boolean isOrderEntryHoldChanged() { // AZBEANB2.3075
    	if ( SN131 == null ) return N131 != null; // AZBEANB2.3090
    	else return ! SN131.equals( N131 ); } // AZBEANB2.3105
    /** sql column name of N132 */ // AZBEANB2.3010
    public static final String snIsShippingHold = "isShippingHold"; // AZBEANB2.3025
    /** N132 */ // AZBEANB2.2020
    public Boolean getIsShippingHold() { // AZBEANB2.2050
    	return N132; } // AZBEANB2.2080
    public void setIsShippingHold( Boolean _N132 ) { // AZBEANB2.2110
    	N132 = _N132; } // AZBEANB2.2260
    /** whether N132 changed since read from db */ // AZBEANB2.3060
    public boolean isShippingHoldChanged() { // AZBEANB2.3075
    	if ( SN132 == null ) return N132 != null; // AZBEANB2.3090
    	else return ! SN132.equals( N132 ); } // AZBEANB2.3105
    /** sql column name of N133 */ // AZBEANB2.3010
    public static final String snIsAutoCreditHold = "isAutoCreditHold"; // AZBEANB2.3025
    /** N133 */ // AZBEANB2.2020
    public Boolean getIsAutoCreditHold() { // AZBEANB2.2050
    	return N133; } // AZBEANB2.2080
    public void setIsAutoCreditHold( Boolean _N133 ) { // AZBEANB2.2110
    	N133 = _N133; } // AZBEANB2.2260
    /** whether N133 changed since read from db */ // AZBEANB2.3060
    public boolean isAutoCreditHoldChanged() { // AZBEANB2.3075
    	if ( SN133 == null ) return N133 != null; // AZBEANB2.3090
    	else return ! SN133.equals( N133 ); } // AZBEANB2.3105
    /** sql column name of N134 */ // AZBEANB2.3010
    public static final String snIsSendTerms = "isSendTerms"; // AZBEANB2.3025
    /** N134 */ // AZBEANB2.2020
    public Boolean getIsSendTerms() { // AZBEANB2.2050
    	return N134; } // AZBEANB2.2080
    public void setIsSendTerms( Boolean _N134 ) { // AZBEANB2.2110
    	N134 = _N134; } // AZBEANB2.2260
    /** whether N134 changed since read from db */ // AZBEANB2.3060
    public boolean isSendTermsChanged() { // AZBEANB2.3075
    	if ( SN134 == null ) return N134 != null; // AZBEANB2.3090
    	else return ! SN134.equals( N134 ); } // AZBEANB2.3105
    /** sql column name of N135 */ // AZBEANB2.3010
    public static final String snIsPoRequired = "isPoRequired"; // AZBEANB2.3025
    /** N135 */ // AZBEANB2.2020
    public Boolean getIsPoRequired() { // AZBEANB2.2050
    	return N135; } // AZBEANB2.2080
    public void setIsPoRequired( Boolean _N135 ) { // AZBEANB2.2110
    	N135 = _N135; } // AZBEANB2.2260
    /** whether N135 changed since read from db */ // AZBEANB2.3060
    public boolean isPoRequiredChanged() { // AZBEANB2.3075
    	if ( SN135 == null ) return N135 != null; // AZBEANB2.3090
    	else return ! SN135.equals( N135 ); } // AZBEANB2.3105
    /** sql column name of N136 */ // AZBEANB2.3010
    public static final String snIsInvoice = "isInvoice"; // AZBEANB2.3025
    /** N136 */ // AZBEANB2.2020
    public Boolean getIsInvoice() { // AZBEANB2.2050
    	return N136; } // AZBEANB2.2080
    public void setIsInvoice( Boolean _N136 ) { // AZBEANB2.2110
    	N136 = _N136; } // AZBEANB2.2260
    /** whether N136 changed since read from db */ // AZBEANB2.3060
    public boolean isInvoiceChanged() { // AZBEANB2.3075
    	if ( SN136 == null ) return N136 != null; // AZBEANB2.3090
    	else return ! SN136.equals( N136 ); } // AZBEANB2.3105
    /** sql column name of N137 */ // AZBEANB2.3010
    public static final String snIsStatements = "isStatements"; // AZBEANB2.3025
    /** N137 */ // AZBEANB2.2020
    public Boolean getIsStatements() { // AZBEANB2.2050
    	return N137; } // AZBEANB2.2080
    public void setIsStatements( Boolean _N137 ) { // AZBEANB2.2110
    	N137 = _N137; } // AZBEANB2.2260
    /** whether N137 changed since read from db */ // AZBEANB2.3060
    public boolean isStatementsChanged() { // AZBEANB2.3075
    	if ( SN137 == null ) return N137 != null; // AZBEANB2.3090
    	else return ! SN137.equals( N137 ); } // AZBEANB2.3105
    /** sql column name of N138 */ // AZBEANB2.3010
    public static final String snIsIncreasePrices = "isIncreasePrices"; // AZBEANB2.3025
    /** N138 */ // AZBEANB2.2020
    public Boolean getIsIncreasePrices() { // AZBEANB2.2050
    	return N138; } // AZBEANB2.2080
    public void setIsIncreasePrices( Boolean _N138 ) { // AZBEANB2.2110
    	N138 = _N138; } // AZBEANB2.2260
    /** whether N138 changed since read from db */ // AZBEANB2.3060
    public boolean isIncreasePricesChanged() { // AZBEANB2.3075
    	if ( SN138 == null ) return N138 != null; // AZBEANB2.3090
    	else return ! SN138.equals( N138 ); } // AZBEANB2.3105
    /** sql column name of N139 */ // AZBEANB2.3010
    public static final String snIsChargeForCerts = "isChargeForCerts"; // AZBEANB2.3025
    /** N139 */ // AZBEANB2.2020
    public Boolean getIsChargeForCerts() { // AZBEANB2.2050
    	return N139; } // AZBEANB2.2080
    public void setIsChargeForCerts( Boolean _N139 ) { // AZBEANB2.2110
    	N139 = _N139; } // AZBEANB2.2260
    /** whether N139 changed since read from db */ // AZBEANB2.3060
    public boolean isChargeForCertsChanged() { // AZBEANB2.3075
    	if ( SN139 == null ) return N139 != null; // AZBEANB2.3090
    	else return ! SN139.equals( N139 ); } // AZBEANB2.3105
    /** sql column name of N140 */ // AZBEANB2.3010
    public static final String snMinimumBilling = "minimumBilling"; // AZBEANB2.3025
    /** N140 */ // AZBEANB2.2020
    public Double getMinimumBilling() { // AZBEANB2.2050
    	return N140; } // AZBEANB2.2080
    public void setMinimumBilling( Double _N140 ) { // AZBEANB2.2110
    	N140 = _N140; } // AZBEANB2.2260
    /** whether N140 changed since read from db */ // AZBEANB2.3060
    public boolean minimumBillingChanged() { // AZBEANB2.3075
    	if ( SN140 == null ) return N140 != null; // AZBEANB2.3090
    	else return ! SN140.equals( N140 ); } // AZBEANB2.3105
    /** sql column name of N141 */ // AZBEANB2.3010
    public static final String snIsSalesCommission = "isSalesCommission"; // AZBEANB2.3025
    /** N141 */ // AZBEANB2.2020
    public Boolean getIsSalesCommission() { // AZBEANB2.2050
    	return N141; } // AZBEANB2.2080
    public void setIsSalesCommission( Boolean _N141 ) { // AZBEANB2.2110
    	N141 = _N141; } // AZBEANB2.2260
    /** whether N141 changed since read from db */ // AZBEANB2.3060
    public boolean isSalesCommissionChanged() { // AZBEANB2.3075
    	if ( SN141 == null ) return N141 != null; // AZBEANB2.3090
    	else return ! SN141.equals( N141 ); } // AZBEANB2.3105
    /** sql column name of N142 */ // AZBEANB2.3010
    public static final String snIsSalesTerritorySplit = "isSalesTerritorySplit"; // AZBEANB2.3025
    /** N142 */ // AZBEANB2.2020
    public Boolean getIsSalesTerritorySplit() { // AZBEANB2.2050
    	return N142; } // AZBEANB2.2080
    public void setIsSalesTerritorySplit( Boolean _N142 ) { // AZBEANB2.2110
    	N142 = _N142; } // AZBEANB2.2260
    /** whether N142 changed since read from db */ // AZBEANB2.3060
    public boolean isSalesTerritorySplitChanged() { // AZBEANB2.3075
    	if ( SN142 == null ) return N142 != null; // AZBEANB2.3090
    	else return ! SN142.equals( N142 ); } // AZBEANB2.3105
    /** sql column name of N143 */ // AZBEANB2.3010
    public static final String snIsCountAtReceiving = "isCountAtReceiving"; // AZBEANB2.3025
    /** N143 */ // AZBEANB2.2020
    public Boolean getIsCountAtReceiving() { // AZBEANB2.2050
    	return N143; } // AZBEANB2.2080
    public void setIsCountAtReceiving( Boolean _N143 ) { // AZBEANB2.2110
    	N143 = _N143; } // AZBEANB2.2260
    /** whether N143 changed since read from db */ // AZBEANB2.3060
    public boolean isCountAtReceivingChanged() { // AZBEANB2.3075
    	if ( SN143 == null ) return N143 != null; // AZBEANB2.3090
    	else return ! SN143.equals( N143 ); } // AZBEANB2.3105
    /** sql column name of N144 */ // AZBEANB2.3010
    public static final String snIsCountAtShipping = "isCountAtShipping"; // AZBEANB2.3025
    /** N144 */ // AZBEANB2.2020
    public Boolean getIsCountAtShipping() { // AZBEANB2.2050
    	return N144; } // AZBEANB2.2080
    public void setIsCountAtShipping( Boolean _N144 ) { // AZBEANB2.2110
    	N144 = _N144; } // AZBEANB2.2260
    /** whether N144 changed since read from db */ // AZBEANB2.3060
    public boolean isCountAtShippingChanged() { // AZBEANB2.3075
    	if ( SN144 == null ) return N144 != null; // AZBEANB2.3090
    	else return ! SN144.equals( N144 ); } // AZBEANB2.3105
    /** sql column name of N145 */ // AZBEANB2.3010
    public static final String snHtSampleSize = "htSampleSize"; // AZBEANB2.3025
    /** N145 */ // AZBEANB2.2020
    public Integer getHtSampleSize() { // AZBEANB2.2050
    	return N145; } // AZBEANB2.2080
    public void setHtSampleSize( Integer _N145 ) { // AZBEANB2.2110
    	N145 = _N145; } // AZBEANB2.2260
    /** whether N145 changed since read from db */ // AZBEANB2.3060
    public boolean htSampleSizeChanged() { // AZBEANB2.3075
    	if ( SN145 == null ) return N145 != null; // AZBEANB2.3090
    	else return ! SN145.equals( N145 ); } // AZBEANB2.3105
    /** sql column name of N146 */ // AZBEANB2.3010
    public static final String snZincSampleSize = "zincSampleSize"; // AZBEANB2.3025
    /** N146 */ // AZBEANB2.2020
    public Integer getZincSampleSize() { // AZBEANB2.2050
    	return N146; } // AZBEANB2.2080
    public void setZincSampleSize( Integer _N146 ) { // AZBEANB2.2110
    	N146 = _N146; } // AZBEANB2.2260
    /** whether N146 changed since read from db */ // AZBEANB2.3060
    public boolean zincSampleSizeChanged() { // AZBEANB2.3075
    	if ( SN146 == null ) return N146 != null; // AZBEANB2.3090
    	else return ! SN146.equals( N146 ); } // AZBEANB2.3105
    /** sql column name of N147 */ // AZBEANB2.3010
    public static final String snIsSendSamples = "isSendSamples"; // AZBEANB2.3025
    /** N147 */ // AZBEANB2.2020
    public Boolean getIsSendSamples() { // AZBEANB2.2050
    	return N147; } // AZBEANB2.2080
    public void setIsSendSamples( Boolean _N147 ) { // AZBEANB2.2110
    	N147 = _N147; } // AZBEANB2.2260
    /** whether N147 changed since read from db */ // AZBEANB2.3060
    public boolean isSendSamplesChanged() { // AZBEANB2.3075
    	if ( SN147 == null ) return N147 != null; // AZBEANB2.3090
    	else return ! SN147.equals( N147 ); } // AZBEANB2.3105
    /** sql column name of N148 */ // AZBEANB2.3010
    public static final String snIsSendMounts = "isSendMounts"; // AZBEANB2.3025
    /** N148 */ // AZBEANB2.2020
    public Boolean getIsSendMounts() { // AZBEANB2.2050
    	return N148; } // AZBEANB2.2080
    public void setIsSendMounts( Boolean _N148 ) { // AZBEANB2.2110
    	N148 = _N148; } // AZBEANB2.2260
    /** whether N148 changed since read from db */ // AZBEANB2.3060
    public boolean isSendMountsChanged() { // AZBEANB2.3075
    	if ( SN148 == null ) return N148 != null; // AZBEANB2.3090
    	else return ! SN148.equals( N148 ); } // AZBEANB2.3105
    /** sql column name of N149 */ // AZBEANB2.3010
    public static final String snIsDefaultDefectsAtOe = "isDefaultDefectsAtOe"; // AZBEANB2.3025
    /** N149 */ // AZBEANB2.2020
    public Boolean getIsDefaultDefectsAtOe() { // AZBEANB2.2050
    	return N149; } // AZBEANB2.2080
    public void setIsDefaultDefectsAtOe( Boolean _N149 ) { // AZBEANB2.2110
    	N149 = _N149; } // AZBEANB2.2260
    /** whether N149 changed since read from db */ // AZBEANB2.3060
    public boolean isDefaultDefectsAtOeChanged() { // AZBEANB2.3075
    	if ( SN149 == null ) return N149 != null; // AZBEANB2.3090
    	else return ! SN149.equals( N149 ); } // AZBEANB2.3105
    /** sql column name of N150 */ // AZBEANB2.3010
    public static final String snSurchargeEffectiveDate = "surchargeEffectiveDate"; // AZBEANB2.3025
    /** N150 */ // AZBEANB2.2020
    public java.sql.Date getSurchargeEffectiveDate() { // AZBEANB2.2050
    	return N150; } // AZBEANB2.2080
    public void setSurchargeEffectiveDate( java.sql.Date _N150 ) { // AZBEANB2.2110
    	N150 = _N150; } // AZBEANB2.2260
    /** whether N150 changed since read from db */ // AZBEANB2.3060
    public boolean surchargeEffectiveDateChanged() { // AZBEANB2.3075
    	if ( SN150 == null ) return N150 != null; // AZBEANB2.3090
    	else return ! SN150.equals( N150 ); } // AZBEANB2.3105
    /** sql column name of N151 */ // AZBEANB2.3010
    public static final String snCreditHoldDate = "creditHoldDate"; // AZBEANB2.3025
    /** N151 */ // AZBEANB2.2020
    public java.sql.Date getCreditHoldDate() { // AZBEANB2.2050
    	return N151; } // AZBEANB2.2080
    public void setCreditHoldDate( java.sql.Date _N151 ) { // AZBEANB2.2110
    	N151 = _N151; } // AZBEANB2.2260
    /** whether N151 changed since read from db */ // AZBEANB2.3060
    public boolean creditHoldDateChanged() { // AZBEANB2.3075
    	if ( SN151 == null ) return N151 != null; // AZBEANB2.3090
    	else return ! SN151.equals( N151 ); } // AZBEANB2.3105
    /** sql column name of N152 */ // AZBEANB2.3010
    public static final String snPriceIncreaseEffectiveDate = "priceIncreaseEffectiveDate"; // AZBEANB2.3025
    /** N152 */ // AZBEANB2.2020
    public java.sql.Date getPriceIncreaseEffectiveDate() { // AZBEANB2.2050
    	return N152; } // AZBEANB2.2080
    public void setPriceIncreaseEffectiveDate( java.sql.Date _N152 ) { // AZBEANB2.2110
    	N152 = _N152; } // AZBEANB2.2260
    /** whether N152 changed since read from db */ // AZBEANB2.3060
    public boolean priceIncreaseEffectiveDateChanged() { // AZBEANB2.3075
    	if ( SN152 == null ) return N152 != null; // AZBEANB2.3090
    	else return ! SN152.equals( N152 ); } // AZBEANB2.3105
    /** sql column name of N153 */ // AZBEANB2.3010
    public static final String snIsExecutePriceIncrease = "isExecutePriceIncrease"; // AZBEANB2.3025
    /** N153 */ // AZBEANB2.2020
    public Boolean getIsExecutePriceIncrease() { // AZBEANB2.2050
    	return N153; } // AZBEANB2.2080
    public void setIsExecutePriceIncrease( Boolean _N153 ) { // AZBEANB2.2110
    	N153 = _N153; } // AZBEANB2.2260
    /** whether N153 changed since read from db */ // AZBEANB2.3060
    public boolean isExecutePriceIncreaseChanged() { // AZBEANB2.3075
    	if ( SN153 == null ) return N153 != null; // AZBEANB2.3090
    	else return ! SN153.equals( N153 ); } // AZBEANB2.3105
    /** sql column name of N154 */ // AZBEANB2.3010
    public static final String snIsChangeTechniquePrices = "isChangeTechniquePrices"; // AZBEANB2.3025
    /** N154 */ // AZBEANB2.2020
    public Boolean getIsChangeTechniquePrices() { // AZBEANB2.2050
    	return N154; } // AZBEANB2.2080
    public void setIsChangeTechniquePrices( Boolean _N154 ) { // AZBEANB2.2110
    	N154 = _N154; } // AZBEANB2.2260
    /** whether N154 changed since read from db */ // AZBEANB2.3060
    public boolean isChangeTechniquePricesChanged() { // AZBEANB2.3075
    	if ( SN154 == null ) return N154 != null; // AZBEANB2.3090
    	else return ! SN154.equals( N154 ); } // AZBEANB2.3105
    /** sql column name of N155 */ // AZBEANB2.3010
    public static final String snIsReturnScrapToCustomer = "isReturnScrapToCustomer"; // AZBEANB2.3025
    /** N155 */ // AZBEANB2.2020
    public Boolean getIsReturnScrapToCustomer() { // AZBEANB2.2050
    	return N155; } // AZBEANB2.2080
    public void setIsReturnScrapToCustomer( Boolean _N155 ) { // AZBEANB2.2110
    	N155 = _N155; } // AZBEANB2.2260
    /** whether N155 changed since read from db */ // AZBEANB2.3060
    public boolean isReturnScrapToCustomerChanged() { // AZBEANB2.3075
    	if ( SN155 == null ) return N155 != null; // AZBEANB2.3090
    	else return ! SN155.equals( N155 ); } // AZBEANB2.3105
    /** sql column name of N156 */ // AZBEANB2.3010
    public static final String snIsReturnScrapToManufacturer = "isReturnScrapToManufacturer"; // AZBEANB2.3025
    /** N156 */ // AZBEANB2.2020
    public Boolean getIsReturnScrapToManufacturer() { // AZBEANB2.2050
    	return N156; } // AZBEANB2.2080
    public void setIsReturnScrapToManufacturer( Boolean _N156 ) { // AZBEANB2.2110
    	N156 = _N156; } // AZBEANB2.2260
    /** whether N156 changed since read from db */ // AZBEANB2.3060
    public boolean isReturnScrapToManufacturerChanged() { // AZBEANB2.3075
    	if ( SN156 == null ) return N156 != null; // AZBEANB2.3090
    	else return ! SN156.equals( N156 ); } // AZBEANB2.3105
    /** sql column name of N157 */ // AZBEANB2.3010
    public static final String snIsDisposeOfScrap = "isDisposeOfScrap"; // AZBEANB2.3025
    /** N157 */ // AZBEANB2.2020
    public Boolean getIsDisposeOfScrap() { // AZBEANB2.2050
    	return N157; } // AZBEANB2.2080
    public void setIsDisposeOfScrap( Boolean _N157 ) { // AZBEANB2.2110
    	N157 = _N157; } // AZBEANB2.2260
    /** whether N157 changed since read from db */ // AZBEANB2.3060
    public boolean isDisposeOfScrapChanged() { // AZBEANB2.3075
    	if ( SN157 == null ) return N157 != null; // AZBEANB2.3090
    	else return ! SN157.equals( N157 ); } // AZBEANB2.3105
    /** sql column name of N158 */ // AZBEANB2.3010
    public static final String snIsIncreaseForProductCode = "isIncreaseForProductCode"; // AZBEANB2.3025
    /** N158 */ // AZBEANB2.2020
    public Boolean getIsIncreaseForProductCode() { // AZBEANB2.2050
    	return N158; } // AZBEANB2.2080
    public void setIsIncreaseForProductCode( Boolean _N158 ) { // AZBEANB2.2110
    	N158 = _N158; } // AZBEANB2.2260
    /** whether N158 changed since read from db */ // AZBEANB2.3060
    public boolean isIncreaseForProductCodeChanged() { // AZBEANB2.3075
    	if ( SN158 == null ) return N158 != null; // AZBEANB2.3090
    	else return ! SN158.equals( N158 ); } // AZBEANB2.3105
    /** sql column name of N159 */ // AZBEANB2.3010
    public static final String snIsRollBackThePrices = "isRollBackThePrices"; // AZBEANB2.3025
    /** N159 */ // AZBEANB2.2020
    public Boolean getIsRollBackThePrices() { // AZBEANB2.2050
    	return N159; } // AZBEANB2.2080
    public void setIsRollBackThePrices( Boolean _N159 ) { // AZBEANB2.2110
    	N159 = _N159; } // AZBEANB2.2260
    /** whether N159 changed since read from db */ // AZBEANB2.3060
    public boolean isRollBackThePricesChanged() { // AZBEANB2.3075
    	if ( SN159 == null ) return N159 != null; // AZBEANB2.3090
    	else return ! SN159.equals( N159 ); } // AZBEANB2.3105
    /** sql column name of N160 */ // AZBEANB2.3010
    public static final String snStatementDays = "statementDays"; // AZBEANB2.3025
    /** N160 */ // AZBEANB2.2020
    public Integer getStatementDays() { // AZBEANB2.2050
    	return N160; } // AZBEANB2.2080
    public void setStatementDays( Integer _N160 ) { // AZBEANB2.2110
    	N160 = _N160; } // AZBEANB2.2260
    /** whether N160 changed since read from db */ // AZBEANB2.3060
    public boolean statementDaysChanged() { // AZBEANB2.3075
    	if ( SN160 == null ) return N160 != null; // AZBEANB2.3090
    	else return ! SN160.equals( N160 ); } // AZBEANB2.3105
    /** sql column name of N161 */ // AZBEANB2.3010
    public static final String snHoldDays = "holdDays"; // AZBEANB2.3025
    /** N161 */ // AZBEANB2.2020
    public Integer getHoldDays() { // AZBEANB2.2050
    	return N161; } // AZBEANB2.2080
    public void setHoldDays( Integer _N161 ) { // AZBEANB2.2110
    	N161 = _N161; } // AZBEANB2.2260
    /** whether N161 changed since read from db */ // AZBEANB2.3060
    public boolean holdDaysChanged() { // AZBEANB2.3075
    	if ( SN161 == null ) return N161 != null; // AZBEANB2.3090
    	else return ! SN161.equals( N161 ); } // AZBEANB2.3105
    /** sql column name of N162 */ // AZBEANB2.3010
    public static final String snUnitPriceChangeValue = "unitPriceChangeValue"; // AZBEANB2.3025
    /** N162 */ // AZBEANB2.2020
    public Double getUnitPriceChangeValue() { // AZBEANB2.2050
    	return N162; } // AZBEANB2.2080
    public void setUnitPriceChangeValue( Double _N162 ) { // AZBEANB2.2110
    	N162 = _N162; } // AZBEANB2.2260
    /** whether N162 changed since read from db */ // AZBEANB2.3060
    public boolean unitPriceChangeValueChanged() { // AZBEANB2.3075
    	if ( SN162 == null ) return N162 != null; // AZBEANB2.3090
    	else return ! SN162.equals( N162 ); } // AZBEANB2.3105
    /** sql column name of N163 */ // AZBEANB2.3010
    public static final String snMinimumPriceChangeValue = "minimumPriceChangeValue"; // AZBEANB2.3025
    /** N163 */ // AZBEANB2.2020
    public Double getMinimumPriceChangeValue() { // AZBEANB2.2050
    	return N163; } // AZBEANB2.2080
    public void setMinimumPriceChangeValue( Double _N163 ) { // AZBEANB2.2110
    	N163 = _N163; } // AZBEANB2.2260
    /** whether N163 changed since read from db */ // AZBEANB2.3060
    public boolean minimumPriceChangeValueChanged() { // AZBEANB2.3075
    	if ( SN163 == null ) return N163 != null; // AZBEANB2.3090
    	else return ! SN163.equals( N163 ); } // AZBEANB2.3105
    /** sql column name of N164 */ // AZBEANB2.3010
    public static final String snPoMinimumPriceChangeValue = "poMinimumPriceChangeValue"; // AZBEANB2.3025
    /** N164 */ // AZBEANB2.2020
    public Double getPoMinimumPriceChangeValue() { // AZBEANB2.2050
    	return N164; } // AZBEANB2.2080
    public void setPoMinimumPriceChangeValue( Double _N164 ) { // AZBEANB2.2110
    	N164 = _N164; } // AZBEANB2.2260
    /** whether N164 changed since read from db */ // AZBEANB2.3060
    public boolean poMinimumPriceChangeValueChanged() { // AZBEANB2.3075
    	if ( SN164 == null ) return N164 != null; // AZBEANB2.3090
    	else return ! SN164.equals( N164 ); } // AZBEANB2.3105
    /** sql column name of N165 */ // AZBEANB2.3010
    public static final String snIsPackCharge = "isPackCharge"; // AZBEANB2.3025
    /** N165 */ // AZBEANB2.2020
    public Boolean getIsPackCharge() { // AZBEANB2.2050
    	return N165; } // AZBEANB2.2080
    public void setIsPackCharge( Boolean _N165 ) { // AZBEANB2.2110
    	N165 = _N165; } // AZBEANB2.2260
    /** whether N165 changed since read from db */ // AZBEANB2.3060
    public boolean isPackChargeChanged() { // AZBEANB2.3075
    	if ( SN165 == null ) return N165 != null; // AZBEANB2.3090
    	else return ! SN165.equals( N165 ); } // AZBEANB2.3105
    /** sql column name of N166 */ // AZBEANB2.3010
    public static final String snIsUnpackCharge = "isUnpackCharge"; // AZBEANB2.3025
    /** N166 */ // AZBEANB2.2020
    public Boolean getIsUnpackCharge() { // AZBEANB2.2050
    	return N166; } // AZBEANB2.2080
    public void setIsUnpackCharge( Boolean _N166 ) { // AZBEANB2.2110
    	N166 = _N166; } // AZBEANB2.2260
    /** whether N166 changed since read from db */ // AZBEANB2.3060
    public boolean isUnpackChargeChanged() { // AZBEANB2.3075
    	if ( SN166 == null ) return N166 != null; // AZBEANB2.3090
    	else return ! SN166.equals( N166 ); } // AZBEANB2.3105
    /** sql column name of N167 */ // AZBEANB2.3010
    public static final String snIsAutoSendAsnEmail = "isAutoSendAsnEmail"; // AZBEANB2.3025
    /** N167 */ // AZBEANB2.2020
    public Boolean getIsAutoSendAsnEmail() { // AZBEANB2.2050
    	return N167; } // AZBEANB2.2080
    public void setIsAutoSendAsnEmail( Boolean _N167 ) { // AZBEANB2.2110
    	N167 = _N167; } // AZBEANB2.2260
    /** whether N167 changed since read from db */ // AZBEANB2.3060
    public boolean isAutoSendAsnEmailChanged() { // AZBEANB2.3075
    	if ( SN167 == null ) return N167 != null; // AZBEANB2.3090
    	else return ! SN167.equals( N167 ); } // AZBEANB2.3105
    /** sql column name of N168 */ // AZBEANB2.3010
    public static final String snIsIncludeAsnAttachment = "isIncludeAsnAttachment"; // AZBEANB2.3025
    /** N168 */ // AZBEANB2.2020
    public Boolean getIsIncludeAsnAttachment() { // AZBEANB2.2050
    	return N168; } // AZBEANB2.2080
    public void setIsIncludeAsnAttachment( Boolean _N168 ) { // AZBEANB2.2110
    	N168 = _N168; } // AZBEANB2.2260
    /** whether N168 changed since read from db */ // AZBEANB2.3060
    public boolean isIncludeAsnAttachmentChanged() { // AZBEANB2.3075
    	if ( SN168 == null ) return N168 != null; // AZBEANB2.3090
    	else return ! SN168.equals( N168 ); } // AZBEANB2.3105
    /** sql column name of N170 */ // AZBEANB2.3010
    public static final String snBoxesPerPallet = "boxesPerPallet"; // AZBEANB2.3025
    /** N170 */ // AZBEANB2.2020
    public Double getBoxesPerPallet() { // AZBEANB2.2050
    	return N170; } // AZBEANB2.2080
    public void setBoxesPerPallet( Double _N170 ) { // AZBEANB2.2110
    	N170 = _N170; } // AZBEANB2.2260
    /** whether N170 changed since read from db */ // AZBEANB2.3060
    public boolean boxesPerPalletChanged() { // AZBEANB2.3075
    	if ( SN170 == null ) return N170 != null; // AZBEANB2.3090
    	else return ! SN170.equals( N170 ); } // AZBEANB2.3105
    /** sql column name of N171 */ // AZBEANB2.3010
    public static final String snQuantityPerBox = "quantityPerBox"; // AZBEANB2.3025
    /** N171 */ // AZBEANB2.2020
    public Double getQuantityPerBox() { // AZBEANB2.2050
    	return N171; } // AZBEANB2.2080
    public void setQuantityPerBox( Double _N171 ) { // AZBEANB2.2110
    	N171 = _N171; } // AZBEANB2.2260
    /** whether N171 changed since read from db */ // AZBEANB2.3060
    public boolean quantityPerBoxChanged() { // AZBEANB2.3075
    	if ( SN171 == null ) return N171 != null; // AZBEANB2.3090
    	else return ! SN171.equals( N171 ); } // AZBEANB2.3105
    /** sql column name of N172 */ // AZBEANB2.3010
    public static final String snLbsPerPallet = "lbsPerPallet"; // AZBEANB2.3025
    /** N172 */ // AZBEANB2.2020
    public Double getLbsPerPallet() { // AZBEANB2.2050
    	return N172; } // AZBEANB2.2080
    public void setLbsPerPallet( Double _N172 ) { // AZBEANB2.2110
    	N172 = _N172; } // AZBEANB2.2260
    /** whether N172 changed since read from db */ // AZBEANB2.3060
    public boolean lbsPerPalletChanged() { // AZBEANB2.3075
    	if ( SN172 == null ) return N172 != null; // AZBEANB2.3090
    	else return ! SN172.equals( N172 ); } // AZBEANB2.3105
    /** sql column name of N173 */ // AZBEANB2.3010
    public static final String snPriceVarianceAllowance = "priceVarianceAllowance"; // AZBEANB2.3025
    /** N173 */ // AZBEANB2.2020
    public Double getPriceVarianceAllowance() { // AZBEANB2.2050
    	return N173; } // AZBEANB2.2080
    public void setPriceVarianceAllowance( Double _N173 ) { // AZBEANB2.2110
    	N173 = _N173; } // AZBEANB2.2260
    /** whether N173 changed since read from db */ // AZBEANB2.3060
    public boolean priceVarianceAllowanceChanged() { // AZBEANB2.3075
    	if ( SN173 == null ) return N173 != null; // AZBEANB2.3090
    	else return ! SN173.equals( N173 ); } // AZBEANB2.3105
    /** sql column name of N174 */ // AZBEANB2.3010
    public static final String snUnpostedAppliedCredits = "unpostedAppliedCredits"; // AZBEANB2.3025
    /** N174 */ // AZBEANB2.2020
    public Double getUnpostedAppliedCredits() { // AZBEANB2.2050
    	return N174; } // AZBEANB2.2080
    public void setUnpostedAppliedCredits( Double _N174 ) { // AZBEANB2.2110
    	N174 = _N174; } // AZBEANB2.2260
    /** whether N174 changed since read from db */ // AZBEANB2.3060
    public boolean unpostedAppliedCreditsChanged() { // AZBEANB2.3075
    	if ( SN174 == null ) return N174 != null; // AZBEANB2.3090
    	else return ! SN174.equals( N174 ); } // AZBEANB2.3105
    /** sql column name of N175 */ // AZBEANB2.3010
    public static final String snIsFuelSurcharge = "isFuelSurcharge"; // AZBEANB2.3025
    /** N175 */ // AZBEANB2.2020
    public Boolean getIsFuelSurcharge() { // AZBEANB2.2050
    	return N175; } // AZBEANB2.2080
    public void setIsFuelSurcharge( Boolean _N175 ) { // AZBEANB2.2110
    	N175 = _N175; } // AZBEANB2.2260
    /** whether N175 changed since read from db */ // AZBEANB2.3060
    public boolean isFuelSurchargeChanged() { // AZBEANB2.3075
    	if ( SN175 == null ) return N175 != null; // AZBEANB2.3090
    	else return ! SN175.equals( N175 ); } // AZBEANB2.3105
    /** sql column name of N176 */ // AZBEANB2.3010
    public static final String snIsEnergyCharge = "isEnergyCharge"; // AZBEANB2.3025
    /** N176 */ // AZBEANB2.2020
    public Boolean getIsEnergyCharge() { // AZBEANB2.2050
    	return N176; } // AZBEANB2.2080
    public void setIsEnergyCharge( Boolean _N176 ) { // AZBEANB2.2110
    	N176 = _N176; } // AZBEANB2.2260
    /** whether N176 changed since read from db */ // AZBEANB2.3060
    public boolean isEnergyChargeChanged() { // AZBEANB2.3075
    	if ( SN176 == null ) return N176 != null; // AZBEANB2.3090
    	else return ! SN176.equals( N176 ); } // AZBEANB2.3105
    /** sql column name of N177 */ // AZBEANB2.3010
    public static final String snIsWasteTreatment = "isWasteTreatment"; // AZBEANB2.3025
    /** N177 */ // AZBEANB2.2020
    public Boolean getIsWasteTreatment() { // AZBEANB2.2050
    	return N177; } // AZBEANB2.2080
    public void setIsWasteTreatment( Boolean _N177 ) { // AZBEANB2.2110
    	N177 = _N177; } // AZBEANB2.2260
    /** whether N177 changed since read from db */ // AZBEANB2.3060
    public boolean isWasteTreatmentChanged() { // AZBEANB2.3075
    	if ( SN177 == null ) return N177 != null; // AZBEANB2.3090
    	else return ! SN177.equals( N177 ); } // AZBEANB2.3105
    /** sql column name of N178 */ // AZBEANB2.3010
    public static final String snIsMetalSurcharge = "isMetalSurcharge"; // AZBEANB2.3025
    /** N178 */ // AZBEANB2.2020
    public Boolean getIsMetalSurcharge() { // AZBEANB2.2050
    	return N178; } // AZBEANB2.2080
    public void setIsMetalSurcharge( Boolean _N178 ) { // AZBEANB2.2110
    	N178 = _N178; } // AZBEANB2.2260
    /** whether N178 changed since read from db */ // AZBEANB2.3060
    public boolean isMetalSurchargeChanged() { // AZBEANB2.3075
    	if ( SN178 == null ) return N178 != null; // AZBEANB2.3090
    	else return ! SN178.equals( N178 ); } // AZBEANB2.3105
    /** sql column name of N179 */ // AZBEANB2.3010
    public static final String snIsBoxCharge = "isBoxCharge"; // AZBEANB2.3025
    /** N179 */ // AZBEANB2.2020
    public Boolean getIsBoxCharge() { // AZBEANB2.2050
    	return N179; } // AZBEANB2.2080
    public void setIsBoxCharge( Boolean _N179 ) { // AZBEANB2.2110
    	N179 = _N179; } // AZBEANB2.2260
    /** whether N179 changed since read from db */ // AZBEANB2.3060
    public boolean isBoxChargeChanged() { // AZBEANB2.3075
    	if ( SN179 == null ) return N179 != null; // AZBEANB2.3090
    	else return ! SN179.equals( N179 ); } // AZBEANB2.3105
    /** sql column name of N180 */ // AZBEANB2.3010
    public static final String snIsPackageCharge = "isPackageCharge"; // AZBEANB2.3025
    /** N180 */ // AZBEANB2.2020
    public Boolean getIsPackageCharge() { // AZBEANB2.2050
    	return N180; } // AZBEANB2.2080
    public void setIsPackageCharge( Boolean _N180 ) { // AZBEANB2.2110
    	N180 = _N180; } // AZBEANB2.2260
    /** whether N180 changed since read from db */ // AZBEANB2.3060
    public boolean isPackageChargeChanged() { // AZBEANB2.3075
    	if ( SN180 == null ) return N180 != null; // AZBEANB2.3090
    	else return ! SN180.equals( N180 ); } // AZBEANB2.3105
    /** sql column name of N181 */ // AZBEANB2.3010
    public static final String snMinimumLot1 = "minimumLot1"; // AZBEANB2.3025
    /** N181 */ // AZBEANB2.2020
    public Double getMinimumLot1() { // AZBEANB2.2050
    	return N181; } // AZBEANB2.2080
    public void setMinimumLot1( Double _N181 ) { // AZBEANB2.2110
    	N181 = _N181; } // AZBEANB2.2260
    /** whether N181 changed since read from db */ // AZBEANB2.3060
    public boolean minimumLot1Changed() { // AZBEANB2.3075
    	if ( SN181 == null ) return N181 != null; // AZBEANB2.3090
    	else return ! SN181.equals( N181 ); } // AZBEANB2.3105
    /** sql column name of N182 */ // AZBEANB2.3010
    public static final String snMinimumLot2 = "minimumLot2"; // AZBEANB2.3025
    /** N182 */ // AZBEANB2.2020
    public Double getMinimumLot2() { // AZBEANB2.2050
    	return N182; } // AZBEANB2.2080
    public void setMinimumLot2( Double _N182 ) { // AZBEANB2.2110
    	N182 = _N182; } // AZBEANB2.2260
    /** whether N182 changed since read from db */ // AZBEANB2.3060
    public boolean minimumLot2Changed() { // AZBEANB2.3075
    	if ( SN182 == null ) return N182 != null; // AZBEANB2.3090
    	else return ! SN182.equals( N182 ); } // AZBEANB2.3105
    /** sql column name of N183 */ // AZBEANB2.3010
    public static final String snMinimumLot3 = "minimumLot3"; // AZBEANB2.3025
    /** N183 */ // AZBEANB2.2020
    public Double getMinimumLot3() { // AZBEANB2.2050
    	return N183; } // AZBEANB2.2080
    public void setMinimumLot3( Double _N183 ) { // AZBEANB2.2110
    	N183 = _N183; } // AZBEANB2.2260
    /** whether N183 changed since read from db */ // AZBEANB2.3060
    public boolean minimumLot3Changed() { // AZBEANB2.3075
    	if ( SN183 == null ) return N183 != null; // AZBEANB2.3090
    	else return ! SN183.equals( N183 ); } // AZBEANB2.3105
    /** sql column name of N184 */ // AZBEANB2.3010
    public static final String snIsChangeUnitPricePercent = "isChangeUnitPricePercent"; // AZBEANB2.3025
    /** N184 */ // AZBEANB2.2020
    public Boolean getIsChangeUnitPricePercent() { // AZBEANB2.2050
    	return N184; } // AZBEANB2.2080
    public void setIsChangeUnitPricePercent( Boolean _N184 ) { // AZBEANB2.2110
    	N184 = _N184; } // AZBEANB2.2260
    /** whether N184 changed since read from db */ // AZBEANB2.3060
    public boolean isChangeUnitPricePercentChanged() { // AZBEANB2.3075
    	if ( SN184 == null ) return N184 != null; // AZBEANB2.3090
    	else return ! SN184.equals( N184 ); } // AZBEANB2.3105
    /** sql column name of N185 */ // AZBEANB2.3010
    public static final String snIsChangeUnitPriceAdjust = "isChangeUnitPriceAdjust"; // AZBEANB2.3025
    /** N185 */ // AZBEANB2.2020
    public Boolean getIsChangeUnitPriceAdjust() { // AZBEANB2.2050
    	return N185; } // AZBEANB2.2080
    public void setIsChangeUnitPriceAdjust( Boolean _N185 ) { // AZBEANB2.2110
    	N185 = _N185; } // AZBEANB2.2260
    /** whether N185 changed since read from db */ // AZBEANB2.3060
    public boolean isChangeUnitPriceAdjustChanged() { // AZBEANB2.3075
    	if ( SN185 == null ) return N185 != null; // AZBEANB2.3090
    	else return ! SN185.equals( N185 ); } // AZBEANB2.3105
    /** sql column name of N186 */ // AZBEANB2.3010
    public static final String snIsChangeMinimumPercent = "isChangeMinimumPercent"; // AZBEANB2.3025
    /** N186 */ // AZBEANB2.2020
    public Boolean getIsChangeMinimumPercent() { // AZBEANB2.2050
    	return N186; } // AZBEANB2.2080
    public void setIsChangeMinimumPercent( Boolean _N186 ) { // AZBEANB2.2110
    	N186 = _N186; } // AZBEANB2.2260
    /** whether N186 changed since read from db */ // AZBEANB2.3060
    public boolean isChangeMinimumPercentChanged() { // AZBEANB2.3075
    	if ( SN186 == null ) return N186 != null; // AZBEANB2.3090
    	else return ! SN186.equals( N186 ); } // AZBEANB2.3105
    /** sql column name of N187 */ // AZBEANB2.3010
    public static final String snIsChangeMinimumAdjust = "isChangeMinimumAdjust"; // AZBEANB2.3025
    /** N187 */ // AZBEANB2.2020
    public Boolean getIsChangeMinimumAdjust() { // AZBEANB2.2050
    	return N187; } // AZBEANB2.2080
    public void setIsChangeMinimumAdjust( Boolean _N187 ) { // AZBEANB2.2110
    	N187 = _N187; } // AZBEANB2.2260
    /** whether N187 changed since read from db */ // AZBEANB2.3060
    public boolean isChangeMinimumAdjustChanged() { // AZBEANB2.3075
    	if ( SN187 == null ) return N187 != null; // AZBEANB2.3090
    	else return ! SN187.equals( N187 ); } // AZBEANB2.3105
    /** sql column name of N188 */ // AZBEANB2.3010
    public static final String snIsChangePoMinimumPercent = "isChangePoMinimumPercent"; // AZBEANB2.3025
    /** N188 */ // AZBEANB2.2020
    public Boolean getIsChangePoMinimumPercent() { // AZBEANB2.2050
    	return N188; } // AZBEANB2.2080
    public void setIsChangePoMinimumPercent( Boolean _N188 ) { // AZBEANB2.2110
    	N188 = _N188; } // AZBEANB2.2260
    /** whether N188 changed since read from db */ // AZBEANB2.3060
    public boolean isChangePoMinimumPercentChanged() { // AZBEANB2.3075
    	if ( SN188 == null ) return N188 != null; // AZBEANB2.3090
    	else return ! SN188.equals( N188 ); } // AZBEANB2.3105
    /** sql column name of N189 */ // AZBEANB2.3010
    public static final String snIsChangePoMinimumAdjust = "isChangePoMinimumAdjust"; // AZBEANB2.3025
    /** N189 */ // AZBEANB2.2020
    public Boolean getIsChangePoMinimumAdjust() { // AZBEANB2.2050
    	return N189; } // AZBEANB2.2080
    public void setIsChangePoMinimumAdjust( Boolean _N189 ) { // AZBEANB2.2110
    	N189 = _N189; } // AZBEANB2.2260
    /** whether N189 changed since read from db */ // AZBEANB2.3060
    public boolean isChangePoMinimumAdjustChanged() { // AZBEANB2.3075
    	if ( SN189 == null ) return N189 != null; // AZBEANB2.3090
    	else return ! SN189.equals( N189 ); } // AZBEANB2.3105
    /** sql column name of N190 */ // AZBEANB2.3010
    public static final String snIsOneInvoicePerEmail = "isOneInvoicePerEmail"; // AZBEANB2.3025
    /** N190 */ // AZBEANB2.2020
    public Boolean getIsOneInvoicePerEmail() { // AZBEANB2.2050
    	return N190; } // AZBEANB2.2080
    public void setIsOneInvoicePerEmail( Boolean _N190 ) { // AZBEANB2.2110
    	N190 = _N190; } // AZBEANB2.2260
    /** whether N190 changed since read from db */ // AZBEANB2.3060
    public boolean isOneInvoicePerEmailChanged() { // AZBEANB2.3075
    	if ( SN190 == null ) return N190 != null; // AZBEANB2.3090
    	else return ! SN190.equals( N190 ); } // AZBEANB2.3105
    /** sql column name of N191 */ // AZBEANB2.3010
    public static final String snIsBillPartialShipments = "isBillPartialShipments"; // AZBEANB2.3025
    /** N191 */ // AZBEANB2.2020
    public Boolean getIsBillPartialShipments() { // AZBEANB2.2050
    	return N191; } // AZBEANB2.2080
    public void setIsBillPartialShipments( Boolean _N191 ) { // AZBEANB2.2110
    	N191 = _N191; } // AZBEANB2.2260
    /** whether N191 changed since read from db */ // AZBEANB2.3060
    public boolean isBillPartialShipmentsChanged() { // AZBEANB2.3075
    	if ( SN191 == null ) return N191 != null; // AZBEANB2.3090
    	else return ! SN191.equals( N191 ); } // AZBEANB2.3105
    /** sql column name of N192 */ // AZBEANB2.3010
    public static final String snIsBillMultipleCerts = "isBillMultipleCerts"; // AZBEANB2.3025
    /** N192 */ // AZBEANB2.2020
    public Boolean getIsBillMultipleCerts() { // AZBEANB2.2050
    	return N192; } // AZBEANB2.2080
    public void setIsBillMultipleCerts( Boolean _N192 ) { // AZBEANB2.2110
    	N192 = _N192; } // AZBEANB2.2260
    /** whether N192 changed since read from db */ // AZBEANB2.3060
    public boolean isBillMultipleCertsChanged() { // AZBEANB2.3075
    	if ( SN192 == null ) return N192 != null; // AZBEANB2.3090
    	else return ! SN192.equals( N192 ); } // AZBEANB2.3105
    /** sql column name of N193 */ // AZBEANB2.3010
    public static final String snIsShowExpediteOnInvoice = "isShowExpediteOnInvoice"; // AZBEANB2.3025
    /** N193 */ // AZBEANB2.2020
    public Boolean getIsShowExpediteOnInvoice() { // AZBEANB2.2050
    	return N193; } // AZBEANB2.2080
    public void setIsShowExpediteOnInvoice( Boolean _N193 ) { // AZBEANB2.2110
    	N193 = _N193; } // AZBEANB2.2260
    /** whether N193 changed since read from db */ // AZBEANB2.3060
    public boolean isShowExpediteOnInvoiceChanged() { // AZBEANB2.3075
    	if ( SN193 == null ) return N193 != null; // AZBEANB2.3090
    	else return ! SN193.equals( N193 ); } // AZBEANB2.3105
    /** sql column name of N194 */ // AZBEANB2.3010
    public static final String snIsIgnoreDuplicatePos = "isIgnoreDuplicatePos"; // AZBEANB2.3025
    /** N194 */ // AZBEANB2.2020
    public Boolean getIsIgnoreDuplicatePos() { // AZBEANB2.2050
    	return N194; } // AZBEANB2.2080
    public void setIsIgnoreDuplicatePos( Boolean _N194 ) { // AZBEANB2.2110
    	N194 = _N194; } // AZBEANB2.2260
    /** whether N194 changed since read from db */ // AZBEANB2.3060
    public boolean isIgnoreDuplicatePosChanged() { // AZBEANB2.3075
    	if ( SN194 == null ) return N194 != null; // AZBEANB2.3090
    	else return ! SN194.equals( N194 ); } // AZBEANB2.3105
    /** sql column name of N195 */ // AZBEANB2.3010
    public static final String snIsEmailCertifications = "isEmailCertifications"; // AZBEANB2.3025
    /** N195 */ // AZBEANB2.2020
    public Boolean getIsEmailCertifications() { // AZBEANB2.2050
    	return N195; } // AZBEANB2.2080
    public void setIsEmailCertifications( Boolean _N195 ) { // AZBEANB2.2110
    	N195 = _N195; } // AZBEANB2.2260
    /** whether N195 changed since read from db */ // AZBEANB2.3060
    public boolean isEmailCertificationsChanged() { // AZBEANB2.3075
    	if ( SN195 == null ) return N195 != null; // AZBEANB2.3090
    	else return ! SN195.equals( N195 ); } // AZBEANB2.3105
    /** sql column name of N196 */ // AZBEANB2.3010
    public static final String snIsChangeUnitPriceSet = "isChangeUnitPriceSet"; // AZBEANB2.3025
    /** N196 */ // AZBEANB2.2020
    public Boolean getIsChangeUnitPriceSet() { // AZBEANB2.2050
    	return N196; } // AZBEANB2.2080
    public void setIsChangeUnitPriceSet( Boolean _N196 ) { // AZBEANB2.2110
    	N196 = _N196; } // AZBEANB2.2260
    /** whether N196 changed since read from db */ // AZBEANB2.3060
    public boolean isChangeUnitPriceSetChanged() { // AZBEANB2.3075
    	if ( SN196 == null ) return N196 != null; // AZBEANB2.3090
    	else return ! SN196.equals( N196 ); } // AZBEANB2.3105
    /** sql column name of N197 */ // AZBEANB2.3010
    public static final String snIsChangeMinimumSet = "isChangeMinimumSet"; // AZBEANB2.3025
    /** N197 */ // AZBEANB2.2020
    public Boolean getIsChangeMinimumSet() { // AZBEANB2.2050
    	return N197; } // AZBEANB2.2080
    public void setIsChangeMinimumSet( Boolean _N197 ) { // AZBEANB2.2110
    	N197 = _N197; } // AZBEANB2.2260
    /** whether N197 changed since read from db */ // AZBEANB2.3060
    public boolean isChangeMinimumSetChanged() { // AZBEANB2.3075
    	if ( SN197 == null ) return N197 != null; // AZBEANB2.3090
    	else return ! SN197.equals( N197 ); } // AZBEANB2.3105
    /** sql column name of N198 */ // AZBEANB2.3010
    public static final String snIsChangePoMinimumSet = "isChangePoMinimumSet"; // AZBEANB2.3025
    /** N198 */ // AZBEANB2.2020
    public Boolean getIsChangePoMinimumSet() { // AZBEANB2.2050
    	return N198; } // AZBEANB2.2080
    public void setIsChangePoMinimumSet( Boolean _N198 ) { // AZBEANB2.2110
    	N198 = _N198; } // AZBEANB2.2260
    /** whether N198 changed since read from db */ // AZBEANB2.3060
    public boolean isChangePoMinimumSetChanged() { // AZBEANB2.3075
    	if ( SN198 == null ) return N198 != null; // AZBEANB2.3090
    	else return ! SN198.equals( N198 ); } // AZBEANB2.3105
    /** sql column name of N215 */ // AZBEANB2.3010
    public static final String snIsBluePrintsRequired = "isBluePrintsRequired"; // AZBEANB2.3025
    /** N215 */ // AZBEANB2.2020
    public Boolean getIsBluePrintsRequired() { // AZBEANB2.2050
    	return N215; } // AZBEANB2.2080
    public void setIsBluePrintsRequired( Boolean _N215 ) { // AZBEANB2.2110
    	N215 = _N215; } // AZBEANB2.2260
    /** whether N215 changed since read from db */ // AZBEANB2.3060
    public boolean isBluePrintsRequiredChanged() { // AZBEANB2.3075
    	if ( SN215 == null ) return N215 != null; // AZBEANB2.3090
    	else return ! SN215.equals( N215 ); } // AZBEANB2.3105
    /** sql column name of N216 */ // AZBEANB2.3010
    public static final String snQtyDiscrepancyAllowance = "qtyDiscrepancyAllowance"; // AZBEANB2.3025
    /** N216 */ // AZBEANB2.2020
    public Double getQtyDiscrepancyAllowance() { // AZBEANB2.2050
    	return N216; } // AZBEANB2.2080
    public void setQtyDiscrepancyAllowance( Double _N216 ) { // AZBEANB2.2110
    	N216 = _N216; } // AZBEANB2.2260
    /** whether N216 changed since read from db */ // AZBEANB2.3060
    public boolean qtyDiscrepancyAllowanceChanged() { // AZBEANB2.3075
    	if ( SN216 == null ) return N216 != null; // AZBEANB2.3090
    	else return ! SN216.equals( N216 ); } // AZBEANB2.3105
    /** sql column name of N217 */ // AZBEANB2.3010
    public static final String snIsInvoiceSubtotals = "isInvoiceSubtotals"; // AZBEANB2.3025
    /** N217 */ // AZBEANB2.2020
    public Boolean getIsInvoiceSubtotals() { // AZBEANB2.2050
    	return N217; } // AZBEANB2.2080
    public void setIsInvoiceSubtotals( Boolean _N217 ) { // AZBEANB2.2110
    	N217 = _N217; } // AZBEANB2.2260
    /** whether N217 changed since read from db */ // AZBEANB2.3060
    public boolean isInvoiceSubtotalsChanged() { // AZBEANB2.3075
    	if ( SN217 == null ) return N217 != null; // AZBEANB2.3090
    	else return ! SN217.equals( N217 ); } // AZBEANB2.3105
    /** sql column name of N218 */ // AZBEANB2.3010
    public static final String snIsEmailInvoices = "isEmailInvoices"; // AZBEANB2.3025
    /** N218 */ // AZBEANB2.2020
    public Boolean getIsEmailInvoices() { // AZBEANB2.2050
    	return N218; } // AZBEANB2.2080
    public void setIsEmailInvoices( Boolean _N218 ) { // AZBEANB2.2110
    	N218 = _N218; } // AZBEANB2.2260
    /** whether N218 changed since read from db */ // AZBEANB2.3060
    public boolean isEmailInvoicesChanged() { // AZBEANB2.3075
    	if ( SN218 == null ) return N218 != null; // AZBEANB2.3090
    	else return ! SN218.equals( N218 ); } // AZBEANB2.3105
    /** sql column name of N219 */ // AZBEANB2.3010
    public static final String snIsRollSurchargesForward = "isRollSurchargesForward"; // AZBEANB2.3025
    /** N219 */ // AZBEANB2.2020
    public Boolean getIsRollSurchargesForward() { // AZBEANB2.2050
    	return N219; } // AZBEANB2.2080
    public void setIsRollSurchargesForward( Boolean _N219 ) { // AZBEANB2.2110
    	N219 = _N219; } // AZBEANB2.2260
    /** whether N219 changed since read from db */ // AZBEANB2.3060
    public boolean isRollSurchargesForwardChanged() { // AZBEANB2.3075
    	if ( SN219 == null ) return N219 != null; // AZBEANB2.3090
    	else return ! SN219.equals( N219 ); } // AZBEANB2.3105
    /** sql column name of N220 */ // AZBEANB2.3010
    public static final String snIsPrintInvoices = "isPrintInvoices"; // AZBEANB2.3025
    /** N220 */ // AZBEANB2.2020
    public Boolean getIsPrintInvoices() { // AZBEANB2.2050
    	return N220; } // AZBEANB2.2080
    public void setIsPrintInvoices( Boolean _N220 ) { // AZBEANB2.2110
    	N220 = _N220; } // AZBEANB2.2260
    /** whether N220 changed since read from db */ // AZBEANB2.3060
    public boolean isPrintInvoicesChanged() { // AZBEANB2.3075
    	if ( SN220 == null ) return N220 != null; // AZBEANB2.3090
    	else return ! SN220.equals( N220 ); } // AZBEANB2.3105
    /** sql column name of N222 */ // AZBEANB2.3010
    public static final String snInvoicePercentAllow = "invoicePercentAllow"; // AZBEANB2.3025
    /** N222 */ // AZBEANB2.2020
    public Double getInvoicePercentAllow() { // AZBEANB2.2050
    	return N222; } // AZBEANB2.2080
    public void setInvoicePercentAllow( Double _N222 ) { // AZBEANB2.2110
    	N222 = _N222; } // AZBEANB2.2260
    /** whether N222 changed since read from db */ // AZBEANB2.3060
    public boolean invoicePercentAllowChanged() { // AZBEANB2.3075
    	if ( SN222 == null ) return N222 != null; // AZBEANB2.3090
    	else return ! SN222.equals( N222 ); } // AZBEANB2.3105
    /** sql column name of N223 */ // AZBEANB2.3010
    public static final String snIsOePriceCheck = "isOePriceCheck"; // AZBEANB2.3025
    /** N223 */ // AZBEANB2.2020
    public Boolean getIsOePriceCheck() { // AZBEANB2.2050
    	return N223; } // AZBEANB2.2080
    public void setIsOePriceCheck( Boolean _N223 ) { // AZBEANB2.2110
    	N223 = _N223; } // AZBEANB2.2260
    /** whether N223 changed since read from db */ // AZBEANB2.3060
    public boolean isOePriceCheckChanged() { // AZBEANB2.3075
    	if ( SN223 == null ) return N223 != null; // AZBEANB2.3090
    	else return ! SN223.equals( N223 ); } // AZBEANB2.3105
    /** sql column name of N225 */ // AZBEANB2.3010
    public static final String snTotalPartPlans = "totalPartPlans"; // AZBEANB2.3025
    /** N225 */ // AZBEANB2.2020
    public Integer getTotalPartPlans() { // AZBEANB2.2050
    	return N225; } // AZBEANB2.2080
    public void setTotalPartPlans( Integer _N225 ) { // AZBEANB2.2110
    	N225 = _N225; } // AZBEANB2.2260
    /** whether N225 changed since read from db */ // AZBEANB2.3060
    public boolean totalPartPlansChanged() { // AZBEANB2.3075
    	if ( SN225 == null ) return N225 != null; // AZBEANB2.3090
    	else return ! SN225.equals( N225 ); } // AZBEANB2.3105
    /** sql column name of N226 */ // AZBEANB2.3010
    public static final String snActivePartPlans = "activePartPlans"; // AZBEANB2.3025
    /** N226 */ // AZBEANB2.2020
    public Integer getActivePartPlans() { // AZBEANB2.2050
    	return N226; } // AZBEANB2.2080
    public void setActivePartPlans( Integer _N226 ) { // AZBEANB2.2110
    	N226 = _N226; } // AZBEANB2.2260
    /** whether N226 changed since read from db */ // AZBEANB2.3060
    public boolean activePartPlansChanged() { // AZBEANB2.3075
    	if ( SN226 == null ) return N226 != null; // AZBEANB2.3090
    	else return ! SN226.equals( N226 ); } // AZBEANB2.3105
    /** sql column name of N227 */ // AZBEANB2.3010
    public static final String snPlansNeverRun = "plansNeverRun"; // AZBEANB2.3025
    /** N227 */ // AZBEANB2.2020
    public Integer getPlansNeverRun() { // AZBEANB2.2050
    	return N227; } // AZBEANB2.2080
    public void setPlansNeverRun( Integer _N227 ) { // AZBEANB2.2110
    	N227 = _N227; } // AZBEANB2.2260
    /** whether N227 changed since read from db */ // AZBEANB2.3060
    public boolean plansNeverRunChanged() { // AZBEANB2.3075
    	if ( SN227 == null ) return N227 != null; // AZBEANB2.3090
    	else return ! SN227.equals( N227 ); } // AZBEANB2.3105
    /** sql column name of N228 */ // AZBEANB2.3010
    public static final String snOldPartPlans = "oldPartPlans"; // AZBEANB2.3025
    /** N228 */ // AZBEANB2.2020
    public Integer getOldPartPlans() { // AZBEANB2.2050
    	return N228; } // AZBEANB2.2080
    public void setOldPartPlans( Integer _N228 ) { // AZBEANB2.2110
    	N228 = _N228; } // AZBEANB2.2260
    /** whether N228 changed since read from db */ // AZBEANB2.3060
    public boolean oldPartPlansChanged() { // AZBEANB2.3075
    	if ( SN228 == null ) return N228 != null; // AZBEANB2.3090
    	else return ! SN228.equals( N228 ); } // AZBEANB2.3105
    /** sql column name of N230 */ // AZBEANB2.3010
    public static final String snFuelCharge = "fuelCharge"; // AZBEANB2.3025
    /** N230 */ // AZBEANB2.2020
    public Double getFuelCharge() { // AZBEANB2.2050
    	return N230; } // AZBEANB2.2080
    public void setFuelCharge( Double _N230 ) { // AZBEANB2.2110
    	N230 = _N230; } // AZBEANB2.2260
    /** whether N230 changed since read from db */ // AZBEANB2.3060
    public boolean fuelChargeChanged() { // AZBEANB2.3075
    	if ( SN230 == null ) return N230 != null; // AZBEANB2.3090
    	else return ! SN230.equals( N230 ); } // AZBEANB2.3105
    /** sql column name of N231 */ // AZBEANB2.3010
    public static final String snBoxCharge = "boxCharge"; // AZBEANB2.3025
    /** N231 */ // AZBEANB2.2020
    public Double getBoxCharge() { // AZBEANB2.2050
    	return N231; } // AZBEANB2.2080
    public void setBoxCharge( Double _N231 ) { // AZBEANB2.2110
    	N231 = _N231; } // AZBEANB2.2260
    /** whether N231 changed since read from db */ // AZBEANB2.3060
    public boolean boxChargeChanged() { // AZBEANB2.3075
    	if ( SN231 == null ) return N231 != null; // AZBEANB2.3090
    	else return ! SN231.equals( N231 ); } // AZBEANB2.3105
    /** sql column name of N232 */ // AZBEANB2.3010
    public static final String snCertCharge = "certCharge"; // AZBEANB2.3025
    /** N232 */ // AZBEANB2.2020
    public Double getCertCharge() { // AZBEANB2.2050
    	return N232; } // AZBEANB2.2080
    public void setCertCharge( Double _N232 ) { // AZBEANB2.2110
    	N232 = _N232; } // AZBEANB2.2260
    /** whether N232 changed since read from db */ // AZBEANB2.3060
    public boolean certChargeChanged() { // AZBEANB2.3075
    	if ( SN232 == null ) return N232 != null; // AZBEANB2.3090
    	else return ! SN232.equals( N232 ); } // AZBEANB2.3105
    /** sql column name of N233 */ // AZBEANB2.3010
    public static final String snDeliveryChargeAmount = "deliveryChargeAmount"; // AZBEANB2.3025
    /** N233 */ // AZBEANB2.2020
    public Double getDeliveryChargeAmount() { // AZBEANB2.2050
    	return N233; } // AZBEANB2.2080
    public void setDeliveryChargeAmount( Double _N233 ) { // AZBEANB2.2110
    	N233 = _N233; } // AZBEANB2.2260
    /** whether N233 changed since read from db */ // AZBEANB2.3060
    public boolean deliveryChargeAmountChanged() { // AZBEANB2.3075
    	if ( SN233 == null ) return N233 != null; // AZBEANB2.3090
    	else return ! SN233.equals( N233 ); } // AZBEANB2.3105
    /** sql column name of N234 */ // AZBEANB2.3010
    public static final String snIsDeliveryCharge = "isDeliveryCharge"; // AZBEANB2.3025
    /** N234 */ // AZBEANB2.2020
    public Boolean getIsDeliveryCharge() { // AZBEANB2.2050
    	return N234; } // AZBEANB2.2080
    public void setIsDeliveryCharge( Boolean _N234 ) { // AZBEANB2.2110
    	N234 = _N234; } // AZBEANB2.2260
    /** whether N234 changed since read from db */ // AZBEANB2.3060
    public boolean isDeliveryChargeChanged() { // AZBEANB2.3075
    	if ( SN234 == null ) return N234 != null; // AZBEANB2.3090
    	else return ! SN234.equals( N234 ); } // AZBEANB2.3105
    /** sql column name of N237 */ // AZBEANB2.3010
    public static final String snOpenInvoiceDays = "openInvoiceDays"; // AZBEANB2.3025
    /** N237 */ // AZBEANB2.2020
    public Integer getOpenInvoiceDays() { // AZBEANB2.2050
    	return N237; } // AZBEANB2.2080
    public void setOpenInvoiceDays( Integer _N237 ) { // AZBEANB2.2110
    	N237 = _N237; } // AZBEANB2.2260
    /** whether N237 changed since read from db */ // AZBEANB2.3060
    public boolean openInvoiceDaysChanged() { // AZBEANB2.3075
    	if ( SN237 == null ) return N237 != null; // AZBEANB2.3090
    	else return ! SN237.equals( N237 ); } // AZBEANB2.3105
    /** sql column name of N238 */ // AZBEANB2.3010
    public static final String snOpenInvoices = "openInvoices"; // AZBEANB2.3025
    /** N238 */ // AZBEANB2.2020
    public Integer getOpenInvoices() { // AZBEANB2.2050
    	return N238; } // AZBEANB2.2080
    public void setOpenInvoices( Integer _N238 ) { // AZBEANB2.2110
    	N238 = _N238; } // AZBEANB2.2260
    /** whether N238 changed since read from db */ // AZBEANB2.3060
    public boolean openInvoicesChanged() { // AZBEANB2.3075
    	if ( SN238 == null ) return N238 != null; // AZBEANB2.3090
    	else return ! SN238.equals( N238 ); } // AZBEANB2.3105
    /** sql column name of N239 */ // AZBEANB2.3010
    public static final String snOpenInvoicesAverageAge = "openInvoicesAverageAge"; // AZBEANB2.3025
    /** N239 */ // AZBEANB2.2020
    public Integer getOpenInvoicesAverageAge() { // AZBEANB2.2050
    	return N239; } // AZBEANB2.2080
    public void setOpenInvoicesAverageAge( Integer _N239 ) { // AZBEANB2.2110
    	N239 = _N239; } // AZBEANB2.2260
    /** whether N239 changed since read from db */ // AZBEANB2.3060
    public boolean openInvoicesAverageAgeChanged() { // AZBEANB2.3075
    	if ( SN239 == null ) return N239 != null; // AZBEANB2.3090
    	else return ! SN239.equals( N239 ); } // AZBEANB2.3105
    /** sql column name of N240 */ // AZBEANB2.3010
    public static final String snAveragePayDays = "averagePayDays"; // AZBEANB2.3025
    /** N240 */ // AZBEANB2.2020
    public Integer getAveragePayDays() { // AZBEANB2.2050
    	return N240; } // AZBEANB2.2080
    public void setAveragePayDays( Integer _N240 ) { // AZBEANB2.2110
    	N240 = _N240; } // AZBEANB2.2260
    /** whether N240 changed since read from db */ // AZBEANB2.3060
    public boolean averagePayDaysChanged() { // AZBEANB2.3075
    	if ( SN240 == null ) return N240 != null; // AZBEANB2.3090
    	else return ! SN240.equals( N240 ); } // AZBEANB2.3105
    /** sql column name of N241 */ // AZBEANB2.3010
    public static final String snInvoicesYtdPlusLastyear = "invoicesYtdPlusLastyear"; // AZBEANB2.3025
    /** N241 */ // AZBEANB2.2020
    public Integer getInvoicesYtdPlusLastyear() { // AZBEANB2.2050
    	return N241; } // AZBEANB2.2080
    public void setInvoicesYtdPlusLastyear( Integer _N241 ) { // AZBEANB2.2110
    	N241 = _N241; } // AZBEANB2.2260
    /** whether N241 changed since read from db */ // AZBEANB2.3060
    public boolean invoicesYtdPlusLastyearChanged() { // AZBEANB2.3075
    	if ( SN241 == null ) return N241 != null; // AZBEANB2.3090
    	else return ! SN241.equals( N241 ); } // AZBEANB2.3105
    /** sql column name of N242 */ // AZBEANB2.3010
    public static final String snAverageInvoiceAmount = "averageInvoiceAmount"; // AZBEANB2.3025
    /** N242 */ // AZBEANB2.2020
    public Double getAverageInvoiceAmount() { // AZBEANB2.2050
    	return N242; } // AZBEANB2.2080
    public void setAverageInvoiceAmount( Double _N242 ) { // AZBEANB2.2110
    	N242 = _N242; } // AZBEANB2.2260
    /** whether N242 changed since read from db */ // AZBEANB2.3060
    public boolean averageInvoiceAmountChanged() { // AZBEANB2.3075
    	if ( SN242 == null ) return N242 != null; // AZBEANB2.3090
    	else return ! SN242.equals( N242 ); } // AZBEANB2.3105
    /** sql column name of N243 */ // AZBEANB2.3010
    public static final String snHighestInvoiceAmount = "highestInvoiceAmount"; // AZBEANB2.3025
    /** N243 */ // AZBEANB2.2020
    public Double getHighestInvoiceAmount() { // AZBEANB2.2050
    	return N243; } // AZBEANB2.2080
    public void setHighestInvoiceAmount( Double _N243 ) { // AZBEANB2.2110
    	N243 = _N243; } // AZBEANB2.2260
    /** whether N243 changed since read from db */ // AZBEANB2.3060
    public boolean highestInvoiceAmountChanged() { // AZBEANB2.3075
    	if ( SN243 == null ) return N243 != null; // AZBEANB2.3090
    	else return ! SN243.equals( N243 ); } // AZBEANB2.3105
    /** sql column name of N244 */ // AZBEANB2.3010
    public static final String snHighestOpenBalance = "highestOpenBalance"; // AZBEANB2.3025
    /** N244 */ // AZBEANB2.2020
    public Double getHighestOpenBalance() { // AZBEANB2.2050
    	return N244; } // AZBEANB2.2080
    public void setHighestOpenBalance( Double _N244 ) { // AZBEANB2.2110
    	N244 = _N244; } // AZBEANB2.2260
    /** whether N244 changed since read from db */ // AZBEANB2.3060
    public boolean highestOpenBalanceChanged() { // AZBEANB2.3075
    	if ( SN244 == null ) return N244 != null; // AZBEANB2.3090
    	else return ! SN244.equals( N244 ); } // AZBEANB2.3105
    /** sql column name of N245 */ // AZBEANB2.3010
    public static final String snHighestOpenInvoice = "highestOpenInvoice"; // AZBEANB2.3025
    /** N245 */ // AZBEANB2.2020
    public Double getHighestOpenInvoice() { // AZBEANB2.2050
    	return N245; } // AZBEANB2.2080
    public void setHighestOpenInvoice( Double _N245 ) { // AZBEANB2.2110
    	N245 = _N245; } // AZBEANB2.2260
    /** whether N245 changed since read from db */ // AZBEANB2.3060
    public boolean highestOpenInvoiceChanged() { // AZBEANB2.3075
    	if ( SN245 == null ) return N245 != null; // AZBEANB2.3090
    	else return ! SN245.equals( N245 ); } // AZBEANB2.3105
    /** sql column name of N247 */ // AZBEANB2.3010
    public static final String snIsHidden = "isHidden"; // AZBEANB2.3025
    /** N247 */ // AZBEANB2.2020
    public Boolean getIsHidden() { // AZBEANB2.2050
    	return N247; } // AZBEANB2.2080
    public void setIsHidden( Boolean _N247 ) { // AZBEANB2.2110
    	N247 = _N247; } // AZBEANB2.2260
    /** whether N247 changed since read from db */ // AZBEANB2.3060
    public boolean isHiddenChanged() { // AZBEANB2.3075
    	if ( SN247 == null ) return N247 != null; // AZBEANB2.3090
    	else return ! SN247.equals( N247 ); } // AZBEANB2.3105
    /** sql column name of N248 */ // AZBEANB2.3010
    public static final String snIsSelectTick = "isSelectTick"; // AZBEANB2.3025
    /** N248 */ // AZBEANB2.2020
    public Boolean getIsSelectTick() { // AZBEANB2.2050
    	return N248; } // AZBEANB2.2080
    public void setIsSelectTick( Boolean _N248 ) { // AZBEANB2.2110
    	N248 = _N248; } // AZBEANB2.2260
    /** whether N248 changed since read from db */ // AZBEANB2.3060
    public boolean isSelectTickChanged() { // AZBEANB2.3075
    	if ( SN248 == null ) return N248 != null; // AZBEANB2.3090
    	else return ! SN248.equals( N248 ); } // AZBEANB2.3105
    /** sql column name of N249 */ // AZBEANB2.3010
    public static final String snIsSelectFlag = "isSelectFlag"; // AZBEANB2.3025
    /** N249 */ // AZBEANB2.2020
    public Boolean getIsSelectFlag() { // AZBEANB2.2050
    	return N249; } // AZBEANB2.2080
    public void setIsSelectFlag( Boolean _N249 ) { // AZBEANB2.2110
    	N249 = _N249; } // AZBEANB2.2260
    /** whether N249 changed since read from db */ // AZBEANB2.3060
    public boolean isSelectFlagChanged() { // AZBEANB2.3075
    	if ( SN249 == null ) return N249 != null; // AZBEANB2.3090
    	else return ! SN249.equals( N249 ); } // AZBEANB2.3105
    /** sql column name of N250 */ // AZBEANB2.3010
    public static final String snRevisedTime = "revisedTime"; // AZBEANB2.3025
    /** N250 */ // AZBEANB2.2020
    public Double getRevisedTime() { // AZBEANB2.2050
    	return N250; } // AZBEANB2.2080
    public void setRevisedTime( Double _N250 ) { // AZBEANB2.2110
    	N250 = _N250; } // AZBEANB2.2260
    /** whether N250 changed since read from db */ // AZBEANB2.3060
    public boolean revisedTimeChanged() { // AZBEANB2.3075
    	if ( SN250 == null ) return N250 != null; // AZBEANB2.3090
    	else return ! SN250.equals( N250 ); } // AZBEANB2.3105
    /** sql column name of N251 */ // AZBEANB2.3010
    public static final String snRevisedDate = "revisedDate"; // AZBEANB2.3025
    /** N251 */ // AZBEANB2.2020
    public java.sql.Date getRevisedDate() { // AZBEANB2.2050
    	return N251; } // AZBEANB2.2080
    public void setRevisedDate( java.sql.Date _N251 ) { // AZBEANB2.2110
    	N251 = _N251; } // AZBEANB2.2260
    /** whether N251 changed since read from db */ // AZBEANB2.3060
    public boolean revisedDateChanged() { // AZBEANB2.3075
    	if ( SN251 == null ) return N251 != null; // AZBEANB2.3090
    	else return ! SN251.equals( N251 ); } // AZBEANB2.3105
    // AZBEAN03 Main Method // AZBEAN03.1025
    // main class  This code is executed when this class is instantiated // AZBEAN03.1040
    /** arCustomerBillto */ // AZBEAN03.1055
    public beanAR2011() { // AZBEAN03.1070
    	reindex(); } // AZBEAN03.1085
    /** arCustomerBillto */ // AZBEAN03.1100
    public beanAR2011( String r_key0,String r_key1 ) { // AZBEAN03.1135
    	readData( r_key0,r_key1, true ); reindex(); } // AZBEAN03.1170
     // AZBEANF1 Data Read// AZBEANF1.1110
    public boolean read( String conditions ) { // AZBEANF1.1130
    	try { // AZBEANF1.1145
    		ResultSet rsData = Global.executeQuery( "SELECT  customerId , customerBilltoId  FROM aparCustomerBillto WHERE "+conditions ); // AZBEANF1.1190
    		if ( rsData == null ) { padData(); return false; } // AZBEANF1.1205
    		currentKey = 0; rsData.beforeFirst(); selectedKeys.clear(); // AZBEANF1.1220
    		while ( rsData.next() ) { // AZBEANF1.1235
    			varArray<String> key = new varArray<>(); // AZBEANF1.1250
    			key.add( rsData.getString( "customerId" ) ); // AZBEANF1.1270
    			key.add( rsData.getString( "customerBilltoId" ) ); // AZBEANF1.1270
    			selectedKeys.add( key ); } // AZBEANF1.1290
    		 try { rsData.close(); } catch ( Exception ignored ) {}  // AZBEANF1.1305
    		numResults = selectedKeys.size(); return setData(); // AZBEANF1.1320
    	} catch ( Exception e ){ if ( e.getMessage() != null )if ( e.getMessage().contains( "object is closed" ) ) // AZBEANF1.1335
    		return read( conditions ); padData(); return false; } // AZBEANF1.1350
    } // AZBEANF1.1365
    public boolean readNext() { // AZBEANF1.1385
    	if ( currentKey +1 < numResults ) { currentKey++; return setData(); } // AZBEANF1.1400
    	else { padData(); return false; } // AZBEANF1.1410
    } // AZBEANF1.1420
    public boolean readData( String r_key0,String r_key1 ) { // AZBEANF1.1455
    	return readData( r_key0,r_key1, false ); } // AZBEANF1.1490
    public boolean readData( String r_key0,String r_key1, boolean copy ) { // AZBEANF1.1530
    	if ( r_key0 == null || r_key0.isEmpty() ) { currentKey = 0; selectedKeys.clear(); padData(); return false; } // AZBEANF1.1550
    	try { // AZBEANF1.1565
    		ResultSet rsData = Global.executeQuery( "SELECT  customerId , customerBilltoId  FROM aparCustomerBillto WHERE  customerId = '"+r_key0 + "' AND customerBilltoId = '"+r_key1 + "' " ); // AZBEANF1.1640
    		currentKey = 0; rsData.first(); selectedKeys.clear(); // AZBEANF1.1655
    		varArray<String> key = new varArray<>(); // AZBEANF1.1670
    		key.add( rsData.getString( "customerId" ) ); // AZBEANF1.1690
    		key.add( rsData.getString( "customerBilltoId" ) ); // AZBEANF1.1690
    		selectedKeys.add( key ); try { rsData.close(); } catch ( Exception err){} // AZBEANF1.1715
    		if ( r_key0.trim().equalsIgnoreCase( key.get( 0 ).trim() ) && r_key1.trim().equalsIgnoreCase( key.get( 1 ).trim() )  ) { // AZBEANF1.1755
    			numResults = 1; setData(); try { rsData.close(); } catch ( Exception ignored ) {} // AZBEANF1.1775
    		return true; } // AZBEANF1.1785
    		else { padData(); } return false; } // AZBEANF1.1795
    	catch ( Exception e ){// AZBEANF1.1810
    		if ( copy && ! r_key1.isEmpty() && readAllOf(  r_key0 ) ) { // AZBEANF1.1895
    			lookupAll lookupCopy = new lookupAll( new javax.swing.JFrame(), true, 20, 50, "AR", "2011", "MASTER", MASTER_index," 1=0 AND " ); //BEANF1.1925
    			String conditions = " 1=1 AND "; // AZBEANF1.1940
    		if ( ! C000.isEmpty() ) conditions += "aparCustomerBillto.customerId = '"+ C000 +"' AND "; //BEANF1.1960
    			lookupCopy.conditions = conditions; // AZBEANF1.1980
    			lookupCopy.refresh(); // AZBEANF1.1990
    			lookupCopy.setTitle( "Copying to "+ r_key0 +"-"+ r_key1 +"-. Select record to copy from: " ); // AZBEANF1.2025
    			lookupCopy.setModal( true ); lookupCopy.setVisible( true ); // AZBEANF1.2040
    			try { readData( lookupCopy.selectedKey.get( 0 ),lookupCopy.selectedKey.get( 1 ), false ); // AZBEANF1.2080
    				beanAll clonerBean = new beanAll( "AR", "2011" ); // AZBEANF1.2095
    				clonerBean.copy( new varArray<>( lookupCopy.selectedKey.get( 0 ), lookupCopy.selectedKey.get( 1 ) ), new varArray<>( r_key0, r_key1 ), false ); // AZBEANF1.2165
    			} // AZBEANF1.2180
    		catch ( Exception err ) { // AZBEANF1.2195
    			if ( err.getMessage().contains( "object is closed" ) ) return readData( r_key0, r_key1, copy ); // AZBEANF1.2230
    			padData(); } // AZBEANF1.2245
    		lookupCopy.dispose(); // AZBEANF1.2260
    		C000 = r_key0; C001 = r_key1; // AZBEANF1.2290
    		return false; // AZBEANF1.2305
    	} // AZBEANF1.2320
    	padData(); // AZBEANF1.2335
    	C000 = r_key0; C001 = r_key1; // AZBEANF1.2365
    	return false; } // AZBEANF1.2380
    } // AZBEANF1.2390
    /**Records of full/partial id*/ public boolean readAllOf( String... someOfId ) { return super.readAllOf( someOfId, idSqlNames ); } // AZBEANF1.2410
    /** Adopt value of current record */ public boolean setData(){// AZBEANF1.2425
    	if ( selectedKeys.isEmpty() ) { padData(); return false; } // AZBEANF1.2440
    ResultSet rsData=Global.executeQuery("SELECT * FROM aparCustomerBillto WHERE  customerId = '"+selectedKeys.get(currentKey).get(0) + "' and customerBilltoId = '"+selectedKeys.get(currentKey).get(1) + "' ");// AZBEANF1.2480
    try { if ( rsData == null ) { padData(); return false; } else { rsData.first(); } // AZBEANF1.2495
    if ( currentKey > numResults || numResults <= 0 ){ padData(); return false; } // AZBEANF1.2510
    String temp; // AZBEANF1.2525
    try { temp = rsData.getString( "customerBilltoDesc" ); if ( temp != null ) { A001 = temp.trim(); } else { A001 = ""; } } catch ( Exception er ) { A001 = ""; } SA001 = A001; // AZBEANF1.3140
    try { temp = rsData.getString( "nickname" ); if ( temp != null ) { A002 = temp.trim(); } else { A002 = ""; } } catch ( Exception er ) { A002 = ""; } SA002 = A002; // AZBEANF1.3140
    try { temp = rsData.getString( "addressLine1" ); if ( temp != null ) { A003 = temp.trim(); } else { A003 = ""; } } catch ( Exception er ) { A003 = ""; } SA003 = A003; // AZBEANF1.3140
    try { temp = rsData.getString( "addressLine2" ); if ( temp != null ) { A004 = temp.trim(); } else { A004 = ""; } } catch ( Exception er ) { A004 = ""; } SA004 = A004; // AZBEANF1.3140
    try { temp = rsData.getString( "addressLine3" ); if ( temp != null ) { A005 = temp.trim(); } else { A005 = ""; } } catch ( Exception er ) { A005 = ""; } SA005 = A005; // AZBEANF1.3140
    try { temp = rsData.getString( "alphaKey" ); if ( temp != null ) { A006 = temp.trim().toUpperCase(); } else { A006 = ""; } } catch ( Exception er ) { A006 = ""; } SA006 = A006; // AZBEANF1.3140
    try { temp = rsData.getString( "city" ); if ( temp != null ) { A007 = temp.trim(); } else { A007 = ""; } } catch ( Exception er ) { A007 = ""; } SA007 = A007; // AZBEANF1.3140
    try { temp = rsData.getString( "countryId" ); if ( temp != null ) { A008 = temp.trim().toUpperCase(); } else { A008 = ""; } } catch ( Exception er ) { A008 = ""; } SA008 = A008; // AZBEANF1.3140
    try { temp = rsData.getString( "countryStateId" ); if ( temp != null ) { A009 = temp.trim().toUpperCase(); } else { A009 = ""; } } catch ( Exception er ) { A009 = ""; } SA009 = A009; // AZBEANF1.3140
    try { temp = rsData.getString( "cityStateAndZip" ); if ( temp != null ) { A010 = temp.trim(); } else { A010 = ""; } } catch ( Exception er ) { A010 = ""; } SA010 = A010; // AZBEANF1.3140
    try { temp = rsData.getString( "postalCode" ); if ( temp != null ) { A011 = temp.trim().toUpperCase(); } else { A011 = ""; } } catch ( Exception er ) { A011 = ""; } SA011 = A011; // AZBEANF1.3140
    try { temp = rsData.getString( "imageId" ); if ( temp != null ) { A012 = temp.trim().toUpperCase(); } else { A012 = ""; } } catch ( Exception er ) { A012 = ""; } SA012 = A012; // AZBEANF1.3140
    try { temp = rsData.getString( "timeZone" ); if ( temp != null ) { A013 = temp.trim().toUpperCase(); } else { A013 = ""; } } catch ( Exception er ) { A013 = ""; } SA013 = A013; // AZBEANF1.3140
    try { temp = rsData.getString( "companyPhone1" ); if ( temp != null ) { A014 = temp.trim(); } else { A014 = ""; } } catch ( Exception er ) { A014 = ""; } SA014 = A014; // AZBEANF1.3140
    try { temp = rsData.getString( "companyPhone2" ); if ( temp != null ) { A015 = temp.trim(); } else { A015 = ""; } } catch ( Exception er ) { A015 = ""; } SA015 = A015; // AZBEANF1.3140
    try { temp = rsData.getString( "companyFax" ); if ( temp != null ) { A016 = temp.trim(); } else { A016 = ""; } } catch ( Exception er ) { A016 = ""; } SA016 = A016; // AZBEANF1.3140
    try { temp = rsData.getString( "companyPhone3" ); if ( temp != null ) { A017 = temp.trim(); } else { A017 = ""; } } catch ( Exception er ) { A017 = ""; } SA017 = A017; // AZBEANF1.3140
    try { temp = rsData.getString( "currencyId" ); if ( temp != null ) { A018 = temp.trim().toUpperCase(); } else { A018 = ""; } } catch ( Exception er ) { A018 = ""; } SA018 = A018; // AZBEANF1.3140
    try { temp = rsData.getString( "webAddress" ); if ( temp != null ) { A019 = temp.trim(); } else { A019 = ""; } } catch ( Exception er ) { A019 = ""; } SA019 = A019; // AZBEANF1.3140
    try { temp = rsData.getString( "attention" ); if ( temp != null ) { A020 = temp.trim(); } else { A020 = ""; } } catch ( Exception er ) { A020 = ""; } SA020 = A020; // AZBEANF1.3140
    try { temp = rsData.getString( "contact" ); if ( temp != null ) { A021 = temp.trim(); } else { A021 = ""; } } catch ( Exception er ) { A021 = ""; } SA021 = A021; // AZBEANF1.3140
    try { temp = rsData.getString( "attentionName" ); if ( temp != null ) { A022 = temp.trim(); } else { A022 = ""; } } catch ( Exception er ) { A022 = ""; } SA022 = A022; // AZBEANF1.3140
    try { temp = rsData.getString( "contactName" ); if ( temp != null ) { A023 = temp.trim(); } else { A023 = ""; } } catch ( Exception er ) { A023 = ""; } SA023 = A023; // AZBEANF1.3140
    try { temp = rsData.getString( "attentionEmail" ); if ( temp != null ) { A024 = temp.trim(); } else { A024 = ""; } } catch ( Exception er ) { A024 = ""; } SA024 = A024; // AZBEANF1.3140
    try { temp = rsData.getString( "contactEmail" ); if ( temp != null ) { A025 = temp.trim(); } else { A025 = ""; } } catch ( Exception er ) { A025 = ""; } SA025 = A025; // AZBEANF1.3140
    try { temp = rsData.getString( "contactPhone" ); if ( temp != null ) { A026 = temp.trim(); } else { A026 = ""; } } catch ( Exception er ) { A026 = ""; } SA026 = A026; // AZBEANF1.3140
    try { temp = rsData.getString( "certificationEmail" ); if ( temp != null ) { A027 = temp.trim(); } else { A027 = ""; } } catch ( Exception er ) { A027 = ""; } SA027 = A027; // AZBEANF1.3140
    try { temp = rsData.getString( "invoiceEmail" ); if ( temp != null ) { A028 = temp.trim(); } else { A028 = ""; } } catch ( Exception er ) { A028 = ""; } SA028 = A028; // AZBEANF1.3140
    try { temp = rsData.getString( "statementEmail" ); if ( temp != null ) { A029 = temp.trim(); } else { A029 = ""; } } catch ( Exception er ) { A029 = ""; } SA029 = A029; // AZBEANF1.3140
    try { A030 = rsData.getString( "commentBox" ); } catch ( Exception err ) { A030 = ""; } if ( A030 == null ) { A030 = ""; } SA030 = A030; // AZBEANF1.3230
    try { temp = rsData.getString( "packagingTypeId" ); if ( temp != null ) { A031 = temp.trim().toUpperCase(); } else { A031 = ""; } } catch ( Exception er ) { A031 = ""; } SA031 = A031; // AZBEANF1.3140
    try { temp = rsData.getString( "unitOfPrice" ); if ( temp != null ) { A032 = temp.trim().toUpperCase(); } else { A032 = ""; } } catch ( Exception er ) { A032 = ""; } SA032 = A032; // AZBEANF1.3140
    try { temp = rsData.getString( "productionSortOrder" ); if ( temp != null ) { A033 = temp.trim(); } else { A033 = ""; } } catch ( Exception er ) { A033 = ""; } SA033 = A033; // AZBEANF1.3140
    try { temp = rsData.getString( "paymentsAppliedBy" ); if ( temp != null ) { A034 = temp.trim().toUpperCase(); } else { A034 = ""; } } catch ( Exception er ) { A034 = ""; } SA034 = A034; // AZBEANF1.3140
    try { temp = rsData.getString( "manager" ); if ( temp != null ) { A035 = temp.trim().toUpperCase(); } else { A035 = ""; } } catch ( Exception er ) { A035 = ""; } SA035 = A035; // AZBEANF1.3140
    try { temp = rsData.getString( "ouraccount" ); if ( temp != null ) { A036 = temp.trim(); } else { A036 = ""; } } catch ( Exception er ) { A036 = ""; } SA036 = A036; // AZBEANF1.3140
    try { temp = rsData.getString( "priority" ); if ( temp != null ) { A037 = temp.trim(); } else { A037 = ""; } } catch ( Exception er ) { A037 = ""; } SA037 = A037; // AZBEANF1.3140
    try { temp = rsData.getString( "lastInvoice" ); if ( temp != null ) { A038 = temp.trim().toUpperCase(); } else { A038 = ""; } } catch ( Exception er ) { A038 = ""; } SA038 = A038; // AZBEANF1.3140
    try { temp = rsData.getString( "lastWorkOrder" ); if ( temp != null ) { A039 = temp.trim(); } else { A039 = ""; } } catch ( Exception er ) { A039 = ""; } SA039 = A039; // AZBEANF1.3140
    try { temp = rsData.getString( "lastPaymentCheck" ); if ( temp != null ) { A040 = temp.trim().toUpperCase(); } else { A040 = ""; } } catch ( Exception er ) { A040 = ""; } SA040 = A040; // AZBEANF1.3140
    try { temp = rsData.getString( "upsAccount" ); if ( temp != null ) { A041 = temp.trim().toUpperCase(); } else { A041 = ""; } } catch ( Exception er ) { A041 = ""; } SA041 = A041; // AZBEANF1.3140
    try { temp = rsData.getString( "fedExAccount" ); if ( temp != null ) { A042 = temp.trim().toUpperCase(); } else { A042 = ""; } } catch ( Exception er ) { A042 = ""; } SA042 = A042; // AZBEANF1.3140
    try { temp = rsData.getString( "customerShipToId" ); if ( temp != null ) { A043 = temp.trim().toUpperCase(); } else { A043 = ""; } } catch ( Exception er ) { A043 = ""; } SA043 = A043; // AZBEANF1.3140
    try { temp = rsData.getString( "defaultLocation" ); if ( temp != null ) { A044 = temp.trim().toUpperCase(); } else { A044 = ""; } } catch ( Exception er ) { A044 = ""; } SA044 = A044; // AZBEANF1.3140
    try { temp = rsData.getString( "arTermsId" ); if ( temp != null ) { A045 = temp.trim().toUpperCase(); } else { A045 = ""; } } catch ( Exception er ) { A045 = ""; } SA045 = A045; // AZBEANF1.3140
    try { temp = rsData.getString( "creditLimitId" ); if ( temp != null ) { A046 = temp.trim().toUpperCase(); } else { A046 = ""; } } catch ( Exception er ) { A046 = ""; } SA046 = A046; // AZBEANF1.3140
    try { temp = rsData.getString( "financeChargeId" ); if ( temp != null ) { A047 = temp.trim().toUpperCase(); } else { A047 = ""; } } catch ( Exception er ) { A047 = ""; } SA047 = A047; // AZBEANF1.3140
    try { temp = rsData.getString( "packageTypeId" ); if ( temp != null ) { A048 = temp.trim().toUpperCase(); } else { A048 = ""; } } catch ( Exception er ) { A048 = ""; } SA048 = A048; // AZBEANF1.3140
    try { temp = rsData.getString( "salesGroup" ); if ( temp != null ) { A049 = temp.trim().toUpperCase(); } else { A049 = ""; } } catch ( Exception er ) { A049 = ""; } SA049 = A049; // AZBEANF1.3140
    try { temp = rsData.getString( "shipZoneId" ); if ( temp != null ) { A050 = temp.trim().toUpperCase(); } else { A050 = ""; } } catch ( Exception er ) { A050 = ""; } SA050 = A050; // AZBEANF1.3140
    try { temp = rsData.getString( "shipMethodId" ); if ( temp != null ) { A051 = temp.trim().toUpperCase(); } else { A051 = ""; } } catch ( Exception er ) { A051 = ""; } SA051 = A051; // AZBEANF1.3140
    try { temp = rsData.getString( "qbCompanyName" ); if ( temp != null ) { A052 = temp.trim(); } else { A052 = ""; } } catch ( Exception er ) { A052 = ""; } SA052 = A052; // AZBEANF1.3140
    try { temp = rsData.getString( "quickbooksCustomerName" ); if ( temp != null ) { A053 = temp.trim().toUpperCase(); } else { A053 = ""; } } catch ( Exception er ) { A053 = ""; } SA053 = A053; // AZBEANF1.3140
    try { temp = rsData.getString( "customerGroupId" ); if ( temp != null ) { A054 = temp.trim().toUpperCase(); } else { A054 = ""; } } catch ( Exception er ) { A054 = ""; } SA054 = A054; // AZBEANF1.3140
    try { temp = rsData.getString( "customerLevelId" ); if ( temp != null ) { A055 = temp.trim().toUpperCase(); } else { A055 = ""; } } catch ( Exception er ) { A055 = ""; } SA055 = A055; // AZBEANF1.3140
    try { temp = rsData.getString( "customerClassId" ); if ( temp != null ) { A056 = temp.trim().toUpperCase(); } else { A056 = ""; } } catch ( Exception er ) { A056 = ""; } SA056 = A056; // AZBEANF1.3140
    try { temp = rsData.getString( "quickbooksCustomerClass" ); if ( temp != null ) { A057 = temp.trim().toUpperCase(); } else { A057 = ""; } } catch ( Exception er ) { A057 = ""; } SA057 = A057; // AZBEANF1.3140
    try { temp = rsData.getString( "blanketPo" ); if ( temp != null ) { A058 = temp.trim().toUpperCase(); } else { A058 = ""; } } catch ( Exception er ) { A058 = ""; } SA058 = A058; // AZBEANF1.3140
    try { temp = rsData.getString( "federalTaxId" ); if ( temp != null ) { A059 = temp.trim().toUpperCase(); } else { A059 = ""; } } catch ( Exception er ) { A059 = ""; } SA059 = A059; // AZBEANF1.3140
    try { temp = rsData.getString( "priceListId" ); if ( temp != null ) { A060 = temp.trim().toUpperCase(); } else { A060 = ""; } } catch ( Exception er ) { A060 = ""; } SA060 = A060; // AZBEANF1.3140
    try { temp = rsData.getString( "salesTerritoryId" ); if ( temp != null ) { A061 = temp.trim().toUpperCase(); } else { A061 = ""; } } catch ( Exception er ) { A061 = ""; } SA061 = A061; // AZBEANF1.3140
    try { temp = rsData.getString( "salesTax" ); if ( temp != null ) { A062 = temp.trim().toUpperCase(); } else { A062 = ""; } } catch ( Exception er ) { A062 = ""; } SA062 = A062; // AZBEANF1.3140
    try { temp = rsData.getString( "taxExemptId" ); if ( temp != null ) { A063 = temp.trim(); } else { A063 = ""; } } catch ( Exception er ) { A063 = ""; } SA063 = A063; // AZBEANF1.3140
    try { temp = rsData.getString( "certificationChargeCode" ); if ( temp != null ) { A064 = temp.trim().toUpperCase(); } else { A064 = ""; } } catch ( Exception er ) { A064 = ""; } SA064 = A064; // AZBEANF1.3140
    try { temp = rsData.getString( "packChargeCode" ); if ( temp != null ) { A065 = temp.trim().toUpperCase(); } else { A065 = ""; } } catch ( Exception er ) { A065 = ""; } SA065 = A065; // AZBEANF1.3140
    try { temp = rsData.getString( "unpackChargeCode" ); if ( temp != null ) { A066 = temp.trim().toUpperCase(); } else { A066 = ""; } } catch ( Exception er ) { A066 = ""; } SA066 = A066; // AZBEANF1.3140
    try { temp = rsData.getString( "wastetreatmentChargeCode" ); if ( temp != null ) { A067 = temp.trim().toUpperCase(); } else { A067 = ""; } } catch ( Exception er ) { A067 = ""; } SA067 = A067; // AZBEANF1.3140
    try { temp = rsData.getString( "energychargecode" ); if ( temp != null ) { A068 = temp.trim().toUpperCase(); } else { A068 = ""; } } catch ( Exception er ) { A068 = ""; } SA068 = A068; // AZBEANF1.3140
    try { temp = rsData.getString( "chargeCode1" ); if ( temp != null ) { A069 = temp.trim().toUpperCase(); } else { A069 = ""; } } catch ( Exception er ) { A069 = ""; } SA069 = A069; // AZBEANF1.3140
    try { temp = rsData.getString( "chargeCode2" ); if ( temp != null ) { A070 = temp.trim().toUpperCase(); } else { A070 = ""; } } catch ( Exception er ) { A070 = ""; } SA070 = A070; // AZBEANF1.3140
    try { temp = rsData.getString( "productCodeId" ); if ( temp != null ) { A071 = temp.trim().toUpperCase(); } else { A071 = ""; } } catch ( Exception er ) { A071 = ""; } SA071 = A071; // AZBEANF1.3140
    try { temp = rsData.getString( "nadcapcertCode" ); if ( temp != null ) { A072 = temp.trim().toUpperCase(); } else { A072 = ""; } } catch ( Exception er ) { A072 = ""; } SA072 = A072; // AZBEANF1.3140
    try { temp = rsData.getString( "taxResalesNumber" ); if ( temp != null ) { A073 = temp.trim(); } else { A073 = ""; } } catch ( Exception er ) { A073 = ""; } SA073 = A073; // AZBEANF1.3140
    try { temp = rsData.getString( "salutationId" ); if ( temp != null ) { A074 = temp.trim().toUpperCase(); } else { A074 = ""; } } catch ( Exception er ) { A074 = ""; } SA074 = A074; // AZBEANF1.3140
    try { temp = rsData.getString( "firstName" ); if ( temp != null ) { A075 = temp.trim(); } else { A075 = ""; } } catch ( Exception er ) { A075 = ""; } SA075 = A075; // AZBEANF1.3140
    try { temp = rsData.getString( "middleInitial" ); if ( temp != null ) { A076 = temp.trim().toUpperCase(); } else { A076 = ""; } } catch ( Exception er ) { A076 = ""; } SA076 = A076; // AZBEANF1.3140
    try { temp = rsData.getString( "lastName" ); if ( temp != null ) { A077 = temp.trim(); } else { A077 = ""; } } catch ( Exception er ) { A077 = ""; } SA077 = A077; // AZBEANF1.3140
    try { A079 = rsData.getString( "billtoBillingNotes" ); } catch ( Exception err ) { A079 = ""; } if ( A079 == null ) { A079 = ""; } SA079 = A079; // AZBEANF1.3230
    try { temp = rsData.getString( "priceChangedBy" ); if ( temp != null ) { A080 = temp.trim().toUpperCase(); } else { A080 = ""; } } catch ( Exception er ) { A080 = ""; } SA080 = A080; // AZBEANF1.3140
    try { temp = rsData.getString( "qbSalutation" ); if ( temp != null ) { A081 = temp.trim().toUpperCase(); } else { A081 = ""; } } catch ( Exception er ) { A081 = ""; } SA081 = A081; // AZBEANF1.3140
    try { temp = rsData.getString( "qbFirstName" ); if ( temp != null ) { A082 = temp.trim(); } else { A082 = ""; } } catch ( Exception er ) { A082 = ""; } SA082 = A082; // AZBEANF1.3140
    try { temp = rsData.getString( "qbMiddleName" ); if ( temp != null ) { A083 = temp.trim(); } else { A083 = ""; } } catch ( Exception er ) { A083 = ""; } SA083 = A083; // AZBEANF1.3140
    try { temp = rsData.getString( "qbLastName" ); if ( temp != null ) { A084 = temp.trim(); } else { A084 = ""; } } catch ( Exception er ) { A084 = ""; } SA084 = A084; // AZBEANF1.3140
    try { temp = rsData.getString( "qbCellPhone" ); if ( temp != null ) { A085 = temp.trim(); } else { A085 = ""; } } catch ( Exception er ) { A085 = ""; } SA085 = A085; // AZBEANF1.3140
    try { temp = rsData.getString( "qbEmail" ); if ( temp != null ) { A086 = temp.trim(); } else { A086 = ""; } } catch ( Exception er ) { A086 = ""; } SA086 = A086; // AZBEANF1.3140
    try { temp = rsData.getString( "qbClass" ); if ( temp != null ) { A087 = temp.trim(); } else { A087 = ""; } } catch ( Exception er ) { A087 = ""; } SA087 = A087; // AZBEANF1.3140
    try { temp = rsData.getString( "qbCustomerTitle" ); if ( temp != null ) { A088 = temp.trim().toUpperCase(); } else { A088 = ""; } } catch ( Exception er ) { A088 = ""; } SA088 = A088; // AZBEANF1.3140
    try { temp = rsData.getString( "creditStatus" ); if ( temp != null ) { A090 = temp.trim().toUpperCase(); } else { A090 = ""; } } catch ( Exception er ) { A090 = ""; } SA090 = A090; // AZBEANF1.3140
    try { temp = rsData.getString( "siteId" ); if ( temp != null ) { A099 = temp.trim().toUpperCase(); } else { A099 = ""; } } catch ( Exception er ) { A099 = ""; } SA099 = A099; // AZBEANF1.3140
    try { temp = rsData.getString( "revisedBy" ); if ( temp != null ) { A101 = temp.trim(); } else { A101 = ""; } } catch ( Exception er ) { A101 = ""; } SA101 = A101; // AZBEANF1.3140
    try { temp = rsData.getString( "customerId" ); if ( temp != null ) { C000 = temp.trim().toUpperCase(); } else { C000 = ""; } } catch ( Exception er ) { C000 = ""; } SC000 = C000; // AZBEANF1.3140
    try { temp = rsData.getString( "customerBilltoId" ); if ( temp != null ) { C001 = temp.trim().toUpperCase(); } else { C001 = ""; } } catch ( Exception er ) { C001 = ""; } SC001 = C001; // AZBEANF1.3140
    	try { N000 = rsData.getDate( "customerSince" ); } catch ( Exception ignored ) {} if ( N000 == null ) SN000 = null; else SN000 = new Date( N000.getTime() ); // AZBEANF1.5080
    	try { N001 = rsData.getDate( "firstOrderDate" ); } catch ( Exception ignored ) {} if ( N001 == null ) SN001 = null; else SN001 = new Date( N001.getTime() ); // AZBEANF1.5080
    	try { N002 = rsData.getDate( "firstPaymentDate" ); } catch ( Exception ignored ) {} if ( N002 == null ) SN002 = null; else SN002 = new Date( N002.getTime() ); // AZBEANF1.5080
    	try { N003 = rsData.getDate( "firstContactDate" ); } catch ( Exception ignored ) {} if ( N003 == null ) SN003 = null; else SN003 = new Date( N003.getTime() ); // AZBEANF1.5080
    	try { N004 = rsData.getDate( "firstStatementDate" ); } catch ( Exception ignored ) {} if ( N004 == null ) SN004 = null; else SN004 = new Date( N004.getTime() ); // AZBEANF1.5080
    	try { N005 = rsData.getDate( "historyStartDate" ); } catch ( Exception ignored ) {} if ( N005 == null ) SN005 = null; else SN005 = new Date( N005.getTime() ); // AZBEANF1.5080
    	try { N006 = rsData.getDate( "lastOrderDate" ); } catch ( Exception ignored ) {} if ( N006 == null ) SN006 = null; else SN006 = new Date( N006.getTime() ); // AZBEANF1.5080
    	try { N007 = rsData.getDate( "lastPaymentDate" ); } catch ( Exception ignored ) {} if ( N007 == null ) SN007 = null; else SN007 = new Date( N007.getTime() ); // AZBEANF1.5080
    	try { N008 = rsData.getDate( "lastContactDate" ); } catch ( Exception ignored ) {} if ( N008 == null ) SN008 = null; else SN008 = new Date( N008.getTime() ); // AZBEANF1.5080
    	try { N009 = rsData.getDate( "lastStatementDate" ); } catch ( Exception ignored ) {} if ( N009 == null ) SN009 = null; else SN009 = new Date( N009.getTime() ); // AZBEANF1.5080
    	try { N010 = rsData.getDate( "firstInvoiceDate" ); } catch ( Exception ignored ) {} if ( N010 == null ) SN010 = null; else SN010 = new Date( N010.getTime() ); // AZBEANF1.5080
    	try { N011 = rsData.getDate( "lastInvoiceDate" ); } catch ( Exception ignored ) {} if ( N011 == null ) SN011 = null; else SN011 = new Date( N011.getTime() ); // AZBEANF1.5080
    	try { N012 = rsData.getDate( "arTicklerDate" ); } catch ( Exception ignored ) {} if ( N012 == null ) SN012 = null; else SN012 = new Date( N012.getTime() ); // AZBEANF1.5080
    	try { N013 = rsData.getDate( "agingDate" ); } catch ( Exception ignored ) {} if ( N013 == null ) SN013 = null; else SN013 = new Date( N013.getTime() ); // AZBEANF1.5080
    	try { N014 = rsData.getDate( "paymentPromiseDate" ); } catch ( Exception ignored ) {} if ( N014 == null ) SN014 = null; else SN014 = new Date( N014.getTime() ); // AZBEANF1.5080
    try { N015 = rsData.getBoolean( "isTaxable" ); } catch ( Exception err ) { N015 = false; } if ( N015 == null ) { N015 = false; } SN015 = N015;// AZBEANF1.5530
    try { N016 = rsData.getBoolean( "isFinanceCharge" ); } catch ( Exception err ) { N016 = false; } if ( N016 == null ) { N016 = false; } SN016 = N016;// AZBEANF1.5530
    try { N017 = rsData.getBoolean( "isBillable" ); } catch ( Exception err ) { N017 = false; } if ( N017 == null ) { N017 = false; } SN017 = N017;// AZBEANF1.5530
    try { N018 = rsData.getDouble( "paymentPromiseAmount" ); } catch ( Exception err ) { N018 = 0D; } if ( N018 == null) {N018 = 0D; } SN018 = N018; // AZBEANF1.4040
    try { N019 = rsData.getInt( "financeChargeDaysLimit" ); } catch ( Exception err ) { N019 = 0; } if ( N019 == null) {N019 = 0; } SN019 = N019; // AZBEANF1.4040
    try { N020 = rsData.getDouble( "currentDue" ); } catch ( Exception err ) { N020 = 0D; } if ( N020 == null) {N020 = 0D; } SN020 = N020; // AZBEANF1.4040
    try { N021 = rsData.getDouble( "balance3160Days" ); } catch ( Exception err ) { N021 = 0D; } if ( N021 == null) {N021 = 0D; } SN021 = N021; // AZBEANF1.4040
    try { N022 = rsData.getDouble( "balance6190Days" ); } catch ( Exception err ) { N022 = 0D; } if ( N022 == null) {N022 = 0D; } SN022 = N022; // AZBEANF1.4040
    try { N023 = rsData.getDouble( "balance91120Days" ); } catch ( Exception err ) { N023 = 0D; } if ( N023 == null) {N023 = 0D; } SN023 = N023; // AZBEANF1.4040
    try { N024 = rsData.getDouble( "balance121150Days" ); } catch ( Exception err ) { N024 = 0D; } if ( N024 == null) {N024 = 0D; } SN024 = N024; // AZBEANF1.4040
    try { N025 = rsData.getDouble( "balance151180Days" ); } catch ( Exception err ) { N025 = 0D; } if ( N025 == null) {N025 = 0D; } SN025 = N025; // AZBEANF1.4040
    try { N026 = rsData.getDouble( "balance181210Days" ); } catch ( Exception err ) { N026 = 0D; } if ( N026 == null) {N026 = 0D; } SN026 = N026; // AZBEANF1.4040
    try { N027 = rsData.getDouble( "balance211240Days" ); } catch ( Exception err ) { N027 = 0D; } if ( N027 == null) {N027 = 0D; } SN027 = N027; // AZBEANF1.4040
    try { N028 = rsData.getDouble( "balance241Days" ); } catch ( Exception err ) { N028 = 0D; } if ( N028 == null) {N028 = 0D; } SN028 = N028; // AZBEANF1.4040
    try { N029 = rsData.getDouble( "newFinanceCharge" ); } catch ( Exception err ) { N029 = 0D; } if ( N029 == null) {N029 = 0D; } SN029 = N029; // AZBEANF1.4040
    try { N030 = rsData.getDouble( "unpaidFinanceCharges" ); } catch ( Exception err ) { N030 = 0D; } if ( N030 == null) {N030 = 0D; } SN030 = N030; // AZBEANF1.4040
    try { N031 = rsData.getDouble( "onAccount" ); } catch ( Exception err ) { N031 = 0D; } if ( N031 == null) {N031 = 0D; } SN031 = N031; // AZBEANF1.4040
    try { N032 = rsData.getDouble( "ytdFinanceCharge" ); } catch ( Exception err ) { N032 = 0D; } if ( N032 == null) {N032 = 0D; } SN032 = N032; // AZBEANF1.4040
    try { N033 = rsData.getDouble( "lyFinanceCharge" ); } catch ( Exception err ) { N033 = 0D; } if ( N033 == null) {N033 = 0D; } SN033 = N033; // AZBEANF1.4040
    try { N034 = rsData.getDouble( "balanceDue" ); } catch ( Exception err ) { N034 = 0D; } if ( N034 == null) {N034 = 0D; } SN034 = N034; // AZBEANF1.4040
    try { N035 = rsData.getDouble( "creditLimit" ); } catch ( Exception err ) { N035 = 0D; } if ( N035 == null) {N035 = 0D; } SN035 = N035; // AZBEANF1.4040
    try { N036 = rsData.getDouble( "highCreditBalance" ); } catch ( Exception err ) { N036 = 0D; } if ( N036 == null) {N036 = 0D; } SN036 = N036; // AZBEANF1.4040
    try { N037 = rsData.getInt( "oldInvoiceDaysAllow" ); } catch ( Exception err ) { N037 = 0; } if ( N037 == null) {N037 = 0; } SN037 = N037; // AZBEANF1.4040
    try { N038 = rsData.getDouble( "backlogDollars" ); } catch ( Exception err ) { N038 = 0D; } if ( N038 == null) {N038 = 0D; } SN038 = N038; // AZBEANF1.4040
    try { N039 = rsData.getInt( "daysSinceLastWo" ); } catch ( Exception err ) { N039 = 0; } if ( N039 == null) {N039 = 0; } SN039 = N039; // AZBEANF1.4040
    try { N040 = rsData.getBoolean( "isDisplayBilltoNotes" ); } catch ( Exception err ) { N040 = false; } if ( N040 == null ) { N040 = false; } SN040 = N040;// AZBEANF1.5530
    try { N041 = rsData.getBoolean( "isDoubleCover" ); } catch ( Exception err ) { N041 = false; } if ( N041 == null ) { N041 = false; } SN041 = N041;// AZBEANF1.5530
    try { N042 = rsData.getBoolean( "isReworkOk" ); } catch ( Exception err ) { N042 = false; } if ( N042 == null ) { N042 = false; } SN042 = N042;// AZBEANF1.5530
    try { N043 = rsData.getBoolean( "isCertify" ); } catch ( Exception err ) { N043 = false; } if ( N043 == null ) { N043 = false; } SN043 = N043;// AZBEANF1.5530
    try { N044 = rsData.getDouble( "amountOfLastOrder" ); } catch ( Exception err ) { N044 = 0D; } if ( N044 == null) {N044 = 0D; } SN044 = N044; // AZBEANF1.4040
    try { N045 = rsData.getDouble( "amountOfLastInvoice" ); } catch ( Exception err ) { N045 = 0D; } if ( N045 == null) {N045 = 0D; } SN045 = N045; // AZBEANF1.4040
    try { N046 = rsData.getDouble( "amountOfLastPayment" ); } catch ( Exception err ) { N046 = 0D; } if ( N046 == null) {N046 = 0D; } SN046 = N046; // AZBEANF1.4040
    try { N047 = rsData.getDouble( "amountOfLastStatement" ); } catch ( Exception err ) { N047 = 0D; } if ( N047 == null) {N047 = 0D; } SN047 = N047; // AZBEANF1.4040
    try { N048 = rsData.getDouble( "amountOfLastContact" ); } catch ( Exception err ) { N048 = 0D; } if ( N048 == null) {N048 = 0D; } SN048 = N048; // AZBEANF1.4040
    try { N049 = rsData.getInt( "turnaroundDays" ); } catch ( Exception err ) { N049 = 0; } if ( N049 == null) {N049 = 0; } SN049 = N049; // AZBEANF1.4040
    try { N050 = rsData.getDouble( "over90Days" ); } catch ( Exception err ) { N050 = 0D; } if ( N050 == null) {N050 = 0D; } SN050 = N050; // AZBEANF1.4040
    try { N051 = rsData.getDouble( "percentOver90" ); } catch ( Exception err ) { N051 = 0D; } if ( N051 == null) {N051 = 0D; } SN051 = N051; // AZBEANF1.4040
    try { N052 = rsData.getDouble( "over120Days" ); } catch ( Exception err ) { N052 = 0D; } if ( N052 == null) {N052 = 0D; } SN052 = N052; // AZBEANF1.4040
    try { N053 = rsData.getDouble( "over120Percent" ); } catch ( Exception err ) { N053 = 0D; } if ( N053 == null) {N053 = 0D; } SN053 = N053; // AZBEANF1.4040
    try { N054 = rsData.getInt( "quotesGoodForDays" ); } catch ( Exception err ) { N054 = 365; } if ( N054 == null) {N054 = 365; } SN054 = N054; // AZBEANF1.4040
    try { N055 = rsData.getInt( "retentionYears" ); } catch ( Exception err ) { N055 = 0; } if ( N055 == null) {N055 = 0; } SN055 = N055; // AZBEANF1.4040
    try { N056 = rsData.getInt( "quantityThreshold" ); } catch ( Exception err ) { N056 = 0; } if ( N056 == null) {N056 = 0; } SN056 = N056; // AZBEANF1.4040
    try { N057 = rsData.getBoolean( "isPrintPriceOnPS" ); } catch ( Exception err ) { N057 = false; } if ( N057 == null ) { N057 = false; } SN057 = N057;// AZBEANF1.5530
    try { N058 = rsData.getBoolean( "isPrintInvoiceDetail" ); } catch ( Exception err ) { N058 = false; } if ( N058 == null ) { N058 = false; } SN058 = N058;// AZBEANF1.5530
    try { N059 = rsData.getInt( "freeExpedites" ); } catch ( Exception err ) { N059 = 0; } if ( N059 == null) {N059 = 0; } SN059 = N059; // AZBEANF1.4040
    try { N060 = rsData.getDouble( "salesToday" ); } catch ( Exception err ) { N060 = 0D; } if ( N060 == null) {N060 = 0D; } SN060 = N060; // AZBEANF1.4040
    try { N061 = rsData.getDouble( "salesPtd" ); } catch ( Exception err ) { N061 = 0D; } if ( N061 == null) {N061 = 0D; } SN061 = N061; // AZBEANF1.4040
    try { N062 = rsData.getDouble( "salesQtd" ); } catch ( Exception err ) { N062 = 0D; } if ( N062 == null) {N062 = 0D; } SN062 = N062; // AZBEANF1.4040
    try { N063 = rsData.getDouble( "salesYtd" ); } catch ( Exception err ) { N063 = 0D; } if ( N063 == null) {N063 = 0D; } SN063 = N063; // AZBEANF1.4040
    try { N064 = rsData.getDouble( "salesLy" ); } catch ( Exception err ) { N064 = 0D; } if ( N064 == null) {N064 = 0D; } SN064 = N064; // AZBEANF1.4040
    try { N065 = rsData.getInt( "expeditesUsed" ); } catch ( Exception err ) { N065 = 0; } if ( N065 == null) {N065 = 0; } SN065 = N065; // AZBEANF1.4040
    try { N066 = rsData.getBoolean( "isBillForRework" ); } catch ( Exception err ) { N066 = false; } if ( N066 == null ) { N066 = false; } SN066 = N066;// AZBEANF1.5530
    try{ N067=rsData.getBoolean("prospect");}catch (Exception err){N067=false;}if (N067==null) {N067=false;}SN067=N067;// AZBEANF1.6030
    try{ N068=rsData.getBoolean("customer");}catch (Exception err){N068=false;}if (N068==null) {N068=false;}SN068=N068;// AZBEANF1.6030
    try{ N069=rsData.getBoolean("formerCustomer");}catch (Exception err){N069=false;}if (N069==null) {N069=false;}SN069=N069;// AZBEANF1.6030
    try { N070 = rsData.getBoolean( "isContractReview" ); } catch ( Exception err ) { N070 = false; } if ( N070 == null ) { N070 = false; } SN070 = N070;// AZBEANF1.5530
    try { N071 = rsData.getBoolean( "isPriceReview" ); } catch ( Exception err ) { N071 = false; } if ( N071 == null ) { N071 = false; } SN071 = N071;// AZBEANF1.5530
    try { N072 = rsData.getBoolean( "isInspectionSheet" ); } catch ( Exception err ) { N072 = false; } if ( N072 == null ) { N072 = false; } SN072 = N072;// AZBEANF1.5530
    try { N073 = rsData.getBoolean( "isFinalInspection" ); } catch ( Exception err ) { N073 = false; } if ( N073 == null ) { N073 = false; } SN073 = N073;// AZBEANF1.5530
    try { N074 = rsData.getBoolean( "isReceivingInspection" ); } catch ( Exception err ) { N074 = false; } if ( N074 == null ) { N074 = false; } SN074 = N074;// AZBEANF1.5530
    try { N075 = rsData.getBoolean( "isDetailJobCard" ); } catch ( Exception err ) { N075 = false; } if ( N075 == null ) { N075 = false; } SN075 = N075;// AZBEANF1.5530
    try { N076 = rsData.getBoolean( "isPrintResultsForm" ); } catch ( Exception err ) { N076 = false; } if ( N076 == null ) { N076 = false; } SN076 = N076;// AZBEANF1.5530
    try{ N077=rsData.getBoolean("isActive");}catch (Exception err){N077=false;}if (N077==null) {N077=false;}SN077=N077;// AZBEANF1.6030
    try{ N078=rsData.getBoolean("isInActive");}catch (Exception err){N078=false;}if (N078==null) {N078=false;}SN078=N078;// AZBEANF1.6030
    try{ N079=rsData.getBoolean("isVoid");}catch (Exception err){N079=false;}if (N079==null) {N079=false;}SN079=N079;// AZBEANF1.6030
    try { N080 = rsData.getBoolean( "isReview" ); } catch ( Exception err ) { N080 = false; } if ( N080 == null ) { N080 = false; } SN080 = N080;// AZBEANF1.5530
    try { N081 = rsData.getBoolean( "isSchedule" ); } catch ( Exception err ) { N081 = false; } if ( N081 == null ) { N081 = false; } SN081 = N081;// AZBEANF1.5530
    try { N082 = rsData.getBoolean( "isNadcap" ); } catch ( Exception err ) { N082 = false; } if ( N082 == null ) { N082 = false; } SN082 = N082;// AZBEANF1.5530
    try { N083 = rsData.getBoolean( "isHandleWithCare" ); } catch ( Exception err ) { N083 = false; } if ( N083 == null ) { N083 = false; } SN083 = N083;// AZBEANF1.5530
    try { N084 = rsData.getBoolean( "isNoFod" ); } catch ( Exception err ) { N084 = false; } if ( N084 == null ) { N084 = false; } SN084 = N084;// AZBEANF1.5530
    try { N085 = rsData.getDouble( "paymentsToday" ); } catch ( Exception err ) { N085 = 0D; } if ( N085 == null) {N085 = 0D; } SN085 = N085; // AZBEANF1.4040
    try { N086 = rsData.getDouble( "paymentsPeriodToDate" ); } catch ( Exception err ) { N086 = 0D; } if ( N086 == null) {N086 = 0D; } SN086 = N086; // AZBEANF1.4040
    try { N087 = rsData.getDouble( "paymentsQuarterToDate" ); } catch ( Exception err ) { N087 = 0D; } if ( N087 == null) {N087 = 0D; } SN087 = N087; // AZBEANF1.4040
    try { N088 = rsData.getDouble( "paymentsYearToDate" ); } catch ( Exception err ) { N088 = 0D; } if ( N088 == null) {N088 = 0D; } SN088 = N088; // AZBEANF1.4040
    try { N089 = rsData.getDouble( "paymentsLastYear" ); } catch ( Exception err ) { N089 = 0D; } if ( N089 == null) {N089 = 0D; } SN089 = N089; // AZBEANF1.4040
    try { N090 = rsData.getDouble( "wasteTreatmentPercent" ); } catch ( Exception err ) { N090 = 0D; } if ( N090 == null) {N090 = 0D; } SN090 = N090; // AZBEANF1.4040
    try { N091 = rsData.getBoolean( "isCreditApplicationSigned" ); } catch ( Exception err ) { N091 = false; } if ( N091 == null ) { N091 = false; } SN091 = N091;// AZBEANF1.5530
    	try { N093 = rsData.getTimestamp( "priceChangedDate" ); } catch ( Exception ignored ) {} if ( N093 == null ) SN093 = null; else SN093 = new Timestamp( N093.getTime() ); // AZBEANF1.5080
    try { N094 = rsData.getBoolean( "isSendPartialCerts" ); } catch ( Exception err ) { N094 = false; } if ( N094 == null ) { N094 = false; } SN094 = N094;// AZBEANF1.5530
    try { N095 = rsData.getInt( "certificationCopies" ); } catch ( Exception err ) { N095 = 0; } if ( N095 == null) {N095 = 0; } SN095 = N095; // AZBEANF1.4040
    try { N096 = rsData.getBoolean( "isOutsideVendorApprovalRequired" ); } catch ( Exception err ) { N096 = false; } if ( N096 == null ) { N096 = false; } SN096 = N096;// AZBEANF1.5530
    try { N097 = rsData.getBoolean( "isWorkOrdersForPoPricedSeparately" ); } catch ( Exception err ) { N097 = false; } if ( N097 == null ) { N097 = false; } SN097 = N097;// AZBEANF1.5530
    try { N098 = rsData.getBoolean( "isSendPriceConfirmation" ); } catch ( Exception err ) { N098 = false; } if ( N098 == null ) { N098 = false; } SN098 = N098;// AZBEANF1.5530
    try { N099 = rsData.getDouble( "creditsToday" ); } catch ( Exception err ) { N099 = 0D; } if ( N099 == null) {N099 = 0D; } SN099 = N099; // AZBEANF1.4040
    try { N100 = rsData.getDouble( "creditsPeriodToDate" ); } catch ( Exception err ) { N100 = 0D; } if ( N100 == null) {N100 = 0D; } SN100 = N100; // AZBEANF1.4040
    try { N101 = rsData.getDouble( "creditsQuarterToDate" ); } catch ( Exception err ) { N101 = 0D; } if ( N101 == null) {N101 = 0D; } SN101 = N101; // AZBEANF1.4040
    try { N102 = rsData.getDouble( "creditsYearToDate" ); } catch ( Exception err ) { N102 = 0D; } if ( N102 == null) {N102 = 0D; } SN102 = N102; // AZBEANF1.4040
    try { N103 = rsData.getDouble( "creditsLastYear" ); } catch ( Exception err ) { N103 = 0D; } if ( N103 == null) {N103 = 0D; } SN103 = N103; // AZBEANF1.4040
    try { N104 = rsData.getBoolean( "isCreateOrderForEachOpItem" ); } catch ( Exception err ) { N104 = false; } if ( N104 == null ) { N104 = false; } SN104 = N104;// AZBEANF1.5530
    try { N105 = rsData.getDouble( "customerInvoiceMinimum" ); } catch ( Exception err ) { N105 = 0D; } if ( N105 == null) {N105 = 0D; } SN105 = N105; // AZBEANF1.4040
    try { N106 = rsData.getBoolean( "isIgnoreMinimumsByDefault" ); } catch ( Exception err ) { N106 = false; } if ( N106 == null ) { N106 = false; } SN106 = N106;// AZBEANF1.5530
    try { N107 = rsData.getBoolean( "isItemizedQuote" ); } catch ( Exception err ) { N107 = false; } if ( N107 == null ) { N107 = false; } SN107 = N107;// AZBEANF1.5530
    try { N108 = rsData.getBoolean( "isOneInvoiceForAWorkOrder" ); } catch ( Exception err ) { N108 = false; } if ( N108 == null ) { N108 = false; } SN108 = N108;// AZBEANF1.5530
    try { N109 = rsData.getBoolean( "isOneInvoiceForAPurchaseOrder" ); } catch ( Exception err ) { N109 = false; } if ( N109 == null ) { N109 = false; } SN109 = N109;// AZBEANF1.5530
    try { N110 = rsData.getInt( "quoteFollowUpDays" ); } catch ( Exception err ) { N110 = 0; } if ( N110 == null) {N110 = 0; } SN110 = N110; // AZBEANF1.4040
    try { N111 = rsData.getBoolean( "isControlIdApplies" ); } catch ( Exception err ) { N111 = false; } if ( N111 == null ) { N111 = false; } SN111 = N111;// AZBEANF1.5530
    try { N112 = rsData.getBoolean( "isPrintBarcodeOnInvoice" ); } catch ( Exception err ) { N112 = false; } if ( N112 == null ) { N112 = false; } SN112 = N112;// AZBEANF1.5530
    try { N113 = rsData.getBoolean( "isControlledUnclassifiedInformation" ); } catch ( Exception err ) { N113 = false; } if ( N113 == null ) { N113 = false; } SN113 = N113;// AZBEANF1.5530
    try { N114 = rsData.getBoolean( "isQuoteShowsNonSurchargeSubtotal" ); } catch ( Exception err ) { N114 = false; } if ( N114 == null ) { N114 = false; } SN114 = N114;// AZBEANF1.5530
    try { N115 = rsData.getBoolean( "isLotControl" ); } catch ( Exception err ) { N115 = false; } if ( N115 == null ) { N115 = false; } SN115 = N115;// AZBEANF1.5530
    try { N116 = rsData.getBoolean( "isSkipQualityReview" ); } catch ( Exception err ) { N116 = false; } if ( N116 == null ) { N116 = false; } SN116 = N116;// AZBEANF1.5530
    try { N117 = rsData.getBoolean( "isSkipContractReview" ); } catch ( Exception err ) { N117 = false; } if ( N117 == null ) { N117 = false; } SN117 = N117;// AZBEANF1.5530
    try { N118 = rsData.getBoolean( "isGroupedInvoice" ); } catch ( Exception err ) { N118 = false; } if ( N118 == null ) { N118 = false; } SN118 = N118;// AZBEANF1.5530
    try { N119 = rsData.getBoolean( "isDoNotEtch" ); } catch ( Exception err ) { N119 = false; } if ( N119 == null ) { N119 = false; } SN119 = N119;// AZBEANF1.5530
    try { N120 = rsData.getBoolean( "isBatchInvoice" ); } catch ( Exception err ) { N120 = false; } if ( N120 == null ) { N120 = false; } SN120 = N120;// AZBEANF1.5530
    try { N121 = rsData.getBoolean( "isCertificationSignOff" ); } catch ( Exception err ) { N121 = false; } if ( N121 == null ) { N121 = false; } SN121 = N121;// AZBEANF1.5530
    try { N122 = rsData.getBoolean( "isRequireThickness" ); } catch ( Exception err ) { N122 = false; } if ( N122 == null ) { N122 = false; } SN122 = N122;// AZBEANF1.5530
    try { N123 = rsData.getInt( "ignorePartsQuotedForDays" ); } catch ( Exception err ) { N123 = 0; } if ( N123 == null) {N123 = 0; } SN123 = N123; // AZBEANF1.4040
    try { N124 = rsData.getBoolean( "isHideWasteTreatment" ); } catch ( Exception err ) { N124 = false; } if ( N124 == null ) { N124 = false; } SN124 = N124;// AZBEANF1.5530
    try { N125 = rsData.getBoolean( "isDisplayMrb" ); } catch ( Exception err ) { N125 = false; } if ( N125 == null ) { N125 = false; } SN125 = N125;// AZBEANF1.5530
    try { N126 = rsData.getBoolean( "isSurchargeSet" ); } catch ( Exception err ) { N126 = false; } if ( N126 == null ) { N126 = false; } SN126 = N126;// AZBEANF1.5530
    try { N127 = rsData.getBoolean( "isNoPriceOk" ); } catch ( Exception err ) { N127 = false; } if ( N127 == null ) { N127 = false; } SN127 = N127;// AZBEANF1.5530
    try { N128 = rsData.getBoolean( "isAllowWoItemList" ); } catch ( Exception err ) { N128 = false; } if ( N128 == null ) { N128 = false; } SN128 = N128;// AZBEANF1.5530
    try { N129 = rsData.getBoolean( "isQualityHold" ); } catch ( Exception err ) { N129 = false; } if ( N129 == null ) { N129 = false; } SN129 = N129;// AZBEANF1.5530
    try { N130 = rsData.getBoolean( "isCreditHold" ); } catch ( Exception err ) { N130 = false; } if ( N130 == null ) { N130 = false; } SN130 = N130;// AZBEANF1.5530
    try { N131 = rsData.getBoolean( "isOrderEntryHold" ); } catch ( Exception err ) { N131 = false; } if ( N131 == null ) { N131 = false; } SN131 = N131;// AZBEANF1.5530
    try { N132 = rsData.getBoolean( "isShippingHold" ); } catch ( Exception err ) { N132 = false; } if ( N132 == null ) { N132 = false; } SN132 = N132;// AZBEANF1.5530
    try { N133 = rsData.getBoolean( "isAutoCreditHold" ); } catch ( Exception err ) { N133 = false; } if ( N133 == null ) { N133 = false; } SN133 = N133;// AZBEANF1.5530
    try { N134 = rsData.getBoolean( "isSendTerms" ); } catch ( Exception err ) { N134 = false; } if ( N134 == null ) { N134 = false; } SN134 = N134;// AZBEANF1.5530
    try { N135 = rsData.getBoolean( "isPoRequired" ); } catch ( Exception err ) { N135 = false; } if ( N135 == null ) { N135 = false; } SN135 = N135;// AZBEANF1.5530
    try { N136 = rsData.getBoolean( "isInvoice" ); } catch ( Exception err ) { N136 = false; } if ( N136 == null ) { N136 = false; } SN136 = N136;// AZBEANF1.5530
    try { N137 = rsData.getBoolean( "isStatements" ); } catch ( Exception err ) { N137 = false; } if ( N137 == null ) { N137 = false; } SN137 = N137;// AZBEANF1.5530
    try { N138 = rsData.getBoolean( "isIncreasePrices" ); } catch ( Exception err ) { N138 = false; } if ( N138 == null ) { N138 = false; } SN138 = N138;// AZBEANF1.5530
    try { N139 = rsData.getBoolean( "isChargeForCerts" ); } catch ( Exception err ) { N139 = false; } if ( N139 == null ) { N139 = false; } SN139 = N139;// AZBEANF1.5530
    try { N140 = rsData.getDouble( "minimumBilling" ); } catch ( Exception err ) { N140 = 0D; } if ( N140 == null) {N140 = 0D; } SN140 = N140; // AZBEANF1.4040
    try { N141 = rsData.getBoolean( "isSalesCommission" ); } catch ( Exception err ) { N141 = false; } if ( N141 == null ) { N141 = false; } SN141 = N141;// AZBEANF1.5530
    try { N142 = rsData.getBoolean( "isSalesTerritorySplit" ); } catch ( Exception err ) { N142 = false; } if ( N142 == null ) { N142 = false; } SN142 = N142;// AZBEANF1.5530
    try { N143 = rsData.getBoolean( "isCountAtReceiving" ); } catch ( Exception err ) { N143 = false; } if ( N143 == null ) { N143 = false; } SN143 = N143;// AZBEANF1.5530
    try { N144 = rsData.getBoolean( "isCountAtShipping" ); } catch ( Exception err ) { N144 = false; } if ( N144 == null ) { N144 = false; } SN144 = N144;// AZBEANF1.5530
    try { N145 = rsData.getInt( "htSampleSize" ); } catch ( Exception err ) { N145 = 5; } if ( N145 == null) {N145 = 5; } SN145 = N145; // AZBEANF1.4040
    try { N146 = rsData.getInt( "zincSampleSize" ); } catch ( Exception err ) { N146 = 5; } if ( N146 == null) {N146 = 5; } SN146 = N146; // AZBEANF1.4040
    try { N147 = rsData.getBoolean( "isSendSamples" ); } catch ( Exception err ) { N147 = false; } if ( N147 == null ) { N147 = false; } SN147 = N147;// AZBEANF1.5530
    try { N148 = rsData.getBoolean( "isSendMounts" ); } catch ( Exception err ) { N148 = false; } if ( N148 == null ) { N148 = false; } SN148 = N148;// AZBEANF1.5530
    try { N149 = rsData.getBoolean( "isDefaultDefectsAtOe" ); } catch ( Exception err ) { N149 = false; } if ( N149 == null ) { N149 = false; } SN149 = N149;// AZBEANF1.5530
    	try { N150 = rsData.getDate( "surchargeEffectiveDate" ); } catch ( Exception ignored ) {} if ( N150 == null ) SN150 = null; else SN150 = new Date( N150.getTime() ); // AZBEANF1.5080
    	try { N151 = rsData.getDate( "creditHoldDate" ); } catch ( Exception ignored ) {} if ( N151 == null ) SN151 = null; else SN151 = new Date( N151.getTime() ); // AZBEANF1.5080
    	try { N152 = rsData.getDate( "priceIncreaseEffectiveDate" ); } catch ( Exception ignored ) {} if ( N152 == null ) SN152 = null; else SN152 = new Date( N152.getTime() ); // AZBEANF1.5080
    try { N153 = rsData.getBoolean( "isExecutePriceIncrease" ); } catch ( Exception err ) { N153 = false; } if ( N153 == null ) { N153 = false; } SN153 = N153;// AZBEANF1.5530
    try { N154 = rsData.getBoolean( "isChangeTechniquePrices" ); } catch ( Exception err ) { N154 = false; } if ( N154 == null ) { N154 = false; } SN154 = N154;// AZBEANF1.5530
    try{ N155=rsData.getBoolean("isReturnScrapToCustomer");}catch (Exception err){N155=false;}if (N155==null) {N155=false;}SN155=N155;// AZBEANF1.6030
    try{ N156=rsData.getBoolean("isReturnScrapToManufacturer");}catch (Exception err){N156=false;}if (N156==null) {N156=false;}SN156=N156;// AZBEANF1.6030
    try{ N157=rsData.getBoolean("isDisposeOfScrap");}catch (Exception err){N157=false;}if (N157==null) {N157=false;}SN157=N157;// AZBEANF1.6030
    try { N158 = rsData.getBoolean( "isIncreaseForProductCode" ); } catch ( Exception err ) { N158 = false; } if ( N158 == null ) { N158 = false; } SN158 = N158;// AZBEANF1.5530
    try { N159 = rsData.getBoolean( "isRollBackThePrices" ); } catch ( Exception err ) { N159 = false; } if ( N159 == null ) { N159 = false; } SN159 = N159;// AZBEANF1.5530
    try { N160 = rsData.getInt( "statementDays" ); } catch ( Exception err ) { N160 = 0; } if ( N160 == null) {N160 = 0; } SN160 = N160; // AZBEANF1.4040
    try { N161 = rsData.getInt( "holdDays" ); } catch ( Exception err ) { N161 = 0; } if ( N161 == null) {N161 = 0; } SN161 = N161; // AZBEANF1.4040
    try { N162 = rsData.getDouble( "unitPriceChangeValue" ); } catch ( Exception err ) { N162 = 0D; } if ( N162 == null) {N162 = 0D; } SN162 = N162; // AZBEANF1.4040
    try { N163 = rsData.getDouble( "minimumPriceChangeValue" ); } catch ( Exception err ) { N163 = 0D; } if ( N163 == null) {N163 = 0D; } SN163 = N163; // AZBEANF1.4040
    try { N164 = rsData.getDouble( "poMinimumPriceChangeValue" ); } catch ( Exception err ) { N164 = 0D; } if ( N164 == null) {N164 = 0D; } SN164 = N164; // AZBEANF1.4040
    try { N165 = rsData.getBoolean( "isPackCharge" ); } catch ( Exception err ) { N165 = false; } if ( N165 == null ) { N165 = false; } SN165 = N165;// AZBEANF1.5530
    try { N166 = rsData.getBoolean( "isUnpackCharge" ); } catch ( Exception err ) { N166 = false; } if ( N166 == null ) { N166 = false; } SN166 = N166;// AZBEANF1.5530
    try { N167 = rsData.getBoolean( "isAutoSendAsnEmail" ); } catch ( Exception err ) { N167 = false; } if ( N167 == null ) { N167 = false; } SN167 = N167;// AZBEANF1.5530
    try { N168 = rsData.getBoolean( "isIncludeAsnAttachment" ); } catch ( Exception err ) { N168 = false; } if ( N168 == null ) { N168 = false; } SN168 = N168;// AZBEANF1.5530
    try { N170 = rsData.getDouble( "boxesPerPallet" ); } catch ( Exception err ) { N170 = 0D; } if ( N170 == null) {N170 = 0D; } SN170 = N170; // AZBEANF1.4040
    try { N171 = rsData.getDouble( "quantityPerBox" ); } catch ( Exception err ) { N171 = 0D; } if ( N171 == null) {N171 = 0D; } SN171 = N171; // AZBEANF1.4040
    try { N172 = rsData.getDouble( "lbsPerPallet" ); } catch ( Exception err ) { N172 = 0D; } if ( N172 == null) {N172 = 0D; } SN172 = N172; // AZBEANF1.4040
    try { N173 = rsData.getDouble( "priceVarianceAllowance" ); } catch ( Exception err ) { N173 = 0D; } if ( N173 == null) {N173 = 0D; } SN173 = N173; // AZBEANF1.4040
    try { N174 = rsData.getDouble( "unpostedAppliedCredits" ); } catch ( Exception err ) { N174 = 0D; } if ( N174 == null) {N174 = 0D; } SN174 = N174; // AZBEANF1.4040
    try { N175 = rsData.getBoolean( "isFuelSurcharge" ); } catch ( Exception err ) { N175 = false; } if ( N175 == null ) { N175 = false; } SN175 = N175;// AZBEANF1.5530
    try { N176 = rsData.getBoolean( "isEnergyCharge" ); } catch ( Exception err ) { N176 = false; } if ( N176 == null ) { N176 = false; } SN176 = N176;// AZBEANF1.5530
    try { N177 = rsData.getBoolean( "isWasteTreatment" ); } catch ( Exception err ) { N177 = false; } if ( N177 == null ) { N177 = false; } SN177 = N177;// AZBEANF1.5530
    try { N178 = rsData.getBoolean( "isMetalSurcharge" ); } catch ( Exception err ) { N178 = false; } if ( N178 == null ) { N178 = false; } SN178 = N178;// AZBEANF1.5530
    try { N179 = rsData.getBoolean( "isBoxCharge" ); } catch ( Exception err ) { N179 = false; } if ( N179 == null ) { N179 = false; } SN179 = N179;// AZBEANF1.5530
    try { N180 = rsData.getBoolean( "isPackageCharge" ); } catch ( Exception err ) { N180 = false; } if ( N180 == null ) { N180 = false; } SN180 = N180;// AZBEANF1.5530
    try { N181 = rsData.getDouble( "minimumLot1" ); } catch ( Exception err ) { N181 = 0D; } if ( N181 == null) {N181 = 0D; } SN181 = N181; // AZBEANF1.4040
    try { N182 = rsData.getDouble( "minimumLot2" ); } catch ( Exception err ) { N182 = 0D; } if ( N182 == null) {N182 = 0D; } SN182 = N182; // AZBEANF1.4040
    try { N183 = rsData.getDouble( "minimumLot3" ); } catch ( Exception err ) { N183 = 0D; } if ( N183 == null) {N183 = 0D; } SN183 = N183; // AZBEANF1.4040
    try{ N184=rsData.getBoolean("isChangeUnitPricePercent");}catch (Exception err){N184=false;}if (N184==null) {N184=false;}SN184=N184;// AZBEANF1.6030
    try{ N185=rsData.getBoolean("isChangeUnitPriceAdjust");}catch (Exception err){N185=false;}if (N185==null) {N185=false;}SN185=N185;// AZBEANF1.6030
    try{ N186=rsData.getBoolean("isChangeMinimumPercent");}catch (Exception err){N186=false;}if (N186==null) {N186=false;}SN186=N186;// AZBEANF1.6030
    try{ N187=rsData.getBoolean("isChangeMinimumAdjust");}catch (Exception err){N187=false;}if (N187==null) {N187=false;}SN187=N187;// AZBEANF1.6030
    try{ N188=rsData.getBoolean("isChangePoMinimumPercent");}catch (Exception err){N188=false;}if (N188==null) {N188=false;}SN188=N188;// AZBEANF1.6030
    try{ N189=rsData.getBoolean("isChangePoMinimumAdjust");}catch (Exception err){N189=false;}if (N189==null) {N189=false;}SN189=N189;// AZBEANF1.6030
    try { N190 = rsData.getBoolean( "isOneInvoicePerEmail" ); } catch ( Exception err ) { N190 = false; } if ( N190 == null ) { N190 = false; } SN190 = N190;// AZBEANF1.5530
    try { N191 = rsData.getBoolean( "isBillPartialShipments" ); } catch ( Exception err ) { N191 = false; } if ( N191 == null ) { N191 = false; } SN191 = N191;// AZBEANF1.5530
    try { N192 = rsData.getBoolean( "isBillMultipleCerts" ); } catch ( Exception err ) { N192 = false; } if ( N192 == null ) { N192 = false; } SN192 = N192;// AZBEANF1.5530
    try { N193 = rsData.getBoolean( "isShowExpediteOnInvoice" ); } catch ( Exception err ) { N193 = false; } if ( N193 == null ) { N193 = false; } SN193 = N193;// AZBEANF1.5530
    try { N194 = rsData.getBoolean( "isIgnoreDuplicatePos" ); } catch ( Exception err ) { N194 = false; } if ( N194 == null ) { N194 = false; } SN194 = N194;// AZBEANF1.5530
    try { N195 = rsData.getBoolean( "isEmailCertifications" ); } catch ( Exception err ) { N195 = false; } if ( N195 == null ) { N195 = false; } SN195 = N195;// AZBEANF1.5530
    try{ N196=rsData.getBoolean("isChangeUnitPriceSet");}catch (Exception err){N196=false;}if (N196==null) {N196=false;}SN196=N196;// AZBEANF1.6030
    try{ N197=rsData.getBoolean("isChangeMinimumSet");}catch (Exception err){N197=false;}if (N197==null) {N197=false;}SN197=N197;// AZBEANF1.6030
    try{ N198=rsData.getBoolean("isChangePoMinimumSet");}catch (Exception err){N198=false;}if (N198==null) {N198=false;}SN198=N198;// AZBEANF1.6030
    try { N215 = rsData.getBoolean( "isBluePrintsRequired" ); } catch ( Exception err ) { N215 = false; } if ( N215 == null ) { N215 = false; } SN215 = N215;// AZBEANF1.5530
    try { N216 = rsData.getDouble( "qtyDiscrepancyAllowance" ); } catch ( Exception err ) { N216 = 0D; } if ( N216 == null) {N216 = 0D; } SN216 = N216; // AZBEANF1.4040
    try { N217 = rsData.getBoolean( "isInvoiceSubtotals" ); } catch ( Exception err ) { N217 = false; } if ( N217 == null ) { N217 = false; } SN217 = N217;// AZBEANF1.5530
    try { N218 = rsData.getBoolean( "isEmailInvoices" ); } catch ( Exception err ) { N218 = false; } if ( N218 == null ) { N218 = false; } SN218 = N218;// AZBEANF1.5530
    try { N219 = rsData.getBoolean( "isRollSurchargesForward" ); } catch ( Exception err ) { N219 = false; } if ( N219 == null ) { N219 = false; } SN219 = N219;// AZBEANF1.5530
    try { N220 = rsData.getBoolean( "isPrintInvoices" ); } catch ( Exception err ) { N220 = false; } if ( N220 == null ) { N220 = false; } SN220 = N220;// AZBEANF1.5530
    try { N222 = rsData.getDouble( "invoicePercentAllow" ); } catch ( Exception err ) { N222 = 0D; } if ( N222 == null) {N222 = 0D; } SN222 = N222; // AZBEANF1.4040
    try { N223 = rsData.getBoolean( "isOePriceCheck" ); } catch ( Exception err ) { N223 = false; } if ( N223 == null ) { N223 = false; } SN223 = N223;// AZBEANF1.5530
    try { N225 = rsData.getInt( "totalPartPlans" ); } catch ( Exception err ) { N225 = 0; } if ( N225 == null) {N225 = 0; } SN225 = N225; // AZBEANF1.4040
    try { N226 = rsData.getInt( "activePartPlans" ); } catch ( Exception err ) { N226 = 0; } if ( N226 == null) {N226 = 0; } SN226 = N226; // AZBEANF1.4040
    try { N227 = rsData.getInt( "plansNeverRun" ); } catch ( Exception err ) { N227 = 0; } if ( N227 == null) {N227 = 0; } SN227 = N227; // AZBEANF1.4040
    try { N228 = rsData.getInt( "oldPartPlans" ); } catch ( Exception err ) { N228 = 0; } if ( N228 == null) {N228 = 0; } SN228 = N228; // AZBEANF1.4040
    try { N230 = rsData.getDouble( "fuelCharge" ); } catch ( Exception err ) { N230 = 0D; } if ( N230 == null) {N230 = 0D; } SN230 = N230; // AZBEANF1.4040
    try { N231 = rsData.getDouble( "boxCharge" ); } catch ( Exception err ) { N231 = 0D; } if ( N231 == null) {N231 = 0D; } SN231 = N231; // AZBEANF1.4040
    try { N232 = rsData.getDouble( "certCharge" ); } catch ( Exception err ) { N232 = 0D; } if ( N232 == null) {N232 = 0D; } SN232 = N232; // AZBEANF1.4040
    try { N233 = rsData.getDouble( "deliveryChargeAmount" ); } catch ( Exception err ) { N233 = 0D; } if ( N233 == null) {N233 = 0D; } SN233 = N233; // AZBEANF1.4040
    try { N234 = rsData.getBoolean( "isDeliveryCharge" ); } catch ( Exception err ) { N234 = false; } if ( N234 == null ) { N234 = false; } SN234 = N234;// AZBEANF1.5530
    try { N237 = rsData.getInt( "openInvoiceDays" ); } catch ( Exception err ) { N237 = 0; } if ( N237 == null) {N237 = 0; } SN237 = N237; // AZBEANF1.4040
    try { N238 = rsData.getInt( "openInvoices" ); } catch ( Exception err ) { N238 = 0; } if ( N238 == null) {N238 = 0; } SN238 = N238; // AZBEANF1.4040
    try { N239 = rsData.getInt( "openInvoicesAverageAge" ); } catch ( Exception err ) { N239 = 0; } if ( N239 == null) {N239 = 0; } SN239 = N239; // AZBEANF1.4040
    try { N240 = rsData.getInt( "averagePayDays" ); } catch ( Exception err ) { N240 = 0; } if ( N240 == null) {N240 = 0; } SN240 = N240; // AZBEANF1.4040
    try { N241 = rsData.getInt( "invoicesYtdPlusLastyear" ); } catch ( Exception err ) { N241 = 0; } if ( N241 == null) {N241 = 0; } SN241 = N241; // AZBEANF1.4040
    try { N242 = rsData.getDouble( "averageInvoiceAmount" ); } catch ( Exception err ) { N242 = 0D; } if ( N242 == null) {N242 = 0D; } SN242 = N242; // AZBEANF1.4040
    try { N243 = rsData.getDouble( "highestInvoiceAmount" ); } catch ( Exception err ) { N243 = 0D; } if ( N243 == null) {N243 = 0D; } SN243 = N243; // AZBEANF1.4040
    try { N244 = rsData.getDouble( "highestOpenBalance" ); } catch ( Exception err ) { N244 = 0D; } if ( N244 == null) {N244 = 0D; } SN244 = N244; // AZBEANF1.4040
    try { N245 = rsData.getDouble( "highestOpenInvoice" ); } catch ( Exception err ) { N245 = 0D; } if ( N245 == null) {N245 = 0D; } SN245 = N245; // AZBEANF1.4040
    try { N247 = rsData.getBoolean( "isHidden" ); } catch ( Exception err ) { N247 = false; } if ( N247 == null ) { N247 = false; } SN247 = N247;// AZBEANF1.5530
    try { N248 = rsData.getBoolean( "isSelectTick" ); } catch ( Exception err ) { N248 = false; } if ( N248 == null ) { N248 = false; } SN248 = N248;// AZBEANF1.5530
    try { N249 = rsData.getBoolean( "isSelectFlag" ); } catch ( Exception err ) { N249 = false; } if ( N249 == null ) { N249 = false; } SN249 = N249;// AZBEANF1.5530
    try { N250 = rsData.getDouble( "revisedTime" ); } catch ( Exception err ) { N250 = 0D; } if ( N250 == null) {N250 = 0D; } SN250 = N250; // AZBEANF1.4040
    	try { N251 = rsData.getDate( "revisedDate" ); } catch ( Exception ignored ) {} if ( N251 == null ) SN251 = null; else SN251 = new Date( N251.getTime() ); // AZBEANF1.5080
    try{notes=rsData.getString("notes");}catch (Exception err){}// AZBEANF1.2645
    if (null==notes)notes="";// AZBEANF1.2655
    activeData=true;// AZBEANF1.2670
    rsData.close();// AZBEANF1.2685
    return true;// AZBEANF1.2700
    }// AZBEANF1.2715
    catch (Exception e){if (e.getMessage().contains("object is closed"))return setData();padData();return false;}// AZBEANF1.2730
    }// AZBEANF1.2745
    // AZBEANF2 Fill string arrays // AZBEANF2.1035
    @Override public void setArray() { // AZBEANF2.1050
    	if ( A001 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A001", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A001 == null ) Global.setVar( "AR2011A001", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A001", A001.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A001", "" ); } // AZBEANF2.2570
    	// -- customerBilltoDesc // AZBEANF2.2585
    	if ( A002 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A002", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A002 == null ) Global.setVar( "AR2011A002", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A002", A002.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A002", "" ); } // AZBEANF2.2570
    	// -- nickname // AZBEANF2.2585
    	if ( A003 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A003", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A003 == null ) Global.setVar( "AR2011A003", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A003", A003.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A003", "" ); } // AZBEANF2.2570
    	// -- addressLine1 // AZBEANF2.2585
    	if ( A004 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A004", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A004 == null ) Global.setVar( "AR2011A004", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A004", A004.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A004", "" ); } // AZBEANF2.2570
    	// -- addressLine2 // AZBEANF2.2585
    	if ( A005 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A005", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A005 == null ) Global.setVar( "AR2011A005", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A005", A005.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A005", "" ); } // AZBEANF2.2570
    	// -- addressLine3 // AZBEANF2.2585
    	if ( A006 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A006", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A006 == null ) Global.setVar( "AR2011A006", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A006", A006.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A006", "" ); } // AZBEANF2.2570
    	// -- alphaKey // AZBEANF2.2585
    	if ( A007 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A007", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A007 == null ) Global.setVar( "AR2011A007", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A007", A007.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A007", "" ); } // AZBEANF2.2570
    	// -- city // AZBEANF2.2585
    	if ( A008 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A008", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A008 == null ) Global.setVar( "AR2011A008", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A008", A008.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A008", "" ); } // AZBEANF2.2570
    	// -- countryId // AZBEANF2.2585
    	if ( A009 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A009", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A009 == null ) Global.setVar( "AR2011A009", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A009", A009.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A009", "" ); } // AZBEANF2.2570
    	// -- countryStateId // AZBEANF2.2585
    	if ( A010 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A010", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A010 == null ) Global.setVar( "AR2011A010", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A010", A010.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A010", "" ); } // AZBEANF2.2570
    	// -- cityStateAndZip // AZBEANF2.2585
    	if ( A011 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A011", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A011 == null ) Global.setVar( "AR2011A011", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A011", A011.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A011", "" ); } // AZBEANF2.2570
    	// -- postalCode // AZBEANF2.2585
    	if ( A012 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A012", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A012 == null ) Global.setVar( "AR2011A012", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A012", A012.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A012", "" ); } // AZBEANF2.2570
    	// -- imageId // AZBEANF2.2585
    	if ( A013 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A013", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A013 == null ) Global.setVar( "AR2011A013", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A013", A013.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A013", "" ); } // AZBEANF2.2570
    	// -- timeZone // AZBEANF2.2585
    	if ( A014 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A014", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A014 == null ) Global.setVar( "AR2011A014", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A014", A014.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A014", "" ); } // AZBEANF2.2570
    	// -- companyPhone1 // AZBEANF2.2585
    	if ( A015 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A015", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A015 == null ) Global.setVar( "AR2011A015", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A015", A015.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A015", "" ); } // AZBEANF2.2570
    	// -- companyPhone2 // AZBEANF2.2585
    	if ( A016 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A016", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A016 == null ) Global.setVar( "AR2011A016", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A016", A016.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A016", "" ); } // AZBEANF2.2570
    	// -- companyFax // AZBEANF2.2585
    	if ( A017 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A017", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A017 == null ) Global.setVar( "AR2011A017", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A017", A017.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A017", "" ); } // AZBEANF2.2570
    	// -- companyPhone3 // AZBEANF2.2585
    	if ( A018 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A018", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A018 == null ) Global.setVar( "AR2011A018", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A018", A018.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A018", "" ); } // AZBEANF2.2570
    	// -- currencyId // AZBEANF2.2585
    	if ( A019 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A019", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A019 == null ) Global.setVar( "AR2011A019", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A019", A019.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A019", "" ); } // AZBEANF2.2570
    	// -- webAddress // AZBEANF2.2585
    	if ( A020 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A020", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A020 == null ) Global.setVar( "AR2011A020", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A020", A020.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A020", "" ); } // AZBEANF2.2570
    	// -- attention // AZBEANF2.2585
    	if ( A021 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A021", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A021 == null ) Global.setVar( "AR2011A021", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A021", A021.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A021", "" ); } // AZBEANF2.2570
    	// -- contact // AZBEANF2.2585
    	if ( A022 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A022", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A022 == null ) Global.setVar( "AR2011A022", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A022", A022.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A022", "" ); } // AZBEANF2.2570
    	// -- attentionName // AZBEANF2.2585
    	if ( A023 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A023", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A023 == null ) Global.setVar( "AR2011A023", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A023", A023.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A023", "" ); } // AZBEANF2.2570
    	// -- contactName // AZBEANF2.2585
    	if ( A024 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A024", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A024 == null ) Global.setVar( "AR2011A024", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A024", A024.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A024", "" ); } // AZBEANF2.2570
    	// -- attentionEmail // AZBEANF2.2585
    	if ( A025 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A025", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A025 == null ) Global.setVar( "AR2011A025", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A025", A025.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A025", "" ); } // AZBEANF2.2570
    	// -- contactEmail // AZBEANF2.2585
    	if ( A026 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A026", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A026 == null ) Global.setVar( "AR2011A026", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A026", A026.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A026", "" ); } // AZBEANF2.2570
    	// -- contactPhone // AZBEANF2.2585
    	if ( A027 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A027", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A027 == null ) Global.setVar( "AR2011A027", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A027", A027.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A027", "" ); } // AZBEANF2.2570
    	// -- certificationEmail // AZBEANF2.2585
    	if ( A028 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A028", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A028 == null ) Global.setVar( "AR2011A028", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A028", A028.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A028", "" ); } // AZBEANF2.2570
    	// -- invoiceEmail // AZBEANF2.2585
    	if ( A029 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A029", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A029 == null ) Global.setVar( "AR2011A029", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A029", A029.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A029", "" ); } // AZBEANF2.2570
    	// -- statementEmail // AZBEANF2.2585
    	if ( A030 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A030", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A030 == null ) Global.setVar( "AR2011A030", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A030", A030.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A030", "" ); } // AZBEANF2.2570
    	// -- commentBox // AZBEANF2.2585
    	if ( A031 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A031", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A031 == null ) Global.setVar( "AR2011A031", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A031", A031.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A031", "" ); } // AZBEANF2.2570
    	// -- packagingTypeId // AZBEANF2.2585
    	if ( A032 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A032", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A032 == null ) Global.setVar( "AR2011A032", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A032", A032.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A032", "" ); } // AZBEANF2.2570
    	// -- unitOfPrice // AZBEANF2.2585
    	if ( A033 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A033", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A033 == null ) Global.setVar( "AR2011A033", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A033", A033.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A033", "" ); } // AZBEANF2.2570
    	// -- productionSortOrder // AZBEANF2.2585
    	if ( A034 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A034", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A034 == null ) Global.setVar( "AR2011A034", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A034", A034.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A034", "" ); } // AZBEANF2.2570
    	// -- paymentsAppliedBy // AZBEANF2.2585
    	if ( A035 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A035", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A035 == null ) Global.setVar( "AR2011A035", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A035", A035.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A035", "" ); } // AZBEANF2.2570
    	// -- manager // AZBEANF2.2585
    	if ( A036 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A036", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A036 == null ) Global.setVar( "AR2011A036", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A036", A036.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A036", "" ); } // AZBEANF2.2570
    	// -- ouraccount // AZBEANF2.2585
    	if ( A037 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A037", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A037 == null ) Global.setVar( "AR2011A037", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A037", A037.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A037", "" ); } // AZBEANF2.2570
    	// -- priority // AZBEANF2.2585
    	if ( A038 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A038", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A038 == null ) Global.setVar( "AR2011A038", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A038", A038.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A038", "" ); } // AZBEANF2.2570
    	// -- lastInvoice // AZBEANF2.2585
    	if ( A039 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A039", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A039 == null ) Global.setVar( "AR2011A039", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A039", A039.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A039", "" ); } // AZBEANF2.2570
    	// -- lastWorkOrder // AZBEANF2.2585
    	if ( A040 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A040", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A040 == null ) Global.setVar( "AR2011A040", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A040", A040.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A040", "" ); } // AZBEANF2.2570
    	// -- lastPaymentCheck // AZBEANF2.2585
    	if ( A041 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A041", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A041 == null ) Global.setVar( "AR2011A041", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A041", A041.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A041", "" ); } // AZBEANF2.2570
    	// -- upsAccount // AZBEANF2.2585
    	if ( A042 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A042", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A042 == null ) Global.setVar( "AR2011A042", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A042", A042.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A042", "" ); } // AZBEANF2.2570
    	// -- fedExAccount // AZBEANF2.2585
    	if ( A043 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A043", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A043 == null ) Global.setVar( "AR2011A043", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A043", A043.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A043", "" ); } // AZBEANF2.2570
    	// -- customerShipToId // AZBEANF2.2585
    	if ( A044 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A044", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A044 == null ) Global.setVar( "AR2011A044", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A044", A044.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A044", "" ); } // AZBEANF2.2570
    	// -- defaultLocation // AZBEANF2.2585
    	if ( A045 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A045", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A045 == null ) Global.setVar( "AR2011A045", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A045", A045.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A045", "" ); } // AZBEANF2.2570
    	// -- arTermsId // AZBEANF2.2585
    	if ( A046 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A046", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A046 == null ) Global.setVar( "AR2011A046", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A046", A046.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A046", "" ); } // AZBEANF2.2570
    	// -- creditLimitId // AZBEANF2.2585
    	if ( A047 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A047", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A047 == null ) Global.setVar( "AR2011A047", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A047", A047.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A047", "" ); } // AZBEANF2.2570
    	// -- financeChargeId // AZBEANF2.2585
    	if ( A048 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A048", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A048 == null ) Global.setVar( "AR2011A048", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A048", A048.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A048", "" ); } // AZBEANF2.2570
    	// -- packageTypeId // AZBEANF2.2585
    	if ( A049 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A049", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A049 == null ) Global.setVar( "AR2011A049", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A049", A049.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A049", "" ); } // AZBEANF2.2570
    	// -- salesGroup // AZBEANF2.2585
    	if ( A050 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A050", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A050 == null ) Global.setVar( "AR2011A050", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A050", A050.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A050", "" ); } // AZBEANF2.2570
    	// -- shipZoneId // AZBEANF2.2585
    	if ( A051 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A051", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A051 == null ) Global.setVar( "AR2011A051", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A051", A051.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A051", "" ); } // AZBEANF2.2570
    	// -- shipMethodId // AZBEANF2.2585
    	if ( A052 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A052", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A052 == null ) Global.setVar( "AR2011A052", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A052", A052.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A052", "" ); } // AZBEANF2.2570
    	// -- qbCompanyName // AZBEANF2.2585
    	if ( A053 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A053", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A053 == null ) Global.setVar( "AR2011A053", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A053", A053.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A053", "" ); } // AZBEANF2.2570
    	// -- quickbooksCustomerName // AZBEANF2.2585
    	if ( A054 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A054", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A054 == null ) Global.setVar( "AR2011A054", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A054", A054.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A054", "" ); } // AZBEANF2.2570
    	// -- customerGroupId // AZBEANF2.2585
    	if ( A055 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A055", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A055 == null ) Global.setVar( "AR2011A055", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A055", A055.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A055", "" ); } // AZBEANF2.2570
    	// -- customerLevelId // AZBEANF2.2585
    	if ( A056 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A056", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A056 == null ) Global.setVar( "AR2011A056", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A056", A056.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A056", "" ); } // AZBEANF2.2570
    	// -- customerClassId // AZBEANF2.2585
    	if ( A057 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A057", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A057 == null ) Global.setVar( "AR2011A057", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A057", A057.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A057", "" ); } // AZBEANF2.2570
    	// -- quickbooksCustomerClass // AZBEANF2.2585
    	if ( A058 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A058", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A058 == null ) Global.setVar( "AR2011A058", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A058", A058.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A058", "" ); } // AZBEANF2.2570
    	// -- blanketPo // AZBEANF2.2585
    	if ( A059 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A059", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A059 == null ) Global.setVar( "AR2011A059", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A059", A059.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A059", "" ); } // AZBEANF2.2570
    	// -- federalTaxId // AZBEANF2.2585
    	if ( A060 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A060", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A060 == null ) Global.setVar( "AR2011A060", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A060", A060.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A060", "" ); } // AZBEANF2.2570
    	// -- priceListId // AZBEANF2.2585
    	if ( A061 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A061", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A061 == null ) Global.setVar( "AR2011A061", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A061", A061.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A061", "" ); } // AZBEANF2.2570
    	// -- salesTerritoryId // AZBEANF2.2585
    	if ( A062 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A062", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A062 == null ) Global.setVar( "AR2011A062", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A062", A062.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A062", "" ); } // AZBEANF2.2570
    	// -- salesTax // AZBEANF2.2585
    	if ( A063 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A063", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A063 == null ) Global.setVar( "AR2011A063", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A063", A063.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A063", "" ); } // AZBEANF2.2570
    	// -- taxExemptId // AZBEANF2.2585
    	if ( A064 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A064", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A064 == null ) Global.setVar( "AR2011A064", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A064", A064.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A064", "" ); } // AZBEANF2.2570
    	// -- certificationChargeCode // AZBEANF2.2585
    	if ( A065 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A065", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A065 == null ) Global.setVar( "AR2011A065", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A065", A065.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A065", "" ); } // AZBEANF2.2570
    	// -- packChargeCode // AZBEANF2.2585
    	if ( A066 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A066", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A066 == null ) Global.setVar( "AR2011A066", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A066", A066.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A066", "" ); } // AZBEANF2.2570
    	// -- unpackChargeCode // AZBEANF2.2585
    	if ( A067 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A067", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A067 == null ) Global.setVar( "AR2011A067", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A067", A067.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A067", "" ); } // AZBEANF2.2570
    	// -- wastetreatmentChargeCode // AZBEANF2.2585
    	if ( A068 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A068", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A068 == null ) Global.setVar( "AR2011A068", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A068", A068.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A068", "" ); } // AZBEANF2.2570
    	// -- energychargecode // AZBEANF2.2585
    	if ( A069 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A069", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A069 == null ) Global.setVar( "AR2011A069", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A069", A069.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A069", "" ); } // AZBEANF2.2570
    	// -- chargeCode1 // AZBEANF2.2585
    	if ( A070 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A070", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A070 == null ) Global.setVar( "AR2011A070", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A070", A070.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A070", "" ); } // AZBEANF2.2570
    	// -- chargeCode2 // AZBEANF2.2585
    	if ( A071 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A071", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A071 == null ) Global.setVar( "AR2011A071", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A071", A071.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A071", "" ); } // AZBEANF2.2570
    	// -- productCodeId // AZBEANF2.2585
    	if ( A072 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A072", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A072 == null ) Global.setVar( "AR2011A072", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A072", A072.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A072", "" ); } // AZBEANF2.2570
    	// -- nadcapcertCode // AZBEANF2.2585
    	if ( A073 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A073", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A073 == null ) Global.setVar( "AR2011A073", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A073", A073.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A073", "" ); } // AZBEANF2.2570
    	// -- taxResalesNumber // AZBEANF2.2585
    	if ( A074 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A074", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A074 == null ) Global.setVar( "AR2011A074", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A074", A074.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A074", "" ); } // AZBEANF2.2570
    	// -- salutationId // AZBEANF2.2585
    	if ( A075 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A075", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A075 == null ) Global.setVar( "AR2011A075", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A075", A075.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A075", "" ); } // AZBEANF2.2570
    	// -- firstName // AZBEANF2.2585
    	if ( A076 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A076", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A076 == null ) Global.setVar( "AR2011A076", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A076", A076.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A076", "" ); } // AZBEANF2.2570
    	// -- middleInitial // AZBEANF2.2585
    	if ( A077 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A077", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A077 == null ) Global.setVar( "AR2011A077", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A077", A077.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A077", "" ); } // AZBEANF2.2570
    	// -- lastName // AZBEANF2.2585
    	if ( A079 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A079", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A079 == null ) Global.setVar( "AR2011A079", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A079", A079.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A079", "" ); } // AZBEANF2.2570
    	// -- billtoBillingNotes // AZBEANF2.2585
    	if ( A080 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A080", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A080 == null ) Global.setVar( "AR2011A080", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A080", A080.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A080", "" ); } // AZBEANF2.2570
    	// -- priceChangedBy // AZBEANF2.2585
    	if ( A081 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A081", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A081 == null ) Global.setVar( "AR2011A081", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A081", A081.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A081", "" ); } // AZBEANF2.2570
    	// -- qbSalutation // AZBEANF2.2585
    	if ( A082 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A082", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A082 == null ) Global.setVar( "AR2011A082", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A082", A082.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A082", "" ); } // AZBEANF2.2570
    	// -- qbFirstName // AZBEANF2.2585
    	if ( A083 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A083", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A083 == null ) Global.setVar( "AR2011A083", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A083", A083.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A083", "" ); } // AZBEANF2.2570
    	// -- qbMiddleName // AZBEANF2.2585
    	if ( A084 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A084", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A084 == null ) Global.setVar( "AR2011A084", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A084", A084.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A084", "" ); } // AZBEANF2.2570
    	// -- qbLastName // AZBEANF2.2585
    	if ( A085 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A085", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A085 == null ) Global.setVar( "AR2011A085", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A085", A085.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A085", "" ); } // AZBEANF2.2570
    	// -- qbCellPhone // AZBEANF2.2585
    	if ( A086 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A086", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A086 == null ) Global.setVar( "AR2011A086", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A086", A086.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A086", "" ); } // AZBEANF2.2570
    	// -- qbEmail // AZBEANF2.2585
    	if ( A087 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A087", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A087 == null ) Global.setVar( "AR2011A087", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A087", A087.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A087", "" ); } // AZBEANF2.2570
    	// -- qbClass // AZBEANF2.2585
    	if ( A088 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A088", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A088 == null ) Global.setVar( "AR2011A088", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A088", A088.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A088", "" ); } // AZBEANF2.2570
    	// -- qbCustomerTitle // AZBEANF2.2585
    	if ( A090 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A090", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A090 == null ) Global.setVar( "AR2011A090", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A090", A090.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A090", "" ); } // AZBEANF2.2570
    	// -- creditStatus // AZBEANF2.2585
    	if ( A099 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A099", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A099 == null ) Global.setVar( "AR2011A099", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A099", A099.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A099", "" ); } // AZBEANF2.2570
    	// -- siteId // AZBEANF2.2585
    	if ( A101 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011A101", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A101 == null ) Global.setVar( "AR2011A101", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011A101", A101.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011A101", "" ); } // AZBEANF2.2570
    	// -- revisedBy // AZBEANF2.2585
    	if ( C000 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011C000", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( C000 == null ) Global.setVar( "AR2011C000", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011C000", C000.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011C000", "" ); } // AZBEANF2.2570
    	// -- customerId // AZBEANF2.2585
    	if ( C001 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011C001", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( C001 == null ) Global.setVar( "AR2011C001", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011C001", C001.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011C001", "" ); } // AZBEANF2.2570
    	// -- customerBilltoId // AZBEANF2.2585
    	if ( N000 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N000", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N000 == null ) Global.setVar( "AR2011N000", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N000", gVarDateFormat.format( N000 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N000", "" ); } // AZBEANF2.2570
    	// -- customerSince // AZBEANF2.2585
    	if ( N001 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N001", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N001 == null ) Global.setVar( "AR2011N001", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N001", gVarDateFormat.format( N001 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N001", "" ); } // AZBEANF2.2570
    	// -- firstOrderDate // AZBEANF2.2585
    	if ( N002 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N002", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N002 == null ) Global.setVar( "AR2011N002", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N002", gVarDateFormat.format( N002 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N002", "" ); } // AZBEANF2.2570
    	// -- firstPaymentDate // AZBEANF2.2585
    	if ( N003 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N003", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N003 == null ) Global.setVar( "AR2011N003", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N003", gVarDateFormat.format( N003 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N003", "" ); } // AZBEANF2.2570
    	// -- firstContactDate // AZBEANF2.2585
    	if ( N004 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N004", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N004 == null ) Global.setVar( "AR2011N004", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N004", gVarDateFormat.format( N004 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N004", "" ); } // AZBEANF2.2570
    	// -- firstStatementDate // AZBEANF2.2585
    	if ( N005 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N005", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N005 == null ) Global.setVar( "AR2011N005", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N005", gVarDateFormat.format( N005 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N005", "" ); } // AZBEANF2.2570
    	// -- historyStartDate // AZBEANF2.2585
    	if ( N006 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N006", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N006 == null ) Global.setVar( "AR2011N006", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N006", gVarDateFormat.format( N006 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N006", "" ); } // AZBEANF2.2570
    	// -- lastOrderDate // AZBEANF2.2585
    	if ( N007 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N007", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N007 == null ) Global.setVar( "AR2011N007", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N007", gVarDateFormat.format( N007 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N007", "" ); } // AZBEANF2.2570
    	// -- lastPaymentDate // AZBEANF2.2585
    	if ( N008 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N008", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N008 == null ) Global.setVar( "AR2011N008", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N008", gVarDateFormat.format( N008 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N008", "" ); } // AZBEANF2.2570
    	// -- lastContactDate // AZBEANF2.2585
    	if ( N009 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N009", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N009 == null ) Global.setVar( "AR2011N009", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N009", gVarDateFormat.format( N009 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N009", "" ); } // AZBEANF2.2570
    	// -- lastStatementDate // AZBEANF2.2585
    	if ( N010 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N010", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N010 == null ) Global.setVar( "AR2011N010", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N010", gVarDateFormat.format( N010 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N010", "" ); } // AZBEANF2.2570
    	// -- firstInvoiceDate // AZBEANF2.2585
    	if ( N011 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N011", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N011 == null ) Global.setVar( "AR2011N011", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N011", gVarDateFormat.format( N011 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N011", "" ); } // AZBEANF2.2570
    	// -- lastInvoiceDate // AZBEANF2.2585
    	if ( N012 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N012", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N012 == null ) Global.setVar( "AR2011N012", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N012", gVarDateFormat.format( N012 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N012", "" ); } // AZBEANF2.2570
    	// -- arTicklerDate // AZBEANF2.2585
    	if ( N013 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N013", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N013 == null ) Global.setVar( "AR2011N013", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N013", gVarDateFormat.format( N013 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N013", "" ); } // AZBEANF2.2570
    	// -- agingDate // AZBEANF2.2585
    	if ( N014 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N014", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N014 == null ) Global.setVar( "AR2011N014", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N014", gVarDateFormat.format( N014 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N014", "" ); } // AZBEANF2.2570
    	// -- paymentPromiseDate // AZBEANF2.2585
    	if ( N015 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N015", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N015 == null ) Global.setVar( "AR2011N015", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N015", N015.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N015", "" ); } // AZBEANF2.2570
    	// -- isTaxable // AZBEANF2.2585
    	if ( N016 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N016", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N016 == null ) Global.setVar( "AR2011N016", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N016", N016.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N016", "" ); } // AZBEANF2.2570
    	// -- isFinanceCharge // AZBEANF2.2585
    	if ( N017 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N017", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N017 == null ) Global.setVar( "AR2011N017", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N017", N017.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N017", "" ); } // AZBEANF2.2570
    	// -- isBillable // AZBEANF2.2585
    	if ( N018 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N018", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N018 == null ) Global.setVar( "AR2011N018", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N018", N018.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N018", "" ); } // AZBEANF2.2570
    	// -- paymentPromiseAmount // AZBEANF2.2585
    	if ( N019 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N019", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N019 == null ) Global.setVar( "AR2011N019", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N019", N019.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N019", "" ); } // AZBEANF2.2570
    	// -- financeChargeDaysLimit // AZBEANF2.2585
    	if ( N020 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N020", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N020 == null ) Global.setVar( "AR2011N020", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N020", N020.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N020", "" ); } // AZBEANF2.2570
    	// -- currentDue // AZBEANF2.2585
    	if ( N021 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N021", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N021 == null ) Global.setVar( "AR2011N021", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N021", N021.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N021", "" ); } // AZBEANF2.2570
    	// -- balance3160Days // AZBEANF2.2585
    	if ( N022 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N022", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N022 == null ) Global.setVar( "AR2011N022", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N022", N022.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N022", "" ); } // AZBEANF2.2570
    	// -- balance6190Days // AZBEANF2.2585
    	if ( N023 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N023", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N023 == null ) Global.setVar( "AR2011N023", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N023", N023.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N023", "" ); } // AZBEANF2.2570
    	// -- balance91120Days // AZBEANF2.2585
    	if ( N024 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N024", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N024 == null ) Global.setVar( "AR2011N024", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N024", N024.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N024", "" ); } // AZBEANF2.2570
    	// -- balance121150Days // AZBEANF2.2585
    	if ( N025 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N025", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N025 == null ) Global.setVar( "AR2011N025", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N025", N025.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N025", "" ); } // AZBEANF2.2570
    	// -- balance151180Days // AZBEANF2.2585
    	if ( N026 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N026", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N026 == null ) Global.setVar( "AR2011N026", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N026", N026.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N026", "" ); } // AZBEANF2.2570
    	// -- balance181210Days // AZBEANF2.2585
    	if ( N027 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N027", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N027 == null ) Global.setVar( "AR2011N027", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N027", N027.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N027", "" ); } // AZBEANF2.2570
    	// -- balance211240Days // AZBEANF2.2585
    	if ( N028 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N028", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N028 == null ) Global.setVar( "AR2011N028", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N028", N028.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N028", "" ); } // AZBEANF2.2570
    	// -- balance241Days // AZBEANF2.2585
    	if ( N029 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N029", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N029 == null ) Global.setVar( "AR2011N029", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N029", N029.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N029", "" ); } // AZBEANF2.2570
    	// -- newFinanceCharge // AZBEANF2.2585
    	if ( N030 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N030", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N030 == null ) Global.setVar( "AR2011N030", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N030", N030.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N030", "" ); } // AZBEANF2.2570
    	// -- unpaidFinanceCharges // AZBEANF2.2585
    	if ( N031 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N031", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N031 == null ) Global.setVar( "AR2011N031", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N031", N031.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N031", "" ); } // AZBEANF2.2570
    	// -- onAccount // AZBEANF2.2585
    	if ( N032 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N032", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N032 == null ) Global.setVar( "AR2011N032", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N032", N032.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N032", "" ); } // AZBEANF2.2570
    	// -- ytdFinanceCharge // AZBEANF2.2585
    	if ( N033 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N033", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N033 == null ) Global.setVar( "AR2011N033", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N033", N033.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N033", "" ); } // AZBEANF2.2570
    	// -- lyFinanceCharge // AZBEANF2.2585
    	if ( N034 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N034", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N034 == null ) Global.setVar( "AR2011N034", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N034", N034.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N034", "" ); } // AZBEANF2.2570
    	// -- balanceDue // AZBEANF2.2585
    	if ( N035 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N035", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N035 == null ) Global.setVar( "AR2011N035", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N035", N035.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N035", "" ); } // AZBEANF2.2570
    	// -- creditLimit // AZBEANF2.2585
    	if ( N036 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N036", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N036 == null ) Global.setVar( "AR2011N036", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N036", N036.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N036", "" ); } // AZBEANF2.2570
    	// -- highCreditBalance // AZBEANF2.2585
    	if ( N037 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N037", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N037 == null ) Global.setVar( "AR2011N037", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N037", N037.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N037", "" ); } // AZBEANF2.2570
    	// -- oldInvoiceDaysAllow // AZBEANF2.2585
    	if ( N038 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N038", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N038 == null ) Global.setVar( "AR2011N038", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N038", N038.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N038", "" ); } // AZBEANF2.2570
    	// -- backlogDollars // AZBEANF2.2585
    	if ( N039 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N039", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N039 == null ) Global.setVar( "AR2011N039", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N039", N039.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N039", "" ); } // AZBEANF2.2570
    	// -- daysSinceLastWo // AZBEANF2.2585
    	if ( N040 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N040", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N040 == null ) Global.setVar( "AR2011N040", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N040", N040.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N040", "" ); } // AZBEANF2.2570
    	// -- isDisplayBilltoNotes // AZBEANF2.2585
    	if ( N041 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N041", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N041 == null ) Global.setVar( "AR2011N041", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N041", N041.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N041", "" ); } // AZBEANF2.2570
    	// -- isDoubleCover // AZBEANF2.2585
    	if ( N042 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N042", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N042 == null ) Global.setVar( "AR2011N042", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N042", N042.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N042", "" ); } // AZBEANF2.2570
    	// -- isReworkOk // AZBEANF2.2585
    	if ( N043 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N043", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N043 == null ) Global.setVar( "AR2011N043", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N043", N043.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N043", "" ); } // AZBEANF2.2570
    	// -- isCertify // AZBEANF2.2585
    	if ( N044 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N044", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N044 == null ) Global.setVar( "AR2011N044", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N044", N044.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N044", "" ); } // AZBEANF2.2570
    	// -- amountOfLastOrder // AZBEANF2.2585
    	if ( N045 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N045", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N045 == null ) Global.setVar( "AR2011N045", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N045", N045.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N045", "" ); } // AZBEANF2.2570
    	// -- amountOfLastInvoice // AZBEANF2.2585
    	if ( N046 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N046", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N046 == null ) Global.setVar( "AR2011N046", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N046", N046.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N046", "" ); } // AZBEANF2.2570
    	// -- amountOfLastPayment // AZBEANF2.2585
    	if ( N047 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N047", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N047 == null ) Global.setVar( "AR2011N047", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N047", N047.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N047", "" ); } // AZBEANF2.2570
    	// -- amountOfLastStatement // AZBEANF2.2585
    	if ( N048 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N048", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N048 == null ) Global.setVar( "AR2011N048", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N048", N048.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N048", "" ); } // AZBEANF2.2570
    	// -- amountOfLastContact // AZBEANF2.2585
    	if ( N049 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N049", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N049 == null ) Global.setVar( "AR2011N049", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N049", N049.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N049", "" ); } // AZBEANF2.2570
    	// -- turnaroundDays // AZBEANF2.2585
    	if ( N050 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N050", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N050 == null ) Global.setVar( "AR2011N050", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N050", N050.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N050", "" ); } // AZBEANF2.2570
    	// -- over90Days // AZBEANF2.2585
    	if ( N051 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N051", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N051 == null ) Global.setVar( "AR2011N051", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N051", N051.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N051", "" ); } // AZBEANF2.2570
    	// -- percentOver90 // AZBEANF2.2585
    	if ( N052 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N052", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N052 == null ) Global.setVar( "AR2011N052", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N052", N052.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N052", "" ); } // AZBEANF2.2570
    	// -- over120Days // AZBEANF2.2585
    	if ( N053 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N053", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N053 == null ) Global.setVar( "AR2011N053", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N053", N053.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N053", "" ); } // AZBEANF2.2570
    	// -- over120Percent // AZBEANF2.2585
    	if ( N054 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N054", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N054 == null ) Global.setVar( "AR2011N054", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N054", N054.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N054", "" ); } // AZBEANF2.2570
    	// -- quotesGoodForDays // AZBEANF2.2585
    	if ( N055 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N055", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N055 == null ) Global.setVar( "AR2011N055", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N055", N055.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N055", "" ); } // AZBEANF2.2570
    	// -- retentionYears // AZBEANF2.2585
    	if ( N056 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N056", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N056 == null ) Global.setVar( "AR2011N056", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N056", N056.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N056", "" ); } // AZBEANF2.2570
    	// -- quantityThreshold // AZBEANF2.2585
    	if ( N057 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N057", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N057 == null ) Global.setVar( "AR2011N057", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N057", N057.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N057", "" ); } // AZBEANF2.2570
    	// -- isPrintPriceOnPS // AZBEANF2.2585
    	if ( N058 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N058", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N058 == null ) Global.setVar( "AR2011N058", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N058", N058.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N058", "" ); } // AZBEANF2.2570
    	// -- isPrintInvoiceDetail // AZBEANF2.2585
    	if ( N059 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N059", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N059 == null ) Global.setVar( "AR2011N059", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N059", N059.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N059", "" ); } // AZBEANF2.2570
    	// -- freeExpedites // AZBEANF2.2585
    	if ( N060 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N060", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N060 == null ) Global.setVar( "AR2011N060", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N060", N060.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N060", "" ); } // AZBEANF2.2570
    	// -- salesToday // AZBEANF2.2585
    	if ( N061 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N061", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N061 == null ) Global.setVar( "AR2011N061", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N061", N061.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N061", "" ); } // AZBEANF2.2570
    	// -- salesPtd // AZBEANF2.2585
    	if ( N062 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N062", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N062 == null ) Global.setVar( "AR2011N062", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N062", N062.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N062", "" ); } // AZBEANF2.2570
    	// -- salesQtd // AZBEANF2.2585
    	if ( N063 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N063", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N063 == null ) Global.setVar( "AR2011N063", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N063", N063.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N063", "" ); } // AZBEANF2.2570
    	// -- salesYtd // AZBEANF2.2585
    	if ( N064 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N064", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N064 == null ) Global.setVar( "AR2011N064", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N064", N064.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N064", "" ); } // AZBEANF2.2570
    	// -- salesLy // AZBEANF2.2585
    	if ( N065 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N065", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N065 == null ) Global.setVar( "AR2011N065", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N065", N065.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N065", "" ); } // AZBEANF2.2570
    	// -- expeditesUsed // AZBEANF2.2585
    	if ( N066 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N066", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N066 == null ) Global.setVar( "AR2011N066", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N066", N066.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N066", "" ); } // AZBEANF2.2570
    	// -- isBillForRework // AZBEANF2.2585
    	if ( N067 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N067", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N067 == null ) Global.setVar( "AR2011N067", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N067", N067.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N067", "" ); } // AZBEANF2.2570
    	// -- prospect // AZBEANF2.2585
    	if ( N068 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N068", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N068 == null ) Global.setVar( "AR2011N068", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N068", N068.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N068", "" ); } // AZBEANF2.2570
    	// -- customer // AZBEANF2.2585
    	if ( N069 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N069", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N069 == null ) Global.setVar( "AR2011N069", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N069", N069.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N069", "" ); } // AZBEANF2.2570
    	// -- formerCustomer // AZBEANF2.2585
    	if ( N070 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N070", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N070 == null ) Global.setVar( "AR2011N070", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N070", N070.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N070", "" ); } // AZBEANF2.2570
    	// -- isContractReview // AZBEANF2.2585
    	if ( N071 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N071", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N071 == null ) Global.setVar( "AR2011N071", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N071", N071.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N071", "" ); } // AZBEANF2.2570
    	// -- isPriceReview // AZBEANF2.2585
    	if ( N072 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N072", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N072 == null ) Global.setVar( "AR2011N072", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N072", N072.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N072", "" ); } // AZBEANF2.2570
    	// -- isInspectionSheet // AZBEANF2.2585
    	if ( N073 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N073", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N073 == null ) Global.setVar( "AR2011N073", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N073", N073.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N073", "" ); } // AZBEANF2.2570
    	// -- isFinalInspection // AZBEANF2.2585
    	if ( N074 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N074", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N074 == null ) Global.setVar( "AR2011N074", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N074", N074.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N074", "" ); } // AZBEANF2.2570
    	// -- isReceivingInspection // AZBEANF2.2585
    	if ( N075 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N075", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N075 == null ) Global.setVar( "AR2011N075", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N075", N075.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N075", "" ); } // AZBEANF2.2570
    	// -- isDetailJobCard // AZBEANF2.2585
    	if ( N076 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N076", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N076 == null ) Global.setVar( "AR2011N076", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N076", N076.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N076", "" ); } // AZBEANF2.2570
    	// -- isPrintResultsForm // AZBEANF2.2585
    	if ( N077 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N077", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N077 == null ) Global.setVar( "AR2011N077", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N077", N077.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N077", "" ); } // AZBEANF2.2570
    	// -- isActive // AZBEANF2.2585
    	if ( N078 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N078", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N078 == null ) Global.setVar( "AR2011N078", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N078", N078.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N078", "" ); } // AZBEANF2.2570
    	// -- isInActive // AZBEANF2.2585
    	if ( N079 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N079", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N079 == null ) Global.setVar( "AR2011N079", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N079", N079.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N079", "" ); } // AZBEANF2.2570
    	// -- isVoid // AZBEANF2.2585
    	if ( N080 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N080", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N080 == null ) Global.setVar( "AR2011N080", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N080", N080.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N080", "" ); } // AZBEANF2.2570
    	// -- isReview // AZBEANF2.2585
    	if ( N081 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N081", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N081 == null ) Global.setVar( "AR2011N081", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N081", N081.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N081", "" ); } // AZBEANF2.2570
    	// -- isSchedule // AZBEANF2.2585
    	if ( N082 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N082", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N082 == null ) Global.setVar( "AR2011N082", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N082", N082.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N082", "" ); } // AZBEANF2.2570
    	// -- isNadcap // AZBEANF2.2585
    	if ( N083 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N083", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N083 == null ) Global.setVar( "AR2011N083", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N083", N083.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N083", "" ); } // AZBEANF2.2570
    	// -- isHandleWithCare // AZBEANF2.2585
    	if ( N084 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N084", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N084 == null ) Global.setVar( "AR2011N084", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N084", N084.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N084", "" ); } // AZBEANF2.2570
    	// -- isNoFod // AZBEANF2.2585
    	if ( N085 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N085", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N085 == null ) Global.setVar( "AR2011N085", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N085", N085.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N085", "" ); } // AZBEANF2.2570
    	// -- paymentsToday // AZBEANF2.2585
    	if ( N086 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N086", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N086 == null ) Global.setVar( "AR2011N086", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N086", N086.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N086", "" ); } // AZBEANF2.2570
    	// -- paymentsPeriodToDate // AZBEANF2.2585
    	if ( N087 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N087", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N087 == null ) Global.setVar( "AR2011N087", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N087", N087.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N087", "" ); } // AZBEANF2.2570
    	// -- paymentsQuarterToDate // AZBEANF2.2585
    	if ( N088 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N088", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N088 == null ) Global.setVar( "AR2011N088", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N088", N088.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N088", "" ); } // AZBEANF2.2570
    	// -- paymentsYearToDate // AZBEANF2.2585
    	if ( N089 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N089", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N089 == null ) Global.setVar( "AR2011N089", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N089", N089.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N089", "" ); } // AZBEANF2.2570
    	// -- paymentsLastYear // AZBEANF2.2585
    	if ( N090 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N090", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N090 == null ) Global.setVar( "AR2011N090", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N090", N090.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N090", "" ); } // AZBEANF2.2570
    	// -- wasteTreatmentPercent // AZBEANF2.2585
    	if ( N091 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N091", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N091 == null ) Global.setVar( "AR2011N091", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N091", N091.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N091", "" ); } // AZBEANF2.2570
    	// -- isCreditApplicationSigned // AZBEANF2.2585
    	if ( N093 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N093", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N093 == null ) Global.setVar( "AR2011N093", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N093", gVarDateFormat.format( N093 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N093", "" ); } // AZBEANF2.2570
    	// -- priceChangedDate // AZBEANF2.2585
    	if ( N094 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N094", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N094 == null ) Global.setVar( "AR2011N094", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N094", N094.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N094", "" ); } // AZBEANF2.2570
    	// -- isSendPartialCerts // AZBEANF2.2585
    	if ( N095 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N095", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N095 == null ) Global.setVar( "AR2011N095", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N095", N095.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N095", "" ); } // AZBEANF2.2570
    	// -- certificationCopies // AZBEANF2.2585
    	if ( N096 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N096", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N096 == null ) Global.setVar( "AR2011N096", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N096", N096.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N096", "" ); } // AZBEANF2.2570
    	// -- isOutsideVendorApprovalRequired // AZBEANF2.2585
    	if ( N097 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N097", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N097 == null ) Global.setVar( "AR2011N097", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N097", N097.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N097", "" ); } // AZBEANF2.2570
    	// -- isWorkOrdersForPoPricedSeparately // AZBEANF2.2585
    	if ( N098 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N098", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N098 == null ) Global.setVar( "AR2011N098", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N098", N098.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N098", "" ); } // AZBEANF2.2570
    	// -- isSendPriceConfirmation // AZBEANF2.2585
    	if ( N099 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N099", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N099 == null ) Global.setVar( "AR2011N099", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N099", N099.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N099", "" ); } // AZBEANF2.2570
    	// -- creditsToday // AZBEANF2.2585
    	if ( N100 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N100", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N100 == null ) Global.setVar( "AR2011N100", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N100", N100.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N100", "" ); } // AZBEANF2.2570
    	// -- creditsPeriodToDate // AZBEANF2.2585
    	if ( N101 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N101", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N101 == null ) Global.setVar( "AR2011N101", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N101", N101.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N101", "" ); } // AZBEANF2.2570
    	// -- creditsQuarterToDate // AZBEANF2.2585
    	if ( N102 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N102", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N102 == null ) Global.setVar( "AR2011N102", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N102", N102.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N102", "" ); } // AZBEANF2.2570
    	// -- creditsYearToDate // AZBEANF2.2585
    	if ( N103 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N103", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N103 == null ) Global.setVar( "AR2011N103", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N103", N103.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N103", "" ); } // AZBEANF2.2570
    	// -- creditsLastYear // AZBEANF2.2585
    	if ( N104 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N104", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N104 == null ) Global.setVar( "AR2011N104", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N104", N104.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N104", "" ); } // AZBEANF2.2570
    	// -- isCreateOrderForEachOpItem // AZBEANF2.2585
    	if ( N105 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N105", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N105 == null ) Global.setVar( "AR2011N105", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N105", N105.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N105", "" ); } // AZBEANF2.2570
    	// -- customerInvoiceMinimum // AZBEANF2.2585
    	if ( N106 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N106", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N106 == null ) Global.setVar( "AR2011N106", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N106", N106.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N106", "" ); } // AZBEANF2.2570
    	// -- isIgnoreMinimumsByDefault // AZBEANF2.2585
    	if ( N107 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N107", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N107 == null ) Global.setVar( "AR2011N107", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N107", N107.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N107", "" ); } // AZBEANF2.2570
    	// -- isItemizedQuote // AZBEANF2.2585
    	if ( N108 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N108", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N108 == null ) Global.setVar( "AR2011N108", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N108", N108.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N108", "" ); } // AZBEANF2.2570
    	// -- isOneInvoiceForAWorkOrder // AZBEANF2.2585
    	if ( N109 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N109", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N109 == null ) Global.setVar( "AR2011N109", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N109", N109.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N109", "" ); } // AZBEANF2.2570
    	// -- isOneInvoiceForAPurchaseOrder // AZBEANF2.2585
    	if ( N110 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N110", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N110 == null ) Global.setVar( "AR2011N110", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N110", N110.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N110", "" ); } // AZBEANF2.2570
    	// -- quoteFollowUpDays // AZBEANF2.2585
    	if ( N111 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N111", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N111 == null ) Global.setVar( "AR2011N111", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N111", N111.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N111", "" ); } // AZBEANF2.2570
    	// -- isControlIdApplies // AZBEANF2.2585
    	if ( N112 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N112", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N112 == null ) Global.setVar( "AR2011N112", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N112", N112.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N112", "" ); } // AZBEANF2.2570
    	// -- isPrintBarcodeOnInvoice // AZBEANF2.2585
    	if ( N113 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N113", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N113 == null ) Global.setVar( "AR2011N113", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N113", N113.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N113", "" ); } // AZBEANF2.2570
    	// -- isControlledUnclassifiedInformation // AZBEANF2.2585
    	if ( N114 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N114", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N114 == null ) Global.setVar( "AR2011N114", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N114", N114.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N114", "" ); } // AZBEANF2.2570
    	// -- isQuoteShowsNonSurchargeSubtotal // AZBEANF2.2585
    	if ( N115 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N115", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N115 == null ) Global.setVar( "AR2011N115", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N115", N115.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N115", "" ); } // AZBEANF2.2570
    	// -- isLotControl // AZBEANF2.2585
    	if ( N116 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N116", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N116 == null ) Global.setVar( "AR2011N116", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N116", N116.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N116", "" ); } // AZBEANF2.2570
    	// -- isSkipQualityReview // AZBEANF2.2585
    	if ( N117 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N117", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N117 == null ) Global.setVar( "AR2011N117", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N117", N117.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N117", "" ); } // AZBEANF2.2570
    	// -- isSkipContractReview // AZBEANF2.2585
    	if ( N118 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N118", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N118 == null ) Global.setVar( "AR2011N118", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N118", N118.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N118", "" ); } // AZBEANF2.2570
    	// -- isGroupedInvoice // AZBEANF2.2585
    	if ( N119 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N119", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N119 == null ) Global.setVar( "AR2011N119", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N119", N119.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N119", "" ); } // AZBEANF2.2570
    	// -- isDoNotEtch // AZBEANF2.2585
    	if ( N120 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N120", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N120 == null ) Global.setVar( "AR2011N120", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N120", N120.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N120", "" ); } // AZBEANF2.2570
    	// -- isBatchInvoice // AZBEANF2.2585
    	if ( N121 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N121", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N121 == null ) Global.setVar( "AR2011N121", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N121", N121.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N121", "" ); } // AZBEANF2.2570
    	// -- isCertificationSignOff // AZBEANF2.2585
    	if ( N122 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N122", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N122 == null ) Global.setVar( "AR2011N122", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N122", N122.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N122", "" ); } // AZBEANF2.2570
    	// -- isRequireThickness // AZBEANF2.2585
    	if ( N123 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N123", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N123 == null ) Global.setVar( "AR2011N123", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N123", N123.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N123", "" ); } // AZBEANF2.2570
    	// -- ignorePartsQuotedForDays // AZBEANF2.2585
    	if ( N124 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N124", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N124 == null ) Global.setVar( "AR2011N124", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N124", N124.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N124", "" ); } // AZBEANF2.2570
    	// -- isHideWasteTreatment // AZBEANF2.2585
    	if ( N125 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N125", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N125 == null ) Global.setVar( "AR2011N125", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N125", N125.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N125", "" ); } // AZBEANF2.2570
    	// -- isDisplayMrb // AZBEANF2.2585
    	if ( N126 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N126", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N126 == null ) Global.setVar( "AR2011N126", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N126", N126.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N126", "" ); } // AZBEANF2.2570
    	// -- isSurchargeSet // AZBEANF2.2585
    	if ( N127 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N127", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N127 == null ) Global.setVar( "AR2011N127", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N127", N127.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N127", "" ); } // AZBEANF2.2570
    	// -- isNoPriceOk // AZBEANF2.2585
    	if ( N128 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N128", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N128 == null ) Global.setVar( "AR2011N128", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N128", N128.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N128", "" ); } // AZBEANF2.2570
    	// -- isAllowWoItemList // AZBEANF2.2585
    	if ( N129 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N129", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N129 == null ) Global.setVar( "AR2011N129", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N129", N129.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N129", "" ); } // AZBEANF2.2570
    	// -- isQualityHold // AZBEANF2.2585
    	if ( N130 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N130", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N130 == null ) Global.setVar( "AR2011N130", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N130", N130.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N130", "" ); } // AZBEANF2.2570
    	// -- isCreditHold // AZBEANF2.2585
    	if ( N131 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N131", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N131 == null ) Global.setVar( "AR2011N131", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N131", N131.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N131", "" ); } // AZBEANF2.2570
    	// -- isOrderEntryHold // AZBEANF2.2585
    	if ( N132 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N132", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N132 == null ) Global.setVar( "AR2011N132", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N132", N132.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N132", "" ); } // AZBEANF2.2570
    	// -- isShippingHold // AZBEANF2.2585
    	if ( N133 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N133", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N133 == null ) Global.setVar( "AR2011N133", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N133", N133.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N133", "" ); } // AZBEANF2.2570
    	// -- isAutoCreditHold // AZBEANF2.2585
    	if ( N134 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N134", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N134 == null ) Global.setVar( "AR2011N134", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N134", N134.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N134", "" ); } // AZBEANF2.2570
    	// -- isSendTerms // AZBEANF2.2585
    	if ( N135 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N135", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N135 == null ) Global.setVar( "AR2011N135", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N135", N135.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N135", "" ); } // AZBEANF2.2570
    	// -- isPoRequired // AZBEANF2.2585
    	if ( N136 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N136", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N136 == null ) Global.setVar( "AR2011N136", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N136", N136.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N136", "" ); } // AZBEANF2.2570
    	// -- isInvoice // AZBEANF2.2585
    	if ( N137 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N137", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N137 == null ) Global.setVar( "AR2011N137", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N137", N137.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N137", "" ); } // AZBEANF2.2570
    	// -- isStatements // AZBEANF2.2585
    	if ( N138 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N138", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N138 == null ) Global.setVar( "AR2011N138", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N138", N138.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N138", "" ); } // AZBEANF2.2570
    	// -- isIncreasePrices // AZBEANF2.2585
    	if ( N139 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N139", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N139 == null ) Global.setVar( "AR2011N139", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N139", N139.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N139", "" ); } // AZBEANF2.2570
    	// -- isChargeForCerts // AZBEANF2.2585
    	if ( N140 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N140", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N140 == null ) Global.setVar( "AR2011N140", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N140", N140.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N140", "" ); } // AZBEANF2.2570
    	// -- minimumBilling // AZBEANF2.2585
    	if ( N141 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N141", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N141 == null ) Global.setVar( "AR2011N141", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N141", N141.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N141", "" ); } // AZBEANF2.2570
    	// -- isSalesCommission // AZBEANF2.2585
    	if ( N142 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N142", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N142 == null ) Global.setVar( "AR2011N142", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N142", N142.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N142", "" ); } // AZBEANF2.2570
    	// -- isSalesTerritorySplit // AZBEANF2.2585
    	if ( N143 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N143", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N143 == null ) Global.setVar( "AR2011N143", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N143", N143.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N143", "" ); } // AZBEANF2.2570
    	// -- isCountAtReceiving // AZBEANF2.2585
    	if ( N144 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N144", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N144 == null ) Global.setVar( "AR2011N144", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N144", N144.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N144", "" ); } // AZBEANF2.2570
    	// -- isCountAtShipping // AZBEANF2.2585
    	if ( N145 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N145", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N145 == null ) Global.setVar( "AR2011N145", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N145", N145.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N145", "" ); } // AZBEANF2.2570
    	// -- htSampleSize // AZBEANF2.2585
    	if ( N146 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N146", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N146 == null ) Global.setVar( "AR2011N146", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N146", N146.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N146", "" ); } // AZBEANF2.2570
    	// -- zincSampleSize // AZBEANF2.2585
    	if ( N147 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N147", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N147 == null ) Global.setVar( "AR2011N147", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N147", N147.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N147", "" ); } // AZBEANF2.2570
    	// -- isSendSamples // AZBEANF2.2585
    	if ( N148 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N148", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N148 == null ) Global.setVar( "AR2011N148", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N148", N148.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N148", "" ); } // AZBEANF2.2570
    	// -- isSendMounts // AZBEANF2.2585
    	if ( N149 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N149", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N149 == null ) Global.setVar( "AR2011N149", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N149", N149.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N149", "" ); } // AZBEANF2.2570
    	// -- isDefaultDefectsAtOe // AZBEANF2.2585
    	if ( N150 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N150", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N150 == null ) Global.setVar( "AR2011N150", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N150", gVarDateFormat.format( N150 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N150", "" ); } // AZBEANF2.2570
    	// -- surchargeEffectiveDate // AZBEANF2.2585
    	if ( N151 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N151", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N151 == null ) Global.setVar( "AR2011N151", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N151", gVarDateFormat.format( N151 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N151", "" ); } // AZBEANF2.2570
    	// -- creditHoldDate // AZBEANF2.2585
    	if ( N152 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N152", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N152 == null ) Global.setVar( "AR2011N152", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N152", gVarDateFormat.format( N152 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N152", "" ); } // AZBEANF2.2570
    	// -- priceIncreaseEffectiveDate // AZBEANF2.2585
    	if ( N153 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N153", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N153 == null ) Global.setVar( "AR2011N153", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N153", N153.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N153", "" ); } // AZBEANF2.2570
    	// -- isExecutePriceIncrease // AZBEANF2.2585
    	if ( N154 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N154", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N154 == null ) Global.setVar( "AR2011N154", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N154", N154.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N154", "" ); } // AZBEANF2.2570
    	// -- isChangeTechniquePrices // AZBEANF2.2585
    	if ( N155 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N155", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N155 == null ) Global.setVar( "AR2011N155", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N155", N155.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N155", "" ); } // AZBEANF2.2570
    	// -- isReturnScrapToCustomer // AZBEANF2.2585
    	if ( N156 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N156", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N156 == null ) Global.setVar( "AR2011N156", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N156", N156.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N156", "" ); } // AZBEANF2.2570
    	// -- isReturnScrapToManufacturer // AZBEANF2.2585
    	if ( N157 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N157", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N157 == null ) Global.setVar( "AR2011N157", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N157", N157.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N157", "" ); } // AZBEANF2.2570
    	// -- isDisposeOfScrap // AZBEANF2.2585
    	if ( N158 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N158", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N158 == null ) Global.setVar( "AR2011N158", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N158", N158.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N158", "" ); } // AZBEANF2.2570
    	// -- isIncreaseForProductCode // AZBEANF2.2585
    	if ( N159 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N159", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N159 == null ) Global.setVar( "AR2011N159", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N159", N159.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N159", "" ); } // AZBEANF2.2570
    	// -- isRollBackThePrices // AZBEANF2.2585
    	if ( N160 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N160", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N160 == null ) Global.setVar( "AR2011N160", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N160", N160.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N160", "" ); } // AZBEANF2.2570
    	// -- statementDays // AZBEANF2.2585
    	if ( N161 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N161", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N161 == null ) Global.setVar( "AR2011N161", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N161", N161.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N161", "" ); } // AZBEANF2.2570
    	// -- holdDays // AZBEANF2.2585
    	if ( N162 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N162", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N162 == null ) Global.setVar( "AR2011N162", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N162", N162.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N162", "" ); } // AZBEANF2.2570
    	// -- unitPriceChangeValue // AZBEANF2.2585
    	if ( N163 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N163", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N163 == null ) Global.setVar( "AR2011N163", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N163", N163.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N163", "" ); } // AZBEANF2.2570
    	// -- minimumPriceChangeValue // AZBEANF2.2585
    	if ( N164 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N164", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N164 == null ) Global.setVar( "AR2011N164", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N164", N164.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N164", "" ); } // AZBEANF2.2570
    	// -- poMinimumPriceChangeValue // AZBEANF2.2585
    	if ( N165 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N165", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N165 == null ) Global.setVar( "AR2011N165", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N165", N165.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N165", "" ); } // AZBEANF2.2570
    	// -- isPackCharge // AZBEANF2.2585
    	if ( N166 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N166", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N166 == null ) Global.setVar( "AR2011N166", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N166", N166.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N166", "" ); } // AZBEANF2.2570
    	// -- isUnpackCharge // AZBEANF2.2585
    	if ( N167 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N167", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N167 == null ) Global.setVar( "AR2011N167", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N167", N167.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N167", "" ); } // AZBEANF2.2570
    	// -- isAutoSendAsnEmail // AZBEANF2.2585
    	if ( N168 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N168", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N168 == null ) Global.setVar( "AR2011N168", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N168", N168.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N168", "" ); } // AZBEANF2.2570
    	// -- isIncludeAsnAttachment // AZBEANF2.2585
    	if ( N170 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N170", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N170 == null ) Global.setVar( "AR2011N170", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N170", N170.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N170", "" ); } // AZBEANF2.2570
    	// -- boxesPerPallet // AZBEANF2.2585
    	if ( N171 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N171", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N171 == null ) Global.setVar( "AR2011N171", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N171", N171.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N171", "" ); } // AZBEANF2.2570
    	// -- quantityPerBox // AZBEANF2.2585
    	if ( N172 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N172", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N172 == null ) Global.setVar( "AR2011N172", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N172", N172.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N172", "" ); } // AZBEANF2.2570
    	// -- lbsPerPallet // AZBEANF2.2585
    	if ( N173 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N173", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N173 == null ) Global.setVar( "AR2011N173", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N173", N173.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N173", "" ); } // AZBEANF2.2570
    	// -- priceVarianceAllowance // AZBEANF2.2585
    	if ( N174 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N174", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N174 == null ) Global.setVar( "AR2011N174", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N174", N174.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N174", "" ); } // AZBEANF2.2570
    	// -- unpostedAppliedCredits // AZBEANF2.2585
    	if ( N175 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N175", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N175 == null ) Global.setVar( "AR2011N175", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N175", N175.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N175", "" ); } // AZBEANF2.2570
    	// -- isFuelSurcharge // AZBEANF2.2585
    	if ( N176 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N176", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N176 == null ) Global.setVar( "AR2011N176", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N176", N176.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N176", "" ); } // AZBEANF2.2570
    	// -- isEnergyCharge // AZBEANF2.2585
    	if ( N177 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N177", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N177 == null ) Global.setVar( "AR2011N177", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N177", N177.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N177", "" ); } // AZBEANF2.2570
    	// -- isWasteTreatment // AZBEANF2.2585
    	if ( N178 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N178", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N178 == null ) Global.setVar( "AR2011N178", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N178", N178.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N178", "" ); } // AZBEANF2.2570
    	// -- isMetalSurcharge // AZBEANF2.2585
    	if ( N179 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N179", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N179 == null ) Global.setVar( "AR2011N179", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N179", N179.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N179", "" ); } // AZBEANF2.2570
    	// -- isBoxCharge // AZBEANF2.2585
    	if ( N180 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N180", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N180 == null ) Global.setVar( "AR2011N180", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N180", N180.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N180", "" ); } // AZBEANF2.2570
    	// -- isPackageCharge // AZBEANF2.2585
    	if ( N181 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N181", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N181 == null ) Global.setVar( "AR2011N181", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N181", N181.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N181", "" ); } // AZBEANF2.2570
    	// -- minimumLot1 // AZBEANF2.2585
    	if ( N182 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N182", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N182 == null ) Global.setVar( "AR2011N182", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N182", N182.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N182", "" ); } // AZBEANF2.2570
    	// -- minimumLot2 // AZBEANF2.2585
    	if ( N183 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N183", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N183 == null ) Global.setVar( "AR2011N183", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N183", N183.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N183", "" ); } // AZBEANF2.2570
    	// -- minimumLot3 // AZBEANF2.2585
    	if ( N184 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N184", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N184 == null ) Global.setVar( "AR2011N184", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N184", N184.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N184", "" ); } // AZBEANF2.2570
    	// -- isChangeUnitPricePercent // AZBEANF2.2585
    	if ( N185 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N185", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N185 == null ) Global.setVar( "AR2011N185", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N185", N185.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N185", "" ); } // AZBEANF2.2570
    	// -- isChangeUnitPriceAdjust // AZBEANF2.2585
    	if ( N186 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N186", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N186 == null ) Global.setVar( "AR2011N186", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N186", N186.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N186", "" ); } // AZBEANF2.2570
    	// -- isChangeMinimumPercent // AZBEANF2.2585
    	if ( N187 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N187", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N187 == null ) Global.setVar( "AR2011N187", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N187", N187.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N187", "" ); } // AZBEANF2.2570
    	// -- isChangeMinimumAdjust // AZBEANF2.2585
    	if ( N188 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N188", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N188 == null ) Global.setVar( "AR2011N188", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N188", N188.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N188", "" ); } // AZBEANF2.2570
    	// -- isChangePoMinimumPercent // AZBEANF2.2585
    	if ( N189 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N189", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N189 == null ) Global.setVar( "AR2011N189", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N189", N189.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N189", "" ); } // AZBEANF2.2570
    	// -- isChangePoMinimumAdjust // AZBEANF2.2585
    	if ( N190 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N190", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N190 == null ) Global.setVar( "AR2011N190", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N190", N190.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N190", "" ); } // AZBEANF2.2570
    	// -- isOneInvoicePerEmail // AZBEANF2.2585
    	if ( N191 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N191", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N191 == null ) Global.setVar( "AR2011N191", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N191", N191.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N191", "" ); } // AZBEANF2.2570
    	// -- isBillPartialShipments // AZBEANF2.2585
    	if ( N192 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N192", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N192 == null ) Global.setVar( "AR2011N192", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N192", N192.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N192", "" ); } // AZBEANF2.2570
    	// -- isBillMultipleCerts // AZBEANF2.2585
    	if ( N193 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N193", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N193 == null ) Global.setVar( "AR2011N193", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N193", N193.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N193", "" ); } // AZBEANF2.2570
    	// -- isShowExpediteOnInvoice // AZBEANF2.2585
    	if ( N194 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N194", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N194 == null ) Global.setVar( "AR2011N194", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N194", N194.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N194", "" ); } // AZBEANF2.2570
    	// -- isIgnoreDuplicatePos // AZBEANF2.2585
    	if ( N195 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N195", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N195 == null ) Global.setVar( "AR2011N195", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N195", N195.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N195", "" ); } // AZBEANF2.2570
    	// -- isEmailCertifications // AZBEANF2.2585
    	if ( N196 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N196", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N196 == null ) Global.setVar( "AR2011N196", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N196", N196.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N196", "" ); } // AZBEANF2.2570
    	// -- isChangeUnitPriceSet // AZBEANF2.2585
    	if ( N197 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N197", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N197 == null ) Global.setVar( "AR2011N197", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N197", N197.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N197", "" ); } // AZBEANF2.2570
    	// -- isChangeMinimumSet // AZBEANF2.2585
    	if ( N198 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N198", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N198 == null ) Global.setVar( "AR2011N198", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N198", N198.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N198", "" ); } // AZBEANF2.2570
    	// -- isChangePoMinimumSet // AZBEANF2.2585
    	if ( N215 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N215", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N215 == null ) Global.setVar( "AR2011N215", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N215", N215.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N215", "" ); } // AZBEANF2.2570
    	// -- isBluePrintsRequired // AZBEANF2.2585
    	if ( N216 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N216", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N216 == null ) Global.setVar( "AR2011N216", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N216", N216.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N216", "" ); } // AZBEANF2.2570
    	// -- qtyDiscrepancyAllowance // AZBEANF2.2585
    	if ( N217 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N217", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N217 == null ) Global.setVar( "AR2011N217", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N217", N217.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N217", "" ); } // AZBEANF2.2570
    	// -- isInvoiceSubtotals // AZBEANF2.2585
    	if ( N218 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N218", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N218 == null ) Global.setVar( "AR2011N218", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N218", N218.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N218", "" ); } // AZBEANF2.2570
    	// -- isEmailInvoices // AZBEANF2.2585
    	if ( N219 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N219", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N219 == null ) Global.setVar( "AR2011N219", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N219", N219.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N219", "" ); } // AZBEANF2.2570
    	// -- isRollSurchargesForward // AZBEANF2.2585
    	if ( N220 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N220", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N220 == null ) Global.setVar( "AR2011N220", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N220", N220.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N220", "" ); } // AZBEANF2.2570
    	// -- isPrintInvoices // AZBEANF2.2585
    	if ( N222 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N222", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N222 == null ) Global.setVar( "AR2011N222", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N222", N222.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N222", "" ); } // AZBEANF2.2570
    	// -- invoicePercentAllow // AZBEANF2.2585
    	if ( N223 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N223", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N223 == null ) Global.setVar( "AR2011N223", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N223", N223.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N223", "" ); } // AZBEANF2.2570
    	// -- isOePriceCheck // AZBEANF2.2585
    	if ( N225 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N225", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N225 == null ) Global.setVar( "AR2011N225", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N225", N225.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N225", "" ); } // AZBEANF2.2570
    	// -- totalPartPlans // AZBEANF2.2585
    	if ( N226 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N226", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N226 == null ) Global.setVar( "AR2011N226", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N226", N226.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N226", "" ); } // AZBEANF2.2570
    	// -- activePartPlans // AZBEANF2.2585
    	if ( N227 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N227", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N227 == null ) Global.setVar( "AR2011N227", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N227", N227.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N227", "" ); } // AZBEANF2.2570
    	// -- plansNeverRun // AZBEANF2.2585
    	if ( N228 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N228", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N228 == null ) Global.setVar( "AR2011N228", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N228", N228.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N228", "" ); } // AZBEANF2.2570
    	// -- oldPartPlans // AZBEANF2.2585
    	if ( N230 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N230", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N230 == null ) Global.setVar( "AR2011N230", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N230", N230.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N230", "" ); } // AZBEANF2.2570
    	// -- fuelCharge // AZBEANF2.2585
    	if ( N231 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N231", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N231 == null ) Global.setVar( "AR2011N231", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N231", N231.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N231", "" ); } // AZBEANF2.2570
    	// -- boxCharge // AZBEANF2.2585
    	if ( N232 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N232", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N232 == null ) Global.setVar( "AR2011N232", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N232", N232.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N232", "" ); } // AZBEANF2.2570
    	// -- certCharge // AZBEANF2.2585
    	if ( N233 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N233", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N233 == null ) Global.setVar( "AR2011N233", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N233", N233.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N233", "" ); } // AZBEANF2.2570
    	// -- deliveryChargeAmount // AZBEANF2.2585
    	if ( N234 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N234", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N234 == null ) Global.setVar( "AR2011N234", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N234", N234.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N234", "" ); } // AZBEANF2.2570
    	// -- isDeliveryCharge // AZBEANF2.2585
    	if ( N237 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N237", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N237 == null ) Global.setVar( "AR2011N237", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N237", N237.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N237", "" ); } // AZBEANF2.2570
    	// -- openInvoiceDays // AZBEANF2.2585
    	if ( N238 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N238", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N238 == null ) Global.setVar( "AR2011N238", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N238", N238.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N238", "" ); } // AZBEANF2.2570
    	// -- openInvoices // AZBEANF2.2585
    	if ( N239 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N239", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N239 == null ) Global.setVar( "AR2011N239", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N239", N239.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N239", "" ); } // AZBEANF2.2570
    	// -- openInvoicesAverageAge // AZBEANF2.2585
    	if ( N240 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N240", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N240 == null ) Global.setVar( "AR2011N240", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N240", N240.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N240", "" ); } // AZBEANF2.2570
    	// -- averagePayDays // AZBEANF2.2585
    	if ( N241 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N241", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N241 == null ) Global.setVar( "AR2011N241", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N241", N241.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N241", "" ); } // AZBEANF2.2570
    	// -- invoicesYtdPlusLastyear // AZBEANF2.2585
    	if ( N242 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N242", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N242 == null ) Global.setVar( "AR2011N242", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N242", N242.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N242", "" ); } // AZBEANF2.2570
    	// -- averageInvoiceAmount // AZBEANF2.2585
    	if ( N243 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N243", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N243 == null ) Global.setVar( "AR2011N243", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N243", N243.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N243", "" ); } // AZBEANF2.2570
    	// -- highestInvoiceAmount // AZBEANF2.2585
    	if ( N244 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N244", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N244 == null ) Global.setVar( "AR2011N244", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N244", N244.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N244", "" ); } // AZBEANF2.2570
    	// -- highestOpenBalance // AZBEANF2.2585
    	if ( N245 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N245", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N245 == null ) Global.setVar( "AR2011N245", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N245", N245.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N245", "" ); } // AZBEANF2.2570
    	// -- highestOpenInvoice // AZBEANF2.2585
    	if ( N247 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N247", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N247 == null ) Global.setVar( "AR2011N247", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N247", N247.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N247", "" ); } // AZBEANF2.2570
    	// -- isHidden // AZBEANF2.2585
    	if ( N248 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N248", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N248 == null ) Global.setVar( "AR2011N248", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N248", N248.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N248", "" ); } // AZBEANF2.2570
    	// -- isSelectTick // AZBEANF2.2585
    	if ( N249 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N249", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N249 == null ) Global.setVar( "AR2011N249", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N249", N249.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N249", "" ); } // AZBEANF2.2570
    	// -- isSelectFlag // AZBEANF2.2585
    	if ( N250 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N250", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N250 == null ) Global.setVar( "AR2011N250", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N250", N250.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N250", "" ); } // AZBEANF2.2570
    	// -- revisedTime // AZBEANF2.2585
    	if ( N251 == null ) // AZBEANF2.1725
    		Global.setVar( "AR2011N251", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N251 == null ) Global.setVar( "AR2011N251", "" ); // AZBEANF2.2530
    			else Global.setVar( "AR2011N251", gVarDateFormat.format( N251 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "AR2011N251", "" ); } // AZBEANF2.2570
    	// -- revisedDate // AZBEANF2.2585
    	Global.setVar( "AR2011notes", notes == null ? "" : notes ); // AZBEANF2.1795
    } // AZBEANF2.1810
    // AZBEAN04 Navigation Functions // AZBEAN04.1035
    public void next() { // AZBEAN04.2015
    	try { // AZBEAN04.2025
    		ResultSet rsData = Global.executeQuery( "SELECT customerId,customerBilltoId" // AZBEAN04.2060
    			+" FROM aparCustomerBillto WHERE customerId = '"+ C000 +"' AND customerBilltoId >= '" +C001 +"' ORDER BY customerBilltoId " ); // AZBEAN04.2110
    		rsData.next(); // AZBEAN04.2125
    		rsData.next(); // AZBEAN04.2140
    		if ( true && rsData.getString( "customerId" ).equals( C000 ) ) // AZBEAN04.2180
    			readData( rsData.getString( "customerId" ),rsData.getString( "customerBilltoId" ), false ); // AZBEAN04.2220
    		rsData.close(); } catch( Exception ignore ){} // AZBEAN04.2235
    } // AZBEAN04.2245
    public void previous() { // AZBEAN04.3015
    	try { //BEAN04.3025
    ResultSet rsData = Global.executeQuery("SELECT customerId,customerBilltoId FROM aparCustomerBillto WHERE  customerId='"+C000+"' and  customerBilltoId<='"+C001+"'  ORDER BY customerBilltoId DESC");//BEAN04.3095
    rsData.next();//BEAN04.3110
    rsData.next();//BEAN04.3125
    //BEAN04.3130
    if (true  && rsData.getString("customerId").equals(C000) )//BEAN04.3170
    readData(rsData.getString("customerId"),rsData.getString("customerBilltoId"),false);rsData.close();}//BEAN04.3210
    catch(Exception e){}//BEAN04.3225
    }//BEAN04.3235
    public void last(){//BEAN04.4015
    try{//BEAN04.4025
    ResultSet rsData = Global.executeQuery("SELECT customerId,customerBilltoId FROM aparCustomerBillto WHERE  customerId='"+C000+"' and  1=1  ORDER BY customerBilltoId" );//BEAN04.4105
    rsData.last();//BEAN04.4120
    readData(rsData.getString("customerId"),rsData.getString("customerBilltoId"),false);rsData.close();}//BEAN04.4160
    catch(Exception e){padData();}//BEAN04.4175
    }//BEAN04.4185
    public void first(){//BEAN04.5015
    try{//BEAN04.5025
    ResultSet rsData = Global.executeQuery("SELECT customerId,customerBilltoId FROM aparCustomerBillto ORDER BY customerId,customerBilltoId" );//BEAN04.5080
    rsData.first();//BEAN04.5095
    readData(rsData.getString("customerId"),rsData.getString("customerBilltoId"),false);rsData.close();}//BEAN04.5135
    catch(Exception e){padData();}//BEAN04.5150
    }//BEAN04.5160
    // AZBEANG1 Write Read // AZBEANG1.140
    public boolean writeData() { // AZBEANG1.155
    	varArray<String> colNames = new varArray<>(); // AZBEANG1.170
    	varArray<Object> colValues = new varArray<>(); // AZBEANG1.185
    	varArray<Integer> sqlTypes = new varArray<>(); // AZBEANG1.200
    	varArray<String> keyNames = new varArray<>(); // AZBEANG1.215
    	varArray<Object> keyValues = new varArray<>(); // AZBEANG1.230
    	colNames.add( "customerBilltoDesc" ); // AZBEANG1.1230
    	if ( A001 == null ) A001=""; // AZBEANG1.1260
    	colValues.add( A001.substring( 0, Math.min( A001.length(), 90 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "nickname" ); // AZBEANG1.1230
    	if ( A002 == null ) A002=""; // AZBEANG1.1260
    	colValues.add( A002.substring( 0, Math.min( A002.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "addressLine1" ); // AZBEANG1.1230
    	if ( A003 == null ) A003=""; // AZBEANG1.1260
    	colValues.add( A003.substring( 0, Math.min( A003.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "addressLine2" ); // AZBEANG1.1230
    	if ( A004 == null ) A004=""; // AZBEANG1.1260
    	colValues.add( A004.substring( 0, Math.min( A004.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "addressLine3" ); // AZBEANG1.1230
    	if ( A005 == null ) A005=""; // AZBEANG1.1260
    	colValues.add( A005.substring( 0, Math.min( A005.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "alphaKey" ); // AZBEANG1.1230
    	if ( A006 == null ) A006=""; // AZBEANG1.1260
    	colValues.add( A006.substring( 0, Math.min( A006.length(), 12 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "city" ); // AZBEANG1.1230
    	if ( A007 == null ) A007=""; // AZBEANG1.1260
    	colValues.add( A007.substring( 0, Math.min( A007.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "countryId" ); // AZBEANG1.1230
    	if ( A008 == null ) A008=""; // AZBEANG1.1260
    	colValues.add( A008.substring( 0, Math.min( A008.length(), 3 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "countryStateId" ); // AZBEANG1.1230
    	if ( A009 == null ) A009=""; // AZBEANG1.1260
    	colValues.add( A009.substring( 0, Math.min( A009.length(), 3 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "cityStateAndZip" ); // AZBEANG1.1230
    	if ( A010 == null ) A010=""; // AZBEANG1.1260
    	colValues.add( A010.substring( 0, Math.min( A010.length(), 40 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "postalCode" ); // AZBEANG1.1230
    	if ( A011 == null ) A011=""; // AZBEANG1.1260
    	colValues.add( A011.substring( 0, Math.min( A011.length(), 12 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "imageId" ); // AZBEANG1.1230
    	if ( A012 == null ) A012=""; // AZBEANG1.1260
    	colValues.add( A012.substring( 0, Math.min( A012.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "timeZone" ); // AZBEANG1.1230
    	if ( A013 == null ) A013=""; // AZBEANG1.1260
    	colValues.add( A013.substring( 0, Math.min( A013.length(), 3 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "companyPhone1" ); // AZBEANG1.1230
    	if ( A014 == null ) A014=""; // AZBEANG1.1260
    	colValues.add( A014.substring( 0, Math.min( A014.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "companyPhone2" ); // AZBEANG1.1230
    	if ( A015 == null ) A015=""; // AZBEANG1.1260
    	colValues.add( A015.substring( 0, Math.min( A015.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "companyFax" ); // AZBEANG1.1230
    	if ( A016 == null ) A016=""; // AZBEANG1.1260
    	colValues.add( A016.substring( 0, Math.min( A016.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "companyPhone3" ); // AZBEANG1.1230
    	if ( A017 == null ) A017=""; // AZBEANG1.1260
    	colValues.add( A017.substring( 0, Math.min( A017.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "currencyId" ); // AZBEANG1.1230
    	if ( A018 == null ) A018=""; // AZBEANG1.1260
    	colValues.add( A018.substring( 0, Math.min( A018.length(), 3 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "webAddress" ); // AZBEANG1.1230
    	if ( A019 == null ) A019=""; // AZBEANG1.1260
    	colValues.add( A019.substring( 0, Math.min( A019.length(), 80 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "attention" ); // AZBEANG1.1230
    	if ( A020 == null ) A020=""; // AZBEANG1.1260
    	colValues.add( A020.substring( 0, Math.min( A020.length(), 6 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "contact" ); // AZBEANG1.1230
    	if ( A021 == null ) A021=""; // AZBEANG1.1260
    	colValues.add( A021.substring( 0, Math.min( A021.length(), 6 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "attentionName" ); // AZBEANG1.1230
    	if ( A022 == null ) A022=""; // AZBEANG1.1260
    	colValues.add( A022.substring( 0, Math.min( A022.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "contactName" ); // AZBEANG1.1230
    	if ( A023 == null ) A023=""; // AZBEANG1.1260
    	colValues.add( A023.substring( 0, Math.min( A023.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "attentionEmail" ); // AZBEANG1.1230
    	if ( A024 == null ) A024=""; // AZBEANG1.1260
    	colValues.add( A024.substring( 0, Math.min( A024.length(), 50 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "contactEmail" ); // AZBEANG1.1230
    	if ( A025 == null ) A025=""; // AZBEANG1.1260
    	colValues.add( A025.substring( 0, Math.min( A025.length(), 50 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "contactPhone" ); // AZBEANG1.1230
    	if ( A026 == null ) A026=""; // AZBEANG1.1260
    	colValues.add( A026.substring( 0, Math.min( A026.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "certificationEmail" ); // AZBEANG1.1230
    	if ( A027 == null ) A027=""; // AZBEANG1.1260
    	colValues.add( A027.substring( 0, Math.min( A027.length(), 50 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "invoiceEmail" ); // AZBEANG1.1230
    	if ( A028 == null ) A028=""; // AZBEANG1.1260
    	colValues.add( A028.substring( 0, Math.min( A028.length(), 50 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "statementEmail" ); // AZBEANG1.1230
    	if ( A029 == null ) A029=""; // AZBEANG1.1260
    	colValues.add( A029.substring( 0, Math.min( A029.length(), 50 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "commentBox" ); // AZBEANG1.1230
    	colValues.add( A030 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "packagingTypeId" ); // AZBEANG1.1230
    	if ( A031 == null ) A031=""; // AZBEANG1.1260
    	colValues.add( A031.substring( 0, Math.min( A031.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "unitOfPrice" ); // AZBEANG1.1230
    	if ( A032 == null ) A032=""; // AZBEANG1.1260
    	colValues.add( A032.substring( 0, Math.min( A032.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "productionSortOrder" ); // AZBEANG1.1230
    	if ( A033 == null ) A033=""; // AZBEANG1.1260
    	colValues.add( A033.substring( 0, Math.min( A033.length(), 3 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "paymentsAppliedBy" ); // AZBEANG1.1230
    	if ( A034 == null ) A034=""; // AZBEANG1.1260
    	colValues.add( A034.substring( 0, Math.min( A034.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "manager" ); // AZBEANG1.1230
    	if ( A035 == null ) A035=""; // AZBEANG1.1260
    	colValues.add( A035.substring( 0, Math.min( A035.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "ouraccount" ); // AZBEANG1.1230
    	if ( A036 == null ) A036=""; // AZBEANG1.1260
    	colValues.add( A036.substring( 0, Math.min( A036.length(), 25 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "priority" ); // AZBEANG1.1230
    	if ( A037 == null ) A037=""; // AZBEANG1.1260
    	colValues.add( A037.substring( 0, Math.min( A037.length(), 3 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "lastInvoice" ); // AZBEANG1.1230
    	if ( A038 == null ) A038=""; // AZBEANG1.1260
    	colValues.add( A038.substring( 0, Math.min( A038.length(), 8 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "lastWorkOrder" ); // AZBEANG1.1230
    	if ( A039 == null ) A039=""; // AZBEANG1.1260
    	colValues.add( A039.substring( 0, Math.min( A039.length(), 8 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "lastPaymentCheck" ); // AZBEANG1.1230
    	if ( A040 == null ) A040=""; // AZBEANG1.1260
    	colValues.add( A040.substring( 0, Math.min( A040.length(), 8 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "upsAccount" ); // AZBEANG1.1230
    	if ( A041 == null ) A041=""; // AZBEANG1.1260
    	colValues.add( A041.substring( 0, Math.min( A041.length(), 30 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "fedExAccount" ); // AZBEANG1.1230
    	if ( A042 == null ) A042=""; // AZBEANG1.1260
    	colValues.add( A042.substring( 0, Math.min( A042.length(), 30 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "customerShipToId" ); // AZBEANG1.1230
    	if ( A043 == null ) A043=""; // AZBEANG1.1260
    	colValues.add( A043.substring( 0, Math.min( A043.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "defaultLocation" ); // AZBEANG1.1230
    	if ( A044 == null ) A044=""; // AZBEANG1.1260
    	colValues.add( A044.substring( 0, Math.min( A044.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "arTermsId" ); // AZBEANG1.1230
    	if ( A045 == null ) A045=""; // AZBEANG1.1260
    	colValues.add( A045.substring( 0, Math.min( A045.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "creditLimitId" ); // AZBEANG1.1230
    	if ( A046 == null ) A046=""; // AZBEANG1.1260
    	colValues.add( A046.substring( 0, Math.min( A046.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "financeChargeId" ); // AZBEANG1.1230
    	if ( A047 == null ) A047=""; // AZBEANG1.1260
    	colValues.add( A047.substring( 0, Math.min( A047.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "packageTypeId" ); // AZBEANG1.1230
    	if ( A048 == null ) A048=""; // AZBEANG1.1260
    	colValues.add( A048.substring( 0, Math.min( A048.length(), 12 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "salesGroup" ); // AZBEANG1.1230
    	if ( A049 == null ) A049=""; // AZBEANG1.1260
    	colValues.add( A049.substring( 0, Math.min( A049.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "shipZoneId" ); // AZBEANG1.1230
    	if ( A050 == null ) A050=""; // AZBEANG1.1260
    	colValues.add( A050.substring( 0, Math.min( A050.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "shipMethodId" ); // AZBEANG1.1230
    	if ( A051 == null ) A051=""; // AZBEANG1.1260
    	colValues.add( A051.substring( 0, Math.min( A051.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "qbCompanyName" ); // AZBEANG1.1230
    	if ( A052 == null ) A052=""; // AZBEANG1.1260
    	colValues.add( A052.substring( 0, Math.min( A052.length(), 40 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "quickbooksCustomerName" ); // AZBEANG1.1230
    	if ( A053 == null ) A053=""; // AZBEANG1.1260
    	colValues.add( A053.substring( 0, Math.min( A053.length(), 30 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "customerGroupId" ); // AZBEANG1.1230
    	if ( A054 == null ) A054=""; // AZBEANG1.1260
    	colValues.add( A054.substring( 0, Math.min( A054.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "customerLevelId" ); // AZBEANG1.1230
    	if ( A055 == null ) A055=""; // AZBEANG1.1260
    	colValues.add( A055.substring( 0, Math.min( A055.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "customerClassId" ); // AZBEANG1.1230
    	if ( A056 == null ) A056=""; // AZBEANG1.1260
    	colValues.add( A056.substring( 0, Math.min( A056.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "quickbooksCustomerClass" ); // AZBEANG1.1230
    	if ( A057 == null ) A057=""; // AZBEANG1.1260
    	colValues.add( A057.substring( 0, Math.min( A057.length(), 12 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "blanketPo" ); // AZBEANG1.1230
    	if ( A058 == null ) A058=""; // AZBEANG1.1260
    	colValues.add( A058.substring( 0, Math.min( A058.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "federalTaxId" ); // AZBEANG1.1230
    	if ( A059 == null ) A059=""; // AZBEANG1.1260
    	colValues.add( A059.substring( 0, Math.min( A059.length(), 30 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "priceListId" ); // AZBEANG1.1230
    	if ( A060 == null ) A060=""; // AZBEANG1.1260
    	colValues.add( A060.substring( 0, Math.min( A060.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "salesTerritoryId" ); // AZBEANG1.1230
    	if ( A061 == null ) A061=""; // AZBEANG1.1260
    	colValues.add( A061.substring( 0, Math.min( A061.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "salesTax" ); // AZBEANG1.1230
    	if ( A062 == null ) A062=""; // AZBEANG1.1260
    	colValues.add( A062.substring( 0, Math.min( A062.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "taxExemptId" ); // AZBEANG1.1230
    	if ( A063 == null ) A063=""; // AZBEANG1.1260
    	colValues.add( A063.substring( 0, Math.min( A063.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "certificationChargeCode" ); // AZBEANG1.1230
    	if ( A064 == null ) A064=""; // AZBEANG1.1260
    	colValues.add( A064.substring( 0, Math.min( A064.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "packChargeCode" ); // AZBEANG1.1230
    	if ( A065 == null ) A065=""; // AZBEANG1.1260
    	colValues.add( A065.substring( 0, Math.min( A065.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "unpackChargeCode" ); // AZBEANG1.1230
    	if ( A066 == null ) A066=""; // AZBEANG1.1260
    	colValues.add( A066.substring( 0, Math.min( A066.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "wastetreatmentChargeCode" ); // AZBEANG1.1230
    	if ( A067 == null ) A067=""; // AZBEANG1.1260
    	colValues.add( A067.substring( 0, Math.min( A067.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "energychargecode" ); // AZBEANG1.1230
    	if ( A068 == null ) A068=""; // AZBEANG1.1260
    	colValues.add( A068.substring( 0, Math.min( A068.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "chargeCode1" ); // AZBEANG1.1230
    	if ( A069 == null ) A069=""; // AZBEANG1.1260
    	colValues.add( A069.substring( 0, Math.min( A069.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "chargeCode2" ); // AZBEANG1.1230
    	if ( A070 == null ) A070=""; // AZBEANG1.1260
    	colValues.add( A070.substring( 0, Math.min( A070.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "productCodeId" ); // AZBEANG1.1230
    	if ( A071 == null ) A071=""; // AZBEANG1.1260
    	colValues.add( A071.substring( 0, Math.min( A071.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "nadcapcertCode" ); // AZBEANG1.1230
    	if ( A072 == null ) A072=""; // AZBEANG1.1260
    	colValues.add( A072.substring( 0, Math.min( A072.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "taxResalesNumber" ); // AZBEANG1.1230
    	if ( A073 == null ) A073=""; // AZBEANG1.1260
    	colValues.add( A073.substring( 0, Math.min( A073.length(), 16 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "salutationId" ); // AZBEANG1.1230
    	if ( A074 == null ) A074=""; // AZBEANG1.1260
    	colValues.add( A074.substring( 0, Math.min( A074.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "firstName" ); // AZBEANG1.1230
    	if ( A075 == null ) A075=""; // AZBEANG1.1260
    	colValues.add( A075.substring( 0, Math.min( A075.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "middleInitial" ); // AZBEANG1.1230
    	if ( A076 == null ) A076=""; // AZBEANG1.1260
    	colValues.add( A076.substring( 0, Math.min( A076.length(), 1 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "lastName" ); // AZBEANG1.1230
    	if ( A077 == null ) A077=""; // AZBEANG1.1260
    	colValues.add( A077.substring( 0, Math.min( A077.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "billtoBillingNotes" ); // AZBEANG1.1230
    	colValues.add( A079 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "priceChangedBy" ); // AZBEANG1.1230
    	if ( A080 == null ) A080=""; // AZBEANG1.1260
    	colValues.add( A080.substring( 0, Math.min( A080.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "qbSalutation" ); // AZBEANG1.1230
    	if ( A081 == null ) A081=""; // AZBEANG1.1260
    	colValues.add( A081.substring( 0, Math.min( A081.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "qbFirstName" ); // AZBEANG1.1230
    	if ( A082 == null ) A082=""; // AZBEANG1.1260
    	colValues.add( A082.substring( 0, Math.min( A082.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "qbMiddleName" ); // AZBEANG1.1230
    	if ( A083 == null ) A083=""; // AZBEANG1.1260
    	colValues.add( A083.substring( 0, Math.min( A083.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "qbLastName" ); // AZBEANG1.1230
    	if ( A084 == null ) A084=""; // AZBEANG1.1260
    	colValues.add( A084.substring( 0, Math.min( A084.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "qbCellPhone" ); // AZBEANG1.1230
    	if ( A085 == null ) A085=""; // AZBEANG1.1260
    	colValues.add( A085.substring( 0, Math.min( A085.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "qbEmail" ); // AZBEANG1.1230
    	if ( A086 == null ) A086=""; // AZBEANG1.1260
    	colValues.add( A086.substring( 0, Math.min( A086.length(), 50 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "qbClass" ); // AZBEANG1.1230
    	if ( A087 == null ) A087=""; // AZBEANG1.1260
    	colValues.add( A087.substring( 0, Math.min( A087.length(), 12 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "qbCustomerTitle" ); // AZBEANG1.1230
    	if ( A088 == null ) A088=""; // AZBEANG1.1260
    	colValues.add( A088.substring( 0, Math.min( A088.length(), 30 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "creditStatus" ); // AZBEANG1.1230
    	if ( A090 == null ) A090=""; // AZBEANG1.1260
    	colValues.add( A090.substring( 0, Math.min( A090.length(), 10 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "siteId" ); // AZBEANG1.1230
    	if ( A099 == null ) A099=""; // AZBEANG1.1260
    	colValues.add( A099.substring( 0, Math.min( A099.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "revisedBy" ); // AZBEANG1.1230
    	if ( A101 == null ) A101=""; // AZBEANG1.1260
    	colValues.add( A101.substring( 0, Math.min( A101.length(), 6 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "customerId" ); // AZBEANG1.1230
    	if ( C000 == null ) C000=""; // AZBEANG1.1260
    	colValues.add( C000.substring( 0, Math.min( C000.length(), 8 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "customerBilltoId" ); // AZBEANG1.1230
    	if ( C001 == null ) C001=""; // AZBEANG1.1260
    	colValues.add( C001.substring( 0, Math.min( C001.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "customerSince" ); // AZBEANG1.1230
    	colValues.add( N000 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "firstOrderDate" ); // AZBEANG1.1230
    	colValues.add( N001 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "firstPaymentDate" ); // AZBEANG1.1230
    	colValues.add( N002 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "firstContactDate" ); // AZBEANG1.1230
    	colValues.add( N003 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "firstStatementDate" ); // AZBEANG1.1230
    	colValues.add( N004 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "historyStartDate" ); // AZBEANG1.1230
    	colValues.add( N005 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "lastOrderDate" ); // AZBEANG1.1230
    	colValues.add( N006 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "lastPaymentDate" ); // AZBEANG1.1230
    	colValues.add( N007 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "lastContactDate" ); // AZBEANG1.1230
    	colValues.add( N008 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "lastStatementDate" ); // AZBEANG1.1230
    	colValues.add( N009 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "firstInvoiceDate" ); // AZBEANG1.1230
    	colValues.add( N010 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "lastInvoiceDate" ); // AZBEANG1.1230
    	colValues.add( N011 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "arTicklerDate" ); // AZBEANG1.1230
    	colValues.add( N012 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "agingDate" ); // AZBEANG1.1230
    	colValues.add( N013 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "paymentPromiseDate" ); // AZBEANG1.1230
    	colValues.add( N014 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isTaxable" ); // AZBEANG1.1230
    	colValues.add( N015 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isFinanceCharge" ); // AZBEANG1.1230
    	colValues.add( N016 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isBillable" ); // AZBEANG1.1230
    	colValues.add( N017 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "paymentPromiseAmount" ); // AZBEANG1.1230
    	colValues.add( N018 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "financeChargeDaysLimit" ); // AZBEANG1.1230
    	colValues.add( N019 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "currentDue" ); // AZBEANG1.1230
    	colValues.add( N020 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "balance3160Days" ); // AZBEANG1.1230
    	colValues.add( N021 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "balance6190Days" ); // AZBEANG1.1230
    	colValues.add( N022 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "balance91120Days" ); // AZBEANG1.1230
    	colValues.add( N023 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "balance121150Days" ); // AZBEANG1.1230
    	colValues.add( N024 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "balance151180Days" ); // AZBEANG1.1230
    	colValues.add( N025 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "balance181210Days" ); // AZBEANG1.1230
    	colValues.add( N026 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "balance211240Days" ); // AZBEANG1.1230
    	colValues.add( N027 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "balance241Days" ); // AZBEANG1.1230
    	colValues.add( N028 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "newFinanceCharge" ); // AZBEANG1.1230
    	colValues.add( N029 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "unpaidFinanceCharges" ); // AZBEANG1.1230
    	colValues.add( N030 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "onAccount" ); // AZBEANG1.1230
    	colValues.add( N031 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "ytdFinanceCharge" ); // AZBEANG1.1230
    	colValues.add( N032 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "lyFinanceCharge" ); // AZBEANG1.1230
    	colValues.add( N033 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "balanceDue" ); // AZBEANG1.1230
    	colValues.add( N034 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "creditLimit" ); // AZBEANG1.1230
    	colValues.add( N035 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "highCreditBalance" ); // AZBEANG1.1230
    	colValues.add( N036 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "oldInvoiceDaysAllow" ); // AZBEANG1.1230
    	colValues.add( N037 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "backlogDollars" ); // AZBEANG1.1230
    	colValues.add( N038 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "daysSinceLastWo" ); // AZBEANG1.1230
    	colValues.add( N039 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isDisplayBilltoNotes" ); // AZBEANG1.1230
    	colValues.add( N040 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isDoubleCover" ); // AZBEANG1.1230
    	colValues.add( N041 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isReworkOk" ); // AZBEANG1.1230
    	colValues.add( N042 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isCertify" ); // AZBEANG1.1230
    	colValues.add( N043 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "amountOfLastOrder" ); // AZBEANG1.1230
    	colValues.add( N044 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "amountOfLastInvoice" ); // AZBEANG1.1230
    	colValues.add( N045 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "amountOfLastPayment" ); // AZBEANG1.1230
    	colValues.add( N046 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "amountOfLastStatement" ); // AZBEANG1.1230
    	colValues.add( N047 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "amountOfLastContact" ); // AZBEANG1.1230
    	colValues.add( N048 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "turnaroundDays" ); // AZBEANG1.1230
    	colValues.add( N049 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "over90Days" ); // AZBEANG1.1230
    	colValues.add( N050 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "percentOver90" ); // AZBEANG1.1230
    	colValues.add( N051 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "over120Days" ); // AZBEANG1.1230
    	colValues.add( N052 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "over120Percent" ); // AZBEANG1.1230
    	colValues.add( N053 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "quotesGoodForDays" ); // AZBEANG1.1230
    	colValues.add( N054 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "retentionYears" ); // AZBEANG1.1230
    	colValues.add( N055 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "quantityThreshold" ); // AZBEANG1.1230
    	colValues.add( N056 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isPrintPriceOnPS" ); // AZBEANG1.1230
    	colValues.add( N057 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isPrintInvoiceDetail" ); // AZBEANG1.1230
    	colValues.add( N058 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "freeExpedites" ); // AZBEANG1.1230
    	colValues.add( N059 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "salesToday" ); // AZBEANG1.1230
    	colValues.add( N060 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "salesPtd" ); // AZBEANG1.1230
    	colValues.add( N061 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "salesQtd" ); // AZBEANG1.1230
    	colValues.add( N062 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "salesYtd" ); // AZBEANG1.1230
    	colValues.add( N063 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "salesLy" ); // AZBEANG1.1230
    	colValues.add( N064 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "expeditesUsed" ); // AZBEANG1.1230
    	colValues.add( N065 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isBillForRework" ); // AZBEANG1.1230
    	colValues.add( N066 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "prospect" ); // AZBEANG1.1230
    	colValues.add( N067 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "customer" ); // AZBEANG1.1230
    	colValues.add( N068 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "formerCustomer" ); // AZBEANG1.1230
    	colValues.add( N069 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isContractReview" ); // AZBEANG1.1230
    	colValues.add( N070 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isPriceReview" ); // AZBEANG1.1230
    	colValues.add( N071 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isInspectionSheet" ); // AZBEANG1.1230
    	colValues.add( N072 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isFinalInspection" ); // AZBEANG1.1230
    	colValues.add( N073 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isReceivingInspection" ); // AZBEANG1.1230
    	colValues.add( N074 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isDetailJobCard" ); // AZBEANG1.1230
    	colValues.add( N075 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isPrintResultsForm" ); // AZBEANG1.1230
    	colValues.add( N076 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isActive" ); // AZBEANG1.1230
    	colValues.add( N077 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isInActive" ); // AZBEANG1.1230
    	colValues.add( N078 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isVoid" ); // AZBEANG1.1230
    	colValues.add( N079 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isReview" ); // AZBEANG1.1230
    	colValues.add( N080 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSchedule" ); // AZBEANG1.1230
    	colValues.add( N081 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isNadcap" ); // AZBEANG1.1230
    	colValues.add( N082 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isHandleWithCare" ); // AZBEANG1.1230
    	colValues.add( N083 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isNoFod" ); // AZBEANG1.1230
    	colValues.add( N084 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "paymentsToday" ); // AZBEANG1.1230
    	colValues.add( N085 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "paymentsPeriodToDate" ); // AZBEANG1.1230
    	colValues.add( N086 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "paymentsQuarterToDate" ); // AZBEANG1.1230
    	colValues.add( N087 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "paymentsYearToDate" ); // AZBEANG1.1230
    	colValues.add( N088 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "paymentsLastYear" ); // AZBEANG1.1230
    	colValues.add( N089 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "wasteTreatmentPercent" ); // AZBEANG1.1230
    	colValues.add( N090 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isCreditApplicationSigned" ); // AZBEANG1.1230
    	colValues.add( N091 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "priceChangedDate" ); // AZBEANG1.1230
    	colValues.add( N093 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Timestamp" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSendPartialCerts" ); // AZBEANG1.1230
    	colValues.add( N094 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "certificationCopies" ); // AZBEANG1.1230
    	colValues.add( N095 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isOutsideVendorApprovalRequired" ); // AZBEANG1.1230
    	colValues.add( N096 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isWorkOrdersForPoPricedSeparately" ); // AZBEANG1.1230
    	colValues.add( N097 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSendPriceConfirmation" ); // AZBEANG1.1230
    	colValues.add( N098 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "creditsToday" ); // AZBEANG1.1230
    	colValues.add( N099 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "creditsPeriodToDate" ); // AZBEANG1.1230
    	colValues.add( N100 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "creditsQuarterToDate" ); // AZBEANG1.1230
    	colValues.add( N101 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "creditsYearToDate" ); // AZBEANG1.1230
    	colValues.add( N102 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "creditsLastYear" ); // AZBEANG1.1230
    	colValues.add( N103 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isCreateOrderForEachOpItem" ); // AZBEANG1.1230
    	colValues.add( N104 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "customerInvoiceMinimum" ); // AZBEANG1.1230
    	colValues.add( N105 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isIgnoreMinimumsByDefault" ); // AZBEANG1.1230
    	colValues.add( N106 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isItemizedQuote" ); // AZBEANG1.1230
    	colValues.add( N107 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isOneInvoiceForAWorkOrder" ); // AZBEANG1.1230
    	colValues.add( N108 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isOneInvoiceForAPurchaseOrder" ); // AZBEANG1.1230
    	colValues.add( N109 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "quoteFollowUpDays" ); // AZBEANG1.1230
    	colValues.add( N110 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isControlIdApplies" ); // AZBEANG1.1230
    	colValues.add( N111 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isPrintBarcodeOnInvoice" ); // AZBEANG1.1230
    	colValues.add( N112 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isControlledUnclassifiedInformation" ); // AZBEANG1.1230
    	colValues.add( N113 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isQuoteShowsNonSurchargeSubtotal" ); // AZBEANG1.1230
    	colValues.add( N114 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isLotControl" ); // AZBEANG1.1230
    	colValues.add( N115 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSkipQualityReview" ); // AZBEANG1.1230
    	colValues.add( N116 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSkipContractReview" ); // AZBEANG1.1230
    	colValues.add( N117 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isGroupedInvoice" ); // AZBEANG1.1230
    	colValues.add( N118 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isDoNotEtch" ); // AZBEANG1.1230
    	colValues.add( N119 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isBatchInvoice" ); // AZBEANG1.1230
    	colValues.add( N120 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isCertificationSignOff" ); // AZBEANG1.1230
    	colValues.add( N121 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isRequireThickness" ); // AZBEANG1.1230
    	colValues.add( N122 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "ignorePartsQuotedForDays" ); // AZBEANG1.1230
    	colValues.add( N123 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isHideWasteTreatment" ); // AZBEANG1.1230
    	colValues.add( N124 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isDisplayMrb" ); // AZBEANG1.1230
    	colValues.add( N125 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSurchargeSet" ); // AZBEANG1.1230
    	colValues.add( N126 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isNoPriceOk" ); // AZBEANG1.1230
    	colValues.add( N127 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAllowWoItemList" ); // AZBEANG1.1230
    	colValues.add( N128 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isQualityHold" ); // AZBEANG1.1230
    	colValues.add( N129 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isCreditHold" ); // AZBEANG1.1230
    	colValues.add( N130 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isOrderEntryHold" ); // AZBEANG1.1230
    	colValues.add( N131 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isShippingHold" ); // AZBEANG1.1230
    	colValues.add( N132 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAutoCreditHold" ); // AZBEANG1.1230
    	colValues.add( N133 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSendTerms" ); // AZBEANG1.1230
    	colValues.add( N134 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isPoRequired" ); // AZBEANG1.1230
    	colValues.add( N135 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isInvoice" ); // AZBEANG1.1230
    	colValues.add( N136 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isStatements" ); // AZBEANG1.1230
    	colValues.add( N137 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isIncreasePrices" ); // AZBEANG1.1230
    	colValues.add( N138 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isChargeForCerts" ); // AZBEANG1.1230
    	colValues.add( N139 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "minimumBilling" ); // AZBEANG1.1230
    	colValues.add( N140 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSalesCommission" ); // AZBEANG1.1230
    	colValues.add( N141 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSalesTerritorySplit" ); // AZBEANG1.1230
    	colValues.add( N142 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isCountAtReceiving" ); // AZBEANG1.1230
    	colValues.add( N143 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isCountAtShipping" ); // AZBEANG1.1230
    	colValues.add( N144 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "htSampleSize" ); // AZBEANG1.1230
    	colValues.add( N145 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "zincSampleSize" ); // AZBEANG1.1230
    	colValues.add( N146 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSendSamples" ); // AZBEANG1.1230
    	colValues.add( N147 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSendMounts" ); // AZBEANG1.1230
    	colValues.add( N148 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isDefaultDefectsAtOe" ); // AZBEANG1.1230
    	colValues.add( N149 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "surchargeEffectiveDate" ); // AZBEANG1.1230
    	colValues.add( N150 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "creditHoldDate" ); // AZBEANG1.1230
    	colValues.add( N151 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "priceIncreaseEffectiveDate" ); // AZBEANG1.1230
    	colValues.add( N152 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isExecutePriceIncrease" ); // AZBEANG1.1230
    	colValues.add( N153 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isChangeTechniquePrices" ); // AZBEANG1.1230
    	colValues.add( N154 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isReturnScrapToCustomer" ); // AZBEANG1.1230
    	colValues.add( N155 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isReturnScrapToManufacturer" ); // AZBEANG1.1230
    	colValues.add( N156 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isDisposeOfScrap" ); // AZBEANG1.1230
    	colValues.add( N157 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isIncreaseForProductCode" ); // AZBEANG1.1230
    	colValues.add( N158 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isRollBackThePrices" ); // AZBEANG1.1230
    	colValues.add( N159 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "statementDays" ); // AZBEANG1.1230
    	colValues.add( N160 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "holdDays" ); // AZBEANG1.1230
    	colValues.add( N161 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "unitPriceChangeValue" ); // AZBEANG1.1230
    	colValues.add( N162 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "minimumPriceChangeValue" ); // AZBEANG1.1230
    	colValues.add( N163 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "poMinimumPriceChangeValue" ); // AZBEANG1.1230
    	colValues.add( N164 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isPackCharge" ); // AZBEANG1.1230
    	colValues.add( N165 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isUnpackCharge" ); // AZBEANG1.1230
    	colValues.add( N166 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAutoSendAsnEmail" ); // AZBEANG1.1230
    	colValues.add( N167 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isIncludeAsnAttachment" ); // AZBEANG1.1230
    	colValues.add( N168 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "boxesPerPallet" ); // AZBEANG1.1230
    	colValues.add( N170 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "quantityPerBox" ); // AZBEANG1.1230
    	colValues.add( N171 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "lbsPerPallet" ); // AZBEANG1.1230
    	colValues.add( N172 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "priceVarianceAllowance" ); // AZBEANG1.1230
    	colValues.add( N173 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "unpostedAppliedCredits" ); // AZBEANG1.1230
    	colValues.add( N174 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isFuelSurcharge" ); // AZBEANG1.1230
    	colValues.add( N175 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isEnergyCharge" ); // AZBEANG1.1230
    	colValues.add( N176 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isWasteTreatment" ); // AZBEANG1.1230
    	colValues.add( N177 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isMetalSurcharge" ); // AZBEANG1.1230
    	colValues.add( N178 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isBoxCharge" ); // AZBEANG1.1230
    	colValues.add( N179 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isPackageCharge" ); // AZBEANG1.1230
    	colValues.add( N180 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "minimumLot1" ); // AZBEANG1.1230
    	colValues.add( N181 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "minimumLot2" ); // AZBEANG1.1230
    	colValues.add( N182 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "minimumLot3" ); // AZBEANG1.1230
    	colValues.add( N183 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isChangeUnitPricePercent" ); // AZBEANG1.1230
    	colValues.add( N184 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isChangeUnitPriceAdjust" ); // AZBEANG1.1230
    	colValues.add( N185 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isChangeMinimumPercent" ); // AZBEANG1.1230
    	colValues.add( N186 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isChangeMinimumAdjust" ); // AZBEANG1.1230
    	colValues.add( N187 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isChangePoMinimumPercent" ); // AZBEANG1.1230
    	colValues.add( N188 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isChangePoMinimumAdjust" ); // AZBEANG1.1230
    	colValues.add( N189 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isOneInvoicePerEmail" ); // AZBEANG1.1230
    	colValues.add( N190 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isBillPartialShipments" ); // AZBEANG1.1230
    	colValues.add( N191 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isBillMultipleCerts" ); // AZBEANG1.1230
    	colValues.add( N192 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isShowExpediteOnInvoice" ); // AZBEANG1.1230
    	colValues.add( N193 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isIgnoreDuplicatePos" ); // AZBEANG1.1230
    	colValues.add( N194 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isEmailCertifications" ); // AZBEANG1.1230
    	colValues.add( N195 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isChangeUnitPriceSet" ); // AZBEANG1.1230
    	colValues.add( N196 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isChangeMinimumSet" ); // AZBEANG1.1230
    	colValues.add( N197 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isChangePoMinimumSet" ); // AZBEANG1.1230
    	colValues.add( N198 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isBluePrintsRequired" ); // AZBEANG1.1230
    	colValues.add( N215 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "qtyDiscrepancyAllowance" ); // AZBEANG1.1230
    	colValues.add( N216 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isInvoiceSubtotals" ); // AZBEANG1.1230
    	colValues.add( N217 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isEmailInvoices" ); // AZBEANG1.1230
    	colValues.add( N218 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isRollSurchargesForward" ); // AZBEANG1.1230
    	colValues.add( N219 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isPrintInvoices" ); // AZBEANG1.1230
    	colValues.add( N220 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "invoicePercentAllow" ); // AZBEANG1.1230
    	colValues.add( N222 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isOePriceCheck" ); // AZBEANG1.1230
    	colValues.add( N223 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "totalPartPlans" ); // AZBEANG1.1230
    	colValues.add( N225 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "activePartPlans" ); // AZBEANG1.1230
    	colValues.add( N226 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "plansNeverRun" ); // AZBEANG1.1230
    	colValues.add( N227 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "oldPartPlans" ); // AZBEANG1.1230
    	colValues.add( N228 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "fuelCharge" ); // AZBEANG1.1230
    	colValues.add( N230 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "boxCharge" ); // AZBEANG1.1230
    	colValues.add( N231 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "certCharge" ); // AZBEANG1.1230
    	colValues.add( N232 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "deliveryChargeAmount" ); // AZBEANG1.1230
    	colValues.add( N233 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isDeliveryCharge" ); // AZBEANG1.1230
    	colValues.add( N234 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "openInvoiceDays" ); // AZBEANG1.1230
    	colValues.add( N237 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "openInvoices" ); // AZBEANG1.1230
    	colValues.add( N238 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "openInvoicesAverageAge" ); // AZBEANG1.1230
    	colValues.add( N239 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "averagePayDays" ); // AZBEANG1.1230
    	colValues.add( N240 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "invoicesYtdPlusLastyear" ); // AZBEANG1.1230
    	colValues.add( N241 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "averageInvoiceAmount" ); // AZBEANG1.1230
    	colValues.add( N242 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "highestInvoiceAmount" ); // AZBEANG1.1230
    	colValues.add( N243 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "highestOpenBalance" ); // AZBEANG1.1230
    	colValues.add( N244 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "highestOpenInvoice" ); // AZBEANG1.1230
    	colValues.add( N245 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isHidden" ); // AZBEANG1.1230
    	colValues.add( N247 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSelectTick" ); // AZBEANG1.1230
    	colValues.add( N248 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSelectFlag" ); // AZBEANG1.1230
    	colValues.add( N249 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "revisedTime" ); // AZBEANG1.1230
    	colValues.add( N250 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "revisedDate" ); // AZBEANG1.1230
    	colValues.add( N251 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	keyNames.add( "customerId" ); // AZBEANG1.1370
    	keyValues.add( C000 ); // AZBEANG1.1385
    	// -- // AZBEANG1.1400
    	keyNames.add( "customerBilltoId" ); // AZBEANG1.1370
    	keyValues.add( C001 ); // AZBEANG1.1385
    	// -- // AZBEANG1.1400
    	return Global.sqlSyntax.doBeanWrite( "aparCustomerBillto", colNames, colValues, sqlTypes, keyNames, keyValues ); // AZBEANG1.1435
    } // AZBEANG1.1450
    //AZBEAN05 Delete Data//BEAN05.1035
    public boolean deleteData(String r_key0,String r_key1){//BEAN05.1075
    padData();//BEAN05.1160
    beanAll tmpDeleteBean=new beanAll("AR","2011");//BEAN05.1175
    return tmpDeleteBean.deleteData(new varArray<String>( r_key0,r_key1 ));//BEAN05.1215
    }//BEAN05.1230
    public String getAttachmentsPath(){//BEAN05.1260
    beanAll tmpBean=new beanAll("AR","2011");//BEAN05.1275
    tmpBean.readData(new varArray<String>( C000,C001 ));//BEAN05.1302
    return tmpBean.getAttachmentPath();//BEAN05.1340
    }//BEAN05.1355
    /** filepaths to pictures of this type */ // AZBEAN05.1370
    public java.util.List<String> getAllAttachmentPaths() { // AZBEAN05.1385
    	beanAll findsFolders = new beanAll( "AR", "2011" ); // AZBEAN05.1405
    	findsFolders.readData( new varArray<String>( C000, C001 ) ); // AZBEAN05.1450
    	return findsFolders.getAttachmentPaths(); // AZBEAN05.1465
    } // AZBEAN05.1480
    // AZBEANH1 Pad Data // AZBEANH1.135
    public void padData() { // AZBEANH1.150
    	numResults = 0; activeData = false; // AZBEANH1.165
    	A001 = ""; SA001 = A001; // customerBilltoDesc // AZBEANH1.2040
    	A002 = ""; SA002 = A002; // nickname // AZBEANH1.2040
    	A003 = ""; SA003 = A003; // addressLine1 // AZBEANH1.2040
    	A004 = ""; SA004 = A004; // addressLine2 // AZBEANH1.2040
    	A005 = ""; SA005 = A005; // addressLine3 // AZBEANH1.2040
    	A006 = ""; SA006 = A006; // alphaKey // AZBEANH1.2040
    	A007 = ""; SA007 = A007; // city // AZBEANH1.2040
    	A008 = "USA"; SA008 = A008; // countryId // AZBEANH1.2040
    	A009 = ""; SA009 = A009; // countryStateId // AZBEANH1.2040
    	A010 = ""; SA010 = A010; // cityStateAndZip // AZBEANH1.2040
    	A011 = ""; SA011 = A011; // postalCode // AZBEANH1.2040
    	A012 = ""; SA012 = A012; // imageId // AZBEANH1.2040
    	A013 = "EST"; SA013 = A013; // timeZone // AZBEANH1.2040
    	A014 = ""; SA014 = A014; // companyPhone1 // AZBEANH1.2040
    	A015 = ""; SA015 = A015; // companyPhone2 // AZBEANH1.2040
    	A016 = ""; SA016 = A016; // companyFax // AZBEANH1.2040
    	A017 = ""; SA017 = A017; // companyPhone3 // AZBEANH1.2040
    	A018 = "USD"; SA018 = A018; // currencyId // AZBEANH1.2040
    	A019 = ""; SA019 = A019; // webAddress // AZBEANH1.2040
    	A020 = ""; SA020 = A020; // attention // AZBEANH1.2040
    	A021 = ""; SA021 = A021; // contact // AZBEANH1.2040
    	A022 = ""; SA022 = A022; // attentionName // AZBEANH1.2040
    	A023 = ""; SA023 = A023; // contactName // AZBEANH1.2040
    	A024 = ""; SA024 = A024; // attentionEmail // AZBEANH1.2040
    	A025 = ""; SA025 = A025; // contactEmail // AZBEANH1.2040
    	A026 = ""; SA026 = A026; // contactPhone // AZBEANH1.2040
    	A027 = ""; SA027 = A027; // certificationEmail // AZBEANH1.2040
    	A028 = ""; SA028 = A028; // invoiceEmail // AZBEANH1.2040
    	A029 = ""; SA029 = A029; // statementEmail // AZBEANH1.2040
    	A030 = ""; SA030 = ""; // commentBox // AZBEANH1.2235
    	A031 = ""; SA031 = A031; // packagingTypeId // AZBEANH1.2040
    	A032 = "EACH"; SA032 = A032; // unitOfPrice // AZBEANH1.2040
    	A033 = ""; SA033 = A033; // productionSortOrder // AZBEANH1.2040
    	A034 = ""; SA034 = A034; // paymentsAppliedBy // AZBEANH1.2040
    	A035 = ""; SA035 = A035; // manager // AZBEANH1.2040
    	A036 = ""; SA036 = A036; // ouraccount // AZBEANH1.2040
    	A037 = ""; SA037 = A037; // priority // AZBEANH1.2040
    	A038 = ""; SA038 = A038; // lastInvoice // AZBEANH1.2040
    	A039 = ""; SA039 = A039; // lastWorkOrder // AZBEANH1.2040
    	A040 = ""; SA040 = A040; // lastPaymentCheck // AZBEANH1.2040
    	A041 = ""; SA041 = A041; // upsAccount // AZBEANH1.2040
    	A042 = ""; SA042 = A042; // fedExAccount // AZBEANH1.2040
    	A043 = ""; SA043 = A043; // customerShipToId // AZBEANH1.2040
    	A044 = ""; SA044 = A044; // defaultLocation // AZBEANH1.2040
    	A045 = "COD"; SA045 = A045; // arTermsId // AZBEANH1.2040
    	A046 = "MASTER"; SA046 = A046; // creditLimitId // AZBEANH1.2040
    	A047 = "MASTER"; SA047 = A047; // financeChargeId // AZBEANH1.2040
    	A048 = ""; SA048 = A048; // packageTypeId // AZBEANH1.2040
    	A049 = ""; SA049 = A049; // salesGroup // AZBEANH1.2040
    	A050 = ""; SA050 = A050; // shipZoneId // AZBEANH1.2040
    	A051 = ""; SA051 = A051; // shipMethodId // AZBEANH1.2040
    	A052 = ""; SA052 = A052; // qbCompanyName // AZBEANH1.2040
    	A053 = ""; SA053 = A053; // quickbooksCustomerName // AZBEANH1.2040
    	A054 = "MASTER"; SA054 = A054; // customerGroupId // AZBEANH1.2040
    	A055 = "MASTER"; SA055 = A055; // customerLevelId // AZBEANH1.2040
    	A056 = ""; SA056 = A056; // customerClassId // AZBEANH1.2040
    	A057 = ""; SA057 = A057; // quickbooksCustomerClass // AZBEANH1.2040
    	A058 = ""; SA058 = A058; // blanketPo // AZBEANH1.2040
    	A059 = ""; SA059 = A059; // federalTaxId // AZBEANH1.2040
    	A060 = "MASTER"; SA060 = A060; // priceListId // AZBEANH1.2040
    	A061 = "MASTER"; SA061 = A061; // salesTerritoryId // AZBEANH1.2040
    	A062 = ""; SA062 = A062; // salesTax // AZBEANH1.2040
    	A063 = ""; SA063 = A063; // taxExemptId // AZBEANH1.2040
    	A064 = ""; SA064 = A064; // certificationChargeCode // AZBEANH1.2040
    	A065 = ""; SA065 = A065; // packChargeCode // AZBEANH1.2040
    	A066 = ""; SA066 = A066; // unpackChargeCode // AZBEANH1.2040
    	A067 = ""; SA067 = A067; // wastetreatmentChargeCode // AZBEANH1.2040
    	A068 = ""; SA068 = A068; // energychargecode // AZBEANH1.2040
    	A069 = ""; SA069 = A069; // chargeCode1 // AZBEANH1.2040
    	A070 = ""; SA070 = A070; // chargeCode2 // AZBEANH1.2040
    	A071 = ""; SA071 = A071; // productCodeId // AZBEANH1.2040
    	A072 = ""; SA072 = A072; // nadcapcertCode // AZBEANH1.2040
    	A073 = ""; SA073 = A073; // taxResalesNumber // AZBEANH1.2040
    	A074 = ""; SA074 = A074; // salutationId // AZBEANH1.2040
    	A075 = ""; SA075 = A075; // firstName // AZBEANH1.2040
    	A076 = ""; SA076 = A076; // middleInitial // AZBEANH1.2040
    	A077 = ""; SA077 = A077; // lastName // AZBEANH1.2040
    	A079 = ""; SA079 = ""; // billtoBillingNotes // AZBEANH1.2235
    	A080 = ""; SA080 = A080; // priceChangedBy // AZBEANH1.2040
    	A081 = ""; SA081 = A081; // qbSalutation // AZBEANH1.2040
    	A082 = ""; SA082 = A082; // qbFirstName // AZBEANH1.2040
    	A083 = ""; SA083 = A083; // qbMiddleName // AZBEANH1.2040
    	A084 = ""; SA084 = A084; // qbLastName // AZBEANH1.2040
    	A085 = ""; SA085 = A085; // qbCellPhone // AZBEANH1.2040
    	A086 = ""; SA086 = A086; // qbEmail // AZBEANH1.2040
    	A087 = ""; SA087 = A087; // qbClass // AZBEANH1.2040
    	A088 = ""; SA088 = A088; // qbCustomerTitle // AZBEANH1.2040
    	A090 = ""; SA090 = A090; // creditStatus // AZBEANH1.2040
    	A099 = "MASTER"; SA099 = A099; // siteId // AZBEANH1.2040
    	A101 = ""; SA101 = A101; // revisedBy // AZBEANH1.2040
    	C000 = ""; SC000 = C000; // customerId // AZBEANH1.2040
    	C001 = ""; SC001 = C001; // customerBilltoId // AZBEANH1.2040
    	N000 = null; SN000 = null; // customerSince // AZBEANH1.4030
    	N001 = null; SN001 = null; // firstOrderDate // AZBEANH1.4030
    	N002 = null; SN002 = null; // firstPaymentDate // AZBEANH1.4030
    	N003 = null; SN003 = null; // firstContactDate // AZBEANH1.4030
    	N004 = null; SN004 = null; // firstStatementDate // AZBEANH1.4030
    	N005 = null; SN005 = null; // historyStartDate // AZBEANH1.4030
    	N006 = null; SN006 = null; // lastOrderDate // AZBEANH1.4030
    	N007 = null; SN007 = null; // lastPaymentDate // AZBEANH1.4030
    	N008 = null; SN008 = null; // lastContactDate // AZBEANH1.4030
    	N009 = null; SN009 = null; // lastStatementDate // AZBEANH1.4030
    	N010 = null; SN010 = null; // firstInvoiceDate // AZBEANH1.4030
    	N011 = null; SN011 = null; // lastInvoiceDate // AZBEANH1.4030
    	N012 = null; SN012 = null; // arTicklerDate // AZBEANH1.4030
    	N013 = null; SN013 = null; // agingDate // AZBEANH1.4030
    	N014 = null; SN014 = null; // paymentPromiseDate // AZBEANH1.4030
    	N015 = false; SN015 = false; // isTaxable // AZBEANH1.5025
    	N016 = false; SN016 = false; // isFinanceCharge // AZBEANH1.5025
    	N017 = true; SN017 = true; // isBillable // AZBEANH1.5025
    	N018 = 0D; SN018 = 0D; // paymentPromiseAmount // AZBEANH1.3030
    	N019 = 0; SN019 = 0; // financeChargeDaysLimit // AZBEANH1.3030
    	N020 = 0D; SN020 = 0D; // currentDue // AZBEANH1.3030
    	N021 = 0D; SN021 = 0D; // balance3160Days // AZBEANH1.3030
    	N022 = 0D; SN022 = 0D; // balance6190Days // AZBEANH1.3030
    	N023 = 0D; SN023 = 0D; // balance91120Days // AZBEANH1.3030
    	N024 = 0D; SN024 = 0D; // balance121150Days // AZBEANH1.3030
    	N025 = 0D; SN025 = 0D; // balance151180Days // AZBEANH1.3030
    	N026 = 0D; SN026 = 0D; // balance181210Days // AZBEANH1.3030
    	N027 = 0D; SN027 = 0D; // balance211240Days // AZBEANH1.3030
    	N028 = 0D; SN028 = 0D; // balance241Days // AZBEANH1.3030
    	N029 = 0D; SN029 = 0D; // newFinanceCharge // AZBEANH1.3030
    	N030 = 0D; SN030 = 0D; // unpaidFinanceCharges // AZBEANH1.3030
    	N031 = 0D; SN031 = 0D; // onAccount // AZBEANH1.3030
    	N032 = 0D; SN032 = 0D; // ytdFinanceCharge // AZBEANH1.3030
    	N033 = 0D; SN033 = 0D; // lyFinanceCharge // AZBEANH1.3030
    	N034 = 0D; SN034 = 0D; // balanceDue // AZBEANH1.3030
    	N035 = 0D; SN035 = 0D; // creditLimit // AZBEANH1.3030
    	N036 = 0D; SN036 = 0D; // highCreditBalance // AZBEANH1.3030
    	N037 = 0; SN037 = 0; // oldInvoiceDaysAllow // AZBEANH1.3030
    	N038 = 0D; SN038 = 0D; // backlogDollars // AZBEANH1.3030
    	N039 = 0; SN039 = 0; // daysSinceLastWo // AZBEANH1.3030
    	N040 = false; SN040 = false; // isDisplayBilltoNotes // AZBEANH1.5025
    	N041 = false; SN041 = false; // isDoubleCover // AZBEANH1.5025
    	N042 = true; SN042 = true; // isReworkOk // AZBEANH1.5025
    	N043 = true; SN043 = true; // isCertify // AZBEANH1.5025
    	N044 = 0D; SN044 = 0D; // amountOfLastOrder // AZBEANH1.3030
    	N045 = 0D; SN045 = 0D; // amountOfLastInvoice // AZBEANH1.3030
    	N046 = 0D; SN046 = 0D; // amountOfLastPayment // AZBEANH1.3030
    	N047 = 0D; SN047 = 0D; // amountOfLastStatement // AZBEANH1.3030
    	N048 = 0D; SN048 = 0D; // amountOfLastContact // AZBEANH1.3030
    	N049 = 0; SN049 = 0; // turnaroundDays // AZBEANH1.3030
    	N050 = 0D; SN050 = 0D; // over90Days // AZBEANH1.3030
    	N051 = 0D; SN051 = 0D; // percentOver90 // AZBEANH1.3030
    	N052 = 0D; SN052 = 0D; // over120Days // AZBEANH1.3030
    	N053 = 0D; SN053 = 0D; // over120Percent // AZBEANH1.3030
    	N054 = 365; SN054 = 365; // quotesGoodForDays // AZBEANH1.3030
    	N055 = 0; SN055 = 0; // retentionYears // AZBEANH1.3030
    	N056 = 0; SN056 = 0; // quantityThreshold // AZBEANH1.3030
    	N057 = false; SN057 = false; // isPrintPriceOnPS // AZBEANH1.5025
    	N058 = false; SN058 = false; // isPrintInvoiceDetail // AZBEANH1.5025
    	N059 = 0; SN059 = 0; // freeExpedites // AZBEANH1.3030
    	N060 = 0D; SN060 = 0D; // salesToday // AZBEANH1.3030
    	N061 = 0D; SN061 = 0D; // salesPtd // AZBEANH1.3030
    	N062 = 0D; SN062 = 0D; // salesQtd // AZBEANH1.3030
    	N063 = 0D; SN063 = 0D; // salesYtd // AZBEANH1.3030
    	N064 = 0D; SN064 = 0D; // salesLy // AZBEANH1.3030
    	N065 = 0; SN065 = 0; // expeditesUsed // AZBEANH1.3030
    	N066 = false; SN066 = false; // isBillForRework // AZBEANH1.5025
    	N067 = false; SN067 = false; // prospect // AZBEANH1.6030
    	N068 = true; SN068 = true; // customer // AZBEANH1.6030
    	N069 = false; SN069 = false; // formerCustomer // AZBEANH1.6030
    	N070 = true; SN070 = true; // isContractReview // AZBEANH1.5025
    	N071 = false; SN071 = false; // isPriceReview // AZBEANH1.5025
    	N072 = false; SN072 = false; // isInspectionSheet // AZBEANH1.5025
    	N073 = true; SN073 = true; // isFinalInspection // AZBEANH1.5025
    	N074 = false; SN074 = false; // isReceivingInspection // AZBEANH1.5025
    	N075 = false; SN075 = false; // isDetailJobCard // AZBEANH1.5025
    	N076 = false; SN076 = false; // isPrintResultsForm // AZBEANH1.5025
    	N077 = true; SN077 = true; // isActive // AZBEANH1.6030
    	N078 = false; SN078 = false; // isInActive // AZBEANH1.6030
    	N079 = false; SN079 = false; // isVoid // AZBEANH1.6030
    	N080 = true; SN080 = true; // isReview // AZBEANH1.5025
    	N081 = false; SN081 = false; // isSchedule // AZBEANH1.5025
    	N082 = true; SN082 = true; // isNadcap // AZBEANH1.5025
    	N083 = false; SN083 = false; // isHandleWithCare // AZBEANH1.5025
    	N084 = false; SN084 = false; // isNoFod // AZBEANH1.5025
    	N085 = 0D; SN085 = 0D; // paymentsToday // AZBEANH1.3030
    	N086 = 0D; SN086 = 0D; // paymentsPeriodToDate // AZBEANH1.3030
    	N087 = 0D; SN087 = 0D; // paymentsQuarterToDate // AZBEANH1.3030
    	N088 = 0D; SN088 = 0D; // paymentsYearToDate // AZBEANH1.3030
    	N089 = 0D; SN089 = 0D; // paymentsLastYear // AZBEANH1.3030
    	N090 = 0D; SN090 = 0D; // wasteTreatmentPercent // AZBEANH1.3030
    	N091 = false; SN091 = false; // isCreditApplicationSigned // AZBEANH1.5025
    	N093 = null; SN093 = null; // priceChangedDate // AZBEANH1.4030
    	N094 = false; SN094 = false; // isSendPartialCerts // AZBEANH1.5025
    	N095 = 0; SN095 = 0; // certificationCopies // AZBEANH1.3030
    	N096 = false; SN096 = false; // isOutsideVendorApprovalRequired // AZBEANH1.5025
    	N097 = false; SN097 = false; // isWorkOrdersForPoPricedSeparately // AZBEANH1.5025
    	N098 = false; SN098 = false; // isSendPriceConfirmation // AZBEANH1.5025
    	N099 = 0D; SN099 = 0D; // creditsToday // AZBEANH1.3030
    	N100 = 0D; SN100 = 0D; // creditsPeriodToDate // AZBEANH1.3030
    	N101 = 0D; SN101 = 0D; // creditsQuarterToDate // AZBEANH1.3030
    	N102 = 0D; SN102 = 0D; // creditsYearToDate // AZBEANH1.3030
    	N103 = 0D; SN103 = 0D; // creditsLastYear // AZBEANH1.3030
    	N104 = false; SN104 = false; // isCreateOrderForEachOpItem // AZBEANH1.5025
    	N105 = 0D; SN105 = 0D; // customerInvoiceMinimum // AZBEANH1.3030
    	N106 = false; SN106 = false; // isIgnoreMinimumsByDefault // AZBEANH1.5025
    	N107 = false; SN107 = false; // isItemizedQuote // AZBEANH1.5025
    	N108 = false; SN108 = false; // isOneInvoiceForAWorkOrder // AZBEANH1.5025
    	N109 = false; SN109 = false; // isOneInvoiceForAPurchaseOrder // AZBEANH1.5025
    	N110 = 0; SN110 = 0; // quoteFollowUpDays // AZBEANH1.3030
    	N111 = false; SN111 = false; // isControlIdApplies // AZBEANH1.5025
    	N112 = false; SN112 = false; // isPrintBarcodeOnInvoice // AZBEANH1.5025
    	N113 = false; SN113 = false; // isControlledUnclassifiedInformation // AZBEANH1.5025
    	N114 = false; SN114 = false; // isQuoteShowsNonSurchargeSubtotal // AZBEANH1.5025
    	N115 = false; SN115 = false; // isLotControl // AZBEANH1.5025
    	N116 = false; SN116 = false; // isSkipQualityReview // AZBEANH1.5025
    	N117 = false; SN117 = false; // isSkipContractReview // AZBEANH1.5025
    	N118 = false; SN118 = false; // isGroupedInvoice // AZBEANH1.5025
    	N119 = false; SN119 = false; // isDoNotEtch // AZBEANH1.5025
    	N120 = false; SN120 = false; // isBatchInvoice // AZBEANH1.5025
    	N121 = false; SN121 = false; // isCertificationSignOff // AZBEANH1.5025
    	N122 = false; SN122 = false; // isRequireThickness // AZBEANH1.5025
    	N123 = 0; SN123 = 0; // ignorePartsQuotedForDays // AZBEANH1.3030
    	N124 = false; SN124 = false; // isHideWasteTreatment // AZBEANH1.5025
    	N125 = false; SN125 = false; // isDisplayMrb // AZBEANH1.5025
    	N126 = false; SN126 = false; // isSurchargeSet // AZBEANH1.5025
    	N127 = false; SN127 = false; // isNoPriceOk // AZBEANH1.5025
    	N128 = true; SN128 = true; // isAllowWoItemList // AZBEANH1.5025
    	N129 = false; SN129 = false; // isQualityHold // AZBEANH1.5025
    	N130 = false; SN130 = false; // isCreditHold // AZBEANH1.5025
    	N131 = false; SN131 = false; // isOrderEntryHold // AZBEANH1.5025
    	N132 = false; SN132 = false; // isShippingHold // AZBEANH1.5025
    	N133 = false; SN133 = false; // isAutoCreditHold // AZBEANH1.5025
    	N134 = false; SN134 = false; // isSendTerms // AZBEANH1.5025
    	N135 = false; SN135 = false; // isPoRequired // AZBEANH1.5025
    	N136 = false; SN136 = false; // isInvoice // AZBEANH1.5025
    	N137 = false; SN137 = false; // isStatements // AZBEANH1.5025
    	N138 = false; SN138 = false; // isIncreasePrices // AZBEANH1.5025
    	N139 = false; SN139 = false; // isChargeForCerts // AZBEANH1.5025
    	N140 = 0D; SN140 = 0D; // minimumBilling // AZBEANH1.3030
    	N141 = false; SN141 = false; // isSalesCommission // AZBEANH1.5025
    	N142 = false; SN142 = false; // isSalesTerritorySplit // AZBEANH1.5025
    	N143 = false; SN143 = false; // isCountAtReceiving // AZBEANH1.5025
    	N144 = false; SN144 = false; // isCountAtShipping // AZBEANH1.5025
    	N145 = 5; SN145 = 5; // htSampleSize // AZBEANH1.3030
    	N146 = 5; SN146 = 5; // zincSampleSize // AZBEANH1.3030
    	N147 = false; SN147 = false; // isSendSamples // AZBEANH1.5025
    	N148 = false; SN148 = false; // isSendMounts // AZBEANH1.5025
    	N149 = false; SN149 = false; // isDefaultDefectsAtOe // AZBEANH1.5025
    	N150 = null; SN150 = null; // surchargeEffectiveDate // AZBEANH1.4030
    	N151 = null; SN151 = null; // creditHoldDate // AZBEANH1.4030
    	N152 = null; SN152 = null; // priceIncreaseEffectiveDate // AZBEANH1.4030
    	N153 = false; SN153 = false; // isExecutePriceIncrease // AZBEANH1.5025
    	N154 = false; SN154 = false; // isChangeTechniquePrices // AZBEANH1.5025
    	N155 = true; SN155 = true; // isReturnScrapToCustomer // AZBEANH1.6030
    	N156 = false; SN156 = false; // isReturnScrapToManufacturer // AZBEANH1.6030
    	N157 = false; SN157 = false; // isDisposeOfScrap // AZBEANH1.6030
    	N158 = false; SN158 = false; // isIncreaseForProductCode // AZBEANH1.5025
    	N159 = false; SN159 = false; // isRollBackThePrices // AZBEANH1.5025
    	N160 = 0; SN160 = 0; // statementDays // AZBEANH1.3030
    	N161 = 0; SN161 = 0; // holdDays // AZBEANH1.3030
    	N162 = 0D; SN162 = 0D; // unitPriceChangeValue // AZBEANH1.3030
    	N163 = 0D; SN163 = 0D; // minimumPriceChangeValue // AZBEANH1.3030
    	N164 = 0D; SN164 = 0D; // poMinimumPriceChangeValue // AZBEANH1.3030
    	N165 = false; SN165 = false; // isPackCharge // AZBEANH1.5025
    	N166 = false; SN166 = false; // isUnpackCharge // AZBEANH1.5025
    	N167 = false; SN167 = false; // isAutoSendAsnEmail // AZBEANH1.5025
    	N168 = false; SN168 = false; // isIncludeAsnAttachment // AZBEANH1.5025
    	N170 = 0D; SN170 = 0D; // boxesPerPallet // AZBEANH1.3030
    	N171 = 0D; SN171 = 0D; // quantityPerBox // AZBEANH1.3030
    	N172 = 0D; SN172 = 0D; // lbsPerPallet // AZBEANH1.3030
    	N173 = 0D; SN173 = 0D; // priceVarianceAllowance // AZBEANH1.3030
    	N174 = 0D; SN174 = 0D; // unpostedAppliedCredits // AZBEANH1.3030
    	N175 = false; SN175 = false; // isFuelSurcharge // AZBEANH1.5025
    	N176 = false; SN176 = false; // isEnergyCharge // AZBEANH1.5025
    	N177 = false; SN177 = false; // isWasteTreatment // AZBEANH1.5025
    	N178 = false; SN178 = false; // isMetalSurcharge // AZBEANH1.5025
    	N179 = false; SN179 = false; // isBoxCharge // AZBEANH1.5025
    	N180 = false; SN180 = false; // isPackageCharge // AZBEANH1.5025
    	N181 = 0D; SN181 = 0D; // minimumLot1 // AZBEANH1.3030
    	N182 = 0D; SN182 = 0D; // minimumLot2 // AZBEANH1.3030
    	N183 = 0D; SN183 = 0D; // minimumLot3 // AZBEANH1.3030
    	N184 = true; SN184 = true; // isChangeUnitPricePercent // AZBEANH1.6030
    	N185 = false; SN185 = false; // isChangeUnitPriceAdjust // AZBEANH1.6030
    	N186 = false; SN186 = false; // isChangeMinimumPercent // AZBEANH1.6030
    	N187 = false; SN187 = false; // isChangeMinimumAdjust // AZBEANH1.6030
    	N188 = false; SN188 = false; // isChangePoMinimumPercent // AZBEANH1.6030
    	N189 = false; SN189 = false; // isChangePoMinimumAdjust // AZBEANH1.6030
    	N190 = false; SN190 = false; // isOneInvoicePerEmail // AZBEANH1.5025
    	N191 = false; SN191 = false; // isBillPartialShipments // AZBEANH1.5025
    	N192 = false; SN192 = false; // isBillMultipleCerts // AZBEANH1.5025
    	N193 = false; SN193 = false; // isShowExpediteOnInvoice // AZBEANH1.5025
    	N194 = false; SN194 = false; // isIgnoreDuplicatePos // AZBEANH1.5025
    	N195 = false; SN195 = false; // isEmailCertifications // AZBEANH1.5025
    	N196 = false; SN196 = false; // isChangeUnitPriceSet // AZBEANH1.6030
    	N197 = true; SN197 = true; // isChangeMinimumSet // AZBEANH1.6030
    	N198 = true; SN198 = true; // isChangePoMinimumSet // AZBEANH1.6030
    	N215 = false; SN215 = false; // isBluePrintsRequired // AZBEANH1.5025
    	N216 = 0D; SN216 = 0D; // qtyDiscrepancyAllowance // AZBEANH1.3030
    	N217 = false; SN217 = false; // isInvoiceSubtotals // AZBEANH1.5025
    	N218 = false; SN218 = false; // isEmailInvoices // AZBEANH1.5025
    	N219 = false; SN219 = false; // isRollSurchargesForward // AZBEANH1.5025
    	N220 = false; SN220 = false; // isPrintInvoices // AZBEANH1.5025
    	N222 = 0D; SN222 = 0D; // invoicePercentAllow // AZBEANH1.3030
    	N223 = false; SN223 = false; // isOePriceCheck // AZBEANH1.5025
    	N225 = 0; SN225 = 0; // totalPartPlans // AZBEANH1.3030
    	N226 = 0; SN226 = 0; // activePartPlans // AZBEANH1.3030
    	N227 = 0; SN227 = 0; // plansNeverRun // AZBEANH1.3030
    	N228 = 0; SN228 = 0; // oldPartPlans // AZBEANH1.3030
    	N230 = 0D; SN230 = 0D; // fuelCharge // AZBEANH1.3030
    	N231 = 0D; SN231 = 0D; // boxCharge // AZBEANH1.3030
    	N232 = 0D; SN232 = 0D; // certCharge // AZBEANH1.3030
    	N233 = 0D; SN233 = 0D; // deliveryChargeAmount // AZBEANH1.3030
    	N234 = false; SN234 = false; // isDeliveryCharge // AZBEANH1.5025
    	N237 = 0; SN237 = 0; // openInvoiceDays // AZBEANH1.3030
    	N238 = 0; SN238 = 0; // openInvoices // AZBEANH1.3030
    	N239 = 0; SN239 = 0; // openInvoicesAverageAge // AZBEANH1.3030
    	N240 = 0; SN240 = 0; // averagePayDays // AZBEANH1.3030
    	N241 = 0; SN241 = 0; // invoicesYtdPlusLastyear // AZBEANH1.3030
    	N242 = 0D; SN242 = 0D; // averageInvoiceAmount // AZBEANH1.3030
    	N243 = 0D; SN243 = 0D; // highestInvoiceAmount // AZBEANH1.3030
    	N244 = 0D; SN244 = 0D; // highestOpenBalance // AZBEANH1.3030
    	N245 = 0D; SN245 = 0D; // highestOpenInvoice // AZBEANH1.3030
    	N247 = false; SN247 = false; // isHidden // AZBEANH1.5025
    	N248 = false; SN248 = false; // isSelectTick // AZBEANH1.5025
    	N249 = false; SN249 = false; // isSelectFlag // AZBEANH1.5025
    	N250 = 0D; SN250 = 0D; // revisedTime // AZBEANH1.3030
    	N251 = null; SN251 = null; // revisedDate // AZBEANH1.4030
    	notes = ""; } // AZBEANH1.1560
    //AZBEAN07 Phone # Format//AZBEAN07.1020
    public void formatFields(){//AZBEAN07.1050
    A014 = rise.services.FormatsStrings.formatPhoneUS(A014);//AZBEAN07.2015
    A015 = rise.services.FormatsStrings.formatPhoneUS(A015);//AZBEAN07.2015
    A016 = rise.services.FormatsStrings.formatPhoneUS(A016);//AZBEAN07.2015
    A017 = rise.services.FormatsStrings.formatPhoneUS(A017);//AZBEAN07.2015
    A026 = rise.services.FormatsStrings.formatPhoneUS(A026);//AZBEAN07.2015
    A085 = rise.services.FormatsStrings.formatPhoneUS(A085);//AZBEAN07.2015
    }//AZBEAN07.1135
    }//BEAN00.1295
