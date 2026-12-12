package com.library.db;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Opens the SQLite database and makes sure the schema exists. */
public class DatabaseConnection {

    private static final String DB_URL = "jdbc:sqlite:library.db";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");   // SQLite needs this per connection
        }
        return conn;
    }

    /** Runs sql/schema.sql and, on a fresh database, sql/sample_data.sql. */
    public static void initialize() throws SQLException, IOException {
        try (Connection conn = getConnection()) {
            runScript(conn, Path.of("sql", "schema.sql"));

            try (Statement st = conn.createStatement();
                 var rs = st.executeQuery("SELECT COUNT(*) FROM books")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    runScript(conn, Path.of("sql", "sample_data.sql"));
                    System.out.println("Fresh database created with sample data.");
                }
            }
        }
    }

    private static void runScript(Connection conn, Path file) throws IOException, SQLException {
        if (!Files.exists(file)) {
            throw new IOException("Cannot find " + file + " - run the program from the project root folder.");
        }
        // Remove comment lines, then split on ';'
        StringBuilder sb = new StringBuilder();
        for (String line : Files.readAllLines(file)) {
            if (!line.trim().startsWith("--")) sb.append(line).append('\n');
        }
        try (Statement st = conn.createStatement()) {
            for (String stmt : sb.toString().split(";")) {
                if (!stmt.trim().isEmpty()) st.execute(stmt);
            }
        }
    }
}
