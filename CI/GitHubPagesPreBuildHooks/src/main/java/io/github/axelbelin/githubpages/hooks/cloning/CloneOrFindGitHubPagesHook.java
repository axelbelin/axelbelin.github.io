package io.github.axelbelin.githubpages.hooks.cloning;

import io.github.axelbelin.githubpages.hooks.GitHubPagesHook;

import java.nio.file.Path;
import java.util.Optional;

sealed interface CloneOrFindGitHubPagesHook
        extends GitHubPagesHook<Optional<Path>>
        permits CloneOrFindGithubPagesThemeRepo,
        CloningGithubPagesThemeRepo,
        FindGithubPagesThemeLocalPath {}
