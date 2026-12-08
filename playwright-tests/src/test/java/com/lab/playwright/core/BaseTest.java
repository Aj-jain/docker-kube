package com.lab.playwright.core;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.assertions.PlaywrightAssertions;

/**
 * Playwright's isolation model: one browser per test class (expensive, started once), and a new
 * BrowserContext per test (cheap, like a fresh incognito profile). Playwright objects are not
 * thread-safe, so each class owns its own Playwright instance and its methods run on one thread
 * (see junit-platform.properties).
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseTest {

    private Playwright playwright;
    private Browser browser;
    protected BrowserContext context;
    protected Page page;

    @RegisterExtension
    final FailureArtifacts failureArtifacts = new FailureArtifacts(() -> context, () -> page);

    /** Every page.navigate("/path") is resolved against this. */
    protected abstract String baseUrl();

    @BeforeAll
    void launchBrowser() {
        playwright = Playwright.create();
        // SauceDemo marks elements with data-test="..."; make page.getByTestId() use that attribute.
        playwright.selectors().setTestIdAttribute("data-test");
        browser = BrowserFactory.launch(playwright);
        PlaywrightAssertions.setDefaultAssertionTimeout(Config.timeout().toMillis());
    }

    @BeforeEach
    void newContext() {
        context = browser.newContext(new Browser.NewContextOptions()
                .setBaseURL(baseUrl())
                .setLocale("en-US")
                .setViewportSize(1280, 800));
        context.setDefaultTimeout(Config.timeout().toMillis());
        context.tracing().start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true));
        page = context.newPage();
    }

    @AfterEach
    void closeContext() {
        if (context != null) {
            context.close();
        }
    }

    @AfterAll
    void closeBrowser() {
        if (playwright != null) {
            playwright.close(); // also closes the browser
        }
    }
}
