package com.lab.selenium.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.lab.selenium.core.TestData;
import com.lab.selenium.petclinic.pages.FindOwnersPage;
import com.lab.selenium.petclinic.pages.OwnerDetailsPage;
import com.lab.selenium.petclinic.pages.OwnerFormPage;

class OwnerTest extends PetClinicTestBase {

    @Test
    void addOwnerShowsOwnerDetails() {
        String lastName = TestData.unique("Owner");

        OwnerDetailsPage owner = FindOwnersPage.open(driver)
                .clickAddOwner()
                .fill("Ada", lastName, "1 Test Street", "Pune", "9876543210")
                .submit();

        assertThat(owner.successMessage()).isEqualTo("New Owner Created");
        assertThat(owner.ownerName()).isEqualTo("Ada " + lastName);
        assertThat(owner.address()).isEqualTo("1 Test Street");
        assertThat(owner.telephone()).isEqualTo("9876543210");
    }

    @Test
    void newOwnerCanBeFoundBySearch() {
        String lastName = TestData.unique("Search");
        FindOwnersPage.open(driver).clickAddOwner()
                .fill("Grace", lastName, "2 Test Street", "Pune", "9876543210")
                .submit();

        OwnerDetailsPage found = FindOwnersPage.open(driver).searchForOne(lastName);

        assertThat(found.ownerName()).isEqualTo("Grace " + lastName);
    }

    @Test
    void invalidTelephoneShowsValidationError() {
        OwnerFormPage form = FindOwnersPage.open(driver)
                .clickAddOwner()
                .fill("Bad", TestData.unique("Phone"), "3 Test Street", "Pune", "12ab")
                .submitExpectingErrors();

        assertThat(form.fieldError("telephone")).isEqualTo("Telephone must be a 10-digit number");
    }
}
