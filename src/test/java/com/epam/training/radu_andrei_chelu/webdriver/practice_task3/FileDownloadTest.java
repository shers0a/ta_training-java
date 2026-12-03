package com.epam.training.radu_andrei_chelu.webdriver.practice_task3;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class FileDownloadTest{
    private WebDriver driver;
    private WebDriverWait wait;
    private Path downloadDir;

    @BeforeEach
    public void setUp() throws IOException {
        downloadDir = Files.createTempDirectory("downloads");

        ChromeOptions options = new ChromeOptions();
        options.setBinary("/usr/bin/chromium-browser");

        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.manage().window().maximize();
    }


    @AfterEach
    public void quitTest(){
        if( driver != null ){
            driver.quit();
        }
    }
}