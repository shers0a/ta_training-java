package com.epam.training.radu_andrei_chelu.webdriver.common.driver;

import com.epam.training.radu_andrei_chelu.webdriver.common.config.TestConfig;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class DriverFactory{
    boolean headless = TestConfig.headless();

    public static BrowserSession create(){
        return switch(OsType.detect()){
            case UBUNTU -> ubuntu();
            case FEDORA -> fedora();
            case WINDOWS -> windows();
        };
    }
    private DriverFactory(){} //private constructor

    private static BrowserSession ubuntu(){
        throw new UnsupportedOperationException("TODO");
    }
    private static BrowserSession fedora(){
        throw new UnsupportedOperationException("TODO");
    }

    private static BrowserSession start(ChromeOptions options, Path downloadDir, Path profileDir){
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadDir.toString());
        prefs.put("download.prompt_for_download", false);
        prefs.put("plugins.always_open_pdf_externally", true);

        options.setExperimentalOption("prefs", prefs);

        if(TestConfig.headless()){
            options.addArguments("--headless=new");
            options.addArguments("--window-size=1920,1080");
        }

        if(TestConfig.browserBinary().isPresent()){
            options.setBinary(TestConfig.browserBinary().get());
        }

        WebDriver driver = new ChromeDriver(options);
        if(!TestConfig.headless()){
            driver.manage().window().maximize();
        }

        return new BrowserSession(driver, downloadDir, profileDir);
    }

    private static BrowserSession windows(){
        throw new UnsupportedOperationException("TODO");
    }
}