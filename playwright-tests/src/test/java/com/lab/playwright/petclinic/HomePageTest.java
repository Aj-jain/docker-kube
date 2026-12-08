package com.lab.playwright.petclinic;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.lab.playwright.petclinic.pages.HomePage;

class HomePageTest extends PetClinicTestBase {

    @Test
    @Tag("smoke")
    void showsWelcomeMessage() {
        HomePage home = HomePage.open(page);

        assertThat(home.heading()).hasText("Welcome");
        assertThat(page).hasTitle("PetClinic :: a Spring Framework demonstration");
    }

    @Test
    void navigatesToEachSectionFromMenu() {
        HomePage home = HomePage.open(page);

        assertThat(home.goToFindOwners().heading()).hasText("Find Owners");
        assertThat(home.goToVets().heading()).hasText("Veterinarians");
        assertThat(home.goToHome().heading()).hasText("Welcome");
    }
}
