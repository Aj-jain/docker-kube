package com.lab.selenium.saucedemo.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class InventoryPage extends SauceDemoPage {

    private static final By LIST = dataTest("inventory-list");
    private static final By TITLE = dataTest("title");
    private static final By ITEM_NAMES = dataTest("inventory-item-name");
    private static final By ITEM_PRICES = dataTest("inventory-item-price");
    private static final By SORT = dataTest("product-sort-container");
    private static final By CART_BADGE = dataTest("shopping-cart-badge");
    private static final By CART_LINK = dataTest("shopping-cart-link");
    private static final By MENU = By.id("react-burger-menu-btn");
    private static final By LOGOUT = dataTest("logout-sidebar-link");

    public InventoryPage(WebDriver driver) {
        super(driver);
        visible(LIST);
    }

    public String title() {
        return text(TITLE);
    }

    public List<String> productNames() {
        return texts(ITEM_NAMES);
    }

    public List<Double> productPrices() {
        return texts(ITEM_PRICES).stream().map(p -> Double.parseDouble(p.replace("$", ""))).toList();
    }

    /** Option values: az, za, lohi, hilo. */
    public InventoryPage sortBy(String optionValue) {
        new Select(visible(SORT)).selectByValue(optionValue);
        return this;
    }

    public InventoryPage addToCart(String productName) {
        click(By.xpath(itemCard(productName) + "//button"));
        return this;
    }

    public String cartBadgeCount() {
        return isPresent(CART_BADGE) ? text(CART_BADGE) : "";
    }

    public ProductDetailPage openProduct(String productName) {
        click(By.xpath(itemCard(productName) + "//*[@data-test='inventory-item-name']"));
        return new ProductDetailPage(driver);
    }

    public CartPage openCart() {
        click(CART_LINK);
        return new CartPage(driver);
    }

    public LoginPage logout() {
        click(MENU);
        click(LOGOUT); // waits for the slide-in menu animation to make the link clickable
        return new LoginPage(driver);
    }

    static String itemCard(String productName) {
        return "//*[@data-test='inventory-item'][.//*[@data-test='inventory-item-name' and normalize-space()='"
                + productName + "']]";
    }
}
