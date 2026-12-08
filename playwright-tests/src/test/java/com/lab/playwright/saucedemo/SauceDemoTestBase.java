package com.lab.playwright.saucedemo;

import org.junit.jupiter.api.Tag;

import com.lab.playwright.core.BaseTest;
import com.lab.playwright.core.Config;
import com.lab.playwright.saucedemo.pages.InventoryPage;
import com.lab.playwright.saucedemo.pages.LoginPage;

@Tag("saucedemo")
abstract class SauceDemoTestBase extends BaseTest {

    @Override
    protected String baseUrl() {
        return Config.saucedemoUrl();
    }

    protected InventoryPage loginAsStandardUser() {
        return LoginPage.open(page).loginAs(Config.sauceUsername(), Config.saucePassword());
    }
}
