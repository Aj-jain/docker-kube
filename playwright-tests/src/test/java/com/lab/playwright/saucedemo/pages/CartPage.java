package com.lab.playwright.saucedemo.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class CartPage {

    private final Page page;

    public CartPage(Page page) {
        this.page = page;
    }

    public Locator itemNames() {
        return page.getByTestId("inventory-item-name");
    }

    public CartPage remove(String productName) {
        InventoryPage.itemCard(page, productName).getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Remove")).click();
        return this;
    }

    public CheckoutInfoPage checkout() {
        page.getByTestId("checkout").click();
        return new CheckoutInfoPage(page);
    }
}
