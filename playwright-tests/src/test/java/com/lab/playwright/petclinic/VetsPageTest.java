package com.lab.playwright.petclinic;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.junit.jupiter.api.Test;

import com.lab.playwright.petclinic.pages.VetsPage;
import com.microsoft.playwright.Locator;

class VetsPageTest extends PetClinicTestBase {

    @Test
    void listsVetsWithTheirSpecialties() {
        VetsPage vets = VetsPage.open(page);

        assertThat(vets.vetNames().filter(new Locator.FilterOptions().setHasText("James Carter")))
                .hasCount(1);
        assertThat(vets.specialtiesOf("Linda Douglas")).containsText("surgery");
        assertThat(vets.specialtiesOf("Linda Douglas")).containsText("dentistry");
        assertThat(vets.specialtiesOf("James Carter")).hasText("none");
    }

    @Test
    void paginatesFiveVetsPerPage() {
        VetsPage vets = VetsPage.open(page);
        assertThat(vets.vetNames()).hasCount(5);

        vets.goToPage(2);

        assertThat(vets.vetNames()).hasText(new String[] {"Sharon Jenkins"});
    }
}
