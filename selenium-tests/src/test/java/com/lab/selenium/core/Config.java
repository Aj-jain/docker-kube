package com.lab.selenium.core;

import java.time.Duration;

/**
 * All runtime settings in one place. Lookup order: -DKEY=value, then the KEY environment variable,
 * then the default. Environment variables are what Docker (-e) and Kubernetes (ConfigMap/Secret) set.
 */
public final class Config {

    private Config() {
    }

    public static String get(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (value == null || value.isBlank()) {
            value = System.getenv(key);
        }
        return (value == null || value.isBlank()) ? defaultValue : value.trim();
    }

    public static String petclinicUrl() {
        return stripTrailingSlash(get("PETCLINIC_URL", "http://localhost:8080"));
    }

    public static String saucedemoUrl() {
        return stripTrailingSlash(get("SAUCEDEMO_URL", "https://www.saucedemo.com"));
    }

    /** Public demo credentials printed on the SauceDemo login page. */
    public static String sauceUsername() {
        return get("SAUCE_USERNAME", "standard_user");
    }

    public static String saucePassword() {
        return get("SAUCE_PASSWORD", "secret_sauce");
    }

    /** chrome | firefox */
    public static String browser() {
        return get("BROWSER", "chrome").toLowerCase();
    }

    public static String remoteUrl() {
        return get("REMOTE_URL", "");
    }
    
    public static boolean headless() {
        return Boolean.parseBoolean(get("HEADLESS", "true"));
    }

    public static Duration timeout() {
        return Duration.ofSeconds(Long.parseLong(get("TIMEOUT_SECONDS", "10")));
    }

    private static String stripTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
