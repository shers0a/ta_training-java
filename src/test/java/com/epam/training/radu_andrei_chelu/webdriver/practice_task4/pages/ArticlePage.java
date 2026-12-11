package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class ArticlePage extends BasePage {
    @FindBy(tagName = "h1")
    private WebElement header;

    public ArticlePage(WebDriver driver, PageSettings settings) {
        super(driver, settings);
    }

    public String getTitle() {
        return getText(header, "Article header");
    }
}
