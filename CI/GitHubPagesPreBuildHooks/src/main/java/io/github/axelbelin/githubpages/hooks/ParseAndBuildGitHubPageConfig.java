package io.github.axelbelin.githubpages.hooks;

import io.github.axelbelin.githubpages.config.GitHubPageConfig;
import io.github.axelbelin.githubpages.config.GitHubPageConfigBuilder;
import io.github.axelbelin.githubpages.util.YamlParser;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public final class ParseAndBuildGitHubPageConfig {
    private final Path pageRootPath;
    private final YamlParser configFileParser;
    private final boolean deleteFilesIfExists;

    private ParseAndBuildGitHubPageConfig(
            Path pageRootPath, YamlParser configFileParser, boolean deleteFilesIfExists
    ) {
        this.pageRootPath = pageRootPath;
        this.configFileParser = configFileParser;
        this.deleteFilesIfExists = deleteFilesIfExists;
    }

    public static ParseAndBuildGitHubPageConfig fromConfigFilePath(
            Path configFilePath, Path pageRootPath, boolean deleteFilesIfExists
    ) {
        Objects.requireNonNull(configFilePath);
        Objects.requireNonNull(pageRootPath);

        var yamlParser = YamlParser.fromYamlFile(configFilePath);
        return new ParseAndBuildGitHubPageConfig(pageRootPath, yamlParser, deleteFilesIfExists);
    }

    // TODO override ??????
    public GitHubPageConfig run() throws IOException {
        return configFileParser
                .parse(GitHubPageConfigBuilder.class)
                .withPageRootPath(pageRootPath)
                .withPageIncludeDirectoryName("_includes")
                .withPageHeadHtmlFileName("head.html")
                .withPageAssetsDirectoryName("assets")
                .withPageCssFileName("main.scss")
                .deleteFilesIfExists(deleteFilesIfExists)

                .build();
    }
}
