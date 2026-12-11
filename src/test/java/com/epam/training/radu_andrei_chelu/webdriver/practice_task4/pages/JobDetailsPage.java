package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import static org.openqa.selenium.support.ui.ExpectedConditions.urlContains;

public class JobDetailsPage extends BasePage {
    @FindBy(tagName = "body")
    private WebElement pageBody;

    public JobDetailsPage(WebDriver driver, PageSettings settings) {
        super(driver, settings);
    }

    public String getPageText() {
        waitFor(urlContains("/vacancy/"), "the job page is open");
        return getText(pageBody, "Job page content");
    }
}
