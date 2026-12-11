package app;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HoldingRepository {
    private final Connection conn;

    public HoldingRepository(Connect db) {
        conn = db.getConnection();
    }

    public List<Holding> loadByUser(int userId) throws SQLException {
        String sql = """
            SELECT A.ASSETID, A.SYMBOL, A.NAME, T.NAME AS TYPENAME, A.CURRENCY, A.CURRENTPRICE,
                   SUM(CASE WHEN TX.TYPE = 'BUY' THEN TX.QUANTITY ELSE -TX.QUANTITY END) AS QUANTITY,
                   SUM(CASE WHEN TX.TYPE = 'BUY' THEN TX.QUANTITY * TX.PRICE ELSE 0 END)
                       / NULLIF(SUM(CASE WHEN TX.TYPE = 'BUY' THEN TX.QUANTITY ELSE 0 END), 0) AS AVGPRICE
            FROM TRANSACTIONS TX
            JOIN ASSETS A ON TX.ASSETID = A.ASSETID
            JOIN ASSETTYPES T ON A.TYPEID = T.TYPEID
            WHERE TX.USERID = ?
            GROUP BY A.ASSETID, A.SYMBOL, A.NAME, T.NAME, A.CURRENCY, A.CURRENTPRICE
            HAVING QUANTITY > 0.000001
            ORDER BY A.SYMBOL ASC
        """;
        List<Holding> result = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(new Holding(
                            rs.getInt("AssetID"),
                            rs.getString("Symbol"),
                            rs.getString("Name"),
                            rs.getString("TypeName"),
                            rs.getString("Currency"),
                            rs.getDouble("Quantity"),
                            rs.getDouble("AvgPrice"),
                            rs.getDouble("CurrentPrice")
                    ));
                }
            }
        }
        return result;
    }
}
