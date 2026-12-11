package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.config;

import java.util.Arrays;
import java.util.Locale;

public enum BrowserType {
    CHROME, FIREFOX;

    /*
        converts the value from the config ("chrome", "Firefox", ...) to a BrowserType
    */
    public static BrowserType from(String value) {
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Unsupported browser: '" + value + "', expected one of "
                    + Arrays.toString(values()).toLowerCase(Locale.ROOT), e);
        }
    }
}
