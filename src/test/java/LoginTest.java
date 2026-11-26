import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Login tests for https://www.saucedemo.com
 * Test accounts are listed on the login page; the password is the same for all of them.
 */
class LoginTest extends BaseTest {

    private static final String PASSWORD = "secret_sauce";
    private static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");

    @BeforeEach
    void openLoginPage() {
        driver.get("https://www.saucedemo.com");   // every test starts on the login page
    }

    private void login(String user, String pass) {
        driver.findElement(By.id("user-name")).sendKeys(user);
        driver.findElement(By.id("password")).sendKeys(pass);
        wait.until(ExpectedConditions.elementToBeClickable(By.id("login-button"))).click();
    }

    private String errorText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(ERROR_MESSAGE)).getText();
    }

    /*
     * TC-01 Valid login
     * Given: an active user with the correct password
     * When:  the user logs in
     * Then:  the product page (inventory) opens
     */
    @Test
    @DisplayName("TC-01: valid user logs in and reaches the inventory page")
    void validLogin() {
        login("standard_user", PASSWORD);

        wait.until(ExpectedConditions.urlContains("inventory"));
        assertTrue(driver.getCurrentUrl().contains("inventory"));
    }

    /*
     * TC-02 Invalid login (negative cases)
     * Given: the login page
     * When:  the user submits invalid credentials
     * Then:  the matching error is shown and the user stays on the login page
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidLogins")
    @DisplayName("TC-02: invalid credentials show an error and block the login")
    void invalidLogin(String scenario, String user, String pass, String expectedError) {
        login(user, pass);

        assertTrue(errorText().contains(expectedError),
                "Expected error containing: " + expectedError);
        assertFalse(driver.getCurrentUrl().contains("inventory"),
                "User must not reach the inventory page");
    }

    private static Stream<Arguments> invalidLogins() {
        String noMatch = "do not match";
        return Stream.of(
                Arguments.of("wrong password",              "standard_user",  "wrong_password", noMatch),
                Arguments.of("unknown username",            "no_such_user",   PASSWORD,         noMatch),
                Arguments.of("username with wrong case",    "Standard_User",  PASSWORD,         noMatch),
                Arguments.of("password with wrong case",    "standard_user",  "SECRET_SAUCE",   noMatch),
                Arguments.of("username with leading space", " standard_user", PASSWORD,         noMatch),
                Arguments.of("locked-out user",             "locked_out_user", PASSWORD,        "locked out"),
                Arguments.of("empty username",              "",               PASSWORD,         "Username is required"),
                Arguments.of("empty password",              "standard_user",  "",               "Password is required"),
                Arguments.of("both fields empty",           "",               "",               "Username is required")
        );
    }
}