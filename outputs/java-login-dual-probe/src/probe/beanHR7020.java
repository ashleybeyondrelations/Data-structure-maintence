package probe;
/** Generated from native metadata; isolated JDBC feasibility target, not a BrBean replacement. */
public final class beanHR7020 {
 public static final String SQL_TABLE="hrPerson";
 private final java.util.Map<String,Object> values=new java.util.LinkedHashMap<>();
 private final java.util.Set<String> dirty=new java.util.LinkedHashSet<>();
 private boolean loaded;
 /** HR7020A013: varchar(2); nullable=true. */
 public String getBrowserModule() { return (String)values.get("browserModule"); }
 public void setBrowserModule(String value) { set("browserModule",value); }
 /** HR7020A014: bigint; nullable=true. */
 public Long getBrowserTable() { return (Long)values.get("browserTable"); }
 public void setBrowserTable(Long value) { set("browserTable",value); }
 /** HR7020A016: varchar(12); nullable=true. */
 public String getLaunchProductionBrowser() { return (String)values.get("launchProductionBrowser"); }
 public void setLaunchProductionBrowser(String value) { set("launchProductionBrowser",value); }
 /** HR7020A017: varchar(4); nullable=true. */
 public String getLaunchProductionItem() { return (String)values.get("launchProductionItem"); }
 public void setLaunchProductionItem(String value) { set("launchProductionItem",value); }
 /** HR7020A024: bigint unsigned; nullable=true. */
 public java.math.BigInteger getWorkOrderId() { return (java.math.BigInteger)values.get("workOrderId"); }
 public void setWorkOrderId(java.math.BigInteger value) { set("workOrderId",value); }
 /** HR7020A025: bigint; nullable=true. */
 public Long getWorkOrderStopsId() { return (Long)values.get("workOrderStopsId"); }
 public void setWorkOrderStopsId(Long value) { set("workOrderStopsId",value); }
 /** HR7020A030: bigint unsigned; nullable=true. */
 public java.math.BigInteger getShiftCodeId() { return (java.math.BigInteger)values.get("shiftCodeId"); }
 public void setShiftCodeId(java.math.BigInteger value) { set("shiftCodeId",value); }
 /** HR7020A040: bigint; nullable=true. */
 public Long getActiveRating() { return (Long)values.get("activeRating"); }
 public void setActiveRating(Long value) { set("activeRating",value); }
 /** HR7020A060: bigint unsigned; nullable=true. */
 public java.math.BigInteger getInvoiceBatchId() { return (java.math.BigInteger)values.get("invoiceBatchId"); }
 public void setInvoiceBatchId(java.math.BigInteger value) { set("invoiceBatchId",value); }
 /** HR7020A061: bigint unsigned; nullable=true. */
 public java.math.BigInteger getPaymentsBatchId() { return (java.math.BigInteger)values.get("paymentsBatchId"); }
 public void setPaymentsBatchId(java.math.BigInteger value) { set("paymentsBatchId",value); }
 /** HR7020A062: bigint; nullable=true. */
 public Long getPaymentId() { return (Long)values.get("paymentId"); }
 public void setPaymentId(Long value) { set("paymentId",value); }
 /** HR7020C000: varchar(6); nullable=true. */
 public String getPersonId() { return (String)values.get("personId"); }
 public void setPersonId(String value) { set("personId",value); }
 /** HR7020A000: varchar(6); nullable=true. */
 public String getPersonKey() { return (String)values.get("personKey"); }
 public void setPersonKey(String value) { set("personKey",value); }
 /** HR7020A001: varchar(90); nullable=true. */
 public String getPersonDesc() { return (String)values.get("personDesc"); }
 public void setPersonDesc(String value) { set("personDesc",value); }
 /** HR7020A002: varchar(20); nullable=true. */
 public String getLoginPassword() { return (String)values.get("loginPassword"); }
 public void setLoginPassword(String value) { set("loginPassword",value); }
 /** HR7020A003: varchar(1); nullable=true. */
 public String getSecurityGroupId() { return (String)values.get("securityGroupId"); }
 public void setSecurityGroupId(String value) { set("securityGroupId",value); }
 /** HR7020A004: varchar(1); nullable=true. */
 public String getSecurityLevelId() { return (String)values.get("securityLevelId"); }
 public void setSecurityLevelId(String value) { set("securityLevelId",value); }
 /** HR7020A005: varchar(20); nullable=true. */
 public String getFrozenPlanPassword() { return (String)values.get("frozenPlanPassword"); }
 public void setFrozenPlanPassword(String value) { set("frozenPlanPassword",value); }
 /** HR7020A006: varchar(50); nullable=true. */
 public String getMailServer() { return (String)values.get("mailServer"); }
 public void setMailServer(String value) { set("mailServer",value); }
 /** HR7020A007: varchar(20); nullable=true. */
 public String getDepartmentId() { return (String)values.get("departmentId"); }
 public void setDepartmentId(String value) { set("departmentId",value); }
 /** HR7020A008: varchar(30); nullable=true. */
 public String getTitleId() { return (String)values.get("titleId"); }
 public void setTitleId(String value) { set("titleId",value); }
 /** HR7020A009: varchar(10); nullable=true. */
 public String getSalutation() { return (String)values.get("salutation"); }
 public void setSalutation(String value) { set("salutation",value); }
 /** HR7020A010: varchar(20); nullable=true. */
 public String getFirstName() { return (String)values.get("firstName"); }
 public void setFirstName(String value) { set("firstName",value); }
 /** HR7020A011: varchar(20); nullable=true. */
 public String getMiddleName() { return (String)values.get("middleName"); }
 public void setMiddleName(String value) { set("middleName",value); }
 /** HR7020A012: varchar(20); nullable=true. */
 public String getLastName() { return (String)values.get("lastName"); }
 public void setLastName(String value) { set("lastName",value); }
 /** HR7020A015: varchar(6); nullable=true. */
 public String getLaunchBrowser() { return (String)values.get("launchBrowser"); }
 public void setLaunchBrowser(String value) { set("launchBrowser",value); }
 /** HR7020A018: varchar(20); nullable=true. */
 public String getVisualShopUser() { return (String)values.get("visualShopUser"); }
 public void setVisualShopUser(String value) { set("visualShopUser",value); }
 /** HR7020A019: varchar(6); nullable=true. */
 public String getProductionLineId() { return (String)values.get("productionLineId"); }
 public void setProductionLineId(String value) { set("productionLineId",value); }
 /** HR7020A020: varchar(6); nullable=true. */
 public String getProcessLineId() { return (String)values.get("processLineId"); }
 public void setProcessLineId(String value) { set("processLineId",value); }
 /** HR7020A021: varchar(50); nullable=true. */
 public String getEmail() { return (String)values.get("email"); }
 public void setEmail(String value) { set("email",value); }
 /** HR7020A022: varchar(30); nullable=true. */
 public String getMailUser() { return (String)values.get("mailUser"); }
 public void setMailUser(String value) { set("mailUser",value); }
 /** HR7020A023: varchar(30); nullable=true. */
 public String getMailPass() { return (String)values.get("mailPass"); }
 public void setMailPass(String value) { set("mailPass",value); }
 /** HR7020A026: varchar(95); nullable=true. */
 public String getNotificationEmail() { return (String)values.get("notificationEmail"); }
 public void setNotificationEmail(String value) { set("notificationEmail",value); }
 /** HR7020A027: varchar(90); nullable=true. */
 public String getInputSubfolder() { return (String)values.get("inputSubfolder"); }
 public void setInputSubfolder(String value) { set("inputSubfolder",value); }
 /** HR7020A028: varchar(12); nullable=true. */
 public String getEmployeeStamp() { return (String)values.get("employeeStamp"); }
 public void setEmployeeStamp(String value) { set("employeeStamp",value); }
 /** HR7020A029: varchar(20); nullable=true. */
 public String getDefaultActivity() { return (String)values.get("defaultActivity"); }
 public void setDefaultActivity(String value) { set("defaultActivity",value); }
 /** HR7020A031: varchar(6); nullable=true. */
 public String getSupervisor() { return (String)values.get("supervisor"); }
 public void setSupervisor(String value) { set("supervisor",value); }
 /** HR7020A032: varchar(20); nullable=true. */
 public String getDefaultAsset() { return (String)values.get("defaultAsset"); }
 public void setDefaultAsset(String value) { set("defaultAsset",value); }
 /** HR7020A033: varchar(90); nullable=true. */
 public String getOsUser() { return (String)values.get("osUser"); }
 public void setOsUser(String value) { set("osUser",value); }
 /** HR7020A034: varchar(90); nullable=true. */
 public String getDefaultLook() { return (String)values.get("defaultLook"); }
 public void setDefaultLook(String value) { set("defaultLook",value); }
 /** HR7020A035: varchar(60); nullable=true. */
 public String getScannerSubfolder() { return (String)values.get("scannerSubfolder"); }
 public void setScannerSubfolder(String value) { set("scannerSubfolder",value); }
 /** HR7020A036: varchar(60); nullable=true. */
 public String getCameraSubfolder() { return (String)values.get("cameraSubfolder"); }
 public void setCameraSubfolder(String value) { set("cameraSubfolder",value); }
 /** HR7020A037: varchar(6); nullable=true. */
 public String getLocationCodeId() { return (String)values.get("locationCodeId"); }
 public void setLocationCodeId(String value) { set("locationCodeId",value); }
 /** HR7020A041: varchar(12); nullable=true. */
 public String getProductionStamp() { return (String)values.get("productionStamp"); }
 public void setProductionStamp(String value) { set("productionStamp",value); }
 /** HR7020A042: varchar(20); nullable=true. */
 public String getCurrentAsset() { return (String)values.get("currentAsset"); }
 public void setCurrentAsset(String value) { set("currentAsset",value); }
 /** HR7020A043: varchar(12); nullable=true. */
 public String getCurrentToolingTag() { return (String)values.get("currentToolingTag"); }
 public void setCurrentToolingTag(String value) { set("currentToolingTag",value); }
 /** HR7020A044: varchar(6); nullable=true. */
 public String getOutputDeviceId() { return (String)values.get("outputDeviceId"); }
 public void setOutputDeviceId(String value) { set("outputDeviceId",value); }
 /** HR7020A045: varchar(6); nullable=true. */
 public String getLanguageId() { return (String)values.get("languageId"); }
 public void setLanguageId(String value) { set("languageId",value); }
 /** HR7020A046: varchar(3); nullable=true. */
 public String getCompanyId() { return (String)values.get("companyId"); }
 public void setCompanyId(String value) { set("companyId",value); }
 /** HR7020A047: varchar(4); nullable=true. */
 public String getFileSystemId() { return (String)values.get("fileSystemId"); }
 public void setFileSystemId(String value) { set("fileSystemId",value); }
 /** HR7020A048: varchar(3); nullable=true. */
 public String getOperatorType() { return (String)values.get("operatorType"); }
 public void setOperatorType(String value) { set("operatorType",value); }
 /** HR7020A049: varchar(3); nullable=true. */
 public String getOperatorLevel() { return (String)values.get("operatorLevel"); }
 public void setOperatorLevel(String value) { set("operatorLevel",value); }
 /** HR7020A050: varchar(20); nullable=true. */
 public String getCellPhone() { return (String)values.get("cellPhone"); }
 public void setCellPhone(String value) { set("cellPhone",value); }
 /** HR7020A051: varchar(20); nullable=true. */
 public String getSmsText() { return (String)values.get("smsText"); }
 public void setSmsText(String value) { set("smsText",value); }
 /** HR7020A052: varchar(20); nullable=true. */
 public String getDirectPhone() { return (String)values.get("directPhone"); }
 public void setDirectPhone(String value) { set("directPhone",value); }
 /** HR7020A053: varchar(60); nullable=true. */
 public String getComment() { return (String)values.get("comment"); }
 public void setComment(String value) { set("comment",value); }
 /** HR7020A054: varchar(20); nullable=true. */
 public String getNetworkSecurityGroupId() { return (String)values.get("networkSecurityGroupId"); }
 public void setNetworkSecurityGroupId(String value) { set("networkSecurityGroupId",value); }
 /** HR7020A055: varchar(12); nullable=true. */
 public String getBarCodeId() { return (String)values.get("barCodeId"); }
 public void setBarCodeId(String value) { set("barCodeId",value); }
 /** HR7020A056: varchar(30); nullable=true. */
 public String getCertificationSpecification() { return (String)values.get("certificationSpecification"); }
 public void setCertificationSpecification(String value) { set("certificationSpecification",value); }
 /** HR7020A059: varchar(6); nullable=true. */
 public String getMyDefaultSite() { return (String)values.get("myDefaultSite"); }
 public void setMyDefaultSite(String value) { set("myDefaultSite",value); }
 /** HR7020A063: varchar(10); nullable=true. */
 public String getCurrentCheckNumber() { return (String)values.get("currentCheckNumber"); }
 public void setCurrentCheckNumber(String value) { set("currentCheckNumber",value); }
 /** HR7020A070: varchar(30); nullable=true. */
 public String getAlert1Label() { return (String)values.get("alert1Label"); }
 public void setAlert1Label(String value) { set("alert1Label",value); }
 /** HR7020A071: varchar(30); nullable=true. */
 public String getAlert2Label() { return (String)values.get("alert2Label"); }
 public void setAlert2Label(String value) { set("alert2Label",value); }
 /** HR7020A072: varchar(30); nullable=true. */
 public String getAlert3Label() { return (String)values.get("alert3Label"); }
 public void setAlert3Label(String value) { set("alert3Label",value); }
 /** HR7020A073: varchar(60); nullable=true. */
 public String getAlert1Message() { return (String)values.get("alert1Message"); }
 public void setAlert1Message(String value) { set("alert1Message",value); }
 /** HR7020A074: varchar(60); nullable=true. */
 public String getAlert2Message() { return (String)values.get("alert2Message"); }
 public void setAlert2Message(String value) { set("alert2Message",value); }
 /** HR7020A075: varchar(60); nullable=true. */
 public String getAlert3Message() { return (String)values.get("alert3Message"); }
 public void setAlert3Message(String value) { set("alert3Message",value); }
 /** HR7020A118: varchar(6); nullable=true. */
 public String getSiteId() { return (String)values.get("siteId"); }
 public void setSiteId(String value) { set("siteId",value); }
 /** HR7020A119: varchar(6); nullable=true. */
 public String getLegacy_A119() { return (String)values.get("legacy_A119"); }
 public void setLegacy_A119(String value) { set("legacy_A119",value); }
 /** HR7020A120: varchar(6); nullable=true. */
 public String getRevisedBy() { return (String)values.get("revisedBy"); }
 public void setRevisedBy(String value) { set("revisedBy",value); }
 /** HR7020N000: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getSetUpDate() { return (java.math.BigDecimal)values.get("setUpDate"); }
 public void setSetUpDate(java.math.BigDecimal value) { set("setUpDate",value); }
 /** HR7020N001: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getHireDate() { return (java.math.BigDecimal)values.get("hireDate"); }
 public void setHireDate(java.math.BigDecimal value) { set("hireDate",value); }
 /** HR7020N002: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getReviewDate() { return (java.math.BigDecimal)values.get("reviewDate"); }
 public void setReviewDate(java.math.BigDecimal value) { set("reviewDate",value); }
 /** HR7020N003: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBirthDate() { return (java.math.BigDecimal)values.get("birthDate"); }
 public void setBirthDate(java.math.BigDecimal value) { set("birthDate",value); }
 /** HR7020N004: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getTerminationDate() { return (java.math.BigDecimal)values.get("terminationDate"); }
 public void setTerminationDate(java.math.BigDecimal value) { set("terminationDate",value); }
 /** HR7020N005: tinyint(1); nullable=true. */
 public Boolean getIsShowWorkOrderMenu() { return (Boolean)values.get("isShowWorkOrderMenu"); }
 public void setIsShowWorkOrderMenu(Boolean value) { set("isShowWorkOrderMenu",value); }
 /** HR7020N006: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getCheckAmount() { return (java.math.BigDecimal)values.get("checkAmount"); }
 public void setCheckAmount(java.math.BigDecimal value) { set("checkAmount",value); }
 /** HR7020N007: tinyint(1); nullable=true. */
 public Boolean getIsIncludeOnNotifications() { return (Boolean)values.get("isIncludeOnNotifications"); }
 public void setIsIncludeOnNotifications(Boolean value) { set("isIncludeOnNotifications",value); }
 /** HR7020N008: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getInvoiceDate() { return (java.math.BigDecimal)values.get("invoiceDate"); }
 public void setInvoiceDate(java.math.BigDecimal value) { set("invoiceDate",value); }
 /** HR7020N009: tinyint(1); nullable=true. */
 public Boolean getIsHideUserLogin() { return (Boolean)values.get("isHideUserLogin"); }
 public void setIsHideUserLogin(Boolean value) { set("isHideUserLogin",value); }
 /** HR7020N010: tinyint(1); nullable=true. */
 public Boolean getIsTurnOnActivityLog() { return (Boolean)values.get("isTurnOnActivityLog"); }
 public void setIsTurnOnActivityLog(Boolean value) { set("isTurnOnActivityLog",value); }
 /** HR7020N011: tinyint(1); nullable=true. */
 public Boolean getIsAllowEmail() { return (Boolean)values.get("isAllowEmail"); }
 public void setIsAllowEmail(Boolean value) { set("isAllowEmail",value); }
 /** HR7020N012: tinyint(1); nullable=true. */
 public Boolean getIsTrainingMode() { return (Boolean)values.get("isTrainingMode"); }
 public void setIsTrainingMode(Boolean value) { set("isTrainingMode",value); }
 /** HR7020N013: tinyint(1); nullable=true. */
 public Boolean getIsAllowProductionRelease() { return (Boolean)values.get("isAllowProductionRelease"); }
 public void setIsAllowProductionRelease(Boolean value) { set("isAllowProductionRelease",value); }
 /** HR7020N014: tinyint(1); nullable=true. */
 public Boolean getIsAllowQualityRelease() { return (Boolean)values.get("isAllowQualityRelease"); }
 public void setIsAllowQualityRelease(Boolean value) { set("isAllowQualityRelease",value); }
 /** HR7020N015: tinyint(1); nullable=true. */
 public Boolean getIsCreateFolders() { return (Boolean)values.get("isCreateFolders"); }
 public void setIsCreateFolders(Boolean value) { set("isCreateFolders",value); }
 /** HR7020N016: tinyint(1); nullable=true. */
 public Boolean getIsAllowFrozenPlanEdit() { return (Boolean)values.get("isAllowFrozenPlanEdit"); }
 public void setIsAllowFrozenPlanEdit(Boolean value) { set("isAllowFrozenPlanEdit",value); }
 /** HR7020N017: tinyint(1); nullable=true. */
 public Boolean getIsShowAdministrationMenu() { return (Boolean)values.get("isShowAdministrationMenu"); }
 public void setIsShowAdministrationMenu(Boolean value) { set("isShowAdministrationMenu",value); }
 /** HR7020N018: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getExpirationDate() { return (java.math.BigDecimal)values.get("expirationDate"); }
 public void setExpirationDate(java.math.BigDecimal value) { set("expirationDate",value); }
 /** HR7020N019: tinyint(1); nullable=true. */
 public Boolean getIsLevelIi() { return (Boolean)values.get("isLevelIi"); }
 public void setIsLevelIi(Boolean value) { set("isLevelIi",value); }
 /** HR7020N020: tinyint(1); nullable=true. */
 public Boolean getIsLevelIii() { return (Boolean)values.get("isLevelIii"); }
 public void setIsLevelIii(Boolean value) { set("isLevelIii",value); }
 /** HR7020N021: tinyint(1); nullable=true. */
 public Boolean getIsShowRisePlanningMessages() { return (Boolean)values.get("isShowRisePlanningMessages"); }
 public void setIsShowRisePlanningMessages(Boolean value) { set("isShowRisePlanningMessages",value); }
 /** HR7020N022: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getCostRate() { return (java.math.BigDecimal)values.get("costRate"); }
 public void setCostRate(java.math.BigDecimal value) { set("costRate",value); }
 /** HR7020N023: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBillingRate() { return (java.math.BigDecimal)values.get("billingRate"); }
 public void setBillingRate(java.math.BigDecimal value) { set("billingRate",value); }
 /** HR7020N024: tinyint(1); nullable=true. */
 public Boolean getIsUserLogin() { return (Boolean)values.get("isUserLogin"); }
 public void setIsUserLogin(Boolean value) { set("isUserLogin",value); }
 /** HR7020N025: tinyint(1); nullable=true. */
 public Boolean getIsAllowOutsideProcessRecei() { return (Boolean)values.get("isAllowOutsideProcessRecei"); }
 public void setIsAllowOutsideProcessRecei(Boolean value) { set("isAllowOutsideProcessRecei",value); }
 /** HR7020N028: tinyint(1); nullable=true. */
 public Boolean getIsAllowEditSelected() { return (Boolean)values.get("isAllowEditSelected"); }
 public void setIsAllowEditSelected(Boolean value) { set("isAllowEditSelected",value); }
 /** HR7020N029: tinyint(1); nullable=true. */
 public Boolean getIsAllowDeleteSelected() { return (Boolean)values.get("isAllowDeleteSelected"); }
 public void setIsAllowDeleteSelected(Boolean value) { set("isAllowDeleteSelected",value); }
 /** HR7020N030: tinyint(1); nullable=true. */
 public Boolean getIsShowAccountingMenu() { return (Boolean)values.get("isShowAccountingMenu"); }
 public void setIsShowAccountingMenu(Boolean value) { set("isShowAccountingMenu",value); }
 /** HR7020N031: tinyint(1); nullable=true. */
 public Boolean getIsAllowKillLinkedRecords() { return (Boolean)values.get("isAllowKillLinkedRecords"); }
 public void setIsAllowKillLinkedRecords(Boolean value) { set("isAllowKillLinkedRecords",value); }
 /** HR7020N032: tinyint(1); nullable=true. */
 public Boolean getIsOldIsHidden() { return (Boolean)values.get("isOldIsHidden"); }
 public void setIsOldIsHidden(Boolean value) { set("isOldIsHidden",value); }
 /** HR7020N033: tinyint(1); nullable=true. */
 public Boolean getIsShowEquipmentLoads() { return (Boolean)values.get("isShowEquipmentLoads"); }
 public void setIsShowEquipmentLoads(Boolean value) { set("isShowEquipmentLoads",value); }
 /** HR7020N034: tinyint(1); nullable=true. */
 public Boolean getIsAllowLookupEdit() { return (Boolean)values.get("isAllowLookupEdit"); }
 public void setIsAllowLookupEdit(Boolean value) { set("isAllowLookupEdit",value); }
 /** HR7020N035: bigint; nullable=true. */
 public Long getDirectExtension() { return (Long)values.get("directExtension"); }
 public void setDirectExtension(Long value) { set("directExtension",value); }
 /** HR7020N036: tinyint(1); nullable=true. */
 public Boolean getIsTempEmployee() { return (Boolean)values.get("isTempEmployee"); }
 public void setIsTempEmployee(Boolean value) { set("isTempEmployee",value); }
 /** HR7020N037: tinyint(1); nullable=true. */
 public Boolean getIsCustomerManager() { return (Boolean)values.get("isCustomerManager"); }
 public void setIsCustomerManager(Boolean value) { set("isCustomerManager",value); }
 /** HR7020N038: tinyint(1); nullable=true. */
 public Boolean getIsShowPaintShopMenu() { return (Boolean)values.get("isShowPaintShopMenu"); }
 public void setIsShowPaintShopMenu(Boolean value) { set("isShowPaintShopMenu",value); }
 /** HR7020N039: tinyint(1); nullable=true. */
 public Boolean getIsShowInventoryMenu() { return (Boolean)values.get("isShowInventoryMenu"); }
 public void setIsShowInventoryMenu(Boolean value) { set("isShowInventoryMenu",value); }
 /** HR7020N040: tinyint(1); nullable=true. */
 public Boolean getIsOnsite() { return (Boolean)values.get("isOnsite"); }
 public void setIsOnsite(Boolean value) { set("isOnsite",value); }
 /** HR7020N041: tinyint(1); nullable=true. */
 public Boolean getIsClockedOnJob() { return (Boolean)values.get("isClockedOnJob"); }
 public void setIsClockedOnJob(Boolean value) { set("isClockedOnJob",value); }
 /** HR7020N042: tinyint(1); nullable=true. */
 public Boolean getIsShowLogin() { return (Boolean)values.get("isShowLogin"); }
 public void setIsShowLogin(Boolean value) { set("isShowLogin",value); }
 /** HR7020N043: tinyint(1); nullable=true. */
 public Boolean getIsShowBillingMenu() { return (Boolean)values.get("isShowBillingMenu"); }
 public void setIsShowBillingMenu(Boolean value) { set("isShowBillingMenu",value); }
 /** HR7020N044: tinyint(1); nullable=true. */
 public Boolean getIsControlledUnclassifiedInformation() { return (Boolean)values.get("isControlledUnclassifiedInformation"); }
 public void setIsControlledUnclassifiedInformation(Boolean value) { set("isControlledUnclassifiedInformation",value); }
 /** HR7020N045: tinyint(1); nullable=true. */
 public Boolean getIsItar() { return (Boolean)values.get("isItar"); }
 public void setIsItar(Boolean value) { set("isItar",value); }
 /** HR7020N046: tinyint(1); nullable=true. */
 public Boolean getIsHideMenu() { return (Boolean)values.get("isHideMenu"); }
 public void setIsHideMenu(Boolean value) { set("isHideMenu",value); }
 /** HR7020N047: tinyint(1); nullable=true. */
 public Boolean getIsAutoLogOnToArea() { return (Boolean)values.get("isAutoLogOnToArea"); }
 public void setIsAutoLogOnToArea(Boolean value) { set("isAutoLogOnToArea",value); }
 /** HR7020N048: tinyint(1); nullable=true. */
 public Boolean getIsAllowPlanningAtOrderEntry() { return (Boolean)values.get("isAllowPlanningAtOrderEntry"); }
 public void setIsAllowPlanningAtOrderEntry(Boolean value) { set("isAllowPlanningAtOrderEntry",value); }
 /** HR7020N049: tinyint(1); nullable=true. */
 public Boolean getIsAllowOnlyPrintersInUserList() { return (Boolean)values.get("isAllowOnlyPrintersInUserList"); }
 public void setIsAllowOnlyPrintersInUserList(Boolean value) { set("isAllowOnlyPrintersInUserList",value); }
 /** HR7020N050: tinyint(1); nullable=true. */
 public Boolean getIsOkToChangeSite() { return (Boolean)values.get("isOkToChangeSite"); }
 public void setIsOkToChangeSite(Boolean value) { set("isOkToChangeSite",value); }
 /** HR7020N051: tinyint(1); nullable=true. */
 public Boolean getIsOperator() { return (Boolean)values.get("isOperator"); }
 public void setIsOperator(Boolean value) { set("isOperator",value); }
 /** HR7020N052: tinyint(1); nullable=true. */
 public Boolean getIsTrackTime() { return (Boolean)values.get("isTrackTime"); }
 public void setIsTrackTime(Boolean value) { set("isTrackTime",value); }
 /** HR7020N053: bigint; nullable=true. */
 public Long getDetailsPerDay() { return (Long)values.get("detailsPerDay"); }
 public void setDetailsPerDay(Long value) { set("detailsPerDay",value); }
 /** HR7020N054: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getLaborAllocationRate() { return (java.math.BigDecimal)values.get("laborAllocationRate"); }
 public void setLaborAllocationRate(java.math.BigDecimal value) { set("laborAllocationRate",value); }
 /** HR7020N056: tinyint(1); nullable=true. */
 public Boolean getIsAlert1List() { return (Boolean)values.get("isAlert1List"); }
 public void setIsAlert1List(Boolean value) { set("isAlert1List",value); }
 /** HR7020N057: tinyint(1); nullable=true. */
 public Boolean getIsAlert2List() { return (Boolean)values.get("isAlert2List"); }
 public void setIsAlert2List(Boolean value) { set("isAlert2List",value); }
 /** HR7020N058: tinyint(1); nullable=true. */
 public Boolean getIsAlert3List() { return (Boolean)values.get("isAlert3List"); }
 public void setIsAlert3List(Boolean value) { set("isAlert3List",value); }
 /** HR7020N060: tinyint(1); nullable=true. */
 public Boolean getIsMayChangeIndex() { return (Boolean)values.get("isMayChangeIndex"); }
 public void setIsMayChangeIndex(Boolean value) { set("isMayChangeIndex",value); }
 /** HR7020N061: tinyint(1); nullable=true. */
 public Boolean getIsMayFindLinks() { return (Boolean)values.get("isMayFindLinks"); }
 public void setIsMayFindLinks(Boolean value) { set("isMayFindLinks",value); }
 /** HR7020N062: tinyint(1); nullable=true. */
 public Boolean getIsMayHideRecords() { return (Boolean)values.get("isMayHideRecords"); }
 public void setIsMayHideRecords(Boolean value) { set("isMayHideRecords",value); }
 /** HR7020N063: tinyint(1); nullable=true. */
 public Boolean getIsMayRevealRecords() { return (Boolean)values.get("isMayRevealRecords"); }
 public void setIsMayRevealRecords(Boolean value) { set("isMayRevealRecords",value); }
 /** HR7020N064: tinyint(1); nullable=true. */
 public Boolean getIsMayDumpToExcel() { return (Boolean)values.get("isMayDumpToExcel"); }
 public void setIsMayDumpToExcel(Boolean value) { set("isMayDumpToExcel",value); }
 /** HR7020N065: tinyint(1); nullable=true. */
 public Boolean getIsMayAccessSettings() { return (Boolean)values.get("isMayAccessSettings"); }
 public void setIsMayAccessSettings(Boolean value) { set("isMayAccessSettings",value); }
 /** HR7020N068: tinyint(1); nullable=true. */
 public Boolean getIsMayAccessFileNotes() { return (Boolean)values.get("isMayAccessFileNotes"); }
 public void setIsMayAccessFileNotes(Boolean value) { set("isMayAccessFileNotes",value); }
 /** HR7020N069: tinyint(1); nullable=true. */
 public Boolean getIsMayUseEntireIndex() { return (Boolean)values.get("isMayUseEntireIndex"); }
 public void setIsMayUseEntireIndex(Boolean value) { set("isMayUseEntireIndex",value); }
 /** HR7020N070: tinyint(1); nullable=true. */
 public Boolean getIsMayLockALayout() { return (Boolean)values.get("isMayLockALayout"); }
 public void setIsMayLockALayout(Boolean value) { set("isMayLockALayout",value); }
 /** HR7020N071: tinyint(1); nullable=true. */
 public Boolean getIsMayImportCSV() { return (Boolean)values.get("isMayImportCSV"); }
 public void setIsMayImportCSV(Boolean value) { set("isMayImportCSV",value); }
 /** HR7020N073: tinyint(1); nullable=true. */
 public Boolean getIsReviewRequired() { return (Boolean)values.get("isReviewRequired"); }
 public void setIsReviewRequired(Boolean value) { set("isReviewRequired",value); }
 /** HR7020N074: tinyint(1); nullable=true. */
 public Boolean getIsOk() { return (Boolean)values.get("isOk"); }
 public void setIsOk(Boolean value) { set("isOk",value); }
 /** HR7020N075: tinyint(1); nullable=true. */
 public Boolean getIsLockAccess() { return (Boolean)values.get("isLockAccess"); }
 public void setIsLockAccess(Boolean value) { set("isLockAccess",value); }
 /** HR7020N080: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getYesterPayDateHours() { return (java.math.BigDecimal)values.get("yesterPayDateHours"); }
 public void setYesterPayDateHours(java.math.BigDecimal value) { set("yesterPayDateHours",value); }
 /** HR7020N081: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getYesterSingle() { return (java.math.BigDecimal)values.get("yesterSingle"); }
 public void setYesterSingle(java.math.BigDecimal value) { set("yesterSingle",value); }
 /** HR7020N082: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getYesterDouble() { return (java.math.BigDecimal)values.get("yesterDouble"); }
 public void setYesterDouble(java.math.BigDecimal value) { set("yesterDouble",value); }
 /** HR7020N083: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getYesterTriple() { return (java.math.BigDecimal)values.get("yesterTriple"); }
 public void setYesterTriple(java.math.BigDecimal value) { set("yesterTriple",value); }
 /** HR7020N092: tinyint(1); nullable=true. */
 public Boolean getIsHidden() { return (Boolean)values.get("isHidden"); }
 public void setIsHidden(Boolean value) { set("isHidden",value); }
 /** HR7020N093: tinyint(1); nullable=true. */
 public Boolean getIsSelectTick() { return (Boolean)values.get("isSelectTick"); }
 public void setIsSelectTick(Boolean value) { set("isSelectTick",value); }
 /** HR7020N094: tinyint(1); nullable=true. */
 public Boolean getIsSelectFlag() { return (Boolean)values.get("isSelectFlag"); }
 public void setIsSelectFlag(Boolean value) { set("isSelectFlag",value); }
 /** HR7020N095: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getRevisedTime() { return (java.math.BigDecimal)values.get("revisedTime"); }
 public void setRevisedTime(java.math.BigDecimal value) { set("revisedTime",value); }
 /** HR7020N096: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getRevisedDate() { return (java.math.BigDecimal)values.get("revisedDate"); }
 public void setRevisedDate(java.math.BigDecimal value) { set("revisedDate",value); }
 /** HR7020N026: datetime(6); nullable=true. */
 public java.sql.Timestamp getClockInDateTime() { return (java.sql.Timestamp)values.get("clockInDateTime"); }
 public void setClockInDateTime(java.sql.Timestamp value) { set("clockInDateTime",value); }
 /** HR7020N027: datetime(6); nullable=true. */
 public java.sql.Timestamp getClockOutDateTime() { return (java.sql.Timestamp)values.get("clockOutDateTime"); }
 public void setClockOutDateTime(java.sql.Timestamp value) { set("clockOutDateTime",value); }
 /** HR7020N059: datetime(6); nullable=true. */
 public java.sql.Timestamp getCurrentPayDateTime() { return (java.sql.Timestamp)values.get("currentPayDateTime"); }
 public void setCurrentPayDateTime(java.sql.Timestamp value) { set("currentPayDateTime",value); }
 public Object get(String column){return values.get(column);}
 public java.util.Map<String,Object> snapshot(){return java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(values));}
 public void set(String column,Object value){
  switch(column){
   case "browserModule": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for browserModule");if(value!=null && ((String)value).length()>2)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "browserTable": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for browserTable"); break;
   case "launchProductionBrowser": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for launchProductionBrowser");if(value!=null && ((String)value).length()>12)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "launchProductionItem": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for launchProductionItem");if(value!=null && ((String)value).length()>4)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "workOrderId": if(value!=null && !(value instanceof java.math.BigInteger))throw new IllegalArgumentException("Wrong Java type for workOrderId"); break;
   case "workOrderStopsId": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for workOrderStopsId"); break;
   case "shiftCodeId": if(value!=null && !(value instanceof java.math.BigInteger))throw new IllegalArgumentException("Wrong Java type for shiftCodeId"); break;
   case "activeRating": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for activeRating"); break;
   case "invoiceBatchId": if(value!=null && !(value instanceof java.math.BigInteger))throw new IllegalArgumentException("Wrong Java type for invoiceBatchId"); break;
   case "paymentsBatchId": if(value!=null && !(value instanceof java.math.BigInteger))throw new IllegalArgumentException("Wrong Java type for paymentsBatchId"); break;
   case "paymentId": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for paymentId"); break;
   case "personId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for personId");if(loaded && !java.util.Objects.equals(values.get(column),value))throw new IllegalStateException("Loaded keys are immutable");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "personKey": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for personKey");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "personDesc": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for personDesc");if(value!=null && ((String)value).length()>90)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "loginPassword": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for loginPassword");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "securityGroupId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for securityGroupId");if(value!=null && ((String)value).length()>1)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "securityLevelId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for securityLevelId");if(value!=null && ((String)value).length()>1)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "frozenPlanPassword": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for frozenPlanPassword");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "mailServer": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for mailServer");if(value!=null && ((String)value).length()>50)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "departmentId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for departmentId");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "titleId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for titleId");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "salutation": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for salutation");if(value!=null && ((String)value).length()>10)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "firstName": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for firstName");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "middleName": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for middleName");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "lastName": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for lastName");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "launchBrowser": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for launchBrowser");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "visualShopUser": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for visualShopUser");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "productionLineId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for productionLineId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "processLineId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for processLineId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "email": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for email");if(value!=null && ((String)value).length()>50)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "mailUser": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for mailUser");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "mailPass": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for mailPass");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "notificationEmail": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for notificationEmail");if(value!=null && ((String)value).length()>95)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "inputSubfolder": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for inputSubfolder");if(value!=null && ((String)value).length()>90)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "employeeStamp": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for employeeStamp");if(value!=null && ((String)value).length()>12)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "defaultActivity": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for defaultActivity");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "supervisor": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for supervisor");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "defaultAsset": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for defaultAsset");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "osUser": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for osUser");if(value!=null && ((String)value).length()>90)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "defaultLook": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for defaultLook");if(value!=null && ((String)value).length()>90)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "scannerSubfolder": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for scannerSubfolder");if(value!=null && ((String)value).length()>60)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "cameraSubfolder": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for cameraSubfolder");if(value!=null && ((String)value).length()>60)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "locationCodeId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for locationCodeId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "productionStamp": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for productionStamp");if(value!=null && ((String)value).length()>12)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "currentAsset": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for currentAsset");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "currentToolingTag": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for currentToolingTag");if(value!=null && ((String)value).length()>12)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "outputDeviceId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for outputDeviceId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "languageId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for languageId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "companyId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for companyId");if(value!=null && ((String)value).length()>3)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "fileSystemId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for fileSystemId");if(value!=null && ((String)value).length()>4)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "operatorType": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for operatorType");if(value!=null && ((String)value).length()>3)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "operatorLevel": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for operatorLevel");if(value!=null && ((String)value).length()>3)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "cellPhone": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for cellPhone");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "smsText": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for smsText");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "directPhone": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for directPhone");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "comment": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for comment");if(value!=null && ((String)value).length()>60)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "networkSecurityGroupId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for networkSecurityGroupId");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "barCodeId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for barCodeId");if(value!=null && ((String)value).length()>12)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "certificationSpecification": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for certificationSpecification");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "myDefaultSite": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for myDefaultSite");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "currentCheckNumber": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for currentCheckNumber");if(value!=null && ((String)value).length()>10)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "alert1Label": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for alert1Label");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "alert2Label": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for alert2Label");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "alert3Label": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for alert3Label");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "alert1Message": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for alert1Message");if(value!=null && ((String)value).length()>60)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "alert2Message": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for alert2Message");if(value!=null && ((String)value).length()>60)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "alert3Message": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for alert3Message");if(value!=null && ((String)value).length()>60)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "siteId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for siteId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "legacy_A119": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for legacy_A119");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "revisedBy": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for revisedBy");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "setUpDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for setUpDate"); break;
   case "hireDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for hireDate"); break;
   case "reviewDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for reviewDate"); break;
   case "birthDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for birthDate"); break;
   case "terminationDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for terminationDate"); break;
   case "isShowWorkOrderMenu": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isShowWorkOrderMenu"); break;
   case "checkAmount": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for checkAmount"); break;
   case "isIncludeOnNotifications": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isIncludeOnNotifications"); break;
   case "invoiceDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for invoiceDate"); break;
   case "isHideUserLogin": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isHideUserLogin"); break;
   case "isTurnOnActivityLog": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isTurnOnActivityLog"); break;
   case "isAllowEmail": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAllowEmail"); break;
   case "isTrainingMode": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isTrainingMode"); break;
   case "isAllowProductionRelease": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAllowProductionRelease"); break;
   case "isAllowQualityRelease": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAllowQualityRelease"); break;
   case "isCreateFolders": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isCreateFolders"); break;
   case "isAllowFrozenPlanEdit": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAllowFrozenPlanEdit"); break;
   case "isShowAdministrationMenu": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isShowAdministrationMenu"); break;
   case "expirationDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for expirationDate"); break;
   case "isLevelIi": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isLevelIi"); break;
   case "isLevelIii": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isLevelIii"); break;
   case "isShowRisePlanningMessages": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isShowRisePlanningMessages"); break;
   case "costRate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for costRate"); break;
   case "billingRate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for billingRate"); break;
   case "isUserLogin": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isUserLogin"); break;
   case "isAllowOutsideProcessRecei": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAllowOutsideProcessRecei"); break;
   case "isAllowEditSelected": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAllowEditSelected"); break;
   case "isAllowDeleteSelected": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAllowDeleteSelected"); break;
   case "isShowAccountingMenu": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isShowAccountingMenu"); break;
   case "isAllowKillLinkedRecords": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAllowKillLinkedRecords"); break;
   case "isOldIsHidden": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isOldIsHidden"); break;
   case "isShowEquipmentLoads": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isShowEquipmentLoads"); break;
   case "isAllowLookupEdit": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAllowLookupEdit"); break;
   case "directExtension": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for directExtension"); break;
   case "isTempEmployee": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isTempEmployee"); break;
   case "isCustomerManager": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isCustomerManager"); break;
   case "isShowPaintShopMenu": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isShowPaintShopMenu"); break;
   case "isShowInventoryMenu": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isShowInventoryMenu"); break;
   case "isOnsite": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isOnsite"); break;
   case "isClockedOnJob": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isClockedOnJob"); break;
   case "isShowLogin": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isShowLogin"); break;
   case "isShowBillingMenu": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isShowBillingMenu"); break;
   case "isControlledUnclassifiedInformation": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isControlledUnclassifiedInformation"); break;
   case "isItar": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isItar"); break;
   case "isHideMenu": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isHideMenu"); break;
   case "isAutoLogOnToArea": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAutoLogOnToArea"); break;
   case "isAllowPlanningAtOrderEntry": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAllowPlanningAtOrderEntry"); break;
   case "isAllowOnlyPrintersInUserList": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAllowOnlyPrintersInUserList"); break;
   case "isOkToChangeSite": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isOkToChangeSite"); break;
   case "isOperator": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isOperator"); break;
   case "isTrackTime": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isTrackTime"); break;
   case "detailsPerDay": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for detailsPerDay"); break;
   case "laborAllocationRate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for laborAllocationRate"); break;
   case "isAlert1List": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAlert1List"); break;
   case "isAlert2List": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAlert2List"); break;
   case "isAlert3List": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAlert3List"); break;
   case "isMayChangeIndex": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isMayChangeIndex"); break;
   case "isMayFindLinks": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isMayFindLinks"); break;
   case "isMayHideRecords": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isMayHideRecords"); break;
   case "isMayRevealRecords": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isMayRevealRecords"); break;
   case "isMayDumpToExcel": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isMayDumpToExcel"); break;
   case "isMayAccessSettings": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isMayAccessSettings"); break;
   case "isMayAccessFileNotes": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isMayAccessFileNotes"); break;
   case "isMayUseEntireIndex": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isMayUseEntireIndex"); break;
   case "isMayLockALayout": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isMayLockALayout"); break;
   case "isMayImportCSV": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isMayImportCSV"); break;
   case "isReviewRequired": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isReviewRequired"); break;
   case "isOk": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isOk"); break;
   case "isLockAccess": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isLockAccess"); break;
   case "yesterPayDateHours": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for yesterPayDateHours"); break;
   case "yesterSingle": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for yesterSingle"); break;
   case "yesterDouble": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for yesterDouble"); break;
   case "yesterTriple": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for yesterTriple"); break;
   case "isHidden": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isHidden"); break;
   case "isSelectTick": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSelectTick"); break;
   case "isSelectFlag": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSelectFlag"); break;
   case "revisedTime": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for revisedTime"); break;
   case "revisedDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for revisedDate"); break;
   case "clockInDateTime": if(value!=null && !(value instanceof java.sql.Timestamp))throw new IllegalArgumentException("Wrong Java type for clockInDateTime"); break;
   case "clockOutDateTime": if(value!=null && !(value instanceof java.sql.Timestamp))throw new IllegalArgumentException("Wrong Java type for clockOutDateTime"); break;
   case "currentPayDateTime": if(value!=null && !(value instanceof java.sql.Timestamp))throw new IllegalArgumentException("Wrong Java type for currentPayDateTime"); break;
   default:throw new IllegalArgumentException("Unknown SQL column: "+column);
  }
  values.put(column,value);dirty.add(column);
 }
 public static beanHR7020 from(java.sql.ResultSet rs)throws java.sql.SQLException {
  beanHR7020 bean=new beanHR7020();
  bean.values.put("browserModule",rs.getString("browserModule"));
  bean.values.put("browserTable",(rs.getObject("browserTable")==null?null:rs.getLong("browserTable")));
  bean.values.put("launchProductionBrowser",rs.getString("launchProductionBrowser"));
  bean.values.put("launchProductionItem",rs.getString("launchProductionItem"));
  bean.values.put("workOrderId",(rs.getString("workOrderId")==null?null:new java.math.BigInteger(rs.getString("workOrderId"))));
  bean.values.put("workOrderStopsId",(rs.getObject("workOrderStopsId")==null?null:rs.getLong("workOrderStopsId")));
  bean.values.put("shiftCodeId",(rs.getString("shiftCodeId")==null?null:new java.math.BigInteger(rs.getString("shiftCodeId"))));
  bean.values.put("activeRating",(rs.getObject("activeRating")==null?null:rs.getLong("activeRating")));
  bean.values.put("invoiceBatchId",(rs.getString("invoiceBatchId")==null?null:new java.math.BigInteger(rs.getString("invoiceBatchId"))));
  bean.values.put("paymentsBatchId",(rs.getString("paymentsBatchId")==null?null:new java.math.BigInteger(rs.getString("paymentsBatchId"))));
  bean.values.put("paymentId",(rs.getObject("paymentId")==null?null:rs.getLong("paymentId")));
  bean.values.put("personId",rs.getString("personId"));
  bean.values.put("personKey",rs.getString("personKey"));
  bean.values.put("personDesc",rs.getString("personDesc"));
  bean.values.put("loginPassword",rs.getString("loginPassword"));
  bean.values.put("securityGroupId",rs.getString("securityGroupId"));
  bean.values.put("securityLevelId",rs.getString("securityLevelId"));
  bean.values.put("frozenPlanPassword",rs.getString("frozenPlanPassword"));
  bean.values.put("mailServer",rs.getString("mailServer"));
  bean.values.put("departmentId",rs.getString("departmentId"));
  bean.values.put("titleId",rs.getString("titleId"));
  bean.values.put("salutation",rs.getString("salutation"));
  bean.values.put("firstName",rs.getString("firstName"));
  bean.values.put("middleName",rs.getString("middleName"));
  bean.values.put("lastName",rs.getString("lastName"));
  bean.values.put("launchBrowser",rs.getString("launchBrowser"));
  bean.values.put("visualShopUser",rs.getString("visualShopUser"));
  bean.values.put("productionLineId",rs.getString("productionLineId"));
  bean.values.put("processLineId",rs.getString("processLineId"));
  bean.values.put("email",rs.getString("email"));
  bean.values.put("mailUser",rs.getString("mailUser"));
  bean.values.put("mailPass",rs.getString("mailPass"));
  bean.values.put("notificationEmail",rs.getString("notificationEmail"));
  bean.values.put("inputSubfolder",rs.getString("inputSubfolder"));
  bean.values.put("employeeStamp",rs.getString("employeeStamp"));
  bean.values.put("defaultActivity",rs.getString("defaultActivity"));
  bean.values.put("supervisor",rs.getString("supervisor"));
  bean.values.put("defaultAsset",rs.getString("defaultAsset"));
  bean.values.put("osUser",rs.getString("osUser"));
  bean.values.put("defaultLook",rs.getString("defaultLook"));
  bean.values.put("scannerSubfolder",rs.getString("scannerSubfolder"));
  bean.values.put("cameraSubfolder",rs.getString("cameraSubfolder"));
  bean.values.put("locationCodeId",rs.getString("locationCodeId"));
  bean.values.put("productionStamp",rs.getString("productionStamp"));
  bean.values.put("currentAsset",rs.getString("currentAsset"));
  bean.values.put("currentToolingTag",rs.getString("currentToolingTag"));
  bean.values.put("outputDeviceId",rs.getString("outputDeviceId"));
  bean.values.put("languageId",rs.getString("languageId"));
  bean.values.put("companyId",rs.getString("companyId"));
  bean.values.put("fileSystemId",rs.getString("fileSystemId"));
  bean.values.put("operatorType",rs.getString("operatorType"));
  bean.values.put("operatorLevel",rs.getString("operatorLevel"));
  bean.values.put("cellPhone",rs.getString("cellPhone"));
  bean.values.put("smsText",rs.getString("smsText"));
  bean.values.put("directPhone",rs.getString("directPhone"));
  bean.values.put("comment",rs.getString("comment"));
  bean.values.put("networkSecurityGroupId",rs.getString("networkSecurityGroupId"));
  bean.values.put("barCodeId",rs.getString("barCodeId"));
  bean.values.put("certificationSpecification",rs.getString("certificationSpecification"));
  bean.values.put("myDefaultSite",rs.getString("myDefaultSite"));
  bean.values.put("currentCheckNumber",rs.getString("currentCheckNumber"));
  bean.values.put("alert1Label",rs.getString("alert1Label"));
  bean.values.put("alert2Label",rs.getString("alert2Label"));
  bean.values.put("alert3Label",rs.getString("alert3Label"));
  bean.values.put("alert1Message",rs.getString("alert1Message"));
  bean.values.put("alert2Message",rs.getString("alert2Message"));
  bean.values.put("alert3Message",rs.getString("alert3Message"));
  bean.values.put("siteId",rs.getString("siteId"));
  bean.values.put("legacy_A119",rs.getString("legacy_A119"));
  bean.values.put("revisedBy",rs.getString("revisedBy"));
  bean.values.put("setUpDate",rs.getBigDecimal("setUpDate"));
  bean.values.put("hireDate",rs.getBigDecimal("hireDate"));
  bean.values.put("reviewDate",rs.getBigDecimal("reviewDate"));
  bean.values.put("birthDate",rs.getBigDecimal("birthDate"));
  bean.values.put("terminationDate",rs.getBigDecimal("terminationDate"));
  bean.values.put("isShowWorkOrderMenu",(rs.getObject("isShowWorkOrderMenu")==null?null:rs.getBoolean("isShowWorkOrderMenu")));
  bean.values.put("checkAmount",rs.getBigDecimal("checkAmount"));
  bean.values.put("isIncludeOnNotifications",(rs.getObject("isIncludeOnNotifications")==null?null:rs.getBoolean("isIncludeOnNotifications")));
  bean.values.put("invoiceDate",rs.getBigDecimal("invoiceDate"));
  bean.values.put("isHideUserLogin",(rs.getObject("isHideUserLogin")==null?null:rs.getBoolean("isHideUserLogin")));
  bean.values.put("isTurnOnActivityLog",(rs.getObject("isTurnOnActivityLog")==null?null:rs.getBoolean("isTurnOnActivityLog")));
  bean.values.put("isAllowEmail",(rs.getObject("isAllowEmail")==null?null:rs.getBoolean("isAllowEmail")));
  bean.values.put("isTrainingMode",(rs.getObject("isTrainingMode")==null?null:rs.getBoolean("isTrainingMode")));
  bean.values.put("isAllowProductionRelease",(rs.getObject("isAllowProductionRelease")==null?null:rs.getBoolean("isAllowProductionRelease")));
  bean.values.put("isAllowQualityRelease",(rs.getObject("isAllowQualityRelease")==null?null:rs.getBoolean("isAllowQualityRelease")));
  bean.values.put("isCreateFolders",(rs.getObject("isCreateFolders")==null?null:rs.getBoolean("isCreateFolders")));
  bean.values.put("isAllowFrozenPlanEdit",(rs.getObject("isAllowFrozenPlanEdit")==null?null:rs.getBoolean("isAllowFrozenPlanEdit")));
  bean.values.put("isShowAdministrationMenu",(rs.getObject("isShowAdministrationMenu")==null?null:rs.getBoolean("isShowAdministrationMenu")));
  bean.values.put("expirationDate",rs.getBigDecimal("expirationDate"));
  bean.values.put("isLevelIi",(rs.getObject("isLevelIi")==null?null:rs.getBoolean("isLevelIi")));
  bean.values.put("isLevelIii",(rs.getObject("isLevelIii")==null?null:rs.getBoolean("isLevelIii")));
  bean.values.put("isShowRisePlanningMessages",(rs.getObject("isShowRisePlanningMessages")==null?null:rs.getBoolean("isShowRisePlanningMessages")));
  bean.values.put("costRate",rs.getBigDecimal("costRate"));
  bean.values.put("billingRate",rs.getBigDecimal("billingRate"));
  bean.values.put("isUserLogin",(rs.getObject("isUserLogin")==null?null:rs.getBoolean("isUserLogin")));
  bean.values.put("isAllowOutsideProcessRecei",(rs.getObject("isAllowOutsideProcessRecei")==null?null:rs.getBoolean("isAllowOutsideProcessRecei")));
  bean.values.put("isAllowEditSelected",(rs.getObject("isAllowEditSelected")==null?null:rs.getBoolean("isAllowEditSelected")));
  bean.values.put("isAllowDeleteSelected",(rs.getObject("isAllowDeleteSelected")==null?null:rs.getBoolean("isAllowDeleteSelected")));
  bean.values.put("isShowAccountingMenu",(rs.getObject("isShowAccountingMenu")==null?null:rs.getBoolean("isShowAccountingMenu")));
  bean.values.put("isAllowKillLinkedRecords",(rs.getObject("isAllowKillLinkedRecords")==null?null:rs.getBoolean("isAllowKillLinkedRecords")));
  bean.values.put("isOldIsHidden",(rs.getObject("isOldIsHidden")==null?null:rs.getBoolean("isOldIsHidden")));
  bean.values.put("isShowEquipmentLoads",(rs.getObject("isShowEquipmentLoads")==null?null:rs.getBoolean("isShowEquipmentLoads")));
  bean.values.put("isAllowLookupEdit",(rs.getObject("isAllowLookupEdit")==null?null:rs.getBoolean("isAllowLookupEdit")));
  bean.values.put("directExtension",(rs.getObject("directExtension")==null?null:rs.getLong("directExtension")));
  bean.values.put("isTempEmployee",(rs.getObject("isTempEmployee")==null?null:rs.getBoolean("isTempEmployee")));
  bean.values.put("isCustomerManager",(rs.getObject("isCustomerManager")==null?null:rs.getBoolean("isCustomerManager")));
  bean.values.put("isShowPaintShopMenu",(rs.getObject("isShowPaintShopMenu")==null?null:rs.getBoolean("isShowPaintShopMenu")));
  bean.values.put("isShowInventoryMenu",(rs.getObject("isShowInventoryMenu")==null?null:rs.getBoolean("isShowInventoryMenu")));
  bean.values.put("isOnsite",(rs.getObject("isOnsite")==null?null:rs.getBoolean("isOnsite")));
  bean.values.put("isClockedOnJob",(rs.getObject("isClockedOnJob")==null?null:rs.getBoolean("isClockedOnJob")));
  bean.values.put("isShowLogin",(rs.getObject("isShowLogin")==null?null:rs.getBoolean("isShowLogin")));
  bean.values.put("isShowBillingMenu",(rs.getObject("isShowBillingMenu")==null?null:rs.getBoolean("isShowBillingMenu")));
  bean.values.put("isControlledUnclassifiedInformation",(rs.getObject("isControlledUnclassifiedInformation")==null?null:rs.getBoolean("isControlledUnclassifiedInformation")));
  bean.values.put("isItar",(rs.getObject("isItar")==null?null:rs.getBoolean("isItar")));
  bean.values.put("isHideMenu",(rs.getObject("isHideMenu")==null?null:rs.getBoolean("isHideMenu")));
  bean.values.put("isAutoLogOnToArea",(rs.getObject("isAutoLogOnToArea")==null?null:rs.getBoolean("isAutoLogOnToArea")));
  bean.values.put("isAllowPlanningAtOrderEntry",(rs.getObject("isAllowPlanningAtOrderEntry")==null?null:rs.getBoolean("isAllowPlanningAtOrderEntry")));
  bean.values.put("isAllowOnlyPrintersInUserList",(rs.getObject("isAllowOnlyPrintersInUserList")==null?null:rs.getBoolean("isAllowOnlyPrintersInUserList")));
  bean.values.put("isOkToChangeSite",(rs.getObject("isOkToChangeSite")==null?null:rs.getBoolean("isOkToChangeSite")));
  bean.values.put("isOperator",(rs.getObject("isOperator")==null?null:rs.getBoolean("isOperator")));
  bean.values.put("isTrackTime",(rs.getObject("isTrackTime")==null?null:rs.getBoolean("isTrackTime")));
  bean.values.put("detailsPerDay",(rs.getObject("detailsPerDay")==null?null:rs.getLong("detailsPerDay")));
  bean.values.put("laborAllocationRate",rs.getBigDecimal("laborAllocationRate"));
  bean.values.put("isAlert1List",(rs.getObject("isAlert1List")==null?null:rs.getBoolean("isAlert1List")));
  bean.values.put("isAlert2List",(rs.getObject("isAlert2List")==null?null:rs.getBoolean("isAlert2List")));
  bean.values.put("isAlert3List",(rs.getObject("isAlert3List")==null?null:rs.getBoolean("isAlert3List")));
  bean.values.put("isMayChangeIndex",(rs.getObject("isMayChangeIndex")==null?null:rs.getBoolean("isMayChangeIndex")));
  bean.values.put("isMayFindLinks",(rs.getObject("isMayFindLinks")==null?null:rs.getBoolean("isMayFindLinks")));
  bean.values.put("isMayHideRecords",(rs.getObject("isMayHideRecords")==null?null:rs.getBoolean("isMayHideRecords")));
  bean.values.put("isMayRevealRecords",(rs.getObject("isMayRevealRecords")==null?null:rs.getBoolean("isMayRevealRecords")));
  bean.values.put("isMayDumpToExcel",(rs.getObject("isMayDumpToExcel")==null?null:rs.getBoolean("isMayDumpToExcel")));
  bean.values.put("isMayAccessSettings",(rs.getObject("isMayAccessSettings")==null?null:rs.getBoolean("isMayAccessSettings")));
  bean.values.put("isMayAccessFileNotes",(rs.getObject("isMayAccessFileNotes")==null?null:rs.getBoolean("isMayAccessFileNotes")));
  bean.values.put("isMayUseEntireIndex",(rs.getObject("isMayUseEntireIndex")==null?null:rs.getBoolean("isMayUseEntireIndex")));
  bean.values.put("isMayLockALayout",(rs.getObject("isMayLockALayout")==null?null:rs.getBoolean("isMayLockALayout")));
  bean.values.put("isMayImportCSV",(rs.getObject("isMayImportCSV")==null?null:rs.getBoolean("isMayImportCSV")));
  bean.values.put("isReviewRequired",(rs.getObject("isReviewRequired")==null?null:rs.getBoolean("isReviewRequired")));
  bean.values.put("isOk",(rs.getObject("isOk")==null?null:rs.getBoolean("isOk")));
  bean.values.put("isLockAccess",(rs.getObject("isLockAccess")==null?null:rs.getBoolean("isLockAccess")));
  bean.values.put("yesterPayDateHours",rs.getBigDecimal("yesterPayDateHours"));
  bean.values.put("yesterSingle",rs.getBigDecimal("yesterSingle"));
  bean.values.put("yesterDouble",rs.getBigDecimal("yesterDouble"));
  bean.values.put("yesterTriple",rs.getBigDecimal("yesterTriple"));
  bean.values.put("isHidden",(rs.getObject("isHidden")==null?null:rs.getBoolean("isHidden")));
  bean.values.put("isSelectTick",(rs.getObject("isSelectTick")==null?null:rs.getBoolean("isSelectTick")));
  bean.values.put("isSelectFlag",(rs.getObject("isSelectFlag")==null?null:rs.getBoolean("isSelectFlag")));
  bean.values.put("revisedTime",rs.getBigDecimal("revisedTime"));
  bean.values.put("revisedDate",rs.getBigDecimal("revisedDate"));
  bean.values.put("clockInDateTime",rs.getTimestamp("clockInDateTime"));
  bean.values.put("clockOutDateTime",rs.getTimestamp("clockOutDateTime"));
  bean.values.put("currentPayDateTime",rs.getTimestamp("currentPayDateTime"));
  bean.loaded=true;return bean;
 }
 public static beanHR7020 read(java.sql.Connection db,String personId)throws java.sql.SQLException {
  try(java.sql.PreparedStatement p=db.prepareStatement("SELECT `browserModule`,`browserTable`,`launchProductionBrowser`,`launchProductionItem`,`workOrderId`,`workOrderStopsId`,`shiftCodeId`,`activeRating`,`invoiceBatchId`,`paymentsBatchId`,`paymentId`,`personId`,`personKey`,`personDesc`,`loginPassword`,`securityGroupId`,`securityLevelId`,`frozenPlanPassword`,`mailServer`,`departmentId`,`titleId`,`salutation`,`firstName`,`middleName`,`lastName`,`launchBrowser`,`visualShopUser`,`productionLineId`,`processLineId`,`email`,`mailUser`,`mailPass`,`notificationEmail`,`inputSubfolder`,`employeeStamp`,`defaultActivity`,`supervisor`,`defaultAsset`,`osUser`,`defaultLook`,`scannerSubfolder`,`cameraSubfolder`,`locationCodeId`,`productionStamp`,`currentAsset`,`currentToolingTag`,`outputDeviceId`,`languageId`,`companyId`,`fileSystemId`,`operatorType`,`operatorLevel`,`cellPhone`,`smsText`,`directPhone`,`comment`,`networkSecurityGroupId`,`barCodeId`,`certificationSpecification`,`myDefaultSite`,`currentCheckNumber`,`alert1Label`,`alert2Label`,`alert3Label`,`alert1Message`,`alert2Message`,`alert3Message`,`siteId`,`legacy_A119`,`revisedBy`,`setUpDate`,`hireDate`,`reviewDate`,`birthDate`,`terminationDate`,`isShowWorkOrderMenu`,`checkAmount`,`isIncludeOnNotifications`,`invoiceDate`,`isHideUserLogin`,`isTurnOnActivityLog`,`isAllowEmail`,`isTrainingMode`,`isAllowProductionRelease`,`isAllowQualityRelease`,`isCreateFolders`,`isAllowFrozenPlanEdit`,`isShowAdministrationMenu`,`expirationDate`,`isLevelIi`,`isLevelIii`,`isShowRisePlanningMessages`,`costRate`,`billingRate`,`isUserLogin`,`isAllowOutsideProcessRecei`,`isAllowEditSelected`,`isAllowDeleteSelected`,`isShowAccountingMenu`,`isAllowKillLinkedRecords`,`isOldIsHidden`,`isShowEquipmentLoads`,`isAllowLookupEdit`,`directExtension`,`isTempEmployee`,`isCustomerManager`,`isShowPaintShopMenu`,`isShowInventoryMenu`,`isOnsite`,`isClockedOnJob`,`isShowLogin`,`isShowBillingMenu`,`isControlledUnclassifiedInformation`,`isItar`,`isHideMenu`,`isAutoLogOnToArea`,`isAllowPlanningAtOrderEntry`,`isAllowOnlyPrintersInUserList`,`isOkToChangeSite`,`isOperator`,`isTrackTime`,`detailsPerDay`,`laborAllocationRate`,`isAlert1List`,`isAlert2List`,`isAlert3List`,`isMayChangeIndex`,`isMayFindLinks`,`isMayHideRecords`,`isMayRevealRecords`,`isMayDumpToExcel`,`isMayAccessSettings`,`isMayAccessFileNotes`,`isMayUseEntireIndex`,`isMayLockALayout`,`isMayImportCSV`,`isReviewRequired`,`isOk`,`isLockAccess`,`yesterPayDateHours`,`yesterSingle`,`yesterDouble`,`yesterTriple`,`isHidden`,`isSelectTick`,`isSelectFlag`,`revisedTime`,`revisedDate`,`clockInDateTime`,`clockOutDateTime`,`currentPayDateTime` FROM `hrPerson` WHERE `personId`=?")){
   p.setString(1,personId);
   try(java.sql.ResultSet rs=p.executeQuery()){return rs.next()?from(rs):null;}
  }
 }
 /** Caller owns transaction, authorization and domain validation. No INSERT/DELETE in this probe. */
 public int update(java.sql.Connection db)throws java.sql.SQLException {
  if(!loaded)throw new IllegalStateException("Read an existing row before updating");
  if(db.getAutoCommit())throw new IllegalStateException("Caller must begin a transaction before UPDATE");
  if(dirty.isEmpty())return 0;
  java.util.List<String> changed=new java.util.ArrayList<>(dirty);
  String sets=String.join(",",changed.stream().map(n->"`"+n+"`=?").toArray(String[]::new));
  try(java.sql.PreparedStatement p=db.prepareStatement("UPDATE `hrPerson` SET "+sets+" WHERE `personId`=?")){
   int i=1;for(String n:changed)p.setObject(i++,values.get(n));
   if(values.get("personId")==null || values.get("personId").toString().trim().isEmpty())throw new IllegalStateException("Incomplete logical key");
   p.setObject(i++,values.get("personId"));
   int count=p.executeUpdate();if(count!=1)throw new java.sql.SQLException("Expected one updated row; caller must roll back transaction");
   dirty.clear();return count;
  }
 }
}
