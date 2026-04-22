package com.c0lap5o.useragent;

import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.support.DefaultPropertySourceFactory;
import org.springframework.core.io.support.EncodedResource;
import org.yaml.snakeyaml.Yaml;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class YamlPropertySourceFactory extends DefaultPropertySourceFactory {
    @Override
    public PropertySource<?> createPropertySource(String name, EncodedResource resource)
            throws IOException {
        // Carrega YAML externo
        Yaml yaml = new Yaml();
        InputStream input = resource.getResource().getInputStream();
        Map<String, Object> yamlMap = yaml.load(input);

        return new MapPropertySource(name, flattenYamlMap(yamlMap));
    }

    private Map<String, Object> flattenYamlMap(Map<String, Object> source) {
        Map<String, Object> flatMap = new HashMap<>();
        flatten(null, source, flatMap);
        return flatMap;
    }

    private void flatten(String prefix, Object value, Map<String, Object> target) {
        if (value instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> map = (Map<String, Object>) value;
            map.forEach((key, val) -> flatten(prefix != null ? prefix + "." + key : key, val, target));
        } else {
            target.put(prefix, value);
        }
    }
}
