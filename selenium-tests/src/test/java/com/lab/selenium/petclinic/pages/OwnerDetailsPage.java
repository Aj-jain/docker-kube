package com.lab.selenium.petclinic.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class OwnerDetailsPage extends PetClinicPage {

    private static final By SUCCESS = By.id("success-message");
    private static final By ADD_PET = By.cssSelector("a[href$='/pets/new']");
    private static final By PET_NAMES = By.xpath("//dl/dt[text()='Name']/following-sibling::dd[1]");

    public OwnerDetailsPage(WebDriver driver) {
        super(driver);
        waitForHeading("Owner Information");
    }

    public String ownerName() {
        return ownerField("Name");
    }

    public String address() {
        return ownerField("Address");
    }

    public String city() {
        return ownerField("City");
    }

    public String telephone() {
        return ownerField("Telephone");
    }

    /** Flash message; the page hides it with JavaScript after 3 seconds. */
    public String successMessage() {
        return text(SUCCESS);
    }

    public PetFormPage clickAddNewPet() {
        click(ADD_PET);
        return new PetFormPage(driver);
    }

    public List<String> petNames() {
        return isPresent(PET_NAMES) ? texts(PET_NAMES) : List.of();
    }

    public VisitFormPage clickAddVisit(String petName) {
        click(By.xpath(petRow(petName) + "//a[text()='Add Visit']"));
        return new VisitFormPage(driver);
    }

    public List<String> visitDescriptions(String petName) {
        By descriptions = By.xpath(petRow(petName) + "//table[contains(@class,'table-condensed')]//tr[not(.//a)]/td[2]");
        return isPresent(descriptions) ? texts(descriptions) : List.of();
    }

    private String ownerField(String label) {
        return text(By.xpath("//table[1]//th[text()='" + label + "']/following-sibling::td"));
    }

    /** The outer table row that holds one pet (and its visits). */
    private static String petRow(String petName) {
        return "//tr[.//dd[normalize-space()='" + petName + "']]";
    }
}
