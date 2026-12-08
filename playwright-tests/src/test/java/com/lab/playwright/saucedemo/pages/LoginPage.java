package com.lab.playwright.saucedemo.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

/** getByTestId() reads data-test="..." here (configured in BaseTest). */
public class LoginPage {

    private final Page page;

    public LoginPage(Page page) {
        this.page = page;
    }

    public static LoginPage open(Page page) {
        page.navigate("/");
        return new LoginPage(page);
    }

    public InventoryPage loginAs(String username, String password) {
        submit(username, password);
        return new InventoryPage(page);
    }

    public LoginPage loginExpectingError(String username, String password) {
        submit(username, password);
        return this;
    }

    public Locator errorMessage() {
        return page.getByTestId("error");
    }

    public Locator loginButton() {
        return page.getByTestId("login-button");
    }

    private void submit(String username, String password) {
        page.getByTestId("username").fill(username);
        page.getByTestId("password").fill(password);
        loginButton().click();
    }
}
