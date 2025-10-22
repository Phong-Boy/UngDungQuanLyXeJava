package parking_lot;


import java.sql.*;  

public class Conn{
    Connection c;
    Statement s;
    public Conn(){  
        try{  
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");  
            c =DriverManager.getConnection("jdbc:sqlserver://localhost:1433;databaseName=ParkingLot;encrypt=true;trustServerCertificate=true;user=sa;password=123"); 
            
            s =c.createStatement();  
            
           
        }catch(Exception e){ 
            System.out.println(e);
        }  
    }  
    
    public Connection getConnection() {
        return c;
    }
}  

