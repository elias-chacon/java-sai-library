package io.github.eliaschacon.sailibrary.services;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.eliaschacon.sailibrary.http.HttpClientBase;
import io.github.eliaschacon.sailibrary.models.Result;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ChatService extends BaseService {
    public ChatService(HttpClientBase httpClient, String baseUrl, Map<String, String> headers) {
        super(httpClient, baseUrl, headers);
    }

    public Result<JsonNode> sendCompletion(List<Map<String, Object>> messages, String model, Map<String, Object> options) {
        final var data = new LinkedHashMap<String, Object>();
        data.put("messages", messages);
        data.put("model", model);
        data.put("temperature", options != null && options.containsKey("temperature") ? options.get("temperature") : 0.7);
        data.put("max_tokens", options != null && options.containsKey("max_tokens") ? options.get("max_tokens") : 1000);
        if (options != null && options.containsKey("seed")) data.put("seed", options.get("seed"));
        return post("/api/prompt/v1/chat/completions", data, Map.of());
    }
}
