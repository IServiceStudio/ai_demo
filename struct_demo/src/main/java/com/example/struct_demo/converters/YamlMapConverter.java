package com.example.struct_demo.converters;

import org.springframework.ai.converter.StructuredOutputConverter;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class YamlMapConverter implements StructuredOutputConverter<Map<String, String>> {
    @Override
    public String getFormat() {
        return """
                Your response must be YAML, no markdown, no explanation.
                Use flat "key: value" lines only. Example:
                name: 林深
                age: 28
                """;
    }

    @Override
    public Map<String, String> convert(String source) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String line : source.split("\\R")) {
            String s = line.trim();
            if (s.isEmpty() || s.startsWith("#")) {
                continue;
            }
            int idx = s.indexOf(':');
            if (idx > 0) {
                map.put(s.substring(0, idx).trim(), s.substring(idx + 1).trim());
            }
        }
        return map;
    }
}
