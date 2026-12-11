package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class HomePage extends BasePage {
    @FindBy(linkText = "Careers")
    private WebElement careersLink;

    @FindBy(css = "a.top-navigation__item-link[href='/insights']")
    private WebElement insightsLink;

    // XPath on the HTML text: CSS makes the visible text uppercase, so linkText would not match
    @FindBy(xpath = "//footer//a[contains(., 'Code of Ethical Conduct')]")
    private WebElement codeOfEthicalConductLink;

    public HomePage(WebDriver driver, PageSettings settings) {
        super(driver, settings);
    }

    public HomePage open() {
        openPath("/");
        return this;
    }

    public HomePage acceptCookies() {
        acceptCookieBanner();
        return this;
    }

    public CareersPage openCareers() {
        click(careersLink, "Careers");
        return new CareersPage(driver, settings);
    }

    public InsightsPage openInsights() {
        click(insightsLink, "Insights (top navigation)");
        return new InsightsPage(driver, settings);
    }

    public HomePage scrollToFooter() {
        scrollTo(codeOfEthicalConductLink, "Code of Ethical Conduct (PDF)");
        return this;
    }

    public HomePage downloadCodeOfEthicalConduct() {
        click(codeOfEthicalConductLink, "Code of Ethical Conduct (PDF)");
        return this;
    }
}
