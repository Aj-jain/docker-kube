package com.lab.selenium.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.lab.selenium.core.TestData;
import com.lab.selenium.petclinic.pages.FindOwnersPage;
import com.lab.selenium.petclinic.pages.OwnerDetailsPage;

class PetAndVisitTest extends PetClinicTestBase {

    private OwnerDetailsPage owner;

    /** Each test gets its own new owner, so tests never depend on each other's data. */
    @BeforeEach
    void createOwner() {
        owner = FindOwnersPage.open(driver)
                .clickAddOwner()
                .fill("Pet", TestData.unique("Parent"), "4 Test Street", "Pune", "9876543210")
                .submit();
    }

    @Test
    void addPetToOwner() {
        owner = owner.clickAddNewPet()
                .fill("Rex", LocalDate.now().minusYears(2), "dog")
                .submit();

        assertThat(owner.successMessage()).isEqualTo("New Pet has been Added");
        assertThat(owner.petNames()).containsExactly("Rex");
    }

    @Test
    void bookVisitForPet() {
        owner = owner.clickAddNewPet()
                .fill("Milo", LocalDate.now().minusYears(1), "cat")
                .submit()
                .clickAddVisit("Milo")
                .fill(LocalDate.now().plusDays(7), "Annual vaccination")
                .submit();

        assertThat(owner.successMessage()).isEqualTo("Your visit has been booked");
        assertThat(owner.visitDescriptions("Milo")).containsExactly("Annual vaccination");
    }
}
