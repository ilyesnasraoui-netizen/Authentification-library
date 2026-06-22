package auth;

// A regular user of the system.
// Can log in and change their own password.
public class Member extends User {

    public Member(String email, String password) {
        super(email, password, "USER");
    }

    @Override
    public String getPermissionsDescription() {
        return "Can log in and change own password.";
    }
}