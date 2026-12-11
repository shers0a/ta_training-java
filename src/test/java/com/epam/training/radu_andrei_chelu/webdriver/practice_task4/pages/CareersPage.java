package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class CareersPage extends BasePage {
    // uppercase because PartialLinkText matches the rendered text (CSS text-transform)
    @FindBy(partialLinkText = "START YOUR SEARCH")
    private WebElement startSearchLink;

    public CareersPage(WebDriver driver, PageSettings settings) {
        super(driver, settings);
    }

    public JobSearchPage startYourSearch() {
        click(startSearchLink, "Start your search here");
        return new JobSearchPage(driver, settings);
    }
}
