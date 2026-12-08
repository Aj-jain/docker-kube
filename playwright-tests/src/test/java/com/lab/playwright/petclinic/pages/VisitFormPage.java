package com.lab.playwright.petclinic.pages;

import java.time.LocalDate;

import com.microsoft.playwright.Page;

public class VisitFormPage extends PetClinicPage {

    public VisitFormPage(Page page) {
        super(page);
    }

    public VisitFormPage fill(LocalDate date, String description) {
        label("Date").fill(date.toString());
        label("Description").fill(description);
        return this;
    }

    public OwnerDetailsPage submit() {
        button("Add Visit").click();
        return new OwnerDetailsPage(page);
    }
}
