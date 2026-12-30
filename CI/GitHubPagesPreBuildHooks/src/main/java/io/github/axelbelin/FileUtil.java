package io.github.axelbelin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Objects;
import java.util.function.Predicate;

public final class FileUtil {
    @FunctionalInterface
    private interface FileConsumer {
        void accept(Path path) throws IOException;
    }


    private static void checkDirectoryExists(Path directoryPath) {
        if(!Files.exists(directoryPath)) {
            throw new IllegalArgumentException("Directory doesn't exist : " + directoryPath);
        }
    }

    private static boolean filterFileExtension(Path filePath, String ... fileExtensions) {
        var filePathStr = filePath.toString();
        return Arrays.stream(fileExtensions).anyMatch(filePathStr::endsWith);
    }

    private static void forEachDirectoryFile(
            Path directoryPath, FileConsumer action, Predicate<? super Path> filesFilter
    ) throws IOException {
        try(var dirContent = Files.list(directoryPath)) {
            dirContent
                    .filter(filesFilter)
                    .forEach(child -> {
                        try {
                            action.accept(child);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
        }
    }

    public static void createDirectoryIfNotExists(Path directoryPath) throws IOException {
        if(Files.exists(Objects.requireNonNull(directoryPath))) {
            return;
        }

        Files.createDirectory(directoryPath);
    }

    public static Path createTempDirectory(Path directoryPath, String directoryNamePrefix) throws IOException {
        return Files.createTempDirectory(
                Objects.requireNonNull(directoryPath),
                Objects.requireNonNull(directoryNamePrefix) + "_"
        );
    }

    public static void copyDirectoryContent(
            Path sourceDirectoryPath, Path destinationDirectoryPath, String ... fileExtensions
    ) throws IOException {
        Objects.requireNonNull(sourceDirectoryPath);
        Objects.requireNonNull(destinationDirectoryPath);
        checkDirectoryExists(sourceDirectoryPath);
        checkDirectoryExists(destinationDirectoryPath);
        var fileExtensionsCopy = Arrays.copyOf(fileExtensions, fileExtensions.length);

        forEachDirectoryFile(
                sourceDirectoryPath,
                path -> Files.copy(
                        path, destinationDirectoryPath.resolve(path.getFileName()), StandardCopyOption.REPLACE_EXISTING
                ),
                path -> filterFileExtension(path, fileExtensionsCopy)
        );
    }

    public static void deleteDirectoryContent(Path directoryPath, String ... fileExtensions) throws IOException {
        Objects.requireNonNull(directoryPath);
        checkDirectoryExists(directoryPath);
        var fileExtensionsCopy = Arrays.copyOf(fileExtensions, fileExtensions.length);

        forEachDirectoryFile(
                directoryPath,
                Files::deleteIfExists,
                path -> filterFileExtension(path, fileExtensionsCopy)
        );
    }
}
