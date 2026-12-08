package com.lab.selenium.petclinic.pages;

import java.time.LocalDate;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class VisitFormPage extends PetClinicPage {

    private static final By DATE = By.id("date");
    private static final By DESCRIPTION = By.id("description");
    private static final By SUBMIT = By.cssSelector("form button[type='submit']");

    public VisitFormPage(WebDriver driver) {
        super(driver);
        waitForHeading("New Visit");
    }

    public VisitFormPage fill(LocalDate date, String description) {
        setDate(DATE, date);
        type(DESCRIPTION, description);
        return this;
    }

    public OwnerDetailsPage submit() {
        click(SUBMIT);
        return new OwnerDetailsPage(driver);
    }
}
