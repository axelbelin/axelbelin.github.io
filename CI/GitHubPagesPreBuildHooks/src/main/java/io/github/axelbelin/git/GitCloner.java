package io.github.axelbelin.git;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import io.github.axelbelin.FileUtil;
import io.github.axelbelin.git.config.remote.GitRemoteConfig;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;

public final class GitCloner {
  private final Path storageFolderPath;

  private GitCloner(Path storageFolderPath) {
    this.storageFolderPath = storageFolderPath;
  }

  private static Path findStorageFolder(Path storageFolderPath) {
    return Files.exists(storageFolderPath) ? storageFolderPath : null;
  }

  private static Git download(Path workFolder, String remoteUrl) throws GitAPIException {
    return Git.cloneRepository()
            .setURI(remoteUrl)
            .setDirectory(workFolder.toFile())
            .call();
  }

  private Path findStorageFolder() {
    return findStorageFolder(storageFolderPath);
  }

//  private static String getRepositoryNameFromUrl(String remoteUrl) {
//    var url = remoteUrl.split("/");
//    var name = url[url.length - 1];
//    return name.substring(0, name.lastIndexOf(".git"));
//  }

  public static GitCloner usingStorageFolder(Path storageFolderPath) throws IOException {
    FileUtil.createDirectoryIfNotExists(Objects.requireNonNull(storageFolderPath));
    return new GitCloner(storageFolderPath);
  }

  public ClonedGitRepo cloneRepository(GitRemoteConfig remoteConfig) throws IOException {
    Objects.requireNonNull(remoteConfig);

    var storageFolderPath = findStorageFolder();
    if(storageFolderPath == null) {
      throw new RuntimeException("Cannot find local storage folder : %s".formatted(this.storageFolderPath));
    }

    var localDirectoryPath = FileUtil.createTempDirectory(storageFolderPath, "TEMP_GIT");

    try (var repoRef = download(localDirectoryPath, remoteConfig.remoteUrl())) {
      return new ClonedGitRepo(localDirectoryPath, repoRef);
    } catch (GitAPIException e) {
      throw new RuntimeException(e);
    }
  }
}
