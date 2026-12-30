package io.github.axelbelin;

import java.io.IOException;
import java.nio.file.Path;

public final class Files {
    static void createDirectoryIfNotExists(Path directoryPath) throws IOException {
        if(java.nio.file.Files.exists(directoryPath)) {
            return;
        }

        java.nio.file.Files.createDirectory(directoryPath);
    }

    static void deleteIfExists(Path pathToDelete) throws IOException {
        java.nio.file.Files.deleteIfExists(pathToDelete);
    }

    static void deleteDirectoryContent(Path directoryPath) throws IOException {
        if(!java.nio.file.Files.exists(directoryPath)) {
            return;
        }

        try(var dirContent = java.nio.file.Files.list(directoryPath)) {
            dirContent.forEach(child -> {
                try {
                    java.nio.file.Files.deleteIfExists(child);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }
}
