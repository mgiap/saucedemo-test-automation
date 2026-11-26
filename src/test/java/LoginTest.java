import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Login tests for https://www.saucedemo.com
 * Test accounts are listed on the login page; the password is the same for all of them.
 */
class LoginTest {

    private static final String PASSWORD = "secret_sauce";
    private static final By ERROR_MESSAGE = By.cssSelector("[data-test='error']");

    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get("https://www.saucedemo.com");   // every test starts on the login page
    }

    @AfterEach
    void tearDown() {
        driver.quit();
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
     * TC-02 Wrong password
     * Given: an active user
     * When:  the user logs in with a wrong password
     * Then:  an error says that username and password do not match,
     *        and the user stays on the login page
     */
    @Test
    @DisplayName("TC-02: wrong password shows an error and blocks the login")
    void wrongPassword() {
        login("standard_user", "wrong_password");

        assertTrue(errorText().contains("do not match"));
        assertFalse(driver.getCurrentUrl().contains("inventory"));
    }

    /*
     * TC-03 Locked-out user
     * Given: a user account that is locked out
     * When:  the user logs in with the CORRECT password
     * Then:  the login is refused with a "locked out" error
     */
    @Test
    @DisplayName("TC-03: locked-out user cannot log in, even with the correct password")
    void lockedOutUser() {
        login("locked_out_user", PASSWORD);

        assertTrue(errorText().contains("locked out"));
        assertFalse(driver.getCurrentUrl().contains("inventory"));
    }

    /*
     * TC-04 Empty username (optional extra)
     * Given: the login page
     * When:  the user leaves the username empty and logs in
     * Then:  an error says that the username is required
     */
    @Test
    @DisplayName("TC-04: empty username shows 'Username is required'")
    void emptyUsername() {
        login("", PASSWORD);

        assertTrue(errorText().contains("Username is required"));
    }
}