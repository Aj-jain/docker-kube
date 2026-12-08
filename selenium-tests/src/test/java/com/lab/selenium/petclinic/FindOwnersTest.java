package com.lab.selenium.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.lab.selenium.petclinic.pages.FindOwnersPage;
import com.lab.selenium.petclinic.pages.OwnerDetailsPage;
import com.lab.selenium.petclinic.pages.OwnersListPage;

class FindOwnersTest extends PetClinicTestBase {

    @Test
    @Tag("smoke")
    void searchByLastNameListsAllMatches() {
        OwnersListPage results = FindOwnersPage.open(driver).searchForMany("Davis");

        assertThat(results.ownerNames()).containsExactlyInAnyOrder("Betty Davis", "Harold Davis");
    }

    @Test
    void uniqueLastNameOpensOwnerDetails() {
        OwnerDetailsPage owner = FindOwnersPage.open(driver).searchForOne("Franklin");

        assertThat(owner.ownerName()).isEqualTo("George Franklin");
        assertThat(owner.city()).isEqualTo("Madison");
    }

    @Test
    void unknownLastNameShowsNotFound() {
        FindOwnersPage page = FindOwnersPage.open(driver).searchForNone("Nobodyhere");

        assertThat(page.errorMessage()).isEqualTo("has not been found");
    }
}
