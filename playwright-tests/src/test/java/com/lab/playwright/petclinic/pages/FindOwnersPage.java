package com.lab.playwright.petclinic.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class FindOwnersPage extends PetClinicPage {

    public FindOwnersPage(Page page) {
        super(page);
    }

    public static FindOwnersPage open(Page page) {
        page.navigate("/owners/find");
        return new FindOwnersPage(page);
    }

    public OwnersListPage searchForMany(String lastName) {
        search(lastName);
        return new OwnersListPage(page);
    }

    public OwnerDetailsPage searchForOne(String lastName) {
        search(lastName);
        return new OwnerDetailsPage(page);
    }

    public FindOwnersPage searchForNone(String lastName) {
        search(lastName);
        return this;
    }

    public Locator errorMessage() {
        return page.locator("#lastNameGroup .help-inline p");
    }

    public OwnerFormPage clickAddOwner() {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Add Owner")).click();
        return new OwnerFormPage(page);
    }

    private void search(String lastName) {
        // The label here has no for= attribute, so getByLabel() cannot find it; fall back to the id.
        page.locator("#lastName").fill(lastName);
        button("Find Owner").click();
    }
}
