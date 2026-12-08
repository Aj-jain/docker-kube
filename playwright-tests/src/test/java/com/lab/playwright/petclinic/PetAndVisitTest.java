package com.lab.playwright.petclinic;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.lab.playwright.core.TestData;
import com.lab.playwright.petclinic.pages.FindOwnersPage;
import com.lab.playwright.petclinic.pages.OwnerDetailsPage;

class PetAndVisitTest extends PetClinicTestBase {

    private OwnerDetailsPage owner;

    /** Each test gets its own new owner, so tests never depend on each other's data. */
    @BeforeEach
    void createOwner() {
        owner = FindOwnersPage.open(page)
                .clickAddOwner()
                .fill("Pet", TestData.unique("Parent"), "4 Test Street", "Pune", "9876543210")
                .submit();
        assertThat(owner.heading()).hasText("Owner Information");
    }

    @Test
    void addPetToOwner() {
        owner = owner.clickAddNewPet()
                .fill("Rex", LocalDate.now().minusYears(2), "dog")
                .submit();

        assertThat(owner.successMessage()).hasText("New Pet has been Added");
        assertThat(owner.petNames()).hasText(new String[] {"Rex"});
    }

    @Test
    void bookVisitForPet() {
        owner = owner.clickAddNewPet()
                .fill("Milo", LocalDate.now().minusYears(1), "cat")
                .submit()
                .clickAddVisit("Milo")
                .fill(LocalDate.now().plusDays(7), "Annual vaccination")
                .submit();

        assertThat(owner.successMessage()).hasText("Your visit has been booked");
        assertThat(owner.visitDescriptions("Milo")).hasText(new String[] {"Annual vaccination"});
    }
}
