package io.github.axelbelin.githubpages.hooks.cloning;

import io.github.axelbelin.git.GitCloner;
import io.github.axelbelin.git.config.remote.GitRemoteConfig;

import java.nio.file.Path;
import java.util.Objects;

public class CloneOrFindGithubPagesThemeRepoBuilder {
    private boolean usingCacheRepo;
    private Path gitStorageFolderPath;
    private GitCloner gitCloner;
    private GitRemoteConfig gitHubPageThemeRemoteConfig;
    private String branchName;

    private CloneOrFindGithubPagesThemeRepoBuilder() {}

    public static CloneOrFindGithubPagesThemeRepoBuilder builder() {
        return new CloneOrFindGithubPagesThemeRepoBuilder();
    }

    public CloneOrFindGithubPagesThemeRepoBuilder usingCacheRepo(boolean usingCacheRepo) {
        this.usingCacheRepo = usingCacheRepo;
        return this;
    }

    public CloneOrFindGithubPagesThemeRepoBuilder gitStorageFolderPath(
            Path gitStorageFolderPath
    ) {
        this.gitStorageFolderPath = Objects.requireNonNull(gitStorageFolderPath);
        return this;
    }

    public CloneOrFindGithubPagesThemeRepoBuilder gitCloner(GitCloner gitCloner) {
        this.gitCloner = Objects.requireNonNull(gitCloner);
        return this;
    }

    public CloneOrFindGithubPagesThemeRepoBuilder gitHubPageThemeRemoteConfig(
            GitRemoteConfig gitHubPageThemeRemoteConfig
    ) {
        this.gitHubPageThemeRemoteConfig = Objects.requireNonNull(gitHubPageThemeRemoteConfig);
        return this;
    }

    public CloneOrFindGithubPagesThemeRepoBuilder checkoutBranch(String branchName) {
        this.branchName = Objects.requireNonNull(branchName);
        return this;
    }

    public CloneOrFindGithubPagesThemeRepo build() {
        if(usingCacheRepo) {
            var hook = new FindGithubPagesThemeLocalPath(gitStorageFolderPath);
            return new CloneOrFindGithubPagesThemeRepo(hook);
        }

        var hook = CloningGithubPagesThemeRepo.createHook(
                gitCloner, gitHubPageThemeRemoteConfig, branchName
        );
        return new CloneOrFindGithubPagesThemeRepo(hook);
    }
}
