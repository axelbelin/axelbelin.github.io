package io.github.axelbelin.githubpages.hooks.cloning;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

public final class CloneOrFindGithubPagesThemeRepo implements CloneOrFindGitHubPagesHook {
    private final CloneOrFindGitHubPagesHook hook;

    CloneOrFindGithubPagesThemeRepo(CloneOrFindGitHubPagesHook hook) {
        this.hook = hook;
    }

    @Override
    public Optional<Path> run() throws IOException {
        return hook.run();
    }
}
