package probe;
/** Generated from native metadata; isolated JDBC feasibility target, not a BrBean replacement. */
public final class beanAZ1794 {
 public static final String SQL_TABLE="studioStockDemo";
 private final java.util.Map<String,Object> values=new java.util.LinkedHashMap<>();
 private final java.util.Set<String> dirty=new java.util.LinkedHashSet<>();
 private boolean loaded;
 /** AZ1794C000: varchar(12); nullable=false. */
 public String getStockCode() { return (String)values.get("stockCode"); }
 public void setStockCode(String value) { set("stockCode",value); }
 /** AZ1794A001: varchar(80); nullable=true. */
 public String getItemDescription() { return (String)values.get("itemDescription"); }
 public void setItemDescription(String value) { set("itemDescription",value); }
 /** AZ1794A002: text; nullable=true. */
 public String getNotes() { return (String)values.get("notes"); }
 public void setNotes(String value) { set("notes",value); }
 /** AZ1794N001: decimal(10,2); nullable=true. */
 public java.math.BigDecimal getQuantity() { return (java.math.BigDecimal)values.get("quantity"); }
 public void setQuantity(java.math.BigDecimal value) { set("quantity",value); }
 public Object get(String column){return values.get(column);}
 public java.util.Map<String,Object> snapshot(){return java.util.Collections.unmodifiableMap(new java.util.LinkedHashMap<>(values));}
 public void set(String column,Object value){
  switch(column){
   case "stockCode": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for stockCode");if(loaded && !java.util.Objects.equals(values.get(column),value))throw new IllegalStateException("Loaded keys are immutable");if(value==null)throw new IllegalArgumentException("Required column");if(value!=null && ((String)value).length()>12)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "itemDescription": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for itemDescription");if(value!=null && ((String)value).length()>80)throw new IllegalArgumentException("Text exceeds SQL length"); break;
   case "notes": if(value!=null && !(value instanceof String))throw new IllegalArgumentException("Wrong Java type for notes"); break;
   case "quantity": if(value!=null && !(value instanceof java.math.BigDecimal))throw new IllegalArgumentException("Wrong Java type for quantity"); break;
   default:throw new IllegalArgumentException("Unknown SQL column: "+column);
  }
  values.put(column,value);dirty.add(column);
 }
 public static beanAZ1794 from(java.sql.ResultSet rs)throws java.sql.SQLException {
  beanAZ1794 bean=new beanAZ1794();
  bean.values.put("stockCode",rs.getString("stockCode"));
  bean.values.put("itemDescription",rs.getString("itemDescription"));
  bean.values.put("notes",rs.getString("notes"));
  bean.values.put("quantity",rs.getBigDecimal("quantity"));
  bean.loaded=true;return bean;
 }
 public static beanAZ1794 read(java.sql.Connection db,String stockCode)throws java.sql.SQLException {
  try(java.sql.PreparedStatement p=db.prepareStatement("SELECT `stockCode`,`itemDescription`,`notes`,`quantity` FROM `studioStockDemo` WHERE `stockCode`=?")){
   p.setString(1,stockCode);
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
  try(java.sql.PreparedStatement p=db.prepareStatement("UPDATE `studioStockDemo` SET "+sets+" WHERE `stockCode`=?")){
   int i=1;for(String n:changed)p.setObject(i++,values.get(n));
   if(values.get("stockCode")==null || values.get("stockCode").toString().trim().isEmpty())throw new IllegalStateException("Incomplete logical key");
   p.setObject(i++,values.get("stockCode"));
   int count=p.executeUpdate();if(count!=1)throw new java.sql.SQLException("Expected one updated row; caller must roll back transaction");
   dirty.clear();return count;
  }
 }
}
