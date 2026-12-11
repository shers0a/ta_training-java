package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.pages;

import java.time.Duration;

/*
    the only settings page objects need; built by BaseTest, so pages never read the config file themselves
*/
public record PageSettings(String baseUrl, Duration timeout, Duration optionalElementTimeout) {
}
