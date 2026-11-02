 /*//BEAN00.5020
 This class connects the database and the presentation and logic //BEAN00.5035
 Generated 10/20/26 by PET010//BEAN00.5050
*///BEAN00.5065
 //BEAN00.5080
package rise;//BEAN00.5095
import java.sql.*;//BEAN00.5110
import java.text.*;//BEAN00.5125
/** hrPerson *///BEAN00.1040
public class beanHR7020 extends rise.model.BrBean { // AZBEAN00.1055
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
    public static final String bdkModuleId = "HR", bdkTableId = "7020"; // AZBEAN01.1245
    public static final String fullSqlTableName = "aphrPerson"; // AZBEAN01.1260
    // AZBEAN02 Radio Button Groups // AZBEAN02.1022
    // initialize radio button groups // AZBEAN02.1050
    public javax.swing.ButtonGroup SHOWLOGINGroup = new javax.swing.ButtonGroup(); // AZBEAN02.1180
    // AZBEANA1.130
    // AZBEANA1 Index Strings // AZBEANA1.145
    public BeanIndex ACTIVE_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.personDesc" ); // AZBEANA1.1135
    public BeanIndex AZA008_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.titleId" ); // AZBEANA1.1135
    public BeanIndex AZA019_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.productionLineId" ); // AZBEANA1.1135
    public BeanIndex AZA020_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.processLineId" ); // AZBEANA1.1135
    public BeanIndex ENTIRE_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.personId" ); // AZBEANA1.1135
    public BeanIndex HIDDEN_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.personId" ); // AZBEANA1.1135
    public BeanIndex INSPEC_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.personDesc" ); // AZBEANA1.1135
    public BeanIndex LOGINS_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.personId" ); // AZBEANA1.1135
    public BeanIndex MANAGE_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.personId" ); // AZBEANA1.1135
    public BeanIndex MASTER_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.personId" ); // AZBEANA1.1135
    public BeanIndex NOTGON_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.personId" ); // AZBEANA1.1135
    public BeanIndex PRRELS_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.personDesc" ); // AZBEANA1.1135
    public BeanIndex QCRELS_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.personDesc" ); // AZBEANA1.1135
    public BeanIndex SECURE_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.securityGroupId" ); // AZBEANA1.1135
    public BeanIndex SELECT_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.personId" ); // AZBEANA1.1135
    public BeanIndex SGROUP_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.personDesc" ); // AZBEANA1.1135
    public BeanIndex VISITR_index = new BeanIndex( "", // AZBEANA1.1100
    	"1=1 ", // AZBEANA1.1120
    	" ORDER BY  aphrPerson.personId" ); // AZBEANA1.1135
    public void reindex() { // AZBEANA1.1170
    	ACTIVE_index.where = "1=1   AND (aphrPerson.isUserLogin =1)"; // AZBEANA1.2060
    	AZA008_index.where = "1=1 "; // AZBEANA1.2060
    	AZA019_index.where = "1=1 "; // AZBEANA1.2060
    	AZA020_index.where = "1=1 "; // AZBEANA1.2060
    	ENTIRE_index.where = "1=1 "; // AZBEANA1.2060
    	HIDDEN_index.where = "1=1   AND (aphrPerson.isHidden =1)"; // AZBEANA1.2060
    	INSPEC_index.where = "1=1  AND ((aphrPerson.isLevelIi =1) OR(aphrPerson.isLevelIii =1))"; // AZBEANA1.2060
    	LOGINS_index.where = "1=1  AND(aphrPerson.isHidden =0)  AND (aphrPerson.isHideUserLogin =0)"; // AZBEANA1.2060
    	MANAGE_index.where = "1=1   AND (aphrPerson.isHidden =0)  AND (aphrPerson.titleId= 'CUSTOMER MANAGER' )"; // AZBEANA1.2060
    	MASTER_index.where = "1=1   AND (aphrPerson.isHidden =0)"; // AZBEANA1.2060
    	NOTGON_index.where = "1=1   AND (aphrPerson.isHidden =0)  AND (aphrPerson.terminationDate IS NULL)"; // AZBEANA1.2060
    	PRRELS_index.where = "1=1  AND(aphrPerson.isAllowProductionRelease =1)"; // AZBEANA1.2060
    	QCRELS_index.where = "1=1  AND(aphrPerson.isAllowQualityRelease =1)"; // AZBEANA1.2060
    	SECURE_index.where = "1=1 "; // AZBEANA1.2060
    	SELECT_index.where = "1=1   AND (aphrPerson.isSelectTick >0)"; // AZBEANA1.2060
    	SGROUP_index.where = "1=1   AND (aphrPerson.isUserLogin =1)"; // AZBEANA1.2060
    	VISITR_index.where = "1=1  AND(aphrPerson.launchProductionItem= 'BBrVisitor' )"; // AZBEANA1.2060
    } // AZBEANA1.2090
    public BeanIndex getIndex( String indexId ) { // AZBEANA1.2115
    	if ( indexId == null || indexId.isEmpty() ) return new BeanIndex(); // AZBEANA1.2130
    	else if ( indexId.equals( "ACTIVE" ) ) return ACTIVE_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA008" ) ) return AZA008_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA019" ) ) return AZA019_index; // AZBEANA1.2175
    	else if ( indexId.equals( "AZA020" ) ) return AZA020_index; // AZBEANA1.2175
    	else if ( indexId.equals( "ENTIRE" ) ) return ENTIRE_index; // AZBEANA1.2175
    	else if ( indexId.equals( "HIDDEN" ) ) return HIDDEN_index; // AZBEANA1.2175
    	else if ( indexId.equals( "INSPEC" ) ) return INSPEC_index; // AZBEANA1.2175
    	else if ( indexId.equals( "LOGINS" ) ) return LOGINS_index; // AZBEANA1.2175
    	else if ( indexId.equals( "MANAGE" ) ) return MANAGE_index; // AZBEANA1.2175
    	else if ( indexId.equals( "MASTER" ) ) return MASTER_index; // AZBEANA1.2175
    	else if ( indexId.equals( "NOTGON" ) ) return NOTGON_index; // AZBEANA1.2175
    	else if ( indexId.equals( "PRRELS" ) ) return PRRELS_index; // AZBEANA1.2175
    	else if ( indexId.equals( "QCRELS" ) ) return QCRELS_index; // AZBEANA1.2175
    	else if ( indexId.equals( "SECURE" ) ) return SECURE_index; // AZBEANA1.2175
    	else if ( indexId.equals( "SELECT" ) ) return SELECT_index; // AZBEANA1.2175
    	else if ( indexId.equals( "SGROUP" ) ) return SGROUP_index; // AZBEANA1.2175
    	else if ( indexId.equals( "VISITR" ) ) return VISITR_index; // AZBEANA1.2175
    	else return new BeanIndex(); } // AZBEANA1.2205
     // AZBEANB1 Variable Declaration B1 // AZBEANB1.135
    @Override public int segmentsInId() { return 1; } // AZBEANB1.150
    protected String[] idSqlNames = {  "personId" }; // AZBEANB1.190
    @Override public String toString() { return "(id) "+ C000 +" "+ "(desc) "+ A001; } // AZBEANB1.225
    @Override public String bdkModuleId() { return bdkModuleId; } // AZBEANB1.240
    @Override public String bdkTableId() { return bdkTableId; } // AZBEANB1.255
    public String[] getIdColNames() { return idSqlNames; } // AZBEANB1.270
    /** personDesc; len 90 */ // AZBEANB1.1525
    public String A001 = "", SA001 = ""; // AZBEANB1.2040
    /** loginPassword; len 20 */ // AZBEANB1.1525
    public String A002 = "", SA002 = ""; // AZBEANB1.2040
    /** securityGroupId; len 1 */ // AZBEANB1.1525
    public String A003 = "", SA003 = ""; // AZBEANB1.2040
    /** securityLevelId; len 1 */ // AZBEANB1.1525
    public String A004 = "", SA004 = ""; // AZBEANB1.2040
    /** frozenPlanPassword; len 20 */ // AZBEANB1.1525
    public String A005 = "", SA005 = ""; // AZBEANB1.2040
    /** mailServer; len 50 */ // AZBEANB1.1525
    public String A006 = "", SA006 = ""; // AZBEANB1.2040
    /** departmentId; len 20 */ // AZBEANB1.1525
    public String A007 = "", SA007 = ""; // AZBEANB1.2040
    /** titleId; len 30 */ // AZBEANB1.1525
    public String A008 = "", SA008 = ""; // AZBEANB1.2040
    /** salutation; len 10 */ // AZBEANB1.1525
    public String A009 = "", SA009 = ""; // AZBEANB1.2040
    /** firstName; len 20 */ // AZBEANB1.1525
    public String A010 = "", SA010 = ""; // AZBEANB1.2040
    /** middleName; len 20 */ // AZBEANB1.1525
    public String A011 = "", SA011 = ""; // AZBEANB1.2040
    /** lastName; len 20 */ // AZBEANB1.1525
    public String A012 = "", SA012 = ""; // AZBEANB1.2040
    /** browserModule; len 2 */ // AZBEANB1.1525
    public String A013 = "", SA013 = ""; // AZBEANB1.2040
    /** browserTable; len 4 */ // AZBEANB1.1525
    public String A014 = "", SA014 = ""; // AZBEANB1.2040
    /** launchBrowser; len 6 */ // AZBEANB1.1525
    public String A015 = "", SA015 = ""; // AZBEANB1.2040
    /** launchProductionBrowser; len 12 */ // AZBEANB1.1525
    public String A016 = "", SA016 = ""; // AZBEANB1.2040
    /** launchProductionItem; len 4 */ // AZBEANB1.1525
    public String A017 = "", SA017 = ""; // AZBEANB1.2040
    /** visualShopUser; len 20 */ // AZBEANB1.1525
    public String A018 = "", SA018 = ""; // AZBEANB1.2040
    /** productionLineId; len 6 */ // AZBEANB1.1525
    public String A019 = "", SA019 = ""; // AZBEANB1.2040
    /** processLineId; len 6 */ // AZBEANB1.1525
    public String A020 = "", SA020 = ""; // AZBEANB1.2040
    /** email; len 50 */ // AZBEANB1.1525
    public String A021 = "", SA021 = ""; // AZBEANB1.2040
    /** mailUser; len 30 */ // AZBEANB1.1525
    public String A022 = "", SA022 = ""; // AZBEANB1.2040
    /** mailPass; len 30 */ // AZBEANB1.1525
    public String A023 = "", SA023 = ""; // AZBEANB1.2040
    /** workOrderId; len 8 */ // AZBEANB1.1525
    public String A024 = "", SA024 = ""; // AZBEANB1.2040
    /** workOrderStopsId; len 4 */ // AZBEANB1.1525
    public String A025 = "", SA025 = ""; // AZBEANB1.2040
    /** notificationEmail; len 95 */ // AZBEANB1.1525
    public String A026 = "", SA026 = ""; // AZBEANB1.2040
    /** inputSubfolder; len 90 */ // AZBEANB1.1525
    public String A027 = "", SA027 = ""; // AZBEANB1.2040
    /** employeeStamp; len 12 */ // AZBEANB1.1525
    public String A028 = "", SA028 = ""; // AZBEANB1.2040
    /** defaultActivity; len 20 */ // AZBEANB1.1525
    public String A029 = "", SA029 = ""; // AZBEANB1.2040
    /** shiftCodeId; len 2 */ // AZBEANB1.1525
    public String A030 = "", SA030 = ""; // AZBEANB1.2040
    /** supervisor; len 6 */ // AZBEANB1.1525
    public String A031 = "", SA031 = ""; // AZBEANB1.2040
    /** defaultAsset; len 20 */ // AZBEANB1.1525
    public String A032 = "", SA032 = ""; // AZBEANB1.2040
    /** osUser; len 90 */ // AZBEANB1.1525
    public String A033 = "", SA033 = ""; // AZBEANB1.2040
    /** defaultLook; len 90 */ // AZBEANB1.1525
    public String A034 = "", SA034 = ""; // AZBEANB1.2040
    /** scannerSubfolder; len 60 */ // AZBEANB1.1525
    public String A035 = "", SA035 = ""; // AZBEANB1.2240
    /** cameraSubfolder; len 60 */ // AZBEANB1.1525
    public String A036 = "", SA036 = ""; // AZBEANB1.2240
    /** locationCodeId; len 6 */ // AZBEANB1.1525
    public String A037 = "", SA037 = ""; // AZBEANB1.2040
    /** activeRating; len 6 */ // AZBEANB1.1525
    public String A040 = "", SA040 = ""; // AZBEANB1.2040
    /** productionStamp; len 12 */ // AZBEANB1.1525
    public String A041 = "", SA041 = ""; // AZBEANB1.2040
    /** currentAsset; len 20 */ // AZBEANB1.1525
    public String A042 = "", SA042 = ""; // AZBEANB1.2040
    /** currentToolingTag; len 12 */ // AZBEANB1.1525
    public String A043 = "", SA043 = ""; // AZBEANB1.2040
    /** outputDeviceId; len 6 */ // AZBEANB1.1525
    public String A044 = "", SA044 = ""; // AZBEANB1.2040
    /** languageId; len 6 */ // AZBEANB1.1525
    public String A045 = "", SA045 = ""; // AZBEANB1.2040
    /** companyId; len 3 */ // AZBEANB1.1525
    public String A046 = "", SA046 = ""; // AZBEANB1.2040
    /** fileSystemId; len 4 */ // AZBEANB1.1525
    public String A047 = "", SA047 = ""; // AZBEANB1.2040
    /** operatorType; len 3 */ // AZBEANB1.1525
    public String A048 = "", SA048 = ""; // AZBEANB1.2040
    /** operatorLevel; len 3 */ // AZBEANB1.1525
    public String A049 = "", SA049 = ""; // AZBEANB1.2040
    /** cellPhone; len 20 */ // AZBEANB1.1525
    public String A050 = "", SA050 = ""; // AZBEANB1.2040
    /** smsText; len 20 */ // AZBEANB1.1525
    public String A051 = "", SA051 = ""; // AZBEANB1.2040
    /** directPhone; len 20 */ // AZBEANB1.1525
    public String A052 = "", SA052 = ""; // AZBEANB1.2040
    /** comment; len 60 */ // AZBEANB1.1525
    public String A053 = "", SA053 = ""; // AZBEANB1.2240
    /** networkSecurityGroupId; len 20 */ // AZBEANB1.1525
    public String A054 = "", SA054 = ""; // AZBEANB1.2040
    /** barCodeId; len 12 */ // AZBEANB1.1525
    public String A055 = "", SA055 = ""; // AZBEANB1.2040
    /** certificationSpecification; len 30 */ // AZBEANB1.1525
    public String A056 = "", SA056 = ""; // AZBEANB1.2040
    /** myDefaultSite; len 6 */ // AZBEANB1.1525
    public String A059 = "", SA059 = ""; // AZBEANB1.2040
    /** invoiceBatchId; len 6 */ // AZBEANB1.1525
    public String A060 = "", SA060 = ""; // AZBEANB1.2040
    /** paymentsBatchId; len 6 */ // AZBEANB1.1525
    public String A061 = "", SA061 = ""; // AZBEANB1.2040
    /** paymentId; len 6 */ // AZBEANB1.1525
    public String A062 = "", SA062 = ""; // AZBEANB1.2040
    /** currentCheckNumber; len 10 */ // AZBEANB1.1525
    public String A063 = "", SA063 = ""; // AZBEANB1.2040
    /** alert1Label; len 30 */ // AZBEANB1.1525
    public String A070 = "", SA070 = ""; // AZBEANB1.2040
    /** alert2Label; len 30 */ // AZBEANB1.1525
    public String A071 = "", SA071 = ""; // AZBEANB1.2040
    /** alert3Label; len 30 */ // AZBEANB1.1525
    public String A072 = "", SA072 = ""; // AZBEANB1.2040
    /** alert1Message; len 60 */ // AZBEANB1.1525
    public String A073 = "", SA073 = ""; // AZBEANB1.2240
    /** alert2Message; len 60 */ // AZBEANB1.1525
    public String A074 = "", SA074 = ""; // AZBEANB1.2240
    /** alert3Message; len 60 */ // AZBEANB1.1525
    public String A075 = "", SA075 = ""; // AZBEANB1.2240
    /** siteId; len 6 */ // AZBEANB1.1525
    public String A118 = "", SA118 = ""; // AZBEANB1.2040
    /** revisedBy; len 6 */ // AZBEANB1.1525
    public String A120 = "", SA120 = ""; // AZBEANB1.2040
    /** personId; len 6 */ // AZBEANB1.1525
    public String C000 = "", SC000 = ""; // AZBEANB1.2040
    /** setUpDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N000 = new java.sql.Date( utilDate.getTime() ), SN000 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** hireDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N001 = new java.sql.Date( utilDate.getTime() ), SN001 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** reviewDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N002 = new java.sql.Date( utilDate.getTime() ), SN002 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** birthDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N003 = new java.sql.Date( utilDate.getTime() ), SN003 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** terminationDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N004 = new java.sql.Date( utilDate.getTime() ), SN004 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** isShowWorkOrderMenu; len 1 */ // AZBEANB1.1525
    public Boolean N005 = false, SN005 = false; // AZBEANB1.5030
    /** checkAmount; len 10 */ // AZBEANB1.1525
    public Double N006 = 0D, SN006 = 0D; // AZBEANB1.3035
    /** isIncludeOnNotifications; len 1 */ // AZBEANB1.1525
    public Boolean N007 = false, SN007 = false; // AZBEANB1.5030
    /** invoiceDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N008 = new java.sql.Date( utilDate.getTime() ), SN008 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** isHideUserLogin; len 1 */ // AZBEANB1.1525
    public Boolean N009 = true, SN009 = true; // AZBEANB1.6035
    /** isTurnOnActivityLog; len 1 */ // AZBEANB1.1525
    public Boolean N010 = false, SN010 = false; // AZBEANB1.5030
    /** isAllowEmail; len 1 */ // AZBEANB1.1525
    public Boolean N011 = false, SN011 = false; // AZBEANB1.5030
    /** isTrainingMode; len 1 */ // AZBEANB1.1525
    public Boolean N012 = false, SN012 = false; // AZBEANB1.5030
    /** isAllowProductionRelease; len 1 */ // AZBEANB1.1525
    public Boolean N013 = false, SN013 = false; // AZBEANB1.5030
    /** isAllowQualityRelease; len 1 */ // AZBEANB1.1525
    public Boolean N014 = false, SN014 = false; // AZBEANB1.5030
    /** isCreateFolders; len 1 */ // AZBEANB1.1525
    public Boolean N015 = false, SN015 = false; // AZBEANB1.5030
    /** isAllowFrozenPlanEdit; len 1 */ // AZBEANB1.1525
    public Boolean N016 = false, SN016 = false; // AZBEANB1.5030
    /** isShowAdministrationMenu; len 1 */ // AZBEANB1.1525
    public Boolean N017 = false, SN017 = false; // AZBEANB1.5030
    /** expirationDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N018 = new java.sql.Date( utilDate.getTime() ), SN018 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** isLevelIi; len 1 */ // AZBEANB1.1525
    public Boolean N019 = false, SN019 = false; // AZBEANB1.5030
    /** isLevelIii; len 1 */ // AZBEANB1.1525
    public Boolean N020 = false, SN020 = false; // AZBEANB1.5030
    /** isShowRisePlanningMessages; len 1 */ // AZBEANB1.1525
    public Boolean N021 = false, SN021 = false; // AZBEANB1.5030
    /** costRate; len 10 */ // AZBEANB1.1525
    public Double N022 = 0D, SN022 = 0D; // AZBEANB1.3035
    /** billingRate; len 10 */ // AZBEANB1.1525
    public Double N023 = 0D, SN023 = 0D; // AZBEANB1.3035
    /** isUserLogin; len 1 */ // AZBEANB1.1525
    public Boolean N024 = false, SN024 = false; // AZBEANB1.5030
    /** isAllowOutsideProcessRecei; len 1 */ // AZBEANB1.1525
    public Boolean N025 = false, SN025 = false; // AZBEANB1.5030
    /** clockInDateTime; len 7 */ // AZBEANB1.1525
    public java.sql.Timestamp N026 = new java.sql.Timestamp( utilDate.getTime() ), SN026 = new java.sql.Timestamp( utilDate.getTime() ); // AZBEANB1.4035
    /** clockOutDateTime; len 7 */ // AZBEANB1.1525
    public java.sql.Timestamp N027 = new java.sql.Timestamp( utilDate.getTime() ), SN027 = new java.sql.Timestamp( utilDate.getTime() ); // AZBEANB1.4035
    /** isAllowEditSelected; len 1 */ // AZBEANB1.1525
    public Boolean N028 = false, SN028 = false; // AZBEANB1.5030
    /** isAllowDeleteSelected; len 1 */ // AZBEANB1.1525
    public Boolean N029 = false, SN029 = false; // AZBEANB1.5030
    /** isShowAccountingMenu; len 1 */ // AZBEANB1.1525
    public Boolean N030 = false, SN030 = false; // AZBEANB1.5030
    /** isAllowKillLinkedRecords; len 1 */ // AZBEANB1.1525
    public Boolean N031 = false, SN031 = false; // AZBEANB1.5030
    /** isOldIsHidden; len 1 */ // AZBEANB1.1525
    public Boolean N032 = false, SN032 = false; // AZBEANB1.5030
    /** isShowEquipmentLoads; len 1 */ // AZBEANB1.1525
    public Boolean N033 = false, SN033 = false; // AZBEANB1.5030
    /** isAllowLookupEdit; len 1 */ // AZBEANB1.1525
    public Boolean N034 = false, SN034 = false; // AZBEANB1.5030
    /** directExtension; len 8 */ // AZBEANB1.1525
    public Integer N035 = 0, SN035 = 0; // AZBEANB1.3035
    /** isTempEmployee; len 1 */ // AZBEANB1.1525
    public Boolean N036 = false, SN036 = false; // AZBEANB1.5030
    /** isCustomerManager; len 1 */ // AZBEANB1.1525
    public Boolean N037 = false, SN037 = false; // AZBEANB1.5030
    /** isShowPaintShopMenu; len 1 */ // AZBEANB1.1525
    public Boolean N038 = false, SN038 = false; // AZBEANB1.5030
    /** isShowInventoryMenu; len 1 */ // AZBEANB1.1525
    public Boolean N039 = false, SN039 = false; // AZBEANB1.5030
    /** isOnsite; len 1 */ // AZBEANB1.1525
    public Boolean N040 = false, SN040 = false; // AZBEANB1.5030
    /** isClockedOnJob; len 1 */ // AZBEANB1.1525
    public Boolean N041 = false, SN041 = false; // AZBEANB1.5030
    /** isShowLogin; len 1 */ // AZBEANB1.1525
    public Boolean N042 = false, SN042 = false; // AZBEANB1.6035
    /** isShowBillingMenu; len 1 */ // AZBEANB1.1525
    public Boolean N043 = false, SN043 = false; // AZBEANB1.5030
    /** isControlledUnclassifiedInformation; len 1 */ // AZBEANB1.1525
    public Boolean N044 = false, SN044 = false; // AZBEANB1.5030
    /** isItar; len 1 */ // AZBEANB1.1525
    public Boolean N045 = false, SN045 = false; // AZBEANB1.5030
    /** isHideMenu; len 1 */ // AZBEANB1.1525
    public Boolean N046 = false, SN046 = false; // AZBEANB1.5030
    /** isAutoLogOnToArea; len 1 */ // AZBEANB1.1525
    public Boolean N047 = false, SN047 = false; // AZBEANB1.5030
    /** isAllowPlanningAtOrderEntry; len 1 */ // AZBEANB1.1525
    public Boolean N048 = false, SN048 = false; // AZBEANB1.5030
    /** isAllowOnlyPrintersInUserList; len 1 */ // AZBEANB1.1525
    public Boolean N049 = false, SN049 = false; // AZBEANB1.5030
    /** isOkToChangeSite; len 1 */ // AZBEANB1.1525
    public Boolean N050 = false, SN050 = false; // AZBEANB1.5030
    /** isOperator; len 1 */ // AZBEANB1.1525
    public Boolean N051 = false, SN051 = false; // AZBEANB1.5030
    /** isTrackTime; len 1 */ // AZBEANB1.1525
    public Boolean N052 = false, SN052 = false; // AZBEANB1.5030
    /** detailsPerDay; len 3 */ // AZBEANB1.1525
    public Integer N053 = 0, SN053 = 0; // AZBEANB1.3035
    /** laborAllocationRate; len 10 */ // AZBEANB1.1525
    public Double N054 = 0D, SN054 = 0D; // AZBEANB1.3035
    /** isAlert1List; len 1 */ // AZBEANB1.1525
    public Boolean N056 = false, SN056 = false; // AZBEANB1.5030
    /** isAlert2List; len 1 */ // AZBEANB1.1525
    public Boolean N057 = false, SN057 = false; // AZBEANB1.5030
    /** isAlert3List; len 1 */ // AZBEANB1.1525
    public Boolean N058 = false, SN058 = false; // AZBEANB1.5030
    /** currentPayDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N059 = new java.sql.Date( utilDate.getTime() ), SN059 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    /** isMayChangeIndex; len 1 */ // AZBEANB1.1525
    public Boolean N060 = false, SN060 = false; // AZBEANB1.5030
    /** isMayFindLinks; len 1 */ // AZBEANB1.1525
    public Boolean N061 = false, SN061 = false; // AZBEANB1.5030
    /** isMayHideRecords; len 1 */ // AZBEANB1.1525
    public Boolean N062 = false, SN062 = false; // AZBEANB1.5030
    /** isMayRevealRecords; len 1 */ // AZBEANB1.1525
    public Boolean N063 = false, SN063 = false; // AZBEANB1.5030
    /** isMayDumpToExcel; len 1 */ // AZBEANB1.1525
    public Boolean N064 = false, SN064 = false; // AZBEANB1.5030
    /** isMayAccessSettings; len 1 */ // AZBEANB1.1525
    public Boolean N065 = false, SN065 = false; // AZBEANB1.5030
    /** isMayAccessFileNotes; len 1 */ // AZBEANB1.1525
    public Boolean N068 = false, SN068 = false; // AZBEANB1.5030
    /** isMayUseEntireIndex; len 1 */ // AZBEANB1.1525
    public Boolean N069 = false, SN069 = false; // AZBEANB1.5030
    /** isMayLockALayout; len 1 */ // AZBEANB1.1525
    public Boolean N070 = false, SN070 = false; // AZBEANB1.5030
    /** isMayImportCSV; len 1 */ // AZBEANB1.1525
    public Boolean N071 = false, SN071 = false; // AZBEANB1.5030
    /** isReviewRequired; len 1 */ // AZBEANB1.1525
    public Boolean N073 = false, SN073 = false; // AZBEANB1.5030
    /** isOk; len 1 */ // AZBEANB1.1525
    public Boolean N074 = false, SN074 = false; // AZBEANB1.5030
    /** isLockAccess; len 1 */ // AZBEANB1.1525
    public Boolean N075 = false, SN075 = false; // AZBEANB1.5030
    /** isHidden; len 1 */ // AZBEANB1.1525
    public Boolean N076 = false, SN076 = false; // AZBEANB1.5030
    /** isSelectTick; len 1 */ // AZBEANB1.1525
    public Boolean N077 = false, SN077 = false; // AZBEANB1.5030
    /** isSelectFlag; len 1 */ // AZBEANB1.1525
    public Boolean N078 = false, SN078 = false; // AZBEANB1.5030
    /** revisedTime; len 6 */ // AZBEANB1.1525
    public Double N079 = 0D, SN079 = 0D; // AZBEANB1.3035
    /** revisedDate; len 7 */ // AZBEANB1.1525
    public java.sql.Date N080 = new java.sql.Date( utilDate.getTime() ), SN080 = new java.sql.Date( utilDate.getTime() ); // AZBEANB1.4035
    public boolean set( String pId, String pData ) { // AZBEANB1.1595
    	if ( pId == null || pId.isEmpty() ) { return false; } // AZBEANB1.1605
    	else if ( pId.equals( "A001" ) || pId.equals( "personDesc" ) ) { setPersonDesc(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A002" ) || pId.equals( "loginPassword" ) ) { setLoginPassword(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A003" ) || pId.equals( "securityGroupId" ) ) { setSecurityGroupId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A004" ) || pId.equals( "securityLevelId" ) ) { setSecurityLevelId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A005" ) || pId.equals( "frozenPlanPassword" ) ) { setFrozenPlanPassword(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A006" ) || pId.equals( "mailServer" ) ) { setMailServer(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A007" ) || pId.equals( "departmentId" ) ) { setDepartmentId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A008" ) || pId.equals( "titleId" ) ) { setTitleId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A009" ) || pId.equals( "salutation" ) ) { setSalutation(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A010" ) || pId.equals( "firstName" ) ) { setFirstName(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A011" ) || pId.equals( "middleName" ) ) { setMiddleName(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A012" ) || pId.equals( "lastName" ) ) { setLastName(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A013" ) || pId.equals( "browserModule" ) ) { setBrowserModule(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A014" ) || pId.equals( "browserTable" ) ) { setBrowserTable(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A015" ) || pId.equals( "launchBrowser" ) ) { setLaunchBrowser(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A016" ) || pId.equals( "launchProductionBrowser" ) ) { setLaunchProductionBrowser(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A017" ) || pId.equals( "launchProductionItem" ) ) { setLaunchProductionItem(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A018" ) || pId.equals( "visualShopUser" ) ) { setVisualShopUser(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A019" ) || pId.equals( "productionLineId" ) ) { setProductionLineId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A020" ) || pId.equals( "processLineId" ) ) { setProcessLineId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A021" ) || pId.equals( "email" ) ) { setEmail(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A022" ) || pId.equals( "mailUser" ) ) { setMailUser(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A023" ) || pId.equals( "mailPass" ) ) { setMailPass(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A024" ) || pId.equals( "workOrderId" ) ) { setWorkOrderId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A025" ) || pId.equals( "workOrderStopsId" ) ) { setWorkOrderStopsId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A026" ) || pId.equals( "notificationEmail" ) ) { setNotificationEmail(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A027" ) || pId.equals( "inputSubfolder" ) ) { setInputSubfolder(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A028" ) || pId.equals( "employeeStamp" ) ) { setEmployeeStamp(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A029" ) || pId.equals( "defaultActivity" ) ) { setDefaultActivity(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A030" ) || pId.equals( "shiftCodeId" ) ) { setShiftCodeId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A031" ) || pId.equals( "supervisor" ) ) { setSupervisor(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A032" ) || pId.equals( "defaultAsset" ) ) { setDefaultAsset(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A033" ) || pId.equals( "osUser" ) ) { setOsUser(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A034" ) || pId.equals( "defaultLook" ) ) { setDefaultLook(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A035" ) || pId.equals( "scannerSubfolder" ) ) { setScannerSubfolder(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A036" ) || pId.equals( "cameraSubfolder" ) ) { setCameraSubfolder(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A037" ) || pId.equals( "locationCodeId" ) ) { setLocationCodeId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A040" ) || pId.equals( "activeRating" ) ) { setActiveRating(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A041" ) || pId.equals( "productionStamp" ) ) { setProductionStamp(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A042" ) || pId.equals( "currentAsset" ) ) { setCurrentAsset(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A043" ) || pId.equals( "currentToolingTag" ) ) { setCurrentToolingTag(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A044" ) || pId.equals( "outputDeviceId" ) ) { setOutputDeviceId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A045" ) || pId.equals( "languageId" ) ) { setLanguageId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A046" ) || pId.equals( "companyId" ) ) { setCompanyId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A047" ) || pId.equals( "fileSystemId" ) ) { setFileSystemId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A048" ) || pId.equals( "operatorType" ) ) { setOperatorType(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A049" ) || pId.equals( "operatorLevel" ) ) { setOperatorLevel(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A050" ) || pId.equals( "cellPhone" ) ) { setCellPhone(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A051" ) || pId.equals( "smsText" ) ) { setSmsText(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A052" ) || pId.equals( "directPhone" ) ) { setDirectPhone(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A053" ) || pId.equals( "comment" ) ) { setComment(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A054" ) || pId.equals( "networkSecurityGroupId" ) ) { setNetworkSecurityGroupId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A055" ) || pId.equals( "barCodeId" ) ) { setBarCodeId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A056" ) || pId.equals( "certificationSpecification" ) ) { setCertificationSpecification(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A059" ) || pId.equals( "myDefaultSite" ) ) { setMyDefaultSite(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A060" ) || pId.equals( "invoiceBatchId" ) ) { setInvoiceBatchId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A061" ) || pId.equals( "paymentsBatchId" ) ) { setPaymentsBatchId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A062" ) || pId.equals( "paymentId" ) ) { setPaymentId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A063" ) || pId.equals( "currentCheckNumber" ) ) { setCurrentCheckNumber(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A070" ) || pId.equals( "alert1Label" ) ) { setAlert1Label(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A071" ) || pId.equals( "alert2Label" ) ) { setAlert2Label(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A072" ) || pId.equals( "alert3Label" ) ) { setAlert3Label(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A073" ) || pId.equals( "alert1Message" ) ) { setAlert1Message(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A074" ) || pId.equals( "alert2Message" ) ) { setAlert2Message(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A075" ) || pId.equals( "alert3Message" ) ) { setAlert3Message(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A118" ) || pId.equals( "siteId" ) ) { setSiteId(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "A120" ) || pId.equals( "revisedBy" ) ) { setRevisedBy(pData);return true; } // AZBEANB1.1620
    	else if ( pId.equals( "C000" ) || pId.equals( "personId" ) ) { setPersonId(pData);return true; } // AZBEANB1.1620
    	return false; } // AZBEANB1.1635
     // AZBEANB2 Set Getters and Setters // AZBEANB2.135
    /** sql column name of A001 */ // AZBEANB2.3010
    public static final String snPersonDesc = "personDesc"; // AZBEANB2.3025
    /** A001 */ // AZBEANB2.2020
    public String getPersonDesc() { // AZBEANB2.2050
    	return A001; } // AZBEANB2.2080
    public void setPersonDesc( String _A001 ) { // AZBEANB2.2110
    	A001 = _A001; } // AZBEANB2.2260
    /** whether A001 changed since read from db */ // AZBEANB2.3060
    public boolean personDescChanged() { // AZBEANB2.3075
    	if ( SA001 == null ) return A001 != null; // AZBEANB2.3090
    	else return ! SA001.equals( A001 ); } // AZBEANB2.3105
    /** sql column name of A002 */ // AZBEANB2.3010
    public static final String snLoginPassword = "loginPassword"; // AZBEANB2.3025
    /** A002 */ // AZBEANB2.2020
    public String getLoginPassword() { // AZBEANB2.2050
    	return A002; } // AZBEANB2.2080
    public void setLoginPassword( String _A002 ) { // AZBEANB2.2110
    	A002 = _A002; } // AZBEANB2.2260
    /** whether A002 changed since read from db */ // AZBEANB2.3060
    public boolean loginPasswordChanged() { // AZBEANB2.3075
    	if ( SA002 == null ) return A002 != null; // AZBEANB2.3090
    	else return ! SA002.equals( A002 ); } // AZBEANB2.3105
    /** sql column name of A003 */ // AZBEANB2.3010
    public static final String snSecurityGroupId = "securityGroupId"; // AZBEANB2.3025
    /** A003 */ // AZBEANB2.2020
    public String getSecurityGroupId() { // AZBEANB2.2050
    	return A003; } // AZBEANB2.2080
    public void setSecurityGroupId( String _A003 ) { // AZBEANB2.2110
    	A003 = _A003; } // AZBEANB2.2260
    /** whether A003 changed since read from db */ // AZBEANB2.3060
    public boolean securityGroupIdChanged() { // AZBEANB2.3075
    	if ( SA003 == null ) return A003 != null; // AZBEANB2.3090
    	else return ! SA003.equals( A003 ); } // AZBEANB2.3105
    /** sql column name of A004 */ // AZBEANB2.3010
    public static final String snSecurityLevelId = "securityLevelId"; // AZBEANB2.3025
    /** A004 */ // AZBEANB2.2020
    public String getSecurityLevelId() { // AZBEANB2.2050
    	return A004; } // AZBEANB2.2080
    public void setSecurityLevelId( String _A004 ) { // AZBEANB2.2110
    	A004 = _A004; } // AZBEANB2.2260
    /** whether A004 changed since read from db */ // AZBEANB2.3060
    public boolean securityLevelIdChanged() { // AZBEANB2.3075
    	if ( SA004 == null ) return A004 != null; // AZBEANB2.3090
    	else return ! SA004.equals( A004 ); } // AZBEANB2.3105
    /** sql column name of A005 */ // AZBEANB2.3010
    public static final String snFrozenPlanPassword = "frozenPlanPassword"; // AZBEANB2.3025
    /** A005 */ // AZBEANB2.2020
    public String getFrozenPlanPassword() { // AZBEANB2.2050
    	return A005; } // AZBEANB2.2080
    public void setFrozenPlanPassword( String _A005 ) { // AZBEANB2.2110
    	A005 = _A005; } // AZBEANB2.2260
    /** whether A005 changed since read from db */ // AZBEANB2.3060
    public boolean frozenPlanPasswordChanged() { // AZBEANB2.3075
    	if ( SA005 == null ) return A005 != null; // AZBEANB2.3090
    	else return ! SA005.equals( A005 ); } // AZBEANB2.3105
    /** sql column name of A006 */ // AZBEANB2.3010
    public static final String snMailServer = "mailServer"; // AZBEANB2.3025
    /** A006 */ // AZBEANB2.2020
    public String getMailServer() { // AZBEANB2.2050
    	return A006; } // AZBEANB2.2080
    public void setMailServer( String _A006 ) { // AZBEANB2.2110
    	A006 = _A006; } // AZBEANB2.2260
    /** whether A006 changed since read from db */ // AZBEANB2.3060
    public boolean mailServerChanged() { // AZBEANB2.3075
    	if ( SA006 == null ) return A006 != null; // AZBEANB2.3090
    	else return ! SA006.equals( A006 ); } // AZBEANB2.3105
    /** sql column name of A007 */ // AZBEANB2.3010
    public static final String snDepartmentId = "departmentId"; // AZBEANB2.3025
    /** A007 */ // AZBEANB2.2020
    public String getDepartmentId() { // AZBEANB2.2050
    	return A007; } // AZBEANB2.2080
    public void setDepartmentId( String _A007 ) { // AZBEANB2.2110
    	A007 = _A007; } // AZBEANB2.2260
    /** whether A007 changed since read from db */ // AZBEANB2.3060
    public boolean departmentIdChanged() { // AZBEANB2.3075
    	if ( SA007 == null ) return A007 != null; // AZBEANB2.3090
    	else return ! SA007.equals( A007 ); } // AZBEANB2.3105
    /** sql column name of A008 */ // AZBEANB2.3010
    public static final String snTitleId = "titleId"; // AZBEANB2.3025
    /** A008 */ // AZBEANB2.2020
    public String getTitleId() { // AZBEANB2.2050
    	return A008; } // AZBEANB2.2080
    public void setTitleId( String _A008 ) { // AZBEANB2.2110
    	A008 = _A008; } // AZBEANB2.2260
    /** whether A008 changed since read from db */ // AZBEANB2.3060
    public boolean titleIdChanged() { // AZBEANB2.3075
    	if ( SA008 == null ) return A008 != null; // AZBEANB2.3090
    	else return ! SA008.equals( A008 ); } // AZBEANB2.3105
    /** sql column name of A009 */ // AZBEANB2.3010
    public static final String snSalutation = "salutation"; // AZBEANB2.3025
    /** A009 */ // AZBEANB2.2020
    public String getSalutation() { // AZBEANB2.2050
    	return A009; } // AZBEANB2.2080
    public void setSalutation( String _A009 ) { // AZBEANB2.2110
    	A009 = _A009; } // AZBEANB2.2260
    /** whether A009 changed since read from db */ // AZBEANB2.3060
    public boolean salutationChanged() { // AZBEANB2.3075
    	if ( SA009 == null ) return A009 != null; // AZBEANB2.3090
    	else return ! SA009.equals( A009 ); } // AZBEANB2.3105
    /** sql column name of A010 */ // AZBEANB2.3010
    public static final String snFirstName = "firstName"; // AZBEANB2.3025
    /** A010 */ // AZBEANB2.2020
    public String getFirstName() { // AZBEANB2.2050
    	return A010; } // AZBEANB2.2080
    public void setFirstName( String _A010 ) { // AZBEANB2.2110
    	A010 = _A010; } // AZBEANB2.2260
    /** whether A010 changed since read from db */ // AZBEANB2.3060
    public boolean firstNameChanged() { // AZBEANB2.3075
    	if ( SA010 == null ) return A010 != null; // AZBEANB2.3090
    	else return ! SA010.equals( A010 ); } // AZBEANB2.3105
    /** sql column name of A011 */ // AZBEANB2.3010
    public static final String snMiddleName = "middleName"; // AZBEANB2.3025
    /** A011 */ // AZBEANB2.2020
    public String getMiddleName() { // AZBEANB2.2050
    	return A011; } // AZBEANB2.2080
    public void setMiddleName( String _A011 ) { // AZBEANB2.2110
    	A011 = _A011; } // AZBEANB2.2260
    /** whether A011 changed since read from db */ // AZBEANB2.3060
    public boolean middleNameChanged() { // AZBEANB2.3075
    	if ( SA011 == null ) return A011 != null; // AZBEANB2.3090
    	else return ! SA011.equals( A011 ); } // AZBEANB2.3105
    /** sql column name of A012 */ // AZBEANB2.3010
    public static final String snLastName = "lastName"; // AZBEANB2.3025
    /** A012 */ // AZBEANB2.2020
    public String getLastName() { // AZBEANB2.2050
    	return A012; } // AZBEANB2.2080
    public void setLastName( String _A012 ) { // AZBEANB2.2110
    	A012 = _A012; } // AZBEANB2.2260
    /** whether A012 changed since read from db */ // AZBEANB2.3060
    public boolean lastNameChanged() { // AZBEANB2.3075
    	if ( SA012 == null ) return A012 != null; // AZBEANB2.3090
    	else return ! SA012.equals( A012 ); } // AZBEANB2.3105
    /** sql column name of A013 */ // AZBEANB2.3010
    public static final String snBrowserModule = "browserModule"; // AZBEANB2.3025
    /** A013 */ // AZBEANB2.2020
    public String getBrowserModule() { // AZBEANB2.2050
    	return A013; } // AZBEANB2.2080
    public void setBrowserModule( String _A013 ) { // AZBEANB2.2110
    	A013 = _A013; } // AZBEANB2.2260
    /** whether A013 changed since read from db */ // AZBEANB2.3060
    public boolean browserModuleChanged() { // AZBEANB2.3075
    	if ( SA013 == null ) return A013 != null; // AZBEANB2.3090
    	else return ! SA013.equals( A013 ); } // AZBEANB2.3105
    /** sql column name of A014 */ // AZBEANB2.3010
    public static final String snBrowserTable = "browserTable"; // AZBEANB2.3025
    /** A014 */ // AZBEANB2.2020
    public String getBrowserTable() { // AZBEANB2.2050
    	return A014; } // AZBEANB2.2080
    public void setBrowserTable( String _A014 ) { // AZBEANB2.2110
    	A014 = _A014; } // AZBEANB2.2260
    /** whether A014 changed since read from db */ // AZBEANB2.3060
    public boolean browserTableChanged() { // AZBEANB2.3075
    	if ( SA014 == null ) return A014 != null; // AZBEANB2.3090
    	else return ! SA014.equals( A014 ); } // AZBEANB2.3105
    /** sql column name of A015 */ // AZBEANB2.3010
    public static final String snLaunchBrowser = "launchBrowser"; // AZBEANB2.3025
    /** A015 */ // AZBEANB2.2020
    public String getLaunchBrowser() { // AZBEANB2.2050
    	return A015; } // AZBEANB2.2080
    public void setLaunchBrowser( String _A015 ) { // AZBEANB2.2110
    	A015 = _A015; } // AZBEANB2.2260
    /** whether A015 changed since read from db */ // AZBEANB2.3060
    public boolean launchBrowserChanged() { // AZBEANB2.3075
    	if ( SA015 == null ) return A015 != null; // AZBEANB2.3090
    	else return ! SA015.equals( A015 ); } // AZBEANB2.3105
    /** sql column name of A016 */ // AZBEANB2.3010
    public static final String snLaunchProductionBrowser = "launchProductionBrowser"; // AZBEANB2.3025
    /** A016 */ // AZBEANB2.2020
    public String getLaunchProductionBrowser() { // AZBEANB2.2050
    	return A016; } // AZBEANB2.2080
    public void setLaunchProductionBrowser( String _A016 ) { // AZBEANB2.2110
    	A016 = _A016; } // AZBEANB2.2260
    /** whether A016 changed since read from db */ // AZBEANB2.3060
    public boolean launchProductionBrowserChanged() { // AZBEANB2.3075
    	if ( SA016 == null ) return A016 != null; // AZBEANB2.3090
    	else return ! SA016.equals( A016 ); } // AZBEANB2.3105
    /** sql column name of A017 */ // AZBEANB2.3010
    public static final String snLaunchProductionItem = "launchProductionItem"; // AZBEANB2.3025
    /** A017 */ // AZBEANB2.2020
    public String getLaunchProductionItem() { // AZBEANB2.2050
    	return A017; } // AZBEANB2.2080
    public void setLaunchProductionItem( String _A017 ) { // AZBEANB2.2110
    	A017 = _A017; } // AZBEANB2.2260
    /** whether A017 changed since read from db */ // AZBEANB2.3060
    public boolean launchProductionItemChanged() { // AZBEANB2.3075
    	if ( SA017 == null ) return A017 != null; // AZBEANB2.3090
    	else return ! SA017.equals( A017 ); } // AZBEANB2.3105
    /** sql column name of A018 */ // AZBEANB2.3010
    public static final String snVisualShopUser = "visualShopUser"; // AZBEANB2.3025
    /** A018 */ // AZBEANB2.2020
    public String getVisualShopUser() { // AZBEANB2.2050
    	return A018; } // AZBEANB2.2080
    public void setVisualShopUser( String _A018 ) { // AZBEANB2.2110
    	A018 = _A018; } // AZBEANB2.2260
    /** whether A018 changed since read from db */ // AZBEANB2.3060
    public boolean visualShopUserChanged() { // AZBEANB2.3075
    	if ( SA018 == null ) return A018 != null; // AZBEANB2.3090
    	else return ! SA018.equals( A018 ); } // AZBEANB2.3105
    /** sql column name of A019 */ // AZBEANB2.3010
    public static final String snProductionLineId = "productionLineId"; // AZBEANB2.3025
    /** A019 */ // AZBEANB2.2020
    public String getProductionLineId() { // AZBEANB2.2050
    	return A019; } // AZBEANB2.2080
    public void setProductionLineId( String _A019 ) { // AZBEANB2.2110
    	A019 = _A019; } // AZBEANB2.2260
    /** whether A019 changed since read from db */ // AZBEANB2.3060
    public boolean productionLineIdChanged() { // AZBEANB2.3075
    	if ( SA019 == null ) return A019 != null; // AZBEANB2.3090
    	else return ! SA019.equals( A019 ); } // AZBEANB2.3105
    /** sql column name of A020 */ // AZBEANB2.3010
    public static final String snProcessLineId = "processLineId"; // AZBEANB2.3025
    /** A020 */ // AZBEANB2.2020
    public String getProcessLineId() { // AZBEANB2.2050
    	return A020; } // AZBEANB2.2080
    public void setProcessLineId( String _A020 ) { // AZBEANB2.2110
    	A020 = _A020; } // AZBEANB2.2260
    /** whether A020 changed since read from db */ // AZBEANB2.3060
    public boolean processLineIdChanged() { // AZBEANB2.3075
    	if ( SA020 == null ) return A020 != null; // AZBEANB2.3090
    	else return ! SA020.equals( A020 ); } // AZBEANB2.3105
    /** sql column name of A021 */ // AZBEANB2.3010
    public static final String snEmail = "email"; // AZBEANB2.3025
    /** A021 */ // AZBEANB2.2020
    public String getEmail() { // AZBEANB2.2050
    	return A021; } // AZBEANB2.2080
    public void setEmail( String _A021 ) { // AZBEANB2.2110
    	A021 = _A021; } // AZBEANB2.2260
    /** whether A021 changed since read from db */ // AZBEANB2.3060
    public boolean emailChanged() { // AZBEANB2.3075
    	if ( SA021 == null ) return A021 != null; // AZBEANB2.3090
    	else return ! SA021.equals( A021 ); } // AZBEANB2.3105
    /** sql column name of A022 */ // AZBEANB2.3010
    public static final String snMailUser = "mailUser"; // AZBEANB2.3025
    /** A022 */ // AZBEANB2.2020
    public String getMailUser() { // AZBEANB2.2050
    	return A022; } // AZBEANB2.2080
    public void setMailUser( String _A022 ) { // AZBEANB2.2110
    	A022 = _A022; } // AZBEANB2.2260
    /** whether A022 changed since read from db */ // AZBEANB2.3060
    public boolean mailUserChanged() { // AZBEANB2.3075
    	if ( SA022 == null ) return A022 != null; // AZBEANB2.3090
    	else return ! SA022.equals( A022 ); } // AZBEANB2.3105
    /** sql column name of A023 */ // AZBEANB2.3010
    public static final String snMailPass = "mailPass"; // AZBEANB2.3025
    /** A023 */ // AZBEANB2.2020
    public String getMailPass() { // AZBEANB2.2050
    	return A023; } // AZBEANB2.2080
    public void setMailPass( String _A023 ) { // AZBEANB2.2110
    	A023 = _A023; } // AZBEANB2.2260
    /** whether A023 changed since read from db */ // AZBEANB2.3060
    public boolean mailPassChanged() { // AZBEANB2.3075
    	if ( SA023 == null ) return A023 != null; // AZBEANB2.3090
    	else return ! SA023.equals( A023 ); } // AZBEANB2.3105
    /** sql column name of A024 */ // AZBEANB2.3010
    public static final String snWorkOrderId = "workOrderId"; // AZBEANB2.3025
    /** A024 */ // AZBEANB2.2020
    public String getWorkOrderId() { // AZBEANB2.2050
    	return A024; } // AZBEANB2.2080
    public void setWorkOrderId( String _A024 ) { // AZBEANB2.2110
    	A024 = _A024; } // AZBEANB2.2260
    /** whether A024 changed since read from db */ // AZBEANB2.3060
    public boolean workOrderIdChanged() { // AZBEANB2.3075
    	if ( SA024 == null ) return A024 != null; // AZBEANB2.3090
    	else return ! SA024.equals( A024 ); } // AZBEANB2.3105
    /** sql column name of A025 */ // AZBEANB2.3010
    public static final String snWorkOrderStopsId = "workOrderStopsId"; // AZBEANB2.3025
    /** A025 */ // AZBEANB2.2020
    public String getWorkOrderStopsId() { // AZBEANB2.2050
    	return A025; } // AZBEANB2.2080
    public void setWorkOrderStopsId( String _A025 ) { // AZBEANB2.2110
    	A025 = _A025; } // AZBEANB2.2260
    /** whether A025 changed since read from db */ // AZBEANB2.3060
    public boolean workOrderStopsIdChanged() { // AZBEANB2.3075
    	if ( SA025 == null ) return A025 != null; // AZBEANB2.3090
    	else return ! SA025.equals( A025 ); } // AZBEANB2.3105
    /** sql column name of A026 */ // AZBEANB2.3010
    public static final String snNotificationEmail = "notificationEmail"; // AZBEANB2.3025
    /** A026 */ // AZBEANB2.2020
    public String getNotificationEmail() { // AZBEANB2.2050
    	return A026; } // AZBEANB2.2080
    public void setNotificationEmail( String _A026 ) { // AZBEANB2.2110
    	A026 = _A026; } // AZBEANB2.2260
    /** whether A026 changed since read from db */ // AZBEANB2.3060
    public boolean notificationEmailChanged() { // AZBEANB2.3075
    	if ( SA026 == null ) return A026 != null; // AZBEANB2.3090
    	else return ! SA026.equals( A026 ); } // AZBEANB2.3105
    /** sql column name of A027 */ // AZBEANB2.3010
    public static final String snInputSubfolder = "inputSubfolder"; // AZBEANB2.3025
    /** A027 */ // AZBEANB2.2020
    public String getInputSubfolder() { // AZBEANB2.2050
    	return A027; } // AZBEANB2.2080
    public void setInputSubfolder( String _A027 ) { // AZBEANB2.2110
    	A027 = _A027; } // AZBEANB2.2260
    /** whether A027 changed since read from db */ // AZBEANB2.3060
    public boolean inputSubfolderChanged() { // AZBEANB2.3075
    	if ( SA027 == null ) return A027 != null; // AZBEANB2.3090
    	else return ! SA027.equals( A027 ); } // AZBEANB2.3105
    /** sql column name of A028 */ // AZBEANB2.3010
    public static final String snEmployeeStamp = "employeeStamp"; // AZBEANB2.3025
    /** A028 */ // AZBEANB2.2020
    public String getEmployeeStamp() { // AZBEANB2.2050
    	return A028; } // AZBEANB2.2080
    public void setEmployeeStamp( String _A028 ) { // AZBEANB2.2110
    	A028 = _A028; } // AZBEANB2.2260
    /** whether A028 changed since read from db */ // AZBEANB2.3060
    public boolean employeeStampChanged() { // AZBEANB2.3075
    	if ( SA028 == null ) return A028 != null; // AZBEANB2.3090
    	else return ! SA028.equals( A028 ); } // AZBEANB2.3105
    /** sql column name of A029 */ // AZBEANB2.3010
    public static final String snDefaultActivity = "defaultActivity"; // AZBEANB2.3025
    /** A029 */ // AZBEANB2.2020
    public String getDefaultActivity() { // AZBEANB2.2050
    	return A029; } // AZBEANB2.2080
    public void setDefaultActivity( String _A029 ) { // AZBEANB2.2110
    	A029 = _A029; } // AZBEANB2.2260
    /** whether A029 changed since read from db */ // AZBEANB2.3060
    public boolean defaultActivityChanged() { // AZBEANB2.3075
    	if ( SA029 == null ) return A029 != null; // AZBEANB2.3090
    	else return ! SA029.equals( A029 ); } // AZBEANB2.3105
    /** sql column name of A030 */ // AZBEANB2.3010
    public static final String snShiftCodeId = "shiftCodeId"; // AZBEANB2.3025
    /** A030 */ // AZBEANB2.2020
    public String getShiftCodeId() { // AZBEANB2.2050
    	return A030; } // AZBEANB2.2080
    public void setShiftCodeId( String _A030 ) { // AZBEANB2.2110
    	A030 = _A030; } // AZBEANB2.2260
    /** whether A030 changed since read from db */ // AZBEANB2.3060
    public boolean shiftCodeIdChanged() { // AZBEANB2.3075
    	if ( SA030 == null ) return A030 != null; // AZBEANB2.3090
    	else return ! SA030.equals( A030 ); } // AZBEANB2.3105
    /** sql column name of A031 */ // AZBEANB2.3010
    public static final String snSupervisor = "supervisor"; // AZBEANB2.3025
    /** A031 */ // AZBEANB2.2020
    public String getSupervisor() { // AZBEANB2.2050
    	return A031; } // AZBEANB2.2080
    public void setSupervisor( String _A031 ) { // AZBEANB2.2110
    	A031 = _A031; } // AZBEANB2.2260
    /** whether A031 changed since read from db */ // AZBEANB2.3060
    public boolean supervisorChanged() { // AZBEANB2.3075
    	if ( SA031 == null ) return A031 != null; // AZBEANB2.3090
    	else return ! SA031.equals( A031 ); } // AZBEANB2.3105
    /** sql column name of A032 */ // AZBEANB2.3010
    public static final String snDefaultAsset = "defaultAsset"; // AZBEANB2.3025
    /** A032 */ // AZBEANB2.2020
    public String getDefaultAsset() { // AZBEANB2.2050
    	return A032; } // AZBEANB2.2080
    public void setDefaultAsset( String _A032 ) { // AZBEANB2.2110
    	A032 = _A032; } // AZBEANB2.2260
    /** whether A032 changed since read from db */ // AZBEANB2.3060
    public boolean defaultAssetChanged() { // AZBEANB2.3075
    	if ( SA032 == null ) return A032 != null; // AZBEANB2.3090
    	else return ! SA032.equals( A032 ); } // AZBEANB2.3105
    /** sql column name of A033 */ // AZBEANB2.3010
    public static final String snOsUser = "osUser"; // AZBEANB2.3025
    /** A033 */ // AZBEANB2.2020
    public String getOsUser() { // AZBEANB2.2050
    	return A033; } // AZBEANB2.2080
    public void setOsUser( String _A033 ) { // AZBEANB2.2110
    	A033 = _A033; } // AZBEANB2.2260
    /** whether A033 changed since read from db */ // AZBEANB2.3060
    public boolean osUserChanged() { // AZBEANB2.3075
    	if ( SA033 == null ) return A033 != null; // AZBEANB2.3090
    	else return ! SA033.equals( A033 ); } // AZBEANB2.3105
    /** sql column name of A034 */ // AZBEANB2.3010
    public static final String snDefaultLook = "defaultLook"; // AZBEANB2.3025
    /** A034 */ // AZBEANB2.2020
    public String getDefaultLook() { // AZBEANB2.2050
    	return A034; } // AZBEANB2.2080
    public void setDefaultLook( String _A034 ) { // AZBEANB2.2110
    	A034 = _A034; } // AZBEANB2.2260
    /** whether A034 changed since read from db */ // AZBEANB2.3060
    public boolean defaultLookChanged() { // AZBEANB2.3075
    	if ( SA034 == null ) return A034 != null; // AZBEANB2.3090
    	else return ! SA034.equals( A034 ); } // AZBEANB2.3105
    /** sql column name of A035 */ // AZBEANB2.3010
    public static final String snScannerSubfolder = "scannerSubfolder"; // AZBEANB2.3025
    /** A035 */ // AZBEANB2.2020
    public String getScannerSubfolder() { // AZBEANB2.2050
    	return A035; } // AZBEANB2.2080
    public void setScannerSubfolder( String _A035 ) { // AZBEANB2.2110
    	A035 = _A035; } // AZBEANB2.2260
    /** whether A035 changed since read from db */ // AZBEANB2.3060
    public boolean scannerSubfolderChanged() { // AZBEANB2.3075
    	if ( SA035 == null ) return A035 != null; // AZBEANB2.3090
    	else return ! SA035.equals( A035 ); } // AZBEANB2.3105
    /** sql column name of A036 */ // AZBEANB2.3010
    public static final String snCameraSubfolder = "cameraSubfolder"; // AZBEANB2.3025
    /** A036 */ // AZBEANB2.2020
    public String getCameraSubfolder() { // AZBEANB2.2050
    	return A036; } // AZBEANB2.2080
    public void setCameraSubfolder( String _A036 ) { // AZBEANB2.2110
    	A036 = _A036; } // AZBEANB2.2260
    /** whether A036 changed since read from db */ // AZBEANB2.3060
    public boolean cameraSubfolderChanged() { // AZBEANB2.3075
    	if ( SA036 == null ) return A036 != null; // AZBEANB2.3090
    	else return ! SA036.equals( A036 ); } // AZBEANB2.3105
    /** sql column name of A037 */ // AZBEANB2.3010
    public static final String snLocationCodeId = "locationCodeId"; // AZBEANB2.3025
    /** A037 */ // AZBEANB2.2020
    public String getLocationCodeId() { // AZBEANB2.2050
    	return A037; } // AZBEANB2.2080
    public void setLocationCodeId( String _A037 ) { // AZBEANB2.2110
    	A037 = _A037; } // AZBEANB2.2260
    /** whether A037 changed since read from db */ // AZBEANB2.3060
    public boolean locationCodeIdChanged() { // AZBEANB2.3075
    	if ( SA037 == null ) return A037 != null; // AZBEANB2.3090
    	else return ! SA037.equals( A037 ); } // AZBEANB2.3105
    /** sql column name of A040 */ // AZBEANB2.3010
    public static final String snActiveRating = "activeRating"; // AZBEANB2.3025
    /** A040 */ // AZBEANB2.2020
    public String getActiveRating() { // AZBEANB2.2050
    	return A040; } // AZBEANB2.2080
    public void setActiveRating( String _A040 ) { // AZBEANB2.2110
    	A040 = _A040; } // AZBEANB2.2260
    /** whether A040 changed since read from db */ // AZBEANB2.3060
    public boolean activeRatingChanged() { // AZBEANB2.3075
    	if ( SA040 == null ) return A040 != null; // AZBEANB2.3090
    	else return ! SA040.equals( A040 ); } // AZBEANB2.3105
    /** sql column name of A041 */ // AZBEANB2.3010
    public static final String snProductionStamp = "productionStamp"; // AZBEANB2.3025
    /** A041 */ // AZBEANB2.2020
    public String getProductionStamp() { // AZBEANB2.2050
    	return A041; } // AZBEANB2.2080
    public void setProductionStamp( String _A041 ) { // AZBEANB2.2110
    	A041 = _A041; } // AZBEANB2.2260
    /** whether A041 changed since read from db */ // AZBEANB2.3060
    public boolean productionStampChanged() { // AZBEANB2.3075
    	if ( SA041 == null ) return A041 != null; // AZBEANB2.3090
    	else return ! SA041.equals( A041 ); } // AZBEANB2.3105
    /** sql column name of A042 */ // AZBEANB2.3010
    public static final String snCurrentAsset = "currentAsset"; // AZBEANB2.3025
    /** A042 */ // AZBEANB2.2020
    public String getCurrentAsset() { // AZBEANB2.2050
    	return A042; } // AZBEANB2.2080
    public void setCurrentAsset( String _A042 ) { // AZBEANB2.2110
    	A042 = _A042; } // AZBEANB2.2260
    /** whether A042 changed since read from db */ // AZBEANB2.3060
    public boolean currentAssetChanged() { // AZBEANB2.3075
    	if ( SA042 == null ) return A042 != null; // AZBEANB2.3090
    	else return ! SA042.equals( A042 ); } // AZBEANB2.3105
    /** sql column name of A043 */ // AZBEANB2.3010
    public static final String snCurrentToolingTag = "currentToolingTag"; // AZBEANB2.3025
    /** A043 */ // AZBEANB2.2020
    public String getCurrentToolingTag() { // AZBEANB2.2050
    	return A043; } // AZBEANB2.2080
    public void setCurrentToolingTag( String _A043 ) { // AZBEANB2.2110
    	A043 = _A043; } // AZBEANB2.2260
    /** whether A043 changed since read from db */ // AZBEANB2.3060
    public boolean currentToolingTagChanged() { // AZBEANB2.3075
    	if ( SA043 == null ) return A043 != null; // AZBEANB2.3090
    	else return ! SA043.equals( A043 ); } // AZBEANB2.3105
    /** sql column name of A044 */ // AZBEANB2.3010
    public static final String snOutputDeviceId = "outputDeviceId"; // AZBEANB2.3025
    /** A044 */ // AZBEANB2.2020
    public String getOutputDeviceId() { // AZBEANB2.2050
    	return A044; } // AZBEANB2.2080
    public void setOutputDeviceId( String _A044 ) { // AZBEANB2.2110
    	A044 = _A044; } // AZBEANB2.2260
    /** whether A044 changed since read from db */ // AZBEANB2.3060
    public boolean outputDeviceIdChanged() { // AZBEANB2.3075
    	if ( SA044 == null ) return A044 != null; // AZBEANB2.3090
    	else return ! SA044.equals( A044 ); } // AZBEANB2.3105
    /** sql column name of A045 */ // AZBEANB2.3010
    public static final String snLanguageId = "languageId"; // AZBEANB2.3025
    /** A045 */ // AZBEANB2.2020
    public String getLanguageId() { // AZBEANB2.2050
    	return A045; } // AZBEANB2.2080
    public void setLanguageId( String _A045 ) { // AZBEANB2.2110
    	A045 = _A045; } // AZBEANB2.2260
    /** whether A045 changed since read from db */ // AZBEANB2.3060
    public boolean languageIdChanged() { // AZBEANB2.3075
    	if ( SA045 == null ) return A045 != null; // AZBEANB2.3090
    	else return ! SA045.equals( A045 ); } // AZBEANB2.3105
    /** sql column name of A046 */ // AZBEANB2.3010
    public static final String snCompanyId = "companyId"; // AZBEANB2.3025
    /** A046 */ // AZBEANB2.2020
    public String getCompanyId() { // AZBEANB2.2050
    	return A046; } // AZBEANB2.2080
    public void setCompanyId( String _A046 ) { // AZBEANB2.2110
    	A046 = _A046; } // AZBEANB2.2260
    /** whether A046 changed since read from db */ // AZBEANB2.3060
    public boolean companyIdChanged() { // AZBEANB2.3075
    	if ( SA046 == null ) return A046 != null; // AZBEANB2.3090
    	else return ! SA046.equals( A046 ); } // AZBEANB2.3105
    /** sql column name of A047 */ // AZBEANB2.3010
    public static final String snFileSystemId = "fileSystemId"; // AZBEANB2.3025
    /** A047 */ // AZBEANB2.2020
    public String getFileSystemId() { // AZBEANB2.2050
    	return A047; } // AZBEANB2.2080
    public void setFileSystemId( String _A047 ) { // AZBEANB2.2110
    	A047 = _A047; } // AZBEANB2.2260
    /** whether A047 changed since read from db */ // AZBEANB2.3060
    public boolean fileSystemIdChanged() { // AZBEANB2.3075
    	if ( SA047 == null ) return A047 != null; // AZBEANB2.3090
    	else return ! SA047.equals( A047 ); } // AZBEANB2.3105
    /** sql column name of A048 */ // AZBEANB2.3010
    public static final String snOperatorType = "operatorType"; // AZBEANB2.3025
    /** A048 */ // AZBEANB2.2020
    public String getOperatorType() { // AZBEANB2.2050
    	return A048; } // AZBEANB2.2080
    public void setOperatorType( String _A048 ) { // AZBEANB2.2110
    	A048 = _A048; } // AZBEANB2.2260
    /** whether A048 changed since read from db */ // AZBEANB2.3060
    public boolean operatorTypeChanged() { // AZBEANB2.3075
    	if ( SA048 == null ) return A048 != null; // AZBEANB2.3090
    	else return ! SA048.equals( A048 ); } // AZBEANB2.3105
    /** sql column name of A049 */ // AZBEANB2.3010
    public static final String snOperatorLevel = "operatorLevel"; // AZBEANB2.3025
    /** A049 */ // AZBEANB2.2020
    public String getOperatorLevel() { // AZBEANB2.2050
    	return A049; } // AZBEANB2.2080
    public void setOperatorLevel( String _A049 ) { // AZBEANB2.2110
    	A049 = _A049; } // AZBEANB2.2260
    /** whether A049 changed since read from db */ // AZBEANB2.3060
    public boolean operatorLevelChanged() { // AZBEANB2.3075
    	if ( SA049 == null ) return A049 != null; // AZBEANB2.3090
    	else return ! SA049.equals( A049 ); } // AZBEANB2.3105
    /** sql column name of A050 */ // AZBEANB2.3010
    public static final String snCellPhone = "cellPhone"; // AZBEANB2.3025
    /** A050 */ // AZBEANB2.2020
    public String getCellPhone() { // AZBEANB2.2050
    	return A050; } // AZBEANB2.2080
    public void setCellPhone( String _A050 ) { // AZBEANB2.2110
    	A050 = _A050; } // AZBEANB2.2260
    /** whether A050 changed since read from db */ // AZBEANB2.3060
    public boolean cellPhoneChanged() { // AZBEANB2.3075
    	if ( SA050 == null ) return A050 != null; // AZBEANB2.3090
    	else return ! SA050.equals( A050 ); } // AZBEANB2.3105
    /** sql column name of A051 */ // AZBEANB2.3010
    public static final String snSmsText = "smsText"; // AZBEANB2.3025
    /** A051 */ // AZBEANB2.2020
    public String getSmsText() { // AZBEANB2.2050
    	return A051; } // AZBEANB2.2080
    public void setSmsText( String _A051 ) { // AZBEANB2.2110
    	A051 = _A051; } // AZBEANB2.2260
    /** whether A051 changed since read from db */ // AZBEANB2.3060
    public boolean smsTextChanged() { // AZBEANB2.3075
    	if ( SA051 == null ) return A051 != null; // AZBEANB2.3090
    	else return ! SA051.equals( A051 ); } // AZBEANB2.3105
    /** sql column name of A052 */ // AZBEANB2.3010
    public static final String snDirectPhone = "directPhone"; // AZBEANB2.3025
    /** A052 */ // AZBEANB2.2020
    public String getDirectPhone() { // AZBEANB2.2050
    	return A052; } // AZBEANB2.2080
    public void setDirectPhone( String _A052 ) { // AZBEANB2.2110
    	A052 = _A052; } // AZBEANB2.2260
    /** whether A052 changed since read from db */ // AZBEANB2.3060
    public boolean directPhoneChanged() { // AZBEANB2.3075
    	if ( SA052 == null ) return A052 != null; // AZBEANB2.3090
    	else return ! SA052.equals( A052 ); } // AZBEANB2.3105
    /** sql column name of A053 */ // AZBEANB2.3010
    public static final String snComment = "comment"; // AZBEANB2.3025
    /** A053 */ // AZBEANB2.2020
    public String getComment() { // AZBEANB2.2050
    	return A053; } // AZBEANB2.2080
    public void setComment( String _A053 ) { // AZBEANB2.2110
    	A053 = _A053; } // AZBEANB2.2260
    /** whether A053 changed since read from db */ // AZBEANB2.3060
    public boolean commentChanged() { // AZBEANB2.3075
    	if ( SA053 == null ) return A053 != null; // AZBEANB2.3090
    	else return ! SA053.equals( A053 ); } // AZBEANB2.3105
    /** sql column name of A054 */ // AZBEANB2.3010
    public static final String snNetworkSecurityGroupId = "networkSecurityGroupId"; // AZBEANB2.3025
    /** A054 */ // AZBEANB2.2020
    public String getNetworkSecurityGroupId() { // AZBEANB2.2050
    	return A054; } // AZBEANB2.2080
    public void setNetworkSecurityGroupId( String _A054 ) { // AZBEANB2.2110
    	A054 = _A054; } // AZBEANB2.2260
    /** whether A054 changed since read from db */ // AZBEANB2.3060
    public boolean networkSecurityGroupIdChanged() { // AZBEANB2.3075
    	if ( SA054 == null ) return A054 != null; // AZBEANB2.3090
    	else return ! SA054.equals( A054 ); } // AZBEANB2.3105
    /** sql column name of A055 */ // AZBEANB2.3010
    public static final String snBarCodeId = "barCodeId"; // AZBEANB2.3025
    /** A055 */ // AZBEANB2.2020
    public String getBarCodeId() { // AZBEANB2.2050
    	return A055; } // AZBEANB2.2080
    public void setBarCodeId( String _A055 ) { // AZBEANB2.2110
    	A055 = _A055; } // AZBEANB2.2260
    /** whether A055 changed since read from db */ // AZBEANB2.3060
    public boolean barCodeIdChanged() { // AZBEANB2.3075
    	if ( SA055 == null ) return A055 != null; // AZBEANB2.3090
    	else return ! SA055.equals( A055 ); } // AZBEANB2.3105
    /** sql column name of A056 */ // AZBEANB2.3010
    public static final String snCertificationSpecification = "certificationSpecification"; // AZBEANB2.3025
    /** A056 */ // AZBEANB2.2020
    public String getCertificationSpecification() { // AZBEANB2.2050
    	return A056; } // AZBEANB2.2080
    public void setCertificationSpecification( String _A056 ) { // AZBEANB2.2110
    	A056 = _A056; } // AZBEANB2.2260
    /** whether A056 changed since read from db */ // AZBEANB2.3060
    public boolean certificationSpecificationChanged() { // AZBEANB2.3075
    	if ( SA056 == null ) return A056 != null; // AZBEANB2.3090
    	else return ! SA056.equals( A056 ); } // AZBEANB2.3105
    /** sql column name of A059 */ // AZBEANB2.3010
    public static final String snMyDefaultSite = "myDefaultSite"; // AZBEANB2.3025
    /** A059 */ // AZBEANB2.2020
    public String getMyDefaultSite() { // AZBEANB2.2050
    	return A059; } // AZBEANB2.2080
    public void setMyDefaultSite( String _A059 ) { // AZBEANB2.2110
    	A059 = _A059; } // AZBEANB2.2260
    /** whether A059 changed since read from db */ // AZBEANB2.3060
    public boolean myDefaultSiteChanged() { // AZBEANB2.3075
    	if ( SA059 == null ) return A059 != null; // AZBEANB2.3090
    	else return ! SA059.equals( A059 ); } // AZBEANB2.3105
    /** sql column name of A060 */ // AZBEANB2.3010
    public static final String snInvoiceBatchId = "invoiceBatchId"; // AZBEANB2.3025
    /** A060 */ // AZBEANB2.2020
    public String getInvoiceBatchId() { // AZBEANB2.2050
    	return A060; } // AZBEANB2.2080
    public void setInvoiceBatchId( String _A060 ) { // AZBEANB2.2110
    	A060 = _A060; } // AZBEANB2.2260
    /** whether A060 changed since read from db */ // AZBEANB2.3060
    public boolean invoiceBatchIdChanged() { // AZBEANB2.3075
    	if ( SA060 == null ) return A060 != null; // AZBEANB2.3090
    	else return ! SA060.equals( A060 ); } // AZBEANB2.3105
    /** sql column name of A061 */ // AZBEANB2.3010
    public static final String snPaymentsBatchId = "paymentsBatchId"; // AZBEANB2.3025
    /** A061 */ // AZBEANB2.2020
    public String getPaymentsBatchId() { // AZBEANB2.2050
    	return A061; } // AZBEANB2.2080
    public void setPaymentsBatchId( String _A061 ) { // AZBEANB2.2110
    	A061 = _A061; } // AZBEANB2.2260
    /** whether A061 changed since read from db */ // AZBEANB2.3060
    public boolean paymentsBatchIdChanged() { // AZBEANB2.3075
    	if ( SA061 == null ) return A061 != null; // AZBEANB2.3090
    	else return ! SA061.equals( A061 ); } // AZBEANB2.3105
    /** sql column name of A062 */ // AZBEANB2.3010
    public static final String snPaymentId = "paymentId"; // AZBEANB2.3025
    /** A062 */ // AZBEANB2.2020
    public String getPaymentId() { // AZBEANB2.2050
    	return A062; } // AZBEANB2.2080
    public void setPaymentId( String _A062 ) { // AZBEANB2.2110
    	A062 = _A062; } // AZBEANB2.2260
    /** whether A062 changed since read from db */ // AZBEANB2.3060
    public boolean paymentIdChanged() { // AZBEANB2.3075
    	if ( SA062 == null ) return A062 != null; // AZBEANB2.3090
    	else return ! SA062.equals( A062 ); } // AZBEANB2.3105
    /** sql column name of A063 */ // AZBEANB2.3010
    public static final String snCurrentCheckNumber = "currentCheckNumber"; // AZBEANB2.3025
    /** A063 */ // AZBEANB2.2020
    public String getCurrentCheckNumber() { // AZBEANB2.2050
    	return A063; } // AZBEANB2.2080
    public void setCurrentCheckNumber( String _A063 ) { // AZBEANB2.2110
    	A063 = _A063; } // AZBEANB2.2260
    /** whether A063 changed since read from db */ // AZBEANB2.3060
    public boolean currentCheckNumberChanged() { // AZBEANB2.3075
    	if ( SA063 == null ) return A063 != null; // AZBEANB2.3090
    	else return ! SA063.equals( A063 ); } // AZBEANB2.3105
    /** sql column name of A070 */ // AZBEANB2.3010
    public static final String snAlert1Label = "alert1Label"; // AZBEANB2.3025
    /** A070 */ // AZBEANB2.2020
    public String getAlert1Label() { // AZBEANB2.2050
    	return A070; } // AZBEANB2.2080
    public void setAlert1Label( String _A070 ) { // AZBEANB2.2110
    	A070 = _A070; } // AZBEANB2.2260
    /** whether A070 changed since read from db */ // AZBEANB2.3060
    public boolean alert1LabelChanged() { // AZBEANB2.3075
    	if ( SA070 == null ) return A070 != null; // AZBEANB2.3090
    	else return ! SA070.equals( A070 ); } // AZBEANB2.3105
    /** sql column name of A071 */ // AZBEANB2.3010
    public static final String snAlert2Label = "alert2Label"; // AZBEANB2.3025
    /** A071 */ // AZBEANB2.2020
    public String getAlert2Label() { // AZBEANB2.2050
    	return A071; } // AZBEANB2.2080
    public void setAlert2Label( String _A071 ) { // AZBEANB2.2110
    	A071 = _A071; } // AZBEANB2.2260
    /** whether A071 changed since read from db */ // AZBEANB2.3060
    public boolean alert2LabelChanged() { // AZBEANB2.3075
    	if ( SA071 == null ) return A071 != null; // AZBEANB2.3090
    	else return ! SA071.equals( A071 ); } // AZBEANB2.3105
    /** sql column name of A072 */ // AZBEANB2.3010
    public static final String snAlert3Label = "alert3Label"; // AZBEANB2.3025
    /** A072 */ // AZBEANB2.2020
    public String getAlert3Label() { // AZBEANB2.2050
    	return A072; } // AZBEANB2.2080
    public void setAlert3Label( String _A072 ) { // AZBEANB2.2110
    	A072 = _A072; } // AZBEANB2.2260
    /** whether A072 changed since read from db */ // AZBEANB2.3060
    public boolean alert3LabelChanged() { // AZBEANB2.3075
    	if ( SA072 == null ) return A072 != null; // AZBEANB2.3090
    	else return ! SA072.equals( A072 ); } // AZBEANB2.3105
    /** sql column name of A073 */ // AZBEANB2.3010
    public static final String snAlert1Message = "alert1Message"; // AZBEANB2.3025
    /** A073 */ // AZBEANB2.2020
    public String getAlert1Message() { // AZBEANB2.2050
    	return A073; } // AZBEANB2.2080
    public void setAlert1Message( String _A073 ) { // AZBEANB2.2110
    	A073 = _A073; } // AZBEANB2.2260
    /** whether A073 changed since read from db */ // AZBEANB2.3060
    public boolean alert1MessageChanged() { // AZBEANB2.3075
    	if ( SA073 == null ) return A073 != null; // AZBEANB2.3090
    	else return ! SA073.equals( A073 ); } // AZBEANB2.3105
    /** sql column name of A074 */ // AZBEANB2.3010
    public static final String snAlert2Message = "alert2Message"; // AZBEANB2.3025
    /** A074 */ // AZBEANB2.2020
    public String getAlert2Message() { // AZBEANB2.2050
    	return A074; } // AZBEANB2.2080
    public void setAlert2Message( String _A074 ) { // AZBEANB2.2110
    	A074 = _A074; } // AZBEANB2.2260
    /** whether A074 changed since read from db */ // AZBEANB2.3060
    public boolean alert2MessageChanged() { // AZBEANB2.3075
    	if ( SA074 == null ) return A074 != null; // AZBEANB2.3090
    	else return ! SA074.equals( A074 ); } // AZBEANB2.3105
    /** sql column name of A075 */ // AZBEANB2.3010
    public static final String snAlert3Message = "alert3Message"; // AZBEANB2.3025
    /** A075 */ // AZBEANB2.2020
    public String getAlert3Message() { // AZBEANB2.2050
    	return A075; } // AZBEANB2.2080
    public void setAlert3Message( String _A075 ) { // AZBEANB2.2110
    	A075 = _A075; } // AZBEANB2.2260
    /** whether A075 changed since read from db */ // AZBEANB2.3060
    public boolean alert3MessageChanged() { // AZBEANB2.3075
    	if ( SA075 == null ) return A075 != null; // AZBEANB2.3090
    	else return ! SA075.equals( A075 ); } // AZBEANB2.3105
    /** sql column name of A118 */ // AZBEANB2.3010
    public static final String snSiteId = "siteId"; // AZBEANB2.3025
    /** A118 */ // AZBEANB2.2020
    public String getSiteId() { // AZBEANB2.2050
    	return A118; } // AZBEANB2.2080
    public void setSiteId( String _A118 ) { // AZBEANB2.2110
    	A118 = _A118; } // AZBEANB2.2260
    /** whether A118 changed since read from db */ // AZBEANB2.3060
    public boolean siteIdChanged() { // AZBEANB2.3075
    	if ( SA118 == null ) return A118 != null; // AZBEANB2.3090
    	else return ! SA118.equals( A118 ); } // AZBEANB2.3105
    /** sql column name of A120 */ // AZBEANB2.3010
    public static final String snRevisedBy = "revisedBy"; // AZBEANB2.3025
    /** A120 */ // AZBEANB2.2020
    public String getRevisedBy() { // AZBEANB2.2050
    	return A120; } // AZBEANB2.2080
    public void setRevisedBy( String _A120 ) { // AZBEANB2.2110
    	A120 = _A120; } // AZBEANB2.2260
    /** whether A120 changed since read from db */ // AZBEANB2.3060
    public boolean revisedByChanged() { // AZBEANB2.3075
    	if ( SA120 == null ) return A120 != null; // AZBEANB2.3090
    	else return ! SA120.equals( A120 ); } // AZBEANB2.3105
    /** sql column name of C000 */ // AZBEANB2.3010
    public static final String snPersonId = "personId"; // AZBEANB2.3025
    /** C000 */ // AZBEANB2.2020
    public String getPersonId() { // AZBEANB2.2050
    	return C000; } // AZBEANB2.2080
    public void setPersonId( String _C000 ) { // AZBEANB2.2110
    	C000 = _C000; } // AZBEANB2.2260
    /** whether C000 changed since read from db */ // AZBEANB2.3060
    public boolean personIdChanged() { // AZBEANB2.3075
    	if ( SC000 == null ) return C000 != null; // AZBEANB2.3090
    	else return ! SC000.equals( C000 ); } // AZBEANB2.3105
    /** sql column name of N000 */ // AZBEANB2.3010
    public static final String snSetUpDate = "setUpDate"; // AZBEANB2.3025
    /** N000 */ // AZBEANB2.2020
    public java.sql.Date getSetUpDate() { // AZBEANB2.2050
    	return N000; } // AZBEANB2.2080
    public void setSetUpDate( java.sql.Date _N000 ) { // AZBEANB2.2110
    	N000 = _N000; } // AZBEANB2.2260
    /** whether N000 changed since read from db */ // AZBEANB2.3060
    public boolean setUpDateChanged() { // AZBEANB2.3075
    	if ( SN000 == null ) return N000 != null; // AZBEANB2.3090
    	else return ! SN000.equals( N000 ); } // AZBEANB2.3105
    /** sql column name of N001 */ // AZBEANB2.3010
    public static final String snHireDate = "hireDate"; // AZBEANB2.3025
    /** N001 */ // AZBEANB2.2020
    public java.sql.Date getHireDate() { // AZBEANB2.2050
    	return N001; } // AZBEANB2.2080
    public void setHireDate( java.sql.Date _N001 ) { // AZBEANB2.2110
    	N001 = _N001; } // AZBEANB2.2260
    /** whether N001 changed since read from db */ // AZBEANB2.3060
    public boolean hireDateChanged() { // AZBEANB2.3075
    	if ( SN001 == null ) return N001 != null; // AZBEANB2.3090
    	else return ! SN001.equals( N001 ); } // AZBEANB2.3105
    /** sql column name of N002 */ // AZBEANB2.3010
    public static final String snReviewDate = "reviewDate"; // AZBEANB2.3025
    /** N002 */ // AZBEANB2.2020
    public java.sql.Date getReviewDate() { // AZBEANB2.2050
    	return N002; } // AZBEANB2.2080
    public void setReviewDate( java.sql.Date _N002 ) { // AZBEANB2.2110
    	N002 = _N002; } // AZBEANB2.2260
    /** whether N002 changed since read from db */ // AZBEANB2.3060
    public boolean reviewDateChanged() { // AZBEANB2.3075
    	if ( SN002 == null ) return N002 != null; // AZBEANB2.3090
    	else return ! SN002.equals( N002 ); } // AZBEANB2.3105
    /** sql column name of N003 */ // AZBEANB2.3010
    public static final String snBirthDate = "birthDate"; // AZBEANB2.3025
    /** N003 */ // AZBEANB2.2020
    public java.sql.Date getBirthDate() { // AZBEANB2.2050
    	return N003; } // AZBEANB2.2080
    public void setBirthDate( java.sql.Date _N003 ) { // AZBEANB2.2110
    	N003 = _N003; } // AZBEANB2.2260
    /** whether N003 changed since read from db */ // AZBEANB2.3060
    public boolean birthDateChanged() { // AZBEANB2.3075
    	if ( SN003 == null ) return N003 != null; // AZBEANB2.3090
    	else return ! SN003.equals( N003 ); } // AZBEANB2.3105
    /** sql column name of N004 */ // AZBEANB2.3010
    public static final String snTerminationDate = "terminationDate"; // AZBEANB2.3025
    /** N004 */ // AZBEANB2.2020
    public java.sql.Date getTerminationDate() { // AZBEANB2.2050
    	return N004; } // AZBEANB2.2080
    public void setTerminationDate( java.sql.Date _N004 ) { // AZBEANB2.2110
    	N004 = _N004; } // AZBEANB2.2260
    /** whether N004 changed since read from db */ // AZBEANB2.3060
    public boolean terminationDateChanged() { // AZBEANB2.3075
    	if ( SN004 == null ) return N004 != null; // AZBEANB2.3090
    	else return ! SN004.equals( N004 ); } // AZBEANB2.3105
    /** sql column name of N005 */ // AZBEANB2.3010
    public static final String snIsShowWorkOrderMenu = "isShowWorkOrderMenu"; // AZBEANB2.3025
    /** N005 */ // AZBEANB2.2020
    public Boolean getIsShowWorkOrderMenu() { // AZBEANB2.2050
    	return N005; } // AZBEANB2.2080
    public void setIsShowWorkOrderMenu( Boolean _N005 ) { // AZBEANB2.2110
    	N005 = _N005; } // AZBEANB2.2260
    /** whether N005 changed since read from db */ // AZBEANB2.3060
    public boolean isShowWorkOrderMenuChanged() { // AZBEANB2.3075
    	if ( SN005 == null ) return N005 != null; // AZBEANB2.3090
    	else return ! SN005.equals( N005 ); } // AZBEANB2.3105
    /** sql column name of N006 */ // AZBEANB2.3010
    public static final String snCheckAmount = "checkAmount"; // AZBEANB2.3025
    /** N006 */ // AZBEANB2.2020
    public Double getCheckAmount() { // AZBEANB2.2050
    	return N006; } // AZBEANB2.2080
    public void setCheckAmount( Double _N006 ) { // AZBEANB2.2110
    	N006 = _N006; } // AZBEANB2.2260
    /** whether N006 changed since read from db */ // AZBEANB2.3060
    public boolean checkAmountChanged() { // AZBEANB2.3075
    	if ( SN006 == null ) return N006 != null; // AZBEANB2.3090
    	else return ! SN006.equals( N006 ); } // AZBEANB2.3105
    /** sql column name of N007 */ // AZBEANB2.3010
    public static final String snIsIncludeOnNotifications = "isIncludeOnNotifications"; // AZBEANB2.3025
    /** N007 */ // AZBEANB2.2020
    public Boolean getIsIncludeOnNotifications() { // AZBEANB2.2050
    	return N007; } // AZBEANB2.2080
    public void setIsIncludeOnNotifications( Boolean _N007 ) { // AZBEANB2.2110
    	N007 = _N007; } // AZBEANB2.2260
    /** whether N007 changed since read from db */ // AZBEANB2.3060
    public boolean isIncludeOnNotificationsChanged() { // AZBEANB2.3075
    	if ( SN007 == null ) return N007 != null; // AZBEANB2.3090
    	else return ! SN007.equals( N007 ); } // AZBEANB2.3105
    /** sql column name of N008 */ // AZBEANB2.3010
    public static final String snInvoiceDate = "invoiceDate"; // AZBEANB2.3025
    /** N008 */ // AZBEANB2.2020
    public java.sql.Date getInvoiceDate() { // AZBEANB2.2050
    	return N008; } // AZBEANB2.2080
    public void setInvoiceDate( java.sql.Date _N008 ) { // AZBEANB2.2110
    	N008 = _N008; } // AZBEANB2.2260
    /** whether N008 changed since read from db */ // AZBEANB2.3060
    public boolean invoiceDateChanged() { // AZBEANB2.3075
    	if ( SN008 == null ) return N008 != null; // AZBEANB2.3090
    	else return ! SN008.equals( N008 ); } // AZBEANB2.3105
    /** sql column name of N009 */ // AZBEANB2.3010
    public static final String snIsHideUserLogin = "isHideUserLogin"; // AZBEANB2.3025
    /** N009 */ // AZBEANB2.2020
    public Boolean getIsHideUserLogin() { // AZBEANB2.2050
    	return N009; } // AZBEANB2.2080
    public void setIsHideUserLogin( Boolean _N009 ) { // AZBEANB2.2110
    	N009 = _N009; } // AZBEANB2.2260
    /** whether N009 changed since read from db */ // AZBEANB2.3060
    public boolean isHideUserLoginChanged() { // AZBEANB2.3075
    	if ( SN009 == null ) return N009 != null; // AZBEANB2.3090
    	else return ! SN009.equals( N009 ); } // AZBEANB2.3105
    /** sql column name of N010 */ // AZBEANB2.3010
    public static final String snIsTurnOnActivityLog = "isTurnOnActivityLog"; // AZBEANB2.3025
    /** N010 */ // AZBEANB2.2020
    public Boolean getIsTurnOnActivityLog() { // AZBEANB2.2050
    	return N010; } // AZBEANB2.2080
    public void setIsTurnOnActivityLog( Boolean _N010 ) { // AZBEANB2.2110
    	N010 = _N010; } // AZBEANB2.2260
    /** whether N010 changed since read from db */ // AZBEANB2.3060
    public boolean isTurnOnActivityLogChanged() { // AZBEANB2.3075
    	if ( SN010 == null ) return N010 != null; // AZBEANB2.3090
    	else return ! SN010.equals( N010 ); } // AZBEANB2.3105
    /** sql column name of N011 */ // AZBEANB2.3010
    public static final String snIsAllowEmail = "isAllowEmail"; // AZBEANB2.3025
    /** N011 */ // AZBEANB2.2020
    public Boolean getIsAllowEmail() { // AZBEANB2.2050
    	return N011; } // AZBEANB2.2080
    public void setIsAllowEmail( Boolean _N011 ) { // AZBEANB2.2110
    	N011 = _N011; } // AZBEANB2.2260
    /** whether N011 changed since read from db */ // AZBEANB2.3060
    public boolean isAllowEmailChanged() { // AZBEANB2.3075
    	if ( SN011 == null ) return N011 != null; // AZBEANB2.3090
    	else return ! SN011.equals( N011 ); } // AZBEANB2.3105
    /** sql column name of N012 */ // AZBEANB2.3010
    public static final String snIsTrainingMode = "isTrainingMode"; // AZBEANB2.3025
    /** N012 */ // AZBEANB2.2020
    public Boolean getIsTrainingMode() { // AZBEANB2.2050
    	return N012; } // AZBEANB2.2080
    public void setIsTrainingMode( Boolean _N012 ) { // AZBEANB2.2110
    	N012 = _N012; } // AZBEANB2.2260
    /** whether N012 changed since read from db */ // AZBEANB2.3060
    public boolean isTrainingModeChanged() { // AZBEANB2.3075
    	if ( SN012 == null ) return N012 != null; // AZBEANB2.3090
    	else return ! SN012.equals( N012 ); } // AZBEANB2.3105
    /** sql column name of N013 */ // AZBEANB2.3010
    public static final String snIsAllowProductionRelease = "isAllowProductionRelease"; // AZBEANB2.3025
    /** N013 */ // AZBEANB2.2020
    public Boolean getIsAllowProductionRelease() { // AZBEANB2.2050
    	return N013; } // AZBEANB2.2080
    public void setIsAllowProductionRelease( Boolean _N013 ) { // AZBEANB2.2110
    	N013 = _N013; } // AZBEANB2.2260
    /** whether N013 changed since read from db */ // AZBEANB2.3060
    public boolean isAllowProductionReleaseChanged() { // AZBEANB2.3075
    	if ( SN013 == null ) return N013 != null; // AZBEANB2.3090
    	else return ! SN013.equals( N013 ); } // AZBEANB2.3105
    /** sql column name of N014 */ // AZBEANB2.3010
    public static final String snIsAllowQualityRelease = "isAllowQualityRelease"; // AZBEANB2.3025
    /** N014 */ // AZBEANB2.2020
    public Boolean getIsAllowQualityRelease() { // AZBEANB2.2050
    	return N014; } // AZBEANB2.2080
    public void setIsAllowQualityRelease( Boolean _N014 ) { // AZBEANB2.2110
    	N014 = _N014; } // AZBEANB2.2260
    /** whether N014 changed since read from db */ // AZBEANB2.3060
    public boolean isAllowQualityReleaseChanged() { // AZBEANB2.3075
    	if ( SN014 == null ) return N014 != null; // AZBEANB2.3090
    	else return ! SN014.equals( N014 ); } // AZBEANB2.3105
    /** sql column name of N015 */ // AZBEANB2.3010
    public static final String snIsCreateFolders = "isCreateFolders"; // AZBEANB2.3025
    /** N015 */ // AZBEANB2.2020
    public Boolean getIsCreateFolders() { // AZBEANB2.2050
    	return N015; } // AZBEANB2.2080
    public void setIsCreateFolders( Boolean _N015 ) { // AZBEANB2.2110
    	N015 = _N015; } // AZBEANB2.2260
    /** whether N015 changed since read from db */ // AZBEANB2.3060
    public boolean isCreateFoldersChanged() { // AZBEANB2.3075
    	if ( SN015 == null ) return N015 != null; // AZBEANB2.3090
    	else return ! SN015.equals( N015 ); } // AZBEANB2.3105
    /** sql column name of N016 */ // AZBEANB2.3010
    public static final String snIsAllowFrozenPlanEdit = "isAllowFrozenPlanEdit"; // AZBEANB2.3025
    /** N016 */ // AZBEANB2.2020
    public Boolean getIsAllowFrozenPlanEdit() { // AZBEANB2.2050
    	return N016; } // AZBEANB2.2080
    public void setIsAllowFrozenPlanEdit( Boolean _N016 ) { // AZBEANB2.2110
    	N016 = _N016; } // AZBEANB2.2260
    /** whether N016 changed since read from db */ // AZBEANB2.3060
    public boolean isAllowFrozenPlanEditChanged() { // AZBEANB2.3075
    	if ( SN016 == null ) return N016 != null; // AZBEANB2.3090
    	else return ! SN016.equals( N016 ); } // AZBEANB2.3105
    /** sql column name of N017 */ // AZBEANB2.3010
    public static final String snIsShowAdministrationMenu = "isShowAdministrationMenu"; // AZBEANB2.3025
    /** N017 */ // AZBEANB2.2020
    public Boolean getIsShowAdministrationMenu() { // AZBEANB2.2050
    	return N017; } // AZBEANB2.2080
    public void setIsShowAdministrationMenu( Boolean _N017 ) { // AZBEANB2.2110
    	N017 = _N017; } // AZBEANB2.2260
    /** whether N017 changed since read from db */ // AZBEANB2.3060
    public boolean isShowAdministrationMenuChanged() { // AZBEANB2.3075
    	if ( SN017 == null ) return N017 != null; // AZBEANB2.3090
    	else return ! SN017.equals( N017 ); } // AZBEANB2.3105
    /** sql column name of N018 */ // AZBEANB2.3010
    public static final String snExpirationDate = "expirationDate"; // AZBEANB2.3025
    /** N018 */ // AZBEANB2.2020
    public java.sql.Date getExpirationDate() { // AZBEANB2.2050
    	return N018; } // AZBEANB2.2080
    public void setExpirationDate( java.sql.Date _N018 ) { // AZBEANB2.2110
    	N018 = _N018; } // AZBEANB2.2260
    /** whether N018 changed since read from db */ // AZBEANB2.3060
    public boolean expirationDateChanged() { // AZBEANB2.3075
    	if ( SN018 == null ) return N018 != null; // AZBEANB2.3090
    	else return ! SN018.equals( N018 ); } // AZBEANB2.3105
    /** sql column name of N019 */ // AZBEANB2.3010
    public static final String snIsLevelIi = "isLevelIi"; // AZBEANB2.3025
    /** N019 */ // AZBEANB2.2020
    public Boolean getIsLevelIi() { // AZBEANB2.2050
    	return N019; } // AZBEANB2.2080
    public void setIsLevelIi( Boolean _N019 ) { // AZBEANB2.2110
    	N019 = _N019; } // AZBEANB2.2260
    /** whether N019 changed since read from db */ // AZBEANB2.3060
    public boolean isLevelIiChanged() { // AZBEANB2.3075
    	if ( SN019 == null ) return N019 != null; // AZBEANB2.3090
    	else return ! SN019.equals( N019 ); } // AZBEANB2.3105
    /** sql column name of N020 */ // AZBEANB2.3010
    public static final String snIsLevelIii = "isLevelIii"; // AZBEANB2.3025
    /** N020 */ // AZBEANB2.2020
    public Boolean getIsLevelIii() { // AZBEANB2.2050
    	return N020; } // AZBEANB2.2080
    public void setIsLevelIii( Boolean _N020 ) { // AZBEANB2.2110
    	N020 = _N020; } // AZBEANB2.2260
    /** whether N020 changed since read from db */ // AZBEANB2.3060
    public boolean isLevelIiiChanged() { // AZBEANB2.3075
    	if ( SN020 == null ) return N020 != null; // AZBEANB2.3090
    	else return ! SN020.equals( N020 ); } // AZBEANB2.3105
    /** sql column name of N021 */ // AZBEANB2.3010
    public static final String snIsShowRisePlanningMessages = "isShowRisePlanningMessages"; // AZBEANB2.3025
    /** N021 */ // AZBEANB2.2020
    public Boolean getIsShowRisePlanningMessages() { // AZBEANB2.2050
    	return N021; } // AZBEANB2.2080
    public void setIsShowRisePlanningMessages( Boolean _N021 ) { // AZBEANB2.2110
    	N021 = _N021; } // AZBEANB2.2260
    /** whether N021 changed since read from db */ // AZBEANB2.3060
    public boolean isShowRisePlanningMessagesChanged() { // AZBEANB2.3075
    	if ( SN021 == null ) return N021 != null; // AZBEANB2.3090
    	else return ! SN021.equals( N021 ); } // AZBEANB2.3105
    /** sql column name of N022 */ // AZBEANB2.3010
    public static final String snCostRate = "costRate"; // AZBEANB2.3025
    /** N022 */ // AZBEANB2.2020
    public Double getCostRate() { // AZBEANB2.2050
    	return N022; } // AZBEANB2.2080
    public void setCostRate( Double _N022 ) { // AZBEANB2.2110
    	N022 = _N022; } // AZBEANB2.2260
    /** whether N022 changed since read from db */ // AZBEANB2.3060
    public boolean costRateChanged() { // AZBEANB2.3075
    	if ( SN022 == null ) return N022 != null; // AZBEANB2.3090
    	else return ! SN022.equals( N022 ); } // AZBEANB2.3105
    /** sql column name of N023 */ // AZBEANB2.3010
    public static final String snBillingRate = "billingRate"; // AZBEANB2.3025
    /** N023 */ // AZBEANB2.2020
    public Double getBillingRate() { // AZBEANB2.2050
    	return N023; } // AZBEANB2.2080
    public void setBillingRate( Double _N023 ) { // AZBEANB2.2110
    	N023 = _N023; } // AZBEANB2.2260
    /** whether N023 changed since read from db */ // AZBEANB2.3060
    public boolean billingRateChanged() { // AZBEANB2.3075
    	if ( SN023 == null ) return N023 != null; // AZBEANB2.3090
    	else return ! SN023.equals( N023 ); } // AZBEANB2.3105
    /** sql column name of N024 */ // AZBEANB2.3010
    public static final String snIsUserLogin = "isUserLogin"; // AZBEANB2.3025
    /** N024 */ // AZBEANB2.2020
    public Boolean getIsUserLogin() { // AZBEANB2.2050
    	return N024; } // AZBEANB2.2080
    public void setIsUserLogin( Boolean _N024 ) { // AZBEANB2.2110
    	N024 = _N024; } // AZBEANB2.2260
    /** whether N024 changed since read from db */ // AZBEANB2.3060
    public boolean isUserLoginChanged() { // AZBEANB2.3075
    	if ( SN024 == null ) return N024 != null; // AZBEANB2.3090
    	else return ! SN024.equals( N024 ); } // AZBEANB2.3105
    /** sql column name of N025 */ // AZBEANB2.3010
    public static final String snIsAllowOutsideProcessRecei = "isAllowOutsideProcessRecei"; // AZBEANB2.3025
    /** N025 */ // AZBEANB2.2020
    public Boolean getIsAllowOutsideProcessRecei() { // AZBEANB2.2050
    	return N025; } // AZBEANB2.2080
    public void setIsAllowOutsideProcessRecei( Boolean _N025 ) { // AZBEANB2.2110
    	N025 = _N025; } // AZBEANB2.2260
    /** whether N025 changed since read from db */ // AZBEANB2.3060
    public boolean isAllowOutsideProcessReceiChanged() { // AZBEANB2.3075
    	if ( SN025 == null ) return N025 != null; // AZBEANB2.3090
    	else return ! SN025.equals( N025 ); } // AZBEANB2.3105
    /** sql column name of N026 */ // AZBEANB2.3010
    public static final String snClockInDateTime = "clockInDateTime"; // AZBEANB2.3025
    /** N026 */ // AZBEANB2.2020
    public java.sql.Timestamp getClockInDateTime() { // AZBEANB2.2050
    	return N026; } // AZBEANB2.2080
    public void setClockInDateTime( java.sql.Timestamp _N026 ) { // AZBEANB2.2110
    	N026 = _N026; } // AZBEANB2.2260
    /** whether N026 changed since read from db */ // AZBEANB2.3060
    public boolean clockInDateTimeChanged() { // AZBEANB2.3075
    	if ( SN026 == null ) return N026 != null; // AZBEANB2.3090
    	else return ! SN026.equals( N026 ); } // AZBEANB2.3105
    /** sql column name of N027 */ // AZBEANB2.3010
    public static final String snClockOutDateTime = "clockOutDateTime"; // AZBEANB2.3025
    /** N027 */ // AZBEANB2.2020
    public java.sql.Timestamp getClockOutDateTime() { // AZBEANB2.2050
    	return N027; } // AZBEANB2.2080
    public void setClockOutDateTime( java.sql.Timestamp _N027 ) { // AZBEANB2.2110
    	N027 = _N027; } // AZBEANB2.2260
    /** whether N027 changed since read from db */ // AZBEANB2.3060
    public boolean clockOutDateTimeChanged() { // AZBEANB2.3075
    	if ( SN027 == null ) return N027 != null; // AZBEANB2.3090
    	else return ! SN027.equals( N027 ); } // AZBEANB2.3105
    /** sql column name of N028 */ // AZBEANB2.3010
    public static final String snIsAllowEditSelected = "isAllowEditSelected"; // AZBEANB2.3025
    /** N028 */ // AZBEANB2.2020
    public Boolean getIsAllowEditSelected() { // AZBEANB2.2050
    	return N028; } // AZBEANB2.2080
    public void setIsAllowEditSelected( Boolean _N028 ) { // AZBEANB2.2110
    	N028 = _N028; } // AZBEANB2.2260
    /** whether N028 changed since read from db */ // AZBEANB2.3060
    public boolean isAllowEditSelectedChanged() { // AZBEANB2.3075
    	if ( SN028 == null ) return N028 != null; // AZBEANB2.3090
    	else return ! SN028.equals( N028 ); } // AZBEANB2.3105
    /** sql column name of N029 */ // AZBEANB2.3010
    public static final String snIsAllowDeleteSelected = "isAllowDeleteSelected"; // AZBEANB2.3025
    /** N029 */ // AZBEANB2.2020
    public Boolean getIsAllowDeleteSelected() { // AZBEANB2.2050
    	return N029; } // AZBEANB2.2080
    public void setIsAllowDeleteSelected( Boolean _N029 ) { // AZBEANB2.2110
    	N029 = _N029; } // AZBEANB2.2260
    /** whether N029 changed since read from db */ // AZBEANB2.3060
    public boolean isAllowDeleteSelectedChanged() { // AZBEANB2.3075
    	if ( SN029 == null ) return N029 != null; // AZBEANB2.3090
    	else return ! SN029.equals( N029 ); } // AZBEANB2.3105
    /** sql column name of N030 */ // AZBEANB2.3010
    public static final String snIsShowAccountingMenu = "isShowAccountingMenu"; // AZBEANB2.3025
    /** N030 */ // AZBEANB2.2020
    public Boolean getIsShowAccountingMenu() { // AZBEANB2.2050
    	return N030; } // AZBEANB2.2080
    public void setIsShowAccountingMenu( Boolean _N030 ) { // AZBEANB2.2110
    	N030 = _N030; } // AZBEANB2.2260
    /** whether N030 changed since read from db */ // AZBEANB2.3060
    public boolean isShowAccountingMenuChanged() { // AZBEANB2.3075
    	if ( SN030 == null ) return N030 != null; // AZBEANB2.3090
    	else return ! SN030.equals( N030 ); } // AZBEANB2.3105
    /** sql column name of N031 */ // AZBEANB2.3010
    public static final String snIsAllowKillLinkedRecords = "isAllowKillLinkedRecords"; // AZBEANB2.3025
    /** N031 */ // AZBEANB2.2020
    public Boolean getIsAllowKillLinkedRecords() { // AZBEANB2.2050
    	return N031; } // AZBEANB2.2080
    public void setIsAllowKillLinkedRecords( Boolean _N031 ) { // AZBEANB2.2110
    	N031 = _N031; } // AZBEANB2.2260
    /** whether N031 changed since read from db */ // AZBEANB2.3060
    public boolean isAllowKillLinkedRecordsChanged() { // AZBEANB2.3075
    	if ( SN031 == null ) return N031 != null; // AZBEANB2.3090
    	else return ! SN031.equals( N031 ); } // AZBEANB2.3105
    /** sql column name of N032 */ // AZBEANB2.3010
    public static final String snIsOldIsHidden = "isOldIsHidden"; // AZBEANB2.3025
    /** N032 */ // AZBEANB2.2020
    public Boolean getIsOldIsHidden() { // AZBEANB2.2050
    	return N032; } // AZBEANB2.2080
    public void setIsOldIsHidden( Boolean _N032 ) { // AZBEANB2.2110
    	N032 = _N032; } // AZBEANB2.2260
    /** whether N032 changed since read from db */ // AZBEANB2.3060
    public boolean isOldIsHiddenChanged() { // AZBEANB2.3075
    	if ( SN032 == null ) return N032 != null; // AZBEANB2.3090
    	else return ! SN032.equals( N032 ); } // AZBEANB2.3105
    /** sql column name of N033 */ // AZBEANB2.3010
    public static final String snIsShowEquipmentLoads = "isShowEquipmentLoads"; // AZBEANB2.3025
    /** N033 */ // AZBEANB2.2020
    public Boolean getIsShowEquipmentLoads() { // AZBEANB2.2050
    	return N033; } // AZBEANB2.2080
    public void setIsShowEquipmentLoads( Boolean _N033 ) { // AZBEANB2.2110
    	N033 = _N033; } // AZBEANB2.2260
    /** whether N033 changed since read from db */ // AZBEANB2.3060
    public boolean isShowEquipmentLoadsChanged() { // AZBEANB2.3075
    	if ( SN033 == null ) return N033 != null; // AZBEANB2.3090
    	else return ! SN033.equals( N033 ); } // AZBEANB2.3105
    /** sql column name of N034 */ // AZBEANB2.3010
    public static final String snIsAllowLookupEdit = "isAllowLookupEdit"; // AZBEANB2.3025
    /** N034 */ // AZBEANB2.2020
    public Boolean getIsAllowLookupEdit() { // AZBEANB2.2050
    	return N034; } // AZBEANB2.2080
    public void setIsAllowLookupEdit( Boolean _N034 ) { // AZBEANB2.2110
    	N034 = _N034; } // AZBEANB2.2260
    /** whether N034 changed since read from db */ // AZBEANB2.3060
    public boolean isAllowLookupEditChanged() { // AZBEANB2.3075
    	if ( SN034 == null ) return N034 != null; // AZBEANB2.3090
    	else return ! SN034.equals( N034 ); } // AZBEANB2.3105
    /** sql column name of N035 */ // AZBEANB2.3010
    public static final String snDirectExtension = "directExtension"; // AZBEANB2.3025
    /** N035 */ // AZBEANB2.2020
    public Integer getDirectExtension() { // AZBEANB2.2050
    	return N035; } // AZBEANB2.2080
    public void setDirectExtension( Integer _N035 ) { // AZBEANB2.2110
    	N035 = _N035; } // AZBEANB2.2260
    /** whether N035 changed since read from db */ // AZBEANB2.3060
    public boolean directExtensionChanged() { // AZBEANB2.3075
    	if ( SN035 == null ) return N035 != null; // AZBEANB2.3090
    	else return ! SN035.equals( N035 ); } // AZBEANB2.3105
    /** sql column name of N036 */ // AZBEANB2.3010
    public static final String snIsTempEmployee = "isTempEmployee"; // AZBEANB2.3025
    /** N036 */ // AZBEANB2.2020
    public Boolean getIsTempEmployee() { // AZBEANB2.2050
    	return N036; } // AZBEANB2.2080
    public void setIsTempEmployee( Boolean _N036 ) { // AZBEANB2.2110
    	N036 = _N036; } // AZBEANB2.2260
    /** whether N036 changed since read from db */ // AZBEANB2.3060
    public boolean isTempEmployeeChanged() { // AZBEANB2.3075
    	if ( SN036 == null ) return N036 != null; // AZBEANB2.3090
    	else return ! SN036.equals( N036 ); } // AZBEANB2.3105
    /** sql column name of N037 */ // AZBEANB2.3010
    public static final String snIsCustomerManager = "isCustomerManager"; // AZBEANB2.3025
    /** N037 */ // AZBEANB2.2020
    public Boolean getIsCustomerManager() { // AZBEANB2.2050
    	return N037; } // AZBEANB2.2080
    public void setIsCustomerManager( Boolean _N037 ) { // AZBEANB2.2110
    	N037 = _N037; } // AZBEANB2.2260
    /** whether N037 changed since read from db */ // AZBEANB2.3060
    public boolean isCustomerManagerChanged() { // AZBEANB2.3075
    	if ( SN037 == null ) return N037 != null; // AZBEANB2.3090
    	else return ! SN037.equals( N037 ); } // AZBEANB2.3105
    /** sql column name of N038 */ // AZBEANB2.3010
    public static final String snIsShowPaintShopMenu = "isShowPaintShopMenu"; // AZBEANB2.3025
    /** N038 */ // AZBEANB2.2020
    public Boolean getIsShowPaintShopMenu() { // AZBEANB2.2050
    	return N038; } // AZBEANB2.2080
    public void setIsShowPaintShopMenu( Boolean _N038 ) { // AZBEANB2.2110
    	N038 = _N038; } // AZBEANB2.2260
    /** whether N038 changed since read from db */ // AZBEANB2.3060
    public boolean isShowPaintShopMenuChanged() { // AZBEANB2.3075
    	if ( SN038 == null ) return N038 != null; // AZBEANB2.3090
    	else return ! SN038.equals( N038 ); } // AZBEANB2.3105
    /** sql column name of N039 */ // AZBEANB2.3010
    public static final String snIsShowInventoryMenu = "isShowInventoryMenu"; // AZBEANB2.3025
    /** N039 */ // AZBEANB2.2020
    public Boolean getIsShowInventoryMenu() { // AZBEANB2.2050
    	return N039; } // AZBEANB2.2080
    public void setIsShowInventoryMenu( Boolean _N039 ) { // AZBEANB2.2110
    	N039 = _N039; } // AZBEANB2.2260
    /** whether N039 changed since read from db */ // AZBEANB2.3060
    public boolean isShowInventoryMenuChanged() { // AZBEANB2.3075
    	if ( SN039 == null ) return N039 != null; // AZBEANB2.3090
    	else return ! SN039.equals( N039 ); } // AZBEANB2.3105
    /** sql column name of N040 */ // AZBEANB2.3010
    public static final String snIsOnsite = "isOnsite"; // AZBEANB2.3025
    /** N040 */ // AZBEANB2.2020
    public Boolean getIsOnsite() { // AZBEANB2.2050
    	return N040; } // AZBEANB2.2080
    public void setIsOnsite( Boolean _N040 ) { // AZBEANB2.2110
    	N040 = _N040; } // AZBEANB2.2260
    /** whether N040 changed since read from db */ // AZBEANB2.3060
    public boolean isOnsiteChanged() { // AZBEANB2.3075
    	if ( SN040 == null ) return N040 != null; // AZBEANB2.3090
    	else return ! SN040.equals( N040 ); } // AZBEANB2.3105
    /** sql column name of N041 */ // AZBEANB2.3010
    public static final String snIsClockedOnJob = "isClockedOnJob"; // AZBEANB2.3025
    /** N041 */ // AZBEANB2.2020
    public Boolean getIsClockedOnJob() { // AZBEANB2.2050
    	return N041; } // AZBEANB2.2080
    public void setIsClockedOnJob( Boolean _N041 ) { // AZBEANB2.2110
    	N041 = _N041; } // AZBEANB2.2260
    /** whether N041 changed since read from db */ // AZBEANB2.3060
    public boolean isClockedOnJobChanged() { // AZBEANB2.3075
    	if ( SN041 == null ) return N041 != null; // AZBEANB2.3090
    	else return ! SN041.equals( N041 ); } // AZBEANB2.3105
    /** sql column name of N042 */ // AZBEANB2.3010
    public static final String snIsShowLogin = "isShowLogin"; // AZBEANB2.3025
    /** N042 */ // AZBEANB2.2020
    public Boolean getIsShowLogin() { // AZBEANB2.2050
    	return N042; } // AZBEANB2.2080
    public void setIsShowLogin( Boolean _N042 ) { // AZBEANB2.2110
    	N042 = _N042; } // AZBEANB2.2260
    /** whether N042 changed since read from db */ // AZBEANB2.3060
    public boolean isShowLoginChanged() { // AZBEANB2.3075
    	if ( SN042 == null ) return N042 != null; // AZBEANB2.3090
    	else return ! SN042.equals( N042 ); } // AZBEANB2.3105
    /** sql column name of N043 */ // AZBEANB2.3010
    public static final String snIsShowBillingMenu = "isShowBillingMenu"; // AZBEANB2.3025
    /** N043 */ // AZBEANB2.2020
    public Boolean getIsShowBillingMenu() { // AZBEANB2.2050
    	return N043; } // AZBEANB2.2080
    public void setIsShowBillingMenu( Boolean _N043 ) { // AZBEANB2.2110
    	N043 = _N043; } // AZBEANB2.2260
    /** whether N043 changed since read from db */ // AZBEANB2.3060
    public boolean isShowBillingMenuChanged() { // AZBEANB2.3075
    	if ( SN043 == null ) return N043 != null; // AZBEANB2.3090
    	else return ! SN043.equals( N043 ); } // AZBEANB2.3105
    /** sql column name of N044 */ // AZBEANB2.3010
    public static final String snIsControlledUnclassifiedInformation = "isControlledUnclassifiedInformation"; // AZBEANB2.3025
    /** N044 */ // AZBEANB2.2020
    public Boolean getIsControlledUnclassifiedInformation() { // AZBEANB2.2050
    	return N044; } // AZBEANB2.2080
    public void setIsControlledUnclassifiedInformation( Boolean _N044 ) { // AZBEANB2.2110
    	N044 = _N044; } // AZBEANB2.2260
    /** whether N044 changed since read from db */ // AZBEANB2.3060
    public boolean isControlledUnclassifiedInformationChanged() { // AZBEANB2.3075
    	if ( SN044 == null ) return N044 != null; // AZBEANB2.3090
    	else return ! SN044.equals( N044 ); } // AZBEANB2.3105
    /** sql column name of N045 */ // AZBEANB2.3010
    public static final String snIsItar = "isItar"; // AZBEANB2.3025
    /** N045 */ // AZBEANB2.2020
    public Boolean getIsItar() { // AZBEANB2.2050
    	return N045; } // AZBEANB2.2080
    public void setIsItar( Boolean _N045 ) { // AZBEANB2.2110
    	N045 = _N045; } // AZBEANB2.2260
    /** whether N045 changed since read from db */ // AZBEANB2.3060
    public boolean isItarChanged() { // AZBEANB2.3075
    	if ( SN045 == null ) return N045 != null; // AZBEANB2.3090
    	else return ! SN045.equals( N045 ); } // AZBEANB2.3105
    /** sql column name of N046 */ // AZBEANB2.3010
    public static final String snIsHideMenu = "isHideMenu"; // AZBEANB2.3025
    /** N046 */ // AZBEANB2.2020
    public Boolean getIsHideMenu() { // AZBEANB2.2050
    	return N046; } // AZBEANB2.2080
    public void setIsHideMenu( Boolean _N046 ) { // AZBEANB2.2110
    	N046 = _N046; } // AZBEANB2.2260
    /** whether N046 changed since read from db */ // AZBEANB2.3060
    public boolean isHideMenuChanged() { // AZBEANB2.3075
    	if ( SN046 == null ) return N046 != null; // AZBEANB2.3090
    	else return ! SN046.equals( N046 ); } // AZBEANB2.3105
    /** sql column name of N047 */ // AZBEANB2.3010
    public static final String snIsAutoLogOnToArea = "isAutoLogOnToArea"; // AZBEANB2.3025
    /** N047 */ // AZBEANB2.2020
    public Boolean getIsAutoLogOnToArea() { // AZBEANB2.2050
    	return N047; } // AZBEANB2.2080
    public void setIsAutoLogOnToArea( Boolean _N047 ) { // AZBEANB2.2110
    	N047 = _N047; } // AZBEANB2.2260
    /** whether N047 changed since read from db */ // AZBEANB2.3060
    public boolean isAutoLogOnToAreaChanged() { // AZBEANB2.3075
    	if ( SN047 == null ) return N047 != null; // AZBEANB2.3090
    	else return ! SN047.equals( N047 ); } // AZBEANB2.3105
    /** sql column name of N048 */ // AZBEANB2.3010
    public static final String snIsAllowPlanningAtOrderEntry = "isAllowPlanningAtOrderEntry"; // AZBEANB2.3025
    /** N048 */ // AZBEANB2.2020
    public Boolean getIsAllowPlanningAtOrderEntry() { // AZBEANB2.2050
    	return N048; } // AZBEANB2.2080
    public void setIsAllowPlanningAtOrderEntry( Boolean _N048 ) { // AZBEANB2.2110
    	N048 = _N048; } // AZBEANB2.2260
    /** whether N048 changed since read from db */ // AZBEANB2.3060
    public boolean isAllowPlanningAtOrderEntryChanged() { // AZBEANB2.3075
    	if ( SN048 == null ) return N048 != null; // AZBEANB2.3090
    	else return ! SN048.equals( N048 ); } // AZBEANB2.3105
    /** sql column name of N049 */ // AZBEANB2.3010
    public static final String snIsAllowOnlyPrintersInUserList = "isAllowOnlyPrintersInUserList"; // AZBEANB2.3025
    /** N049 */ // AZBEANB2.2020
    public Boolean getIsAllowOnlyPrintersInUserList() { // AZBEANB2.2050
    	return N049; } // AZBEANB2.2080
    public void setIsAllowOnlyPrintersInUserList( Boolean _N049 ) { // AZBEANB2.2110
    	N049 = _N049; } // AZBEANB2.2260
    /** whether N049 changed since read from db */ // AZBEANB2.3060
    public boolean isAllowOnlyPrintersInUserListChanged() { // AZBEANB2.3075
    	if ( SN049 == null ) return N049 != null; // AZBEANB2.3090
    	else return ! SN049.equals( N049 ); } // AZBEANB2.3105
    /** sql column name of N050 */ // AZBEANB2.3010
    public static final String snIsOkToChangeSite = "isOkToChangeSite"; // AZBEANB2.3025
    /** N050 */ // AZBEANB2.2020
    public Boolean getIsOkToChangeSite() { // AZBEANB2.2050
    	return N050; } // AZBEANB2.2080
    public void setIsOkToChangeSite( Boolean _N050 ) { // AZBEANB2.2110
    	N050 = _N050; } // AZBEANB2.2260
    /** whether N050 changed since read from db */ // AZBEANB2.3060
    public boolean isOkToChangeSiteChanged() { // AZBEANB2.3075
    	if ( SN050 == null ) return N050 != null; // AZBEANB2.3090
    	else return ! SN050.equals( N050 ); } // AZBEANB2.3105
    /** sql column name of N051 */ // AZBEANB2.3010
    public static final String snIsOperator = "isOperator"; // AZBEANB2.3025
    /** N051 */ // AZBEANB2.2020
    public Boolean getIsOperator() { // AZBEANB2.2050
    	return N051; } // AZBEANB2.2080
    public void setIsOperator( Boolean _N051 ) { // AZBEANB2.2110
    	N051 = _N051; } // AZBEANB2.2260
    /** whether N051 changed since read from db */ // AZBEANB2.3060
    public boolean isOperatorChanged() { // AZBEANB2.3075
    	if ( SN051 == null ) return N051 != null; // AZBEANB2.3090
    	else return ! SN051.equals( N051 ); } // AZBEANB2.3105
    /** sql column name of N052 */ // AZBEANB2.3010
    public static final String snIsTrackTime = "isTrackTime"; // AZBEANB2.3025
    /** N052 */ // AZBEANB2.2020
    public Boolean getIsTrackTime() { // AZBEANB2.2050
    	return N052; } // AZBEANB2.2080
    public void setIsTrackTime( Boolean _N052 ) { // AZBEANB2.2110
    	N052 = _N052; } // AZBEANB2.2260
    /** whether N052 changed since read from db */ // AZBEANB2.3060
    public boolean isTrackTimeChanged() { // AZBEANB2.3075
    	if ( SN052 == null ) return N052 != null; // AZBEANB2.3090
    	else return ! SN052.equals( N052 ); } // AZBEANB2.3105
    /** sql column name of N053 */ // AZBEANB2.3010
    public static final String snDetailsPerDay = "detailsPerDay"; // AZBEANB2.3025
    /** N053 */ // AZBEANB2.2020
    public Integer getDetailsPerDay() { // AZBEANB2.2050
    	return N053; } // AZBEANB2.2080
    public void setDetailsPerDay( Integer _N053 ) { // AZBEANB2.2110
    	N053 = _N053; } // AZBEANB2.2260
    /** whether N053 changed since read from db */ // AZBEANB2.3060
    public boolean detailsPerDayChanged() { // AZBEANB2.3075
    	if ( SN053 == null ) return N053 != null; // AZBEANB2.3090
    	else return ! SN053.equals( N053 ); } // AZBEANB2.3105
    /** sql column name of N054 */ // AZBEANB2.3010
    public static final String snLaborAllocationRate = "laborAllocationRate"; // AZBEANB2.3025
    /** N054 */ // AZBEANB2.2020
    public Double getLaborAllocationRate() { // AZBEANB2.2050
    	return N054; } // AZBEANB2.2080
    public void setLaborAllocationRate( Double _N054 ) { // AZBEANB2.2110
    	N054 = _N054; } // AZBEANB2.2260
    /** whether N054 changed since read from db */ // AZBEANB2.3060
    public boolean laborAllocationRateChanged() { // AZBEANB2.3075
    	if ( SN054 == null ) return N054 != null; // AZBEANB2.3090
    	else return ! SN054.equals( N054 ); } // AZBEANB2.3105
    /** sql column name of N056 */ // AZBEANB2.3010
    public static final String snIsAlert1List = "isAlert1List"; // AZBEANB2.3025
    /** N056 */ // AZBEANB2.2020
    public Boolean getIsAlert1List() { // AZBEANB2.2050
    	return N056; } // AZBEANB2.2080
    public void setIsAlert1List( Boolean _N056 ) { // AZBEANB2.2110
    	N056 = _N056; } // AZBEANB2.2260
    /** whether N056 changed since read from db */ // AZBEANB2.3060
    public boolean isAlert1ListChanged() { // AZBEANB2.3075
    	if ( SN056 == null ) return N056 != null; // AZBEANB2.3090
    	else return ! SN056.equals( N056 ); } // AZBEANB2.3105
    /** sql column name of N057 */ // AZBEANB2.3010
    public static final String snIsAlert2List = "isAlert2List"; // AZBEANB2.3025
    /** N057 */ // AZBEANB2.2020
    public Boolean getIsAlert2List() { // AZBEANB2.2050
    	return N057; } // AZBEANB2.2080
    public void setIsAlert2List( Boolean _N057 ) { // AZBEANB2.2110
    	N057 = _N057; } // AZBEANB2.2260
    /** whether N057 changed since read from db */ // AZBEANB2.3060
    public boolean isAlert2ListChanged() { // AZBEANB2.3075
    	if ( SN057 == null ) return N057 != null; // AZBEANB2.3090
    	else return ! SN057.equals( N057 ); } // AZBEANB2.3105
    /** sql column name of N058 */ // AZBEANB2.3010
    public static final String snIsAlert3List = "isAlert3List"; // AZBEANB2.3025
    /** N058 */ // AZBEANB2.2020
    public Boolean getIsAlert3List() { // AZBEANB2.2050
    	return N058; } // AZBEANB2.2080
    public void setIsAlert3List( Boolean _N058 ) { // AZBEANB2.2110
    	N058 = _N058; } // AZBEANB2.2260
    /** whether N058 changed since read from db */ // AZBEANB2.3060
    public boolean isAlert3ListChanged() { // AZBEANB2.3075
    	if ( SN058 == null ) return N058 != null; // AZBEANB2.3090
    	else return ! SN058.equals( N058 ); } // AZBEANB2.3105
    /** sql column name of N059 */ // AZBEANB2.3010
    public static final String snCurrentPayDate = "currentPayDate"; // AZBEANB2.3025
    /** N059 */ // AZBEANB2.2020
    public java.sql.Date getCurrentPayDate() { // AZBEANB2.2050
    	return N059; } // AZBEANB2.2080
    public void setCurrentPayDate( java.sql.Date _N059 ) { // AZBEANB2.2110
    	N059 = _N059; } // AZBEANB2.2260
    /** whether N059 changed since read from db */ // AZBEANB2.3060
    public boolean currentPayDateChanged() { // AZBEANB2.3075
    	if ( SN059 == null ) return N059 != null; // AZBEANB2.3090
    	else return ! SN059.equals( N059 ); } // AZBEANB2.3105
    /** sql column name of N060 */ // AZBEANB2.3010
    public static final String snIsMayChangeIndex = "isMayChangeIndex"; // AZBEANB2.3025
    /** N060 */ // AZBEANB2.2020
    public Boolean getIsMayChangeIndex() { // AZBEANB2.2050
    	return N060; } // AZBEANB2.2080
    public void setIsMayChangeIndex( Boolean _N060 ) { // AZBEANB2.2110
    	N060 = _N060; } // AZBEANB2.2260
    /** whether N060 changed since read from db */ // AZBEANB2.3060
    public boolean isMayChangeIndexChanged() { // AZBEANB2.3075
    	if ( SN060 == null ) return N060 != null; // AZBEANB2.3090
    	else return ! SN060.equals( N060 ); } // AZBEANB2.3105
    /** sql column name of N061 */ // AZBEANB2.3010
    public static final String snIsMayFindLinks = "isMayFindLinks"; // AZBEANB2.3025
    /** N061 */ // AZBEANB2.2020
    public Boolean getIsMayFindLinks() { // AZBEANB2.2050
    	return N061; } // AZBEANB2.2080
    public void setIsMayFindLinks( Boolean _N061 ) { // AZBEANB2.2110
    	N061 = _N061; } // AZBEANB2.2260
    /** whether N061 changed since read from db */ // AZBEANB2.3060
    public boolean isMayFindLinksChanged() { // AZBEANB2.3075
    	if ( SN061 == null ) return N061 != null; // AZBEANB2.3090
    	else return ! SN061.equals( N061 ); } // AZBEANB2.3105
    /** sql column name of N062 */ // AZBEANB2.3010
    public static final String snIsMayHideRecords = "isMayHideRecords"; // AZBEANB2.3025
    /** N062 */ // AZBEANB2.2020
    public Boolean getIsMayHideRecords() { // AZBEANB2.2050
    	return N062; } // AZBEANB2.2080
    public void setIsMayHideRecords( Boolean _N062 ) { // AZBEANB2.2110
    	N062 = _N062; } // AZBEANB2.2260
    /** whether N062 changed since read from db */ // AZBEANB2.3060
    public boolean isMayHideRecordsChanged() { // AZBEANB2.3075
    	if ( SN062 == null ) return N062 != null; // AZBEANB2.3090
    	else return ! SN062.equals( N062 ); } // AZBEANB2.3105
    /** sql column name of N063 */ // AZBEANB2.3010
    public static final String snIsMayRevealRecords = "isMayRevealRecords"; // AZBEANB2.3025
    /** N063 */ // AZBEANB2.2020
    public Boolean getIsMayRevealRecords() { // AZBEANB2.2050
    	return N063; } // AZBEANB2.2080
    public void setIsMayRevealRecords( Boolean _N063 ) { // AZBEANB2.2110
    	N063 = _N063; } // AZBEANB2.2260
    /** whether N063 changed since read from db */ // AZBEANB2.3060
    public boolean isMayRevealRecordsChanged() { // AZBEANB2.3075
    	if ( SN063 == null ) return N063 != null; // AZBEANB2.3090
    	else return ! SN063.equals( N063 ); } // AZBEANB2.3105
    /** sql column name of N064 */ // AZBEANB2.3010
    public static final String snIsMayDumpToExcel = "isMayDumpToExcel"; // AZBEANB2.3025
    /** N064 */ // AZBEANB2.2020
    public Boolean getIsMayDumpToExcel() { // AZBEANB2.2050
    	return N064; } // AZBEANB2.2080
    public void setIsMayDumpToExcel( Boolean _N064 ) { // AZBEANB2.2110
    	N064 = _N064; } // AZBEANB2.2260
    /** whether N064 changed since read from db */ // AZBEANB2.3060
    public boolean isMayDumpToExcelChanged() { // AZBEANB2.3075
    	if ( SN064 == null ) return N064 != null; // AZBEANB2.3090
    	else return ! SN064.equals( N064 ); } // AZBEANB2.3105
    /** sql column name of N065 */ // AZBEANB2.3010
    public static final String snIsMayAccessSettings = "isMayAccessSettings"; // AZBEANB2.3025
    /** N065 */ // AZBEANB2.2020
    public Boolean getIsMayAccessSettings() { // AZBEANB2.2050
    	return N065; } // AZBEANB2.2080
    public void setIsMayAccessSettings( Boolean _N065 ) { // AZBEANB2.2110
    	N065 = _N065; } // AZBEANB2.2260
    /** whether N065 changed since read from db */ // AZBEANB2.3060
    public boolean isMayAccessSettingsChanged() { // AZBEANB2.3075
    	if ( SN065 == null ) return N065 != null; // AZBEANB2.3090
    	else return ! SN065.equals( N065 ); } // AZBEANB2.3105
    /** sql column name of N068 */ // AZBEANB2.3010
    public static final String snIsMayAccessFileNotes = "isMayAccessFileNotes"; // AZBEANB2.3025
    /** N068 */ // AZBEANB2.2020
    public Boolean getIsMayAccessFileNotes() { // AZBEANB2.2050
    	return N068; } // AZBEANB2.2080
    public void setIsMayAccessFileNotes( Boolean _N068 ) { // AZBEANB2.2110
    	N068 = _N068; } // AZBEANB2.2260
    /** whether N068 changed since read from db */ // AZBEANB2.3060
    public boolean isMayAccessFileNotesChanged() { // AZBEANB2.3075
    	if ( SN068 == null ) return N068 != null; // AZBEANB2.3090
    	else return ! SN068.equals( N068 ); } // AZBEANB2.3105
    /** sql column name of N069 */ // AZBEANB2.3010
    public static final String snIsMayUseEntireIndex = "isMayUseEntireIndex"; // AZBEANB2.3025
    /** N069 */ // AZBEANB2.2020
    public Boolean getIsMayUseEntireIndex() { // AZBEANB2.2050
    	return N069; } // AZBEANB2.2080
    public void setIsMayUseEntireIndex( Boolean _N069 ) { // AZBEANB2.2110
    	N069 = _N069; } // AZBEANB2.2260
    /** whether N069 changed since read from db */ // AZBEANB2.3060
    public boolean isMayUseEntireIndexChanged() { // AZBEANB2.3075
    	if ( SN069 == null ) return N069 != null; // AZBEANB2.3090
    	else return ! SN069.equals( N069 ); } // AZBEANB2.3105
    /** sql column name of N070 */ // AZBEANB2.3010
    public static final String snIsMayLockALayout = "isMayLockALayout"; // AZBEANB2.3025
    /** N070 */ // AZBEANB2.2020
    public Boolean getIsMayLockALayout() { // AZBEANB2.2050
    	return N070; } // AZBEANB2.2080
    public void setIsMayLockALayout( Boolean _N070 ) { // AZBEANB2.2110
    	N070 = _N070; } // AZBEANB2.2260
    /** whether N070 changed since read from db */ // AZBEANB2.3060
    public boolean isMayLockALayoutChanged() { // AZBEANB2.3075
    	if ( SN070 == null ) return N070 != null; // AZBEANB2.3090
    	else return ! SN070.equals( N070 ); } // AZBEANB2.3105
    /** sql column name of N071 */ // AZBEANB2.3010
    public static final String snIsMayImportCSV = "isMayImportCSV"; // AZBEANB2.3025
    /** N071 */ // AZBEANB2.2020
    public Boolean getIsMayImportCSV() { // AZBEANB2.2050
    	return N071; } // AZBEANB2.2080
    public void setIsMayImportCSV( Boolean _N071 ) { // AZBEANB2.2110
    	N071 = _N071; } // AZBEANB2.2260
    /** whether N071 changed since read from db */ // AZBEANB2.3060
    public boolean isMayImportCSVChanged() { // AZBEANB2.3075
    	if ( SN071 == null ) return N071 != null; // AZBEANB2.3090
    	else return ! SN071.equals( N071 ); } // AZBEANB2.3105
    /** sql column name of N073 */ // AZBEANB2.3010
    public static final String snIsReviewRequired = "isReviewRequired"; // AZBEANB2.3025
    /** N073 */ // AZBEANB2.2020
    public Boolean getIsReviewRequired() { // AZBEANB2.2050
    	return N073; } // AZBEANB2.2080
    public void setIsReviewRequired( Boolean _N073 ) { // AZBEANB2.2110
    	N073 = _N073; } // AZBEANB2.2260
    /** whether N073 changed since read from db */ // AZBEANB2.3060
    public boolean isReviewRequiredChanged() { // AZBEANB2.3075
    	if ( SN073 == null ) return N073 != null; // AZBEANB2.3090
    	else return ! SN073.equals( N073 ); } // AZBEANB2.3105
    /** sql column name of N074 */ // AZBEANB2.3010
    public static final String snIsOk = "isOk"; // AZBEANB2.3025
    /** N074 */ // AZBEANB2.2020
    public Boolean getIsOk() { // AZBEANB2.2050
    	return N074; } // AZBEANB2.2080
    public void setIsOk( Boolean _N074 ) { // AZBEANB2.2110
    	N074 = _N074; } // AZBEANB2.2260
    /** whether N074 changed since read from db */ // AZBEANB2.3060
    public boolean isOkChanged() { // AZBEANB2.3075
    	if ( SN074 == null ) return N074 != null; // AZBEANB2.3090
    	else return ! SN074.equals( N074 ); } // AZBEANB2.3105
    /** sql column name of N075 */ // AZBEANB2.3010
    public static final String snIsLockAccess = "isLockAccess"; // AZBEANB2.3025
    /** N075 */ // AZBEANB2.2020
    public Boolean getIsLockAccess() { // AZBEANB2.2050
    	return N075; } // AZBEANB2.2080
    public void setIsLockAccess( Boolean _N075 ) { // AZBEANB2.2110
    	N075 = _N075; } // AZBEANB2.2260
    /** whether N075 changed since read from db */ // AZBEANB2.3060
    public boolean isLockAccessChanged() { // AZBEANB2.3075
    	if ( SN075 == null ) return N075 != null; // AZBEANB2.3090
    	else return ! SN075.equals( N075 ); } // AZBEANB2.3105
    /** sql column name of N076 */ // AZBEANB2.3010
    public static final String snIsHidden = "isHidden"; // AZBEANB2.3025
    /** N076 */ // AZBEANB2.2020
    public Boolean getIsHidden() { // AZBEANB2.2050
    	return N076; } // AZBEANB2.2080
    public void setIsHidden( Boolean _N076 ) { // AZBEANB2.2110
    	N076 = _N076; } // AZBEANB2.2260
    /** whether N076 changed since read from db */ // AZBEANB2.3060
    public boolean isHiddenChanged() { // AZBEANB2.3075
    	if ( SN076 == null ) return N076 != null; // AZBEANB2.3090
    	else return ! SN076.equals( N076 ); } // AZBEANB2.3105
    /** sql column name of N077 */ // AZBEANB2.3010
    public static final String snIsSelectTick = "isSelectTick"; // AZBEANB2.3025
    /** N077 */ // AZBEANB2.2020
    public Boolean getIsSelectTick() { // AZBEANB2.2050
    	return N077; } // AZBEANB2.2080
    public void setIsSelectTick( Boolean _N077 ) { // AZBEANB2.2110
    	N077 = _N077; } // AZBEANB2.2260
    /** whether N077 changed since read from db */ // AZBEANB2.3060
    public boolean isSelectTickChanged() { // AZBEANB2.3075
    	if ( SN077 == null ) return N077 != null; // AZBEANB2.3090
    	else return ! SN077.equals( N077 ); } // AZBEANB2.3105
    /** sql column name of N078 */ // AZBEANB2.3010
    public static final String snIsSelectFlag = "isSelectFlag"; // AZBEANB2.3025
    /** N078 */ // AZBEANB2.2020
    public Boolean getIsSelectFlag() { // AZBEANB2.2050
    	return N078; } // AZBEANB2.2080
    public void setIsSelectFlag( Boolean _N078 ) { // AZBEANB2.2110
    	N078 = _N078; } // AZBEANB2.2260
    /** whether N078 changed since read from db */ // AZBEANB2.3060
    public boolean isSelectFlagChanged() { // AZBEANB2.3075
    	if ( SN078 == null ) return N078 != null; // AZBEANB2.3090
    	else return ! SN078.equals( N078 ); } // AZBEANB2.3105
    /** sql column name of N079 */ // AZBEANB2.3010
    public static final String snRevisedTime = "revisedTime"; // AZBEANB2.3025
    /** N079 */ // AZBEANB2.2020
    public Double getRevisedTime() { // AZBEANB2.2050
    	return N079; } // AZBEANB2.2080
    public void setRevisedTime( Double _N079 ) { // AZBEANB2.2110
    	N079 = _N079; } // AZBEANB2.2260
    /** whether N079 changed since read from db */ // AZBEANB2.3060
    public boolean revisedTimeChanged() { // AZBEANB2.3075
    	if ( SN079 == null ) return N079 != null; // AZBEANB2.3090
    	else return ! SN079.equals( N079 ); } // AZBEANB2.3105
    /** sql column name of N080 */ // AZBEANB2.3010
    public static final String snRevisedDate = "revisedDate"; // AZBEANB2.3025
    /** N080 */ // AZBEANB2.2020
    public java.sql.Date getRevisedDate() { // AZBEANB2.2050
    	return N080; } // AZBEANB2.2080
    public void setRevisedDate( java.sql.Date _N080 ) { // AZBEANB2.2110
    	N080 = _N080; } // AZBEANB2.2260
    /** whether N080 changed since read from db */ // AZBEANB2.3060
    public boolean revisedDateChanged() { // AZBEANB2.3075
    	if ( SN080 == null ) return N080 != null; // AZBEANB2.3090
    	else return ! SN080.equals( N080 ); } // AZBEANB2.3105
    // AZBEAN03 Main Method // AZBEAN03.1025
    // main class  This code is executed when this class is instantiated // AZBEAN03.1040
    /** hrPerson */ // AZBEAN03.1055
    public beanHR7020() { // AZBEAN03.1070
    	reindex(); } // AZBEAN03.1085
    /** hrPerson */ // AZBEAN03.1100
    public beanHR7020( String r_key0 ) { // AZBEAN03.1135
    	readData( r_key0, true ); reindex(); } // AZBEAN03.1170
     // AZBEANF1 Data Read// AZBEANF1.1110
    public boolean read( String conditions ) { // AZBEANF1.1130
    	try { // AZBEANF1.1145
    		ResultSet rsData = Global.executeQuery( "SELECT  personId  FROM aphrPerson WHERE "+conditions ); // AZBEANF1.1190
    		if ( rsData == null ) { padData(); return false; } // AZBEANF1.1205
    		currentKey = 0; rsData.beforeFirst(); selectedKeys.clear(); // AZBEANF1.1220
    		while ( rsData.next() ) { // AZBEANF1.1235
    			varArray<String> key = new varArray<>(); // AZBEANF1.1250
    			key.add( rsData.getString( "personId" ) ); // AZBEANF1.1270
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
    public boolean readData( String r_key0 ) { // AZBEANF1.1455
    	return readData( r_key0, false ); } // AZBEANF1.1490
    public boolean readData( String r_key0, boolean copy ) { // AZBEANF1.1530
    	if ( r_key0 == null || r_key0.isEmpty() ) { currentKey = 0; selectedKeys.clear(); padData(); return false; } // AZBEANF1.1550
    	try { // AZBEANF1.1565
    		ResultSet rsData = Global.executeQuery( "SELECT  personId  FROM aphrPerson WHERE  personId = '"+r_key0 + "' " ); // AZBEANF1.1640
    		currentKey = 0; rsData.first(); selectedKeys.clear(); // AZBEANF1.1655
    		varArray<String> key = new varArray<>(); // AZBEANF1.1670
    		key.add( rsData.getString( "personId" ) ); // AZBEANF1.1690
    		selectedKeys.add( key ); try { rsData.close(); } catch ( Exception err){} // AZBEANF1.1715
    		if ( r_key0.trim().equalsIgnoreCase( key.get( 0 ).trim() )  ) { // AZBEANF1.1755
    			numResults = 1; setData(); try { rsData.close(); } catch ( Exception ignored ) {} // AZBEANF1.1775
    		return true; } // AZBEANF1.1785
    		else { padData(); } return false; } // AZBEANF1.1795
    	catch ( Exception e ){// AZBEANF1.1810
    		if ( copy && ! r_key0.isEmpty() && read( "1=1" ) ) { // AZBEANF1.1895
    			lookupAll lookupCopy = new lookupAll( new javax.swing.JFrame(), true, 20, 50, "HR", "7020", "MASTER", MASTER_index," 1=0 AND " ); //BEANF1.1925
    			String conditions = " 1=1 AND "; // AZBEANF1.1940
    			lookupCopy.conditions = conditions; // AZBEANF1.1980
    			lookupCopy.refresh(); // AZBEANF1.1990
    			lookupCopy.setTitle( "Copying to "+ r_key0 +"-. Select record to copy from: " ); // AZBEANF1.2025
    			lookupCopy.setModal( true ); lookupCopy.setVisible( true ); // AZBEANF1.2040
    			try { readData( lookupCopy.selectedKey.get( 0 ), false ); // AZBEANF1.2080
    				beanAll clonerBean = new beanAll( "HR", "7020" ); // AZBEANF1.2095
    				clonerBean.copy( new varArray<>( lookupCopy.selectedKey.get( 0 ) ), new varArray<>( r_key0 ), false ); // AZBEANF1.2165
    			} // AZBEANF1.2180
    		catch ( Exception err ) { // AZBEANF1.2195
    			if ( err.getMessage().contains( "object is closed" ) ) return readData( r_key0, copy ); // AZBEANF1.2230
    			padData(); } // AZBEANF1.2245
    		lookupCopy.dispose(); // AZBEANF1.2260
    		C000 = r_key0; // AZBEANF1.2290
    		return false; // AZBEANF1.2305
    	} // AZBEANF1.2320
    	padData(); // AZBEANF1.2335
    	C000 = r_key0; // AZBEANF1.2365
    	return false; } // AZBEANF1.2380
    } // AZBEANF1.2390
    /**Records of full/partial id*/ public boolean readAllOf( String... someOfId ) { return super.readAllOf( someOfId, idSqlNames ); } // AZBEANF1.2410
    /** Adopt value of current record */ public boolean setData(){// AZBEANF1.2425
    	if ( selectedKeys.isEmpty() ) { padData(); return false; } // AZBEANF1.2440
    ResultSet rsData=Global.executeQuery("SELECT * FROM aphrPerson WHERE  personId = '"+selectedKeys.get(currentKey).get(0) + "' ");// AZBEANF1.2480
    try { if ( rsData == null ) { padData(); return false; } else { rsData.first(); } // AZBEANF1.2495
    if ( currentKey > numResults || numResults <= 0 ){ padData(); return false; } // AZBEANF1.2510
    String temp; // AZBEANF1.2525
    try { temp = rsData.getString( "personDesc" ); if ( temp != null ) { A001 = temp.trim(); } else { A001 = ""; } } catch ( Exception er ) { A001 = ""; } SA001 = A001; // AZBEANF1.3140
    try { temp = rsData.getString( "loginPassword" ); if ( temp != null ) { A002 = temp.trim(); } else { A002 = ""; } } catch ( Exception er ) { A002 = ""; } SA002 = A002; // AZBEANF1.3140
    try { temp = rsData.getString( "securityGroupId" ); if ( temp != null ) { A003 = temp.trim().toUpperCase(); } else { A003 = ""; } } catch ( Exception er ) { A003 = ""; } SA003 = A003; // AZBEANF1.3140
    try { temp = rsData.getString( "securityLevelId" ); if ( temp != null ) { A004 = temp.trim().toUpperCase(); } else { A004 = ""; } } catch ( Exception er ) { A004 = ""; } SA004 = A004; // AZBEANF1.3140
    try { temp = rsData.getString( "frozenPlanPassword" ); if ( temp != null ) { A005 = temp.trim(); } else { A005 = ""; } } catch ( Exception er ) { A005 = ""; } SA005 = A005; // AZBEANF1.3140
    try { temp = rsData.getString( "mailServer" ); if ( temp != null ) { A006 = temp.trim(); } else { A006 = ""; } } catch ( Exception er ) { A006 = ""; } SA006 = A006; // AZBEANF1.3140
    try { temp = rsData.getString( "departmentId" ); if ( temp != null ) { A007 = temp.trim().toUpperCase(); } else { A007 = ""; } } catch ( Exception er ) { A007 = ""; } SA007 = A007; // AZBEANF1.3140
    try { temp = rsData.getString( "titleId" ); if ( temp != null ) { A008 = temp.trim().toUpperCase(); } else { A008 = ""; } } catch ( Exception er ) { A008 = ""; } SA008 = A008; // AZBEANF1.3140
    try { temp = rsData.getString( "salutation" ); if ( temp != null ) { A009 = temp.trim(); } else { A009 = ""; } } catch ( Exception er ) { A009 = ""; } SA009 = A009; // AZBEANF1.3140
    try { temp = rsData.getString( "firstName" ); if ( temp != null ) { A010 = temp.trim(); } else { A010 = ""; } } catch ( Exception er ) { A010 = ""; } SA010 = A010; // AZBEANF1.3140
    try { temp = rsData.getString( "middleName" ); if ( temp != null ) { A011 = temp.trim(); } else { A011 = ""; } } catch ( Exception er ) { A011 = ""; } SA011 = A011; // AZBEANF1.3140
    try { temp = rsData.getString( "lastName" ); if ( temp != null ) { A012 = temp.trim(); } else { A012 = ""; } } catch ( Exception er ) { A012 = ""; } SA012 = A012; // AZBEANF1.3140
    try { temp = rsData.getString( "browserModule" ); if ( temp != null ) { A013 = temp.trim().toUpperCase(); } else { A013 = ""; } } catch ( Exception er ) { A013 = ""; } SA013 = A013; // AZBEANF1.3140
    try { temp = rsData.getString( "browserTable" ); if ( temp != null ) { A014 = temp.trim(); } else { A014 = ""; } } catch ( Exception er ) { A014 = ""; } SA014 = A014; // AZBEANF1.3140
    try { temp = rsData.getString( "launchBrowser" ); if ( temp != null ) { A015 = temp.trim().toUpperCase(); } else { A015 = ""; } } catch ( Exception er ) { A015 = ""; } SA015 = A015; // AZBEANF1.3140
    try { temp = rsData.getString( "launchProductionBrowser" ); if ( temp != null ) { A016 = temp.trim().toUpperCase(); } else { A016 = ""; } } catch ( Exception er ) { A016 = ""; } SA016 = A016; // AZBEANF1.3140
    try { temp = rsData.getString( "launchProductionItem" ); if ( temp != null ) { A017 = temp.trim(); } else { A017 = ""; } } catch ( Exception er ) { A017 = ""; } SA017 = A017; // AZBEANF1.3140
    try { temp = rsData.getString( "visualShopUser" ); if ( temp != null ) { A018 = temp.trim(); } else { A018 = ""; } } catch ( Exception er ) { A018 = ""; } SA018 = A018; // AZBEANF1.3140
    try { temp = rsData.getString( "productionLineId" ); if ( temp != null ) { A019 = temp.trim().toUpperCase(); } else { A019 = ""; } } catch ( Exception er ) { A019 = ""; } SA019 = A019; // AZBEANF1.3140
    try { temp = rsData.getString( "processLineId" ); if ( temp != null ) { A020 = temp.trim().toUpperCase(); } else { A020 = ""; } } catch ( Exception er ) { A020 = ""; } SA020 = A020; // AZBEANF1.3140
    try { temp = rsData.getString( "email" ); if ( temp != null ) { A021 = temp.trim(); } else { A021 = ""; } } catch ( Exception er ) { A021 = ""; } SA021 = A021; // AZBEANF1.3140
    try { temp = rsData.getString( "mailUser" ); if ( temp != null ) { A022 = temp.trim(); } else { A022 = ""; } } catch ( Exception er ) { A022 = ""; } SA022 = A022; // AZBEANF1.3140
    try { temp = rsData.getString( "mailPass" ); if ( temp != null ) { A023 = temp.trim(); } else { A023 = ""; } } catch ( Exception er ) { A023 = ""; } SA023 = A023; // AZBEANF1.3140
    try { temp = rsData.getString( "workOrderId" ); if ( temp != null ) { A024 = temp.trim(); } else { A024 = ""; } } catch ( Exception er ) { A024 = ""; } SA024 = A024; // AZBEANF1.3140
    try { temp = rsData.getString( "workOrderStopsId" ); if ( temp != null ) { A025 = temp.trim(); } else { A025 = ""; } } catch ( Exception er ) { A025 = ""; } SA025 = A025; // AZBEANF1.3140
    try { temp = rsData.getString( "notificationEmail" ); if ( temp != null ) { A026 = temp.trim(); } else { A026 = ""; } } catch ( Exception er ) { A026 = ""; } SA026 = A026; // AZBEANF1.3140
    try { temp = rsData.getString( "inputSubfolder" ); if ( temp != null ) { A027 = temp.trim(); } else { A027 = ""; } } catch ( Exception er ) { A027 = ""; } SA027 = A027; // AZBEANF1.3140
    try { temp = rsData.getString( "employeeStamp" ); if ( temp != null ) { A028 = temp.trim().toUpperCase(); } else { A028 = ""; } } catch ( Exception er ) { A028 = ""; } SA028 = A028; // AZBEANF1.3140
    try { temp = rsData.getString( "defaultActivity" ); if ( temp != null ) { A029 = temp.trim().toUpperCase(); } else { A029 = ""; } } catch ( Exception er ) { A029 = ""; } SA029 = A029; // AZBEANF1.3140
    try { temp = rsData.getString( "shiftCodeId" ); if ( temp != null ) { A030 = temp.trim(); } else { A030 = ""; } } catch ( Exception er ) { A030 = ""; } SA030 = A030; // AZBEANF1.3140
    try { temp = rsData.getString( "supervisor" ); if ( temp != null ) { A031 = temp.trim().toUpperCase(); } else { A031 = ""; } } catch ( Exception er ) { A031 = ""; } SA031 = A031; // AZBEANF1.3140
    try { temp = rsData.getString( "defaultAsset" ); if ( temp != null ) { A032 = temp.trim().toUpperCase(); } else { A032 = ""; } } catch ( Exception er ) { A032 = ""; } SA032 = A032; // AZBEANF1.3140
    try { temp = rsData.getString( "osUser" ); if ( temp != null ) { A033 = temp.trim(); } else { A033 = ""; } } catch ( Exception er ) { A033 = ""; } SA033 = A033; // AZBEANF1.3140
    try { temp = rsData.getString( "defaultLook" ); if ( temp != null ) { A034 = temp.trim(); } else { A034 = ""; } } catch ( Exception er ) { A034 = ""; } SA034 = A034; // AZBEANF1.3140
    try { A035 = rsData.getString( "scannerSubfolder" ); } catch ( Exception err ) { A035 = ""; } if ( A035 == null ) { A035 = ""; } SA035 = A035; // AZBEANF1.3230
    try { A036 = rsData.getString( "cameraSubfolder" ); } catch ( Exception err ) { A036 = ""; } if ( A036 == null ) { A036 = ""; } SA036 = A036; // AZBEANF1.3230
    try { temp = rsData.getString( "locationCodeId" ); if ( temp != null ) { A037 = temp.trim().toUpperCase(); } else { A037 = ""; } } catch ( Exception er ) { A037 = ""; } SA037 = A037; // AZBEANF1.3140
    try { temp = rsData.getString( "activeRating" ); if ( temp != null ) { A040 = temp.trim(); } else { A040 = ""; } } catch ( Exception er ) { A040 = ""; } SA040 = A040; // AZBEANF1.3140
    try { temp = rsData.getString( "productionStamp" ); if ( temp != null ) { A041 = temp.trim().toUpperCase(); } else { A041 = ""; } } catch ( Exception er ) { A041 = ""; } SA041 = A041; // AZBEANF1.3140
    try { temp = rsData.getString( "currentAsset" ); if ( temp != null ) { A042 = temp.trim().toUpperCase(); } else { A042 = ""; } } catch ( Exception er ) { A042 = ""; } SA042 = A042; // AZBEANF1.3140
    try { temp = rsData.getString( "currentToolingTag" ); if ( temp != null ) { A043 = temp.trim().toUpperCase(); } else { A043 = ""; } } catch ( Exception er ) { A043 = ""; } SA043 = A043; // AZBEANF1.3140
    try { temp = rsData.getString( "outputDeviceId" ); if ( temp != null ) { A044 = temp.trim().toUpperCase(); } else { A044 = ""; } } catch ( Exception er ) { A044 = ""; } SA044 = A044; // AZBEANF1.3140
    try { temp = rsData.getString( "languageId" ); if ( temp != null ) { A045 = temp.trim().toUpperCase(); } else { A045 = ""; } } catch ( Exception er ) { A045 = ""; } SA045 = A045; // AZBEANF1.3140
    try { temp = rsData.getString( "companyId" ); if ( temp != null ) { A046 = temp.trim().toUpperCase(); } else { A046 = ""; } } catch ( Exception er ) { A046 = ""; } SA046 = A046; // AZBEANF1.3140
    try { temp = rsData.getString( "fileSystemId" ); if ( temp != null ) { A047 = temp.trim().toUpperCase(); } else { A047 = ""; } } catch ( Exception er ) { A047 = ""; } SA047 = A047; // AZBEANF1.3140
    try { temp = rsData.getString( "operatorType" ); if ( temp != null ) { A048 = temp.trim().toUpperCase(); } else { A048 = ""; } } catch ( Exception er ) { A048 = ""; } SA048 = A048; // AZBEANF1.3140
    try { temp = rsData.getString( "operatorLevel" ); if ( temp != null ) { A049 = temp.trim().toUpperCase(); } else { A049 = ""; } } catch ( Exception er ) { A049 = ""; } SA049 = A049; // AZBEANF1.3140
    try { temp = rsData.getString( "cellPhone" ); if ( temp != null ) { A050 = temp.trim(); } else { A050 = ""; } } catch ( Exception er ) { A050 = ""; } SA050 = A050; // AZBEANF1.3140
    try { temp = rsData.getString( "smsText" ); if ( temp != null ) { A051 = temp.trim(); } else { A051 = ""; } } catch ( Exception er ) { A051 = ""; } SA051 = A051; // AZBEANF1.3140
    try { temp = rsData.getString( "directPhone" ); if ( temp != null ) { A052 = temp.trim(); } else { A052 = ""; } } catch ( Exception er ) { A052 = ""; } SA052 = A052; // AZBEANF1.3140
    try { A053 = rsData.getString( "comment" ); } catch ( Exception err ) { A053 = ""; } if ( A053 == null ) { A053 = ""; } SA053 = A053; // AZBEANF1.3230
    try { temp = rsData.getString( "networkSecurityGroupId" ); if ( temp != null ) { A054 = temp.trim().toUpperCase(); } else { A054 = ""; } } catch ( Exception er ) { A054 = ""; } SA054 = A054; // AZBEANF1.3140
    try { temp = rsData.getString( "barCodeId" ); if ( temp != null ) { A055 = temp.trim(); } else { A055 = ""; } } catch ( Exception er ) { A055 = ""; } SA055 = A055; // AZBEANF1.3140
    try { temp = rsData.getString( "certificationSpecification" ); if ( temp != null ) { A056 = temp.trim().toUpperCase(); } else { A056 = ""; } } catch ( Exception er ) { A056 = ""; } SA056 = A056; // AZBEANF1.3140
    try { temp = rsData.getString( "myDefaultSite" ); if ( temp != null ) { A059 = temp.trim().toUpperCase(); } else { A059 = ""; } } catch ( Exception er ) { A059 = ""; } SA059 = A059; // AZBEANF1.3140
    try { temp = rsData.getString( "invoiceBatchId" ); if ( temp != null ) { A060 = temp.trim(); } else { A060 = ""; } } catch ( Exception er ) { A060 = ""; } SA060 = A060; // AZBEANF1.3140
    try { temp = rsData.getString( "paymentsBatchId" ); if ( temp != null ) { A061 = temp.trim(); } else { A061 = ""; } } catch ( Exception er ) { A061 = ""; } SA061 = A061; // AZBEANF1.3140
    try { temp = rsData.getString( "paymentId" ); if ( temp != null ) { A062 = temp.trim(); } else { A062 = ""; } } catch ( Exception er ) { A062 = ""; } SA062 = A062; // AZBEANF1.3140
    try { temp = rsData.getString( "currentCheckNumber" ); if ( temp != null ) { A063 = temp.trim(); } else { A063 = ""; } } catch ( Exception er ) { A063 = ""; } SA063 = A063; // AZBEANF1.3140
    try { temp = rsData.getString( "alert1Label" ); if ( temp != null ) { A070 = temp.trim(); } else { A070 = ""; } } catch ( Exception er ) { A070 = ""; } SA070 = A070; // AZBEANF1.3140
    try { temp = rsData.getString( "alert2Label" ); if ( temp != null ) { A071 = temp.trim(); } else { A071 = ""; } } catch ( Exception er ) { A071 = ""; } SA071 = A071; // AZBEANF1.3140
    try { temp = rsData.getString( "alert3Label" ); if ( temp != null ) { A072 = temp.trim().toUpperCase(); } else { A072 = ""; } } catch ( Exception er ) { A072 = ""; } SA072 = A072; // AZBEANF1.3140
    try { A073 = rsData.getString( "alert1Message" ); } catch ( Exception err ) { A073 = ""; } if ( A073 == null ) { A073 = ""; } SA073 = A073; // AZBEANF1.3230
    try { A074 = rsData.getString( "alert2Message" ); } catch ( Exception err ) { A074 = ""; } if ( A074 == null ) { A074 = ""; } SA074 = A074; // AZBEANF1.3230
    try { A075 = rsData.getString( "alert3Message" ); } catch ( Exception err ) { A075 = ""; } if ( A075 == null ) { A075 = ""; } SA075 = A075; // AZBEANF1.3230
    try { temp = rsData.getString( "siteId" ); if ( temp != null ) { A118 = temp.trim().toUpperCase(); } else { A118 = ""; } } catch ( Exception er ) { A118 = ""; } SA118 = A118; // AZBEANF1.3140
    try { temp = rsData.getString( "revisedBy" ); if ( temp != null ) { A120 = temp.trim(); } else { A120 = ""; } } catch ( Exception er ) { A120 = ""; } SA120 = A120; // AZBEANF1.3140
    try { temp = rsData.getString( "personId" ); if ( temp != null ) { C000 = temp.trim().toUpperCase(); } else { C000 = ""; } } catch ( Exception er ) { C000 = ""; } SC000 = C000; // AZBEANF1.3140
    	try { N000 = rsData.getDate( "setUpDate" ); } catch ( Exception ignored ) {} if ( N000 == null ) SN000 = null; else SN000 = new Date( N000.getTime() ); // AZBEANF1.5080
    	try { N001 = rsData.getDate( "hireDate" ); } catch ( Exception ignored ) {} if ( N001 == null ) SN001 = null; else SN001 = new Date( N001.getTime() ); // AZBEANF1.5080
    	try { N002 = rsData.getDate( "reviewDate" ); } catch ( Exception ignored ) {} if ( N002 == null ) SN002 = null; else SN002 = new Date( N002.getTime() ); // AZBEANF1.5080
    	try { N003 = rsData.getDate( "birthDate" ); } catch ( Exception ignored ) {} if ( N003 == null ) SN003 = null; else SN003 = new Date( N003.getTime() ); // AZBEANF1.5080
    	try { N004 = rsData.getDate( "terminationDate" ); } catch ( Exception ignored ) {} if ( N004 == null ) SN004 = null; else SN004 = new Date( N004.getTime() ); // AZBEANF1.5080
    try { N005 = rsData.getBoolean( "isShowWorkOrderMenu" ); } catch ( Exception err ) { N005 = false; } if ( N005 == null ) { N005 = false; } SN005 = N005;// AZBEANF1.5530
    try { N006 = rsData.getDouble( "checkAmount" ); } catch ( Exception err ) { N006 = 0D; } if ( N006 == null) {N006 = 0D; } SN006 = N006; // AZBEANF1.4040
    try { N007 = rsData.getBoolean( "isIncludeOnNotifications" ); } catch ( Exception err ) { N007 = false; } if ( N007 == null ) { N007 = false; } SN007 = N007;// AZBEANF1.5530
    	try { N008 = rsData.getDate( "invoiceDate" ); } catch ( Exception ignored ) {} if ( N008 == null ) SN008 = null; else SN008 = new Date( N008.getTime() ); // AZBEANF1.5080
    try{ N009=rsData.getBoolean("isHideUserLogin");}catch (Exception err){N009=false;}if (N009==null) {N009=false;}SN009=N009;// AZBEANF1.6030
    try { N010 = rsData.getBoolean( "isTurnOnActivityLog" ); } catch ( Exception err ) { N010 = false; } if ( N010 == null ) { N010 = false; } SN010 = N010;// AZBEANF1.5530
    try { N011 = rsData.getBoolean( "isAllowEmail" ); } catch ( Exception err ) { N011 = false; } if ( N011 == null ) { N011 = false; } SN011 = N011;// AZBEANF1.5530
    try { N012 = rsData.getBoolean( "isTrainingMode" ); } catch ( Exception err ) { N012 = false; } if ( N012 == null ) { N012 = false; } SN012 = N012;// AZBEANF1.5530
    try { N013 = rsData.getBoolean( "isAllowProductionRelease" ); } catch ( Exception err ) { N013 = false; } if ( N013 == null ) { N013 = false; } SN013 = N013;// AZBEANF1.5530
    try { N014 = rsData.getBoolean( "isAllowQualityRelease" ); } catch ( Exception err ) { N014 = false; } if ( N014 == null ) { N014 = false; } SN014 = N014;// AZBEANF1.5530
    try { N015 = rsData.getBoolean( "isCreateFolders" ); } catch ( Exception err ) { N015 = false; } if ( N015 == null ) { N015 = false; } SN015 = N015;// AZBEANF1.5530
    try { N016 = rsData.getBoolean( "isAllowFrozenPlanEdit" ); } catch ( Exception err ) { N016 = false; } if ( N016 == null ) { N016 = false; } SN016 = N016;// AZBEANF1.5530
    try { N017 = rsData.getBoolean( "isShowAdministrationMenu" ); } catch ( Exception err ) { N017 = false; } if ( N017 == null ) { N017 = false; } SN017 = N017;// AZBEANF1.5530
    	try { N018 = rsData.getDate( "expirationDate" ); } catch ( Exception ignored ) {} if ( N018 == null ) SN018 = null; else SN018 = new Date( N018.getTime() ); // AZBEANF1.5080
    try { N019 = rsData.getBoolean( "isLevelIi" ); } catch ( Exception err ) { N019 = false; } if ( N019 == null ) { N019 = false; } SN019 = N019;// AZBEANF1.5530
    try { N020 = rsData.getBoolean( "isLevelIii" ); } catch ( Exception err ) { N020 = false; } if ( N020 == null ) { N020 = false; } SN020 = N020;// AZBEANF1.5530
    try { N021 = rsData.getBoolean( "isShowRisePlanningMessages" ); } catch ( Exception err ) { N021 = false; } if ( N021 == null ) { N021 = false; } SN021 = N021;// AZBEANF1.5530
    try { N022 = rsData.getDouble( "costRate" ); } catch ( Exception err ) { N022 = 0D; } if ( N022 == null) {N022 = 0D; } SN022 = N022; // AZBEANF1.4040
    try { N023 = rsData.getDouble( "billingRate" ); } catch ( Exception err ) { N023 = 0D; } if ( N023 == null) {N023 = 0D; } SN023 = N023; // AZBEANF1.4040
    try { N024 = rsData.getBoolean( "isUserLogin" ); } catch ( Exception err ) { N024 = false; } if ( N024 == null ) { N024 = false; } SN024 = N024;// AZBEANF1.5530
    try { N025 = rsData.getBoolean( "isAllowOutsideProcessRecei" ); } catch ( Exception err ) { N025 = false; } if ( N025 == null ) { N025 = false; } SN025 = N025;// AZBEANF1.5530
    	try { N026 = rsData.getTimestamp( "clockInDateTime" ); } catch ( Exception ignored ) {} if ( N026 == null ) SN026 = null; else SN026 = new Timestamp( N026.getTime() ); // AZBEANF1.5080
    	try { N027 = rsData.getTimestamp( "clockOutDateTime" ); } catch ( Exception ignored ) {} if ( N027 == null ) SN027 = null; else SN027 = new Timestamp( N027.getTime() ); // AZBEANF1.5080
    try { N028 = rsData.getBoolean( "isAllowEditSelected" ); } catch ( Exception err ) { N028 = false; } if ( N028 == null ) { N028 = false; } SN028 = N028;// AZBEANF1.5530
    try { N029 = rsData.getBoolean( "isAllowDeleteSelected" ); } catch ( Exception err ) { N029 = false; } if ( N029 == null ) { N029 = false; } SN029 = N029;// AZBEANF1.5530
    try { N030 = rsData.getBoolean( "isShowAccountingMenu" ); } catch ( Exception err ) { N030 = false; } if ( N030 == null ) { N030 = false; } SN030 = N030;// AZBEANF1.5530
    try { N031 = rsData.getBoolean( "isAllowKillLinkedRecords" ); } catch ( Exception err ) { N031 = false; } if ( N031 == null ) { N031 = false; } SN031 = N031;// AZBEANF1.5530
    try { N032 = rsData.getBoolean( "isOldIsHidden" ); } catch ( Exception err ) { N032 = false; } if ( N032 == null ) { N032 = false; } SN032 = N032;// AZBEANF1.5530
    try { N033 = rsData.getBoolean( "isShowEquipmentLoads" ); } catch ( Exception err ) { N033 = false; } if ( N033 == null ) { N033 = false; } SN033 = N033;// AZBEANF1.5530
    try { N034 = rsData.getBoolean( "isAllowLookupEdit" ); } catch ( Exception err ) { N034 = false; } if ( N034 == null ) { N034 = false; } SN034 = N034;// AZBEANF1.5530
    try { N035 = rsData.getInt( "directExtension" ); } catch ( Exception err ) { N035 = 0; } if ( N035 == null) {N035 = 0; } SN035 = N035; // AZBEANF1.4040
    try { N036 = rsData.getBoolean( "isTempEmployee" ); } catch ( Exception err ) { N036 = false; } if ( N036 == null ) { N036 = false; } SN036 = N036;// AZBEANF1.5530
    try { N037 = rsData.getBoolean( "isCustomerManager" ); } catch ( Exception err ) { N037 = false; } if ( N037 == null ) { N037 = false; } SN037 = N037;// AZBEANF1.5530
    try { N038 = rsData.getBoolean( "isShowPaintShopMenu" ); } catch ( Exception err ) { N038 = false; } if ( N038 == null ) { N038 = false; } SN038 = N038;// AZBEANF1.5530
    try { N039 = rsData.getBoolean( "isShowInventoryMenu" ); } catch ( Exception err ) { N039 = false; } if ( N039 == null ) { N039 = false; } SN039 = N039;// AZBEANF1.5530
    try { N040 = rsData.getBoolean( "isOnsite" ); } catch ( Exception err ) { N040 = false; } if ( N040 == null ) { N040 = false; } SN040 = N040;// AZBEANF1.5530
    try { N041 = rsData.getBoolean( "isClockedOnJob" ); } catch ( Exception err ) { N041 = false; } if ( N041 == null ) { N041 = false; } SN041 = N041;// AZBEANF1.5530
    try{ N042=rsData.getBoolean("isShowLogin");}catch (Exception err){N042=false;}if (N042==null) {N042=false;}SN042=N042;// AZBEANF1.6030
    try { N043 = rsData.getBoolean( "isShowBillingMenu" ); } catch ( Exception err ) { N043 = false; } if ( N043 == null ) { N043 = false; } SN043 = N043;// AZBEANF1.5530
    try { N044 = rsData.getBoolean( "isControlledUnclassifiedInformation" ); } catch ( Exception err ) { N044 = false; } if ( N044 == null ) { N044 = false; } SN044 = N044;// AZBEANF1.5530
    try { N045 = rsData.getBoolean( "isItar" ); } catch ( Exception err ) { N045 = false; } if ( N045 == null ) { N045 = false; } SN045 = N045;// AZBEANF1.5530
    try { N046 = rsData.getBoolean( "isHideMenu" ); } catch ( Exception err ) { N046 = false; } if ( N046 == null ) { N046 = false; } SN046 = N046;// AZBEANF1.5530
    try { N047 = rsData.getBoolean( "isAutoLogOnToArea" ); } catch ( Exception err ) { N047 = false; } if ( N047 == null ) { N047 = false; } SN047 = N047;// AZBEANF1.5530
    try { N048 = rsData.getBoolean( "isAllowPlanningAtOrderEntry" ); } catch ( Exception err ) { N048 = false; } if ( N048 == null ) { N048 = false; } SN048 = N048;// AZBEANF1.5530
    try { N049 = rsData.getBoolean( "isAllowOnlyPrintersInUserList" ); } catch ( Exception err ) { N049 = false; } if ( N049 == null ) { N049 = false; } SN049 = N049;// AZBEANF1.5530
    try { N050 = rsData.getBoolean( "isOkToChangeSite" ); } catch ( Exception err ) { N050 = false; } if ( N050 == null ) { N050 = false; } SN050 = N050;// AZBEANF1.5530
    try { N051 = rsData.getBoolean( "isOperator" ); } catch ( Exception err ) { N051 = false; } if ( N051 == null ) { N051 = false; } SN051 = N051;// AZBEANF1.5530
    try { N052 = rsData.getBoolean( "isTrackTime" ); } catch ( Exception err ) { N052 = false; } if ( N052 == null ) { N052 = false; } SN052 = N052;// AZBEANF1.5530
    try { N053 = rsData.getInt( "detailsPerDay" ); } catch ( Exception err ) { N053 = 0; } if ( N053 == null) {N053 = 0; } SN053 = N053; // AZBEANF1.4040
    try { N054 = rsData.getDouble( "laborAllocationRate" ); } catch ( Exception err ) { N054 = 0D; } if ( N054 == null) {N054 = 0D; } SN054 = N054; // AZBEANF1.4040
    try { N056 = rsData.getBoolean( "isAlert1List" ); } catch ( Exception err ) { N056 = false; } if ( N056 == null ) { N056 = false; } SN056 = N056;// AZBEANF1.5530
    try { N057 = rsData.getBoolean( "isAlert2List" ); } catch ( Exception err ) { N057 = false; } if ( N057 == null ) { N057 = false; } SN057 = N057;// AZBEANF1.5530
    try { N058 = rsData.getBoolean( "isAlert3List" ); } catch ( Exception err ) { N058 = false; } if ( N058 == null ) { N058 = false; } SN058 = N058;// AZBEANF1.5530
    	try { N059 = rsData.getDate( "currentPayDate" ); } catch ( Exception ignored ) {} if ( N059 == null ) SN059 = null; else SN059 = new Date( N059.getTime() ); // AZBEANF1.5080
    try { N060 = rsData.getBoolean( "isMayChangeIndex" ); } catch ( Exception err ) { N060 = false; } if ( N060 == null ) { N060 = false; } SN060 = N060;// AZBEANF1.5530
    try { N061 = rsData.getBoolean( "isMayFindLinks" ); } catch ( Exception err ) { N061 = false; } if ( N061 == null ) { N061 = false; } SN061 = N061;// AZBEANF1.5530
    try { N062 = rsData.getBoolean( "isMayHideRecords" ); } catch ( Exception err ) { N062 = false; } if ( N062 == null ) { N062 = false; } SN062 = N062;// AZBEANF1.5530
    try { N063 = rsData.getBoolean( "isMayRevealRecords" ); } catch ( Exception err ) { N063 = false; } if ( N063 == null ) { N063 = false; } SN063 = N063;// AZBEANF1.5530
    try { N064 = rsData.getBoolean( "isMayDumpToExcel" ); } catch ( Exception err ) { N064 = false; } if ( N064 == null ) { N064 = false; } SN064 = N064;// AZBEANF1.5530
    try { N065 = rsData.getBoolean( "isMayAccessSettings" ); } catch ( Exception err ) { N065 = false; } if ( N065 == null ) { N065 = false; } SN065 = N065;// AZBEANF1.5530
    try { N068 = rsData.getBoolean( "isMayAccessFileNotes" ); } catch ( Exception err ) { N068 = false; } if ( N068 == null ) { N068 = false; } SN068 = N068;// AZBEANF1.5530
    try { N069 = rsData.getBoolean( "isMayUseEntireIndex" ); } catch ( Exception err ) { N069 = false; } if ( N069 == null ) { N069 = false; } SN069 = N069;// AZBEANF1.5530
    try { N070 = rsData.getBoolean( "isMayLockALayout" ); } catch ( Exception err ) { N070 = false; } if ( N070 == null ) { N070 = false; } SN070 = N070;// AZBEANF1.5530
    try { N071 = rsData.getBoolean( "isMayImportCSV" ); } catch ( Exception err ) { N071 = false; } if ( N071 == null ) { N071 = false; } SN071 = N071;// AZBEANF1.5530
    try { N073 = rsData.getBoolean( "isReviewRequired" ); } catch ( Exception err ) { N073 = false; } if ( N073 == null ) { N073 = false; } SN073 = N073;// AZBEANF1.5530
    try { N074 = rsData.getBoolean( "isOk" ); } catch ( Exception err ) { N074 = false; } if ( N074 == null ) { N074 = false; } SN074 = N074;// AZBEANF1.5530
    try { N075 = rsData.getBoolean( "isLockAccess" ); } catch ( Exception err ) { N075 = false; } if ( N075 == null ) { N075 = false; } SN075 = N075;// AZBEANF1.5530
    try { N076 = rsData.getBoolean( "isHidden" ); } catch ( Exception err ) { N076 = false; } if ( N076 == null ) { N076 = false; } SN076 = N076;// AZBEANF1.5530
    try { N077 = rsData.getBoolean( "isSelectTick" ); } catch ( Exception err ) { N077 = false; } if ( N077 == null ) { N077 = false; } SN077 = N077;// AZBEANF1.5530
    try { N078 = rsData.getBoolean( "isSelectFlag" ); } catch ( Exception err ) { N078 = false; } if ( N078 == null ) { N078 = false; } SN078 = N078;// AZBEANF1.5530
    try { N079 = rsData.getDouble( "revisedTime" ); } catch ( Exception err ) { N079 = 0D; } if ( N079 == null) {N079 = 0D; } SN079 = N079; // AZBEANF1.4040
    	try { N080 = rsData.getDate( "revisedDate" ); } catch ( Exception ignored ) {} if ( N080 == null ) SN080 = null; else SN080 = new Date( N080.getTime() ); // AZBEANF1.5080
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
    		Global.setVar( "HR7020A001", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A001 == null ) Global.setVar( "HR7020A001", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A001", A001.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A001", "" ); } // AZBEANF2.2570
    	// -- personDesc // AZBEANF2.2585
    	if ( A002 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A002", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A002 == null ) Global.setVar( "HR7020A002", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A002", A002.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A002", "" ); } // AZBEANF2.2570
    	// -- loginPassword // AZBEANF2.2585
    	if ( A003 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A003", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A003 == null ) Global.setVar( "HR7020A003", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A003", A003.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A003", "" ); } // AZBEANF2.2570
    	// -- securityGroupId // AZBEANF2.2585
    	if ( A004 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A004", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A004 == null ) Global.setVar( "HR7020A004", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A004", A004.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A004", "" ); } // AZBEANF2.2570
    	// -- securityLevelId // AZBEANF2.2585
    	if ( A005 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A005", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A005 == null ) Global.setVar( "HR7020A005", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A005", A005.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A005", "" ); } // AZBEANF2.2570
    	// -- frozenPlanPassword // AZBEANF2.2585
    	if ( A006 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A006", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A006 == null ) Global.setVar( "HR7020A006", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A006", A006.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A006", "" ); } // AZBEANF2.2570
    	// -- mailServer // AZBEANF2.2585
    	if ( A007 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A007", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A007 == null ) Global.setVar( "HR7020A007", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A007", A007.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A007", "" ); } // AZBEANF2.2570
    	// -- departmentId // AZBEANF2.2585
    	if ( A008 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A008", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A008 == null ) Global.setVar( "HR7020A008", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A008", A008.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A008", "" ); } // AZBEANF2.2570
    	// -- titleId // AZBEANF2.2585
    	if ( A009 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A009", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A009 == null ) Global.setVar( "HR7020A009", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A009", A009.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A009", "" ); } // AZBEANF2.2570
    	// -- salutation // AZBEANF2.2585
    	if ( A010 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A010", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A010 == null ) Global.setVar( "HR7020A010", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A010", A010.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A010", "" ); } // AZBEANF2.2570
    	// -- firstName // AZBEANF2.2585
    	if ( A011 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A011", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A011 == null ) Global.setVar( "HR7020A011", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A011", A011.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A011", "" ); } // AZBEANF2.2570
    	// -- middleName // AZBEANF2.2585
    	if ( A012 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A012", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A012 == null ) Global.setVar( "HR7020A012", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A012", A012.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A012", "" ); } // AZBEANF2.2570
    	// -- lastName // AZBEANF2.2585
    	if ( A013 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A013", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A013 == null ) Global.setVar( "HR7020A013", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A013", A013.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A013", "" ); } // AZBEANF2.2570
    	// -- browserModule // AZBEANF2.2585
    	if ( A014 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A014", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A014 == null ) Global.setVar( "HR7020A014", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A014", A014.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A014", "" ); } // AZBEANF2.2570
    	// -- browserTable // AZBEANF2.2585
    	if ( A015 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A015", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A015 == null ) Global.setVar( "HR7020A015", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A015", A015.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A015", "" ); } // AZBEANF2.2570
    	// -- launchBrowser // AZBEANF2.2585
    	if ( A016 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A016", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A016 == null ) Global.setVar( "HR7020A016", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A016", A016.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A016", "" ); } // AZBEANF2.2570
    	// -- launchProductionBrowser // AZBEANF2.2585
    	if ( A017 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A017", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A017 == null ) Global.setVar( "HR7020A017", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A017", A017.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A017", "" ); } // AZBEANF2.2570
    	// -- launchProductionItem // AZBEANF2.2585
    	if ( A018 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A018", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A018 == null ) Global.setVar( "HR7020A018", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A018", A018.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A018", "" ); } // AZBEANF2.2570
    	// -- visualShopUser // AZBEANF2.2585
    	if ( A019 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A019", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A019 == null ) Global.setVar( "HR7020A019", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A019", A019.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A019", "" ); } // AZBEANF2.2570
    	// -- productionLineId // AZBEANF2.2585
    	if ( A020 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A020", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A020 == null ) Global.setVar( "HR7020A020", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A020", A020.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A020", "" ); } // AZBEANF2.2570
    	// -- processLineId // AZBEANF2.2585
    	if ( A021 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A021", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A021 == null ) Global.setVar( "HR7020A021", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A021", A021.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A021", "" ); } // AZBEANF2.2570
    	// -- email // AZBEANF2.2585
    	if ( A022 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A022", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A022 == null ) Global.setVar( "HR7020A022", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A022", A022.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A022", "" ); } // AZBEANF2.2570
    	// -- mailUser // AZBEANF2.2585
    	if ( A023 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A023", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A023 == null ) Global.setVar( "HR7020A023", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A023", A023.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A023", "" ); } // AZBEANF2.2570
    	// -- mailPass // AZBEANF2.2585
    	if ( A024 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A024", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A024 == null ) Global.setVar( "HR7020A024", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A024", A024.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A024", "" ); } // AZBEANF2.2570
    	// -- workOrderId // AZBEANF2.2585
    	if ( A025 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A025", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A025 == null ) Global.setVar( "HR7020A025", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A025", A025.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A025", "" ); } // AZBEANF2.2570
    	// -- workOrderStopsId // AZBEANF2.2585
    	if ( A026 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A026", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A026 == null ) Global.setVar( "HR7020A026", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A026", A026.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A026", "" ); } // AZBEANF2.2570
    	// -- notificationEmail // AZBEANF2.2585
    	if ( A027 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A027", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A027 == null ) Global.setVar( "HR7020A027", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A027", A027.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A027", "" ); } // AZBEANF2.2570
    	// -- inputSubfolder // AZBEANF2.2585
    	if ( A028 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A028", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A028 == null ) Global.setVar( "HR7020A028", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A028", A028.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A028", "" ); } // AZBEANF2.2570
    	// -- employeeStamp // AZBEANF2.2585
    	if ( A029 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A029", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A029 == null ) Global.setVar( "HR7020A029", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A029", A029.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A029", "" ); } // AZBEANF2.2570
    	// -- defaultActivity // AZBEANF2.2585
    	if ( A030 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A030", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A030 == null ) Global.setVar( "HR7020A030", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A030", A030.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A030", "" ); } // AZBEANF2.2570
    	// -- shiftCodeId // AZBEANF2.2585
    	if ( A031 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A031", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A031 == null ) Global.setVar( "HR7020A031", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A031", A031.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A031", "" ); } // AZBEANF2.2570
    	// -- supervisor // AZBEANF2.2585
    	if ( A032 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A032", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A032 == null ) Global.setVar( "HR7020A032", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A032", A032.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A032", "" ); } // AZBEANF2.2570
    	// -- defaultAsset // AZBEANF2.2585
    	if ( A033 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A033", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A033 == null ) Global.setVar( "HR7020A033", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A033", A033.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A033", "" ); } // AZBEANF2.2570
    	// -- osUser // AZBEANF2.2585
    	if ( A034 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A034", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A034 == null ) Global.setVar( "HR7020A034", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A034", A034.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A034", "" ); } // AZBEANF2.2570
    	// -- defaultLook // AZBEANF2.2585
    	if ( A035 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A035", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A035 == null ) Global.setVar( "HR7020A035", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A035", A035.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A035", "" ); } // AZBEANF2.2570
    	// -- scannerSubfolder // AZBEANF2.2585
    	if ( A036 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A036", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A036 == null ) Global.setVar( "HR7020A036", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A036", A036.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A036", "" ); } // AZBEANF2.2570
    	// -- cameraSubfolder // AZBEANF2.2585
    	if ( A037 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A037", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A037 == null ) Global.setVar( "HR7020A037", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A037", A037.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A037", "" ); } // AZBEANF2.2570
    	// -- locationCodeId // AZBEANF2.2585
    	if ( A040 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A040", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A040 == null ) Global.setVar( "HR7020A040", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A040", A040.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A040", "" ); } // AZBEANF2.2570
    	// -- activeRating // AZBEANF2.2585
    	if ( A041 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A041", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A041 == null ) Global.setVar( "HR7020A041", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A041", A041.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A041", "" ); } // AZBEANF2.2570
    	// -- productionStamp // AZBEANF2.2585
    	if ( A042 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A042", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A042 == null ) Global.setVar( "HR7020A042", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A042", A042.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A042", "" ); } // AZBEANF2.2570
    	// -- currentAsset // AZBEANF2.2585
    	if ( A043 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A043", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A043 == null ) Global.setVar( "HR7020A043", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A043", A043.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A043", "" ); } // AZBEANF2.2570
    	// -- currentToolingTag // AZBEANF2.2585
    	if ( A044 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A044", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A044 == null ) Global.setVar( "HR7020A044", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A044", A044.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A044", "" ); } // AZBEANF2.2570
    	// -- outputDeviceId // AZBEANF2.2585
    	if ( A045 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A045", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A045 == null ) Global.setVar( "HR7020A045", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A045", A045.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A045", "" ); } // AZBEANF2.2570
    	// -- languageId // AZBEANF2.2585
    	if ( A046 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A046", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A046 == null ) Global.setVar( "HR7020A046", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A046", A046.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A046", "" ); } // AZBEANF2.2570
    	// -- companyId // AZBEANF2.2585
    	if ( A047 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A047", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A047 == null ) Global.setVar( "HR7020A047", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A047", A047.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A047", "" ); } // AZBEANF2.2570
    	// -- fileSystemId // AZBEANF2.2585
    	if ( A048 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A048", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A048 == null ) Global.setVar( "HR7020A048", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A048", A048.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A048", "" ); } // AZBEANF2.2570
    	// -- operatorType // AZBEANF2.2585
    	if ( A049 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A049", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A049 == null ) Global.setVar( "HR7020A049", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A049", A049.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A049", "" ); } // AZBEANF2.2570
    	// -- operatorLevel // AZBEANF2.2585
    	if ( A050 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A050", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A050 == null ) Global.setVar( "HR7020A050", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A050", A050.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A050", "" ); } // AZBEANF2.2570
    	// -- cellPhone // AZBEANF2.2585
    	if ( A051 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A051", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A051 == null ) Global.setVar( "HR7020A051", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A051", A051.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A051", "" ); } // AZBEANF2.2570
    	// -- smsText // AZBEANF2.2585
    	if ( A052 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A052", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A052 == null ) Global.setVar( "HR7020A052", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A052", A052.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A052", "" ); } // AZBEANF2.2570
    	// -- directPhone // AZBEANF2.2585
    	if ( A053 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A053", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A053 == null ) Global.setVar( "HR7020A053", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A053", A053.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A053", "" ); } // AZBEANF2.2570
    	// -- comment // AZBEANF2.2585
    	if ( A054 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A054", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A054 == null ) Global.setVar( "HR7020A054", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A054", A054.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A054", "" ); } // AZBEANF2.2570
    	// -- networkSecurityGroupId // AZBEANF2.2585
    	if ( A055 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A055", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A055 == null ) Global.setVar( "HR7020A055", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A055", A055.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A055", "" ); } // AZBEANF2.2570
    	// -- barCodeId // AZBEANF2.2585
    	if ( A056 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A056", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A056 == null ) Global.setVar( "HR7020A056", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A056", A056.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A056", "" ); } // AZBEANF2.2570
    	// -- certificationSpecification // AZBEANF2.2585
    	if ( A059 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A059", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A059 == null ) Global.setVar( "HR7020A059", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A059", A059.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A059", "" ); } // AZBEANF2.2570
    	// -- myDefaultSite // AZBEANF2.2585
    	if ( A060 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A060", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A060 == null ) Global.setVar( "HR7020A060", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A060", A060.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A060", "" ); } // AZBEANF2.2570
    	// -- invoiceBatchId // AZBEANF2.2585
    	if ( A061 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A061", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A061 == null ) Global.setVar( "HR7020A061", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A061", A061.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A061", "" ); } // AZBEANF2.2570
    	// -- paymentsBatchId // AZBEANF2.2585
    	if ( A062 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A062", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A062 == null ) Global.setVar( "HR7020A062", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A062", A062.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A062", "" ); } // AZBEANF2.2570
    	// -- paymentId // AZBEANF2.2585
    	if ( A063 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A063", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A063 == null ) Global.setVar( "HR7020A063", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A063", A063.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A063", "" ); } // AZBEANF2.2570
    	// -- currentCheckNumber // AZBEANF2.2585
    	if ( A070 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A070", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A070 == null ) Global.setVar( "HR7020A070", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A070", A070.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A070", "" ); } // AZBEANF2.2570
    	// -- alert1Label // AZBEANF2.2585
    	if ( A071 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A071", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A071 == null ) Global.setVar( "HR7020A071", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A071", A071.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A071", "" ); } // AZBEANF2.2570
    	// -- alert2Label // AZBEANF2.2585
    	if ( A072 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A072", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A072 == null ) Global.setVar( "HR7020A072", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A072", A072.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A072", "" ); } // AZBEANF2.2570
    	// -- alert3Label // AZBEANF2.2585
    	if ( A073 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A073", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A073 == null ) Global.setVar( "HR7020A073", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A073", A073.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A073", "" ); } // AZBEANF2.2570
    	// -- alert1Message // AZBEANF2.2585
    	if ( A074 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A074", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A074 == null ) Global.setVar( "HR7020A074", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A074", A074.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A074", "" ); } // AZBEANF2.2570
    	// -- alert2Message // AZBEANF2.2585
    	if ( A075 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A075", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A075 == null ) Global.setVar( "HR7020A075", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A075", A075.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A075", "" ); } // AZBEANF2.2570
    	// -- alert3Message // AZBEANF2.2585
    	if ( A118 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A118", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A118 == null ) Global.setVar( "HR7020A118", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A118", A118.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A118", "" ); } // AZBEANF2.2570
    	// -- siteId // AZBEANF2.2585
    	if ( A120 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020A120", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( A120 == null ) Global.setVar( "HR7020A120", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020A120", A120.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020A120", "" ); } // AZBEANF2.2570
    	// -- revisedBy // AZBEANF2.2585
    	if ( C000 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020C000", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( C000 == null ) Global.setVar( "HR7020C000", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020C000", C000.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020C000", "" ); } // AZBEANF2.2570
    	// -- personId // AZBEANF2.2585
    	if ( N000 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N000", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N000 == null ) Global.setVar( "HR7020N000", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N000", gVarDateFormat.format( N000 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N000", "" ); } // AZBEANF2.2570
    	// -- setUpDate // AZBEANF2.2585
    	if ( N001 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N001", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N001 == null ) Global.setVar( "HR7020N001", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N001", gVarDateFormat.format( N001 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N001", "" ); } // AZBEANF2.2570
    	// -- hireDate // AZBEANF2.2585
    	if ( N002 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N002", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N002 == null ) Global.setVar( "HR7020N002", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N002", gVarDateFormat.format( N002 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N002", "" ); } // AZBEANF2.2570
    	// -- reviewDate // AZBEANF2.2585
    	if ( N003 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N003", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N003 == null ) Global.setVar( "HR7020N003", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N003", gVarDateFormat.format( N003 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N003", "" ); } // AZBEANF2.2570
    	// -- birthDate // AZBEANF2.2585
    	if ( N004 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N004", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N004 == null ) Global.setVar( "HR7020N004", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N004", gVarDateFormat.format( N004 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N004", "" ); } // AZBEANF2.2570
    	// -- terminationDate // AZBEANF2.2585
    	if ( N005 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N005", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N005 == null ) Global.setVar( "HR7020N005", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N005", N005.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N005", "" ); } // AZBEANF2.2570
    	// -- isShowWorkOrderMenu // AZBEANF2.2585
    	if ( N006 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N006", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N006 == null ) Global.setVar( "HR7020N006", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N006", N006.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N006", "" ); } // AZBEANF2.2570
    	// -- checkAmount // AZBEANF2.2585
    	if ( N007 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N007", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N007 == null ) Global.setVar( "HR7020N007", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N007", N007.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N007", "" ); } // AZBEANF2.2570
    	// -- isIncludeOnNotifications // AZBEANF2.2585
    	if ( N008 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N008", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N008 == null ) Global.setVar( "HR7020N008", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N008", gVarDateFormat.format( N008 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N008", "" ); } // AZBEANF2.2570
    	// -- invoiceDate // AZBEANF2.2585
    	if ( N009 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N009", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N009 == null ) Global.setVar( "HR7020N009", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N009", N009.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N009", "" ); } // AZBEANF2.2570
    	// -- isHideUserLogin // AZBEANF2.2585
    	if ( N010 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N010", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N010 == null ) Global.setVar( "HR7020N010", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N010", N010.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N010", "" ); } // AZBEANF2.2570
    	// -- isTurnOnActivityLog // AZBEANF2.2585
    	if ( N011 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N011", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N011 == null ) Global.setVar( "HR7020N011", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N011", N011.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N011", "" ); } // AZBEANF2.2570
    	// -- isAllowEmail // AZBEANF2.2585
    	if ( N012 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N012", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N012 == null ) Global.setVar( "HR7020N012", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N012", N012.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N012", "" ); } // AZBEANF2.2570
    	// -- isTrainingMode // AZBEANF2.2585
    	if ( N013 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N013", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N013 == null ) Global.setVar( "HR7020N013", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N013", N013.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N013", "" ); } // AZBEANF2.2570
    	// -- isAllowProductionRelease // AZBEANF2.2585
    	if ( N014 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N014", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N014 == null ) Global.setVar( "HR7020N014", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N014", N014.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N014", "" ); } // AZBEANF2.2570
    	// -- isAllowQualityRelease // AZBEANF2.2585
    	if ( N015 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N015", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N015 == null ) Global.setVar( "HR7020N015", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N015", N015.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N015", "" ); } // AZBEANF2.2570
    	// -- isCreateFolders // AZBEANF2.2585
    	if ( N016 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N016", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N016 == null ) Global.setVar( "HR7020N016", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N016", N016.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N016", "" ); } // AZBEANF2.2570
    	// -- isAllowFrozenPlanEdit // AZBEANF2.2585
    	if ( N017 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N017", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N017 == null ) Global.setVar( "HR7020N017", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N017", N017.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N017", "" ); } // AZBEANF2.2570
    	// -- isShowAdministrationMenu // AZBEANF2.2585
    	if ( N018 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N018", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N018 == null ) Global.setVar( "HR7020N018", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N018", gVarDateFormat.format( N018 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N018", "" ); } // AZBEANF2.2570
    	// -- expirationDate // AZBEANF2.2585
    	if ( N019 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N019", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N019 == null ) Global.setVar( "HR7020N019", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N019", N019.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N019", "" ); } // AZBEANF2.2570
    	// -- isLevelIi // AZBEANF2.2585
    	if ( N020 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N020", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N020 == null ) Global.setVar( "HR7020N020", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N020", N020.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N020", "" ); } // AZBEANF2.2570
    	// -- isLevelIii // AZBEANF2.2585
    	if ( N021 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N021", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N021 == null ) Global.setVar( "HR7020N021", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N021", N021.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N021", "" ); } // AZBEANF2.2570
    	// -- isShowRisePlanningMessages // AZBEANF2.2585
    	if ( N022 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N022", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N022 == null ) Global.setVar( "HR7020N022", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N022", N022.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N022", "" ); } // AZBEANF2.2570
    	// -- costRate // AZBEANF2.2585
    	if ( N023 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N023", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N023 == null ) Global.setVar( "HR7020N023", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N023", N023.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N023", "" ); } // AZBEANF2.2570
    	// -- billingRate // AZBEANF2.2585
    	if ( N024 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N024", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N024 == null ) Global.setVar( "HR7020N024", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N024", N024.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N024", "" ); } // AZBEANF2.2570
    	// -- isUserLogin // AZBEANF2.2585
    	if ( N025 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N025", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N025 == null ) Global.setVar( "HR7020N025", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N025", N025.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N025", "" ); } // AZBEANF2.2570
    	// -- isAllowOutsideProcessRecei // AZBEANF2.2585
    	if ( N026 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N026", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N026 == null ) Global.setVar( "HR7020N026", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N026", gVarDateFormat.format( N026 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N026", "" ); } // AZBEANF2.2570
    	// -- clockInDateTime // AZBEANF2.2585
    	if ( N027 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N027", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N027 == null ) Global.setVar( "HR7020N027", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N027", gVarDateFormat.format( N027 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N027", "" ); } // AZBEANF2.2570
    	// -- clockOutDateTime // AZBEANF2.2585
    	if ( N028 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N028", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N028 == null ) Global.setVar( "HR7020N028", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N028", N028.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N028", "" ); } // AZBEANF2.2570
    	// -- isAllowEditSelected // AZBEANF2.2585
    	if ( N029 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N029", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N029 == null ) Global.setVar( "HR7020N029", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N029", N029.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N029", "" ); } // AZBEANF2.2570
    	// -- isAllowDeleteSelected // AZBEANF2.2585
    	if ( N030 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N030", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N030 == null ) Global.setVar( "HR7020N030", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N030", N030.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N030", "" ); } // AZBEANF2.2570
    	// -- isShowAccountingMenu // AZBEANF2.2585
    	if ( N031 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N031", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N031 == null ) Global.setVar( "HR7020N031", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N031", N031.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N031", "" ); } // AZBEANF2.2570
    	// -- isAllowKillLinkedRecords // AZBEANF2.2585
    	if ( N032 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N032", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N032 == null ) Global.setVar( "HR7020N032", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N032", N032.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N032", "" ); } // AZBEANF2.2570
    	// -- isOldIsHidden // AZBEANF2.2585
    	if ( N033 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N033", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N033 == null ) Global.setVar( "HR7020N033", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N033", N033.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N033", "" ); } // AZBEANF2.2570
    	// -- isShowEquipmentLoads // AZBEANF2.2585
    	if ( N034 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N034", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N034 == null ) Global.setVar( "HR7020N034", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N034", N034.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N034", "" ); } // AZBEANF2.2570
    	// -- isAllowLookupEdit // AZBEANF2.2585
    	if ( N035 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N035", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N035 == null ) Global.setVar( "HR7020N035", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N035", N035.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N035", "" ); } // AZBEANF2.2570
    	// -- directExtension // AZBEANF2.2585
    	if ( N036 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N036", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N036 == null ) Global.setVar( "HR7020N036", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N036", N036.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N036", "" ); } // AZBEANF2.2570
    	// -- isTempEmployee // AZBEANF2.2585
    	if ( N037 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N037", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N037 == null ) Global.setVar( "HR7020N037", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N037", N037.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N037", "" ); } // AZBEANF2.2570
    	// -- isCustomerManager // AZBEANF2.2585
    	if ( N038 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N038", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N038 == null ) Global.setVar( "HR7020N038", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N038", N038.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N038", "" ); } // AZBEANF2.2570
    	// -- isShowPaintShopMenu // AZBEANF2.2585
    	if ( N039 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N039", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N039 == null ) Global.setVar( "HR7020N039", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N039", N039.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N039", "" ); } // AZBEANF2.2570
    	// -- isShowInventoryMenu // AZBEANF2.2585
    	if ( N040 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N040", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N040 == null ) Global.setVar( "HR7020N040", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N040", N040.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N040", "" ); } // AZBEANF2.2570
    	// -- isOnsite // AZBEANF2.2585
    	if ( N041 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N041", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N041 == null ) Global.setVar( "HR7020N041", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N041", N041.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N041", "" ); } // AZBEANF2.2570
    	// -- isClockedOnJob // AZBEANF2.2585
    	if ( N042 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N042", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N042 == null ) Global.setVar( "HR7020N042", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N042", N042.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N042", "" ); } // AZBEANF2.2570
    	// -- isShowLogin // AZBEANF2.2585
    	if ( N043 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N043", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N043 == null ) Global.setVar( "HR7020N043", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N043", N043.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N043", "" ); } // AZBEANF2.2570
    	// -- isShowBillingMenu // AZBEANF2.2585
    	if ( N044 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N044", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N044 == null ) Global.setVar( "HR7020N044", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N044", N044.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N044", "" ); } // AZBEANF2.2570
    	// -- isControlledUnclassifiedInformation // AZBEANF2.2585
    	if ( N045 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N045", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N045 == null ) Global.setVar( "HR7020N045", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N045", N045.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N045", "" ); } // AZBEANF2.2570
    	// -- isItar // AZBEANF2.2585
    	if ( N046 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N046", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N046 == null ) Global.setVar( "HR7020N046", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N046", N046.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N046", "" ); } // AZBEANF2.2570
    	// -- isHideMenu // AZBEANF2.2585
    	if ( N047 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N047", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N047 == null ) Global.setVar( "HR7020N047", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N047", N047.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N047", "" ); } // AZBEANF2.2570
    	// -- isAutoLogOnToArea // AZBEANF2.2585
    	if ( N048 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N048", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N048 == null ) Global.setVar( "HR7020N048", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N048", N048.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N048", "" ); } // AZBEANF2.2570
    	// -- isAllowPlanningAtOrderEntry // AZBEANF2.2585
    	if ( N049 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N049", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N049 == null ) Global.setVar( "HR7020N049", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N049", N049.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N049", "" ); } // AZBEANF2.2570
    	// -- isAllowOnlyPrintersInUserList // AZBEANF2.2585
    	if ( N050 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N050", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N050 == null ) Global.setVar( "HR7020N050", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N050", N050.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N050", "" ); } // AZBEANF2.2570
    	// -- isOkToChangeSite // AZBEANF2.2585
    	if ( N051 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N051", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N051 == null ) Global.setVar( "HR7020N051", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N051", N051.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N051", "" ); } // AZBEANF2.2570
    	// -- isOperator // AZBEANF2.2585
    	if ( N052 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N052", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N052 == null ) Global.setVar( "HR7020N052", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N052", N052.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N052", "" ); } // AZBEANF2.2570
    	// -- isTrackTime // AZBEANF2.2585
    	if ( N053 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N053", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N053 == null ) Global.setVar( "HR7020N053", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N053", N053.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N053", "" ); } // AZBEANF2.2570
    	// -- detailsPerDay // AZBEANF2.2585
    	if ( N054 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N054", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N054 == null ) Global.setVar( "HR7020N054", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N054", N054.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N054", "" ); } // AZBEANF2.2570
    	// -- laborAllocationRate // AZBEANF2.2585
    	if ( N056 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N056", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N056 == null ) Global.setVar( "HR7020N056", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N056", N056.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N056", "" ); } // AZBEANF2.2570
    	// -- isAlert1List // AZBEANF2.2585
    	if ( N057 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N057", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N057 == null ) Global.setVar( "HR7020N057", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N057", N057.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N057", "" ); } // AZBEANF2.2570
    	// -- isAlert2List // AZBEANF2.2585
    	if ( N058 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N058", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N058 == null ) Global.setVar( "HR7020N058", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N058", N058.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N058", "" ); } // AZBEANF2.2570
    	// -- isAlert3List // AZBEANF2.2585
    	if ( N059 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N059", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N059 == null ) Global.setVar( "HR7020N059", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N059", gVarDateFormat.format( N059 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N059", "" ); } // AZBEANF2.2570
    	// -- currentPayDate // AZBEANF2.2585
    	if ( N060 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N060", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N060 == null ) Global.setVar( "HR7020N060", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N060", N060.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N060", "" ); } // AZBEANF2.2570
    	// -- isMayChangeIndex // AZBEANF2.2585
    	if ( N061 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N061", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N061 == null ) Global.setVar( "HR7020N061", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N061", N061.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N061", "" ); } // AZBEANF2.2570
    	// -- isMayFindLinks // AZBEANF2.2585
    	if ( N062 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N062", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N062 == null ) Global.setVar( "HR7020N062", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N062", N062.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N062", "" ); } // AZBEANF2.2570
    	// -- isMayHideRecords // AZBEANF2.2585
    	if ( N063 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N063", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N063 == null ) Global.setVar( "HR7020N063", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N063", N063.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N063", "" ); } // AZBEANF2.2570
    	// -- isMayRevealRecords // AZBEANF2.2585
    	if ( N064 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N064", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N064 == null ) Global.setVar( "HR7020N064", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N064", N064.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N064", "" ); } // AZBEANF2.2570
    	// -- isMayDumpToExcel // AZBEANF2.2585
    	if ( N065 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N065", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N065 == null ) Global.setVar( "HR7020N065", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N065", N065.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N065", "" ); } // AZBEANF2.2570
    	// -- isMayAccessSettings // AZBEANF2.2585
    	if ( N068 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N068", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N068 == null ) Global.setVar( "HR7020N068", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N068", N068.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N068", "" ); } // AZBEANF2.2570
    	// -- isMayAccessFileNotes // AZBEANF2.2585
    	if ( N069 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N069", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N069 == null ) Global.setVar( "HR7020N069", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N069", N069.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N069", "" ); } // AZBEANF2.2570
    	// -- isMayUseEntireIndex // AZBEANF2.2585
    	if ( N070 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N070", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N070 == null ) Global.setVar( "HR7020N070", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N070", N070.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N070", "" ); } // AZBEANF2.2570
    	// -- isMayLockALayout // AZBEANF2.2585
    	if ( N071 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N071", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N071 == null ) Global.setVar( "HR7020N071", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N071", N071.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N071", "" ); } // AZBEANF2.2570
    	// -- isMayImportCSV // AZBEANF2.2585
    	if ( N073 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N073", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N073 == null ) Global.setVar( "HR7020N073", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N073", N073.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N073", "" ); } // AZBEANF2.2570
    	// -- isReviewRequired // AZBEANF2.2585
    	if ( N074 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N074", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N074 == null ) Global.setVar( "HR7020N074", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N074", N074.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N074", "" ); } // AZBEANF2.2570
    	// -- isOk // AZBEANF2.2585
    	if ( N075 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N075", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N075 == null ) Global.setVar( "HR7020N075", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N075", N075.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N075", "" ); } // AZBEANF2.2570
    	// -- isLockAccess // AZBEANF2.2585
    	if ( N076 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N076", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N076 == null ) Global.setVar( "HR7020N076", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N076", N076.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N076", "" ); } // AZBEANF2.2570
    	// -- isHidden // AZBEANF2.2585
    	if ( N077 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N077", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N077 == null ) Global.setVar( "HR7020N077", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N077", N077.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N077", "" ); } // AZBEANF2.2570
    	// -- isSelectTick // AZBEANF2.2585
    	if ( N078 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N078", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N078 == null ) Global.setVar( "HR7020N078", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N078", N078.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N078", "" ); } // AZBEANF2.2570
    	// -- isSelectFlag // AZBEANF2.2585
    	if ( N079 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N079", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N079 == null ) Global.setVar( "HR7020N079", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N079", N079.toString() ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N079", "" ); } // AZBEANF2.2570
    	// -- revisedTime // AZBEANF2.2585
    	if ( N080 == null ) // AZBEANF2.1725
    		Global.setVar( "HR7020N080", "" ); // AZBEANF2.1740
    	else // AZBEANF2.1755
    		try { // AZBEANF2.2510
    			if ( N080 == null ) Global.setVar( "HR7020N080", "" ); // AZBEANF2.2530
    			else Global.setVar( "HR7020N080", gVarDateFormat.format( N080 ) ); } // AZBEANF2.2550
    		 catch ( Exception ignored ) { Global.setVar( "HR7020N080", "" ); } // AZBEANF2.2570
    	// -- revisedDate // AZBEANF2.2585
    	Global.setVar( "HR7020notes", notes == null ? "" : notes ); // AZBEANF2.1795
    } // AZBEANF2.1810
    // AZBEAN04 Navigation Functions // AZBEAN04.1035
    public void next() { // AZBEAN04.2015
    	try { // AZBEAN04.2025
    		ResultSet rsData = Global.executeQuery( "SELECT personId" // AZBEAN04.2060
    			+" FROM aphrPerson WHERE personId >= '" +C000 +"' ORDER BY personId " ); // AZBEAN04.2110
    		rsData.next(); // AZBEAN04.2125
    		rsData.next(); // AZBEAN04.2140
    			readData( rsData.getString( "personId" ), false ); // AZBEAN04.2220
    		rsData.close(); } catch( Exception ignore ){} // AZBEAN04.2235
    } // AZBEAN04.2245
    public void previous() { // AZBEAN04.3015
    	try { //BEAN04.3025
    ResultSet rsData = Global.executeQuery("SELECT personId FROM aphrPerson WHERE  personId<='"+C000+"'  ORDER BY personId DESC");//BEAN04.3095
    rsData.next();//BEAN04.3110
    rsData.next();//BEAN04.3125
    //BEAN04.3130
    readData(rsData.getString("personId"),false);rsData.close();}//BEAN04.3210
    catch(Exception e){}//BEAN04.3225
    }//BEAN04.3235
    public void last(){//BEAN04.4015
    try{//BEAN04.4025
    ResultSet rsData = Global.executeQuery("SELECT personId FROM aphrPerson WHERE  1=1  ORDER BY personId" );//BEAN04.4105
    rsData.last();//BEAN04.4120
    readData(rsData.getString("personId"),false);rsData.close();}//BEAN04.4160
    catch(Exception e){padData();}//BEAN04.4175
    }//BEAN04.4185
    public void first(){//BEAN04.5015
    try{//BEAN04.5025
    ResultSet rsData = Global.executeQuery("SELECT personId FROM aphrPerson ORDER BY personId" );//BEAN04.5080
    rsData.first();//BEAN04.5095
    readData(rsData.getString("personId"),false);rsData.close();}//BEAN04.5135
    catch(Exception e){padData();}//BEAN04.5150
    }//BEAN04.5160
    // AZBEANG1 Write Read // AZBEANG1.140
    public boolean writeData() { // AZBEANG1.155
    	varArray<String> colNames = new varArray<>(); // AZBEANG1.170
    	varArray<Object> colValues = new varArray<>(); // AZBEANG1.185
    	varArray<Integer> sqlTypes = new varArray<>(); // AZBEANG1.200
    	varArray<String> keyNames = new varArray<>(); // AZBEANG1.215
    	varArray<Object> keyValues = new varArray<>(); // AZBEANG1.230
    	colNames.add( "personDesc" ); // AZBEANG1.1230
    	if ( A001 == null ) A001=""; // AZBEANG1.1260
    	colValues.add( A001.substring( 0, Math.min( A001.length(), 90 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "loginPassword" ); // AZBEANG1.1230
    	if ( A002 == null ) A002=""; // AZBEANG1.1260
    	colValues.add( A002.substring( 0, Math.min( A002.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "securityGroupId" ); // AZBEANG1.1230
    	if ( A003 == null ) A003=""; // AZBEANG1.1260
    	colValues.add( A003.substring( 0, Math.min( A003.length(), 1 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "securityLevelId" ); // AZBEANG1.1230
    	if ( A004 == null ) A004=""; // AZBEANG1.1260
    	colValues.add( A004.substring( 0, Math.min( A004.length(), 1 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "frozenPlanPassword" ); // AZBEANG1.1230
    	if ( A005 == null ) A005=""; // AZBEANG1.1260
    	colValues.add( A005.substring( 0, Math.min( A005.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "mailServer" ); // AZBEANG1.1230
    	if ( A006 == null ) A006=""; // AZBEANG1.1260
    	colValues.add( A006.substring( 0, Math.min( A006.length(), 50 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "departmentId" ); // AZBEANG1.1230
    	if ( A007 == null ) A007=""; // AZBEANG1.1260
    	colValues.add( A007.substring( 0, Math.min( A007.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "titleId" ); // AZBEANG1.1230
    	if ( A008 == null ) A008=""; // AZBEANG1.1260
    	colValues.add( A008.substring( 0, Math.min( A008.length(), 30 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "salutation" ); // AZBEANG1.1230
    	if ( A009 == null ) A009=""; // AZBEANG1.1260
    	colValues.add( A009.substring( 0, Math.min( A009.length(), 10 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "firstName" ); // AZBEANG1.1230
    	if ( A010 == null ) A010=""; // AZBEANG1.1260
    	colValues.add( A010.substring( 0, Math.min( A010.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "middleName" ); // AZBEANG1.1230
    	if ( A011 == null ) A011=""; // AZBEANG1.1260
    	colValues.add( A011.substring( 0, Math.min( A011.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "lastName" ); // AZBEANG1.1230
    	if ( A012 == null ) A012=""; // AZBEANG1.1260
    	colValues.add( A012.substring( 0, Math.min( A012.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "browserModule" ); // AZBEANG1.1230
    	if ( A013 == null ) A013=""; // AZBEANG1.1260
    	colValues.add( A013.substring( 0, Math.min( A013.length(), 2 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "browserTable" ); // AZBEANG1.1230
    	if ( A014 == null ) A014=""; // AZBEANG1.1260
    	colValues.add( A014.substring( 0, Math.min( A014.length(), 4 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "launchBrowser" ); // AZBEANG1.1230
    	if ( A015 == null ) A015=""; // AZBEANG1.1260
    	colValues.add( A015.substring( 0, Math.min( A015.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "launchProductionBrowser" ); // AZBEANG1.1230
    	if ( A016 == null ) A016=""; // AZBEANG1.1260
    	colValues.add( A016.substring( 0, Math.min( A016.length(), 12 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "launchProductionItem" ); // AZBEANG1.1230
    	if ( A017 == null ) A017=""; // AZBEANG1.1260
    	colValues.add( A017.substring( 0, Math.min( A017.length(), 4 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "visualShopUser" ); // AZBEANG1.1230
    	if ( A018 == null ) A018=""; // AZBEANG1.1260
    	colValues.add( A018.substring( 0, Math.min( A018.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "productionLineId" ); // AZBEANG1.1230
    	if ( A019 == null ) A019=""; // AZBEANG1.1260
    	colValues.add( A019.substring( 0, Math.min( A019.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "processLineId" ); // AZBEANG1.1230
    	if ( A020 == null ) A020=""; // AZBEANG1.1260
    	colValues.add( A020.substring( 0, Math.min( A020.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "email" ); // AZBEANG1.1230
    	if ( A021 == null ) A021=""; // AZBEANG1.1260
    	colValues.add( A021.substring( 0, Math.min( A021.length(), 50 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "mailUser" ); // AZBEANG1.1230
    	if ( A022 == null ) A022=""; // AZBEANG1.1260
    	colValues.add( A022.substring( 0, Math.min( A022.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "mailPass" ); // AZBEANG1.1230
    	if ( A023 == null ) A023=""; // AZBEANG1.1260
    	colValues.add( A023.substring( 0, Math.min( A023.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "workOrderId" ); // AZBEANG1.1230
    	if ( A024 == null ) A024=""; // AZBEANG1.1260
    	colValues.add( A024.substring( 0, Math.min( A024.length(), 8 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "workOrderStopsId" ); // AZBEANG1.1230
    	if ( A025 == null ) A025=""; // AZBEANG1.1260
    	colValues.add( A025.substring( 0, Math.min( A025.length(), 4 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "notificationEmail" ); // AZBEANG1.1230
    	if ( A026 == null ) A026=""; // AZBEANG1.1260
    	colValues.add( A026.substring( 0, Math.min( A026.length(), 95 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "inputSubfolder" ); // AZBEANG1.1230
    	if ( A027 == null ) A027=""; // AZBEANG1.1260
    	colValues.add( A027.substring( 0, Math.min( A027.length(), 90 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "employeeStamp" ); // AZBEANG1.1230
    	if ( A028 == null ) A028=""; // AZBEANG1.1260
    	colValues.add( A028.substring( 0, Math.min( A028.length(), 12 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "defaultActivity" ); // AZBEANG1.1230
    	if ( A029 == null ) A029=""; // AZBEANG1.1260
    	colValues.add( A029.substring( 0, Math.min( A029.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "shiftCodeId" ); // AZBEANG1.1230
    	if ( A030 == null ) A030=""; // AZBEANG1.1260
    	colValues.add( A030.substring( 0, Math.min( A030.length(), 2 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "supervisor" ); // AZBEANG1.1230
    	if ( A031 == null ) A031=""; // AZBEANG1.1260
    	colValues.add( A031.substring( 0, Math.min( A031.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "defaultAsset" ); // AZBEANG1.1230
    	if ( A032 == null ) A032=""; // AZBEANG1.1260
    	colValues.add( A032.substring( 0, Math.min( A032.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "osUser" ); // AZBEANG1.1230
    	if ( A033 == null ) A033=""; // AZBEANG1.1260
    	colValues.add( A033.substring( 0, Math.min( A033.length(), 90 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "defaultLook" ); // AZBEANG1.1230
    	if ( A034 == null ) A034=""; // AZBEANG1.1260
    	colValues.add( A034.substring( 0, Math.min( A034.length(), 90 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "scannerSubfolder" ); // AZBEANG1.1230
    	colValues.add( A035 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "cameraSubfolder" ); // AZBEANG1.1230
    	colValues.add( A036 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "locationCodeId" ); // AZBEANG1.1230
    	if ( A037 == null ) A037=""; // AZBEANG1.1260
    	colValues.add( A037.substring( 0, Math.min( A037.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "activeRating" ); // AZBEANG1.1230
    	if ( A040 == null ) A040=""; // AZBEANG1.1260
    	colValues.add( A040.substring( 0, Math.min( A040.length(), 6 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "productionStamp" ); // AZBEANG1.1230
    	if ( A041 == null ) A041=""; // AZBEANG1.1260
    	colValues.add( A041.substring( 0, Math.min( A041.length(), 12 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "currentAsset" ); // AZBEANG1.1230
    	if ( A042 == null ) A042=""; // AZBEANG1.1260
    	colValues.add( A042.substring( 0, Math.min( A042.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "currentToolingTag" ); // AZBEANG1.1230
    	if ( A043 == null ) A043=""; // AZBEANG1.1260
    	colValues.add( A043.substring( 0, Math.min( A043.length(), 12 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "outputDeviceId" ); // AZBEANG1.1230
    	if ( A044 == null ) A044=""; // AZBEANG1.1260
    	colValues.add( A044.substring( 0, Math.min( A044.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "languageId" ); // AZBEANG1.1230
    	if ( A045 == null ) A045=""; // AZBEANG1.1260
    	colValues.add( A045.substring( 0, Math.min( A045.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "companyId" ); // AZBEANG1.1230
    	if ( A046 == null ) A046=""; // AZBEANG1.1260
    	colValues.add( A046.substring( 0, Math.min( A046.length(), 3 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "fileSystemId" ); // AZBEANG1.1230
    	if ( A047 == null ) A047=""; // AZBEANG1.1260
    	colValues.add( A047.substring( 0, Math.min( A047.length(), 4 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "operatorType" ); // AZBEANG1.1230
    	if ( A048 == null ) A048=""; // AZBEANG1.1260
    	colValues.add( A048.substring( 0, Math.min( A048.length(), 3 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "operatorLevel" ); // AZBEANG1.1230
    	if ( A049 == null ) A049=""; // AZBEANG1.1260
    	colValues.add( A049.substring( 0, Math.min( A049.length(), 3 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "cellPhone" ); // AZBEANG1.1230
    	if ( A050 == null ) A050=""; // AZBEANG1.1260
    	colValues.add( A050.substring( 0, Math.min( A050.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "smsText" ); // AZBEANG1.1230
    	if ( A051 == null ) A051=""; // AZBEANG1.1260
    	colValues.add( A051.substring( 0, Math.min( A051.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "directPhone" ); // AZBEANG1.1230
    	if ( A052 == null ) A052=""; // AZBEANG1.1260
    	colValues.add( A052.substring( 0, Math.min( A052.length(), 20 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "comment" ); // AZBEANG1.1230
    	colValues.add( A053 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "networkSecurityGroupId" ); // AZBEANG1.1230
    	if ( A054 == null ) A054=""; // AZBEANG1.1260
    	colValues.add( A054.substring( 0, Math.min( A054.length(), 20 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "barCodeId" ); // AZBEANG1.1230
    	if ( A055 == null ) A055=""; // AZBEANG1.1260
    	colValues.add( A055.substring( 0, Math.min( A055.length(), 12 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "certificationSpecification" ); // AZBEANG1.1230
    	if ( A056 == null ) A056=""; // AZBEANG1.1260
    	colValues.add( A056.substring( 0, Math.min( A056.length(), 30 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "myDefaultSite" ); // AZBEANG1.1230
    	if ( A059 == null ) A059=""; // AZBEANG1.1260
    	colValues.add( A059.substring( 0, Math.min( A059.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "invoiceBatchId" ); // AZBEANG1.1230
    	if ( A060 == null ) A060=""; // AZBEANG1.1260
    	colValues.add( A060.substring( 0, Math.min( A060.length(), 6 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "paymentsBatchId" ); // AZBEANG1.1230
    	if ( A061 == null ) A061=""; // AZBEANG1.1260
    	colValues.add( A061.substring( 0, Math.min( A061.length(), 6 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "paymentId" ); // AZBEANG1.1230
    	if ( A062 == null ) A062=""; // AZBEANG1.1260
    	colValues.add( A062.substring( 0, Math.min( A062.length(), 6 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "currentCheckNumber" ); // AZBEANG1.1230
    	if ( A063 == null ) A063=""; // AZBEANG1.1260
    	colValues.add( A063.substring( 0, Math.min( A063.length(), 10 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "alert1Label" ); // AZBEANG1.1230
    	if ( A070 == null ) A070=""; // AZBEANG1.1260
    	colValues.add( A070.substring( 0, Math.min( A070.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "alert2Label" ); // AZBEANG1.1230
    	if ( A071 == null ) A071=""; // AZBEANG1.1260
    	colValues.add( A071.substring( 0, Math.min( A071.length(), 30 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "alert3Label" ); // AZBEANG1.1230
    	if ( A072 == null ) A072=""; // AZBEANG1.1260
    	colValues.add( A072.substring( 0, Math.min( A072.length(), 30 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "alert1Message" ); // AZBEANG1.1230
    	colValues.add( A073 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "alert2Message" ); // AZBEANG1.1230
    	colValues.add( A074 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "alert3Message" ); // AZBEANG1.1230
    	colValues.add( A075 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "siteId" ); // AZBEANG1.1230
    	if ( A118 == null ) A118=""; // AZBEANG1.1260
    	colValues.add( A118.substring( 0, Math.min( A118.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "revisedBy" ); // AZBEANG1.1230
    	if ( A120 == null ) A120=""; // AZBEANG1.1260
    	colValues.add( A120.substring( 0, Math.min( A120.length(), 6 ) ).trim() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "personId" ); // AZBEANG1.1230
    	if ( C000 == null ) C000=""; // AZBEANG1.1260
    	colValues.add( C000.substring( 0, Math.min( C000.length(), 6 ) ).trim().toUpperCase() ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "String" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "setUpDate" ); // AZBEANG1.1230
    	colValues.add( N000 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "hireDate" ); // AZBEANG1.1230
    	colValues.add( N001 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "reviewDate" ); // AZBEANG1.1230
    	colValues.add( N002 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "birthDate" ); // AZBEANG1.1230
    	colValues.add( N003 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "terminationDate" ); // AZBEANG1.1230
    	colValues.add( N004 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isShowWorkOrderMenu" ); // AZBEANG1.1230
    	colValues.add( N005 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "checkAmount" ); // AZBEANG1.1230
    	colValues.add( N006 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isIncludeOnNotifications" ); // AZBEANG1.1230
    	colValues.add( N007 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "invoiceDate" ); // AZBEANG1.1230
    	colValues.add( N008 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isHideUserLogin" ); // AZBEANG1.1230
    	colValues.add( N009 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isTurnOnActivityLog" ); // AZBEANG1.1230
    	colValues.add( N010 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAllowEmail" ); // AZBEANG1.1230
    	colValues.add( N011 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isTrainingMode" ); // AZBEANG1.1230
    	colValues.add( N012 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAllowProductionRelease" ); // AZBEANG1.1230
    	colValues.add( N013 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAllowQualityRelease" ); // AZBEANG1.1230
    	colValues.add( N014 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isCreateFolders" ); // AZBEANG1.1230
    	colValues.add( N015 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAllowFrozenPlanEdit" ); // AZBEANG1.1230
    	colValues.add( N016 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isShowAdministrationMenu" ); // AZBEANG1.1230
    	colValues.add( N017 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "expirationDate" ); // AZBEANG1.1230
    	colValues.add( N018 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isLevelIi" ); // AZBEANG1.1230
    	colValues.add( N019 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isLevelIii" ); // AZBEANG1.1230
    	colValues.add( N020 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isShowRisePlanningMessages" ); // AZBEANG1.1230
    	colValues.add( N021 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "costRate" ); // AZBEANG1.1230
    	colValues.add( N022 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "billingRate" ); // AZBEANG1.1230
    	colValues.add( N023 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isUserLogin" ); // AZBEANG1.1230
    	colValues.add( N024 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAllowOutsideProcessRecei" ); // AZBEANG1.1230
    	colValues.add( N025 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "clockInDateTime" ); // AZBEANG1.1230
    	colValues.add( N026 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Timestamp" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "clockOutDateTime" ); // AZBEANG1.1230
    	colValues.add( N027 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Timestamp" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAllowEditSelected" ); // AZBEANG1.1230
    	colValues.add( N028 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAllowDeleteSelected" ); // AZBEANG1.1230
    	colValues.add( N029 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isShowAccountingMenu" ); // AZBEANG1.1230
    	colValues.add( N030 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAllowKillLinkedRecords" ); // AZBEANG1.1230
    	colValues.add( N031 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isOldIsHidden" ); // AZBEANG1.1230
    	colValues.add( N032 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isShowEquipmentLoads" ); // AZBEANG1.1230
    	colValues.add( N033 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAllowLookupEdit" ); // AZBEANG1.1230
    	colValues.add( N034 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "directExtension" ); // AZBEANG1.1230
    	colValues.add( N035 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isTempEmployee" ); // AZBEANG1.1230
    	colValues.add( N036 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isCustomerManager" ); // AZBEANG1.1230
    	colValues.add( N037 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isShowPaintShopMenu" ); // AZBEANG1.1230
    	colValues.add( N038 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isShowInventoryMenu" ); // AZBEANG1.1230
    	colValues.add( N039 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isOnsite" ); // AZBEANG1.1230
    	colValues.add( N040 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isClockedOnJob" ); // AZBEANG1.1230
    	colValues.add( N041 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isShowLogin" ); // AZBEANG1.1230
    	colValues.add( N042 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isShowBillingMenu" ); // AZBEANG1.1230
    	colValues.add( N043 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isControlledUnclassifiedInformation" ); // AZBEANG1.1230
    	colValues.add( N044 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isItar" ); // AZBEANG1.1230
    	colValues.add( N045 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isHideMenu" ); // AZBEANG1.1230
    	colValues.add( N046 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAutoLogOnToArea" ); // AZBEANG1.1230
    	colValues.add( N047 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAllowPlanningAtOrderEntry" ); // AZBEANG1.1230
    	colValues.add( N048 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAllowOnlyPrintersInUserList" ); // AZBEANG1.1230
    	colValues.add( N049 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isOkToChangeSite" ); // AZBEANG1.1230
    	colValues.add( N050 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isOperator" ); // AZBEANG1.1230
    	colValues.add( N051 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isTrackTime" ); // AZBEANG1.1230
    	colValues.add( N052 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "detailsPerDay" ); // AZBEANG1.1230
    	colValues.add( N053 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Int" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "laborAllocationRate" ); // AZBEANG1.1230
    	colValues.add( N054 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAlert1List" ); // AZBEANG1.1230
    	colValues.add( N056 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAlert2List" ); // AZBEANG1.1230
    	colValues.add( N057 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isAlert3List" ); // AZBEANG1.1230
    	colValues.add( N058 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "currentPayDate" ); // AZBEANG1.1230
    	colValues.add( N059 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isMayChangeIndex" ); // AZBEANG1.1230
    	colValues.add( N060 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isMayFindLinks" ); // AZBEANG1.1230
    	colValues.add( N061 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isMayHideRecords" ); // AZBEANG1.1230
    	colValues.add( N062 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isMayRevealRecords" ); // AZBEANG1.1230
    	colValues.add( N063 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isMayDumpToExcel" ); // AZBEANG1.1230
    	colValues.add( N064 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isMayAccessSettings" ); // AZBEANG1.1230
    	colValues.add( N065 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isMayAccessFileNotes" ); // AZBEANG1.1230
    	colValues.add( N068 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isMayUseEntireIndex" ); // AZBEANG1.1230
    	colValues.add( N069 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isMayLockALayout" ); // AZBEANG1.1230
    	colValues.add( N070 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isMayImportCSV" ); // AZBEANG1.1230
    	colValues.add( N071 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isReviewRequired" ); // AZBEANG1.1230
    	colValues.add( N073 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isOk" ); // AZBEANG1.1230
    	colValues.add( N074 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isLockAccess" ); // AZBEANG1.1230
    	colValues.add( N075 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isHidden" ); // AZBEANG1.1230
    	colValues.add( N076 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSelectTick" ); // AZBEANG1.1230
    	colValues.add( N077 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "isSelectFlag" ); // AZBEANG1.1230
    	colValues.add( N078 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Boolean" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "revisedTime" ); // AZBEANG1.1230
    	colValues.add( N079 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Double" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	colNames.add( "revisedDate" ); // AZBEANG1.1230
    	colValues.add( N080 ); // AZBEANG1.1315
    	sqlTypes.add( Global.sqlSyntax.getSqlType( "Date" ) ); // AZBEANG1.1330
    	// -- // AZBEANG1.1345
    	keyNames.add( "personId" ); // AZBEANG1.1370
    	keyValues.add( C000 ); // AZBEANG1.1385
    	// -- // AZBEANG1.1400
    	return Global.sqlSyntax.doBeanWrite( "aphrPerson", colNames, colValues, sqlTypes, keyNames, keyValues ); // AZBEANG1.1435
    } // AZBEANG1.1450
    //AZBEAN05 Delete Data//BEAN05.1035
    public boolean deleteData(String r_key0){//BEAN05.1075
    padData();//BEAN05.1160
    beanAll tmpDeleteBean=new beanAll("HR","7020");//BEAN05.1175
    return tmpDeleteBean.deleteData(new varArray<String>( r_key0 ));//BEAN05.1215
    }//BEAN05.1230
    public String getAttachmentsPath(){//BEAN05.1260
    beanAll tmpBean=new beanAll("HR","7020");//BEAN05.1275
    tmpBean.readData(new varArray<String>( C000 ));//BEAN05.1302
    return tmpBean.getAttachmentPath();//BEAN05.1340
    }//BEAN05.1355
    /** filepaths to pictures of this type */ // AZBEAN05.1370
    public java.util.List<String> getAllAttachmentPaths() { // AZBEAN05.1385
    	beanAll findsFolders = new beanAll( "HR", "7020" ); // AZBEAN05.1405
    	findsFolders.readData( new varArray<String>( C000 ) ); // AZBEAN05.1450
    	return findsFolders.getAttachmentPaths(); // AZBEAN05.1465
    } // AZBEAN05.1480
    // AZBEANH1 Pad Data // AZBEANH1.135
    public void padData() { // AZBEANH1.150
    	numResults = 0; activeData = false; // AZBEANH1.165
    	A001 = ""; SA001 = A001; // personDesc // AZBEANH1.2040
    	A002 = ""; SA002 = A002; // loginPassword // AZBEANH1.2040
    	A003 = ""; SA003 = A003; // securityGroupId // AZBEANH1.2040
    	A004 = ""; SA004 = A004; // securityLevelId // AZBEANH1.2040
    	A005 = ""; SA005 = A005; // frozenPlanPassword // AZBEANH1.2040
    	A006 = ""; SA006 = A006; // mailServer // AZBEANH1.2040
    	A007 = ""; SA007 = A007; // departmentId // AZBEANH1.2040
    	A008 = ""; SA008 = A008; // titleId // AZBEANH1.2040
    	A009 = ""; SA009 = A009; // salutation // AZBEANH1.2040
    	A010 = ""; SA010 = A010; // firstName // AZBEANH1.2040
    	A011 = ""; SA011 = A011; // middleName // AZBEANH1.2040
    	A012 = ""; SA012 = A012; // lastName // AZBEANH1.2040
    	A013 = ""; SA013 = A013; // browserModule // AZBEANH1.2040
    	A014 = ""; SA014 = A014; // browserTable // AZBEANH1.2040
    	A015 = ""; SA015 = A015; // launchBrowser // AZBEANH1.2040
    	A016 = ""; SA016 = A016; // launchProductionBrowser // AZBEANH1.2040
    	A017 = ""; SA017 = A017; // launchProductionItem // AZBEANH1.2040
    	A018 = ""; SA018 = A018; // visualShopUser // AZBEANH1.2040
    	A019 = ""; SA019 = A019; // productionLineId // AZBEANH1.2040
    	A020 = ""; SA020 = A020; // processLineId // AZBEANH1.2040
    	A021 = ""; SA021 = A021; // email // AZBEANH1.2040
    	A022 = ""; SA022 = A022; // mailUser // AZBEANH1.2040
    	A023 = ""; SA023 = A023; // mailPass // AZBEANH1.2040
    	A024 = ""; SA024 = A024; // workOrderId // AZBEANH1.2040
    	A025 = ""; SA025 = A025; // workOrderStopsId // AZBEANH1.2040
    	A026 = ""; SA026 = A026; // notificationEmail // AZBEANH1.2040
    	A027 = ""; SA027 = A027; // inputSubfolder // AZBEANH1.2040
    	A028 = ""; SA028 = A028; // employeeStamp // AZBEANH1.2040
    	A029 = ""; SA029 = A029; // defaultActivity // AZBEANH1.2040
    	A030 = ""; SA030 = A030; // shiftCodeId // AZBEANH1.2040
    	A031 = ""; SA031 = A031; // supervisor // AZBEANH1.2040
    	A032 = ""; SA032 = A032; // defaultAsset // AZBEANH1.2040
    	A033 = ""; SA033 = A033; // osUser // AZBEANH1.2040
    	A034 = ""; SA034 = A034; // defaultLook // AZBEANH1.2040
    	A035 = ""; SA035 = ""; // scannerSubfolder // AZBEANH1.2235
    	A036 = ""; SA036 = ""; // cameraSubfolder // AZBEANH1.2235
    	A037 = ""; SA037 = A037; // locationCodeId // AZBEANH1.2040
    	A040 = ""; SA040 = A040; // activeRating // AZBEANH1.2040
    	A041 = ""; SA041 = A041; // productionStamp // AZBEANH1.2040
    	A042 = ""; SA042 = A042; // currentAsset // AZBEANH1.2040
    	A043 = ""; SA043 = A043; // currentToolingTag // AZBEANH1.2040
    	A044 = ""; SA044 = A044; // outputDeviceId // AZBEANH1.2040
    	A045 = ""; SA045 = A045; // languageId // AZBEANH1.2040
    	A046 = ""; SA046 = A046; // companyId // AZBEANH1.2040
    	A047 = ""; SA047 = A047; // fileSystemId // AZBEANH1.2040
    	A048 = ""; SA048 = A048; // operatorType // AZBEANH1.2040
    	A049 = ""; SA049 = A049; // operatorLevel // AZBEANH1.2040
    	A050 = ""; SA050 = A050; // cellPhone // AZBEANH1.2040
    	A051 = ""; SA051 = A051; // smsText // AZBEANH1.2040
    	A052 = ""; SA052 = A052; // directPhone // AZBEANH1.2040
    	A053 = ""; SA053 = ""; // comment // AZBEANH1.2235
    	A054 = ""; SA054 = A054; // networkSecurityGroupId // AZBEANH1.2040
    	A055 = ""; SA055 = A055; // barCodeId // AZBEANH1.2040
    	A056 = ""; SA056 = A056; // certificationSpecification // AZBEANH1.2040
    	A059 = ""; SA059 = A059; // myDefaultSite // AZBEANH1.2040
    	A060 = ""; SA060 = A060; // invoiceBatchId // AZBEANH1.2040
    	A061 = ""; SA061 = A061; // paymentsBatchId // AZBEANH1.2040
    	A062 = ""; SA062 = A062; // paymentId // AZBEANH1.2040
    	A063 = ""; SA063 = A063; // currentCheckNumber // AZBEANH1.2040
    	A070 = ""; SA070 = A070; // alert1Label // AZBEANH1.2040
    	A071 = ""; SA071 = A071; // alert2Label // AZBEANH1.2040
    	A072 = ""; SA072 = A072; // alert3Label // AZBEANH1.2040
    	A073 = ""; SA073 = ""; // alert1Message // AZBEANH1.2235
    	A074 = ""; SA074 = ""; // alert2Message // AZBEANH1.2235
    	A075 = ""; SA075 = ""; // alert3Message // AZBEANH1.2235
    	A118 = "MASTER"; SA118 = A118; // siteId // AZBEANH1.2040
    	A120 = ""; SA120 = A120; // revisedBy // AZBEANH1.2040
    	C000 = ""; SC000 = C000; // personId // AZBEANH1.2040
    	N000 = null; SN000 = null; // setUpDate // AZBEANH1.4030
    	N001 = null; SN001 = null; // hireDate // AZBEANH1.4030
    	N002 = null; SN002 = null; // reviewDate // AZBEANH1.4030
    	N003 = null; SN003 = null; // birthDate // AZBEANH1.4030
    	N004 = null; SN004 = null; // terminationDate // AZBEANH1.4030
    	N005 = false; SN005 = false; // isShowWorkOrderMenu // AZBEANH1.5025
    	N006 = 0D; SN006 = 0D; // checkAmount // AZBEANH1.3030
    	N007 = false; SN007 = false; // isIncludeOnNotifications // AZBEANH1.5025
    	N008 = null; SN008 = null; // invoiceDate // AZBEANH1.4030
    	N009 = true; SN009 = true; // isHideUserLogin // AZBEANH1.6030
    	N010 = false; SN010 = false; // isTurnOnActivityLog // AZBEANH1.5025
    	N011 = false; SN011 = false; // isAllowEmail // AZBEANH1.5025
    	N012 = false; SN012 = false; // isTrainingMode // AZBEANH1.5025
    	N013 = false; SN013 = false; // isAllowProductionRelease // AZBEANH1.5025
    	N014 = false; SN014 = false; // isAllowQualityRelease // AZBEANH1.5025
    	N015 = false; SN015 = false; // isCreateFolders // AZBEANH1.5025
    	N016 = false; SN016 = false; // isAllowFrozenPlanEdit // AZBEANH1.5025
    	N017 = false; SN017 = false; // isShowAdministrationMenu // AZBEANH1.5025
    	N018 = null; SN018 = null; // expirationDate // AZBEANH1.4030
    	N019 = false; SN019 = false; // isLevelIi // AZBEANH1.5025
    	N020 = false; SN020 = false; // isLevelIii // AZBEANH1.5025
    	N021 = false; SN021 = false; // isShowRisePlanningMessages // AZBEANH1.5025
    	N022 = 0D; SN022 = 0D; // costRate // AZBEANH1.3030
    	N023 = 0D; SN023 = 0D; // billingRate // AZBEANH1.3030
    	N024 = false; SN024 = false; // isUserLogin // AZBEANH1.5025
    	N025 = false; SN025 = false; // isAllowOutsideProcessRecei // AZBEANH1.5025
    	N026 = null; SN026 = null; // clockInDateTime // AZBEANH1.4030
    	N027 = null; SN027 = null; // clockOutDateTime // AZBEANH1.4030
    	N028 = false; SN028 = false; // isAllowEditSelected // AZBEANH1.5025
    	N029 = false; SN029 = false; // isAllowDeleteSelected // AZBEANH1.5025
    	N030 = false; SN030 = false; // isShowAccountingMenu // AZBEANH1.5025
    	N031 = false; SN031 = false; // isAllowKillLinkedRecords // AZBEANH1.5025
    	N032 = false; SN032 = false; // isOldIsHidden // AZBEANH1.5025
    	N033 = false; SN033 = false; // isShowEquipmentLoads // AZBEANH1.5025
    	N034 = false; SN034 = false; // isAllowLookupEdit // AZBEANH1.5025
    	N035 = 0; SN035 = 0; // directExtension // AZBEANH1.3030
    	N036 = false; SN036 = false; // isTempEmployee // AZBEANH1.5025
    	N037 = false; SN037 = false; // isCustomerManager // AZBEANH1.5025
    	N038 = false; SN038 = false; // isShowPaintShopMenu // AZBEANH1.5025
    	N039 = false; SN039 = false; // isShowInventoryMenu // AZBEANH1.5025
    	N040 = false; SN040 = false; // isOnsite // AZBEANH1.5025
    	N041 = false; SN041 = false; // isClockedOnJob // AZBEANH1.5025
    	N042 = false; SN042 = false; // isShowLogin // AZBEANH1.6030
    	N043 = false; SN043 = false; // isShowBillingMenu // AZBEANH1.5025
    	N044 = false; SN044 = false; // isControlledUnclassifiedInformation // AZBEANH1.5025
    	N045 = false; SN045 = false; // isItar // AZBEANH1.5025
    	N046 = false; SN046 = false; // isHideMenu // AZBEANH1.5025
    	N047 = false; SN047 = false; // isAutoLogOnToArea // AZBEANH1.5025
    	N048 = false; SN048 = false; // isAllowPlanningAtOrderEntry // AZBEANH1.5025
    	N049 = false; SN049 = false; // isAllowOnlyPrintersInUserList // AZBEANH1.5025
    	N050 = false; SN050 = false; // isOkToChangeSite // AZBEANH1.5025
    	N051 = false; SN051 = false; // isOperator // AZBEANH1.5025
    	N052 = false; SN052 = false; // isTrackTime // AZBEANH1.5025
    	N053 = 0; SN053 = 0; // detailsPerDay // AZBEANH1.3030
    	N054 = 0D; SN054 = 0D; // laborAllocationRate // AZBEANH1.3030
    	N056 = false; SN056 = false; // isAlert1List // AZBEANH1.5025
    	N057 = false; SN057 = false; // isAlert2List // AZBEANH1.5025
    	N058 = false; SN058 = false; // isAlert3List // AZBEANH1.5025
    	N059 = null; SN059 = null; // currentPayDate // AZBEANH1.4030
    	N060 = false; SN060 = false; // isMayChangeIndex // AZBEANH1.5025
    	N061 = false; SN061 = false; // isMayFindLinks // AZBEANH1.5025
    	N062 = false; SN062 = false; // isMayHideRecords // AZBEANH1.5025
    	N063 = false; SN063 = false; // isMayRevealRecords // AZBEANH1.5025
    	N064 = false; SN064 = false; // isMayDumpToExcel // AZBEANH1.5025
    	N065 = false; SN065 = false; // isMayAccessSettings // AZBEANH1.5025
    	N068 = false; SN068 = false; // isMayAccessFileNotes // AZBEANH1.5025
    	N069 = false; SN069 = false; // isMayUseEntireIndex // AZBEANH1.5025
    	N070 = false; SN070 = false; // isMayLockALayout // AZBEANH1.5025
    	N071 = false; SN071 = false; // isMayImportCSV // AZBEANH1.5025
    	N073 = false; SN073 = false; // isReviewRequired // AZBEANH1.5025
    	N074 = false; SN074 = false; // isOk // AZBEANH1.5025
    	N075 = false; SN075 = false; // isLockAccess // AZBEANH1.5025
    	N076 = false; SN076 = false; // isHidden // AZBEANH1.5025
    	N077 = false; SN077 = false; // isSelectTick // AZBEANH1.5025
    	N078 = false; SN078 = false; // isSelectFlag // AZBEANH1.5025
    	N079 = 0D; SN079 = 0D; // revisedTime // AZBEANH1.3030
    	N080 = null; SN080 = null; // revisedDate // AZBEANH1.4030
    	notes = ""; } // AZBEANH1.1560
    //AZBEAN07 Phone # Format//AZBEAN07.1020
    public void formatFields(){//AZBEAN07.1050
    A050 = rise.services.FormatsStrings.formatPhoneUS(A050);//AZBEAN07.2015
    A051 = rise.services.FormatsStrings.formatPhoneUS(A051);//AZBEAN07.2015
    A052 = rise.services.FormatsStrings.formatPhoneUS(A052);//AZBEAN07.2015
    }//AZBEAN07.1135
    }//BEAN00.1295
