package com.lab.playwright.saucedemo;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.lab.playwright.core.Config;
import com.lab.playwright.saucedemo.pages.InventoryPage;
import com.lab.playwright.saucedemo.pages.LoginPage;

class LoginTest extends SauceDemoTestBase {

    @Test
    @Tag("smoke")
    void validUserLandsOnProducts() {
        InventoryPage inventory = loginAsStandardUser();

        assertThat(inventory.title()).hasText("Products");
    }

    @Test
    void lockedOutUserSeesError() {
        LoginPage login = LoginPage.open(page).loginExpectingError("locked_out_user", Config.saucePassword());

        assertThat(login.errorMessage()).hasText("Epic sadface: Sorry, this user has been locked out.");
    }

    @Test
    void wrongPasswordSeesError() {
        LoginPage login = LoginPage.open(page).loginExpectingError(Config.sauceUsername(), "wrong-password");

        assertThat(login.errorMessage())
                .hasText("Epic sadface: Username and password do not match any user in this service");
    }

    @Test
    void logoutReturnsToLogin() {
        LoginPage login = loginAsStandardUser().logout();

        assertThat(login.loginButton()).isVisible();
        assertThat(page).hasURL(Config.saucedemoUrl() + "/");
    }
}
