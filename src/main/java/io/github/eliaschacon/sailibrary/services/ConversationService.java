package io.github.eliaschacon.sailibrary.services;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.eliaschacon.sailibrary.http.HttpClientBase;
import io.github.eliaschacon.sailibrary.models.Result;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class ConversationService extends BaseService {
    public ConversationService(HttpClientBase httpClient, String baseUrl, Map<String, String> headers) {
        super(httpClient, baseUrl, headers);
    }

    public Result<JsonNode> createConversation(String title, String templateId, String workspaceId) {
        final var data = new HashMap<String, Object>();
        data.put("title", title);
        Optional.ofNullable(templateId).ifPresent(v -> data.put("templateId", v));
        Optional.ofNullable(workspaceId).ifPresent(v -> data.put("workspaceId", v));
        return post("/api/conversations", data, Map.of());
    }

    public Result<JsonNode> getConversations(String templateId, String workspaceId) {
        final var query = new HashMap<String, Object>();
        Optional.ofNullable(templateId).ifPresent(v -> query.put("templateId", v));
        Optional.ofNullable(workspaceId).ifPresent(v -> query.put("workspaceId", v));
        return get("/api/conversations", query);
    }

    public Result<JsonNode> getConversation(String conversationId, String workspaceId) {
        final var query = new HashMap<String, Object>();
        Optional.ofNullable(workspaceId).ifPresent(v -> query.put("workspaceId", v));
        return get("/api/conversations/" + conversationId, query);
    }

    public Result<JsonNode> deleteConversation(String conversationId) {
        return delete("/api/conversations/" + conversationId, Map.of());
    }

    public Result<JsonNode> updateConversationTitle(String conversationId, String title) {
        final var data = Map.of("title", title);
        return put("/api/conversations/" + conversationId + "/title", data, Map.of());
    }
}
