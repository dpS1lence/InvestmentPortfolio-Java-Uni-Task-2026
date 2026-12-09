package app;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AssetRepository {
    private final Connection conn;

    public AssetRepository(Connect db) {
        conn = db.getConnection();
    }

    public List<Asset> loadAll() throws SQLException {
        String sql = """
            SELECT A.ASSETID, A.SYMBOL, A.NAME, T.NAME AS TYPENAME,
                   A.CURRENCY, A.CURRENTPRICE, A.PRICEUPDATED
            FROM ASSETS A
            JOIN ASSETTYPES T ON A.TYPEID = T.TYPEID
            ORDER BY A.SYMBOL ASC
        """;
        List<Asset> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(readAsset(rs));
            }
        }
        return result;
    }

    public List<String> loadTypes() throws SQLException {
        String sql = """
            SELECT NAME FROM ASSETTYPES
            ORDER BY NAME ASC
        """;
        List<String> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                result.add(rs.getString("name"));
            }
        }
        return result;
    }

    public List<Asset> loadByType(String type) throws SQLException {
        String sql = """
            SELECT A.ASSETID, A.SYMBOL, A.NAME, T.NAME AS TYPENAME,
                   A.CURRENCY, A.CURRENTPRICE, A.PRICEUPDATED
            FROM ASSETS A
            JOIN ASSETTYPES T ON A.TYPEID = T.TYPEID
            WHERE ? IS NULL OR T.NAME = ?
            ORDER BY A.SYMBOL ASC
        """;
        List<Asset> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, type);
            stmt.setString(2, type);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(readAsset(rs));
                }
            }
        }
        return result;
    }

    public int insert(Asset a) throws SQLException {
        String sql = """
            INSERT INTO ASSETS (SYMBOL, NAME, TYPEID, CURRENCY, CURRENTPRICE, PRICEUPDATED)
            VALUES (?, ?, (SELECT TYPEID FROM ASSETTYPES WHERE NAME = ?), ?, ?, ?)
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, a.getSymbol());
            stmt.setString(2, a.getName());
            stmt.setString(3, a.getType());
            stmt.setString(4, a.getCurrency());
            stmt.setDouble(5, a.getCurrentPrice());
            stmt.setString(6, a.getPriceUpdated());
            return stmt.executeUpdate();
        }
    }

    public int updatePrice(int id, double price) throws SQLException {
        String sql = """
            UPDATE ASSETS
            SET CURRENTPRICE = ?, PRICEUPDATED = ?
            WHERE ASSETID = ?
        """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, price);
            stmt.setString(2, LocalDate.now().toString());
            stmt.setInt(3, id);
            return stmt.executeUpdate();
        }
    }

    private Asset readAsset(ResultSet rs) throws SQLException {
        return new Asset(
                rs.getInt("AssetID"),
                rs.getString("Symbol"),
                rs.getString("Name"),
                rs.getString("TypeName"),
                rs.getString("Currency"),
                rs.getDouble("CurrentPrice"),
                rs.getString("PriceUpdated")
        );
    }
}
