package unit_tests;

import external.MockAuthenticationService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

public class TestMockAuthenticationService {

    private MockAuthenticationService testService;

    // Set up
    @Before
    public void setUp() throws Exception {
        testService = new MockAuthenticationService();
    }

    // ---------------------------- SUCCESS ----------------------------

    @Test
    public void testSuccessfulLoginContainsEmail() {
        String response = testService.login("admin1", "admin1pass");
        Assert.assertTrue("Expected login response to contain 'email', but got: " + response,
                response.contains("email"));
    }

    @Test
    public void testSuccessfulLoginContainsRole() {
        String response = testService.login("admin1", "admin1pass");
        Assert.assertTrue("Expected login response to contain 'role', but got: " + response,
                response.contains("role"));
    }

    // ---------------------------- FAILURE ----------------------------

    // --- Simple cases ---
    // Both incorrect username and password
    @Test
    public void test_INCORRECT_DETAILS() {
        String response = testService.login("fakeUser", "fakePass");
        // TODO do i need this
        Assert.assertTrue("Expected error message about wrong credentials, got: " + response,
                response.contains("Wrong username or password"));
    }

    // Incorrect password
    @Test
    public void test_INCORRECT_PASSWORD() {
        String response = testService.login("admin1", "fakePass");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // No password entered
    @Test
    public void test_NO_PASSWORD_ENTERED() {
        String response = testService.login("admin1", "");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // Null username - username doesn't exist
    @Test
    public void test_NULL_USERNAME() {
        String response = testService.login(null, "admin1pass");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // TODO is this valid - null password
    @Test
    public void test_NULL_PASSWORD() {
        String response = testService.login("admin1", null);
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // Short password
    @Test
    public void test_PASSWORD_TOO_SHORT() {
        String response = testService.login("admin1", "a");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // Null username and password - user does not have an account
    @Test
    public void test_NULL_USERNAME_PASSWORD() {
        String response = testService.login(null, null);
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // Almost correct password
    @Test
    public void test_ALMOST_CORRECT() {
        String response = testService.login("admin1", "admin1pas");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // --- Whitespace ---
    // Trailing whitespace in username
    @Test
    public void test_TRAILING_WHITESPACE_USERNAME() {
        String response = testService.login("admin1   ", "admin1pass");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // Trailing whitespace in password
    @Test
    public void test_TRALIING_WHITESPACE_PASSWORD() {
        String response = testService.login("admin1", "admin1pass    ");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // Username is only whitespace
    @Test
    public void test_WHITE_SPACE_USERNAME() {
        String response = testService.login("      ", "admin1pass");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // --- Case sensitivity ---
    // Check if username is case-sensitive
    @Test
    public void test_DIFFERENT_CASE_USERNAME() {
        String response = testService.login("ADMIN1", "admin1pass");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // Check if password is case-sensitive
    @Test
    public void test_DIFFERENT_CASE_PASSWORD() {
        String response = testService.login("admin1", "admin1PASS");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // --- Special characters ---
    // Case - Special character username
    @Test
    public void test_SPECIAL_CHARACTERS_IN_USERNAME() {
        String response = testService.login("admin£$%", "admin1pass");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // Case - Special character password
    @Test
    public void test_SPECIAL_CHARACTERS_PASSWORD() {
        String response = testService.login("admin1", "admin1pass£$%^");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // Case - Another language (simple)
    @Test
    public void test_ANOTHER_LANGUAGE() {
        String response = testService.login("administrateur1", "admin1pass");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // Case - Another language (Different script)
    @Test
    public void test_ANOTHER_LANGUAGE_2() {
        String response = testService.login("διαχειριστής1", "admin1pass");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // --- Length Checking ---
    // Case - Very long username
    @Test
    public void test_LONG_USERNAME() {
        String username = "a".repeat(300);
        String response = testService.login(username, "admin1pass");
        Assert.assertTrue(response.contains("Wrong username or password"));
    }

    // Case - Very long password
    @Test
    public void test_LONG_PASSWORD() {
        String password = "a".repeat(300);
        String response = testService.login("admin1", password);
        Assert.assertTrue(response.contains("Wrong username or password"));
    }


}