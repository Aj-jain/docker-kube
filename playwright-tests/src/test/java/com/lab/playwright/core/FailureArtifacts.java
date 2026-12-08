package com.lab.playwright.core;

import java.nio.file.Path;
import java.util.function.Supplier;

import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Tracing;

/**
 * On failure, saves a screenshot and a Playwright trace to target/failures/.
 * Open a trace with: mvn -pl playwright-tests exec:java -Dexec.args="show-trace target/failures/X.zip"
 * Runs before @AfterEach, so the context is still open.
 */
public class FailureArtifacts implements AfterTestExecutionCallback {

    private static final Path DIR = Path.of("target", "failures");
    private final Supplier<BrowserContext> context;
    private final Supplier<Page> page;

    public FailureArtifacts(Supplier<BrowserContext> context, Supplier<Page> page) {
        this.context = context;
        this.page = page;
    }

    @Override
    public void afterTestExecution(ExtensionContext ctx) {
        BrowserContext currentContext = context.get();
        if (currentContext == null) {
            return;
        }
        if (ctx.getExecutionException().isEmpty()) {
            currentContext.tracing().stop(); // passed: discard the trace
            return;
        }
        String name = ctx.getRequiredTestClass().getSimpleName() + "_" + ctx.getRequiredTestMethod().getName();
        try {
            page.get().screenshot(new Page.ScreenshotOptions().setPath(DIR.resolve(name + ".png")).setFullPage(true));
        } catch (RuntimeException e) {
            System.err.println("Could not save screenshot for " + name + ": " + e.getMessage());
        }
        currentContext.tracing().stop(new Tracing.StopOptions().setPath(DIR.resolve(name + ".zip")));
    }
}
