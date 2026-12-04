package com.epam.training.radu_andrei_chelu.webdriver.practice_task3;

import com.epam.training.radu_andrei_chelu.webdriver.practice_task3.pages.HomePage;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task3.utils.DownloadWaiter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.io.FileHandler;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class FileDownloadTest{
    private WebDriver driver;
    private WebDriverWait wait;
    private Path downloadDir;
    private Path profileDir;

    // Ubuntu: Chromium is a snap package and can only write inside ~/snap/chromium/common
    private static final Path SNAP_CHROMIUM = Path.of("/snap/bin/chromium");
    private static final Path SNAP_CHROMIUM_DATA = Path.of(System.getProperty("user.home"), "snap", "chromium", "common");

    // Fedora (dnf) / other distros: regular, non-sandboxed Chromium binaries
    private static final List<Path> NATIVE_CHROMIUM = List.of(
            Path.of("/usr/bin/chromium-browser"),
            Path.of("/usr/bin/chromium"));

    @BeforeEach
    public void setUp() throws IOException {
        ChromeOptions options = new ChromeOptions();
        String customBinary = System.getProperty("browser.binary");

        if (customBinary != null && !customBinary.isBlank()) {
            // explicit override: mvn test -Dbrowser.binary=/path/to/chrome
            downloadDir = Files.createTempDirectory("downloads-");
            options.setBinary(customBinary);
        } else if (Files.isExecutable(SNAP_CHROMIUM) && Files.isDirectory(SNAP_CHROMIUM_DATA)) {
            downloadDir = Files.createTempDirectory(SNAP_CHROMIUM_DATA, "downloads-");
            profileDir = Files.createTempDirectory(SNAP_CHROMIUM_DATA, "selenium-profile-");
            options.setBinary(SNAP_CHROMIUM.toString());
            options.addArguments("--user-data-dir=" + profileDir);
        } else {
            downloadDir = Files.createTempDirectory("downloads-");
            // if no Chromium is found, Selenium Manager uses Google Chrome or downloads Chrome for Testing
            NATIVE_CHROMIUM.stream()
                    .filter(Files::isExecutable)
                    .findFirst()
                    .ifPresent(binary -> options.setBinary(binary.toString()));
        }

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir.toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true);
        options.setExperimentalOption("prefs", prefs);

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.manage().window().maximize();
    }
    @ParameterizedTest
    @ValueSource(strings = "Code_of_Ethical_Conduct.pdf")
    public void codeOfEthicalConductCanBeDownloaded(String expectedFileName) {
        new HomePage(driver, wait)
                .open()
                .acceptCookies()
                .scrollToFooter()
                .clickCodeOfEthicalConduct();

        Path file = DownloadWaiter.waitForDownload(downloadDir, expectedFileName, Duration.ofSeconds(30));
        assertTrue(Files.exists(file), "File not found: " + file);
    }
    @AfterEach
    public void quitTest() {
        if (driver != null)
            driver.quit();
        if (downloadDir != null)
            FileHandler.delete(downloadDir.toFile());
        if (profileDir != null)
            FileHandler.delete(profileDir.toFile());
    }
}