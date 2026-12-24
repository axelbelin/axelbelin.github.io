import io.github.axelbelin.githubpages.config.GitHubPageConfig;
import io.github.axelbelin.githubpages.hooks.CopyGitHubPageThemeFiles;
import io.github.axelbelin.githubpages.hooks.ParseAndBuildGitHubPageConfig;
import io.github.axelbelin.githubpages.util.HtmlEditor;
import io.github.axelbelin.githubpages.util.git.ClonedGitRepo;
import io.github.axelbelin.githubpages.util.git.GitCloner;

import static java.lang.System.exit;

void main(String[] args) {
    // STEP 1 =========
    var gitStorageFolderPath = Path.of("..", "tmp");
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


    // STEP 2 =========
    var pageConfigFilePath = Path.of(args[0]);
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


    // STEP 3 =========
    var gitHubPageThemeUrl = "https://github.com/jekyll/%s.git".formatted(gitHubPageConfig.theme());

    ClonedGitRepo clonedGitRepo = null;

    try {
        clonedGitRepo = gitCloner.cloneRepository(gitHubPageThemeUrl);
    } catch (IOException e) {
        System.err.println("Unable to clone repository at URL : " + gitHubPageThemeUrl);
        System.err.println(e.getMessage());
        exit(1);
    }

    // FIXME retrieve version in Gemfile ????
    clonedGitRepo.checkoutTrackingRemoteBranch("2.5-stable");


    // STEP 4 =========

    var themeRootPath = clonedGitRepo.localDirectoryPath();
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
    // TODO add redirection at the top of head html file ......

    var headHtmlFilePath = gitHubPageConfig.headHtmlFilePath();

    HtmlEditor htmlEditor = null;

    try {
        htmlEditor = HtmlEditor.parseHtmlFile(headHtmlFilePath);
    } catch (IOException e) {
        System.err.println("Unable to parse current GitHub Page HTML file : " + headHtmlFilePath);
        System.err.println(e.getMessage());
        exit(1);
    }

    htmlEditor.insertBeforeHeadTag("toto");

    try {
        htmlEditor.save();
    } catch (IOException e) {
        System.err.println("Unable to save HTML file : " + headHtmlFilePath);
        System.err.println(e.getMessage());
        exit(1);
    }
}
