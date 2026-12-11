package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.base;

import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.config.ConfigurationManager;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.config.FrameworkConfig;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.driver.BrowserFactory;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.driver.BrowserSession;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.pages.HomePage;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.pages.PageSettings;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.reporting.ScreenshotSource;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.reporting.TestLog;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.reporting.TestReportExtension;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.utils.DownloadWaiter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriverException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;

/*
    Every test extends this class. It:
      - starts the browser chosen in the config before each test and closes it after
      - lets TestReportExtension take a screenshot when a test fails
      - gives tests the first page and logged assertions, so test methods have no Selenium or config code
*/
@ExtendWith(TestReportExtension.class)
public abstract class BaseTest implements ScreenshotSource {
    private static final Logger LOG = LoggerFactory.getLogger(BaseTest.class);

    private final FrameworkConfig config = ConfigurationManager.config();
    private BrowserSession session;

    @BeforeEach
    void startBrowser() {
        session = BrowserFactory.create(config);
    }

    @AfterEach
    void closeBrowser() {
        if (session != null) {
            session.close();
            session = null;
            LOG.info("Browser closed");
        }
    }

    protected HomePage homePage() {
        return new HomePage(session.driver(),
                new PageSettings(config.baseUrl(), config.timeout(), config.optionalElementTimeout()));
    }

    /*
        waits (polling) until the file is fully downloaded into this test's download folder
    */
    protected boolean isFileDownloaded(String fileName) {
        TestLog.info(LOG, "Waiting up to " + config.downloadTimeout().toSeconds() + "s for download of '" + fileName + "'");
        return DownloadWaiter.waitForDownload(session.downloadDir(), fileName, config.downloadTimeout());
    }

    protected void verifyTrue(boolean condition, String description) {
        if (condition) {
            TestLog.pass(LOG, "ASSERTION PASSED: " + description);
        } else {
            TestLog.fail(LOG, "ASSERTION FAILED: " + description);
        }
        assertTrue(condition, description);
    }

    /*
        case-insensitive "contains", ignoring line breaks and repeated spaces
    */
    protected void verifyContainsIgnoringCase(String actual, String expected, String description) {
        String shownActual = actual != null && actual.length() > 120 ? actual.substring(0, 120) + "..." : actual;
        verifyTrue(normalize(actual).contains(normalize(expected)),
                description + " - expected [" + normalize(shownActual) + "] to contain [" + normalize(expected) + "]");
    }

    @Override
    public Optional<byte[]> takeScreenshot() {
        if (session == null || !(session.driver() instanceof TakesScreenshot camera)) {
            return Optional.empty();
        }
        try {
            return Optional.of(camera.getScreenshotAs(OutputType.BYTES));
        } catch (WebDriverException e) {
            LOG.warn("Could not take a screenshot: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private static String normalize(String text) {
        return text == null ? "" : text.replaceAll("\\s+", " ").trim().toLowerCase();
    }
}
