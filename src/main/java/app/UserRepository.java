package app;

import java.sql.*;

public class UserRepository {
    private final Connection conn;

    public UserRepository(Connect db) {
        conn = db.getConnection();
    }


    public User login(String userName, char[] password) throws SQLException {
        String sql = """
            SELECT USERID, USERNAME, FULLNAME, STATUS
            FROM USERS
            WHERE USERNAME = ? AND PASSWORD = ?
        """;
        User user = null;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, userName);
            stmt.setString(2, new String(password));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) 
                    user = new User(
                        rs.getInt("userid"),
                        rs.getString("username"),
                        rs.getString("fullname"),
                        rs.getString("status")
                    );
            }
        }
        return user;
    }
}
