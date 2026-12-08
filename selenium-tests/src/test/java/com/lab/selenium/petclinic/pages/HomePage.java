package com.lab.selenium.petclinic.pages;

import org.openqa.selenium.WebDriver;

public class HomePage extends PetClinicPage {

    public HomePage(WebDriver driver) {
        super(driver);
        waitForHeading("Welcome");
    }

    public static HomePage open(WebDriver driver) {
        open(driver, "/");
        return new HomePage(driver);
    }
}
