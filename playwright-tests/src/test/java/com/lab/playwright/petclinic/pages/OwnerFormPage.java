package com.lab.playwright.petclinic.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class OwnerFormPage extends PetClinicPage {

    public OwnerFormPage(Page page) {
        super(page);
    }

    public OwnerFormPage fill(String firstName, String lastName, String address, String city, String telephone) {
        label("First Name").fill(firstName);
        label("Last Name").fill(lastName);
        label("Address").fill(address);
        label("City").fill(city);
        label("Telephone").fill(telephone);
        return this;
    }

    public OwnerDetailsPage submit() {
        button("Add Owner").click();
        return new OwnerDetailsPage(page);
    }

    public OwnerFormPage submitExpectingErrors() {
        button("Add Owner").click();
        return this;
    }

    public Locator fieldError(String fieldId) {
        return page.locator("div.col-sm-10:has(#" + fieldId + ") .help-inline");
    }
}
