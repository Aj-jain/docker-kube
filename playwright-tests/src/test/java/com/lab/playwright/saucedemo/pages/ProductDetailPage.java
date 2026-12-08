package com.lab.playwright.saucedemo.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class ProductDetailPage {

    private final Page page;

    public ProductDetailPage(Page page) {
        this.page = page;
    }

    public Locator name() {
        return page.getByTestId("inventory-item-name");
    }

    public Locator price() {
        return page.getByTestId("inventory-item-price");
    }

    public InventoryPage backToProducts() {
        page.getByTestId("back-to-products").click();
        return new InventoryPage(page);
    }
}
