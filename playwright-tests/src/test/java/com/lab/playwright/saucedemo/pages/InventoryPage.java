package com.lab.playwright.saucedemo.pages;

import java.util.List;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class InventoryPage {

    private final Page page;

    public InventoryPage(Page page) {
        this.page = page;
    }

    public Locator title() {
        return page.getByTestId("title");
    }

    public Locator productNames() {
        return page.getByTestId("inventory-item-name");
    }

    /** Reads the prices right now (no retry); assert something web-first before calling this. */
    public List<Double> productPrices() {
        return page.getByTestId("inventory-item-price").allTextContents().stream()
                .map(p -> Double.parseDouble(p.replace("$", "")))
                .toList();
    }

    /** Option values: az, za, lohi, hilo. */
    public InventoryPage sortBy(String optionValue) {
        page.getByTestId("product-sort-container").selectOption(optionValue);
        return this;
    }

    /** Label of the selected sort option, e.g. "Price (low to high)". */
    public Locator activeSort() {
        return page.getByTestId("active-option");
    }

    public InventoryPage addToCart(String productName) {
        // The card also has <a role="button"> links, so a bare getByRole(BUTTON) matches 3 elements and
        // Playwright's strict mode refuses to guess. Naming the button makes it unambiguous.
        itemCard(page, productName).getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Add to cart")).click();
        return this;
    }

    public Locator cartBadge() {
        return page.getByTestId("shopping-cart-badge");
    }

    public ProductDetailPage openProduct(String productName) {
        itemCard(page, productName).getByTestId("inventory-item-name").click();
        // Client-side route change: wait for the detail page so later locators do not hit the old list.
        page.getByTestId("back-to-products").waitFor();
        return new ProductDetailPage(page);
    }

    public CartPage openCart() {
        page.getByTestId("shopping-cart-link").click();
        return new CartPage(page);
    }

    public LoginPage logout() {
        page.locator("#react-burger-menu-btn").click();
        page.getByTestId("logout-sidebar-link").click(); // auto-waits for the slide-in animation
        return new LoginPage(page);
    }

    static Locator itemCard(Page page, String productName) {
        return page.locator("[data-test='inventory-item']:has([data-test='inventory-item-name']:text-is('"
                + productName + "'))");
    }
}
