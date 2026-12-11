package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.tests;

import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.base.BaseTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class JobSearchTest extends BaseTest {

    @ParameterizedTest(name = "keyword={0}, location={1}")
    @CsvSource({
            "Java, All available countries",
            "Python, All available countries"
    })
    public void userCanSearchForPositionByCriteria(String keyword, String location) {
        String jobPageText = homePage()
                .open()
                .acceptCookies()
                .openCareers()
                .startYourSearch()
                .acceptCookiesIfShown()
                .selectLocation(location)
                .selectRemote()
                .enterKeyword(keyword)
                .search()
                .openLatestJob()
                .getPageText();

        verifyContainsIgnoringCase(jobPageText, keyword, "Job page mentions the keyword '" + keyword + "'");
    }
}
