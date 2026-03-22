package com.dio.board.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Simple connection factory for the H2 embedded database.
 * Uses a file-based database so data persists between runs.
 */
public final class DatabaseConfig {

    private static final String URL      = "jdbc:h2:./board-data;DB_CLOSE_DELAY=-1";
    private static final String USER     = "sa";
    private static final String PASSWORD = "";

    private DatabaseConfig() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Returns the JDBC URL (useful for Liquibase setup). */
    public static String getUrl()      { return URL; }
    public static String getUser()     { return USER; }
    public static String getPassword() { return PASSWORD; }
}
