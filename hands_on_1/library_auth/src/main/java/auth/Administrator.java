package auth;

// An administrator user of the system.
// Can manage all users: register, modify, remove, and list them.
public class Administrator extends User {

    public Administrator(String email, String password) {
        super(email, password, "ADMIN");
    }

    @Override
    public String getPermissionsDescription() {
        return "Can register, modify, remove, and list all users.";
    }
}