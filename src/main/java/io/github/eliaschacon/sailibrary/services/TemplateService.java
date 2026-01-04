package io.github.eliaschacon.sailibrary.services;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.eliaschacon.sailibrary.http.HttpClientBase;
import io.github.eliaschacon.sailibrary.models.Result;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class TemplateService extends BaseService {
    public TemplateService(HttpClientBase httpClient, String baseUrl, Map<String, String> headers) {
        super(httpClient, baseUrl, headers);
    }

    public Result<JsonNode> getTemplates(Map<String, Object> filters) {
        return get("/api/templates/list", filters == null ? Map.of() : filters);
    }

    public Result<JsonNode> getTemplate(String id) {
        return get("/api/templates/" + id, Map.of());
    }

    public Result<JsonNode> getTemplateView(String id) {
        return get("/api/templates/" + id + "/view", Map.of());
    }

    public Result<JsonNode> executeTemplate(String id, Map<String, Object> inputs, Map<String, Object> options) {
        final var queryParams = new HashMap<String, Object>();
        if (options != null) {
            Optional.ofNullable(options.get("workspaceId")).ifPresent(v -> queryParams.put("workspaceId", v));
            Optional.ofNullable(options.get("seed")).ifPresent(v -> queryParams.put("seed", v));
            Optional.ofNullable(options.get("modelOverride")).ifPresent(v -> queryParams.put("modelOverride", v));
        }
        final var data = new HashMap<String, Object>();
        data.put("inputs", inputs == null ? Map.of() : inputs);
        if (options != null && options.containsKey("chatMessages"))
            data.put("chatMessages", options.get("chatMessages"));
        if (options != null && options.containsKey("secrets")) data.put("secrets", options.get("secrets"));
        return post("/api/templates/" + id + "/execute", data, queryParams);
    }

    public Result<JsonNode> executeChatTemplate(String id, List<Map<String, Object>> messages, String workspaceId) {
        final var queryParams = workspaceId == null ? Map.<String, Object>of() : Map.of("workspaceId", workspaceId);
        final var data = Map.of("messages", messages);
        return post("/api/templates/" + id + "/chatexecute", data, (Map<String, Object>) queryParams);
    }

    public Result<JsonNode> getSubscribedTemplates() {
        return get("/api/templates/subscribed", Map.of());
    }

    public Result<JsonNode> getOwnedTemplates() {
        return get("/api/templates/owned", Map.of());
    }

    public Result<JsonNode> subscribeToTemplate(String id) {
        return put("/api/templates/subscribe/" + id, null, Map.of());
    }

    public Result<JsonNode> unsubscribeFromTemplate(String id) {
        return put("/api/templates/unsubscribe/" + id, null, Map.of());
    }
}
