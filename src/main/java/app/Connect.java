package app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


public class Connect implements AutoCloseable {

    public static final String DB_FILE = "portfolio.db";
    private static final String DEFAULT_URL = "jdbc:sqlite:" + DB_FILE;

    private final Connection conn;


    public Connect() throws SQLException {
        this(DEFAULT_URL);
    }


    public Connect(String url) throws SQLException {
        this.conn = DriverManager.getConnection(url);
      
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
    }

    public Connection getConnection() {
        return conn;
    }

    @Override
    public void close() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException ex) {
            System.err.println("Грешка при затваряне на връзката: " + ex.getMessage());
        }
    }
}
