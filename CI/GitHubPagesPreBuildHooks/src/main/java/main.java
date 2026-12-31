import io.github.axelbelin.git.config.remote.GitRemoteConfig;
import io.github.axelbelin.git.config.remote.GitRemoteConfigBuilder;
import io.github.axelbelin.githubpages.config.GitHubPageConfig;
import io.github.axelbelin.githubpages.hooks.CopyGitHubPageThemeFiles;
import io.github.axelbelin.githubpages.hooks.ParseAndBuildGitHubPageConfig;
import io.github.axelbelin.githubpages.hooks.cloning.CloneOrFindGithubPagesThemeRepoBuilder;
import io.github.axelbelin.html.editor.HtmlEditor;
import io.github.axelbelin.git.GitCloner;

import java.util.logging.Logger;

import static java.lang.System.exit;

void main(String[] args) {
    var logger = Logger.getLogger(getClass().getName());

    var pageConfigFilePath = Path.of(args[0]);
    var gitStorageFolderPath = Path.of(args[1]);
    var usingCacheThemeRepo = Boolean.parseBoolean(args[2]);


    logger.info("========= STEP 1 =========");
    logger.info("Create a local storage folder for git repositories at : " + gitStorageFolderPath);

    GitCloner gitCloner = null;
    try {
        gitCloner = GitCloner.usingStorageFolder(gitStorageFolderPath);
    } catch (IOException e) {
        System.err.println(
                "Unable to find or create local storage folder for git repositories at : " + gitStorageFolderPath
        );
        System.err.println(e.getMessage());
        exit(1);
    }

    logger.info("STEP 1 ==> OK");


    // TODO swap with step 1 ....
    logger.info("========= STEP 2 =========");
    logger.info("Reading GitHub Pages configuration from : " + pageConfigFilePath);

    var pageRootPath = Path.of("..", "..");
    var pageConfigHook = ParseAndBuildGitHubPageConfig.fromConfigFilePath(
            pageConfigFilePath, pageRootPath, true
    );

    GitHubPageConfig gitHubPageConfig = null;

    try {
        gitHubPageConfig = pageConfigHook.run();
    } catch (IOException e) {
        System.err.println("Unable to parse and build GitHub Pages configuration");
        System.err.println(e.getMessage());
        exit(1);
    }

    logger.info("Reading GitHub Pages configuration ==> OK");


    logger.info("========= STEP 3 =========");
    // TODO ICIICIC log step 3 ........

//    var gitHubPageThemeUrl = "https://github.com/jekyll/%s.git".formatted(gitHubPageConfig.theme());

    var gitHubPageThemeRemoteConfig = GitRemoteConfigBuilder.builder()
            .platformDomain(GitRemoteConfig.GitRemotePlatformDomain.GITHUB)
            .repositoryOwnerName("jekyll")
            .repositoryName(gitHubPageConfig.theme())
            .build();

    var cloneOrFindThemeHook = CloneOrFindGithubPagesThemeRepoBuilder.builder()
            .usingCacheRepo(usingCacheThemeRepo)
            .gitStorageFolderPath(gitStorageFolderPath)
            .gitCloner(gitCloner)
            .gitHubPageThemeRemoteConfig(gitHubPageThemeRemoteConfig)
            // FIXME branhc name ==> retrieve version in Gemfile ????
            .checkoutBranch("2.5-stable")
            .build();

    Path themeRootPath = null;

    var errMsg = usingCacheThemeRepo
            ? "DEBUG MODE : None cloned repository found in directory : " + gitStorageFolderPath
            : "Unable to clone repository at URL : " + gitHubPageThemeRemoteConfig.remoteUrl();

    try {
        themeRootPath = cloneOrFindThemeHook.run()
                .orElseThrow(() -> new RuntimeException(errMsg));
    } catch (IOException e) {
        System.err.println(errMsg);
        System.err.println(e.getMessage());
        exit(1);
    }


    // STEP 4 =========

    var themeConfigFilePath = themeRootPath.resolve("_config.yml");
    var themeConfigHook = ParseAndBuildGitHubPageConfig.fromConfigFilePath(
            themeConfigFilePath, themeRootPath, false
    );

    GitHubPageConfig themeConfig = null;

    try {
        themeConfig = themeConfigHook.run();
    } catch (IOException e) {
        System.err.println("Unable to parse and build GitHub Pages Theme configuration");
        System.err.println(e.getMessage());
        exit(1);
    }


    // STEP 5 =========

    var copyThemeHook = new CopyGitHubPageThemeFiles(gitHubPageConfig, themeConfig);

    try {
        copyThemeHook.run();
    } catch (IOException e) {
        System.err.println("Unable to copy Theme configuration into current GitHub Page");
        System.err.println(e.getMessage());
        exit(1);
    }


    // STEP 6 =========

    var htmlEditor = new HtmlEditor();

    var headHtmlFilePath = gitHubPageConfig.headHtmlFilePath();

    var htmlContentToMergePath = Path.of("src", "main", "resources", "static", "head.html");
    var mergeErrMessage = "Unable to merge HTML content in file : %1s into current GitHub Page HTML file : %2s"
            .formatted(htmlContentToMergePath, headHtmlFilePath);

    try {
        htmlEditor.mergeHtml(headHtmlFilePath, htmlContentToMergePath);
    } catch (IOException e) {
        System.err.println(mergeErrMessage);
        System.err.println(e.getMessage());
        exit(1);
    }

    htmlEditor.deleteContentLocationComments(headHtmlFilePath);

    try {
        htmlEditor.save(headHtmlFilePath);

//        System.out.println(Files.readString(headHtmlFilePath, StandardCharsets.UTF_8));
    } catch (IOException e) {
        System.err.println("Unable to save HTML file : " + headHtmlFilePath);
        System.err.println(e.getMessage());
        exit(1);
    }
}
