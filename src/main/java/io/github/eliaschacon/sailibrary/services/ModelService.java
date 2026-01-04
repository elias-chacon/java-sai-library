package io.github.eliaschacon.sailibrary.services;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.eliaschacon.sailibrary.enums.ModelType;
import io.github.eliaschacon.sailibrary.http.HttpClientBase;
import io.github.eliaschacon.sailibrary.models.Result;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class ModelService extends BaseService {
    public ModelService(HttpClientBase httpClient, String baseUrl, Map<String, String> headers) {
        super(httpClient, baseUrl, headers);
    }

    public Result<JsonNode> getModels() {
        return get("/api/models", Map.of());
    }

    public Result<JsonNode> getRealtimeModels() {
        return get("/api/models/realtime", Map.of());
    }

    public List<JsonNode> filterModelsByType(JsonNode models, ModelType type) {
        if (models == null || !models.isArray()) return Collections.emptyList();
        final var list = new ArrayList<JsonNode>();
        models.forEach(node -> {
            final var t = node.has("type") ? node.get("type").asInt() : -1;
            if (t == type.ordinal()) list.add(node);
        });
        return list;
    }
}
