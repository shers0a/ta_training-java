package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.reporting;

import org.slf4j.Logger;

/*
    writes one message to the log (console + file) and to the HTML report of the current test
*/
public final class TestLog {
    private TestLog() {
    }

    public static void info(Logger log, String message) {
        log.info(message);
        ReportManager.currentTest().ifPresent(test -> test.info(message));
    }

    public static void pass(Logger log, String message) {
        log.info(message);
        ReportManager.currentTest().ifPresent(test -> test.pass(message));
    }

    public static void fail(Logger log, String message) {
        log.error(message);
        ReportManager.currentTest().ifPresent(test -> test.fail(message));
    }
}
