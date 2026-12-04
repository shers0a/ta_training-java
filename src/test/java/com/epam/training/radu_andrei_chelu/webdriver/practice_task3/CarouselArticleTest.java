package com.epam.training.radu_andrei_chelu.webdriver.practice_task3;

import com.epam.training.radu_andrei_chelu.webdriver.practice_task3.pages.HomePage;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task3.pages.InsightsPage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class CarouselArticleTest {
    private WebDriver driver;
    private WebDriverWait wait;
    private Path profileDir;

    private static final Path SNAP_CHROMIUM = Path.of("/snap/bin/chromium");
    private static final Path SNAP_CHROMIUM_DATA = Path.of(System.getProperty("user.home"), "snap", "chromium", "common");

    private static final List<Path> NATIVE_CHROMIUM = List.of(
            Path.of("/usr/bin/chromium-browser"),
            Path.of("/usr/bin/chromium"));

    @BeforeEach
    public void setUp() throws IOException {
        ChromeOptions options = new ChromeOptions();
        String customBinary = System.getProperty("browser.binary");

        if (customBinary != null && !customBinary.isBlank()) {
            options.setBinary(customBinary);
        } else if (Files.isExecutable(SNAP_CHROMIUM) && Files.isDirectory(SNAP_CHROMIUM_DATA)) {
            profileDir = Files.createTempDirectory(SNAP_CHROMIUM_DATA, "selenium-profile-");
            options.setBinary(SNAP_CHROMIUM.toString());
            options.addArguments("--user-data-dir=" + profileDir);
        } else {
            NATIVE_CHROMIUM.stream()
                    .filter(Files::isExecutable)
                    .findFirst()
                    .ifPresent(binary -> options.setBinary(binary.toString()));
        }

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.manage().window().maximize();
    }

    @Test
    public void carouselArticleTitleMatchesArticlePage() {
        InsightsPage insights = new HomePage(driver, wait)
                .open()
                .acceptCookies()
                .clickInsights();

        String slideTitle = insights.swipeCarousel(2).getActiveSlideTitle();
        String articleTitle = insights.clickReadMore().getTitle();

        assertTrue(normalize(articleTitle).contains(normalize(slideTitle)),
                "Article header [" + articleTitle + "] does not match carousel title [" + slideTitle + "]");
    }

    @AfterEach
    public void quitTest() {
        if (driver != null)
            driver.quit();
        if (profileDir != null)
            FileHandler.delete(profileDir.toFile());
    }

    private static String normalize(String text) {
        return text.replaceAll("\\s+", " ").trim().toLowerCase();
    }
}
