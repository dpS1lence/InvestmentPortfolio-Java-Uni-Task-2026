package app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Държи една отворена връзка към базата данни.
 *
 * Обектът се създава веднъж, при стартиране на приложението (виж main()
 * в LoginForm), и се подава на всички repository класове. Класът НЕ
 * съдържа SQL заявки — заявките се пишат в repository класовете.
 *
 * Ако връзката не може да се отвори, конструкторът хвърля SQLException.
 * Щом обект от Connect съществува, връзката е валидна.
 */
public class Connect implements AutoCloseable {

    /**
     * Относителен път! Файлът portfolio.db се търси в папката, от която е
     * стартирано приложението (главната папка на проекта). Никога НЕ пишете
     * пълен път от вида D:/Desktop/portfolio.db — на друга машина няма да работи.
     */
    public static final String DB_FILE = "portfolio.db";
    private static final String DEFAULT_URL = "jdbc:sqlite:" + DB_FILE;

    private final Connection conn;

    /**
     * Отваря връзка към portfolio.db в папката на проекта.
     *
     * @throws SQLException ако няма драйвер за SQLite или връзката не може да се отвори
     */
    public Connect() throws SQLException {
        this(DEFAULT_URL);
    }

    /**
     * Отваря връзка по подаден connection string.
     *
     * @param url connection string, например "jdbc:sqlite:portfolio.db"
     * @throws SQLException ако връзката не може да се осъществи
     */
    public Connect(String url) throws SQLException {
        this.conn = DriverManager.getConnection(url);
        // SQLite по подразбиране НЕ проверява FOREIGN KEY ограниченията.
        // Включваме ги, за да не може да има сделка към несъществуващ актив.
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }
    }

    /**
     * @return отворената връзка; никога не е null
     */
    public Connection getConnection() {
        return conn;
    }

    /**
     * Затваря връзката. Извиква се веднъж, при спиране на приложението,
     * а не при затваряне на всяка отделна форма.
     */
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
