package com.lab.playwright.saucedemo;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.junit.jupiter.api.Test;

import com.lab.playwright.saucedemo.pages.CartPage;
import com.lab.playwright.saucedemo.pages.InventoryPage;

class CartTest extends SauceDemoTestBase {

    @Test
    void addingItemsUpdatesBadgeAndCart() {
        InventoryPage inventory = loginAsStandardUser()
                .addToCart("Sauce Labs Backpack")
                .addToCart("Sauce Labs Bike Light");

        assertThat(inventory.cartBadge()).hasText("2");
        assertThat(inventory.openCart().itemNames())
                .hasText(new String[] {"Sauce Labs Backpack", "Sauce Labs Bike Light"});
    }

    @Test
    void removingItemEmptiesCart() {
        CartPage cart = loginAsStandardUser()
                .addToCart("Sauce Labs Onesie")
                .openCart()
                .remove("Sauce Labs Onesie");

        assertThat(cart.itemNames()).hasCount(0);
    }
}
