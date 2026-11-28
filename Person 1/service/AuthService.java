package service;

/** Checks the application's single administrator account. */
public class AuthService {
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";

    public boolean login(String username, String password) {
        return USERNAME.equals(username) && PASSWORD.equals(password);
    }
}
