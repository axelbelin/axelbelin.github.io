package io.github.axelbelin.githubpages.util.git;

import org.eclipse.jgit.api.CreateBranchCommand;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public final class ClonedGitRepo {
    private final Path directoryPath;
    private final Git repoRef;

    ClonedGitRepo(Path directoryPath, Git repoRef) {
        this.directoryPath = directoryPath;
        this.repoRef = repoRef;
    }

    public void checkoutTrackingRemoteBranch(String remoteBranchName) {
        Objects.requireNonNull(remoteBranchName);

        try {
            repoRef.checkout()
                    .setCreateBranch(true)
                    .setName(remoteBranchName)
                    .setUpstreamMode(CreateBranchCommand.SetupUpstreamMode.TRACK)
                    .setStartPoint("origin/" + remoteBranchName)
                    .call();
        } catch (GitAPIException e) {
            throw new RuntimeException(e);
        }
    }

    public void checkoutHead() throws IOException {
        try {
            repoRef.checkout()
                    .setName(repoRef.getRepository().getBranch())
                    .call();
        } catch (GitAPIException e) {
            throw new RuntimeException(e);
        }
    }

    public Path localDirectoryPath() {
        return directoryPath;
    }
}
