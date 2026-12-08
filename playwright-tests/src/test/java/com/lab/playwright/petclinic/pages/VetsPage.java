package com.lab.playwright.petclinic.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class VetsPage extends PetClinicPage {

    public VetsPage(Page page) {
        super(page);
    }

    public static VetsPage open(Page page) {
        page.navigate("/vets.html");
        return new VetsPage(page);
    }

    public Locator vetNames() {
        return page.locator("#vets tbody tr td:first-child");
    }

    public Locator specialtiesOf(String vetName) {
        return page.locator("#vets tr:has(td:first-child:text-is('" + vetName + "')) td:nth-child(2)");
    }

    public VetsPage goToPage(int pageNumber) {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName(String.valueOf(pageNumber)).setExact(true))
                .click();
        return this;
    }
}
