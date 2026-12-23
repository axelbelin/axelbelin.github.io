package io.github.axelbelin.githubpages.util.git;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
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
    if(findStorageFolder(Objects.requireNonNull(storageFolderPath)) == null) {
      Files.createDirectory(storageFolderPath);
    }

    return new GitCloner(storageFolderPath);
  }

  public ClonedGitRepo cloneRepository(String remoteUrl) throws IOException {
    Objects.requireNonNull(remoteUrl);

    var storageFolderPath = findStorageFolder();
    if(storageFolderPath == null) {
      throw new RuntimeException("Cannot find local storage folder : %s".formatted(this.storageFolderPath));
    }

    var localDirectoryPath = Files.createTempDirectory(storageFolderPath, "TEMP_");

    try (var repoRef = download(localDirectoryPath, remoteUrl)) {
      return new ClonedGitRepo(localDirectoryPath, repoRef);
    } catch (GitAPIException e) {
      throw new RuntimeException(e);
    }
  }
}
