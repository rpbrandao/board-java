package com.dio.board;

import com.dio.board.repository.BoardRepository;
import com.dio.board.repository.DatabaseConfig;
import com.dio.board.service.BoardService;
import com.dio.board.ui.BoardMenu;
import liquibase.Liquibase;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;

import java.sql.Connection;

/**
 * Application entry point.
 * 1. Runs Liquibase migrations to set up / update the schema.
 * 2. Starts the terminal menu.
 */
public class Main {

    public static void main(String[] args) {
        try {
            runMigrations();
        } catch (Exception e) {
            System.err.println("Database migration failed: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }

        var repository = new BoardRepository();
        var service    = new BoardService(repository);
        var menu       = new BoardMenu(service);
        menu.run();
    }

    private static void runMigrations() throws Exception {
        try (Connection conn = DatabaseConfig.getConnection()) {
            var database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(conn));
            try (Liquibase liquibase = new Liquibase(
                    "db/changelog/db.changelog-master.xml",
                    new ClassLoaderResourceAccessor(),
                    database)) {
                liquibase.update("");
            }
        }
    }
}
