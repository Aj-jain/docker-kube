package com.lab.selenium.saucedemo;

import org.junit.jupiter.api.Tag;

import com.lab.selenium.core.BaseTest;
import com.lab.selenium.core.Config;
import com.lab.selenium.saucedemo.pages.InventoryPage;
import com.lab.selenium.saucedemo.pages.LoginPage;

@Tag("saucedemo")
abstract class SauceDemoTestBase extends BaseTest {

    protected InventoryPage loginAsStandardUser() {
        return LoginPage.open(driver).loginAs(Config.sauceUsername(), Config.saucePassword());
    }
}
