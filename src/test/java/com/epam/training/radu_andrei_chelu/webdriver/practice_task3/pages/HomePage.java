package com.epam.training.radu_andrei_chelu.webdriver.practice_task3.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.WebDriverWait;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;

public class HomePage extends BasePage {
    private static final String URL = "https://www.epam.com/";

    @FindBy(xpath = "//footer//a[contains(., 'Code of Ethical Conduct')]")
    private WebElement codeOfEthicalConductLink;

    @FindBy(css = "a.top-navigation__item-link[href='/insights']")
    private WebElement insightsLink;

    public HomePage(WebDriver driver, WebDriverWait wait) { super(driver, wait); }

    public HomePage open() { driver.get(URL); return this; }

    public HomePage acceptCookies() { acceptCookiesAndWaitForBannerDisappear(); return this; }

    public HomePage scrollToFooter() {
        new Actions(driver).scrollToElement(codeOfEthicalConductLink).perform();
        return this;
    }

    public void clickCodeOfEthicalConduct() {
        wait.until(elementToBeClickable(codeOfEthicalConductLink)).click();
    }

    public InsightsPage clickInsights() {
        wait.until(elementToBeClickable(insightsLink)).click();
        return new InsightsPage(driver, wait);
    }
}