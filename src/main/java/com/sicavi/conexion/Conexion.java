package com.sicavi.conexion;

import java.sql.Connection;
import java.sql.DriverManager;

public class Conexion {
    
    private static final String URL = "jdbc:mysql://localhost:3306/SicaviEnrolamiento?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root"; 
    
    // Nivel Empresarial: Lee la contraseña de la memoria volátil de la terminal
    private static final String PASSWORD = System.getenv("MYSQL_SICAVI_PASS"); 

    public static Connection getConexion() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            System.err.println("Error de conexión a BD: " + e.getMessage());
        }
        return con;
    }
}