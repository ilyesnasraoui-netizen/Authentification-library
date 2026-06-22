package auth;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest {

    private UserManager manager;
    private AuthService authService;

    @BeforeEach
    public void setUp() {
        manager = new UserManager();
        authService = new AuthService(manager);
        manager.registerUser("ilyes@test.com", "test");
    }

    // Login 

    @Test
    public void testLogin_correctCredentials_returnsUser() {
        User result = authService.login("ilyes@test.com", "test");
        assertNotNull(result);
        assertEquals("ilyes@test.com", result.getEmail());
    }

    @Test
    public void testLogin_wrongPassword_returnsNull() {
        User result = authService.login("ilyes@test.com", "wrongtest");
        assertNull(result);
    }

    @Test
    public void testLogin_unknownEmail_returnsNull() {
        User result = authService.login("nobody@test.com", "test");
        assertNull(result);
    }

    @Test
    public void testLogin_success_resetFailedAttempts() {
        // fail once then succeed
        authService.login("ilyes@test.com", "wrongtest");
        authService.login("ilyes@test.com", "test");
        User user = manager.findByEmail("ilyes@test.com");
        assertEquals(0, user.getFailedAttempts());
    }

    // Account locking 

    @Test
    public void testLogin_threeWrongAttempts_locksAccount() {
        authService.login("ilyes@test.com", "wrong");
        authService.login("ilyes@test.com", "wrong");
        authService.login("ilyes@test.com", "wrong");
        User user = manager.findByEmail("ilyes@test.com");
        assertTrue(user.isLocked());
    }

    @Test
    public void testLogin_lockedAccount_returnsNull() {
        // lock the account first
        authService.login("ilyes@test.com", "wrong");
        authService.login("ilyes@test.com", "wrong");
        authService.login("ilyes@test.com", "wrong");
        // even correct password should not work now
        User result = authService.login("ilyes@test.com", "test");
        assertNull(result);
    }

    @Test
    public void testLogin_fourthAttempt_rejectedEvenWithCorrectPassword() {
        authService.login("ilyes@test.com", "wrong");
        authService.login("ilyes@test.com", "wrong");
        authService.login("ilyes@test.com", "wrong");
        // 4th attempt with correct password
        User result = authService.login("ilyes@test.com", "test");
        assertNull(result);
    }
}