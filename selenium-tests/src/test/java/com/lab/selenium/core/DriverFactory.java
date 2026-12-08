package com.lab.selenium.core;

import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import java.net.MalformedURLException;
import java.net.URI;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * Creates a local browser. Selenium Manager (built into Selenium 4) finds or downloads the matching
 * chromedriver/geckodriver, so no manual driver setup is needed.
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver create() {
        
        if (!Config.remoteUrl().isEmpty()) {
            return remoteDriver(Config.remoteUrl());
        }
        return switch (Config.browser()) {
            case "chrome" -> new ChromeDriver(chromeOptions());
            case "firefox" -> new FirefoxDriver(firefoxOptions());
            default -> throw new IllegalArgumentException("Unsupported BROWSER: " + Config.browser());
        };
    }

    private static WebDriver remoteDriver(String url) {
        MutableCapabilities options = switch (Config.browser()) {
            case "chrome" -> chromeOptions();
            case "firefox" -> firefoxOptions();
            default -> throw new IllegalArgumentException("Unsupported BROWSER: " + Config.browser());
        };
        try {
            return new RemoteWebDriver(URI.create(url).toURL(), options);
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Bad REMOTE_URL: " + url, e);
        }
    }

    static ChromeOptions chromeOptions() {
        ChromeOptions options = new ChromeOptions();
        if (Config.headless()) {
            options.addArguments("--headless=new");
        }
        // Fixed size and language keep screenshots and app text identical on every machine.
        options.addArguments("--window-size=1280,800", "--lang=en-US");
        // Stop Chrome's "change your password" leak warning popping up on the demo password.
        options.setExperimentalOption("prefs", Map.of(
                "credentials_enable_service", false,
                "profile.password_manager_enabled", false,
                "profile.password_manager_leak_detection", false));
        return options;
    }

    static FirefoxOptions firefoxOptions() {
        FirefoxOptions options = new FirefoxOptions();
        if (Config.headless()) {
            options.addArguments("-headless");
        }
        options.addArguments("-width=1280", "-height=800");
        options.addPreference("intl.accept_languages", "en-US");
        return options;
    }
}
