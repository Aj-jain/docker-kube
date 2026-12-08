package com.lab.selenium.saucedemo.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends SauceDemoPage {

    private static final By CART_LIST = dataTest("cart-list");
    private static final By ITEM_NAMES = dataTest("inventory-item-name");
    private static final By CHECKOUT = dataTest("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
        visible(CART_LIST);
    }

    public List<String> itemNames() {
        return isPresent(ITEM_NAMES) ? texts(ITEM_NAMES) : List.of();
    }

    public CartPage remove(String productName) {
        By item = By.xpath(InventoryPage.itemCard(productName));
        click(By.xpath(InventoryPage.itemCard(productName) + "//button"));
        wait.until(d -> d.findElements(item).isEmpty());
        return this;
    }

    public CheckoutInfoPage checkout() {
        click(CHECKOUT);
        return new CheckoutInfoPage(driver);
    }
}
