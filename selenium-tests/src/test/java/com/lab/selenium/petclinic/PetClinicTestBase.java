package com.lab.selenium.petclinic;

import org.junit.jupiter.api.Tag;

import com.lab.selenium.core.BaseTest;

/** @Tag is inherited, so every PetClinic test can be selected with -Dgroups=petclinic. */
@Tag("petclinic")
abstract class PetClinicTestBase extends BaseTest {
}
