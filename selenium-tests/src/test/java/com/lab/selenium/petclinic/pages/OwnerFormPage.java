package com.lab.selenium.petclinic.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class OwnerFormPage extends PetClinicPage {

    private static final By FIRST_NAME = By.id("firstName");
    private static final By LAST_NAME = By.id("lastName");
    private static final By ADDRESS = By.id("address");
    private static final By CITY = By.id("city");
    private static final By TELEPHONE = By.id("telephone");
    private static final By SUBMIT = By.cssSelector("#add-owner-form button[type='submit']");

    public OwnerFormPage(WebDriver driver) {
        super(driver);
        waitForHeading("Owner");
    }

    public OwnerFormPage fill(String firstName, String lastName, String address, String city, String telephone) {
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(ADDRESS, address);
        type(CITY, city);
        type(TELEPHONE, telephone);
        return this;
    }

    public OwnerDetailsPage submit() {
        click(SUBMIT);
        return new OwnerDetailsPage(driver);
    }

    public OwnerFormPage submitExpectingErrors() {
        click(SUBMIT);
        visible(By.cssSelector(".has-error"));
        return this;
    }

    /** Validation message shown under one field, e.g. fieldError("telephone"). */
    public String fieldError(String fieldId) {
        return text(By.cssSelector("div.col-sm-10:has(#" + fieldId + ") .help-inline"));
    }
}
