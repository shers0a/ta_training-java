package com.epam.training.radu_andrei_chelu.webdriver.common.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Optional;
import java.util.Properties;

public final class TestConfig{
    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPS = load();

    private TestConfig(){}

    /*
        loads the properties from the config.properties file
     */

    private static Properties load(){
        Properties props = new Properties();
        try(InputStream in = TestConfig.class.getClassLoader().getResourceAsStream(CONFIG_FILE)){
            if( in == null ) {
                throw new IllegalStateException(CONFIG_FILE + " not found on the classpath (expected in " +
                        "src/test/resources)");
            }
            props.load(in);
        } catch(IOException e){
            throw new UncheckedIOException("Could not read " + CONFIG_FILE, e);
        }

        return props;
    }
    /*
        gets the value for the key (-Dkey=... first, then the file); empty if missing or blank
    */
    private static Optional<String> optional(String key){
        return Optional.ofNullable(System.getProperty(key, PROPS.getProperty(key)))
                .filter(value -> !value.isBlank())
                .map(String::trim);
    }

    /*
        gets the wanted value from the specified key
    */
    private static String get(String key){
        return optional(key)
                .orElseThrow(() -> new IllegalStateException("Missing config value: " + key));
    }

    public static String baseUrl(){
        return get("base.url");
    }

    /*
        gets the number of seconds for the Duration
    */
    private static Duration seconds(String key){
        String value = get(key);
        long time;
        try{
            time = Long.parseLong(value);
        }catch (NumberFormatException e){
            throw new IllegalStateException("Config value: " + key + " must be a whole number of seconds" +
                                ", got: " + value, e);
        }

        return Duration.ofSeconds(time);
    }

    public static Duration timeout(){
        return seconds("timeout.seconds");
    }

    public static Duration optionalBannerTimeout(){
        return seconds("optional.banner.timeout.seconds");
    }

    public static boolean headless(){
        String value = get("headless");
        if(!(value.equals("true") || value.equals("false"))){
            throw new IllegalStateException("The value for headless must be between 'true' and 'false', value: " + value + " at headless");
        }

        return Boolean.parseBoolean(value);
    }

    public static Optional<String> browserBinary(){
        return optional("browser.binary");
    }
}