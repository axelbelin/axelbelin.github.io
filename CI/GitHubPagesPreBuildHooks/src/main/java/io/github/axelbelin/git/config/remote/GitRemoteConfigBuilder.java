package io.github.axelbelin.git.config.remote;

import java.util.Objects;

public final class GitRemoteConfigBuilder {
    private static final String SCHEME = "https://";

    private GitRemoteConfig.GitRemotePlatformDomain platformDomain;
    private String ownerName;
    private String repoName;

    public static GitRemoteConfigBuilder builder() {
        return new GitRemoteConfigBuilder();
    }

    public GitRemoteConfigBuilder platformDomain(GitRemoteConfig.GitRemotePlatformDomain platformDomain) {
        this.platformDomain = Objects.requireNonNull(platformDomain);
        return this;
    }

    public GitRemoteConfigBuilder repositoryOwnerName(String ownerName) {
        this.ownerName = Objects.requireNonNull(ownerName);
        return this;
    }

    public GitRemoteConfigBuilder repositoryName(String repoName) {
        this.repoName = Objects.requireNonNull(repoName);
        return this;
    }

    public GitRemoteConfig build() {
        if(platformDomain == null) {
            throw new IllegalStateException("Unspecified Git Remote platform domain");
        }

        var ownerName = this.ownerName;
        if(ownerName == null || ownerName.isEmpty()) {
            throw new IllegalStateException("Unspecified Git Repository owner name");
        }

        var repoName = this.repoName;
        if(repoName == null || repoName.isEmpty()) {
            throw new IllegalStateException("Unspecified Git Repository name");
        }

//        "https://github.com/jekyll/%s".formatted(gitHubPageConfig.theme());
        var gitRemoteUrl = "%1s%2s/%3s/%4s.git".formatted(
                SCHEME, platformDomain.gitRemotePlatformDomain(), ownerName, repoName
        );

        return new GitRemoteConfig(gitRemoteUrl);
    }
}
