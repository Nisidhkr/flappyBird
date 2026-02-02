package com.flappybird.config;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;
import java.util.logging.Logger;

public final class DBConfig {

    private static final Logger LOGGER =
            Logger.getLogger(DBConfig.class.getName());

    private static volatile boolean tablesInitialized = false;
    private static volatile Boolean dbAvailable = null;

    /* =========================
       Environment configuration
       ========================= */

    private static final String DB_HOST =
            System.getenv().getOrDefault("DB_HOST", "localhost");

    private static final String DB_PORT =
            System.getenv().getOrDefault("DB_PORT", "3306");

    private static final String DB_NAME =
            System.getenv().getOrDefault("DB_NAME", "flappybird");

    private static final String DB_USER =
            System.getenv().getOrDefault("DB_USER", "root");

    private static final String DB_PASSWORD =
            System.getenv().getOrDefault("DB_PASSWORD", "root");

    private static final String JDBC_URL =
            "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME +
            "?useSSL=false&allowPublicKeyRetrieval=true" +
            "&serverTimezone=UTC&createDatabaseIfNotExist=true";

    private DBConfig() {
        throw new UnsupportedOperationException("Utility class");
    }

    /* =========================
       Public API
       ========================= */

    /**
     * Get a JDBC connection.
     * Tables are initialized lazily on first success.
     */
    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(
                JDBC_URL, DB_USER, DB_PASSWORD
        );

        if (!tablesInitialized) {
            initializeTablesSafely(conn);
        }

        dbAvailable = true;
        return conn;
    }

    /**
     * Lightweight DB health check.
     * Never throws.
     */
    public static boolean isDatabaseAvailable() {

        if (Boolean.TRUE.equals(dbAvailable)) {
            return true;
        }

        try (Connection conn = DriverManager.getConnection(
                JDBC_URL, DB_USER, DB_PASSWORD)) {

            initializeTablesSafely(conn);
            dbAvailable = true;
            return true;

        } catch (SQLException e) {
            dbAvailable = false;
            LOGGER.warning(
                    "Database unavailable (" + DB_HOST + ":" + DB_PORT +
                    "/" + DB_NAME + "): " + e.getMessage()
            );
            return false;
        }
    }

    public static void resetConnectionStatus() {
        dbAvailable = null;
        tablesInitialized = false;
    }

    public static void testConnectionOnStartup() {
        LOGGER.info("Checking database connection...");
        if (isDatabaseAvailable()) {
            LOGGER.info("✓ Database ready");
        } else {
            LOGGER.warning("✗ Database down. Game will run without persistence.");
        }
    }

    /* =========================
       Internal helpers
       ========================= */

    /**
     * Initialize tables safely.
     * NEVER throws – game must continue even if DB setup fails.
     */
    private static void initializeTablesSafely(Connection conn) {
        try {
            if (!checkTablesExist(conn)) {
                createTables(conn);
                LOGGER.info("Database tables created.");
            }
            tablesInitialized = true;
        } catch (SQLException e) {
            LOGGER.warning("Table initialization failed: " + e.getMessage());
        }
    }

    private static boolean checkTablesExist(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {

            try {
                stmt.executeQuery("SELECT 1 FROM players LIMIT 1");
            } catch (SQLException e) {
                return false;
            }

            try {
                stmt.executeQuery("SELECT 1 FROM scores LIMIT 1");
            } catch (SQLException e) {
                return false;
            }

            return true;
        }
    }

    private static void createTables(Connection conn) throws SQLException {
        String schema = loadSchema();

        if (schema == null || schema.isBlank()) {
            createTablesDirectly(conn);
            return;
        }

        try (Statement stmt = conn.createStatement()) {
            for (String sql : schema.split(";")) {
                sql = sql.trim();
                if (!sql.isEmpty() && !sql.startsWith("--")) {
                    try {
                        stmt.execute(sql);
                    } catch (SQLException e) {
                        if (!e.getMessage().toLowerCase().contains("exists")) {
                            LOGGER.warning("SQL warning: " + e.getMessage());
                        }
                    }
                }
            }
        }
    }

    private static void createTablesDirectly(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS players (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    name VARCHAR(100) NOT NULL UNIQUE,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS scores (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    player_name VARCHAR(100) NOT NULL,
                    score INT NOT NULL,
                    difficulty VARCHAR(20) NOT NULL,
                    played_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    INDEX idx_score (score DESC),
                    INDEX idx_player (player_name)
                ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
            """);

            LOGGER.info("Tables verified.");
        }
    }

    private static String loadSchema() {
        try (InputStream is =
                     DBConfig.class.getResourceAsStream("/schema.sql")) {

            if (is == null) {
                return null;
            }

            try (Scanner scanner =
                         new Scanner(is, StandardCharsets.UTF_8)) {
                return scanner.useDelimiter("\\A").hasNext()
                        ? scanner.next()
                        : null;
            }

        } catch (Exception e) {
            LOGGER.warning("schema.sql not loaded: " + e.getMessage());
            return null;
        }
    }
}
