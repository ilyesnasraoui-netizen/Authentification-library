package auth;

// Abstract class representing a user in the system.
// Member and Administrator both extend this class.
public abstract class User {

    private String email;
    private String password;
    private String role;
    private boolean locked;
    private int failedAttempts;

    // Constructor
    public User(String email, String password, String role) {
        this.email = email;
        this.password = password;
        this.role = role;
        this.locked = false;
        this.failedAttempts = 0;
    }

    // Getters
    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }

    public boolean isLocked() {
        return locked;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    // Setters
    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRole(String role) {
        this.role = role;
    }

    // Lock and unlock the account
    public void lock() {
        this.locked = true;
    }

    public void unlock() {
        this.locked = false;
        this.failedAttempts = 0;
    }

    // Track failed login attempts
    public void incrementFailedAttempts() {
        this.failedAttempts++;
    }

    public void resetFailedAttempts() {
        this.failedAttempts = 0;
    }

    // Abstract method: each subclass describes its own permissions
    public abstract String getPermissionsDescription();

    @Override
    public String toString() {
        return "User [email=" + email + ", role=" + role + ", locked=" + locked + "]";
    }
}