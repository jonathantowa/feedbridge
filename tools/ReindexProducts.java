import java.sql.*;
import java.nio.file.*;
import java.io.*;
import java.util.*;

/** One-time Oracle data migration. All data changes commit together. */
public class ReindexProducts {
  static final String[][] REFS={{"PRODUCT_SUBSTITUTES","PRODUCT_ID"},{"PRODUCT_SUBSTITUTES","SUBSTITUTE_PRODUCT_ID"},{"FARM_FEED_PROFILES","PRODUCT_ID"},{"FARM_DAILY_CONSUMPTIONS","PRODUCT_ID"},{"SUPPLIER_PRODUCTS","PRODUCT_ID"},{"LOTS","PRODUCT_ID"},{"ORDER_ITEMS","PRODUCT_ID"},{"FORECAST_CONFIGS","PRODUCT_ID"}};
  static long scalar(Connection c,String sql)throws Exception{try(var s=c.createStatement();var r=s.executeQuery(sql)){r.next();return r.getLong(1);}}
  static void run(Connection c,String sql)throws Exception{try(var s=c.createStatement()){s.executeUpdate(sql);}}
  public static void main(String[] args)throws Exception{
    try(var c=DriverManager.getConnection(System.getenv("FEED_MIGRATION_URL"),System.getenv("FEED_MIGRATION_USER"),System.getenv("FEED_MIGRATION_PASSWORD"))){
      c.setAutoCommit(false);
      try{
        for(String table:new String[]{"PRODUCTS","SUPPLIER_PRODUCTS","FARM_FEED_PROFILES","FARM_DAILY_CONSUMPTIONS","PRODUCT_SUBSTITUTES","LOTS","ORDER_ITEMS","FORECAST_CONFIGS"})run(c,"LOCK TABLE "+table+" IN EXCLUSIVE MODE NOWAIT");
        if(scalar(c,"select count(*) from products")!=36||scalar(c,"select count(*) from products where product_id between 10 and 36")!=27)throw new Exception("Unexpected product set; migration aborted");
        if(scalar(c,"select count(*) from supplier_products")!=9)throw new Exception("Unexpected supplier mappings");
        for(var ref:REFS)if(!ref[0].equals("SUPPLIER_PRODUCTS")&&scalar(c,"select count(*) from "+ref[0]+" where "+ref[1]+" between 1 and 9")!=0)throw new Exception("Old products still referenced: "+ref[0]);
        var backup=new LinkedHashMap<String,List<List<Object>>>();
        for(String table:new String[]{"PRODUCTS","SUPPLIER_PRODUCTS","FARM_FEED_PROFILES","FARM_DAILY_CONSUMPTIONS","PRODUCT_SUBSTITUTES","LOTS","ORDER_ITEMS","FORECAST_CONFIGS"}){
          var rows=new ArrayList<List<Object>>();try(var s=c.createStatement();var r=s.executeQuery("select * from "+table)){var header=new ArrayList<Object>();for(int i=1;i<=r.getMetaData().getColumnCount();i++)header.add(r.getMetaData().getColumnName(i));rows.add(header);while(r.next()){var row=new ArrayList<Object>();for(int i=1;i<=header.size();i++){Object v=r.getObject(i);if(v!=null&&!(v instanceof Serializable))throw new Exception("Unsupported backup value");row.add(v);}rows.add(row);}}backup.put(table,rows);
        }
        Path dir=Path.of("backups","product-reindex-"+System.currentTimeMillis());Files.createDirectories(dir);
        try(var out=new ObjectOutputStream(Files.newOutputStream(dir.resolve("before.ser")))){out.writeObject(backup);}
        var productRows=backup.get("PRODUCTS");var columns=productRows.get(0);String names=String.join(",",columns.stream().map(Object::toString).toList());String marks=String.join(",",Collections.nCopies(columns.size(),"?"));
        var kept=productRows.subList(1,productRows.size()).stream().filter(r->((Number)r.get(0)).longValue()>=10).toList();
        try(var insert=c.prepareStatement("insert into products ("+names+") values ("+marks+")")){
          for(var row:kept){for(int i=0;i<row.size();i++)insert.setObject(i+1,i==0?((Number)row.get(0)).longValue()+1000:i==2?"MIG-"+row.get(0):row.get(i));insert.executeUpdate();}
          run(c,"delete from supplier_products");
          for(var ref:REFS)run(c,"update "+ref[0]+" set "+ref[1]+"="+ref[1]+"+1000 where "+ref[1]+" between 10 and 36");
          run(c,"delete from products where product_id between 1 and 36");
          for(var row:kept){for(int i=0;i<row.size();i++)insert.setObject(i+1,i==0?((Number)row.get(0)).longValue()-9:row.get(i));insert.executeUpdate();}
          for(var ref:REFS)run(c,"update "+ref[0]+" set "+ref[1]+"="+ref[1]+"-1009 where "+ref[1]+" between 1010 and 1036");
          run(c,"delete from products where product_id between 1010 and 1036");
        }
        run(c,"insert into supplier_products (supplier_id,product_id,lead_time_days,is_active) select s.supplier_id,p.product_id,2+mod(p.product_id+s.supplier_id,4),'Y' from suppliers s join products p on p.business_id=s.business_id where s.is_active='Y'");
        if(scalar(c,"select count(*) from products")!=27||scalar(c,"select min(product_id) from products")!=1||scalar(c,"select max(product_id) from products")!=27)throw new Exception("Product validation failed");
        if(scalar(c,"select count(*) from supplier_products")!=54)throw new Exception("Supplier validation failed");
        if(scalar(c,"select count(*) from supplier_products sp join suppliers s on s.supplier_id=sp.supplier_id join products p on p.product_id=sp.product_id where s.business_id<>p.business_id")!=0)throw new Exception("Business mismatch");
        for(String table:new String[]{"FARM_FEED_PROFILES","FARM_DAILY_CONSUMPTIONS"})if(scalar(c,"select count(*) from "+table)!=backup.get(table).size()-1)throw new Exception("Row count changed: "+table);
        c.commit();System.out.println("COMMITTED: products=27; supplier_products=54; backup="+dir.toAbsolutePath());
      }catch(Exception e){c.rollback();throw e;}
    }
  }
}
