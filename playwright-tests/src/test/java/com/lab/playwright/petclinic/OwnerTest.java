package com.lab.playwright.petclinic;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.junit.jupiter.api.Test;

import com.lab.playwright.core.TestData;
import com.lab.playwright.petclinic.pages.FindOwnersPage;
import com.lab.playwright.petclinic.pages.OwnerDetailsPage;
import com.lab.playwright.petclinic.pages.OwnerFormPage;

class OwnerTest extends PetClinicTestBase {

    @Test
    void addOwnerShowsOwnerDetails() {
        String lastName = TestData.unique("Owner");

        OwnerDetailsPage owner = FindOwnersPage.open(page)
                .clickAddOwner()
                .fill("Ada", lastName, "1 Test Street", "Pune", "9876543210")
                .submit();

        assertThat(owner.successMessage()).hasText("New Owner Created");
        assertThat(owner.ownerName()).hasText("Ada " + lastName);
        assertThat(owner.address()).hasText("1 Test Street");
        assertThat(owner.telephone()).hasText("9876543210");
    }

    @Test
    void newOwnerCanBeFoundBySearch() {
        String lastName = TestData.unique("Search");
        OwnerDetailsPage created = FindOwnersPage.open(page).clickAddOwner()
                .fill("Grace", lastName, "2 Test Street", "Pune", "9876543210")
                .submit();
        assertThat(created.heading()).hasText("Owner Information"); // wait for the save to finish

        OwnerDetailsPage found = FindOwnersPage.open(page).searchForOne(lastName);

        assertThat(found.ownerName()).hasText("Grace " + lastName);
    }

    @Test
    void invalidTelephoneShowsValidationError() {
        OwnerFormPage form = FindOwnersPage.open(page)
                .clickAddOwner()
                .fill("Bad", TestData.unique("Phone"), "3 Test Street", "Pune", "12ab")
                .submitExpectingErrors();

        assertThat(form.fieldError("telephone")).hasText("Telephone must be a 10-digit number");
    }
}
