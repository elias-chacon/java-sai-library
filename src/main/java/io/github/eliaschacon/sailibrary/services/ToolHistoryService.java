package io.github.eliaschacon.sailibrary.services;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.eliaschacon.sailibrary.http.HttpClientBase;
import io.github.eliaschacon.sailibrary.models.Result;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class ToolHistoryService extends BaseService {
    public ToolHistoryService(HttpClientBase httpClient, String baseUrl, Map<String, String> headers) {
        super(httpClient, baseUrl, headers);
    }

    public Result<JsonNode> getToolHistory(String templateId, List<String> templateIds, String workspaceId) {
        final var q = new HashMap<String, Object>();
        Optional.ofNullable(templateId).ifPresent(v -> q.put("templateId", v));
        if (templateIds != null && !templateIds.isEmpty()) q.put("templateIds", templateIds);
        Optional.ofNullable(workspaceId).ifPresent(v -> q.put("workspaceId", v));
        return get("/api/tool-history", q);
    }

    public Result<JsonNode> createToolHistory(String templateId, Map<String, Object> inputs, List<Map<String, Object>> chatMessages, String workspaceId) {
        final var data = new HashMap<String, Object>();
        data.put("templateId", templateId);
        data.put("inputs", inputs == null ? Map.of() : inputs);
        data.put("chatMessages", chatMessages == null ? List.of() : chatMessages);
        Optional.ofNullable(workspaceId).ifPresent(v -> data.put("workspaceId", v));
        return post("/api/tool-history", data, Map.of());
    }

    public Result<JsonNode> getToolHistoryItem(String id, String workspaceId) {
        final var q = new HashMap<String, Object>();
        Optional.ofNullable(workspaceId).ifPresent(v -> q.put("workspaceId", v));
        return get("/api/tool-history/" + id, q);
    }

    public Result<JsonNode> deleteToolHistoryItem(String id) {
        return delete("/api/tool-history/" + id, Map.of());
    }

    public Result<JsonNode> searchToolHistory(String query, String workspaceId, int resultSize) {
        return get("/api/tool-history/search", Map.of("Query", query, "WorkspaceId", workspaceId, "ResultSize", resultSize));
    }

    public Result<JsonNode> restoreToolHistory(String id, String workspaceId) {
        final var data = new HashMap<String, Object>();
        Optional.ofNullable(workspaceId).ifPresent(v -> data.put("workspaceId", v));
        return post("/api/tool-history/" + id + "/restore", data, Map.of());
    }
}
