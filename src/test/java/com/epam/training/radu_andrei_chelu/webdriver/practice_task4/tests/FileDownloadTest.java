package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.tests;

import com.epam.training.radu_andrei_chelu.webdriver.practice_task4.base.BaseTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class FileDownloadTest extends BaseTest {

    @ParameterizedTest(name = "file={0}")
    @ValueSource(strings = "Code_of_Ethical_Conduct.pdf")
    public void codeOfEthicalConductCanBeDownloaded(String expectedFileName) {
        homePage()
                .open()
                .acceptCookies()
                .scrollToFooter()
                .downloadCodeOfEthicalConduct();

        verifyTrue(isFileDownloaded(expectedFileName), expectedFileName + " is downloaded");
    }
}
