package com.epam.training.radu_andrei_chelu.webdriver.practice_task3.utils;

import org.openqa.selenium.support.ui.FluentWait;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.stream.Stream;

public final class DownloadWaiter {
    private DownloadWaiter() {}

    public static Path waitForDownload(Path dir, String fileName, Duration timeout) {
        Path expected = dir.resolve(fileName);
        return new FluentWait<>(dir)
                .withTimeout(timeout)
                .pollingEvery(Duration.ofMillis(500))
                .withMessage(() -> fileName + " was not fully downloaded into " + dir)
                .until(d -> Files.exists(expected) && !hasPartialFiles(d) ? expected : null);
    }

    private static boolean hasPartialFiles(Path dir) {
        try (Stream<Path> files = Files.list(dir)) {
            return files.map(p -> p.getFileName().toString())
                    .anyMatch(n -> n.endsWith(".crdownload") || n.endsWith(".tmp"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}