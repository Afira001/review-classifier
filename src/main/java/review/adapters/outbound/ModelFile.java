package review.adapters.outbound;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class ModelFile {
    private ModelFile() {
    }

    public static Map<String, Double> load(Path path, ObjectMapper json) throws IOException {
        JsonNode document;
        try (InputStream input = Files.newInputStream(path)) {
            document = json.readTree(input);
        }
        if (document == null || !document.isObject() || document.isEmpty()) {
            throw new IOException("Модель должна содержать словарь весов");
        }
        Map<String, Double> weights = new HashMap<>();
        for (var entry : document.properties()) {
            JsonNode weight = entry.getValue();
            if (entry.getKey().isBlank() || !weight.isNumber()
                    || !Double.isFinite(weight.doubleValue())) {
                throw new IOException("Модель содержит некорректный вес");
            }
            weights.put(entry.getKey(), weight.doubleValue());
        }
        return weights;
    }
}
