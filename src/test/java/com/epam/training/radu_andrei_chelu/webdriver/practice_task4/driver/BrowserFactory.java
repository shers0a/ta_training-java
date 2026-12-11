package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.driver;

import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.config.BrowserType;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.config.FrameworkConfig;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.openqa.selenium.firefox.GeckoDriverService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/*
    Factory for the supported browsers. Everything comes from FrameworkConfig:
    browser type, headless mode, window size, binary and the download folder.
*/
public final class BrowserFactory {
    private static final Logger LOG = LoggerFactory.getLogger(BrowserFactory.class);

    // Ubuntu: Chromium is a snap and can only see its profile inside ~/snap/chromium/common
    private static final Path SNAP_CHROMIUM = Path.of("/snap/bin/chromium");
    private static final Path SNAP_CHROMIUM_DATA = Path.of(System.getProperty("user.home"), "snap", "chromium", "common");

    // Fedora / Debian: native Chromium, the name differs between distros
    private static final List<Path> NATIVE_CHROMIUM = List.of(
            Path.of("/usr/bin/chromium-browser"),
            Path.of("/usr/bin/chromium"));

    // Ubuntu: Firefox is a snap and needs the geckodriver shipped inside the snap
    private static final Path SNAP_FIREFOX = Path.of("/snap/bin/firefox");
    private static final Path SNAP_GECKODRIVER = Path.of("/snap/bin/geckodriver");

    /*
        On a Wayland desktop the compositor stops sending frames to a window that is fully covered
        (e.g. a big browser window behind the IDE/terminal). The page then freezes: CSS transitions
        (the Insights carousel) and smooth scrolling never finish. Fix: Chrome runs through XWayland,
        Firefox uses its own frame timer. Not needed in headless mode.
    */
    private static final boolean WAYLAND = System.getenv("WAYLAND_DISPLAY") != null;
    private static final boolean XWAYLAND = WAYLAND && System.getenv("DISPLAY") != null;

    private static final String PDF_MIME_TYPES = "application/pdf,application/x-pdf,application/octet-stream";

    private BrowserFactory() {
    }

    public static BrowserSession create(FrameworkConfig config) {
        BrowserType browser = config.browser();
        Path downloadDir = createDir(config.downloadDir(), browser.name().toLowerCase() + "-");
        LOG.info("Starting {} (headless={}, window={}x{}, downloads={})",
                browser, config.headless(), config.windowWidth(), config.windowHeight(), downloadDir);

        return switch (browser) {
            case CHROME -> chrome(config, downloadDir);
            case FIREFOX -> firefox(config, downloadDir);
        };
    }

    private static BrowserSession chrome(FrameworkConfig config, Path downloadDir) {
        ChromeOptions options = new ChromeOptions();
        Path profileDir = null;

        if (config.browserBinary().isPresent()) {
            options.setBinary(config.browserBinary().get());
        } else if (Files.isExecutable(SNAP_CHROMIUM) && Files.isDirectory(SNAP_CHROMIUM_DATA)) {
            // the snap cannot read the profile ChromeDriver creates in /tmp, so we give it one it can see
            profileDir = createDir(SNAP_CHROMIUM_DATA, "selenium-profile-");
            options.setBinary(SNAP_CHROMIUM.toString());
            options.addArguments("--user-data-dir=" + profileDir);
        } else {
            // if nothing is found, Selenium Manager finds Google Chrome or downloads Chrome for Testing
            NATIVE_CHROMIUM.stream()
                    .filter(Files::isExecutable)
                    .findFirst()
                    .ifPresent(binary -> options.setBinary(binary.toString()));
        }

        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir.toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true); // download PDFs instead of opening them
        options.setExperimentalOption("prefs", prefs);

        options.addArguments("--window-size=" + config.windowWidth() + "," + config.windowHeight());
        if (config.headless()) {
            options.addArguments("--headless=new");
        } else if (XWAYLAND) {
            options.addArguments("--ozone-platform=x11");
        }

        return start(() -> new ChromeDriver(options), config, downloadDir, profileDir);
    }

    private static BrowserSession firefox(FrameworkConfig config, Path downloadDir) {
        FirefoxOptions options = new FirefoxOptions();
        boolean snapFirefox = config.browserBinary().isEmpty()
                && Files.isExecutable(SNAP_FIREFOX) && Files.isExecutable(SNAP_GECKODRIVER);

        config.browserBinary().ifPresent(options::setBinary);

        FirefoxProfile profile = new FirefoxProfile();
        profile.setPreference("browser.download.folderList", 2); // 2 = use browser.download.dir
        profile.setPreference("browser.download.dir", downloadDir.toString());
        profile.setPreference("browser.download.useDownloadDir", true);
        profile.setPreference("browser.download.alwaysOpenPanel", false);
        profile.setPreference("browser.download.manager.showWhenStarting", false);
        profile.setPreference("browser.helperApps.neverAsk.saveToDisk", PDF_MIME_TYPES);
        profile.setPreference("pdfjs.disabled", true); // download PDFs instead of opening them
        if (WAYLAND && !config.headless()) {
            profile.setPreference("widget.wayland.vsync.enabled", false); // keep rendering when covered
        }
        options.setProfile(profile);

        if (config.headless()) {
            options.addArguments("-headless"); // window size is set after start (Firefox ignores --width when headed)
        }

        if (snapFirefox && System.getProperty(GeckoDriverService.GECKO_DRIVER_EXE_PROPERTY) == null) {
            // Selenium Manager's geckodriver cannot start the sandboxed snap Firefox, the snap's own geckodriver can.
            // Given as a property (not usingDriverExecutable(File)): /snap/bin/geckodriver must be run by that name,
            // the File variant resolves the link to /usr/bin/snap, which then fails to start.
            System.setProperty(GeckoDriverService.GECKO_DRIVER_EXE_PROPERTY, SNAP_GECKODRIVER.toString());
        }
        return start(() -> new FirefoxDriver(options), config, downloadDir, null);
    }

    private static BrowserSession start(Supplier<WebDriver> driverStarter, FrameworkConfig config,
                                        Path downloadDir, Path profileDir) {
        WebDriver driver = null;
        try {
            driver = driverStarter.get();
            // same for every browser; the window manager may shrink it to fit the screen
            driver.manage().window().setSize(new Dimension(config.windowWidth(), config.windowHeight()));
        } catch (RuntimeException e) {
            // the browser did not start: close what was started and remove the folders we already created
            new BrowserSession(driver, downloadDir, profileDir).close();
            throw e;
        }
        LOG.info("Browser started: {} {}", config.browser(), driver.manage().window().getSize());
        return new BrowserSession(driver, downloadDir, profileDir);
    }

    private static Path createDir(Path parent, String prefix) {
        try {
            Files.createDirectories(parent);
            return Files.createTempDirectory(parent, prefix);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create folder " + prefix + " in " + parent, e);
        }
    }
}
