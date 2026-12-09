package app;

import java.sql.*;

public class UserRepository {
    private final Connection conn;

    public UserRepository(Connect db) {
        conn = db.getConnection();
    }

    //1. какво искам да постигна?
    //да вляза като потребител с дадено име и парола
    //2. какъв ще е резултатът
    //или има такъв user, или няма -> User или null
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
                if (rs.next()) //има ли ред за четене?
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
