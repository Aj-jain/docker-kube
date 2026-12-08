package com.lab.selenium.petclinic.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import com.lab.selenium.core.BasePage;
import com.lab.selenium.core.Config;

/** Shared layout of every PetClinic page: top navigation bar and the page heading. */
public abstract class PetClinicPage extends BasePage {

    private static final By HEADING = By.cssSelector("h2");
    private static final By NAV_HOME = By.cssSelector("a.nav-link[href='/']");
    private static final By NAV_FIND_OWNERS = By.cssSelector("a.nav-link[href='/owners/find']");
    private static final By NAV_VETS = By.cssSelector("a.nav-link[href='/vets.html']");
    private static final By NAV_ERROR = By.cssSelector("a.nav-link[href='/oups']");

    protected PetClinicPage(WebDriver driver) {
        super(driver);
    }

    protected static void open(WebDriver driver, String path) {
        driver.get(Config.petclinicUrl() + path);
    }

    public String heading() {
        return text(HEADING);
    }

    public HomePage goToHome() {
        click(NAV_HOME);
        return new HomePage(driver);
    }

    public FindOwnersPage goToFindOwners() {
        click(NAV_FIND_OWNERS);
        return new FindOwnersPage(driver);
    }

    public VetsPage goToVets() {
        click(NAV_VETS);
        return new VetsPage(driver);
    }

    public ErrorPage triggerError() {
        click(NAV_ERROR);
        return new ErrorPage(driver);
    }

    /** Waits until the page's h2 shows the expected text, i.e. the new page has actually loaded. */
    protected void waitForHeading(String expected) {
        wait.until(d -> d.findElements(HEADING).stream().anyMatch(h -> h.getText().trim().equals(expected)));
    }
}
