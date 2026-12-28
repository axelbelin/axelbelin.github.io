package io.github.axelbelin.githubpages.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

public class YamlParser {
    private final Path yamlFilePath;
    private final ObjectMapper yamlMapper;

    private YamlParser(Path yamlFilePath, ObjectMapper yamlMapper) {
        this.yamlFilePath = yamlFilePath;
        this.yamlMapper = yamlMapper;
    }

    public static YamlParser fromYamlFile(Path yamlFilePath) {
        Objects.requireNonNull(yamlFilePath);
        var yamlMapper = new ObjectMapper(new YAMLFactory());
        yamlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        return new YamlParser(yamlFilePath, yamlMapper);
    }

    public <T> T parse(Class<T> dtoClass) throws IOException {
        return yamlMapper.readValue(Files.readString(yamlFilePath), Objects.requireNonNull(dtoClass));
    }
}
