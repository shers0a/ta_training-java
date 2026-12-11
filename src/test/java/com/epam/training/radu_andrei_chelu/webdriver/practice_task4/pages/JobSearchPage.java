package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

import static org.openqa.selenium.support.ui.ExpectedConditions.stalenessOf;

public class JobSearchPage extends BasePage {
    @FindBy(name = "search")
    private WebElement keywordInput;

    @FindBy(className = "dropdown__control")
    private WebElement locationDropdown;

    @FindBy(xpath = "//div[contains(@class,'dropdown__option')]")
    private List<WebElement> locationOptions;

    @FindBy(xpath = "//input[@name='vacancy_type-Remote']/following-sibling::label")
    private WebElement remoteLabel;

    @FindBy(xpath = "//form//button[@type='submit']")
    private WebElement searchButton;

    @FindBy(xpath = "//div[not(*) and contains(., 'jobs found')]")
    private WebElement resultsCounter;

    @FindBy(css = "[data-testid='job-card-link']")
    private List<WebElement> jobTitles;

    public JobSearchPage(WebDriver driver, PageSettings settings) {
        super(driver, settings);
    }

    /*
        careers.epam.com is another domain, so the cookie banner may show up again
    */
    public JobSearchPage acceptCookiesIfShown() {
        acceptCookieBannerIfShown();
        return this;
    }

    public JobSearchPage selectLocation(String location) {
        // clicked again only while the option list is closed (a second click on an open list would close it)
        clickUntil(locationDropdown, "Location dropdown", d -> !locationOptions.isEmpty(), "the location list is open");
        WebElement option = waitFor(d -> locationOptions.stream()
                .filter(o -> o.getText().trim().equals(location))
                .findFirst()
                .orElse(null), "location option '" + location + "' is shown");
        click(option, location);
        return this;
    }

    /*
        the Remote filter re-renders the form (clears the keyword), so it is selected before the keyword
    */
    public JobSearchPage selectRemote() {
        clickAndWaitForResultsRefresh(remoteLabel, "Remote");
        return this;
    }

    public JobSearchPage enterKeyword(String keyword) {
        type(keywordInput, keyword, "Keywords");
        return this;
    }

    public JobSearchPage search() {
        clickAndWaitForResultsRefresh(searchButton, "Search");
        return this;
    }

    /*
        the page has no sorting and no dates, so the "latest" job is the first result
    */
    public JobDetailsPage openLatestJob() {
        waitForElements(jobTitles, "job results");
        click(jobTitles.getFirst(), "First job in the results");
        return new JobDetailsPage(driver, settings);
    }

    private void clickAndWaitForResultsRefresh(WebElement element, String name) {
        waitForElements(jobTitles, "job results");
        WebElement oldFirstJob = jobTitles.getFirst();
        String oldCounter = getText(resultsCounter, "Results counter");

        click(element, name);

        waitFor(stalenessOf(oldFirstJob), "the old results are replaced");
        waitFor(d -> !jobTitles.isEmpty() && !resultsCounter.getText().equals(oldCounter), "the new results are loaded");
    }
}
