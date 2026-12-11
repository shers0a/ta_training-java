package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.reporting;

import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.config.FrameworkConfig;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.config.ConfigurationManager;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.Optional;

/*
    one ExtentReports HTML report for the whole run + the report entry of the test running on this thread
*/
public final class ReportManager {
    private static final ExtentReports REPORT = createReport();
    private static final ThreadLocal<ExtentTest> CURRENT_TEST = new ThreadLocal<>();

    private ReportManager() {
    }

    private static ExtentReports createReport() {
        FrameworkConfig config = ConfigurationManager.config();
        try {
            Files.createDirectories(config.reportFile().getParent());
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create the report folder", e);
        }

        ExtentSparkReporter spark = new ExtentSparkReporter(config.reportFile().toString());
        spark.config().setDocumentTitle("EPAM - Practice Task 4");
        spark.config().setReportName("Test Automation Framework report");

        ExtentReports report = new ExtentReports();
        report.attachReporter(spark);
        report.setSystemInfo("Browser", config.browser().name());
        report.setSystemInfo("Headless", String.valueOf(config.headless()));
        report.setSystemInfo("Base URL", config.baseUrl());
        report.setSystemInfo("OS", System.getProperty("os.name"));
        report.setSystemInfo("Java", System.getProperty("java.version"));
        return report;
    }

    public static ExtentTest startTest(String name, String category) {
        ExtentTest test = REPORT.createTest(name).assignCategory(category);
        CURRENT_TEST.set(test);
        return test;
    }

    public static Optional<ExtentTest> currentTest() {
        return Optional.ofNullable(CURRENT_TEST.get());
    }

    public static void endTest() {
        CURRENT_TEST.remove();
        REPORT.flush(); // writes the HTML file; safe to call many times
    }
}
