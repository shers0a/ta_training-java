package com.epam.training.radu_andrei_chelu.webdriver.common.driver;

import com.epam.training.radu_andrei_chelu.webdriver.common.config.TestConfig;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class DriverFactory{
    // Ubuntu: Chromium is a snap and can only see folders inside ~/snap/chromium/common
    private static final Path SNAP_CHROMIUM = Path.of("/snap/bin/chromium");
    private static final Path SNAP_CHROMIUM_DATA = Path.of(System.getProperty("user.home"), "snap", "chromium", "common");

    // Fedora: native Chromium, the name differs between versions
    private static final List<Path> NATIVE_CHROMIUM = List.of(
            Path.of("/usr/bin/chromium-browser"),
            Path.of("/usr/bin/chromium"));

    private DriverFactory(){} //private constructor

    public static BrowserSession create(){
        return switch(OsType.detect()){
            case UBUNTU -> ubuntu();
            case FEDORA -> fedora();
            case WINDOWS -> windows();
        };
    }

    private static BrowserSession ubuntu(){
        Path downloadDir = tempDir(SNAP_CHROMIUM_DATA, "downloads-");
        Path profileDir = tempDir(SNAP_CHROMIUM_DATA, "selenium-profile-");

        ChromeOptions options = new ChromeOptions();
        options.setBinary(SNAP_CHROMIUM.toString());
        options.addArguments("--user-data-dir=" + profileDir);

        return start(options, downloadDir, profileDir);
    }

    private static BrowserSession fedora(){
        Path downloadDir = tempDir(null, "downloads-");

        ChromeOptions options = new ChromeOptions();
        // if none is found, Selenium Manager looks for a browser by itself
        NATIVE_CHROMIUM.stream()
                .filter(Files::isExecutable)
                .findFirst()
                .ifPresent(binary -> options.setBinary(binary.toString()));

        return start(options, downloadDir, null);
    }

    private static BrowserSession windows(){
        // Chrome is installed normally, Selenium Manager finds it
        Path downloadDir = tempDir(null, "downloads-");

        return start(new ChromeOptions(), downloadDir, null);
    }

    private static BrowserSession start(ChromeOptions options, Path downloadDir, Path profileDir){
        boolean headless = TestConfig.headless();

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir.toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true);

        options.setExperimentalOption("prefs", prefs);

        if(headless){
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }

        // -Dbrowser.binary=... overrides the binary chosen for the OS
        TestConfig.browserBinary().ifPresent(options::setBinary);

        WebDriver driver;
        try{
            driver = new ChromeDriver(options);
        }catch(RuntimeException e){
            // the browser did not start: remove the folders we already created
            new BrowserSession(null, downloadDir, profileDir).close();
            throw e;
        }

        if(!headless){
            driver.manage().window().maximize();
        }

        return new BrowserSession(driver, downloadDir, profileDir);
    }

    /*
        creates a temp folder inside parent (or in the system temp folder if parent is null)
    */
    private static Path tempDir(Path parent, String prefix){
        try{
            return parent == null
                    ? Files.createTempDirectory(prefix)
                    : Files.createTempDirectory(parent, prefix);
        }catch(IOException e){
            throw new UncheckedIOException("Could not create temp folder " + prefix, e);
        }
    }
}
