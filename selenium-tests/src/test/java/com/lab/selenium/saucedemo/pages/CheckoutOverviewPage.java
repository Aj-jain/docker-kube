package com.lab.selenium.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutOverviewPage extends SauceDemoPage {

    private static final By SUBTOTAL = dataTest("subtotal-label");
    private static final By FINISH = dataTest("finish");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
        visible(FINISH);
    }

    /** e.g. "Item total: $39.98" */
    public String itemTotal() {
        return text(SUBTOTAL);
    }

    public CheckoutCompletePage finish() {
        click(FINISH);
        return new CheckoutCompletePage(driver);
    }
}
