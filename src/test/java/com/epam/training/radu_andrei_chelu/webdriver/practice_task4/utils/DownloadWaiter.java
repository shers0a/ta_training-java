package com.epam.training.radu_andrei_chelu.webdriver.practice_task4.utils;

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.FluentWait;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.stream.Stream;

/*
    polling wait (no Thread.sleep) until a file is fully downloaded
*/
public final class DownloadWaiter {
    // Chrome: .crdownload, Firefox: .part, both sometimes: .tmp
    private static final List<String> PARTIAL_EXTENSIONS = List.of(".crdownload", ".part", ".tmp");
    private static final Duration POLLING = Duration.ofMillis(500);

    private DownloadWaiter() {
    }

    /*
        true once dir contains fileName (not empty) and no partial download files; false after the timeout
    */
    public static boolean waitForDownload(Path dir, String fileName, Duration timeout) {
        Path expected = dir.resolve(fileName);
        try {
            return new FluentWait<>(dir)
                    .withTimeout(timeout)
                    .pollingEvery(POLLING)
                    .until(d -> isComplete(expected) && !hasPartialFiles(d));
        } catch (TimeoutException e) {
            return false;
        }
    }

    private static boolean isComplete(Path file) {
        try {
            return Files.isRegularFile(file) && Files.size(file) > 0;
        } catch (IOException e) {
            return false; // the browser may rename the file while we read it; check again on the next poll
        }
    }

    private static boolean hasPartialFiles(Path dir) {
        try (Stream<Path> files = Files.list(dir)) {
            return files.map(p -> p.getFileName().toString())
                    .anyMatch(name -> PARTIAL_EXTENSIONS.stream().anyMatch(name::endsWith));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
