package com.giplait.inventory.infrastructure.persistence.connection;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gestionnaire de connexion à la base de données.
 * Version simple avec Singleton pattern.
 */
public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/giplait_saida?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static Connection connection = null;

    /**
     * Obtient une connexion unique (Singleton)
     */
    public static Connection getConnection() {
        if (connection == null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✅ Connexion DB établie");
            } catch (ClassNotFoundException e) {
                System.err.println("❌ Driver MySQL non trouvé");
                e.printStackTrace();
            } catch (SQLException e) {
                System.err.println("❌ Erreur de connexion");
                e.printStackTrace();
            }
        }
        return connection;
    }

    /**
     * Ferme la connexion
     */
    public static void close() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("Connexion DB fermée");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Teste la connexion
     */
    public static boolean testConnection() {
        try {
            return getConnection() != null && !getConnection().isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
