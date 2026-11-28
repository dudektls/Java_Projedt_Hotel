package cse.hms.client;

import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** API 명세서의 업무 경로와 요청 예시를 읽는다. */
final class ApiCatalog {
    private ApiCatalog() { }

    static List<JsonNode> load() throws IOException {
        try (InputStream in = ApiCatalog.class.getResourceAsStream("/api.json")) {
            if (in == null) throw new IOException("API 목록 리소스가 없습니다.");
            JsonNode catalog = ApiClient.JSON.readTree(in);
            if (catalog == null || !catalog.isArray()) {
                throw new IOException("API 목록 형식이 올바르지 않습니다.");
            }
            List<JsonNode> operations = new ArrayList<>();
            Set<String> paths = new HashSet<>();
            for (JsonNode operation : catalog) {
                if (!operation.path("name").isTextual()
                        || !operation.path("path").isTextual()
                        || !operation.has("template")
                        || !operation.path("optional").isArray()
                        || !paths.add(operation.path("path").asText())) {
                    throw new IOException("API 목록에 잘못되거나 중복된 경로가 있습니다.");
                }
                operations.add(operation);
            }
            return List.copyOf(operations);
        }
    }
}
