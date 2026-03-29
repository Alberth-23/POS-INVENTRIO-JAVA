package com.pos.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Cambiamos el puerto por defecto a 5432 y el prefijo a jdbc:postgresql://
    private static final String URL = "jdbc:postgresql://localhost:5432/pos_inventario";
    private static final String USER = "pos_user"; // Usuario por defecto de PostgreSQL
    private static final String PASSWORD = "123456";
    
    private static Connection connection = null;

    private DatabaseConnection() {}

    public static Connection getConnection() {
        if (connection == null) {
            try {
                // Nuevo driver para PostgreSQL
                Class.forName("org.postgresql.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Base de datos conectada exitosamente a PostgreSQL.");
            } catch (ClassNotFoundException e) {
                System.err.println("Error: Driver PostgreSQL no encontrado.");
                e.printStackTrace();
            } catch (SQLException e) {
                System.err.println("Error de conexión a la base de datos.");
                e.printStackTrace();
            }
        }
        return connection;
    }
}
