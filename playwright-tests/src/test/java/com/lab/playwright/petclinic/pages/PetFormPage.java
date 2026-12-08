package com.lab.playwright.petclinic.pages;

import java.time.LocalDate;

import com.microsoft.playwright.Page;

public class PetFormPage extends PetClinicPage {

    public PetFormPage(Page page) {
        super(page);
    }

    public PetFormPage fill(String name, LocalDate birthDate, String type) {
        label("Name").fill(name);
        label("Birth Date").fill(birthDate.toString()); // fill() takes ISO dates for type="date"
        label("Type").selectOption(type);
        return this;
    }

    public OwnerDetailsPage submit() {
        button("Add Pet").click();
        return new OwnerDetailsPage(page);
    }
}
