package conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class conexion {
//MODIFICACION CONNECTIONS STRING
 
  //  private static final String HOST = "db.rhgpijkfhzeuofyvrjyz.supabase.co";
//private static final String PORT = "5432";
//private static final String DB   = "postgres";
//private static final String USER = "postgres";
//private static final String PASS = "Eduardo90)012222";
//private static final String URL = "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DB + "?sslmode=require"; 
    private static final String HOST = "aws-0-us-east-2.pooler.supabase.com";
    private static final String PORT = "5432";
    private static final String DB = "postgres";
    private static final String USER = "postgres.rhgpijkfhzeuofyvrjyz";
    private static final String PASS = "Eduardo90)012222";

    private static final String URL = "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DB + "?sslmode=require";

    public static Connection getConexion() {
        Connection con = null;
        try {
            Class.forName("org.postgresql.Driver");
            con = DriverManager.getConnection(URL, USER, PASS);
        } catch (ClassNotFoundException e) {
            System.err.println("Error: Driver PostgreSQL no encontrado: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Error al conectar a Supabase: " + e.getMessage());
        }
        return con;
    
    }
       public static void main(String[] args) {
        Connection test = getConexion();
        if (test != null) {
            System.out.println("¡CONEXIÓN EXITOSA CON SUPABASE!");
            try { test.close(); } catch (SQLException ignored) {}
        } else {
            System.out.println("LA CONEXIÓN SIGUE FALLANDO (Revisa el error rojo arriba)");
        }
    }
}   