package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.config;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;

/*
    strongly-typed view of config.properties: every value already has its final Java type
*/
public record FrameworkConfig(
        String baseUrl,
        BrowserType browser,
        boolean headless,
        int windowWidth,
        int windowHeight,
        Optional<String> browserBinary,
        Duration timeout,
        Duration optionalElementTimeout,
        Duration downloadTimeout,
        Path downloadDir,
        Path screenshotDir,
        Path reportFile) {
}
