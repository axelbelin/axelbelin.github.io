package io.github.axelbelin.githubpages.config;

import io.github.axelbelin.FileUtil;

import java.io.IOException;
import java.nio.file.Path;

public record GitHubPageConfig(String theme, Path headHtmlFilePath, Path assetsDirFilePath) {
    static void deleteAllCssFiles(Path assetsDirectoryPath) throws IOException {
        FileUtil.deleteDirectoryContent(assetsDirectoryPath, "css", "scss");
    }
}

