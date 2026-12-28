import io.github.axelbelin.githubpages.config.GitHubPageConfig;
import io.github.axelbelin.githubpages.hooks.CopyGitHubPageThemeFiles;
import io.github.axelbelin.githubpages.hooks.ParseAndBuildGitHubPageConfig;
import io.github.axelbelin.html.editor.HtmlEditor;
import io.github.axelbelin.git.ClonedGitRepo;
import io.github.axelbelin.git.GitCloner;

import static java.lang.System.exit;

void main(String[] args) {
    var pageConfigFilePath = Path.of(args[0]);
    var debugMode = Boolean.parseBoolean(args[1]);
    var gitStorageFolderPath = Path.of("..", "tmp"); // TODO args[1]


    // STEP 1 =========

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

    Path themeRootPath = null;

    if(debugMode) {
        var debugModeErrMsg = "DEBUG MODE : None cloned repository found in directory : " + gitStorageFolderPath;
        try(var clonedGitRepos = Files.list(gitStorageFolderPath)) {
            themeRootPath = clonedGitRepos
                    .max(Comparator.comparingLong(path -> path.toFile().lastModified()))
                    .orElseThrow(() -> new RuntimeException(debugModeErrMsg));
        } catch (IOException e) {
            System.err.println(debugModeErrMsg);
            System.err.println(e.getMessage());
            exit(1);
        }
    } else {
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

        themeRootPath = clonedGitRepo.localDirectoryPath();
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
    // TODO add redirection at the top of head html file ......

    var headHtmlFilePath = gitHubPageConfig.headHtmlFilePath();

    HtmlEditor htmlEditor = null;

    try {
        htmlEditor = HtmlEditor.openHtmlFile(headHtmlFilePath);
    } catch (IOException e) {
        System.err.println("Unable to parse current GitHub Page HTML file : " + headHtmlFilePath);
        System.err.println(e.getMessage());
        exit(1);
    }


    var htmlContentToMergePath = Path.of("src", "main", "resources", "static", "head.html");
    var mergeErrMessage = "Unable to merge HTML content in file : %1s into current GitHub Page HTML file : %2s"
            .formatted(htmlContentToMergePath, headHtmlFilePath);
    try {
//        htmlEditor.insertBeforeHeadTag("toto");
        var mergeActions = htmlEditor.mergeHtml(htmlContentToMergePath);
        if(mergeActions.isEmpty()) {
            throw new IllegalStateException(mergeErrMessage);
        }

    } catch (IOException e) {
        System.err.println(mergeErrMessage);
        System.err.println(e.getMessage());
        exit(1);
    }

    try {
        htmlEditor.save();

        System.out.println(Files.readString(headHtmlFilePath, StandardCharsets.UTF_8));
    } catch (IOException e) {
        System.err.println("Unable to save HTML file : " + headHtmlFilePath);
        System.err.println(e.getMessage());
        exit(1);
    }
}
