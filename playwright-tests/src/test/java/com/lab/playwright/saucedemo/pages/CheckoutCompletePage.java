package com.lab.playwright.saucedemo.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class CheckoutCompletePage {

    private final Page page;

    public CheckoutCompletePage(Page page) {
        this.page = page;
    }

    public Locator header() {
        return page.getByTestId("complete-header");
    }
}
