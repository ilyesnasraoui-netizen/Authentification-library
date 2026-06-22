package auth;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class UserManagerTest {

    private UserManager manager;
    private Administrator admin;

    // This runs before every test to set up a fresh manager and admin
    @BeforeEach
    public void setUp() {
        manager = new UserManager();
        admin = manager.registerAdmin("admin@test.com", "admin123");
    }

    // Register 

    @Test
    public void testRegisterUser_success() {
        Member user = manager.registerUser("ilyes@test.com", "pass123");
        assertNotNull(user);
        assertEquals("ilyes@test.com", user.getEmail());
        assertEquals("USER", user.getRole());
    }

    @Test
    public void testRegisterUser_duplicateEmail_fails() {
        manager.registerUser("ilyes@test.com", "pass123");
        Member duplicate = manager.registerUser("ilyes@test.com", "123pass");
        assertNull(duplicate);
    }

    @Test
    public void testRegisterAdmin_success() {
        Administrator a = manager.registerAdmin("boss@test.com", "boss123");
        assertNotNull(a);
        assertEquals("ADMIN", a.getRole());
    }

    // Remove User

    @Test
    public void testRemoveUser_byAdmin_success() {
        manager.registerUser("rawdhwen@test.com", "pass123");
        boolean result = manager.removeUser(admin, "rawdhwen@test.com");
        assertTrue(result);
        assertNull(manager.findByEmail("rawdhwen@test.com"));
    }

    @Test
    public void testRemoveUser_byMember_fails() {
        Member user = manager.registerUser("rihab@test.com", "pass");
        manager.registerUser("target@test.com", "pass");
        boolean result = manager.removeUser(user, "target@test.com");
        assertFalse(result);
    }

    @Test
    public void testRemoveUser_userNotFound_fails() {
        boolean result = manager.removeUser(admin, "ilyes@test.com");
        assertFalse(result);
    }

    // Modify 

    @Test
    public void testUpdateEmail_byAdmin_success() {
        manager.registerUser("old@test.com", "pass");
        boolean result = manager.updateEmail(admin, "old@test.com", "new@test.com");
        assertTrue(result);
        assertNotNull(manager.findByEmail("new@test.com"));
        assertNull(manager.findByEmail("old@test.com"));
    }

    @Test
    public void testUpdateEmail_byMember_fails() {
        Member user = manager.registerUser("dave@test.com", "pass");
        boolean result = manager.updateEmail(user, "dave@test.com", "dave2@test.com");
        assertFalse(result);
    }

    @Test
    public void testUpdateRole_byAdmin_success() {
        manager.registerUser("eve@test.com", "pass");
        boolean result = manager.updateRole(admin, "eve@test.com", "ADMIN");
        assertTrue(result);
        assertEquals("ADMIN", manager.findByEmail("eve@test.com").getRole());
    }

    // Change password

    @Test
    public void testChangePassword_success() {
        manager.registerUser("frank@test.com", "oldpass");
        boolean result = manager.changePassword("frank@test.com", "oldpass", "newpass");
        assertTrue(result);
        assertEquals("newpass", manager.findByEmail("frank@test.com").getPassword());
    }

    @Test
    public void testChangePassword_wrongOldPassword_fails() {
        manager.registerUser("grace@test.com", "correctpass");
        boolean result = manager.changePassword("grace@test.com", "wrongpass", "newpass");
        assertFalse(result);
    }

    @Test
    public void testChangePassword_oldPasswordNoLongerWorks() {
        manager.registerUser("henry@test.com", "oldpass");
        manager.changePassword("henry@test.com", "oldpass", "newpass");
        String stored = manager.findByEmail("henry@test.com").getPassword();
        assertNotEquals("oldpass", stored);
        assertEquals("newpass", stored);
    }

    // List users 

    @Test
    public void testListAllUsers_byAdmin_returnsAll() {
        manager.registerUser("u1@test.com", "pass");
        manager.registerUser("u2@test.com", "pass");
        List<User> all = manager.listAllUsers(admin);
        // admin + u1 + u2 = 3
        assertEquals(3, all.size());
    }

    @Test
    public void testListAllUsers_byMember_fails() {
        Member user = manager.registerUser("iris@test.com", "pass");
        List<User> result = manager.listAllUsers(user);
        assertNull(result);
    }
}