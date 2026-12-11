package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.pages;

import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.reporting.TestLog;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.function.Function;

import static org.openqa.selenium.support.ui.ExpectedConditions.elementToBeClickable;
import static org.openqa.selenium.support.ui.ExpectedConditions.invisibilityOfElementLocated;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOf;
import static org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated;

/*
    Parent of all page objects. Wraps the Selenium actions page objects need, always with an explicit wait,
    and logs every action (console + file + HTML report). Page objects never assert anything.
*/
public abstract class BasePage {
    private static final By ACCEPT_COOKIES_BUTTON = By.id("onetrust-accept-btn-handler");
    private static final By COOKIE_BANNER = By.id("onetrust-banner-sdk");

    private static final int MAX_LOGGED_TEXT = 120;

    protected final WebDriver driver;
    protected final PageSettings settings;
    private final WebDriverWait wait;
    private final Logger log = LoggerFactory.getLogger(getClass());

    protected BasePage(WebDriver driver, PageSettings settings) {
        this.driver = driver;
        this.settings = settings;
        this.wait = new WebDriverWait(driver, settings.timeout());
        PageFactory.initElements(driver, this);
    }

    protected void openPath(String path) {
        String url = settings.baseUrl().replaceAll("/+$", "") + "/" + path.replaceAll("^/+", "");
        step("Navigate to " + url);
        driver.get(url);
    }

    protected void click(WebElement element, String name) {
        step("Click on '" + name + "'");
        wait.until(elementToBeClickable(element)).click();
    }

    protected void type(WebElement element, String text, String name) {
        step("Type '" + text + "' into '" + name + "'");
        WebElement field = wait.until(visibilityOf(element));
        field.clear();
        field.sendKeys(text);
    }

    protected String getText(WebElement element, String name) {
        String text = wait.until(visibilityOf(element)).getText();
        step("Read text of '" + name + "': [" + shorten(text) + "]");
        return text;
    }

    /*
        Actions API mouse move; used to stop the carousel autoplay
    */
    protected void hover(WebElement element, String name) {
        step("Hover over '" + name + "'");
        new Actions(driver).moveToElement(wait.until(visibilityOf(element))).perform();
    }

    /*
        Actions API wheel scroll until the element is in view
    */
    protected void scrollTo(WebElement element, String name) {
        step("Scroll (mouse wheel) to '" + name + "'");
        new Actions(driver).scrollToElement(element).perform();
    }

    protected <T> T waitFor(Function<WebDriver, T> condition, String description) {
        step("Wait until " + description);
        return waitWithMessage(description).until(condition);
    }

    /*
        clicks the element, and clicks it again on the next poll if the expected result did not appear
        (e.g. a dropdown that ignored the click because the page was still re-rendering)
    */
    protected <T> T clickUntil(WebElement element, String name, Function<WebDriver, T> result, String description) {
        step("Click on '" + name + "' until " + description);
        return waitWithMessage(description)
                .ignoring(ElementClickInterceptedException.class)
                .until(d -> {
                    T value = result.apply(d);
                    if (value == null || Boolean.FALSE.equals(value)) {
                        element.click();
                        return null;
                    }
                    return value;
                });
    }

    protected void waitForElements(List<WebElement> elements, String name) {
        waitFor(d -> !elements.isEmpty(), "'" + name + "' are present");
    }

    protected String currentUrl() {
        return driver.getCurrentUrl();
    }

    protected void waitForUrlToChangeFrom(String oldUrl) {
        waitFor(ExpectedConditions.not(ExpectedConditions.urlToBe(oldUrl)), "the page changes from " + oldUrl);
    }

    protected void acceptCookieBanner() {
        step("Accept cookies");
        try {
            waitWithMessage("the cookie banner can be accepted")
                    .ignoring(ElementClickInterceptedException.class)
                    .until(d -> {
                        d.findElement(ACCEPT_COOKIES_BUTTON).click();
                        return true;
                    });
        } catch (TimeoutException e) {
            failIfBlockedByBotCheck(e);
            throw e;
        }
        waitFor(invisibilityOfElementLocated(COOKIE_BANNER), "the cookie banner is gone");
    }

    /*
        after many automated runs the site may answer with a "Verify you are human" page instead of the real one;
        say so clearly instead of failing with "element not found"
    */
    private void failIfBlockedByBotCheck(TimeoutException cause) {
        String title = driver.getTitle();
        String source = driver.getPageSource();
        if ((title != null && title.contains("Just a moment"))
                || (source != null && source.contains("Performing security verification"))) {
            throw new IllegalStateException("The site showed its bot-protection page (\"Performing security"
                    + " verification\") instead of " + currentUrl() + ". Try again later.", cause);
        }
    }

    /*
        the banner may or may not show up (e.g. again on careers.epam.com): wait only the short timeout for it
    */
    protected void acceptCookieBannerIfShown() {
        try {
            new WebDriverWait(driver, settings.optionalElementTimeout())
                    .until(visibilityOfElementLocated(ACCEPT_COOKIES_BUTTON));
        } catch (TimeoutException e) {
            step("No cookie banner shown");
            return;
        }
        acceptCookieBanner();
    }

    /*
        keeps the log readable when the text is a whole page
    */
    protected static String shorten(String text) {
        String oneLine = text.replaceAll("\\s+", " ").trim();
        return oneLine.length() <= MAX_LOGGED_TEXT ? oneLine : oneLine.substring(0, MAX_LOGGED_TEXT) + "... (" + oneLine.length() + " chars)";
    }

    private WebDriverWait waitWithMessage(String description) {
        WebDriverWait namedWait = new WebDriverWait(driver, settings.timeout());
        namedWait.withMessage("waiting until " + description);
        namedWait.ignoring(StaleElementReferenceException.class);
        return namedWait;
    }

    protected void step(String message) {
        TestLog.info(log, message);
    }
}
