package com.lab.playwright.petclinic.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

/**
 * Shared layout of every PetClinic page. Page objects hand Locators to the tests, and the tests use
 * Playwright's web-first assertions, which retry until the page catches up. That is why these
 * classes need none of the explicit "wait until loaded" code the Selenium versions have.
 */
public abstract class PetClinicPage {

    protected final Page page;

    protected PetClinicPage(Page page) {
        this.page = page;
    }

    public Locator heading() {
        return page.locator("h2").first();
    }

    public HomePage goToHome() {
        navLink("Home").click();
        return new HomePage(page);
    }

    public FindOwnersPage goToFindOwners() {
        navLink("Find Owners").click();
        return new FindOwnersPage(page);
    }

    public VetsPage goToVets() {
        navLink("Veterinarians").click();
        return new VetsPage(page);
    }

    public ErrorPage triggerError() {
        navLink("Error").click();
        return new ErrorPage(page);
    }

    private Locator navLink(String name) {
        // Not exact: the Font Awesome icon in each link adds a CSS ::before glyph to its accessible name.
        return page.locator("nav").getByRole(AriaRole.LINK, new Locator.GetByRoleOptions().setName(name));
    }

    protected Locator button(String name) {
        return page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName(name).setExact(true));
    }

    protected Locator label(String text) {
        return page.getByLabel(text, new Page.GetByLabelOptions().setExact(true));
    }
}
