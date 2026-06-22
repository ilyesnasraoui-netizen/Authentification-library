package auth;

// Handles login and credential verification.

public class AuthService {

    private UserManager userManager;

    public AuthService(UserManager userManager) {
        this.userManager = userManager;
    }

    public User login(String email, String password) {

        User user = userManager.findByEmail(email);

        // Check user exists
        if (user == null) {
            System.out.println("Login failed: no account found for " + email);
            return null;
        }

        if (user.isLocked()) {
            System.out.println("Login failed: account is locked.");
            return null;
        }

        // Check password
        if (!user.getPassword().equals(password)) {
            userManager.recordFailedAttempt(email);
            if (user.isLocked()) {
                System.out.println("Login failed: too many wrong attempts. Account locked.");
            } else {
                System.out.println("Login failed: wrong password.");
            }
            return null;
        }

        // Success — reset failed attempts counter
        user.resetFailedAttempts();
        System.out.println("Login successful: welcome " + email);
        return user;
    }
}