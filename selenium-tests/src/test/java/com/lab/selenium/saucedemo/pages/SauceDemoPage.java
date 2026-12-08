package com.lab.selenium.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.lab.selenium.core.BasePage;

/** SauceDemo marks its elements with data-test attributes: the most stable kind of locator. */
public abstract class SauceDemoPage extends BasePage {

    protected SauceDemoPage(WebDriver driver) {
        super(driver);
    }

    protected static By dataTest(String id) {
        return By.cssSelector("[data-test='" + id + "']");
    }
}
