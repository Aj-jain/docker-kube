package com.lab.selenium.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutCompletePage extends SauceDemoPage {

    private static final By HEADER = dataTest("complete-header");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
        visible(HEADER);
    }

    public String header() {
        return text(HEADER);
    }
}
