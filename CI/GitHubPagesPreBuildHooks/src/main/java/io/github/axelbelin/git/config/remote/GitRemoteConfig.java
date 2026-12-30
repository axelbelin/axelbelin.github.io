package io.github.axelbelin.git.config.remote;


public record GitRemoteConfig(String remoteUrl) {
    public enum GitRemotePlatformDomain {
        GITHUB("github.com"),
        GITLAB("gitlab.com");

        private final String gitRemotePlatformDomain;

        GitRemotePlatformDomain(String gitRemotePlatformDomain) {
            this.gitRemotePlatformDomain = gitRemotePlatformDomain;
        }

        String gitRemotePlatformDomain() {
            return gitRemotePlatformDomain;
        }
    }
}
