package io.github.axelbelin.githubpages.hooks;

import io.github.axelbelin.githubpages.config.GitHubPageConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.util.Objects;

public final class CopyGitHubPageThemeFiles {
    private final GitHubPageConfig pageConfig;
    private final GitHubPageConfig themeConfig;

    public CopyGitHubPageThemeFiles(GitHubPageConfig pageConfig, GitHubPageConfig themeConfig) {
        this.pageConfig = Objects.requireNonNull(pageConfig);
        this.themeConfig = Objects.requireNonNull(themeConfig);
    }

    // TODO Override ???????
    public Object run() throws IOException {
        var themeConfig = this.themeConfig;
        var pageConfig = this.pageConfig;

        Files.copy(themeConfig.headHtmlFilePath(), pageConfig.headHtmlFilePath());
        Files.copy(themeConfig.cssFilePath(), pageConfig.cssFilePath());

        return null; // TODO result ??????
    }
}
