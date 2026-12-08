package com.lab.selenium.core;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.openqa.selenium.WebDriver;

/** One fresh browser per test: full isolation (cookies, storage), at the cost of browser start-up time. */
public abstract class BaseTest {

    protected WebDriver driver;

    @RegisterExtension
    final FailureArtifacts failureArtifacts = new FailureArtifacts(() -> driver);

    @BeforeEach
    void startBrowser() {
        driver = DriverFactory.create();
    }

    @AfterEach
    void stopBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }
}
