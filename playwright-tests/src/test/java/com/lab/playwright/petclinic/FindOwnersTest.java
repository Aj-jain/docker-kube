package com.lab.playwright.petclinic;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.lab.playwright.petclinic.pages.FindOwnersPage;
import com.lab.playwright.petclinic.pages.OwnerDetailsPage;
import com.lab.playwright.petclinic.pages.OwnersListPage;

class FindOwnersTest extends PetClinicTestBase {

    @Test
    @Tag("smoke")
    void searchByLastNameListsAllMatches() {
        OwnersListPage results = FindOwnersPage.open(page).searchForMany("Davis");

        assertThat(results.ownerNames()).hasText(new String[] {"Betty Davis", "Harold Davis"});
    }

    @Test
    void uniqueLastNameOpensOwnerDetails() {
        OwnerDetailsPage owner = FindOwnersPage.open(page).searchForOne("Franklin");

        assertThat(owner.ownerName()).hasText("George Franklin");
        assertThat(owner.city()).hasText("Madison");
    }

    @Test
    void unknownLastNameShowsNotFound() {
        FindOwnersPage findOwners = FindOwnersPage.open(page).searchForNone("Nobodyhere");

        assertThat(findOwners.errorMessage()).hasText("has not been found");
    }
}
