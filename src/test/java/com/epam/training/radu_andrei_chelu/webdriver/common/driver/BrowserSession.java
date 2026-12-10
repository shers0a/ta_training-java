package com.epam.training.radu_andrei_chelu.webdriver.common.driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.io.FileHandler;

import java.nio.file.Path;

public record BrowserSession(WebDriver driver, Path downloadDir, Path profileDir){
    public void close(){
        try{
            if( driver != null ){
                driver.quit();
            }
        }finally{
            // runs even if quit() throws, so the temp folders are always removed
            if( downloadDir != null ){
                FileHandler.delete(downloadDir.toFile());
            }

            if( profileDir != null ){
                FileHandler.delete(profileDir.toFile());
            }
        }
    }
}