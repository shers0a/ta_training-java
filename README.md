# ta_training-java

## WebDriver – Practice Task 2: Locators

Test case: **"Validate that the user can search for a position based on criteria"** on https://www.epam.com/

Code: `src/test/java/com/epam/training/radu_andrei_chelu/webdriver/practice_task2/`
(Page Object Pattern: `BasePage` + one class per page, `JobSearchTest` is a parameterized JUnit 5 test.)

Run:
```
mvn test -Dtest='com.epam.training.radu_andrei_chelu.webdriver.practice_task2.**'
```

### Locator Mapping Table

| # | Locator type | Element | Locator (Java) | Page class |
|---|---|---|---|---|
| 1 | ID | "Accept all" button in the cookie banner | `By.id("onetrust-accept-btn-handler")` | `BasePage` |
| 1 | ID | Cookie banner (waited to disappear) | `By.id("onetrust-banner-sdk")` | `BasePage` |
| 2 | Name | "Keywords" input | `@FindBy(name = "search")` | `JobSearchPage` |
| 3 | ClassName | "Location" dropdown | `@FindBy(className = "dropdown__control")` | `JobSearchPage` |
| 4 | TagName | Job description page content | `By.tagName("body")` | `JobDetailsPage` |
| 5 | LinkText | "Careers" link | `By.linkText("Careers")` | `HomePage` |
| 6 | PartialLinkText | "Start your search here" button | `By.partialLinkText("START YOUR SEARCH")` | `CareersPage` |
| 7 | CSS Selector | Job titles in the search results | `@FindBy(css = "[data-testid='job-card-link']")` | `JobSearchPage` |
| 8 | XPath (relative) | "Search" button | `@FindBy(xpath = "//form//button[@type='submit']")` | `JobSearchPage` |
| 9 | XPath with operators / functions | "All available countries" option | `By.xpath("//div[contains(@class,'dropdown__option') and normalize-space()='All available countries']")` | `JobSearchPage` |
| 9 | XPath with operators / functions | Results counter ("Viewing ... jobs found") | `By.xpath("//div[not(*) and contains(., 'jobs found')]")` | `JobSearchPage` |
| 10 | XPath with axes | "Remote" checkbox (label next to the hidden input) | `@FindBy(xpath = "//input[@name='vacancy_type-Remote']/following-sibling::label")` | `JobSearchPage` |

### Differences between the task description and the current website

- **"View and apply" no longer exists.** The result card only has an "Apply" `<button>` (not a link), so the job page is opened by clicking the job title.
  PartialLinkText is used for "Start your search here" instead.
- **"All Locations" is called "All available countries"** and is selected by default.
- **Remote is selected before the keyword.** The Remote filter is applied instantly and re-renders the search form, which clears the Keywords field.
- **"Latest" job = first result.** The results page has no sorting option and shows no dates, so the first listed job is used.
- **Cookie banner appears twice.** The job search runs on `careers.epam.com` (a different domain from `www.epam.com`), where the consent banner may show up again, so it is accepted there too when it is displayed.
- **Possible intermittent failures.** The careers.epam.com job API sometimes does not respond (the page stays in its loading state), which makes the test time out.
- `"START YOUR SEARCH"` is uppercase because PartialLinkText matches the rendered text (CSS `text-transform`).

---

## WebDriver – Practice Task 4: Framework

Test Automation Framework (Selenium 4 + JUnit 5) that runs the Task 2 / Task 3 scenarios on **Chrome and Firefox**.

Code: `src/test/java/com/epam/training/radu_andrei_chelu/webdriver/practice_task4/`

```
practice_task4/
├── config/      ConfigurationManager (reads the file) → FrameworkConfig (strongly-typed record), BrowserType
├── driver/      BrowserFactory (Chrome / Firefox, headless, window size, download dir), BrowserSession
├── base/        BaseTest (browser lifecycle, logged assertions, screenshot source)
├── pages/       BasePage (explicit waits + logged actions) and the page objects, PageSettings
├── reporting/   TestReportExtension (JUnit 5 hooks), ReportManager (ExtentReports), TestLog
├── utils/       DownloadWaiter (polling wait, no Thread.sleep)
└── tests/       JobSearchTest, FileDownloadTest, CarouselArticleTest
```

Configuration: `src/test/resources/practice_task4/config.properties` (base URL, browser, headless, window size,
timeouts, download / screenshot / report folders). Any key can be overridden with `-D<key>=<value>`.

Run:
```
mvn test -Ptask4                                     # browser from config.properties (chrome)
mvn test -Ptask4 -Dbrowser=firefox                   # same suite on Firefox, only the parameter changes
mvn test -Ptask4 -Dbrowser=firefox -Dheadless=true
```

Output (all in `target/`, git-ignored):

| What | Where |
|---|---|
| HTML report (ExtentReports, failure screenshots embedded) | `target/reports/extent-report.html` |
| Log file (same lines as the console) | `target/logs/test-run.log` |
| Failure screenshots | `target/screenshots/` |
| Downloads (one temp folder per test, deleted after it) | `target/downloads/` |

### How the requirements are met

- **No hardcoding:** URLs, browser, timeouts and folders come only from `config.properties`; pages get a
  `PageSettings` record from `BaseTest` and never read the config.
- **Browser factory:** `BrowserFactory.create(config)` → `ChromeOptions` / `FirefoxOptions` + `FirefoxProfile`, both
  with headless mode, window size and download folder (PDFs are downloaded, not opened).
- **Base test:** `@BeforeEach` starts the browser, `@AfterEach` closes it and removes its folders.
  `TestReportExtension.afterTestExecution` runs *before* `@AfterEach`, so the screenshot is taken while the browser is still open.
- **Base page:** every action (`openPath`, `click`, `type`, `getText`, `hover`, `scrollTo`, `waitFor`, `clickUntil`) waits
  explicitly and is logged. No assertions in page objects; no Selenium calls or `Thread.sleep()` in test methods.
- **Logging:** SLF4J + Log4j2 (`src/test/resources/log4j2-test.xml`) → console and file: test start/end, navigation,
  clicks, inputs, assertion results.

### Environment notes (Ubuntu)

- **Wayland:** when the browser window is completely covered by other windows, the desktop stops sending it frames, so CSS
  animations freeze (the Insights carousel never moves, scrolling takes a minute). Chrome is started with
  `--ozone-platform=x11`, and Firefox with `widget.wayland.vsync.enabled=false`.
- **Snap Firefox** only starts with the snap's own geckodriver (`/snap/bin/geckodriver`), set through `webdriver.gecko.driver`.
- **Snap Chromium** gets its profile in `~/snap/chromium/common` (same as Task 2 / 3).
- **Bot protection:** after many runs in a short time, epam.com may show a Cloudflare "Verify you are human" page.
  The test then fails with a clear message; run again later.
