package com.lab.playwright.saucedemo;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.Comparator;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;

import com.lab.playwright.saucedemo.pages.InventoryPage;
import com.lab.playwright.saucedemo.pages.ProductDetailPage;

class InventoryTest extends SauceDemoTestBase {

    @Test
    void showsSixProducts() {
        assertThat(loginAsStandardUser().productNames()).hasCount(6);
    }

    @Test
    void sortsByPriceLowToHigh() {
        InventoryPage inventory = loginAsStandardUser().sortBy("lohi");
        assertThat(inventory.activeSort()).hasText("Price (low to high)");

        // Plain values, not locators: use AssertJ (fully qualified to avoid clashing with Playwright's assertThat).
        Assertions.assertThat(inventory.productPrices()).isSorted();
    }

    @Test
    void sortsByNameZToA() {
        InventoryPage inventory = loginAsStandardUser().sortBy("za");
        assertThat(inventory.activeSort()).hasText("Name (Z to A)");

        Assertions.assertThat(inventory.productNames().allTextContents()).isSortedAccordingTo(Comparator.reverseOrder());
    }

    @Test
    void productDetailMatchesListing() {
        ProductDetailPage detail = loginAsStandardUser().openProduct("Sauce Labs Backpack");

        assertThat(detail.name()).hasText("Sauce Labs Backpack");
        assertThat(detail.price()).hasText("$29.99");
    }
}
