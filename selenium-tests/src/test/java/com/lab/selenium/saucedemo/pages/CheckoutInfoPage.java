package com.lab.selenium.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutInfoPage extends SauceDemoPage {

    private static final By FIRST_NAME = dataTest("firstName");
    private static final By LAST_NAME = dataTest("lastName");
    private static final By POSTAL_CODE = dataTest("postalCode");
    private static final By CONTINUE = dataTest("continue");
    private static final By ERROR = dataTest("error");

    public CheckoutInfoPage(WebDriver driver) {
        super(driver);
        visible(FIRST_NAME);
    }

    public CheckoutInfoPage fill(String firstName, String lastName, String postalCode) {
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(POSTAL_CODE, postalCode);
        return this;
    }

    public CheckoutOverviewPage continueToOverview() {
        click(CONTINUE);
        return new CheckoutOverviewPage(driver);
    }

    public CheckoutInfoPage continueExpectingError() {
        click(CONTINUE);
        visible(ERROR);
        return this;
    }

    public String errorMessage() {
        return text(ERROR);
    }
}
