package com.lab.selenium.petclinic.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class OwnersListPage extends PetClinicPage {

    private static final By OWNER_NAMES = By.cssSelector("#owners tbody tr td:first-child a");

    public OwnersListPage(WebDriver driver) {
        super(driver);
        waitForHeading("Owners");
    }

    public List<String> ownerNames() {
        return texts(OWNER_NAMES);
    }
}
