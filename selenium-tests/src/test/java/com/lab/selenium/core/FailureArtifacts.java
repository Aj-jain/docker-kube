package com.lab.selenium.core;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Supplier;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * On test failure, saves a screenshot and the page HTML to target/failures/.
 * Runs right after the test method and before @AfterEach, so the browser is still open.
 */
public class FailureArtifacts implements AfterTestExecutionCallback {

    private static final Path DIR = Path.of("target", "failures");
    private final Supplier<WebDriver> driver;

    public FailureArtifacts(Supplier<WebDriver> driver) {
        this.driver = driver;
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        WebDriver current = driver.get();
        if (context.getExecutionException().isEmpty() || current == null) {
            return;
        }
        String name = context.getRequiredTestClass().getSimpleName() + "_" + context.getRequiredTestMethod().getName();
        try {
            Files.createDirectories(DIR);
            Files.write(DIR.resolve(name + ".png"), ((TakesScreenshot) current).getScreenshotAs(OutputType.BYTES));
            Files.writeString(DIR.resolve(name + ".html"), current.getPageSource());
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not save failure artifacts for " + name + ": " + e.getMessage());
        }
    }
}
