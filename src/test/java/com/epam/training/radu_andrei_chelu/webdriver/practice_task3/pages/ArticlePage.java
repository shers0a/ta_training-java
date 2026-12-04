package com.epam.training.radu_andrei_chelu.webdriver.practice_task3.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOf;

public class ArticlePage extends BasePage {
    @FindBy(tagName = "h1")
    private WebElement header;

    public ArticlePage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public String getTitle() {
        return wait.until(visibilityOf(header)).getText();
    }
}
