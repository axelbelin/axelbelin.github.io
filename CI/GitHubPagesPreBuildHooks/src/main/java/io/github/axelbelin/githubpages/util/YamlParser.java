package io.github.axelbelin.githubpages.hooks.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public class YamlParser {
    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());
    private final File yamlFile;

    private YamlParser(File yamlFile) {
        this.yamlFile = yamlFile;
    }

    public static YamlParser fromYamlFile(Path yamlFilePath) {
        Objects.requireNonNull(yamlFilePath);
        return new YamlParser(new File(yamlFilePath.toString()));
    }

    public <T> T parse(Class<T> dtoClass) throws IOException {
        return yamlMapper.readValue(yamlFile, Objects.requireNonNull(dtoClass));
    }
}
