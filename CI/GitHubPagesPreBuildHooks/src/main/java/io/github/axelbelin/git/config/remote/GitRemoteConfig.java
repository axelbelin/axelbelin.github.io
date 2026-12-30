package io.github.axelbelin.git;


public record GitRemoteConfig(String remoteUrl) {
    static final class GitRemoteConfigBuilder {
        private String provider; // TODO enum .....
    }
}
