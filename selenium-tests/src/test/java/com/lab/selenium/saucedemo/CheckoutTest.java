package com.lab.selenium.saucedemo;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.lab.selenium.saucedemo.pages.CheckoutCompletePage;
import com.lab.selenium.saucedemo.pages.CheckoutInfoPage;
import com.lab.selenium.saucedemo.pages.CheckoutOverviewPage;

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

        assertThat(overview.itemTotal()).isEqualTo("Item total: $39.98");

        CheckoutCompletePage complete = overview.finish();
        assertThat(complete.header()).isEqualTo("Thank you for your order!");
    }

    @Test
    void missingPostalCodeShowsError() {
        CheckoutInfoPage info = loginAsStandardUser()
                .addToCart("Sauce Labs Backpack")
                .openCart()
                .checkout()
                .fill("Ada", "Lovelace", "")
                .continueExpectingError();

        assertThat(info.errorMessage()).isEqualTo("Error: Postal Code is required");
    }
}
