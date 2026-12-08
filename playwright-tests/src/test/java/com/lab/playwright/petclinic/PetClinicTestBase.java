package com.lab.playwright.petclinic;

import org.junit.jupiter.api.Tag;

import com.lab.playwright.core.BaseTest;
import com.lab.playwright.core.Config;

/** @Tag is inherited, so every PetClinic test can be selected with -Dgroups=petclinic. */
@Tag("petclinic")
abstract class PetClinicTestBase extends BaseTest {

    @Override
    protected String baseUrl() {
        return Config.petclinicUrl();
    }
}
