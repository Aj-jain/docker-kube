package com.lab.selenium.petclinic.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class VetsPage extends PetClinicPage {

    private static final By VET_NAMES = By.cssSelector("#vets tbody tr td:first-child");

    public VetsPage(WebDriver driver) {
        super(driver);
        waitForHeading("Veterinarians");
    }

    public static VetsPage open(WebDriver driver) {
        open(driver, "/vets.html");
        return new VetsPage(driver);
    }

    public List<String> vetNames() {
        return texts(VET_NAMES);
    }

    public String specialtiesOf(String vetName) {
        return text(By.xpath("//table[@id='vets']//tr[td[1][normalize-space()='" + vetName + "']]/td[2]"));
    }

    public VetsPage goToPage(int pageNumber) {
        String firstVetBefore = vetNames().get(0);
        click(By.xpath("//a[normalize-space()='" + pageNumber + "']"));
        wait.until(d -> !vetNames().get(0).equals(firstVetBefore));
        return this;
    }
}
