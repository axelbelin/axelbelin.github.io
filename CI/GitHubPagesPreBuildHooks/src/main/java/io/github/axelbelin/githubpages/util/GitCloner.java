package io.github.axelbelin.githubpages.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;

public final class GitCloner {
  private final String repositoryParentFolder;
  private final String remoteUrl;

  public GitCloner(String repositoryParentFolder, String remoteUrl) {
    this.repositoryParentFolder = Objects.requireNonNull(repositoryParentFolder);
    this.remoteUrl =  Objects.requireNonNull(remoteUrl);
  }

  private Path getRepositoryParentFolder() {
    var folder = Path.of(repositoryParentFolder);
    if (!Files.exists(folder)) {
      try {
        Files.createDirectory(folder);
      } catch (IOException e) {
        throw new RuntimeException(e);
      }
    }
    return folder;
  }

  private Git download(Path workFolder) throws GitAPIException {
    return Git.cloneRepository()
            .setURI(remoteUrl)
            .setDirectory(workFolder.toFile())
            .call();
  }

//  private static String getRepositoryNameFromUrl(String remoteUrl) {
//    var url = remoteUrl.split("/");
//    var name = url[url.length - 1];
//    return name.substring(0, name.lastIndexOf(".git"));
//  }

  public Path cloneRepository() throws IOException {
    var workFolder = Files.createTempDirectory(getRepositoryParentFolder(), "TEMP_");

    try (var git = download(workFolder)) {
      git.checkout().setName(git.getRepository().getBranch()).call();
    } catch (GitAPIException e) {
      throw new RuntimeException(e);
    }

    return workFolder;
  }
}
