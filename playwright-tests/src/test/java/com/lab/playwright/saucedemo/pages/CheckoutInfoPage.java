package com.lab.playwright.saucedemo.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class CheckoutInfoPage {

    private final Page page;

    public CheckoutInfoPage(Page page) {
        this.page = page;
    }

    public CheckoutInfoPage fill(String firstName, String lastName, String postalCode) {
        page.getByTestId("firstName").fill(firstName);
        page.getByTestId("lastName").fill(lastName);
        page.getByTestId("postalCode").fill(postalCode);
        return this;
    }

    public CheckoutOverviewPage continueToOverview() {
        page.getByTestId("continue").click();
        return new CheckoutOverviewPage(page);
    }

    public CheckoutInfoPage continueExpectingError() {
        page.getByTestId("continue").click();
        return this;
    }

    public Locator errorMessage() {
        return page.getByTestId("error");
    }
}
