package io.github.axelbelin.githubpages.hooks;

import java.io.IOException;

public interface GitHubPagesHook<T> {
    T run() throws IOException;
}
