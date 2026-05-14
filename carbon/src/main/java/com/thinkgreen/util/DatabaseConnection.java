package com.thinkgreen.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton qui gère la connexion JDBC à la base thinkgreen_carbon.
 * Modifier DB_URL / USER / PASS selon votre environnement.
 */
public class DatabaseConnection {

    private static final String DB_URL  = "jdbc:mysql://localhost:3306/thinkgreen_carbon?useSSL=false&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";

    private static Connection instance;

    private DatabaseConnection() {}

    public static Connection getInstance() {
        try {
            if (instance == null || instance.isClosed()) {
                instance = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
                instance.setAutoCommit(true); 
            }
        } catch (SQLException e) {
            throw new RuntimeException("Impossible de se connecter à la base de données : " + e.getMessage(), e);
        }
        return instance;
    }
}
