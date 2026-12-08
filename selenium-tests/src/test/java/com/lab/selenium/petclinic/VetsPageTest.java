package com.lab.selenium.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.lab.selenium.petclinic.pages.VetsPage;

class VetsPageTest extends PetClinicTestBase {

    @Test
    void listsVetsWithTheirSpecialties() {
        VetsPage vets = VetsPage.open(driver);

        assertThat(vets.vetNames()).contains("James Carter", "Linda Douglas");
        assertThat(vets.specialtiesOf("Linda Douglas")).contains("surgery", "dentistry");
        assertThat(vets.specialtiesOf("James Carter")).isEqualTo("none");
    }

    @Test
    void paginatesFiveVetsPerPage() {
        VetsPage vets = VetsPage.open(driver);
        assertThat(vets.vetNames()).hasSize(5);

        vets.goToPage(2);

        assertThat(vets.vetNames()).containsExactly("Sharon Jenkins");
    }
}
