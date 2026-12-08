package com.lab.selenium.saucedemo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.lab.selenium.saucedemo.pages.CartPage;
import com.lab.selenium.saucedemo.pages.InventoryPage;

class CartTest extends SauceDemoTestBase {

    @Test
    void addingItemsUpdatesBadgeAndCart() {
        InventoryPage inventory = loginAsStandardUser()
                .addToCart("Sauce Labs Backpack")
                .addToCart("Sauce Labs Bike Light");

        assertThat(inventory.cartBadgeCount()).isEqualTo("2");
        assertThat(inventory.openCart().itemNames())
                .containsExactly("Sauce Labs Backpack", "Sauce Labs Bike Light");
    }

    @Test
    void removingItemEmptiesCart() {
        CartPage cart = loginAsStandardUser()
                .addToCart("Sauce Labs Onesie")
                .openCart()
                .remove("Sauce Labs Onesie");

        assertThat(cart.itemNames()).isEmpty();
    }
}
