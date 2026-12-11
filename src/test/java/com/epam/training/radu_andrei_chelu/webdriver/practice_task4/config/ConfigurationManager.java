package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;
import java.util.Properties;

/*
    reads practice_task4/config.properties once and exposes it as a FrameworkConfig.
    A -Dkey=value system property always wins over the value from the file.
*/
public final class ConfigurationManager {
    private static final String CONFIG_FILE = "practice_task4/config.properties";
    private static final FrameworkConfig CONFIG = build(load());

    private ConfigurationManager() {
    }

    public static FrameworkConfig config() {
        return CONFIG;
    }

    private static FrameworkConfig build(Properties props) {
        return new FrameworkConfig(
                get(props, "base.url"),
                BrowserType.from(get(props, "browser")),
                bool(props, "headless"),
                positiveInt(props, "window.width"),
                positiveInt(props, "window.height"),
                optional(props, "browser.binary"),
                seconds(props, "timeout.seconds"),
                seconds(props, "optional.element.timeout.seconds"),
                seconds(props, "download.timeout.seconds"),
                path(props, "download.dir"),
                path(props, "screenshot.dir"),
                path(props, "report.file"));
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = ConfigurationManager.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IllegalStateException(CONFIG_FILE + " not found on the classpath (expected in src/test/resources)");
            }
            props.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + CONFIG_FILE, e);
        }
        return props;
    }

    /*
        -Dkey=... first, then the file; empty if missing or blank
    */
    private static Optional<String> optional(Properties props, String key) {
        return Optional.ofNullable(System.getProperty(key, props.getProperty(key)))
                .map(String::trim)
                .filter(value -> !value.isEmpty());
    }

    private static String get(Properties props, String key) {
        return optional(props, key)
                .orElseThrow(() -> new IllegalStateException("Missing config value: " + key));
    }

    private static boolean bool(Properties props, String key) {
        String value = get(props, key);
        if (!value.equals("true") && !value.equals("false")) {
            throw new IllegalStateException("Config value '" + key + "' must be 'true' or 'false', got: " + value);
        }
        return Boolean.parseBoolean(value);
    }

    private static int positiveInt(Properties props, String key) {
        String value = get(props, key);
        try {
            int number = Integer.parseInt(value);
            if (number <= 0) {
                throw new NumberFormatException();
            }
            return number;
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Config value '" + key + "' must be a positive whole number, got: " + value, e);
        }
    }

    private static Duration seconds(Properties props, String key) {
        return Duration.ofSeconds(positiveInt(props, key));
    }

    /*
        relative paths are resolved against the folder Maven runs from (the project folder)
    */
    private static Path path(Properties props, String key) {
        return Path.of(get(props, key)).toAbsolutePath().normalize();
    }
}
