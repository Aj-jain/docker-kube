package com.lab.playwright.core;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

/**
 * Launches one of Playwright's bundled browsers. Their binaries are pinned to the Playwright version
 * (downloaded on first run), which is why the official Docker image tag must match the Maven version.
 */
public final class BrowserFactory {

    private BrowserFactory() {
    }

    public static Browser launch(Playwright playwright) {
        BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(Config.headless());
        return switch (Config.browser()) {
            case "chromium" -> playwright.chromium().launch(options);
            case "firefox" -> playwright.firefox().launch(options);
            case "webkit" -> playwright.webkit().launch(options);
            default -> throw new IllegalArgumentException("Unsupported BROWSER: " + Config.browser());
        };
    }
}
