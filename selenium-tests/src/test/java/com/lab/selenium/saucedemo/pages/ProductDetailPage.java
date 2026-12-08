package com.lab.selenium.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductDetailPage extends SauceDemoPage {

    private static final By NAME = dataTest("inventory-item-name");
    private static final By PRICE = dataTest("inventory-item-price");
    private static final By BACK = dataTest("back-to-products");

    public ProductDetailPage(WebDriver driver) {
        super(driver);
        visible(BACK);
    }

    public String name() {
        return text(NAME);
    }

    public String price() {
        return text(PRICE);
    }

    public InventoryPage backToProducts() {
        click(BACK);
        return new InventoryPage(driver);
    }
}
