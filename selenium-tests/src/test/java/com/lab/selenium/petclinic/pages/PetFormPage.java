package com.lab.selenium.petclinic.pages;

import java.time.LocalDate;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class PetFormPage extends PetClinicPage {

    private static final By NAME = By.id("name");
    private static final By BIRTH_DATE = By.id("birthDate");
    private static final By TYPE = By.id("type");
    private static final By SUBMIT = By.cssSelector("form button[type='submit']");

    public PetFormPage(WebDriver driver) {
        super(driver);
        waitForHeading("New Pet");
    }

    public PetFormPage fill(String name, LocalDate birthDate, String type) {
        type(NAME, name);
        setDate(BIRTH_DATE, birthDate);
        new Select(visible(TYPE)).selectByVisibleText(type);
        return this;
    }

    public OwnerDetailsPage submit() {
        click(SUBMIT);
        return new OwnerDetailsPage(driver);
    }
}
