/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBUtil {

    private static final String DB_URL = "jdbc:sqlite:suki.db";
    private static Connection connection;

    public static synchronized Connection getConnection() {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(DB_URL);
                enableForeignKeys(connection);
                initSchema();
            } catch (SQLException e) {
                throw new RuntimeException("Failed to initialize database", e);
            }
        }
        return connection;
    }

    private static void enableForeignKeys(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
    }

    private static void initSchema() {
        try (InputStream is = DBUtil.class.getResourceAsStream("/schema.sql")) {
            if (is == null) throw new RuntimeException("schema.sql not found on classpath");
            String schemaSql = new String(is.readAllBytes());

            try (Statement stmt = connection.createStatement()) {
                for (String single : schemaSql.split(";")) {
                    if (!single.trim().isEmpty()) {
                        stmt.execute(single);
                    }
                }
            }
        } catch (IOException | SQLException e) {
            throw new RuntimeException("Failed to init schema", e);
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}