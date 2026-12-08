package com.lab.playwright.petclinic.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class OwnersListPage extends PetClinicPage {

    public OwnersListPage(Page page) {
        super(page);
    }

    public Locator ownerNames() {
        return page.locator("#owners tbody tr td:first-child a");
    }
}
