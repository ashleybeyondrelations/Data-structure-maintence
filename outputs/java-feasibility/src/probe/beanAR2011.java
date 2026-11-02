package probe;
/** Generated from native metadata; isolated JDBC feasibility target, not a BrBean replacement. */
public final class beanAR2011 {
 public static final String SQL_TABLE="arCustomerBillto";
 private final java.util.Map<String,Object> values=new java.util.LinkedHashMap<>();
 private final java.util.Set<String> dirty=new java.util.LinkedHashSet<>();
 private boolean loaded;
 /** AR2011A020: bigint; nullable=true. */
 public Long getAttention() { return (Long)values.get("attention"); }
 public void setAttention(Long value) { set("attention",value); }
 /** AR2011A021: bigint; nullable=true. */
 public Long getContact() { return (Long)values.get("contact"); }
 public void setContact(Long value) { set("contact",value); }
 /** AR2011A039: bigint unsigned; nullable=true. */
 public java.math.BigInteger getLastWorkOrder() { return (java.math.BigInteger)values.get("lastWorkOrder"); }
 public void setLastWorkOrder(java.math.BigInteger value) { set("lastWorkOrder",value); }
 /** AR2011C000: varchar(8); nullable=true. */
 public String getCustomerId() { return (String)values.get("customerId"); }
 public void setCustomerId(String value) { set("customerId",value); }
 /** AR2011C001: varchar(6); nullable=true. */
 public String getCustomerBilltoId() { return (String)values.get("customerBilltoId"); }
 public void setCustomerBilltoId(String value) { set("customerBilltoId",value); }
 /** AR2011A000: varchar(14); nullable=true. */
 public String getCustomerBilltoKey() { return (String)values.get("customerBilltoKey"); }
 public void setCustomerBilltoKey(String value) { set("customerBilltoKey",value); }
 /** AR2011A001: varchar(90); nullable=true. */
 public String getCustomerBilltoDesc() { return (String)values.get("customerBilltoDesc"); }
 public void setCustomerBilltoDesc(String value) { set("customerBilltoDesc",value); }
 /** AR2011A002: varchar(20); nullable=true. */
 public String getNickname() { return (String)values.get("nickname"); }
 public void setNickname(String value) { set("nickname",value); }
 /** AR2011A003: varchar(30); nullable=true. */
 public String getAddressLine1() { return (String)values.get("addressLine1"); }
 public void setAddressLine1(String value) { set("addressLine1",value); }
 /** AR2011A004: varchar(30); nullable=true. */
 public String getAddressLine2() { return (String)values.get("addressLine2"); }
 public void setAddressLine2(String value) { set("addressLine2",value); }
 /** AR2011A005: varchar(30); nullable=true. */
 public String getAddressLine3() { return (String)values.get("addressLine3"); }
 public void setAddressLine3(String value) { set("addressLine3",value); }
 /** AR2011A006: varchar(12); nullable=true. */
 public String getAlphaKey() { return (String)values.get("alphaKey"); }
 public void setAlphaKey(String value) { set("alphaKey",value); }
 /** AR2011A007: varchar(30); nullable=true. */
 public String getCity() { return (String)values.get("city"); }
 public void setCity(String value) { set("city",value); }
 /** AR2011A008: varchar(3); nullable=true. */
 public String getCountryId() { return (String)values.get("countryId"); }
 public void setCountryId(String value) { set("countryId",value); }
 /** AR2011A009: varchar(3); nullable=true. */
 public String getCountryStateId() { return (String)values.get("countryStateId"); }
 public void setCountryStateId(String value) { set("countryStateId",value); }
 /** AR2011A010: varchar(40); nullable=true. */
 public String getCityStateAndZip() { return (String)values.get("cityStateAndZip"); }
 public void setCityStateAndZip(String value) { set("cityStateAndZip",value); }
 /** AR2011A011: varchar(12); nullable=true. */
 public String getPostalCode() { return (String)values.get("postalCode"); }
 public void setPostalCode(String value) { set("postalCode",value); }
 /** AR2011A012: varchar(6); nullable=true. */
 public String getImageId() { return (String)values.get("imageId"); }
 public void setImageId(String value) { set("imageId",value); }
 /** AR2011A013: varchar(3); nullable=true. */
 public String getTimeZone() { return (String)values.get("timeZone"); }
 public void setTimeZone(String value) { set("timeZone",value); }
 /** AR2011A014: varchar(20); nullable=true. */
 public String getCompanyPhone1() { return (String)values.get("companyPhone1"); }
 public void setCompanyPhone1(String value) { set("companyPhone1",value); }
 /** AR2011A015: varchar(20); nullable=true. */
 public String getCompanyPhone2() { return (String)values.get("companyPhone2"); }
 public void setCompanyPhone2(String value) { set("companyPhone2",value); }
 /** AR2011A016: varchar(20); nullable=true. */
 public String getCompanyFax() { return (String)values.get("companyFax"); }
 public void setCompanyFax(String value) { set("companyFax",value); }
 /** AR2011A017: varchar(20); nullable=true. */
 public String getCompanyPhone3() { return (String)values.get("companyPhone3"); }
 public void setCompanyPhone3(String value) { set("companyPhone3",value); }
 /** AR2011A018: varchar(3); nullable=true. */
 public String getCurrencyId() { return (String)values.get("currencyId"); }
 public void setCurrencyId(String value) { set("currencyId",value); }
 /** AR2011A019: varchar(80); nullable=true. */
 public String getWebAddress() { return (String)values.get("webAddress"); }
 public void setWebAddress(String value) { set("webAddress",value); }
 /** AR2011A022: varchar(30); nullable=true. */
 public String getAttentionName() { return (String)values.get("attentionName"); }
 public void setAttentionName(String value) { set("attentionName",value); }
 /** AR2011A023: varchar(30); nullable=true. */
 public String getContactName() { return (String)values.get("contactName"); }
 public void setContactName(String value) { set("contactName",value); }
 /** AR2011A024: varchar(50); nullable=true. */
 public String getAttentionEmail() { return (String)values.get("attentionEmail"); }
 public void setAttentionEmail(String value) { set("attentionEmail",value); }
 /** AR2011A025: varchar(50); nullable=true. */
 public String getContactEmail() { return (String)values.get("contactEmail"); }
 public void setContactEmail(String value) { set("contactEmail",value); }
 /** AR2011A026: varchar(20); nullable=true. */
 public String getContactPhone() { return (String)values.get("contactPhone"); }
 public void setContactPhone(String value) { set("contactPhone",value); }
 /** AR2011A027: varchar(50); nullable=true. */
 public String getCertificationEmail() { return (String)values.get("certificationEmail"); }
 public void setCertificationEmail(String value) { set("certificationEmail",value); }
 /** AR2011A028: varchar(50); nullable=true. */
 public String getInvoiceEmail() { return (String)values.get("invoiceEmail"); }
 public void setInvoiceEmail(String value) { set("invoiceEmail",value); }
 /** AR2011A029: varchar(50); nullable=true. */
 public String getStatementEmail() { return (String)values.get("statementEmail"); }
 public void setStatementEmail(String value) { set("statementEmail",value); }
 /** AR2011A030: varchar(60); nullable=true. */
 public String getCommentBox() { return (String)values.get("commentBox"); }
 public void setCommentBox(String value) { set("commentBox",value); }
 /** AR2011A031: varchar(20); nullable=true. */
 public String getPackagingTypeId() { return (String)values.get("packagingTypeId"); }
 public void setPackagingTypeId(String value) { set("packagingTypeId",value); }
 /** AR2011A032: varchar(6); nullable=true. */
 public String getUnitOfPrice() { return (String)values.get("unitOfPrice"); }
 public void setUnitOfPrice(String value) { set("unitOfPrice",value); }
 /** AR2011A033: varchar(3); nullable=true. */
 public String getProductionSortOrder() { return (String)values.get("productionSortOrder"); }
 public void setProductionSortOrder(String value) { set("productionSortOrder",value); }
 /** AR2011A034: varchar(6); nullable=true. */
 public String getPaymentsAppliedBy() { return (String)values.get("paymentsAppliedBy"); }
 public void setPaymentsAppliedBy(String value) { set("paymentsAppliedBy",value); }
 /** AR2011A035: varchar(6); nullable=true. */
 public String getManager() { return (String)values.get("manager"); }
 public void setManager(String value) { set("manager",value); }
 /** AR2011A036: varchar(25); nullable=true. */
 public String getOuraccount() { return (String)values.get("ouraccount"); }
 public void setOuraccount(String value) { set("ouraccount",value); }
 /** AR2011A037: varchar(3); nullable=true. */
 public String getPriority() { return (String)values.get("priority"); }
 public void setPriority(String value) { set("priority",value); }
 /** AR2011A038: varchar(8); nullable=true. */
 public String getLastInvoice() { return (String)values.get("lastInvoice"); }
 public void setLastInvoice(String value) { set("lastInvoice",value); }
 /** AR2011A040: varchar(8); nullable=true. */
 public String getLastPaymentCheck() { return (String)values.get("lastPaymentCheck"); }
 public void setLastPaymentCheck(String value) { set("lastPaymentCheck",value); }
 /** AR2011A041: varchar(30); nullable=true. */
 public String getUpsAccount() { return (String)values.get("upsAccount"); }
 public void setUpsAccount(String value) { set("upsAccount",value); }
 /** AR2011A042: varchar(30); nullable=true. */
 public String getFedExAccount() { return (String)values.get("fedExAccount"); }
 public void setFedExAccount(String value) { set("fedExAccount",value); }
 /** AR2011A043: varchar(6); nullable=true. */
 public String getCustomerShipToId() { return (String)values.get("customerShipToId"); }
 public void setCustomerShipToId(String value) { set("customerShipToId",value); }
 /** AR2011A044: varchar(6); nullable=true. */
 public String getDefaultLocation() { return (String)values.get("defaultLocation"); }
 public void setDefaultLocation(String value) { set("defaultLocation",value); }
 /** AR2011A045: varchar(6); nullable=true. */
 public String getArTermsId() { return (String)values.get("arTermsId"); }
 public void setArTermsId(String value) { set("arTermsId",value); }
 /** AR2011A046: varchar(20); nullable=true. */
 public String getCreditLimitId() { return (String)values.get("creditLimitId"); }
 public void setCreditLimitId(String value) { set("creditLimitId",value); }
 /** AR2011A047: varchar(6); nullable=true. */
 public String getFinanceChargeId() { return (String)values.get("financeChargeId"); }
 public void setFinanceChargeId(String value) { set("financeChargeId",value); }
 /** AR2011A048: varchar(12); nullable=true. */
 public String getPackageTypeId() { return (String)values.get("packageTypeId"); }
 public void setPackageTypeId(String value) { set("packageTypeId",value); }
 /** AR2011A049: varchar(6); nullable=true. */
 public String getSalesGroup() { return (String)values.get("salesGroup"); }
 public void setSalesGroup(String value) { set("salesGroup",value); }
 /** AR2011A050: varchar(20); nullable=true. */
 public String getShipZoneId() { return (String)values.get("shipZoneId"); }
 public void setShipZoneId(String value) { set("shipZoneId",value); }
 /** AR2011A051: varchar(20); nullable=true. */
 public String getShipMethodId() { return (String)values.get("shipMethodId"); }
 public void setShipMethodId(String value) { set("shipMethodId",value); }
 /** AR2011A052: varchar(40); nullable=true. */
 public String getQbCompanyName() { return (String)values.get("qbCompanyName"); }
 public void setQbCompanyName(String value) { set("qbCompanyName",value); }
 /** AR2011A053: varchar(30); nullable=true. */
 public String getQuickbooksCustomerName() { return (String)values.get("quickbooksCustomerName"); }
 public void setQuickbooksCustomerName(String value) { set("quickbooksCustomerName",value); }
 /** AR2011A054: varchar(20); nullable=true. */
 public String getCustomerGroupId() { return (String)values.get("customerGroupId"); }
 public void setCustomerGroupId(String value) { set("customerGroupId",value); }
 /** AR2011A055: varchar(20); nullable=true. */
 public String getCustomerLevelId() { return (String)values.get("customerLevelId"); }
 public void setCustomerLevelId(String value) { set("customerLevelId",value); }
 /** AR2011A056: varchar(20); nullable=true. */
 public String getCustomerClassId() { return (String)values.get("customerClassId"); }
 public void setCustomerClassId(String value) { set("customerClassId",value); }
 /** AR2011A057: varchar(12); nullable=true. */
 public String getQuickbooksCustomerClass() { return (String)values.get("quickbooksCustomerClass"); }
 public void setQuickbooksCustomerClass(String value) { set("quickbooksCustomerClass",value); }
 /** AR2011A058: varchar(20); nullable=true. */
 public String getBlanketPo() { return (String)values.get("blanketPo"); }
 public void setBlanketPo(String value) { set("blanketPo",value); }
 /** AR2011A059: varchar(30); nullable=true. */
 public String getFederalTaxId() { return (String)values.get("federalTaxId"); }
 public void setFederalTaxId(String value) { set("federalTaxId",value); }
 /** AR2011A060: varchar(6); nullable=true. */
 public String getPriceListId() { return (String)values.get("priceListId"); }
 public void setPriceListId(String value) { set("priceListId",value); }
 /** AR2011A061: varchar(20); nullable=true. */
 public String getSalesTerritoryId() { return (String)values.get("salesTerritoryId"); }
 public void setSalesTerritoryId(String value) { set("salesTerritoryId",value); }
 /** AR2011A062: varchar(6); nullable=true. */
 public String getSalesTax() { return (String)values.get("salesTax"); }
 public void setSalesTax(String value) { set("salesTax",value); }
 /** AR2011A063: varchar(30); nullable=true. */
 public String getTaxExemptId() { return (String)values.get("taxExemptId"); }
 public void setTaxExemptId(String value) { set("taxExemptId",value); }
 /** AR2011A064: varchar(6); nullable=true. */
 public String getCertificationChargeCode() { return (String)values.get("certificationChargeCode"); }
 public void setCertificationChargeCode(String value) { set("certificationChargeCode",value); }
 /** AR2011A065: varchar(6); nullable=true. */
 public String getPackChargeCode() { return (String)values.get("packChargeCode"); }
 public void setPackChargeCode(String value) { set("packChargeCode",value); }
 /** AR2011A066: varchar(6); nullable=true. */
 public String getUnpackChargeCode() { return (String)values.get("unpackChargeCode"); }
 public void setUnpackChargeCode(String value) { set("unpackChargeCode",value); }
 /** AR2011A067: varchar(6); nullable=true. */
 public String getWastetreatmentChargeCode() { return (String)values.get("wastetreatmentChargeCode"); }
 public void setWastetreatmentChargeCode(String value) { set("wastetreatmentChargeCode",value); }
 /** AR2011A068: varchar(6); nullable=true. */
 public String getEnergychargecode() { return (String)values.get("energychargecode"); }
 public void setEnergychargecode(String value) { set("energychargecode",value); }
 /** AR2011A069: varchar(6); nullable=true. */
 public String getChargeCode1() { return (String)values.get("chargeCode1"); }
 public void setChargeCode1(String value) { set("chargeCode1",value); }
 /** AR2011A070: varchar(6); nullable=true. */
 public String getChargeCode2() { return (String)values.get("chargeCode2"); }
 public void setChargeCode2(String value) { set("chargeCode2",value); }
 /** AR2011A071: varchar(6); nullable=true. */
 public String getProductCodeId() { return (String)values.get("productCodeId"); }
 public void setProductCodeId(String value) { set("productCodeId",value); }
 /** AR2011A072: varchar(6); nullable=true. */
 public String getNadcapcertCode() { return (String)values.get("nadcapcertCode"); }
 public void setNadcapcertCode(String value) { set("nadcapcertCode",value); }
 /** AR2011A073: varchar(16); nullable=true. */
 public String getTaxResalesNumber() { return (String)values.get("taxResalesNumber"); }
 public void setTaxResalesNumber(String value) { set("taxResalesNumber",value); }
 /** AR2011A074: varchar(6); nullable=true. */
 public String getSalutationId() { return (String)values.get("salutationId"); }
 public void setSalutationId(String value) { set("salutationId",value); }
 /** AR2011A075: varchar(30); nullable=true. */
 public String getFirstName() { return (String)values.get("firstName"); }
 public void setFirstName(String value) { set("firstName",value); }
 /** AR2011A076: varchar(1); nullable=true. */
 public String getMiddleInitial() { return (String)values.get("middleInitial"); }
 public void setMiddleInitial(String value) { set("middleInitial",value); }
 /** AR2011A077: varchar(30); nullable=true. */
 public String getLastName() { return (String)values.get("lastName"); }
 public void setLastName(String value) { set("lastName",value); }
 /** AR2011A079: varchar(60); nullable=true. */
 public String getBilltoBillingNotes() { return (String)values.get("billtoBillingNotes"); }
 public void setBilltoBillingNotes(String value) { set("billtoBillingNotes",value); }
 /** AR2011A080: varchar(6); nullable=true. */
 public String getPriceChangedBy() { return (String)values.get("priceChangedBy"); }
 public void setPriceChangedBy(String value) { set("priceChangedBy",value); }
 /** AR2011A081: varchar(6); nullable=true. */
 public String getQbSalutation() { return (String)values.get("qbSalutation"); }
 public void setQbSalutation(String value) { set("qbSalutation",value); }
 /** AR2011A082: varchar(30); nullable=true. */
 public String getQbFirstName() { return (String)values.get("qbFirstName"); }
 public void setQbFirstName(String value) { set("qbFirstName",value); }
 /** AR2011A083: varchar(30); nullable=true. */
 public String getQbMiddleName() { return (String)values.get("qbMiddleName"); }
 public void setQbMiddleName(String value) { set("qbMiddleName",value); }
 /** AR2011A084: varchar(30); nullable=true. */
 public String getQbLastName() { return (String)values.get("qbLastName"); }
 public void setQbLastName(String value) { set("qbLastName",value); }
 /** AR2011A085: varchar(20); nullable=true. */
 public String getQbCellPhone() { return (String)values.get("qbCellPhone"); }
 public void setQbCellPhone(String value) { set("qbCellPhone",value); }
 /** AR2011A086: varchar(50); nullable=true. */
 public String getQbEmail() { return (String)values.get("qbEmail"); }
 public void setQbEmail(String value) { set("qbEmail",value); }
 /** AR2011A087: varchar(12); nullable=true. */
 public String getQbClass() { return (String)values.get("qbClass"); }
 public void setQbClass(String value) { set("qbClass",value); }
 /** AR2011A088: varchar(30); nullable=true. */
 public String getQbCustomerTitle() { return (String)values.get("qbCustomerTitle"); }
 public void setQbCustomerTitle(String value) { set("qbCustomerTitle",value); }
 /** AR2011A090: varchar(10); nullable=true. */
 public String getCreditStatus() { return (String)values.get("creditStatus"); }
 public void setCreditStatus(String value) { set("creditStatus",value); }
 /** AR2011A099: varchar(6); nullable=true. */
 public String getSiteId() { return (String)values.get("siteId"); }
 public void setSiteId(String value) { set("siteId",value); }
 /** AR2011A100: varchar(1); nullable=true. */
 public String getLegacy_A100() { return (String)values.get("legacy_A100"); }
 public void setLegacy_A100(String value) { set("legacy_A100",value); }
 /** AR2011A101: varchar(6); nullable=true. */
 public String getRevisedBy() { return (String)values.get("revisedBy"); }
 public void setRevisedBy(String value) { set("revisedBy",value); }
 /** AR2011N000: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getCustomerSince() { return (java.math.BigDecimal)values.get("customerSince"); }
 public void setCustomerSince(java.math.BigDecimal value) { set("customerSince",value); }
 /** AR2011N001: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getFirstOrderDate() { return (java.math.BigDecimal)values.get("firstOrderDate"); }
 public void setFirstOrderDate(java.math.BigDecimal value) { set("firstOrderDate",value); }
 /** AR2011N002: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getFirstPaymentDate() { return (java.math.BigDecimal)values.get("firstPaymentDate"); }
 public void setFirstPaymentDate(java.math.BigDecimal value) { set("firstPaymentDate",value); }
 /** AR2011N003: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getFirstContactDate() { return (java.math.BigDecimal)values.get("firstContactDate"); }
 public void setFirstContactDate(java.math.BigDecimal value) { set("firstContactDate",value); }
 /** AR2011N004: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getFirstStatementDate() { return (java.math.BigDecimal)values.get("firstStatementDate"); }
 public void setFirstStatementDate(java.math.BigDecimal value) { set("firstStatementDate",value); }
 /** AR2011N005: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getHistoryStartDate() { return (java.math.BigDecimal)values.get("historyStartDate"); }
 public void setHistoryStartDate(java.math.BigDecimal value) { set("historyStartDate",value); }
 /** AR2011N006: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getLastOrderDate() { return (java.math.BigDecimal)values.get("lastOrderDate"); }
 public void setLastOrderDate(java.math.BigDecimal value) { set("lastOrderDate",value); }
 /** AR2011N007: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getLastPaymentDate() { return (java.math.BigDecimal)values.get("lastPaymentDate"); }
 public void setLastPaymentDate(java.math.BigDecimal value) { set("lastPaymentDate",value); }
 /** AR2011N008: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getLastContactDate() { return (java.math.BigDecimal)values.get("lastContactDate"); }
 public void setLastContactDate(java.math.BigDecimal value) { set("lastContactDate",value); }
 /** AR2011N009: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getLastStatementDate() { return (java.math.BigDecimal)values.get("lastStatementDate"); }
 public void setLastStatementDate(java.math.BigDecimal value) { set("lastStatementDate",value); }
 /** AR2011N010: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getFirstInvoiceDate() { return (java.math.BigDecimal)values.get("firstInvoiceDate"); }
 public void setFirstInvoiceDate(java.math.BigDecimal value) { set("firstInvoiceDate",value); }
 /** AR2011N011: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getLastInvoiceDate() { return (java.math.BigDecimal)values.get("lastInvoiceDate"); }
 public void setLastInvoiceDate(java.math.BigDecimal value) { set("lastInvoiceDate",value); }
 /** AR2011N012: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getArTicklerDate() { return (java.math.BigDecimal)values.get("arTicklerDate"); }
 public void setArTicklerDate(java.math.BigDecimal value) { set("arTicklerDate",value); }
 /** AR2011N013: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getAgingDate() { return (java.math.BigDecimal)values.get("agingDate"); }
 public void setAgingDate(java.math.BigDecimal value) { set("agingDate",value); }
 /** AR2011N014: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getPaymentPromiseDate() { return (java.math.BigDecimal)values.get("paymentPromiseDate"); }
 public void setPaymentPromiseDate(java.math.BigDecimal value) { set("paymentPromiseDate",value); }
 /** AR2011N015: tinyint(1); nullable=true. */
 public Boolean getIsTaxable() { return (Boolean)values.get("isTaxable"); }
 public void setIsTaxable(Boolean value) { set("isTaxable",value); }
 /** AR2011N016: tinyint(1); nullable=true. */
 public Boolean getIsFinanceCharge() { return (Boolean)values.get("isFinanceCharge"); }
 public void setIsFinanceCharge(Boolean value) { set("isFinanceCharge",value); }
 /** AR2011N017: tinyint(1); nullable=true. */
 public Boolean getIsBillable() { return (Boolean)values.get("isBillable"); }
 public void setIsBillable(Boolean value) { set("isBillable",value); }
 /** AR2011N018: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getPaymentPromiseAmount() { return (java.math.BigDecimal)values.get("paymentPromiseAmount"); }
 public void setPaymentPromiseAmount(java.math.BigDecimal value) { set("paymentPromiseAmount",value); }
 /** AR2011N019: bigint; nullable=true. */
 public Long getFinanceChargeDaysLimit() { return (Long)values.get("financeChargeDaysLimit"); }
 public void setFinanceChargeDaysLimit(Long value) { set("financeChargeDaysLimit",value); }
 /** AR2011N020: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getCurrentDue() { return (java.math.BigDecimal)values.get("currentDue"); }
 public void setCurrentDue(java.math.BigDecimal value) { set("currentDue",value); }
 /** AR2011N021: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBalance3160Days() { return (java.math.BigDecimal)values.get("balance3160Days"); }
 public void setBalance3160Days(java.math.BigDecimal value) { set("balance3160Days",value); }
 /** AR2011N022: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBalance6190Days() { return (java.math.BigDecimal)values.get("balance6190Days"); }
 public void setBalance6190Days(java.math.BigDecimal value) { set("balance6190Days",value); }
 /** AR2011N023: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBalance91120Days() { return (java.math.BigDecimal)values.get("balance91120Days"); }
 public void setBalance91120Days(java.math.BigDecimal value) { set("balance91120Days",value); }
 /** AR2011N024: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBalance121150Days() { return (java.math.BigDecimal)values.get("balance121150Days"); }
 public void setBalance121150Days(java.math.BigDecimal value) { set("balance121150Days",value); }
 /** AR2011N025: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBalance151180Days() { return (java.math.BigDecimal)values.get("balance151180Days"); }
 public void setBalance151180Days(java.math.BigDecimal value) { set("balance151180Days",value); }
 /** AR2011N026: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBalance181210Days() { return (java.math.BigDecimal)values.get("balance181210Days"); }
 public void setBalance181210Days(java.math.BigDecimal value) { set("balance181210Days",value); }
 /** AR2011N027: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBalance211240Days() { return (java.math.BigDecimal)values.get("balance211240Days"); }
 public void setBalance211240Days(java.math.BigDecimal value) { set("balance211240Days",value); }
 /** AR2011N028: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBalance241Days() { return (java.math.BigDecimal)values.get("balance241Days"); }
 public void setBalance241Days(java.math.BigDecimal value) { set("balance241Days",value); }
 /** AR2011N029: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getNewFinanceCharge() { return (java.math.BigDecimal)values.get("newFinanceCharge"); }
 public void setNewFinanceCharge(java.math.BigDecimal value) { set("newFinanceCharge",value); }
 /** AR2011N030: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getUnpaidFinanceCharges() { return (java.math.BigDecimal)values.get("unpaidFinanceCharges"); }
 public void setUnpaidFinanceCharges(java.math.BigDecimal value) { set("unpaidFinanceCharges",value); }
 /** AR2011N031: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getOnAccount() { return (java.math.BigDecimal)values.get("onAccount"); }
 public void setOnAccount(java.math.BigDecimal value) { set("onAccount",value); }
 /** AR2011N032: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getYtdFinanceCharge() { return (java.math.BigDecimal)values.get("ytdFinanceCharge"); }
 public void setYtdFinanceCharge(java.math.BigDecimal value) { set("ytdFinanceCharge",value); }
 /** AR2011N033: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getLyFinanceCharge() { return (java.math.BigDecimal)values.get("lyFinanceCharge"); }
 public void setLyFinanceCharge(java.math.BigDecimal value) { set("lyFinanceCharge",value); }
 /** AR2011N034: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBalanceDue() { return (java.math.BigDecimal)values.get("balanceDue"); }
 public void setBalanceDue(java.math.BigDecimal value) { set("balanceDue",value); }
 /** AR2011N035: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getCreditLimit() { return (java.math.BigDecimal)values.get("creditLimit"); }
 public void setCreditLimit(java.math.BigDecimal value) { set("creditLimit",value); }
 /** AR2011N036: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getHighCreditBalance() { return (java.math.BigDecimal)values.get("highCreditBalance"); }
 public void setHighCreditBalance(java.math.BigDecimal value) { set("highCreditBalance",value); }
 /** AR2011N037: bigint; nullable=true. */
 public Long getOldInvoiceDaysAllow() { return (Long)values.get("oldInvoiceDaysAllow"); }
 public void setOldInvoiceDaysAllow(Long value) { set("oldInvoiceDaysAllow",value); }
 /** AR2011N038: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBacklogDollars() { return (java.math.BigDecimal)values.get("backlogDollars"); }
 public void setBacklogDollars(java.math.BigDecimal value) { set("backlogDollars",value); }
 /** AR2011N039: bigint; nullable=true. */
 public Long getDaysSinceLastWo() { return (Long)values.get("daysSinceLastWo"); }
 public void setDaysSinceLastWo(Long value) { set("daysSinceLastWo",value); }
 /** AR2011N040: tinyint(1); nullable=true. */
 public Boolean getIsDisplayBilltoNotes() { return (Boolean)values.get("isDisplayBilltoNotes"); }
 public void setIsDisplayBilltoNotes(Boolean value) { set("isDisplayBilltoNotes",value); }
 /** AR2011N041: tinyint(1); nullable=true. */
 public Boolean getIsDoubleCover() { return (Boolean)values.get("isDoubleCover"); }
 public void setIsDoubleCover(Boolean value) { set("isDoubleCover",value); }
 /** AR2011N042: tinyint(1); nullable=true. */
 public Boolean getIsReworkOk() { return (Boolean)values.get("isReworkOk"); }
 public void setIsReworkOk(Boolean value) { set("isReworkOk",value); }
 /** AR2011N043: tinyint(1); nullable=true. */
 public Boolean getIsCertify() { return (Boolean)values.get("isCertify"); }
 public void setIsCertify(Boolean value) { set("isCertify",value); }
 /** AR2011N044: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getAmountOfLastOrder() { return (java.math.BigDecimal)values.get("amountOfLastOrder"); }
 public void setAmountOfLastOrder(java.math.BigDecimal value) { set("amountOfLastOrder",value); }
 /** AR2011N045: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getAmountOfLastInvoice() { return (java.math.BigDecimal)values.get("amountOfLastInvoice"); }
 public void setAmountOfLastInvoice(java.math.BigDecimal value) { set("amountOfLastInvoice",value); }
 /** AR2011N046: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getAmountOfLastPayment() { return (java.math.BigDecimal)values.get("amountOfLastPayment"); }
 public void setAmountOfLastPayment(java.math.BigDecimal value) { set("amountOfLastPayment",value); }
 /** AR2011N047: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getAmountOfLastStatement() { return (java.math.BigDecimal)values.get("amountOfLastStatement"); }
 public void setAmountOfLastStatement(java.math.BigDecimal value) { set("amountOfLastStatement",value); }
 /** AR2011N048: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getAmountOfLastContact() { return (java.math.BigDecimal)values.get("amountOfLastContact"); }
 public void setAmountOfLastContact(java.math.BigDecimal value) { set("amountOfLastContact",value); }
 /** AR2011N049: bigint; nullable=true. */
 public Long getTurnaroundDays() { return (Long)values.get("turnaroundDays"); }
 public void setTurnaroundDays(Long value) { set("turnaroundDays",value); }
 /** AR2011N050: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getOver90Days() { return (java.math.BigDecimal)values.get("over90Days"); }
 public void setOver90Days(java.math.BigDecimal value) { set("over90Days",value); }
 /** AR2011N051: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getPercentOver90() { return (java.math.BigDecimal)values.get("percentOver90"); }
 public void setPercentOver90(java.math.BigDecimal value) { set("percentOver90",value); }
 /** AR2011N052: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getOver120Days() { return (java.math.BigDecimal)values.get("over120Days"); }
 public void setOver120Days(java.math.BigDecimal value) { set("over120Days",value); }
 /** AR2011N053: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getOver120Percent() { return (java.math.BigDecimal)values.get("over120Percent"); }
 public void setOver120Percent(java.math.BigDecimal value) { set("over120Percent",value); }
 /** AR2011N054: bigint; nullable=true. */
 public Long getQuotesGoodForDays() { return (Long)values.get("quotesGoodForDays"); }
 public void setQuotesGoodForDays(Long value) { set("quotesGoodForDays",value); }
 /** AR2011N055: bigint; nullable=true. */
 public Long getRetentionYears() { return (Long)values.get("retentionYears"); }
 public void setRetentionYears(Long value) { set("retentionYears",value); }
 /** AR2011N056: bigint; nullable=true. */
 public Long getQuantityThreshold() { return (Long)values.get("quantityThreshold"); }
 public void setQuantityThreshold(Long value) { set("quantityThreshold",value); }
 /** AR2011N057: tinyint(1); nullable=true. */
 public Boolean getIsPrintPriceOnPS() { return (Boolean)values.get("isPrintPriceOnPS"); }
 public void setIsPrintPriceOnPS(Boolean value) { set("isPrintPriceOnPS",value); }
 /** AR2011N058: tinyint(1); nullable=true. */
 public Boolean getIsPrintInvoiceDetail() { return (Boolean)values.get("isPrintInvoiceDetail"); }
 public void setIsPrintInvoiceDetail(Boolean value) { set("isPrintInvoiceDetail",value); }
 /** AR2011N059: bigint; nullable=true. */
 public Long getFreeExpedites() { return (Long)values.get("freeExpedites"); }
 public void setFreeExpedites(Long value) { set("freeExpedites",value); }
 /** AR2011N060: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getSalesToday() { return (java.math.BigDecimal)values.get("salesToday"); }
 public void setSalesToday(java.math.BigDecimal value) { set("salesToday",value); }
 /** AR2011N061: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getSalesPtd() { return (java.math.BigDecimal)values.get("salesPtd"); }
 public void setSalesPtd(java.math.BigDecimal value) { set("salesPtd",value); }
 /** AR2011N062: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getSalesQtd() { return (java.math.BigDecimal)values.get("salesQtd"); }
 public void setSalesQtd(java.math.BigDecimal value) { set("salesQtd",value); }
 /** AR2011N063: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getSalesYtd() { return (java.math.BigDecimal)values.get("salesYtd"); }
 public void setSalesYtd(java.math.BigDecimal value) { set("salesYtd",value); }
 /** AR2011N064: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getSalesLy() { return (java.math.BigDecimal)values.get("salesLy"); }
 public void setSalesLy(java.math.BigDecimal value) { set("salesLy",value); }
 /** AR2011N065: bigint; nullable=true. */
 public Long getExpeditesUsed() { return (Long)values.get("expeditesUsed"); }
 public void setExpeditesUsed(Long value) { set("expeditesUsed",value); }
 /** AR2011N066: tinyint(1); nullable=true. */
 public Boolean getIsBillForRework() { return (Boolean)values.get("isBillForRework"); }
 public void setIsBillForRework(Boolean value) { set("isBillForRework",value); }
 /** AR2011N067: tinyint(1); nullable=true. */
 public Boolean getProspect() { return (Boolean)values.get("prospect"); }
 public void setProspect(Boolean value) { set("prospect",value); }
 /** AR2011N068: tinyint(1); nullable=true. */
 public Boolean getCustomer() { return (Boolean)values.get("customer"); }
 public void setCustomer(Boolean value) { set("customer",value); }
 /** AR2011N069: tinyint(1); nullable=true. */
 public Boolean getFormerCustomer() { return (Boolean)values.get("formerCustomer"); }
 public void setFormerCustomer(Boolean value) { set("formerCustomer",value); }
 /** AR2011N070: tinyint(1); nullable=true. */
 public Boolean getIsContractReview() { return (Boolean)values.get("isContractReview"); }
 public void setIsContractReview(Boolean value) { set("isContractReview",value); }
 /** AR2011N071: tinyint(1); nullable=true. */
 public Boolean getIsPriceReview() { return (Boolean)values.get("isPriceReview"); }
 public void setIsPriceReview(Boolean value) { set("isPriceReview",value); }
 /** AR2011N072: tinyint(1); nullable=true. */
 public Boolean getIsInspectionSheet() { return (Boolean)values.get("isInspectionSheet"); }
 public void setIsInspectionSheet(Boolean value) { set("isInspectionSheet",value); }
 /** AR2011N073: tinyint(1); nullable=true. */
 public Boolean getIsFinalInspection() { return (Boolean)values.get("isFinalInspection"); }
 public void setIsFinalInspection(Boolean value) { set("isFinalInspection",value); }
 /** AR2011N074: tinyint(1); nullable=true. */
 public Boolean getIsReceivingInspection() { return (Boolean)values.get("isReceivingInspection"); }
 public void setIsReceivingInspection(Boolean value) { set("isReceivingInspection",value); }
 /** AR2011N075: tinyint(1); nullable=true. */
 public Boolean getIsDetailJobCard() { return (Boolean)values.get("isDetailJobCard"); }
 public void setIsDetailJobCard(Boolean value) { set("isDetailJobCard",value); }
 /** AR2011N076: tinyint(1); nullable=true. */
 public Boolean getIsPrintResultsForm() { return (Boolean)values.get("isPrintResultsForm"); }
 public void setIsPrintResultsForm(Boolean value) { set("isPrintResultsForm",value); }
 /** AR2011N077: tinyint(1); nullable=true. */
 public Boolean getIsActive() { return (Boolean)values.get("isActive"); }
 public void setIsActive(Boolean value) { set("isActive",value); }
 /** AR2011N078: tinyint(1); nullable=true. */
 public Boolean getIsInActive() { return (Boolean)values.get("isInActive"); }
 public void setIsInActive(Boolean value) { set("isInActive",value); }
 /** AR2011N079: tinyint(1); nullable=true. */
 public Boolean getIsVoid() { return (Boolean)values.get("isVoid"); }
 public void setIsVoid(Boolean value) { set("isVoid",value); }
 /** AR2011N080: tinyint(1); nullable=true. */
 public Boolean getIsReview() { return (Boolean)values.get("isReview"); }
 public void setIsReview(Boolean value) { set("isReview",value); }
 /** AR2011N081: tinyint(1); nullable=true. */
 public Boolean getIsSchedule() { return (Boolean)values.get("isSchedule"); }
 public void setIsSchedule(Boolean value) { set("isSchedule",value); }
 /** AR2011N082: tinyint(1); nullable=true. */
 public Boolean getIsNadcap() { return (Boolean)values.get("isNadcap"); }
 public void setIsNadcap(Boolean value) { set("isNadcap",value); }
 /** AR2011N083: tinyint(1); nullable=true. */
 public Boolean getIsHandleWithCare() { return (Boolean)values.get("isHandleWithCare"); }
 public void setIsHandleWithCare(Boolean value) { set("isHandleWithCare",value); }
 /** AR2011N084: tinyint(1); nullable=true. */
 public Boolean getIsNoFod() { return (Boolean)values.get("isNoFod"); }
 public void setIsNoFod(Boolean value) { set("isNoFod",value); }
 /** AR2011N085: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getPaymentsToday() { return (java.math.BigDecimal)values.get("paymentsToday"); }
 public void setPaymentsToday(java.math.BigDecimal value) { set("paymentsToday",value); }
 /** AR2011N086: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getPaymentsPeriodToDate() { return (java.math.BigDecimal)values.get("paymentsPeriodToDate"); }
 public void setPaymentsPeriodToDate(java.math.BigDecimal value) { set("paymentsPeriodToDate",value); }
 /** AR2011N087: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getPaymentsQuarterToDate() { return (java.math.BigDecimal)values.get("paymentsQuarterToDate"); }
 public void setPaymentsQuarterToDate(java.math.BigDecimal value) { set("paymentsQuarterToDate",value); }
 /** AR2011N088: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getPaymentsYearToDate() { return (java.math.BigDecimal)values.get("paymentsYearToDate"); }
 public void setPaymentsYearToDate(java.math.BigDecimal value) { set("paymentsYearToDate",value); }
 /** AR2011N089: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getPaymentsLastYear() { return (java.math.BigDecimal)values.get("paymentsLastYear"); }
 public void setPaymentsLastYear(java.math.BigDecimal value) { set("paymentsLastYear",value); }
 /** AR2011N090: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getWasteTreatmentPercent() { return (java.math.BigDecimal)values.get("wasteTreatmentPercent"); }
 public void setWasteTreatmentPercent(java.math.BigDecimal value) { set("wasteTreatmentPercent",value); }
 /** AR2011N091: tinyint(1); nullable=true. */
 public Boolean getIsCreditApplicationSigned() { return (Boolean)values.get("isCreditApplicationSigned"); }
 public void setIsCreditApplicationSigned(Boolean value) { set("isCreditApplicationSigned",value); }
 /** AR2011N094: tinyint(1); nullable=true. */
 public Boolean getIsSendPartialCerts() { return (Boolean)values.get("isSendPartialCerts"); }
 public void setIsSendPartialCerts(Boolean value) { set("isSendPartialCerts",value); }
 /** AR2011N095: bigint; nullable=true. */
 public Long getCertificationCopies() { return (Long)values.get("certificationCopies"); }
 public void setCertificationCopies(Long value) { set("certificationCopies",value); }
 /** AR2011N096: tinyint(1); nullable=true. */
 public Boolean getIsOutsideVendorApprovalRequired() { return (Boolean)values.get("isOutsideVendorApprovalRequired"); }
 public void setIsOutsideVendorApprovalRequired(Boolean value) { set("isOutsideVendorApprovalRequired",value); }
 /** AR2011N097: tinyint(1); nullable=true. */
 public Boolean getIsWorkOrdersForPoPricedSeparately() { return (Boolean)values.get("isWorkOrdersForPoPricedSeparately"); }
 public void setIsWorkOrdersForPoPricedSeparately(Boolean value) { set("isWorkOrdersForPoPricedSeparately",value); }
 /** AR2011N098: tinyint(1); nullable=true. */
 public Boolean getIsSendPriceConfirmation() { return (Boolean)values.get("isSendPriceConfirmation"); }
 public void setIsSendPriceConfirmation(Boolean value) { set("isSendPriceConfirmation",value); }
 /** AR2011N099: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getCreditsToday() { return (java.math.BigDecimal)values.get("creditsToday"); }
 public void setCreditsToday(java.math.BigDecimal value) { set("creditsToday",value); }
 /** AR2011N100: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getCreditsPeriodToDate() { return (java.math.BigDecimal)values.get("creditsPeriodToDate"); }
 public void setCreditsPeriodToDate(java.math.BigDecimal value) { set("creditsPeriodToDate",value); }
 /** AR2011N101: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getCreditsQuarterToDate() { return (java.math.BigDecimal)values.get("creditsQuarterToDate"); }
 public void setCreditsQuarterToDate(java.math.BigDecimal value) { set("creditsQuarterToDate",value); }
 /** AR2011N102: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getCreditsYearToDate() { return (java.math.BigDecimal)values.get("creditsYearToDate"); }
 public void setCreditsYearToDate(java.math.BigDecimal value) { set("creditsYearToDate",value); }
 /** AR2011N103: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getCreditsLastYear() { return (java.math.BigDecimal)values.get("creditsLastYear"); }
 public void setCreditsLastYear(java.math.BigDecimal value) { set("creditsLastYear",value); }
 /** AR2011N104: tinyint(1); nullable=true. */
 public Boolean getIsCreateOrderForEachOpItem() { return (Boolean)values.get("isCreateOrderForEachOpItem"); }
 public void setIsCreateOrderForEachOpItem(Boolean value) { set("isCreateOrderForEachOpItem",value); }
 /** AR2011N105: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getCustomerInvoiceMinimum() { return (java.math.BigDecimal)values.get("customerInvoiceMinimum"); }
 public void setCustomerInvoiceMinimum(java.math.BigDecimal value) { set("customerInvoiceMinimum",value); }
 /** AR2011N106: tinyint(1); nullable=true. */
 public Boolean getIsIgnoreMinimumsByDefault() { return (Boolean)values.get("isIgnoreMinimumsByDefault"); }
 public void setIsIgnoreMinimumsByDefault(Boolean value) { set("isIgnoreMinimumsByDefault",value); }
 /** AR2011N107: tinyint(1); nullable=true. */
 public Boolean getIsItemizedQuote() { return (Boolean)values.get("isItemizedQuote"); }
 public void setIsItemizedQuote(Boolean value) { set("isItemizedQuote",value); }
 /** AR2011N108: tinyint(1); nullable=true. */
 public Boolean getIsOneInvoiceForAWorkOrder() { return (Boolean)values.get("isOneInvoiceForAWorkOrder"); }
 public void setIsOneInvoiceForAWorkOrder(Boolean value) { set("isOneInvoiceForAWorkOrder",value); }
 /** AR2011N109: tinyint(1); nullable=true. */
 public Boolean getIsOneInvoiceForAPurchaseOrder() { return (Boolean)values.get("isOneInvoiceForAPurchaseOrder"); }
 public void setIsOneInvoiceForAPurchaseOrder(Boolean value) { set("isOneInvoiceForAPurchaseOrder",value); }
 /** AR2011N110: bigint; nullable=true. */
 public Long getQuoteFollowUpDays() { return (Long)values.get("quoteFollowUpDays"); }
 public void setQuoteFollowUpDays(Long value) { set("quoteFollowUpDays",value); }
 /** AR2011N111: tinyint(1); nullable=true. */
 public Boolean getIsControlIdApplies() { return (Boolean)values.get("isControlIdApplies"); }
 public void setIsControlIdApplies(Boolean value) { set("isControlIdApplies",value); }
 /** AR2011N112: tinyint(1); nullable=true. */
 public Boolean getIsPrintBarcodeOnInvoice() { return (Boolean)values.get("isPrintBarcodeOnInvoice"); }
 public void setIsPrintBarcodeOnInvoice(Boolean value) { set("isPrintBarcodeOnInvoice",value); }
 /** AR2011N113: tinyint(1); nullable=true. */
 public Boolean getIsControlledUnclassifiedInformation() { return (Boolean)values.get("isControlledUnclassifiedInformation"); }
 public void setIsControlledUnclassifiedInformation(Boolean value) { set("isControlledUnclassifiedInformation",value); }
 /** AR2011N114: tinyint(1); nullable=true. */
 public Boolean getIsQuoteShowsNonSurchargeSubtotal() { return (Boolean)values.get("isQuoteShowsNonSurchargeSubtotal"); }
 public void setIsQuoteShowsNonSurchargeSubtotal(Boolean value) { set("isQuoteShowsNonSurchargeSubtotal",value); }
 /** AR2011N115: tinyint(1); nullable=true. */
 public Boolean getIsLotControl() { return (Boolean)values.get("isLotControl"); }
 public void setIsLotControl(Boolean value) { set("isLotControl",value); }
 /** AR2011N116: tinyint(1); nullable=true. */
 public Boolean getIsSkipQualityReview() { return (Boolean)values.get("isSkipQualityReview"); }
 public void setIsSkipQualityReview(Boolean value) { set("isSkipQualityReview",value); }
 /** AR2011N117: tinyint(1); nullable=true. */
 public Boolean getIsSkipContractReview() { return (Boolean)values.get("isSkipContractReview"); }
 public void setIsSkipContractReview(Boolean value) { set("isSkipContractReview",value); }
 /** AR2011N118: tinyint(1); nullable=true. */
 public Boolean getIsGroupedInvoice() { return (Boolean)values.get("isGroupedInvoice"); }
 public void setIsGroupedInvoice(Boolean value) { set("isGroupedInvoice",value); }
 /** AR2011N119: tinyint(1); nullable=true. */
 public Boolean getIsDoNotEtch() { return (Boolean)values.get("isDoNotEtch"); }
 public void setIsDoNotEtch(Boolean value) { set("isDoNotEtch",value); }
 /** AR2011N120: tinyint(1); nullable=true. */
 public Boolean getIsBatchInvoice() { return (Boolean)values.get("isBatchInvoice"); }
 public void setIsBatchInvoice(Boolean value) { set("isBatchInvoice",value); }
 /** AR2011N121: tinyint(1); nullable=true. */
 public Boolean getIsCertificationSignOff() { return (Boolean)values.get("isCertificationSignOff"); }
 public void setIsCertificationSignOff(Boolean value) { set("isCertificationSignOff",value); }
 /** AR2011N122: tinyint(1); nullable=true. */
 public Boolean getIsRequireThickness() { return (Boolean)values.get("isRequireThickness"); }
 public void setIsRequireThickness(Boolean value) { set("isRequireThickness",value); }
 /** AR2011N123: bigint; nullable=true. */
 public Long getIgnorePartsQuotedForDays() { return (Long)values.get("ignorePartsQuotedForDays"); }
 public void setIgnorePartsQuotedForDays(Long value) { set("ignorePartsQuotedForDays",value); }
 /** AR2011N124: tinyint(1); nullable=true. */
 public Boolean getIsHideWasteTreatment() { return (Boolean)values.get("isHideWasteTreatment"); }
 public void setIsHideWasteTreatment(Boolean value) { set("isHideWasteTreatment",value); }
 /** AR2011N125: tinyint(1); nullable=true. */
 public Boolean getIsDisplayMrb() { return (Boolean)values.get("isDisplayMrb"); }
 public void setIsDisplayMrb(Boolean value) { set("isDisplayMrb",value); }
 /** AR2011N126: tinyint(1); nullable=true. */
 public Boolean getIsSurchargeSet() { return (Boolean)values.get("isSurchargeSet"); }
 public void setIsSurchargeSet(Boolean value) { set("isSurchargeSet",value); }
 /** AR2011N127: tinyint(1); nullable=true. */
 public Boolean getIsNoPriceOk() { return (Boolean)values.get("isNoPriceOk"); }
 public void setIsNoPriceOk(Boolean value) { set("isNoPriceOk",value); }
 /** AR2011N128: tinyint(1); nullable=true. */
 public Boolean getIsAllowWoItemList() { return (Boolean)values.get("isAllowWoItemList"); }
 public void setIsAllowWoItemList(Boolean value) { set("isAllowWoItemList",value); }
 /** AR2011N129: tinyint(1); nullable=true. */
 public Boolean getIsQualityHold() { return (Boolean)values.get("isQualityHold"); }
 public void setIsQualityHold(Boolean value) { set("isQualityHold",value); }
 /** AR2011N130: tinyint(1); nullable=true. */
 public Boolean getIsCreditHold() { return (Boolean)values.get("isCreditHold"); }
 public void setIsCreditHold(Boolean value) { set("isCreditHold",value); }
 /** AR2011N131: tinyint(1); nullable=true. */
 public Boolean getIsOrderEntryHold() { return (Boolean)values.get("isOrderEntryHold"); }
 public void setIsOrderEntryHold(Boolean value) { set("isOrderEntryHold",value); }
 /** AR2011N132: tinyint(1); nullable=true. */
 public Boolean getIsShippingHold() { return (Boolean)values.get("isShippingHold"); }
 public void setIsShippingHold(Boolean value) { set("isShippingHold",value); }
 /** AR2011N133: tinyint(1); nullable=true. */
 public Boolean getIsAutoCreditHold() { return (Boolean)values.get("isAutoCreditHold"); }
 public void setIsAutoCreditHold(Boolean value) { set("isAutoCreditHold",value); }
 /** AR2011N134: tinyint(1); nullable=true. */
 public Boolean getIsSendTerms() { return (Boolean)values.get("isSendTerms"); }
 public void setIsSendTerms(Boolean value) { set("isSendTerms",value); }
 /** AR2011N135: tinyint(1); nullable=true. */
 public Boolean getIsPoRequired() { return (Boolean)values.get("isPoRequired"); }
 public void setIsPoRequired(Boolean value) { set("isPoRequired",value); }
 /** AR2011N136: tinyint(1); nullable=true. */
 public Boolean getIsInvoice() { return (Boolean)values.get("isInvoice"); }
 public void setIsInvoice(Boolean value) { set("isInvoice",value); }
 /** AR2011N137: tinyint(1); nullable=true. */
 public Boolean getIsStatements() { return (Boolean)values.get("isStatements"); }
 public void setIsStatements(Boolean value) { set("isStatements",value); }
 /** AR2011N138: tinyint(1); nullable=true. */
 public Boolean getIsIncreasePrices() { return (Boolean)values.get("isIncreasePrices"); }
 public void setIsIncreasePrices(Boolean value) { set("isIncreasePrices",value); }
 /** AR2011N139: tinyint(1); nullable=true. */
 public Boolean getIsChargeForCerts() { return (Boolean)values.get("isChargeForCerts"); }
 public void setIsChargeForCerts(Boolean value) { set("isChargeForCerts",value); }
 /** AR2011N140: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getMinimumBilling() { return (java.math.BigDecimal)values.get("minimumBilling"); }
 public void setMinimumBilling(java.math.BigDecimal value) { set("minimumBilling",value); }
 /** AR2011N141: tinyint(1); nullable=true. */
 public Boolean getIsSalesCommission() { return (Boolean)values.get("isSalesCommission"); }
 public void setIsSalesCommission(Boolean value) { set("isSalesCommission",value); }
 /** AR2011N142: tinyint(1); nullable=true. */
 public Boolean getIsSalesTerritorySplit() { return (Boolean)values.get("isSalesTerritorySplit"); }
 public void setIsSalesTerritorySplit(Boolean value) { set("isSalesTerritorySplit",value); }
 /** AR2011N143: tinyint(1); nullable=true. */
 public Boolean getIsCountAtReceiving() { return (Boolean)values.get("isCountAtReceiving"); }
 public void setIsCountAtReceiving(Boolean value) { set("isCountAtReceiving",value); }
 /** AR2011N144: tinyint(1); nullable=true. */
 public Boolean getIsCountAtShipping() { return (Boolean)values.get("isCountAtShipping"); }
 public void setIsCountAtShipping(Boolean value) { set("isCountAtShipping",value); }
 /** AR2011N145: bigint; nullable=true. */
 public Long getHtSampleSize() { return (Long)values.get("htSampleSize"); }
 public void setHtSampleSize(Long value) { set("htSampleSize",value); }
 /** AR2011N146: bigint; nullable=true. */
 public Long getZincSampleSize() { return (Long)values.get("zincSampleSize"); }
 public void setZincSampleSize(Long value) { set("zincSampleSize",value); }
 /** AR2011N147: tinyint(1); nullable=true. */
 public Boolean getIsSendSamples() { return (Boolean)values.get("isSendSamples"); }
 public void setIsSendSamples(Boolean value) { set("isSendSamples",value); }
 /** AR2011N148: tinyint(1); nullable=true. */
 public Boolean getIsSendMounts() { return (Boolean)values.get("isSendMounts"); }
 public void setIsSendMounts(Boolean value) { set("isSendMounts",value); }
 /** AR2011N149: tinyint(1); nullable=true. */
 public Boolean getIsDefaultDefectsAtOe() { return (Boolean)values.get("isDefaultDefectsAtOe"); }
 public void setIsDefaultDefectsAtOe(Boolean value) { set("isDefaultDefectsAtOe",value); }
 /** AR2011N150: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getSurchargeEffectiveDate() { return (java.math.BigDecimal)values.get("surchargeEffectiveDate"); }
 public void setSurchargeEffectiveDate(java.math.BigDecimal value) { set("surchargeEffectiveDate",value); }
 /** AR2011N151: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getCreditHoldDate() { return (java.math.BigDecimal)values.get("creditHoldDate"); }
 public void setCreditHoldDate(java.math.BigDecimal value) { set("creditHoldDate",value); }
 /** AR2011N152: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getPriceIncreaseEffectiveDate() { return (java.math.BigDecimal)values.get("priceIncreaseEffectiveDate"); }
 public void setPriceIncreaseEffectiveDate(java.math.BigDecimal value) { set("priceIncreaseEffectiveDate",value); }
 /** AR2011N153: tinyint(1); nullable=true. */
 public Boolean getIsExecutePriceIncrease() { return (Boolean)values.get("isExecutePriceIncrease"); }
 public void setIsExecutePriceIncrease(Boolean value) { set("isExecutePriceIncrease",value); }
 /** AR2011N154: tinyint(1); nullable=true. */
 public Boolean getIsChangeTechniquePrices() { return (Boolean)values.get("isChangeTechniquePrices"); }
 public void setIsChangeTechniquePrices(Boolean value) { set("isChangeTechniquePrices",value); }
 /** AR2011N155: tinyint(1); nullable=true. */
 public Boolean getIsReturnScrapToCustomer() { return (Boolean)values.get("isReturnScrapToCustomer"); }
 public void setIsReturnScrapToCustomer(Boolean value) { set("isReturnScrapToCustomer",value); }
 /** AR2011N156: tinyint(1); nullable=true. */
 public Boolean getIsReturnScrapToManufacturer() { return (Boolean)values.get("isReturnScrapToManufacturer"); }
 public void setIsReturnScrapToManufacturer(Boolean value) { set("isReturnScrapToManufacturer",value); }
 /** AR2011N157: tinyint(1); nullable=true. */
 public Boolean getIsDisposeOfScrap() { return (Boolean)values.get("isDisposeOfScrap"); }
 public void setIsDisposeOfScrap(Boolean value) { set("isDisposeOfScrap",value); }
 /** AR2011N158: tinyint(1); nullable=true. */
 public Boolean getIsIncreaseForProductCode() { return (Boolean)values.get("isIncreaseForProductCode"); }
 public void setIsIncreaseForProductCode(Boolean value) { set("isIncreaseForProductCode",value); }
 /** AR2011N159: tinyint(1); nullable=true. */
 public Boolean getIsRollBackThePrices() { return (Boolean)values.get("isRollBackThePrices"); }
 public void setIsRollBackThePrices(Boolean value) { set("isRollBackThePrices",value); }
 /** AR2011N160: bigint; nullable=true. */
 public Long getStatementDays() { return (Long)values.get("statementDays"); }
 public void setStatementDays(Long value) { set("statementDays",value); }
 /** AR2011N161: bigint; nullable=true. */
 public Long getHoldDays() { return (Long)values.get("holdDays"); }
 public void setHoldDays(Long value) { set("holdDays",value); }
 /** AR2011N162: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getUnitPriceChangeValue() { return (java.math.BigDecimal)values.get("unitPriceChangeValue"); }
 public void setUnitPriceChangeValue(java.math.BigDecimal value) { set("unitPriceChangeValue",value); }
 /** AR2011N163: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getMinimumPriceChangeValue() { return (java.math.BigDecimal)values.get("minimumPriceChangeValue"); }
 public void setMinimumPriceChangeValue(java.math.BigDecimal value) { set("minimumPriceChangeValue",value); }
 /** AR2011N164: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getPoMinimumPriceChangeValue() { return (java.math.BigDecimal)values.get("poMinimumPriceChangeValue"); }
 public void setPoMinimumPriceChangeValue(java.math.BigDecimal value) { set("poMinimumPriceChangeValue",value); }
 /** AR2011N165: tinyint(1); nullable=true. */
 public Boolean getIsPackCharge() { return (Boolean)values.get("isPackCharge"); }
 public void setIsPackCharge(Boolean value) { set("isPackCharge",value); }
 /** AR2011N166: tinyint(1); nullable=true. */
 public Boolean getIsUnpackCharge() { return (Boolean)values.get("isUnpackCharge"); }
 public void setIsUnpackCharge(Boolean value) { set("isUnpackCharge",value); }
 /** AR2011N167: tinyint(1); nullable=true. */
 public Boolean getIsAutoSendAsnEmail() { return (Boolean)values.get("isAutoSendAsnEmail"); }
 public void setIsAutoSendAsnEmail(Boolean value) { set("isAutoSendAsnEmail",value); }
 /** AR2011N168: tinyint(1); nullable=true. */
 public Boolean getIsIncludeAsnAttachment() { return (Boolean)values.get("isIncludeAsnAttachment"); }
 public void setIsIncludeAsnAttachment(Boolean value) { set("isIncludeAsnAttachment",value); }
 /** AR2011N170: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBoxesPerPallet() { return (java.math.BigDecimal)values.get("boxesPerPallet"); }
 public void setBoxesPerPallet(java.math.BigDecimal value) { set("boxesPerPallet",value); }
 /** AR2011N171: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getQuantityPerBox() { return (java.math.BigDecimal)values.get("quantityPerBox"); }
 public void setQuantityPerBox(java.math.BigDecimal value) { set("quantityPerBox",value); }
 /** AR2011N172: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getLbsPerPallet() { return (java.math.BigDecimal)values.get("lbsPerPallet"); }
 public void setLbsPerPallet(java.math.BigDecimal value) { set("lbsPerPallet",value); }
 /** AR2011N173: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getPriceVarianceAllowance() { return (java.math.BigDecimal)values.get("priceVarianceAllowance"); }
 public void setPriceVarianceAllowance(java.math.BigDecimal value) { set("priceVarianceAllowance",value); }
 /** AR2011N174: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getUnpostedAppliedCredits() { return (java.math.BigDecimal)values.get("unpostedAppliedCredits"); }
 public void setUnpostedAppliedCredits(java.math.BigDecimal value) { set("unpostedAppliedCredits",value); }
 /** AR2011N175: tinyint(1); nullable=true. */
 public Boolean getIsFuelSurcharge() { return (Boolean)values.get("isFuelSurcharge"); }
 public void setIsFuelSurcharge(Boolean value) { set("isFuelSurcharge",value); }
 /** AR2011N176: tinyint(1); nullable=true. */
 public Boolean getIsEnergyCharge() { return (Boolean)values.get("isEnergyCharge"); }
 public void setIsEnergyCharge(Boolean value) { set("isEnergyCharge",value); }
 /** AR2011N177: tinyint(1); nullable=true. */
 public Boolean getIsWasteTreatment() { return (Boolean)values.get("isWasteTreatment"); }
 public void setIsWasteTreatment(Boolean value) { set("isWasteTreatment",value); }
 /** AR2011N178: tinyint(1); nullable=true. */
 public Boolean getIsMetalSurcharge() { return (Boolean)values.get("isMetalSurcharge"); }
 public void setIsMetalSurcharge(Boolean value) { set("isMetalSurcharge",value); }
 /** AR2011N179: tinyint(1); nullable=true. */
 public Boolean getIsBoxCharge() { return (Boolean)values.get("isBoxCharge"); }
 public void setIsBoxCharge(Boolean value) { set("isBoxCharge",value); }
 /** AR2011N180: tinyint(1); nullable=true. */
 public Boolean getIsPackageCharge() { return (Boolean)values.get("isPackageCharge"); }
 public void setIsPackageCharge(Boolean value) { set("isPackageCharge",value); }
 /** AR2011N181: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getMinimumLot1() { return (java.math.BigDecimal)values.get("minimumLot1"); }
 public void setMinimumLot1(java.math.BigDecimal value) { set("minimumLot1",value); }
 /** AR2011N182: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getMinimumLot2() { return (java.math.BigDecimal)values.get("minimumLot2"); }
 public void setMinimumLot2(java.math.BigDecimal value) { set("minimumLot2",value); }
 /** AR2011N183: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getMinimumLot3() { return (java.math.BigDecimal)values.get("minimumLot3"); }
 public void setMinimumLot3(java.math.BigDecimal value) { set("minimumLot3",value); }
 /** AR2011N184: tinyint(1); nullable=true. */
 public Boolean getIsChangeUnitPricePercent() { return (Boolean)values.get("isChangeUnitPricePercent"); }
 public void setIsChangeUnitPricePercent(Boolean value) { set("isChangeUnitPricePercent",value); }
 /** AR2011N185: tinyint(1); nullable=true. */
 public Boolean getIsChangeUnitPriceAdjust() { return (Boolean)values.get("isChangeUnitPriceAdjust"); }
 public void setIsChangeUnitPriceAdjust(Boolean value) { set("isChangeUnitPriceAdjust",value); }
 /** AR2011N186: tinyint(1); nullable=true. */
 public Boolean getIsChangeMinimumPercent() { return (Boolean)values.get("isChangeMinimumPercent"); }
 public void setIsChangeMinimumPercent(Boolean value) { set("isChangeMinimumPercent",value); }
 /** AR2011N187: tinyint(1); nullable=true. */
 public Boolean getIsChangeMinimumAdjust() { return (Boolean)values.get("isChangeMinimumAdjust"); }
 public void setIsChangeMinimumAdjust(Boolean value) { set("isChangeMinimumAdjust",value); }
 /** AR2011N188: tinyint(1); nullable=true. */
 public Boolean getIsChangePoMinimumPercent() { return (Boolean)values.get("isChangePoMinimumPercent"); }
 public void setIsChangePoMinimumPercent(Boolean value) { set("isChangePoMinimumPercent",value); }
 /** AR2011N189: tinyint(1); nullable=true. */
 public Boolean getIsChangePoMinimumAdjust() { return (Boolean)values.get("isChangePoMinimumAdjust"); }
 public void setIsChangePoMinimumAdjust(Boolean value) { set("isChangePoMinimumAdjust",value); }
 /** AR2011N190: tinyint(1); nullable=true. */
 public Boolean getIsOneInvoicePerEmail() { return (Boolean)values.get("isOneInvoicePerEmail"); }
 public void setIsOneInvoicePerEmail(Boolean value) { set("isOneInvoicePerEmail",value); }
 /** AR2011N191: tinyint(1); nullable=true. */
 public Boolean getIsBillPartialShipments() { return (Boolean)values.get("isBillPartialShipments"); }
 public void setIsBillPartialShipments(Boolean value) { set("isBillPartialShipments",value); }
 /** AR2011N192: tinyint(1); nullable=true. */
 public Boolean getIsBillMultipleCerts() { return (Boolean)values.get("isBillMultipleCerts"); }
 public void setIsBillMultipleCerts(Boolean value) { set("isBillMultipleCerts",value); }
 /** AR2011N193: tinyint(1); nullable=true. */
 public Boolean getIsShowExpediteOnInvoice() { return (Boolean)values.get("isShowExpediteOnInvoice"); }
 public void setIsShowExpediteOnInvoice(Boolean value) { set("isShowExpediteOnInvoice",value); }
 /** AR2011N194: tinyint(1); nullable=true. */
 public Boolean getIsIgnoreDuplicatePos() { return (Boolean)values.get("isIgnoreDuplicatePos"); }
 public void setIsIgnoreDuplicatePos(Boolean value) { set("isIgnoreDuplicatePos",value); }
 /** AR2011N195: tinyint(1); nullable=true. */
 public Boolean getIsEmailCertifications() { return (Boolean)values.get("isEmailCertifications"); }
 public void setIsEmailCertifications(Boolean value) { set("isEmailCertifications",value); }
 /** AR2011N196: tinyint(1); nullable=true. */
 public Boolean getIsChangeUnitPriceSet() { return (Boolean)values.get("isChangeUnitPriceSet"); }
 public void setIsChangeUnitPriceSet(Boolean value) { set("isChangeUnitPriceSet",value); }
 /** AR2011N197: tinyint(1); nullable=true. */
 public Boolean getIsChangeMinimumSet() { return (Boolean)values.get("isChangeMinimumSet"); }
 public void setIsChangeMinimumSet(Boolean value) { set("isChangeMinimumSet",value); }
 /** AR2011N198: tinyint(1); nullable=true. */
 public Boolean getIsChangePoMinimumSet() { return (Boolean)values.get("isChangePoMinimumSet"); }
 public void setIsChangePoMinimumSet(Boolean value) { set("isChangePoMinimumSet",value); }
 /** AR2011N215: tinyint(1); nullable=true. */
 public Boolean getIsBluePrintsRequired() { return (Boolean)values.get("isBluePrintsRequired"); }
 public void setIsBluePrintsRequired(Boolean value) { set("isBluePrintsRequired",value); }
 /** AR2011N216: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getQtyDiscrepancyAllowance() { return (java.math.BigDecimal)values.get("qtyDiscrepancyAllowance"); }
 public void setQtyDiscrepancyAllowance(java.math.BigDecimal value) { set("qtyDiscrepancyAllowance",value); }
 /** AR2011N217: tinyint(1); nullable=true. */
 public Boolean getIsInvoiceSubtotals() { return (Boolean)values.get("isInvoiceSubtotals"); }
 public void setIsInvoiceSubtotals(Boolean value) { set("isInvoiceSubtotals",value); }
 /** AR2011N218: tinyint(1); nullable=true. */
 public Boolean getIsEmailInvoices() { return (Boolean)values.get("isEmailInvoices"); }
 public void setIsEmailInvoices(Boolean value) { set("isEmailInvoices",value); }
 /** AR2011N219: tinyint(1); nullable=true. */
 public Boolean getIsRollSurchargesForward() { return (Boolean)values.get("isRollSurchargesForward"); }
 public void setIsRollSurchargesForward(Boolean value) { set("isRollSurchargesForward",value); }
 /** AR2011N220: tinyint(1); nullable=true. */
 public Boolean getIsPrintInvoices() { return (Boolean)values.get("isPrintInvoices"); }
 public void setIsPrintInvoices(Boolean value) { set("isPrintInvoices",value); }
 /** AR2011N222: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getInvoicePercentAllow() { return (java.math.BigDecimal)values.get("invoicePercentAllow"); }
 public void setInvoicePercentAllow(java.math.BigDecimal value) { set("invoicePercentAllow",value); }
 /** AR2011N223: tinyint(1); nullable=true. */
 public Boolean getIsOePriceCheck() { return (Boolean)values.get("isOePriceCheck"); }
 public void setIsOePriceCheck(Boolean value) { set("isOePriceCheck",value); }
 /** AR2011N225: bigint; nullable=true. */
 public Long getTotalPartPlans() { return (Long)values.get("totalPartPlans"); }
 public void setTotalPartPlans(Long value) { set("totalPartPlans",value); }
 /** AR2011N226: bigint; nullable=true. */
 public Long getActivePartPlans() { return (Long)values.get("activePartPlans"); }
 public void setActivePartPlans(Long value) { set("activePartPlans",value); }
 /** AR2011N227: bigint; nullable=true. */
 public Long getPlansNeverRun() { return (Long)values.get("plansNeverRun"); }
 public void setPlansNeverRun(Long value) { set("plansNeverRun",value); }
 /** AR2011N228: bigint; nullable=true. */
 public Long getOldPartPlans() { return (Long)values.get("oldPartPlans"); }
 public void setOldPartPlans(Long value) { set("oldPartPlans",value); }
 /** AR2011N230: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getFuelCharge() { return (java.math.BigDecimal)values.get("fuelCharge"); }
 public void setFuelCharge(java.math.BigDecimal value) { set("fuelCharge",value); }
 /** AR2011N231: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getBoxCharge() { return (java.math.BigDecimal)values.get("boxCharge"); }
 public void setBoxCharge(java.math.BigDecimal value) { set("boxCharge",value); }
 /** AR2011N232: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getCertCharge() { return (java.math.BigDecimal)values.get("certCharge"); }
 public void setCertCharge(java.math.BigDecimal value) { set("certCharge",value); }
 /** AR2011N233: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getDeliveryChargeAmount() { return (java.math.BigDecimal)values.get("deliveryChargeAmount"); }
 public void setDeliveryChargeAmount(java.math.BigDecimal value) { set("deliveryChargeAmount",value); }
 /** AR2011N234: tinyint(1); nullable=true. */
 public Boolean getIsDeliveryCharge() { return (Boolean)values.get("isDeliveryCharge"); }
 public void setIsDeliveryCharge(Boolean value) { set("isDeliveryCharge",value); }
 /** AR2011N237: bigint; nullable=true. */
 public Long getOpenInvoiceDays() { return (Long)values.get("openInvoiceDays"); }
 public void setOpenInvoiceDays(Long value) { set("openInvoiceDays",value); }
 /** AR2011N238: bigint; nullable=true. */
 public Long getOpenInvoices() { return (Long)values.get("openInvoices"); }
 public void setOpenInvoices(Long value) { set("openInvoices",value); }
 /** AR2011N239: bigint; nullable=true. */
 public Long getOpenInvoicesAverageAge() { return (Long)values.get("openInvoicesAverageAge"); }
 public void setOpenInvoicesAverageAge(Long value) { set("openInvoicesAverageAge",value); }
 /** AR2011N240: bigint; nullable=true. */
 public Long getAveragePayDays() { return (Long)values.get("averagePayDays"); }
 public void setAveragePayDays(Long value) { set("averagePayDays",value); }
 /** AR2011N241: bigint; nullable=true. */
 public Long getInvoicesYtdPlusLastyear() { return (Long)values.get("invoicesYtdPlusLastyear"); }
 public void setInvoicesYtdPlusLastyear(Long value) { set("invoicesYtdPlusLastyear",value); }
 /** AR2011N242: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getAverageInvoiceAmount() { return (java.math.BigDecimal)values.get("averageInvoiceAmount"); }
 public void setAverageInvoiceAmount(java.math.BigDecimal value) { set("averageInvoiceAmount",value); }
 /** AR2011N243: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getHighestInvoiceAmount() { return (java.math.BigDecimal)values.get("highestInvoiceAmount"); }
 public void setHighestInvoiceAmount(java.math.BigDecimal value) { set("highestInvoiceAmount",value); }
 /** AR2011N244: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getHighestOpenBalance() { return (java.math.BigDecimal)values.get("highestOpenBalance"); }
 public void setHighestOpenBalance(java.math.BigDecimal value) { set("highestOpenBalance",value); }
 /** AR2011N245: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getHighestOpenInvoice() { return (java.math.BigDecimal)values.get("highestOpenInvoice"); }
 public void setHighestOpenInvoice(java.math.BigDecimal value) { set("highestOpenInvoice",value); }
 /** AR2011N247: tinyint(1); nullable=true. */
 public Boolean getIsHidden() { return (Boolean)values.get("isHidden"); }
 public void setIsHidden(Boolean value) { set("isHidden",value); }
 /** AR2011N248: tinyint(1); nullable=true. */
 public Boolean getIsSelectTick() { return (Boolean)values.get("isSelectTick"); }
 public void setIsSelectTick(Boolean value) { set("isSelectTick",value); }
 /** AR2011N249: tinyint(1); nullable=true. */
 public Boolean getIsSelectFlag() { return (Boolean)values.get("isSelectFlag"); }
 public void setIsSelectFlag(Boolean value) { set("isSelectFlag",value); }
 /** AR2011N250: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getRevisedTime() { return (java.math.BigDecimal)values.get("revisedTime"); }
 public void setRevisedTime(java.math.BigDecimal value) { set("revisedTime",value); }
 /** AR2011N251: decimal(65,30); nullable=true. */
 public java.math.BigDecimal getRevisedDate() { return (java.math.BigDecimal)values.get("revisedDate"); }
 public void setRevisedDate(java.math.BigDecimal value) { set("revisedDate",value); }
 /** AR2011N093: datetime(6); nullable=true. */
 public java.sql.Timestamp getPriceChangedDate() { return (java.sql.Timestamp)values.get("priceChangedDate"); }
 public void setPriceChangedDate(java.sql.Timestamp value) { set("priceChangedDate",value); }
 public Object get(String column){return values.get(column);}
 public java.util.Map<String,Object> snapshot(){return java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(values));}
 public void set(String column,Object value){
  switch(column){
   case "attention": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for attention"); break;
   case "contact": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for contact"); break;
   case "lastWorkOrder": if(value!=null && !(value instanceof java.math.BigInteger))throw new IllegalArgumentException("Wrong Java type for lastWorkOrder"); break;
   case "customerId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for customerId");if(loaded && !java.util.Objects.equals(values.get(column),value))throw new IllegalStateException("Loaded keys are immutable");if(value!=null && ((String)value).length()>8)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "customerBilltoId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for customerBilltoId");if(loaded && !java.util.Objects.equals(values.get(column),value))throw new IllegalStateException("Loaded keys are immutable");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "customerBilltoKey": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for customerBilltoKey");if(value!=null && ((String)value).length()>14)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "customerBilltoDesc": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for customerBilltoDesc");if(value!=null && ((String)value).length()>90)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "nickname": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for nickname");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "addressLine1": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for addressLine1");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "addressLine2": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for addressLine2");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "addressLine3": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for addressLine3");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "alphaKey": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for alphaKey");if(value!=null && ((String)value).length()>12)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "city": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for city");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "countryId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for countryId");if(value!=null && ((String)value).length()>3)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "countryStateId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for countryStateId");if(value!=null && ((String)value).length()>3)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "cityStateAndZip": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for cityStateAndZip");if(value!=null && ((String)value).length()>40)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "postalCode": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for postalCode");if(value!=null && ((String)value).length()>12)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "imageId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for imageId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "timeZone": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for timeZone");if(value!=null && ((String)value).length()>3)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "companyPhone1": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for companyPhone1");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "companyPhone2": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for companyPhone2");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "companyFax": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for companyFax");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "companyPhone3": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for companyPhone3");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "currencyId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for currencyId");if(value!=null && ((String)value).length()>3)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "webAddress": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for webAddress");if(value!=null && ((String)value).length()>80)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "attentionName": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for attentionName");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "contactName": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for contactName");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "attentionEmail": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for attentionEmail");if(value!=null && ((String)value).length()>50)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "contactEmail": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for contactEmail");if(value!=null && ((String)value).length()>50)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "contactPhone": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for contactPhone");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "certificationEmail": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for certificationEmail");if(value!=null && ((String)value).length()>50)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "invoiceEmail": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for invoiceEmail");if(value!=null && ((String)value).length()>50)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "statementEmail": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for statementEmail");if(value!=null && ((String)value).length()>50)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "commentBox": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for commentBox");if(value!=null && ((String)value).length()>60)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "packagingTypeId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for packagingTypeId");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "unitOfPrice": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for unitOfPrice");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "productionSortOrder": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for productionSortOrder");if(value!=null && ((String)value).length()>3)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "paymentsAppliedBy": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for paymentsAppliedBy");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "manager": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for manager");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "ouraccount": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for ouraccount");if(value!=null && ((String)value).length()>25)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "priority": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for priority");if(value!=null && ((String)value).length()>3)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "lastInvoice": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for lastInvoice");if(value!=null && ((String)value).length()>8)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "lastPaymentCheck": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for lastPaymentCheck");if(value!=null && ((String)value).length()>8)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "upsAccount": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for upsAccount");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "fedExAccount": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for fedExAccount");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "customerShipToId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for customerShipToId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "defaultLocation": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for defaultLocation");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "arTermsId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for arTermsId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "creditLimitId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for creditLimitId");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "financeChargeId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for financeChargeId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "packageTypeId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for packageTypeId");if(value!=null && ((String)value).length()>12)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "salesGroup": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for salesGroup");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "shipZoneId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for shipZoneId");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "shipMethodId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for shipMethodId");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "qbCompanyName": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for qbCompanyName");if(value!=null && ((String)value).length()>40)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "quickbooksCustomerName": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for quickbooksCustomerName");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "customerGroupId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for customerGroupId");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "customerLevelId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for customerLevelId");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "customerClassId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for customerClassId");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "quickbooksCustomerClass": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for quickbooksCustomerClass");if(value!=null && ((String)value).length()>12)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "blanketPo": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for blanketPo");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "federalTaxId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for federalTaxId");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "priceListId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for priceListId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "salesTerritoryId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for salesTerritoryId");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "salesTax": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for salesTax");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "taxExemptId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for taxExemptId");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "certificationChargeCode": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for certificationChargeCode");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "packChargeCode": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for packChargeCode");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "unpackChargeCode": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for unpackChargeCode");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "wastetreatmentChargeCode": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for wastetreatmentChargeCode");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "energychargecode": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for energychargecode");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "chargeCode1": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for chargeCode1");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "chargeCode2": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for chargeCode2");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "productCodeId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for productCodeId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "nadcapcertCode": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for nadcapcertCode");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "taxResalesNumber": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for taxResalesNumber");if(value!=null && ((String)value).length()>16)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "salutationId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for salutationId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "firstName": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for firstName");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "middleInitial": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for middleInitial");if(value!=null && ((String)value).length()>1)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "lastName": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for lastName");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "billtoBillingNotes": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for billtoBillingNotes");if(value!=null && ((String)value).length()>60)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "priceChangedBy": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for priceChangedBy");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "qbSalutation": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for qbSalutation");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "qbFirstName": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for qbFirstName");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "qbMiddleName": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for qbMiddleName");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "qbLastName": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for qbLastName");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "qbCellPhone": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for qbCellPhone");if(value!=null && ((String)value).length()>20)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "qbEmail": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for qbEmail");if(value!=null && ((String)value).length()>50)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "qbClass": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for qbClass");if(value!=null && ((String)value).length()>12)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "qbCustomerTitle": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for qbCustomerTitle");if(value!=null && ((String)value).length()>30)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "creditStatus": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for creditStatus");if(value!=null && ((String)value).length()>10)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "siteId": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for siteId");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "legacy_A100": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for legacy_A100");if(value!=null && ((String)value).length()>1)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "revisedBy": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for revisedBy");if(value!=null && ((String)value).length()>6)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "customerSince": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for customerSince"); break;
   case "firstOrderDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for firstOrderDate"); break;
   case "firstPaymentDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for firstPaymentDate"); break;
   case "firstContactDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for firstContactDate"); break;
   case "firstStatementDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for firstStatementDate"); break;
   case "historyStartDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for historyStartDate"); break;
   case "lastOrderDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for lastOrderDate"); break;
   case "lastPaymentDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for lastPaymentDate"); break;
   case "lastContactDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for lastContactDate"); break;
   case "lastStatementDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for lastStatementDate"); break;
   case "firstInvoiceDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for firstInvoiceDate"); break;
   case "lastInvoiceDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for lastInvoiceDate"); break;
   case "arTicklerDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for arTicklerDate"); break;
   case "agingDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for agingDate"); break;
   case "paymentPromiseDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for paymentPromiseDate"); break;
   case "isTaxable": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isTaxable"); break;
   case "isFinanceCharge": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isFinanceCharge"); break;
   case "isBillable": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isBillable"); break;
   case "paymentPromiseAmount": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for paymentPromiseAmount"); break;
   case "financeChargeDaysLimit": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for financeChargeDaysLimit"); break;
   case "currentDue": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for currentDue"); break;
   case "balance3160Days": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for balance3160Days"); break;
   case "balance6190Days": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for balance6190Days"); break;
   case "balance91120Days": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for balance91120Days"); break;
   case "balance121150Days": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for balance121150Days"); break;
   case "balance151180Days": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for balance151180Days"); break;
   case "balance181210Days": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for balance181210Days"); break;
   case "balance211240Days": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for balance211240Days"); break;
   case "balance241Days": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for balance241Days"); break;
   case "newFinanceCharge": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for newFinanceCharge"); break;
   case "unpaidFinanceCharges": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for unpaidFinanceCharges"); break;
   case "onAccount": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for onAccount"); break;
   case "ytdFinanceCharge": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for ytdFinanceCharge"); break;
   case "lyFinanceCharge": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for lyFinanceCharge"); break;
   case "balanceDue": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for balanceDue"); break;
   case "creditLimit": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for creditLimit"); break;
   case "highCreditBalance": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for highCreditBalance"); break;
   case "oldInvoiceDaysAllow": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for oldInvoiceDaysAllow"); break;
   case "backlogDollars": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for backlogDollars"); break;
   case "daysSinceLastWo": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for daysSinceLastWo"); break;
   case "isDisplayBilltoNotes": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isDisplayBilltoNotes"); break;
   case "isDoubleCover": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isDoubleCover"); break;
   case "isReworkOk": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isReworkOk"); break;
   case "isCertify": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isCertify"); break;
   case "amountOfLastOrder": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for amountOfLastOrder"); break;
   case "amountOfLastInvoice": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for amountOfLastInvoice"); break;
   case "amountOfLastPayment": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for amountOfLastPayment"); break;
   case "amountOfLastStatement": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for amountOfLastStatement"); break;
   case "amountOfLastContact": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for amountOfLastContact"); break;
   case "turnaroundDays": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for turnaroundDays"); break;
   case "over90Days": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for over90Days"); break;
   case "percentOver90": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for percentOver90"); break;
   case "over120Days": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for over120Days"); break;
   case "over120Percent": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for over120Percent"); break;
   case "quotesGoodForDays": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for quotesGoodForDays"); break;
   case "retentionYears": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for retentionYears"); break;
   case "quantityThreshold": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for quantityThreshold"); break;
   case "isPrintPriceOnPS": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isPrintPriceOnPS"); break;
   case "isPrintInvoiceDetail": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isPrintInvoiceDetail"); break;
   case "freeExpedites": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for freeExpedites"); break;
   case "salesToday": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for salesToday"); break;
   case "salesPtd": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for salesPtd"); break;
   case "salesQtd": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for salesQtd"); break;
   case "salesYtd": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for salesYtd"); break;
   case "salesLy": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for salesLy"); break;
   case "expeditesUsed": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for expeditesUsed"); break;
   case "isBillForRework": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isBillForRework"); break;
   case "prospect": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for prospect"); break;
   case "customer": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for customer"); break;
   case "formerCustomer": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for formerCustomer"); break;
   case "isContractReview": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isContractReview"); break;
   case "isPriceReview": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isPriceReview"); break;
   case "isInspectionSheet": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isInspectionSheet"); break;
   case "isFinalInspection": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isFinalInspection"); break;
   case "isReceivingInspection": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isReceivingInspection"); break;
   case "isDetailJobCard": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isDetailJobCard"); break;
   case "isPrintResultsForm": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isPrintResultsForm"); break;
   case "isActive": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isActive"); break;
   case "isInActive": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isInActive"); break;
   case "isVoid": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isVoid"); break;
   case "isReview": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isReview"); break;
   case "isSchedule": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSchedule"); break;
   case "isNadcap": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isNadcap"); break;
   case "isHandleWithCare": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isHandleWithCare"); break;
   case "isNoFod": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isNoFod"); break;
   case "paymentsToday": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for paymentsToday"); break;
   case "paymentsPeriodToDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for paymentsPeriodToDate"); break;
   case "paymentsQuarterToDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for paymentsQuarterToDate"); break;
   case "paymentsYearToDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for paymentsYearToDate"); break;
   case "paymentsLastYear": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for paymentsLastYear"); break;
   case "wasteTreatmentPercent": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for wasteTreatmentPercent"); break;
   case "isCreditApplicationSigned": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isCreditApplicationSigned"); break;
   case "isSendPartialCerts": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSendPartialCerts"); break;
   case "certificationCopies": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for certificationCopies"); break;
   case "isOutsideVendorApprovalRequired": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isOutsideVendorApprovalRequired"); break;
   case "isWorkOrdersForPoPricedSeparately": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isWorkOrdersForPoPricedSeparately"); break;
   case "isSendPriceConfirmation": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSendPriceConfirmation"); break;
   case "creditsToday": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for creditsToday"); break;
   case "creditsPeriodToDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for creditsPeriodToDate"); break;
   case "creditsQuarterToDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for creditsQuarterToDate"); break;
   case "creditsYearToDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for creditsYearToDate"); break;
   case "creditsLastYear": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for creditsLastYear"); break;
   case "isCreateOrderForEachOpItem": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isCreateOrderForEachOpItem"); break;
   case "customerInvoiceMinimum": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for customerInvoiceMinimum"); break;
   case "isIgnoreMinimumsByDefault": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isIgnoreMinimumsByDefault"); break;
   case "isItemizedQuote": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isItemizedQuote"); break;
   case "isOneInvoiceForAWorkOrder": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isOneInvoiceForAWorkOrder"); break;
   case "isOneInvoiceForAPurchaseOrder": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isOneInvoiceForAPurchaseOrder"); break;
   case "quoteFollowUpDays": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for quoteFollowUpDays"); break;
   case "isControlIdApplies": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isControlIdApplies"); break;
   case "isPrintBarcodeOnInvoice": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isPrintBarcodeOnInvoice"); break;
   case "isControlledUnclassifiedInformation": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isControlledUnclassifiedInformation"); break;
   case "isQuoteShowsNonSurchargeSubtotal": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isQuoteShowsNonSurchargeSubtotal"); break;
   case "isLotControl": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isLotControl"); break;
   case "isSkipQualityReview": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSkipQualityReview"); break;
   case "isSkipContractReview": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSkipContractReview"); break;
   case "isGroupedInvoice": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isGroupedInvoice"); break;
   case "isDoNotEtch": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isDoNotEtch"); break;
   case "isBatchInvoice": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isBatchInvoice"); break;
   case "isCertificationSignOff": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isCertificationSignOff"); break;
   case "isRequireThickness": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isRequireThickness"); break;
   case "ignorePartsQuotedForDays": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for ignorePartsQuotedForDays"); break;
   case "isHideWasteTreatment": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isHideWasteTreatment"); break;
   case "isDisplayMrb": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isDisplayMrb"); break;
   case "isSurchargeSet": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSurchargeSet"); break;
   case "isNoPriceOk": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isNoPriceOk"); break;
   case "isAllowWoItemList": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAllowWoItemList"); break;
   case "isQualityHold": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isQualityHold"); break;
   case "isCreditHold": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isCreditHold"); break;
   case "isOrderEntryHold": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isOrderEntryHold"); break;
   case "isShippingHold": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isShippingHold"); break;
   case "isAutoCreditHold": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAutoCreditHold"); break;
   case "isSendTerms": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSendTerms"); break;
   case "isPoRequired": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isPoRequired"); break;
   case "isInvoice": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isInvoice"); break;
   case "isStatements": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isStatements"); break;
   case "isIncreasePrices": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isIncreasePrices"); break;
   case "isChargeForCerts": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isChargeForCerts"); break;
   case "minimumBilling": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for minimumBilling"); break;
   case "isSalesCommission": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSalesCommission"); break;
   case "isSalesTerritorySplit": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSalesTerritorySplit"); break;
   case "isCountAtReceiving": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isCountAtReceiving"); break;
   case "isCountAtShipping": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isCountAtShipping"); break;
   case "htSampleSize": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for htSampleSize"); break;
   case "zincSampleSize": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for zincSampleSize"); break;
   case "isSendSamples": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSendSamples"); break;
   case "isSendMounts": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSendMounts"); break;
   case "isDefaultDefectsAtOe": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isDefaultDefectsAtOe"); break;
   case "surchargeEffectiveDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for surchargeEffectiveDate"); break;
   case "creditHoldDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for creditHoldDate"); break;
   case "priceIncreaseEffectiveDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for priceIncreaseEffectiveDate"); break;
   case "isExecutePriceIncrease": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isExecutePriceIncrease"); break;
   case "isChangeTechniquePrices": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isChangeTechniquePrices"); break;
   case "isReturnScrapToCustomer": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isReturnScrapToCustomer"); break;
   case "isReturnScrapToManufacturer": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isReturnScrapToManufacturer"); break;
   case "isDisposeOfScrap": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isDisposeOfScrap"); break;
   case "isIncreaseForProductCode": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isIncreaseForProductCode"); break;
   case "isRollBackThePrices": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isRollBackThePrices"); break;
   case "statementDays": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for statementDays"); break;
   case "holdDays": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for holdDays"); break;
   case "unitPriceChangeValue": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for unitPriceChangeValue"); break;
   case "minimumPriceChangeValue": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for minimumPriceChangeValue"); break;
   case "poMinimumPriceChangeValue": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for poMinimumPriceChangeValue"); break;
   case "isPackCharge": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isPackCharge"); break;
   case "isUnpackCharge": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isUnpackCharge"); break;
   case "isAutoSendAsnEmail": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isAutoSendAsnEmail"); break;
   case "isIncludeAsnAttachment": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isIncludeAsnAttachment"); break;
   case "boxesPerPallet": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for boxesPerPallet"); break;
   case "quantityPerBox": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for quantityPerBox"); break;
   case "lbsPerPallet": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for lbsPerPallet"); break;
   case "priceVarianceAllowance": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for priceVarianceAllowance"); break;
   case "unpostedAppliedCredits": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for unpostedAppliedCredits"); break;
   case "isFuelSurcharge": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isFuelSurcharge"); break;
   case "isEnergyCharge": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isEnergyCharge"); break;
   case "isWasteTreatment": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isWasteTreatment"); break;
   case "isMetalSurcharge": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isMetalSurcharge"); break;
   case "isBoxCharge": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isBoxCharge"); break;
   case "isPackageCharge": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isPackageCharge"); break;
   case "minimumLot1": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for minimumLot1"); break;
   case "minimumLot2": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for minimumLot2"); break;
   case "minimumLot3": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for minimumLot3"); break;
   case "isChangeUnitPricePercent": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isChangeUnitPricePercent"); break;
   case "isChangeUnitPriceAdjust": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isChangeUnitPriceAdjust"); break;
   case "isChangeMinimumPercent": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isChangeMinimumPercent"); break;
   case "isChangeMinimumAdjust": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isChangeMinimumAdjust"); break;
   case "isChangePoMinimumPercent": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isChangePoMinimumPercent"); break;
   case "isChangePoMinimumAdjust": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isChangePoMinimumAdjust"); break;
   case "isOneInvoicePerEmail": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isOneInvoicePerEmail"); break;
   case "isBillPartialShipments": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isBillPartialShipments"); break;
   case "isBillMultipleCerts": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isBillMultipleCerts"); break;
   case "isShowExpediteOnInvoice": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isShowExpediteOnInvoice"); break;
   case "isIgnoreDuplicatePos": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isIgnoreDuplicatePos"); break;
   case "isEmailCertifications": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isEmailCertifications"); break;
   case "isChangeUnitPriceSet": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isChangeUnitPriceSet"); break;
   case "isChangeMinimumSet": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isChangeMinimumSet"); break;
   case "isChangePoMinimumSet": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isChangePoMinimumSet"); break;
   case "isBluePrintsRequired": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isBluePrintsRequired"); break;
   case "qtyDiscrepancyAllowance": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for qtyDiscrepancyAllowance"); break;
   case "isInvoiceSubtotals": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isInvoiceSubtotals"); break;
   case "isEmailInvoices": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isEmailInvoices"); break;
   case "isRollSurchargesForward": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isRollSurchargesForward"); break;
   case "isPrintInvoices": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isPrintInvoices"); break;
   case "invoicePercentAllow": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for invoicePercentAllow"); break;
   case "isOePriceCheck": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isOePriceCheck"); break;
   case "totalPartPlans": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for totalPartPlans"); break;
   case "activePartPlans": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for activePartPlans"); break;
   case "plansNeverRun": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for plansNeverRun"); break;
   case "oldPartPlans": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for oldPartPlans"); break;
   case "fuelCharge": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for fuelCharge"); break;
   case "boxCharge": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for boxCharge"); break;
   case "certCharge": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for certCharge"); break;
   case "deliveryChargeAmount": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for deliveryChargeAmount"); break;
   case "isDeliveryCharge": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isDeliveryCharge"); break;
   case "openInvoiceDays": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for openInvoiceDays"); break;
   case "openInvoices": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for openInvoices"); break;
   case "openInvoicesAverageAge": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for openInvoicesAverageAge"); break;
   case "averagePayDays": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for averagePayDays"); break;
   case "invoicesYtdPlusLastyear": if(value!=null && !(value instanceof Long))throw new IllegalArgumentException("Wrong Java type for invoicesYtdPlusLastyear"); break;
   case "averageInvoiceAmount": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for averageInvoiceAmount"); break;
   case "highestInvoiceAmount": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for highestInvoiceAmount"); break;
   case "highestOpenBalance": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for highestOpenBalance"); break;
   case "highestOpenInvoice": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for highestOpenInvoice"); break;
   case "isHidden": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isHidden"); break;
   case "isSelectTick": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSelectTick"); break;
   case "isSelectFlag": if(value!=null && !(value instanceof Boolean))throw new IllegalArgumentException("Wrong Java type for isSelectFlag"); break;
   case "revisedTime": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for revisedTime"); break;
   case "revisedDate": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for revisedDate"); break;
   case "priceChangedDate": if(value!=null && !(value instanceof java.sql.Timestamp))throw new IllegalArgumentException("Wrong Java type for priceChangedDate"); break;
   default:throw new IllegalArgumentException("Unknown SQL column: "+column);
  }
  values.put(column,value);dirty.add(column);
 }
 public static beanAR2011 from(java.sql.ResultSet rs)throws java.sql.SQLException {
  beanAR2011 bean=new beanAR2011();
  bean.values.put("attention",(rs.getObject("attention")==null?null:rs.getLong("attention")));
  bean.values.put("contact",(rs.getObject("contact")==null?null:rs.getLong("contact")));
  bean.values.put("lastWorkOrder",(rs.getString("lastWorkOrder")==null?null:new java.math.BigInteger(rs.getString("lastWorkOrder"))));
  bean.values.put("customerId",rs.getString("customerId"));
  bean.values.put("customerBilltoId",rs.getString("customerBilltoId"));
  bean.values.put("customerBilltoKey",rs.getString("customerBilltoKey"));
  bean.values.put("customerBilltoDesc",rs.getString("customerBilltoDesc"));
  bean.values.put("nickname",rs.getString("nickname"));
  bean.values.put("addressLine1",rs.getString("addressLine1"));
  bean.values.put("addressLine2",rs.getString("addressLine2"));
  bean.values.put("addressLine3",rs.getString("addressLine3"));
  bean.values.put("alphaKey",rs.getString("alphaKey"));
  bean.values.put("city",rs.getString("city"));
  bean.values.put("countryId",rs.getString("countryId"));
  bean.values.put("countryStateId",rs.getString("countryStateId"));
  bean.values.put("cityStateAndZip",rs.getString("cityStateAndZip"));
  bean.values.put("postalCode",rs.getString("postalCode"));
  bean.values.put("imageId",rs.getString("imageId"));
  bean.values.put("timeZone",rs.getString("timeZone"));
  bean.values.put("companyPhone1",rs.getString("companyPhone1"));
  bean.values.put("companyPhone2",rs.getString("companyPhone2"));
  bean.values.put("companyFax",rs.getString("companyFax"));
  bean.values.put("companyPhone3",rs.getString("companyPhone3"));
  bean.values.put("currencyId",rs.getString("currencyId"));
  bean.values.put("webAddress",rs.getString("webAddress"));
  bean.values.put("attentionName",rs.getString("attentionName"));
  bean.values.put("contactName",rs.getString("contactName"));
  bean.values.put("attentionEmail",rs.getString("attentionEmail"));
  bean.values.put("contactEmail",rs.getString("contactEmail"));
  bean.values.put("contactPhone",rs.getString("contactPhone"));
  bean.values.put("certificationEmail",rs.getString("certificationEmail"));
  bean.values.put("invoiceEmail",rs.getString("invoiceEmail"));
  bean.values.put("statementEmail",rs.getString("statementEmail"));
  bean.values.put("commentBox",rs.getString("commentBox"));
  bean.values.put("packagingTypeId",rs.getString("packagingTypeId"));
  bean.values.put("unitOfPrice",rs.getString("unitOfPrice"));
  bean.values.put("productionSortOrder",rs.getString("productionSortOrder"));
  bean.values.put("paymentsAppliedBy",rs.getString("paymentsAppliedBy"));
  bean.values.put("manager",rs.getString("manager"));
  bean.values.put("ouraccount",rs.getString("ouraccount"));
  bean.values.put("priority",rs.getString("priority"));
  bean.values.put("lastInvoice",rs.getString("lastInvoice"));
  bean.values.put("lastPaymentCheck",rs.getString("lastPaymentCheck"));
  bean.values.put("upsAccount",rs.getString("upsAccount"));
  bean.values.put("fedExAccount",rs.getString("fedExAccount"));
  bean.values.put("customerShipToId",rs.getString("customerShipToId"));
  bean.values.put("defaultLocation",rs.getString("defaultLocation"));
  bean.values.put("arTermsId",rs.getString("arTermsId"));
  bean.values.put("creditLimitId",rs.getString("creditLimitId"));
  bean.values.put("financeChargeId",rs.getString("financeChargeId"));
  bean.values.put("packageTypeId",rs.getString("packageTypeId"));
  bean.values.put("salesGroup",rs.getString("salesGroup"));
  bean.values.put("shipZoneId",rs.getString("shipZoneId"));
  bean.values.put("shipMethodId",rs.getString("shipMethodId"));
  bean.values.put("qbCompanyName",rs.getString("qbCompanyName"));
  bean.values.put("quickbooksCustomerName",rs.getString("quickbooksCustomerName"));
  bean.values.put("customerGroupId",rs.getString("customerGroupId"));
  bean.values.put("customerLevelId",rs.getString("customerLevelId"));
  bean.values.put("customerClassId",rs.getString("customerClassId"));
  bean.values.put("quickbooksCustomerClass",rs.getString("quickbooksCustomerClass"));
  bean.values.put("blanketPo",rs.getString("blanketPo"));
  bean.values.put("federalTaxId",rs.getString("federalTaxId"));
  bean.values.put("priceListId",rs.getString("priceListId"));
  bean.values.put("salesTerritoryId",rs.getString("salesTerritoryId"));
  bean.values.put("salesTax",rs.getString("salesTax"));
  bean.values.put("taxExemptId",rs.getString("taxExemptId"));
  bean.values.put("certificationChargeCode",rs.getString("certificationChargeCode"));
  bean.values.put("packChargeCode",rs.getString("packChargeCode"));
  bean.values.put("unpackChargeCode",rs.getString("unpackChargeCode"));
  bean.values.put("wastetreatmentChargeCode",rs.getString("wastetreatmentChargeCode"));
  bean.values.put("energychargecode",rs.getString("energychargecode"));
  bean.values.put("chargeCode1",rs.getString("chargeCode1"));
  bean.values.put("chargeCode2",rs.getString("chargeCode2"));
  bean.values.put("productCodeId",rs.getString("productCodeId"));
  bean.values.put("nadcapcertCode",rs.getString("nadcapcertCode"));
  bean.values.put("taxResalesNumber",rs.getString("taxResalesNumber"));
  bean.values.put("salutationId",rs.getString("salutationId"));
  bean.values.put("firstName",rs.getString("firstName"));
  bean.values.put("middleInitial",rs.getString("middleInitial"));
  bean.values.put("lastName",rs.getString("lastName"));
  bean.values.put("billtoBillingNotes",rs.getString("billtoBillingNotes"));
  bean.values.put("priceChangedBy",rs.getString("priceChangedBy"));
  bean.values.put("qbSalutation",rs.getString("qbSalutation"));
  bean.values.put("qbFirstName",rs.getString("qbFirstName"));
  bean.values.put("qbMiddleName",rs.getString("qbMiddleName"));
  bean.values.put("qbLastName",rs.getString("qbLastName"));
  bean.values.put("qbCellPhone",rs.getString("qbCellPhone"));
  bean.values.put("qbEmail",rs.getString("qbEmail"));
  bean.values.put("qbClass",rs.getString("qbClass"));
  bean.values.put("qbCustomerTitle",rs.getString("qbCustomerTitle"));
  bean.values.put("creditStatus",rs.getString("creditStatus"));
  bean.values.put("siteId",rs.getString("siteId"));
  bean.values.put("legacy_A100",rs.getString("legacy_A100"));
  bean.values.put("revisedBy",rs.getString("revisedBy"));
  bean.values.put("customerSince",rs.getBigDecimal("customerSince"));
  bean.values.put("firstOrderDate",rs.getBigDecimal("firstOrderDate"));
  bean.values.put("firstPaymentDate",rs.getBigDecimal("firstPaymentDate"));
  bean.values.put("firstContactDate",rs.getBigDecimal("firstContactDate"));
  bean.values.put("firstStatementDate",rs.getBigDecimal("firstStatementDate"));
  bean.values.put("historyStartDate",rs.getBigDecimal("historyStartDate"));
  bean.values.put("lastOrderDate",rs.getBigDecimal("lastOrderDate"));
  bean.values.put("lastPaymentDate",rs.getBigDecimal("lastPaymentDate"));
  bean.values.put("lastContactDate",rs.getBigDecimal("lastContactDate"));
  bean.values.put("lastStatementDate",rs.getBigDecimal("lastStatementDate"));
  bean.values.put("firstInvoiceDate",rs.getBigDecimal("firstInvoiceDate"));
  bean.values.put("lastInvoiceDate",rs.getBigDecimal("lastInvoiceDate"));
  bean.values.put("arTicklerDate",rs.getBigDecimal("arTicklerDate"));
  bean.values.put("agingDate",rs.getBigDecimal("agingDate"));
  bean.values.put("paymentPromiseDate",rs.getBigDecimal("paymentPromiseDate"));
  bean.values.put("isTaxable",(rs.getObject("isTaxable")==null?null:rs.getBoolean("isTaxable")));
  bean.values.put("isFinanceCharge",(rs.getObject("isFinanceCharge")==null?null:rs.getBoolean("isFinanceCharge")));
  bean.values.put("isBillable",(rs.getObject("isBillable")==null?null:rs.getBoolean("isBillable")));
  bean.values.put("paymentPromiseAmount",rs.getBigDecimal("paymentPromiseAmount"));
  bean.values.put("financeChargeDaysLimit",(rs.getObject("financeChargeDaysLimit")==null?null:rs.getLong("financeChargeDaysLimit")));
  bean.values.put("currentDue",rs.getBigDecimal("currentDue"));
  bean.values.put("balance3160Days",rs.getBigDecimal("balance3160Days"));
  bean.values.put("balance6190Days",rs.getBigDecimal("balance6190Days"));
  bean.values.put("balance91120Days",rs.getBigDecimal("balance91120Days"));
  bean.values.put("balance121150Days",rs.getBigDecimal("balance121150Days"));
  bean.values.put("balance151180Days",rs.getBigDecimal("balance151180Days"));
  bean.values.put("balance181210Days",rs.getBigDecimal("balance181210Days"));
  bean.values.put("balance211240Days",rs.getBigDecimal("balance211240Days"));
  bean.values.put("balance241Days",rs.getBigDecimal("balance241Days"));
  bean.values.put("newFinanceCharge",rs.getBigDecimal("newFinanceCharge"));
  bean.values.put("unpaidFinanceCharges",rs.getBigDecimal("unpaidFinanceCharges"));
  bean.values.put("onAccount",rs.getBigDecimal("onAccount"));
  bean.values.put("ytdFinanceCharge",rs.getBigDecimal("ytdFinanceCharge"));
  bean.values.put("lyFinanceCharge",rs.getBigDecimal("lyFinanceCharge"));
  bean.values.put("balanceDue",rs.getBigDecimal("balanceDue"));
  bean.values.put("creditLimit",rs.getBigDecimal("creditLimit"));
  bean.values.put("highCreditBalance",rs.getBigDecimal("highCreditBalance"));
  bean.values.put("oldInvoiceDaysAllow",(rs.getObject("oldInvoiceDaysAllow")==null?null:rs.getLong("oldInvoiceDaysAllow")));
  bean.values.put("backlogDollars",rs.getBigDecimal("backlogDollars"));
  bean.values.put("daysSinceLastWo",(rs.getObject("daysSinceLastWo")==null?null:rs.getLong("daysSinceLastWo")));
  bean.values.put("isDisplayBilltoNotes",(rs.getObject("isDisplayBilltoNotes")==null?null:rs.getBoolean("isDisplayBilltoNotes")));
  bean.values.put("isDoubleCover",(rs.getObject("isDoubleCover")==null?null:rs.getBoolean("isDoubleCover")));
  bean.values.put("isReworkOk",(rs.getObject("isReworkOk")==null?null:rs.getBoolean("isReworkOk")));
  bean.values.put("isCertify",(rs.getObject("isCertify")==null?null:rs.getBoolean("isCertify")));
  bean.values.put("amountOfLastOrder",rs.getBigDecimal("amountOfLastOrder"));
  bean.values.put("amountOfLastInvoice",rs.getBigDecimal("amountOfLastInvoice"));
  bean.values.put("amountOfLastPayment",rs.getBigDecimal("amountOfLastPayment"));
  bean.values.put("amountOfLastStatement",rs.getBigDecimal("amountOfLastStatement"));
  bean.values.put("amountOfLastContact",rs.getBigDecimal("amountOfLastContact"));
  bean.values.put("turnaroundDays",(rs.getObject("turnaroundDays")==null?null:rs.getLong("turnaroundDays")));
  bean.values.put("over90Days",rs.getBigDecimal("over90Days"));
  bean.values.put("percentOver90",rs.getBigDecimal("percentOver90"));
  bean.values.put("over120Days",rs.getBigDecimal("over120Days"));
  bean.values.put("over120Percent",rs.getBigDecimal("over120Percent"));
  bean.values.put("quotesGoodForDays",(rs.getObject("quotesGoodForDays")==null?null:rs.getLong("quotesGoodForDays")));
  bean.values.put("retentionYears",(rs.getObject("retentionYears")==null?null:rs.getLong("retentionYears")));
  bean.values.put("quantityThreshold",(rs.getObject("quantityThreshold")==null?null:rs.getLong("quantityThreshold")));
  bean.values.put("isPrintPriceOnPS",(rs.getObject("isPrintPriceOnPS")==null?null:rs.getBoolean("isPrintPriceOnPS")));
  bean.values.put("isPrintInvoiceDetail",(rs.getObject("isPrintInvoiceDetail")==null?null:rs.getBoolean("isPrintInvoiceDetail")));
  bean.values.put("freeExpedites",(rs.getObject("freeExpedites")==null?null:rs.getLong("freeExpedites")));
  bean.values.put("salesToday",rs.getBigDecimal("salesToday"));
  bean.values.put("salesPtd",rs.getBigDecimal("salesPtd"));
  bean.values.put("salesQtd",rs.getBigDecimal("salesQtd"));
  bean.values.put("salesYtd",rs.getBigDecimal("salesYtd"));
  bean.values.put("salesLy",rs.getBigDecimal("salesLy"));
  bean.values.put("expeditesUsed",(rs.getObject("expeditesUsed")==null?null:rs.getLong("expeditesUsed")));
  bean.values.put("isBillForRework",(rs.getObject("isBillForRework")==null?null:rs.getBoolean("isBillForRework")));
  bean.values.put("prospect",(rs.getObject("prospect")==null?null:rs.getBoolean("prospect")));
  bean.values.put("customer",(rs.getObject("customer")==null?null:rs.getBoolean("customer")));
  bean.values.put("formerCustomer",(rs.getObject("formerCustomer")==null?null:rs.getBoolean("formerCustomer")));
  bean.values.put("isContractReview",(rs.getObject("isContractReview")==null?null:rs.getBoolean("isContractReview")));
  bean.values.put("isPriceReview",(rs.getObject("isPriceReview")==null?null:rs.getBoolean("isPriceReview")));
  bean.values.put("isInspectionSheet",(rs.getObject("isInspectionSheet")==null?null:rs.getBoolean("isInspectionSheet")));
  bean.values.put("isFinalInspection",(rs.getObject("isFinalInspection")==null?null:rs.getBoolean("isFinalInspection")));
  bean.values.put("isReceivingInspection",(rs.getObject("isReceivingInspection")==null?null:rs.getBoolean("isReceivingInspection")));
  bean.values.put("isDetailJobCard",(rs.getObject("isDetailJobCard")==null?null:rs.getBoolean("isDetailJobCard")));
  bean.values.put("isPrintResultsForm",(rs.getObject("isPrintResultsForm")==null?null:rs.getBoolean("isPrintResultsForm")));
  bean.values.put("isActive",(rs.getObject("isActive")==null?null:rs.getBoolean("isActive")));
  bean.values.put("isInActive",(rs.getObject("isInActive")==null?null:rs.getBoolean("isInActive")));
  bean.values.put("isVoid",(rs.getObject("isVoid")==null?null:rs.getBoolean("isVoid")));
  bean.values.put("isReview",(rs.getObject("isReview")==null?null:rs.getBoolean("isReview")));
  bean.values.put("isSchedule",(rs.getObject("isSchedule")==null?null:rs.getBoolean("isSchedule")));
  bean.values.put("isNadcap",(rs.getObject("isNadcap")==null?null:rs.getBoolean("isNadcap")));
  bean.values.put("isHandleWithCare",(rs.getObject("isHandleWithCare")==null?null:rs.getBoolean("isHandleWithCare")));
  bean.values.put("isNoFod",(rs.getObject("isNoFod")==null?null:rs.getBoolean("isNoFod")));
  bean.values.put("paymentsToday",rs.getBigDecimal("paymentsToday"));
  bean.values.put("paymentsPeriodToDate",rs.getBigDecimal("paymentsPeriodToDate"));
  bean.values.put("paymentsQuarterToDate",rs.getBigDecimal("paymentsQuarterToDate"));
  bean.values.put("paymentsYearToDate",rs.getBigDecimal("paymentsYearToDate"));
  bean.values.put("paymentsLastYear",rs.getBigDecimal("paymentsLastYear"));
  bean.values.put("wasteTreatmentPercent",rs.getBigDecimal("wasteTreatmentPercent"));
  bean.values.put("isCreditApplicationSigned",(rs.getObject("isCreditApplicationSigned")==null?null:rs.getBoolean("isCreditApplicationSigned")));
  bean.values.put("isSendPartialCerts",(rs.getObject("isSendPartialCerts")==null?null:rs.getBoolean("isSendPartialCerts")));
  bean.values.put("certificationCopies",(rs.getObject("certificationCopies")==null?null:rs.getLong("certificationCopies")));
  bean.values.put("isOutsideVendorApprovalRequired",(rs.getObject("isOutsideVendorApprovalRequired")==null?null:rs.getBoolean("isOutsideVendorApprovalRequired")));
  bean.values.put("isWorkOrdersForPoPricedSeparately",(rs.getObject("isWorkOrdersForPoPricedSeparately")==null?null:rs.getBoolean("isWorkOrdersForPoPricedSeparately")));
  bean.values.put("isSendPriceConfirmation",(rs.getObject("isSendPriceConfirmation")==null?null:rs.getBoolean("isSendPriceConfirmation")));
  bean.values.put("creditsToday",rs.getBigDecimal("creditsToday"));
  bean.values.put("creditsPeriodToDate",rs.getBigDecimal("creditsPeriodToDate"));
  bean.values.put("creditsQuarterToDate",rs.getBigDecimal("creditsQuarterToDate"));
  bean.values.put("creditsYearToDate",rs.getBigDecimal("creditsYearToDate"));
  bean.values.put("creditsLastYear",rs.getBigDecimal("creditsLastYear"));
  bean.values.put("isCreateOrderForEachOpItem",(rs.getObject("isCreateOrderForEachOpItem")==null?null:rs.getBoolean("isCreateOrderForEachOpItem")));
  bean.values.put("customerInvoiceMinimum",rs.getBigDecimal("customerInvoiceMinimum"));
  bean.values.put("isIgnoreMinimumsByDefault",(rs.getObject("isIgnoreMinimumsByDefault")==null?null:rs.getBoolean("isIgnoreMinimumsByDefault")));
  bean.values.put("isItemizedQuote",(rs.getObject("isItemizedQuote")==null?null:rs.getBoolean("isItemizedQuote")));
  bean.values.put("isOneInvoiceForAWorkOrder",(rs.getObject("isOneInvoiceForAWorkOrder")==null?null:rs.getBoolean("isOneInvoiceForAWorkOrder")));
  bean.values.put("isOneInvoiceForAPurchaseOrder",(rs.getObject("isOneInvoiceForAPurchaseOrder")==null?null:rs.getBoolean("isOneInvoiceForAPurchaseOrder")));
  bean.values.put("quoteFollowUpDays",(rs.getObject("quoteFollowUpDays")==null?null:rs.getLong("quoteFollowUpDays")));
  bean.values.put("isControlIdApplies",(rs.getObject("isControlIdApplies")==null?null:rs.getBoolean("isControlIdApplies")));
  bean.values.put("isPrintBarcodeOnInvoice",(rs.getObject("isPrintBarcodeOnInvoice")==null?null:rs.getBoolean("isPrintBarcodeOnInvoice")));
  bean.values.put("isControlledUnclassifiedInformation",(rs.getObject("isControlledUnclassifiedInformation")==null?null:rs.getBoolean("isControlledUnclassifiedInformation")));
  bean.values.put("isQuoteShowsNonSurchargeSubtotal",(rs.getObject("isQuoteShowsNonSurchargeSubtotal")==null?null:rs.getBoolean("isQuoteShowsNonSurchargeSubtotal")));
  bean.values.put("isLotControl",(rs.getObject("isLotControl")==null?null:rs.getBoolean("isLotControl")));
  bean.values.put("isSkipQualityReview",(rs.getObject("isSkipQualityReview")==null?null:rs.getBoolean("isSkipQualityReview")));
  bean.values.put("isSkipContractReview",(rs.getObject("isSkipContractReview")==null?null:rs.getBoolean("isSkipContractReview")));
  bean.values.put("isGroupedInvoice",(rs.getObject("isGroupedInvoice")==null?null:rs.getBoolean("isGroupedInvoice")));
  bean.values.put("isDoNotEtch",(rs.getObject("isDoNotEtch")==null?null:rs.getBoolean("isDoNotEtch")));
  bean.values.put("isBatchInvoice",(rs.getObject("isBatchInvoice")==null?null:rs.getBoolean("isBatchInvoice")));
  bean.values.put("isCertificationSignOff",(rs.getObject("isCertificationSignOff")==null?null:rs.getBoolean("isCertificationSignOff")));
  bean.values.put("isRequireThickness",(rs.getObject("isRequireThickness")==null?null:rs.getBoolean("isRequireThickness")));
  bean.values.put("ignorePartsQuotedForDays",(rs.getObject("ignorePartsQuotedForDays")==null?null:rs.getLong("ignorePartsQuotedForDays")));
  bean.values.put("isHideWasteTreatment",(rs.getObject("isHideWasteTreatment")==null?null:rs.getBoolean("isHideWasteTreatment")));
  bean.values.put("isDisplayMrb",(rs.getObject("isDisplayMrb")==null?null:rs.getBoolean("isDisplayMrb")));
  bean.values.put("isSurchargeSet",(rs.getObject("isSurchargeSet")==null?null:rs.getBoolean("isSurchargeSet")));
  bean.values.put("isNoPriceOk",(rs.getObject("isNoPriceOk")==null?null:rs.getBoolean("isNoPriceOk")));
  bean.values.put("isAllowWoItemList",(rs.getObject("isAllowWoItemList")==null?null:rs.getBoolean("isAllowWoItemList")));
  bean.values.put("isQualityHold",(rs.getObject("isQualityHold")==null?null:rs.getBoolean("isQualityHold")));
  bean.values.put("isCreditHold",(rs.getObject("isCreditHold")==null?null:rs.getBoolean("isCreditHold")));
  bean.values.put("isOrderEntryHold",(rs.getObject("isOrderEntryHold")==null?null:rs.getBoolean("isOrderEntryHold")));
  bean.values.put("isShippingHold",(rs.getObject("isShippingHold")==null?null:rs.getBoolean("isShippingHold")));
  bean.values.put("isAutoCreditHold",(rs.getObject("isAutoCreditHold")==null?null:rs.getBoolean("isAutoCreditHold")));
  bean.values.put("isSendTerms",(rs.getObject("isSendTerms")==null?null:rs.getBoolean("isSendTerms")));
  bean.values.put("isPoRequired",(rs.getObject("isPoRequired")==null?null:rs.getBoolean("isPoRequired")));
  bean.values.put("isInvoice",(rs.getObject("isInvoice")==null?null:rs.getBoolean("isInvoice")));
  bean.values.put("isStatements",(rs.getObject("isStatements")==null?null:rs.getBoolean("isStatements")));
  bean.values.put("isIncreasePrices",(rs.getObject("isIncreasePrices")==null?null:rs.getBoolean("isIncreasePrices")));
  bean.values.put("isChargeForCerts",(rs.getObject("isChargeForCerts")==null?null:rs.getBoolean("isChargeForCerts")));
  bean.values.put("minimumBilling",rs.getBigDecimal("minimumBilling"));
  bean.values.put("isSalesCommission",(rs.getObject("isSalesCommission")==null?null:rs.getBoolean("isSalesCommission")));
  bean.values.put("isSalesTerritorySplit",(rs.getObject("isSalesTerritorySplit")==null?null:rs.getBoolean("isSalesTerritorySplit")));
  bean.values.put("isCountAtReceiving",(rs.getObject("isCountAtReceiving")==null?null:rs.getBoolean("isCountAtReceiving")));
  bean.values.put("isCountAtShipping",(rs.getObject("isCountAtShipping")==null?null:rs.getBoolean("isCountAtShipping")));
  bean.values.put("htSampleSize",(rs.getObject("htSampleSize")==null?null:rs.getLong("htSampleSize")));
  bean.values.put("zincSampleSize",(rs.getObject("zincSampleSize")==null?null:rs.getLong("zincSampleSize")));
  bean.values.put("isSendSamples",(rs.getObject("isSendSamples")==null?null:rs.getBoolean("isSendSamples")));
  bean.values.put("isSendMounts",(rs.getObject("isSendMounts")==null?null:rs.getBoolean("isSendMounts")));
  bean.values.put("isDefaultDefectsAtOe",(rs.getObject("isDefaultDefectsAtOe")==null?null:rs.getBoolean("isDefaultDefectsAtOe")));
  bean.values.put("surchargeEffectiveDate",rs.getBigDecimal("surchargeEffectiveDate"));
  bean.values.put("creditHoldDate",rs.getBigDecimal("creditHoldDate"));
  bean.values.put("priceIncreaseEffectiveDate",rs.getBigDecimal("priceIncreaseEffectiveDate"));
  bean.values.put("isExecutePriceIncrease",(rs.getObject("isExecutePriceIncrease")==null?null:rs.getBoolean("isExecutePriceIncrease")));
  bean.values.put("isChangeTechniquePrices",(rs.getObject("isChangeTechniquePrices")==null?null:rs.getBoolean("isChangeTechniquePrices")));
  bean.values.put("isReturnScrapToCustomer",(rs.getObject("isReturnScrapToCustomer")==null?null:rs.getBoolean("isReturnScrapToCustomer")));
  bean.values.put("isReturnScrapToManufacturer",(rs.getObject("isReturnScrapToManufacturer")==null?null:rs.getBoolean("isReturnScrapToManufacturer")));
  bean.values.put("isDisposeOfScrap",(rs.getObject("isDisposeOfScrap")==null?null:rs.getBoolean("isDisposeOfScrap")));
  bean.values.put("isIncreaseForProductCode",(rs.getObject("isIncreaseForProductCode")==null?null:rs.getBoolean("isIncreaseForProductCode")));
  bean.values.put("isRollBackThePrices",(rs.getObject("isRollBackThePrices")==null?null:rs.getBoolean("isRollBackThePrices")));
  bean.values.put("statementDays",(rs.getObject("statementDays")==null?null:rs.getLong("statementDays")));
  bean.values.put("holdDays",(rs.getObject("holdDays")==null?null:rs.getLong("holdDays")));
  bean.values.put("unitPriceChangeValue",rs.getBigDecimal("unitPriceChangeValue"));
  bean.values.put("minimumPriceChangeValue",rs.getBigDecimal("minimumPriceChangeValue"));
  bean.values.put("poMinimumPriceChangeValue",rs.getBigDecimal("poMinimumPriceChangeValue"));
  bean.values.put("isPackCharge",(rs.getObject("isPackCharge")==null?null:rs.getBoolean("isPackCharge")));
  bean.values.put("isUnpackCharge",(rs.getObject("isUnpackCharge")==null?null:rs.getBoolean("isUnpackCharge")));
  bean.values.put("isAutoSendAsnEmail",(rs.getObject("isAutoSendAsnEmail")==null?null:rs.getBoolean("isAutoSendAsnEmail")));
  bean.values.put("isIncludeAsnAttachment",(rs.getObject("isIncludeAsnAttachment")==null?null:rs.getBoolean("isIncludeAsnAttachment")));
  bean.values.put("boxesPerPallet",rs.getBigDecimal("boxesPerPallet"));
  bean.values.put("quantityPerBox",rs.getBigDecimal("quantityPerBox"));
  bean.values.put("lbsPerPallet",rs.getBigDecimal("lbsPerPallet"));
  bean.values.put("priceVarianceAllowance",rs.getBigDecimal("priceVarianceAllowance"));
  bean.values.put("unpostedAppliedCredits",rs.getBigDecimal("unpostedAppliedCredits"));
  bean.values.put("isFuelSurcharge",(rs.getObject("isFuelSurcharge")==null?null:rs.getBoolean("isFuelSurcharge")));
  bean.values.put("isEnergyCharge",(rs.getObject("isEnergyCharge")==null?null:rs.getBoolean("isEnergyCharge")));
  bean.values.put("isWasteTreatment",(rs.getObject("isWasteTreatment")==null?null:rs.getBoolean("isWasteTreatment")));
  bean.values.put("isMetalSurcharge",(rs.getObject("isMetalSurcharge")==null?null:rs.getBoolean("isMetalSurcharge")));
  bean.values.put("isBoxCharge",(rs.getObject("isBoxCharge")==null?null:rs.getBoolean("isBoxCharge")));
  bean.values.put("isPackageCharge",(rs.getObject("isPackageCharge")==null?null:rs.getBoolean("isPackageCharge")));
  bean.values.put("minimumLot1",rs.getBigDecimal("minimumLot1"));
  bean.values.put("minimumLot2",rs.getBigDecimal("minimumLot2"));
  bean.values.put("minimumLot3",rs.getBigDecimal("minimumLot3"));
  bean.values.put("isChangeUnitPricePercent",(rs.getObject("isChangeUnitPricePercent")==null?null:rs.getBoolean("isChangeUnitPricePercent")));
  bean.values.put("isChangeUnitPriceAdjust",(rs.getObject("isChangeUnitPriceAdjust")==null?null:rs.getBoolean("isChangeUnitPriceAdjust")));
  bean.values.put("isChangeMinimumPercent",(rs.getObject("isChangeMinimumPercent")==null?null:rs.getBoolean("isChangeMinimumPercent")));
  bean.values.put("isChangeMinimumAdjust",(rs.getObject("isChangeMinimumAdjust")==null?null:rs.getBoolean("isChangeMinimumAdjust")));
  bean.values.put("isChangePoMinimumPercent",(rs.getObject("isChangePoMinimumPercent")==null?null:rs.getBoolean("isChangePoMinimumPercent")));
  bean.values.put("isChangePoMinimumAdjust",(rs.getObject("isChangePoMinimumAdjust")==null?null:rs.getBoolean("isChangePoMinimumAdjust")));
  bean.values.put("isOneInvoicePerEmail",(rs.getObject("isOneInvoicePerEmail")==null?null:rs.getBoolean("isOneInvoicePerEmail")));
  bean.values.put("isBillPartialShipments",(rs.getObject("isBillPartialShipments")==null?null:rs.getBoolean("isBillPartialShipments")));
  bean.values.put("isBillMultipleCerts",(rs.getObject("isBillMultipleCerts")==null?null:rs.getBoolean("isBillMultipleCerts")));
  bean.values.put("isShowExpediteOnInvoice",(rs.getObject("isShowExpediteOnInvoice")==null?null:rs.getBoolean("isShowExpediteOnInvoice")));
  bean.values.put("isIgnoreDuplicatePos",(rs.getObject("isIgnoreDuplicatePos")==null?null:rs.getBoolean("isIgnoreDuplicatePos")));
  bean.values.put("isEmailCertifications",(rs.getObject("isEmailCertifications")==null?null:rs.getBoolean("isEmailCertifications")));
  bean.values.put("isChangeUnitPriceSet",(rs.getObject("isChangeUnitPriceSet")==null?null:rs.getBoolean("isChangeUnitPriceSet")));
  bean.values.put("isChangeMinimumSet",(rs.getObject("isChangeMinimumSet")==null?null:rs.getBoolean("isChangeMinimumSet")));
  bean.values.put("isChangePoMinimumSet",(rs.getObject("isChangePoMinimumSet")==null?null:rs.getBoolean("isChangePoMinimumSet")));
  bean.values.put("isBluePrintsRequired",(rs.getObject("isBluePrintsRequired")==null?null:rs.getBoolean("isBluePrintsRequired")));
  bean.values.put("qtyDiscrepancyAllowance",rs.getBigDecimal("qtyDiscrepancyAllowance"));
  bean.values.put("isInvoiceSubtotals",(rs.getObject("isInvoiceSubtotals")==null?null:rs.getBoolean("isInvoiceSubtotals")));
  bean.values.put("isEmailInvoices",(rs.getObject("isEmailInvoices")==null?null:rs.getBoolean("isEmailInvoices")));
  bean.values.put("isRollSurchargesForward",(rs.getObject("isRollSurchargesForward")==null?null:rs.getBoolean("isRollSurchargesForward")));
  bean.values.put("isPrintInvoices",(rs.getObject("isPrintInvoices")==null?null:rs.getBoolean("isPrintInvoices")));
  bean.values.put("invoicePercentAllow",rs.getBigDecimal("invoicePercentAllow"));
  bean.values.put("isOePriceCheck",(rs.getObject("isOePriceCheck")==null?null:rs.getBoolean("isOePriceCheck")));
  bean.values.put("totalPartPlans",(rs.getObject("totalPartPlans")==null?null:rs.getLong("totalPartPlans")));
  bean.values.put("activePartPlans",(rs.getObject("activePartPlans")==null?null:rs.getLong("activePartPlans")));
  bean.values.put("plansNeverRun",(rs.getObject("plansNeverRun")==null?null:rs.getLong("plansNeverRun")));
  bean.values.put("oldPartPlans",(rs.getObject("oldPartPlans")==null?null:rs.getLong("oldPartPlans")));
  bean.values.put("fuelCharge",rs.getBigDecimal("fuelCharge"));
  bean.values.put("boxCharge",rs.getBigDecimal("boxCharge"));
  bean.values.put("certCharge",rs.getBigDecimal("certCharge"));
  bean.values.put("deliveryChargeAmount",rs.getBigDecimal("deliveryChargeAmount"));
  bean.values.put("isDeliveryCharge",(rs.getObject("isDeliveryCharge")==null?null:rs.getBoolean("isDeliveryCharge")));
  bean.values.put("openInvoiceDays",(rs.getObject("openInvoiceDays")==null?null:rs.getLong("openInvoiceDays")));
  bean.values.put("openInvoices",(rs.getObject("openInvoices")==null?null:rs.getLong("openInvoices")));
  bean.values.put("openInvoicesAverageAge",(rs.getObject("openInvoicesAverageAge")==null?null:rs.getLong("openInvoicesAverageAge")));
  bean.values.put("averagePayDays",(rs.getObject("averagePayDays")==null?null:rs.getLong("averagePayDays")));
  bean.values.put("invoicesYtdPlusLastyear",(rs.getObject("invoicesYtdPlusLastyear")==null?null:rs.getLong("invoicesYtdPlusLastyear")));
  bean.values.put("averageInvoiceAmount",rs.getBigDecimal("averageInvoiceAmount"));
  bean.values.put("highestInvoiceAmount",rs.getBigDecimal("highestInvoiceAmount"));
  bean.values.put("highestOpenBalance",rs.getBigDecimal("highestOpenBalance"));
  bean.values.put("highestOpenInvoice",rs.getBigDecimal("highestOpenInvoice"));
  bean.values.put("isHidden",(rs.getObject("isHidden")==null?null:rs.getBoolean("isHidden")));
  bean.values.put("isSelectTick",(rs.getObject("isSelectTick")==null?null:rs.getBoolean("isSelectTick")));
  bean.values.put("isSelectFlag",(rs.getObject("isSelectFlag")==null?null:rs.getBoolean("isSelectFlag")));
  bean.values.put("revisedTime",rs.getBigDecimal("revisedTime"));
  bean.values.put("revisedDate",rs.getBigDecimal("revisedDate"));
  bean.values.put("priceChangedDate",rs.getTimestamp("priceChangedDate"));
  bean.loaded=true;return bean;
 }
 public static beanAR2011 read(java.sql.Connection db,String customerId, String customerBilltoId)throws java.sql.SQLException {
  try(java.sql.PreparedStatement p=db.prepareStatement("SELECT `attention`,`contact`,`lastWorkOrder`,`customerId`,`customerBilltoId`,`customerBilltoKey`,`customerBilltoDesc`,`nickname`,`addressLine1`,`addressLine2`,`addressLine3`,`alphaKey`,`city`,`countryId`,`countryStateId`,`cityStateAndZip`,`postalCode`,`imageId`,`timeZone`,`companyPhone1`,`companyPhone2`,`companyFax`,`companyPhone3`,`currencyId`,`webAddress`,`attentionName`,`contactName`,`attentionEmail`,`contactEmail`,`contactPhone`,`certificationEmail`,`invoiceEmail`,`statementEmail`,`commentBox`,`packagingTypeId`,`unitOfPrice`,`productionSortOrder`,`paymentsAppliedBy`,`manager`,`ouraccount`,`priority`,`lastInvoice`,`lastPaymentCheck`,`upsAccount`,`fedExAccount`,`customerShipToId`,`defaultLocation`,`arTermsId`,`creditLimitId`,`financeChargeId`,`packageTypeId`,`salesGroup`,`shipZoneId`,`shipMethodId`,`qbCompanyName`,`quickbooksCustomerName`,`customerGroupId`,`customerLevelId`,`customerClassId`,`quickbooksCustomerClass`,`blanketPo`,`federalTaxId`,`priceListId`,`salesTerritoryId`,`salesTax`,`taxExemptId`,`certificationChargeCode`,`packChargeCode`,`unpackChargeCode`,`wastetreatmentChargeCode`,`energychargecode`,`chargeCode1`,`chargeCode2`,`productCodeId`,`nadcapcertCode`,`taxResalesNumber`,`salutationId`,`firstName`,`middleInitial`,`lastName`,`billtoBillingNotes`,`priceChangedBy`,`qbSalutation`,`qbFirstName`,`qbMiddleName`,`qbLastName`,`qbCellPhone`,`qbEmail`,`qbClass`,`qbCustomerTitle`,`creditStatus`,`siteId`,`legacy_A100`,`revisedBy`,`customerSince`,`firstOrderDate`,`firstPaymentDate`,`firstContactDate`,`firstStatementDate`,`historyStartDate`,`lastOrderDate`,`lastPaymentDate`,`lastContactDate`,`lastStatementDate`,`firstInvoiceDate`,`lastInvoiceDate`,`arTicklerDate`,`agingDate`,`paymentPromiseDate`,`isTaxable`,`isFinanceCharge`,`isBillable`,`paymentPromiseAmount`,`financeChargeDaysLimit`,`currentDue`,`balance3160Days`,`balance6190Days`,`balance91120Days`,`balance121150Days`,`balance151180Days`,`balance181210Days`,`balance211240Days`,`balance241Days`,`newFinanceCharge`,`unpaidFinanceCharges`,`onAccount`,`ytdFinanceCharge`,`lyFinanceCharge`,`balanceDue`,`creditLimit`,`highCreditBalance`,`oldInvoiceDaysAllow`,`backlogDollars`,`daysSinceLastWo`,`isDisplayBilltoNotes`,`isDoubleCover`,`isReworkOk`,`isCertify`,`amountOfLastOrder`,`amountOfLastInvoice`,`amountOfLastPayment`,`amountOfLastStatement`,`amountOfLastContact`,`turnaroundDays`,`over90Days`,`percentOver90`,`over120Days`,`over120Percent`,`quotesGoodForDays`,`retentionYears`,`quantityThreshold`,`isPrintPriceOnPS`,`isPrintInvoiceDetail`,`freeExpedites`,`salesToday`,`salesPtd`,`salesQtd`,`salesYtd`,`salesLy`,`expeditesUsed`,`isBillForRework`,`prospect`,`customer`,`formerCustomer`,`isContractReview`,`isPriceReview`,`isInspectionSheet`,`isFinalInspection`,`isReceivingInspection`,`isDetailJobCard`,`isPrintResultsForm`,`isActive`,`isInActive`,`isVoid`,`isReview`,`isSchedule`,`isNadcap`,`isHandleWithCare`,`isNoFod`,`paymentsToday`,`paymentsPeriodToDate`,`paymentsQuarterToDate`,`paymentsYearToDate`,`paymentsLastYear`,`wasteTreatmentPercent`,`isCreditApplicationSigned`,`isSendPartialCerts`,`certificationCopies`,`isOutsideVendorApprovalRequired`,`isWorkOrdersForPoPricedSeparately`,`isSendPriceConfirmation`,`creditsToday`,`creditsPeriodToDate`,`creditsQuarterToDate`,`creditsYearToDate`,`creditsLastYear`,`isCreateOrderForEachOpItem`,`customerInvoiceMinimum`,`isIgnoreMinimumsByDefault`,`isItemizedQuote`,`isOneInvoiceForAWorkOrder`,`isOneInvoiceForAPurchaseOrder`,`quoteFollowUpDays`,`isControlIdApplies`,`isPrintBarcodeOnInvoice`,`isControlledUnclassifiedInformation`,`isQuoteShowsNonSurchargeSubtotal`,`isLotControl`,`isSkipQualityReview`,`isSkipContractReview`,`isGroupedInvoice`,`isDoNotEtch`,`isBatchInvoice`,`isCertificationSignOff`,`isRequireThickness`,`ignorePartsQuotedForDays`,`isHideWasteTreatment`,`isDisplayMrb`,`isSurchargeSet`,`isNoPriceOk`,`isAllowWoItemList`,`isQualityHold`,`isCreditHold`,`isOrderEntryHold`,`isShippingHold`,`isAutoCreditHold`,`isSendTerms`,`isPoRequired`,`isInvoice`,`isStatements`,`isIncreasePrices`,`isChargeForCerts`,`minimumBilling`,`isSalesCommission`,`isSalesTerritorySplit`,`isCountAtReceiving`,`isCountAtShipping`,`htSampleSize`,`zincSampleSize`,`isSendSamples`,`isSendMounts`,`isDefaultDefectsAtOe`,`surchargeEffectiveDate`,`creditHoldDate`,`priceIncreaseEffectiveDate`,`isExecutePriceIncrease`,`isChangeTechniquePrices`,`isReturnScrapToCustomer`,`isReturnScrapToManufacturer`,`isDisposeOfScrap`,`isIncreaseForProductCode`,`isRollBackThePrices`,`statementDays`,`holdDays`,`unitPriceChangeValue`,`minimumPriceChangeValue`,`poMinimumPriceChangeValue`,`isPackCharge`,`isUnpackCharge`,`isAutoSendAsnEmail`,`isIncludeAsnAttachment`,`boxesPerPallet`,`quantityPerBox`,`lbsPerPallet`,`priceVarianceAllowance`,`unpostedAppliedCredits`,`isFuelSurcharge`,`isEnergyCharge`,`isWasteTreatment`,`isMetalSurcharge`,`isBoxCharge`,`isPackageCharge`,`minimumLot1`,`minimumLot2`,`minimumLot3`,`isChangeUnitPricePercent`,`isChangeUnitPriceAdjust`,`isChangeMinimumPercent`,`isChangeMinimumAdjust`,`isChangePoMinimumPercent`,`isChangePoMinimumAdjust`,`isOneInvoicePerEmail`,`isBillPartialShipments`,`isBillMultipleCerts`,`isShowExpediteOnInvoice`,`isIgnoreDuplicatePos`,`isEmailCertifications`,`isChangeUnitPriceSet`,`isChangeMinimumSet`,`isChangePoMinimumSet`,`isBluePrintsRequired`,`qtyDiscrepancyAllowance`,`isInvoiceSubtotals`,`isEmailInvoices`,`isRollSurchargesForward`,`isPrintInvoices`,`invoicePercentAllow`,`isOePriceCheck`,`totalPartPlans`,`activePartPlans`,`plansNeverRun`,`oldPartPlans`,`fuelCharge`,`boxCharge`,`certCharge`,`deliveryChargeAmount`,`isDeliveryCharge`,`openInvoiceDays`,`openInvoices`,`openInvoicesAverageAge`,`averagePayDays`,`invoicesYtdPlusLastyear`,`averageInvoiceAmount`,`highestInvoiceAmount`,`highestOpenBalance`,`highestOpenInvoice`,`isHidden`,`isSelectTick`,`isSelectFlag`,`revisedTime`,`revisedDate`,`priceChangedDate` FROM `arCustomerBillto` WHERE `customerId`=? AND `customerBilltoId`=?")){
   p.setString(1,customerId);
   p.setString(2,customerBilltoId);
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
  try(java.sql.PreparedStatement p=db.prepareStatement("UPDATE `arCustomerBillto` SET "+sets+" WHERE `customerId`=? AND `customerBilltoId`=?")){
   int i=1;for(String n:changed)p.setObject(i++,values.get(n));
   if(values.get("customerId")==null || values.get("customerId").toString().trim().isEmpty())throw new IllegalStateException("Incomplete logical key");
   p.setObject(i++,values.get("customerId"));
   if(values.get("customerBilltoId")==null || values.get("customerBilltoId").toString().trim().isEmpty())throw new IllegalStateException("Incomplete logical key");
   p.setObject(i++,values.get("customerBilltoId"));
   int count=p.executeUpdate();if(count!=1)throw new java.sql.SQLException("Expected one updated row; caller must roll back transaction");
   dirty.clear();return count;
  }
 }
}
