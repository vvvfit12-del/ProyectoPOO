package poobarcos.clases;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.TimeZone;

public class ConexionBD {

    private static final String URL = "jdbc:mysql://localhost:3306/poobarcos?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone="
            + TimeZone.getDefault().getID();
    private static final String USUARIO = "root";
    private static final String CONTRASENA = "sierra117";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
        }
    }

    private ConexionBD() {
    }

    public static Connection getConexion() {
        try {
            return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
        } catch (SQLException e) {
            return null;
        }
    }

    public static boolean probarConexion() {
        Connection con = getConexion();
        if (con != null) {
            try {
                con.close();
            } catch (SQLException ignored) {
            }
            return true;
        }
        return false;
    }
}
