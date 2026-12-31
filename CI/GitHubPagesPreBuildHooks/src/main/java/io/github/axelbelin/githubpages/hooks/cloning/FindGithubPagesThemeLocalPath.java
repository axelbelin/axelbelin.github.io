package io.github.axelbelin.githubpages.hooks.cloning;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Optional;

public final class FindGithubPagesThemeLocalPath
        implements CloneOrFindGitHubPagesHook {
    private final Path gitStorageFolderPath;

    FindGithubPagesThemeLocalPath(Path gitStorageFolderPath) {
        this.gitStorageFolderPath = gitStorageFolderPath;
    }

    @Override
    public Optional<Path> run() throws IOException {
        try(var clonedGitRepos = Files.list(gitStorageFolderPath)) {
            return clonedGitRepos
                    .max(Comparator.comparingLong(path -> path.toFile().lastModified()));
        }
    }
}
