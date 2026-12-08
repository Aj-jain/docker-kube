package com.lab.selenium.petclinic.pages;

import org.openqa.selenium.WebDriver;

public class ErrorPage extends PetClinicPage {

    public ErrorPage(WebDriver driver) {
        super(driver);
        waitForHeading("Something happened...");
    }
}
