package auth;

import java.util.ArrayList;
import java.util.List;

// Manages all users in memory using an ArrayList.

public class UserManager {

    // We store all users in a simple list
    private List<User> users = new ArrayList<>();

    // Register a new normal user 
    public Member registerUser(String email, String password) {
        // Check no duplicate email exists
        if (findByEmail(email) != null) {
            System.out.println("Error: email already registered.");
            return null;
        }
        Member newUser = new Member(email, password);
        users.add(newUser);
        return newUser;
    }

    // Register a new administrator
    public Administrator registerAdmin(String email, String password) {
        if (findByEmail(email) != null) {
            System.out.println("Error: email already registered.");
            return null;
        }
        Administrator newAdmin = new Administrator(email, password);
        users.add(newAdmin);
        return newAdmin;
    }

    // Remove a user (admin only)
    public boolean removeUser(User requester, String email) {
        // Only admins can remove users
        if (!requester.getRole().equals("ADMIN")) {
            System.out.println("Error: only admins can remove users.");
            return false;
        }
        User target = findByEmail(email);
        if (target == null) {
            System.out.println("Error: user not found.");
            return false;
        }
        users.remove(target);
        return true;
    }

    // Modify user email or role (admin only)
    public boolean updateEmail(User requester, String currentEmail, String newEmail) {
        if (!requester.getRole().equals("ADMIN")) {
            System.out.println("Error: only admins can update emails.");
            return false;
        }
        User target = findByEmail(currentEmail);
        if (target == null) {
            System.out.println("Error: user not found.");
            return false;
        }
        target.setEmail(newEmail);
        return true;
    }

    public boolean updateRole(User requester, String email, String newRole) {
        if (!requester.getRole().equals("ADMIN")) {
            System.out.println("Error: only admins can update roles.");
            return false;
        }
        User target = findByEmail(email);
        if (target == null) {
            System.out.println("Error: user not found.");
            return false;
        }
        target.setRole(newRole);
        return true;
    }

    // Change own password 
    public boolean changePassword(String email, String oldPassword, String newPassword) {
        User target = findByEmail(email);
        if (target == null) {
            System.out.println("Error: user not found.");
            return false;
        }
        // Check old password matches
        if (!target.getPassword().equals(oldPassword)) {
            System.out.println("Error: current password is wrong.");
            return false;
        }
        target.setPassword(newPassword);
        return true;
    }

    // Record a failed login attempt 
    public void recordFailedAttempt(String email) {
        User target = findByEmail(email);
        if (target != null) {
            target.incrementFailedAttempts();
            // Lock after 3 failed attempts
            if (target.getFailedAttempts() >= 3) {
                target.lock();
            }
        }
    }

    // List all users (admin only) 
    public List<User> listAllUsers(User requester) {
        if (!requester.getRole().equals("ADMIN")) {
            System.out.println("Error: only admins can list users.");
            return null;
        }
        return users;
    }

    public User findByEmail(String email) {
        for (User u : users) {
            if (u.getEmail().equalsIgnoreCase(email)) {
                return u;
            }
        }
        return null;
    }
}