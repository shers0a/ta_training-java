package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.reporting;

import java.util.Optional;

/*
    implemented by BaseTest, so TestReportExtension can take a screenshot without knowing about WebDriver setup
*/
public interface ScreenshotSource {
    Optional<byte[]> takeScreenshot();
}
