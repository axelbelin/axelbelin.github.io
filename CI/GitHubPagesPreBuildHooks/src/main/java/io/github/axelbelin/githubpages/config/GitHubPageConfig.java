package io.github.axelbelin.githubpages.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public record GitHubPageConfig(String theme, Path headHtmlFilePath, Path cssFilePath) {
    static void createDirectoryIfExists(Path directoryPath) throws IOException {
        if(Files.exists(directoryPath)) {
            return;
        }

        Files.createDirectory(directoryPath);
    }

    static void deleteIfExists(Path pathToDelete) throws IOException {
        Files.deleteIfExists(pathToDelete);
    }
}

