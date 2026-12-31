package io.github.axelbelin.githubpages.hooks.cloning;

import io.github.axelbelin.git.GitCloner;
import io.github.axelbelin.git.config.remote.GitRemoteConfig;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

public final class CloningGithubPagesThemeRepo
        implements CloneOrFindGitHubPagesHook {
    private final GitCloner gitCloner;
    private final GitRemoteConfig gitHubPageThemeRemoteConfig;
    private final String branchName;

    private CloningGithubPagesThemeRepo(
            GitCloner gitCloner, GitRemoteConfig gitHubPageThemeRemoteConfig, String branchName
    ) {
        this.gitCloner = gitCloner;
        this.gitHubPageThemeRemoteConfig = gitHubPageThemeRemoteConfig;
        this.branchName = branchName;
    }

    static CloningGithubPagesThemeRepo createHook(
            GitCloner gitCloner, GitRemoteConfig gitHubPageThemeRemoteConfig, String branchName
    ) {
        Objects.requireNonNull(gitCloner);
        Objects.requireNonNull(gitHubPageThemeRemoteConfig);
        Objects.requireNonNull(branchName);

        if(branchName.isEmpty()) {
            throw new IllegalArgumentException("Missing branch to checkout name");
        }

        return new CloningGithubPagesThemeRepo(gitCloner, gitHubPageThemeRemoteConfig, branchName);
    }

    @Override
    public Optional<Path> run() throws IOException {
        var clonedGitRepo = gitCloner.cloneRepository(gitHubPageThemeRemoteConfig);
        clonedGitRepo.checkoutTrackingRemoteBranch(branchName);
        return Optional.of(clonedGitRepo.localDirectoryPath());
    }
}
