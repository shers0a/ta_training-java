package com.epam.training.radu_andrei_chelu.webdriver.practice_task3.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BasePage{
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver, WebDriverWait wait){
        this.driver = driver;
        this.wait = wait;

        PageFactory.initElements(driver, this);
    }
}