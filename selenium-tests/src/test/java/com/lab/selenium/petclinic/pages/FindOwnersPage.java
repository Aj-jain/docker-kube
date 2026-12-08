package com.lab.selenium.petclinic.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class FindOwnersPage extends PetClinicPage {

    private static final By LAST_NAME = By.id("lastName");
    private static final By FIND_BUTTON = By.cssSelector("#search-owner-form button[type='submit']");
    private static final By ADD_OWNER = By.cssSelector("a[href='/owners/new']");
    private static final By ERROR = By.cssSelector("#lastNameGroup .help-inline p");

    public FindOwnersPage(WebDriver driver) {
        super(driver);
        waitForHeading("Find Owners");
    }

    public static FindOwnersPage open(WebDriver driver) {
        open(driver, "/owners/find");
        return new FindOwnersPage(driver);
    }

    /** Several owners match: the app shows the owners table. */
    public OwnersListPage searchForMany(String lastName) {
        search(lastName);
        return new OwnersListPage(driver);
    }

    /** Exactly one owner matches: the app redirects straight to that owner. */
    public OwnerDetailsPage searchForOne(String lastName) {
        search(lastName);
        return new OwnerDetailsPage(driver);
    }

    /** No owner matches: the app stays on this page and shows a validation message. */
    public FindOwnersPage searchForNone(String lastName) {
        search(lastName);
        visible(ERROR);
        return this;
    }

    public String errorMessage() {
        return text(ERROR);
    }

    public OwnerFormPage clickAddOwner() {
        click(ADD_OWNER);
        return new OwnerFormPage(driver);
    }

    private void search(String lastName) {
        type(LAST_NAME, lastName);
        click(FIND_BUTTON);
    }
}
