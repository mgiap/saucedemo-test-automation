import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CartCheckoutTest extends BaseTest {

    InventoryPage inventoryPage;
    CartPage cartPage;
    CheckoutPage checkoutPage;

    @BeforeEach
    void loginAndCreatePages() {
        new LoginPage(driver, wait).open().login("standard_user", "secret_sauce");
        wait.until(ExpectedConditions.urlContains("inventory"));

        inventoryPage = new InventoryPage(driver, wait);
        cartPage = new CartPage(driver, wait);
        checkoutPage = new CheckoutPage(driver, wait);
    }

    /*
     * TC-05 Add to cart
     * Given: a logged-in user on the product page
     * When:  the user adds the Sauce Labs Backpack to the cart
     * Then:  the cart badge shows 1, and the cart contains the Backpack
     */
    @Test
    @DisplayName("TC-05: adding a product puts it in the cart")
    void addToCart() {
        inventoryPage.addBackpack();
        assertEquals("1", inventoryPage.cartBadgeText());
        inventoryPage.openCart();
        assertEquals("Sauce Labs Backpack", cartPage.firstProductName());
    }

    /*
     * TC-06 Checkout
     * Given: a logged-in user with one product in the cart
     * When:  the user enters name and postal code and finishes the order
     * Then:  a "Thank you for your order" message is shown
     */
    @Test
    @DisplayName("TC-06: user can complete a checkout")
    void checkout() {
        inventoryPage.addBackpack();
        inventoryPage.openCart();
        cartPage.startCheckout();

        checkoutPage.fillInformation("Ai Nhi", "Do", "700000");
        checkoutPage.continueToOverview();
        checkoutPage.finish();

        assertTrue(checkoutPage.confirmationText().contains("Thank you for your order"));
    }

    /*
     * TC-07 Checkout with missing data
     * Given: a logged-in user with one product in the cart
     * When:  the user leaves the postal code empty and clicks Continue
     * Then:  an error says that the postal code is required,
     *        and the user does not reach the overview page
     */
    @Test
    @DisplayName("TC-07: checkout without postal code shows an error")
    void checkoutWithoutPostalCode() {
        inventoryPage.addBackpack();
        inventoryPage.openCart();
        cartPage.startCheckout();

        checkoutPage.fillInformation("Ai Nhi", "Do", "");
        checkoutPage.continueToOverview();

        assertTrue(checkoutPage.errorText().contains("Postal Code is required"));
    }
}