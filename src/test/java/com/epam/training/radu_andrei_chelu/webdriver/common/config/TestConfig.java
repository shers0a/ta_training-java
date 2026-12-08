package com.epam.training.radu_andrei_chelu.webdriver.common.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

public final class TestConfig{
    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPS = load();

    private TestConfig(){}
    private static Properties load(){
        Properties props = new Properties();
        try(InputStream in = TestConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE)){
            if( in == null ) {
                throw new IllegalStateException(CONFIG_FILE + " not found on the classpath(expected in " +
                        "src/test/resources)");
            }

            props.load(in);
        }catch(IOException e){
            throw new UncheckedIOException("", e);
        }

        return props;
    }

}