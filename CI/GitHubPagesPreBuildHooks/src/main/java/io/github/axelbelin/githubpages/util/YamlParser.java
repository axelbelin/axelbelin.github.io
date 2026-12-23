package io.github.axelbelin.githubpages.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

public class YamlParser {
    private final ObjectMapper yamlMapper;
    private final File yamlFile;

    private YamlParser(ObjectMapper yamlMapper, File yamlFile) {
        this.yamlMapper = yamlMapper;
        this.yamlFile = yamlFile;
    }

    public static YamlParser fromYamlFile(Path yamlFilePath) {
        Objects.requireNonNull(yamlFilePath);
        var yamlMapper = new ObjectMapper(new YAMLFactory());
        yamlMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        return new YamlParser(yamlMapper, new File(yamlFilePath.toString()));
    }

    public <T> T parse(Class<T> dtoClass) throws IOException {
        return yamlMapper.readValue(yamlFile, Objects.requireNonNull(dtoClass));
    }
}
