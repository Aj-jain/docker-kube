package com.lab.playwright.saucedemo;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.lab.playwright.saucedemo.pages.CheckoutInfoPage;
import com.lab.playwright.saucedemo.pages.CheckoutOverviewPage;

class CheckoutTest extends SauceDemoTestBase {

    @Test
    @Tag("smoke")
    void completesOrderEndToEnd() {
        CheckoutOverviewPage overview = loginAsStandardUser()
                .addToCart("Sauce Labs Backpack")
                .addToCart("Sauce Labs Bike Light")
                .openCart()
                .checkout()
                .fill("Ada", "Lovelace", "411001")
                .continueToOverview();

        assertThat(overview.itemTotal()).hasText("Item total: $39.98");
        assertThat(overview.finish().header()).hasText("Thank you for your order!");
    }

    @Test
    void missingPostalCodeShowsError() {
        CheckoutInfoPage info = loginAsStandardUser()
                .addToCart("Sauce Labs Backpack")
                .openCart()
                .checkout()
                .fill("Ada", "Lovelace", "")
                .continueExpectingError();

        assertThat(info.errorMessage()).hasText("Error: Postal Code is required");
    }
}
