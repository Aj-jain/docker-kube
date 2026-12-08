package com.lab.selenium.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.lab.selenium.petclinic.pages.HomePage;

class HomePageTest extends PetClinicTestBase {

    @Test
    @Tag("smoke")
    void showsWelcomeMessage() {
        HomePage home = HomePage.open(driver);

        assertThat(home.heading()).isEqualTo("Welcome");
        assertThat(home.pageTitle()).isEqualTo("PetClinic :: a Spring Framework demonstration");
    }

    @Test
    void navigatesToEachSectionFromMenu() {
        HomePage home = HomePage.open(driver);

        assertThat(home.goToFindOwners().heading()).isEqualTo("Find Owners");
        assertThat(home.goToVets().heading()).isEqualTo("Veterinarians");
        assertThat(home.goToHome().heading()).isEqualTo("Welcome");
    }
}
