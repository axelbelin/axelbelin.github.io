import io.github.axelbelin.githubpages.GitHubPageConfig;
import io.github.axelbelin.githubpages.util.GitCloner;
import io.github.axelbelin.githubpages.util.YamlParser;

import static java.lang.System.exit;

void main(String[] args) {
    var yamlFilePath = Path.of(args[0]);

    var yamlParser = YamlParser.fromYamlFile(yamlFilePath);

    var gitHubPageThemeUrl = "";
    try {
        var config = yamlParser.parse(GitHubPageConfig.class);
        gitHubPageThemeUrl = "https://github.com/jekyll/%s.git".formatted(config.theme());
    } catch (IOException e) {
        System.err.println("Unable to parse GitHub Pages YAML configuration file : " + yamlFilePath);
        System.err.println(e.getMessage());
        exit(1);
    }

    var gitCloner = new GitCloner("../tmp", gitHubPageThemeUrl);

    Path gitHubPageThemeDir = null;

    try {
        gitHubPageThemeDir = gitCloner.cloneRepository();
    } catch (IOException e) {
        System.err.println("Unable to clone repository at URL : " + gitHubPageThemeUrl);
        System.err.println(e.getMessage());
        exit(1);
    }

    // TODO copy file from theme into _include directory ....
}
