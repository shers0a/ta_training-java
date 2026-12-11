package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.reporting;

import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.config.ConfigurationManager;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Optional;

/*
    JUnit 5 hooks, in the order JUnit calls them:
      beforeEach          -> log "test started", create the report entry      (before @BeforeEach)
      afterTestExecution  -> on failure: screenshot to file + report          (before @AfterEach, browser still open)
      testSuccessful/...  -> log the result, write the report                 (after @AfterEach)
*/
public class TestReportExtension implements BeforeEachCallback, AfterTestExecutionCallback, TestWatcher {
    private static final Logger LOG = LoggerFactory.getLogger(TestReportExtension.class);
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    @Override
    public void beforeEach(ExtensionContext context) {
        LOG.info("========== TEST STARTED: {} ==========", testName(context));
        ReportManager.startTest(testName(context), context.getRequiredTestClass().getSimpleName());
    }

    @Override
    public void afterTestExecution(ExtensionContext context) {
        if (context.getExecutionException().isEmpty()) {
            return;
        }
        Optional<byte[]> screenshot = context.getTestInstance()
                .filter(ScreenshotSource.class::isInstance)
                .map(ScreenshotSource.class::cast)
                .flatMap(ScreenshotSource::takeScreenshot);

        screenshot.ifPresentOrElse(
                png -> attachScreenshot(context, png),
                () -> LOG.warn("No screenshot available for {}", testName(context)));
    }

    @Override
    public void testSuccessful(ExtensionContext context) {
        LOG.info("========== TEST PASSED: {} ==========", testName(context));
        ReportManager.currentTest().ifPresent(test -> test.pass("Test passed"));
        ReportManager.endTest();
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        LOG.error("========== TEST FAILED: {} ==========", testName(context), cause);
        ReportManager.currentTest().ifPresent(test -> test.fail(cause));
        ReportManager.endTest();
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        LOG.warn("========== TEST ABORTED: {} ({}) ==========", testName(context), cause.getMessage());
        ReportManager.currentTest().ifPresent(test -> test.skip(cause));
        ReportManager.endTest();
    }

    @Override
    public void testDisabled(ExtensionContext context, Optional<String> reason) {
        LOG.warn("========== TEST DISABLED: {} ==========", testName(context));
        ReportManager.startTest(testName(context), context.getRequiredTestClass().getSimpleName())
                .skip("Disabled" + reason.map(r -> ": " + r).orElse(""));
        ReportManager.endTest();
    }

    private static void attachScreenshot(ExtensionContext context, byte[] png) {
        Optional<ExtentTest> test = ReportManager.currentTest();
        try {
            Path dir = ConfigurationManager.config().screenshotDir();
            Files.createDirectories(dir);
            Path file = dir.resolve(context.getRequiredTestMethod().getName()
                    + "-" + LocalDateTime.now().format(TIMESTAMP) + ".png");
            Files.write(file, png);
            LOG.error("Screenshot on failure saved to {}", file);
        } catch (IOException e) {
            LOG.warn("Could not save the screenshot file", e);
        }
        // base64 keeps the HTML report self-contained (it still shows the picture when moved/attached)
        String base64 = Base64.getEncoder().encodeToString(png);
        test.ifPresent(t -> t.fail("Screenshot on failure",
                MediaEntityBuilder.createScreenCaptureFromBase64String(base64).build()));
    }

    private static String testName(ExtensionContext context) {
        String method = context.getRequiredTestMethod().getName();
        String display = context.getDisplayName();
        return display.startsWith(method) ? context.getRequiredTestClass().getSimpleName() + "." + display
                : context.getRequiredTestClass().getSimpleName() + "." + method + " " + display;
    }
}
