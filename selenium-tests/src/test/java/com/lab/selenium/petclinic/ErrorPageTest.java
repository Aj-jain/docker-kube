package com.lab.selenium.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.lab.selenium.petclinic.pages.ErrorPage;
import com.lab.selenium.petclinic.pages.HomePage;

class ErrorPageTest extends PetClinicTestBase {

    @Test
    void crashLinkShowsFriendlyErrorPage() {
        ErrorPage error = HomePage.open(driver).triggerError();

        assertThat(error.heading()).isEqualTo("Something happened...");
    }
}
