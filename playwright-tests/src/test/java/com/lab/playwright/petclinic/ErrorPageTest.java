package com.lab.playwright.petclinic;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.junit.jupiter.api.Test;

import com.lab.playwright.petclinic.pages.ErrorPage;
import com.lab.playwright.petclinic.pages.HomePage;

class ErrorPageTest extends PetClinicTestBase {

    @Test
    void crashLinkShowsFriendlyErrorPage() {
        ErrorPage error = HomePage.open(page).triggerError();

        assertThat(error.heading()).hasText("Something happened...");
    }
}
