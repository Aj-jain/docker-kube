package com.lab.playwright.saucedemo.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class CheckoutOverviewPage {

    private final Page page;

    public CheckoutOverviewPage(Page page) {
        this.page = page;
    }

    /** e.g. "Item total: $39.98" */
    public Locator itemTotal() {
        return page.getByTestId("subtotal-label");
    }

    public CheckoutCompletePage finish() {
        page.getByTestId("finish").click();
        return new CheckoutCompletePage(page);
    }
}
