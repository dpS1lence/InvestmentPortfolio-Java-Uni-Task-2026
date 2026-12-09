package app;

/**
 * Потребител на приложението. Status е "admin" или "client" —
 * по него LoginForm решава коя част на приложението да отвори.
 */
public class User {
    private int userID;
    private String userName;
    private String fullName;
    private String status;

    public User(int userID, String userName, String fullName, String status) {
        this.userID = userID;
        this.userName = userName;
        this.fullName = fullName;
        this.status = status;
    }

    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isAdmin() {
        return "admin".equals(status);
    }

    @Override
    public String toString() {
        return fullName + " (" + userName + ")";
    }
}
