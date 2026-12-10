package com.epam.training.radu_andrei_chelu.webdriver.common.driver;

public final class DriverFactory{
    public void create(){
        switch(OsType.detect()){
            case UBUNTU -> ubuntu();
            case FEDORA -> fedora();
            case WINDOWS -> windows();
        };
    }

    private static BrowserSession ubuntu(){}
    private static BrowserSession fedora(){}
    private static BrowserSession windows(){}
}