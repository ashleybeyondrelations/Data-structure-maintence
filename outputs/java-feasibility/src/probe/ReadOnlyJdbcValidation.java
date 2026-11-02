package probe;
import java.sql.*;import java.io.*;import java.util.*;
/** Reads existing Bill To rows only. Credentials arrive over stdin and are never printed. */
public final class ReadOnlyJdbcValidation {
 public static void main(String[] args)throws Exception {
  BufferedReader in=new BufferedReader(new InputStreamReader(System.in));String url=in.readLine(),user=in.readLine(),password=in.readLine();
  try(Connection db=DriverManager.getConnection(url,user,password)){
   db.setReadOnly(true);db.setAutoCommit(false);int rows=0,properties=0;
   try(PreparedStatement keys=db.prepareStatement("SELECT `customerId`,`customerBilltoId` FROM `arCustomerBillto` ORDER BY `customerId`,`customerBilltoId` LIMIT 3");ResultSet rs=keys.executeQuery()){
    while(rs.next()){
     String a=rs.getString(1),b=rs.getString(2);beanAR2011 row=beanAR2011.read(db,a,b);
     if(row==null||!Objects.equals(a,row.getCustomerId())||!Objects.equals(b,row.getCustomerBilltoId()))throw new AssertionError("Composite-key hydration mismatch");
     if(row.snapshot().size()!=322)throw new AssertionError("Incomplete column hydration");
     properties+=row.snapshot().size();rows++;
    }
   }
   db.rollback();if(rows==0)throw new AssertionError("No sample rows");
   System.out.println("PASS read-only native JDBC: "+rows+" existing Bill To rows / "+properties+" property values hydrated; composite keys matched; transaction rolled back; no writes issued.");
  }
 }
}
