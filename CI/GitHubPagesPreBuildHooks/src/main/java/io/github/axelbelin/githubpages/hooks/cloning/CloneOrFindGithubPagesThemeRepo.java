package io.github.axelbelin.githubpages.hooks;

import io.github.axelbelin.git.GitCloner;
import io.github.axelbelin.git.config.remote.GitRemoteConfig;

import java.nio.file.Path;

public final class CloneOrFindGithubPagesThemeRepo {
    private final boolean cloneOrFindLocally;
    private final Path gitStorageFolderPath;
    private final GitCloner gitCloner;
    private final GitRemoteConfig gitHubPageThemeRemoteConfig;
    private final String branchName;

    private CloneOrFindGithubPagesThemeRepo(
            boolean cloneOrFindLocally,
            Path gitStorageFolderPath,
            GitCloner gitCloner,
            GitRemoteConfig gitHubPageThemeRemoteConfig,
            String branchName
    ) {
        this.cloneOrFindLocally = cloneOrFindLocally;
        this.gitStorageFolderPath = gitStorageFolderPath;
        this.gitCloner = gitCloner;
        this.gitHubPageThemeRemoteConfig = gitHubPageThemeRemoteConfig;
        this.branchName = branchName;
    }

    // TODO ICICICI builder .......
}
