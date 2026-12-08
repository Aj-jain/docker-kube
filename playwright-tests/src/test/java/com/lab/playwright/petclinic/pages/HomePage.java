package com.lab.playwright.petclinic.pages;

import com.microsoft.playwright.Page;

public class HomePage extends PetClinicPage {

    public HomePage(Page page) {
        super(page);
    }

    public static HomePage open(Page page) {
        page.navigate("/");
        return new HomePage(page);
    }
}
