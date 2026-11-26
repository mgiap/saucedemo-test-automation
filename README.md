# Saucedemo Test Automation

Automated UI tests for the demo web shop https://www.saucedemo.com, written in Java with JUnit 5 and Selenium WebDriver.

## What is tested

| ID | Test |
|---|---|
| TC-01 | Valid login reaches the inventory page |
| TC-02 to TC-04 | Invalid logins (wrong password, locked-out user, unknown user, empty username) are refused with the right error (one parameterized test) |
| TC-05 | Adding a product puts it in the cart |
| TC-06 | A user can complete a checkout |
| TC-07 | Checkout without postal code shows an error |

## Design

- **Page Object Model:** `LoginPage`, `InventoryPage`, `CartPage`, `CheckoutPage` hold the locators and actions. The tests contain no locators.
- **`BaseTest`:** shared browser setup and teardown (Chrome without the password manager popup).
- **Explicit waits** instead of sleeps, to avoid flaky tests.
- Every test is described as Given / When / Then.

## Tech

Java, JUnit 5, Selenium 4, Maven

## Run

Chrome must be installed.

```
mvn test
```