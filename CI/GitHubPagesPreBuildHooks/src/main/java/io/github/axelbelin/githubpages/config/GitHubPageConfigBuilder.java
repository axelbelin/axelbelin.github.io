package io.github.axelbelin.githubpages.config;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public final class GitHubPageConfigBuilder {
    private final String theme;
    private Path pageRootPath;
    private String pageIncludeDirectoryName;
    private String pageHeadHtmlFileName;
    private String pageAssetsDirectoryName;
    private String pageCssFileName;
    private boolean deleteFilesIfExists;

    public GitHubPageConfigBuilder(String theme) {
        this.theme = Objects.requireNonNull(theme);
    }

    @JsonCreator
    public static GitHubPageConfigBuilder create(@JsonProperty("theme") String theme) {
        return new GitHubPageConfigBuilder(theme);
    }

    public GitHubPageConfigBuilder withPageRootPath(Path pageRootPath) {
        this.pageRootPath = Objects.requireNonNull(pageRootPath);
        return this;
    }

    public GitHubPageConfigBuilder withPageIncludeDirectoryName(String pageIncludeDirectoryName) {
        this.pageIncludeDirectoryName = Objects.requireNonNull(pageIncludeDirectoryName);
        return this;
    }

    public GitHubPageConfigBuilder withPageHeadHtmlFileName(String pageHeadHtmlFileName) {
        this.pageHeadHtmlFileName = Objects.requireNonNull(pageHeadHtmlFileName);
        return this;
    }

    public GitHubPageConfigBuilder withPageAssetsDirectoryName(String pageAssetsDirectoryName) {
        this.pageAssetsDirectoryName = Objects.requireNonNull(pageAssetsDirectoryName);
        return this;
    }

    public GitHubPageConfigBuilder withPageCssFileName(String pageCssFileName) {
        this.pageCssFileName = Objects.requireNonNull(pageCssFileName);
        return this;
    }

    public GitHubPageConfigBuilder deleteFilesIfExists(boolean deleteIfExists) {
        this.deleteFilesIfExists = deleteIfExists;
        return this;
    }

    // .....

    public GitHubPageConfig build() throws IOException {
        var pageRootPath = this.pageRootPath;
        if(pageRootPath == null) {
            throw new IllegalStateException("Unspecified current Page Root Path");
        }

        var pageIncludeDirectoryName = this.pageIncludeDirectoryName;
        if(pageIncludeDirectoryName == null) {
            throw new IllegalStateException("Unspecified current Page Includes Directory Name");
        }

        var pageHeadHtmlFileName = this.pageHeadHtmlFileName;
        if(pageHeadHtmlFileName == null) {
            throw new IllegalStateException("Unspecified current Page Head HTML File Name");
        }

        var pageAssetsDirectoryName = this.pageAssetsDirectoryName;
        if(pageAssetsDirectoryName == null) {
            throw new IllegalStateException("Unspecified current Page Assets Directory Name");
        }

        var pageCssFileName = this.pageCssFileName;
        if(pageCssFileName == null) {
            throw new IllegalStateException("Unspecified current Page CSS File Name");
        }

        // TODO check other attr ......

        var includeDirectoryPath = pageRootPath.resolve(pageIncludeDirectoryName);
        GitHubPageConfig.createDirectoryIfExists(includeDirectoryPath);

        var headHtmlFilePath = includeDirectoryPath.resolve(pageHeadHtmlFileName);

        var assetsDirectoryPath = pageRootPath.resolve(pageAssetsDirectoryName);
        GitHubPageConfig.createDirectoryIfExists(assetsDirectoryPath);

        var cssFilePath = assetsDirectoryPath.resolve(pageCssFileName);

        if(deleteFilesIfExists) {
            GitHubPageConfig.deleteIfExists(headHtmlFilePath);
            GitHubPageConfig.deleteIfExists(cssFilePath);
        }

        return new GitHubPageConfig(theme, headHtmlFilePath, cssFilePath);
    }
}
