package com.lab.playwright.petclinic.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class OwnerDetailsPage extends PetClinicPage {

    public OwnerDetailsPage(Page page) {
        super(page);
    }

    public Locator ownerName() {
        return ownerField("Name");
    }

    public Locator address() {
        return ownerField("Address");
    }

    public Locator city() {
        return ownerField("City");
    }

    public Locator telephone() {
        return ownerField("Telephone");
    }

    /** Flash message; the page hides it with JavaScript after 3 seconds. */
    public Locator successMessage() {
        return page.locator("#success-message");
    }

    public PetFormPage clickAddNewPet() {
        page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Add New Pet")).click();
        return new PetFormPage(page);
    }

    public Locator petNames() {
        return page.locator("dl dt:text-is('Name') + dd");
    }

    public VisitFormPage clickAddVisit(String petName) {
        petRow(petName).getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName("Add Visit")).click();
        return new VisitFormPage(page);
    }

    public Locator visitDescriptions(String petName) {
        return petRow(petName).locator("table.table-condensed tr:not(:has(a)) td:nth-child(2)");
    }

    private Locator ownerField(String label) {
        return page.locator("table").first().locator("tr:has(th:text-is('" + label + "')) td");
    }

    /** The outer table row that holds one pet (and its visits). */
    private Locator petRow(String petName) {
        return page.locator("tr:has(dd:text-is('" + petName + "'))");
    }
}
