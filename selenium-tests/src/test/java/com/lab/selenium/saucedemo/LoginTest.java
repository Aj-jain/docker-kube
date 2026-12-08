package com.lab.selenium.saucedemo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.lab.selenium.core.Config;
import com.lab.selenium.saucedemo.pages.InventoryPage;
import com.lab.selenium.saucedemo.pages.LoginPage;

class LoginTest extends SauceDemoTestBase {

    @Test
    @Tag("smoke")
    void validUserLandsOnProducts() {
        InventoryPage inventory = loginAsStandardUser();

        assertThat(inventory.title()).isEqualTo("Products");
    }

    @Test
    void lockedOutUserSeesError() {
        LoginPage login = LoginPage.open(driver).loginExpectingError("locked_out_user", Config.saucePassword());

        assertThat(login.errorMessage()).isEqualTo("Epic sadface: Sorry, this user has been locked out.");
    }

    @Test
    void wrongPasswordSeesError() {
        LoginPage login = LoginPage.open(driver).loginExpectingError(Config.sauceUsername(), "wrong-password");

        assertThat(login.errorMessage())
                .isEqualTo("Epic sadface: Username and password do not match any user in this service");
    }

    @Test
    void logoutReturnsToLogin() {
        LoginPage login = loginAsStandardUser().logout();

        assertThat(login.currentUrl()).isEqualTo(Config.saucedemoUrl() + "/");
    }
}
