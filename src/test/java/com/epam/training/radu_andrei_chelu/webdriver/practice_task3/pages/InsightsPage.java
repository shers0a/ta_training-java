package com.epam.training.radu_andrei_chelu.webdriver.practice_task3.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.not;
import static org.openqa.selenium.support.ui.ExpectedConditions.urlToBe;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOf;

public class InsightsPage extends BasePage {
    @FindBy(css = ".slider-ui-23")
    private WebElement carousel;

    @FindBy(css = ".slider-ui-23 .slider__right-arrow")
    private WebElement nextArrow;

    @FindBy(css = ".slider-ui-23 .owl-item.active .scaling-of-text-wrapper")
    private WebElement activeSlideTitle;

    @FindBy(css = ".slider-ui-23 .owl-item.active .slider-cta-link")
    private WebElement activeSlideLink;

    public InsightsPage(WebDriver driver, WebDriverWait wait) {
        super(driver, wait);
    }

    public InsightsPage swipeCarousel(int times) {
        new Actions(driver).moveToElement(wait.until(visibilityOf(carousel))).perform();
        for (int i = 0; i < times; i++) {
            String before = getActiveSlideTitle();
            wait.until(elementToBeClickable(nextArrow)).click();
            wait.until(d -> !getActiveSlideTitle().equals(before));
        }
        return this;
    }

    public String getActiveSlideTitle() {
        return activeSlideTitle.getText();
    }

    public ArticlePage clickReadMore() {
        String insightsUrl = driver.getCurrentUrl();
        wait.until(elementToBeClickable(activeSlideLink)).click();
        wait.until(not(urlToBe(insightsUrl)));
        return new ArticlePage(driver, wait);
    }
}
