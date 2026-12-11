package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class InsightsPage extends BasePage {
    @FindBy(css = ".slider-ui-23")
    private WebElement carousel;

    @FindBy(css = ".slider-ui-23 .slider__right-arrow")
    private WebElement nextArrow;

    // @FindBy is a proxy: it is looked up again on every use, so it is always the slide active right now
    @FindBy(css = ".slider-ui-23 .owl-item.active .scaling-of-text-wrapper")
    private WebElement activeSlideTitle;

    // by class, not text: some slides say "Read More", others "Read the Report"
    @FindBy(css = ".slider-ui-23 .owl-item.active .slider-cta-link")
    private WebElement activeSlideLink;

    public InsightsPage(WebDriver driver, PageSettings settings) {
        super(driver, settings);
    }

    public InsightsPage swipeCarousel(int times) {
        hover(carousel, "Insights carousel"); // hovering stops the autoplay
        for (int i = 1; i <= times; i++) {
            String before = getActiveSlideTitle();
            click(nextArrow, "Carousel next arrow (" + i + "/" + times + ")");
            // the slide has really moved only when the new active title is on screen
            waitFor(d -> activeSlideTitle.isDisplayed() && !activeSlideTitle.getText().equals(before),
                    "the next slide is shown");
        }
        return this;
    }

    public String getActiveSlideTitle() {
        return getText(activeSlideTitle, "Active slide title");
    }

    public ArticlePage clickReadMore() {
        String insightsUrl = currentUrl();
        click(activeSlideLink, "Read More (active slide)");
        waitForUrlToChangeFrom(insightsUrl); // otherwise we may read the <h1> of the Insights page
        return new ArticlePage(driver, settings);
    }
}
