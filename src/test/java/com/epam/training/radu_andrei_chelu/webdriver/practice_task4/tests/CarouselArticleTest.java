package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.tests;

import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.base.BaseTest;
import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.pages.InsightsPage;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class CarouselArticleTest extends BaseTest {

    @ParameterizedTest(name = "swipes={0}")
    @ValueSource(ints = 2)
    public void carouselArticleTitleMatchesArticlePage(int swipes) {
        InsightsPage insights = homePage()
                .open()
                .acceptCookies()
                .openInsights()
                .swipeCarousel(swipes);

        String slideTitle = insights.getActiveSlideTitle();
        String articleTitle = insights.clickReadMore().getTitle();

        verifyContainsIgnoringCase(articleTitle, slideTitle, "Article header matches the carousel title");
    }
}
