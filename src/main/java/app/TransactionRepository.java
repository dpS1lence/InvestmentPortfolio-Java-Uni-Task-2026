package app;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {
    private final Connection conn;

    public TransactionRepository(Connect db) {
        conn = db.getConnection();
    }

    public List<Transaction> loadByUser(int userId) throws SQLException {
        return loadByUserFiltered(userId, null, null);
    }

    public List<Transaction> loadByUserFiltered(int userId, String type, String symbol) throws SQLException {
        String sql = """
            SELECT T.TRANSACTIONID, T.USERID, T.ASSETID,
                   A.SYMBOL AS ASSETSYMBOL, A.NAME AS ASSETNAME, A.CURRENCY,
                   T.TYPE, T.QUANTITY, T.PRICE, T.FEE, T.TRADEDATE, T.NOTE
            FROM TRANSACTIONS T
            JOIN ASSETS A ON T.ASSETID = A.ASSETID
            WHERE T.USERID = ?
              AND (? IS NULL OR T.TYPE = ?)
              AND (? IS NULL OR UPPER(A.SYMBOL) LIKE UPPER(?))
            ORDER BY T.TRADEDATE DESC, T.TRANSACTIONID DESC
        """;
        String symbolPattern = null;
        if (symbol != null && !symbol.trim().isEmpty()) {
            symbolPattern = "%" + symbol.trim() + "%";
        }
        List<Transaction> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, type);
            stmt.setString(3, type);
            stmt.setString(4, symbolPattern);
            stmt.setString(5, symbolPattern);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(readTransaction(rs));
                }
            }
        }
        return result;
    }

    public int insert(Transaction t) throws SQLException {
        String sql = """
            INSERT INTO TRANSACTIONS (USERID, ASSETID, TYPE, QUANTITY, PRICE, FEE, TRADEDATE, NOTE)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, t.getUserId());
            stmt.setInt(2, t.getAssetId());
            stmt.setString(3, t.getType());
            stmt.setDouble(4, t.getQuantity());
            stmt.setDouble(5, t.getPrice());
            stmt.setDouble(6, t.getFee());
            stmt.setString(7, t.getTradeDate());
            stmt.setString(8, t.getNote());
            return stmt.executeUpdate();
        }
    }

    public int update(Transaction t) throws SQLException {
        String sql = """
            UPDATE TRANSACTIONS
            SET ASSETID = ?, TYPE = ?, QUANTITY = ?, PRICE = ?, FEE = ?, TRADEDATE = ?, NOTE = ?
            WHERE TRANSACTIONID = ?
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, t.getAssetId());
            stmt.setString(2, t.getType());
            stmt.setDouble(3, t.getQuantity());
            stmt.setDouble(4, t.getPrice());
            stmt.setDouble(5, t.getFee());
            stmt.setString(6, t.getTradeDate());
            stmt.setString(7, t.getNote());
            stmt.setInt(8, t.getId());
            return stmt.executeUpdate();
        }
    }

    public int delete(int id) throws SQLException {
        String sql = """
            DELETE FROM TRANSACTIONS
            WHERE TRANSACTIONID = ?
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate();
        }
    }

    private Transaction readTransaction(ResultSet rs) throws SQLException {
        return new Transaction(
                rs.getInt("TransactionID"),
                rs.getInt("UserID"),
                rs.getInt("AssetID"),
                rs.getString("AssetSymbol"),
                rs.getString("AssetName"),
                rs.getString("Currency"),
                rs.getString("Type"),
                rs.getDouble("Quantity"),
                rs.getDouble("Price"),
                rs.getDouble("Fee"),
                rs.getString("TradeDate"),
                rs.getString("Note")
        );
    }
}
