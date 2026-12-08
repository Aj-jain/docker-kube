package com.lab.selenium.saucedemo;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Comparator;

import org.junit.jupiter.api.Test;

import com.lab.selenium.saucedemo.pages.InventoryPage;
import com.lab.selenium.saucedemo.pages.ProductDetailPage;

class InventoryTest extends SauceDemoTestBase {

    @Test
    void showsSixProducts() {
        assertThat(loginAsStandardUser().productNames()).hasSize(6);
    }

    @Test
    void sortsByPriceLowToHigh() {
        InventoryPage inventory = loginAsStandardUser().sortBy("lohi");

        assertThat(inventory.productPrices()).isSorted();
    }

    @Test
    void sortsByNameZToA() {
        InventoryPage inventory = loginAsStandardUser().sortBy("za");

        assertThat(inventory.productNames()).isSortedAccordingTo(Comparator.reverseOrder());
    }

    @Test
    void productDetailMatchesListing() {
        ProductDetailPage detail = loginAsStandardUser().openProduct("Sauce Labs Backpack");

        assertThat(detail.name()).isEqualTo("Sauce Labs Backpack");
        assertThat(detail.price()).isEqualTo("$29.99");
    }
}
