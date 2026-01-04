package io.github.eliaschacon.sailibrary.services;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.eliaschacon.sailibrary.http.HttpClientBase;
import io.github.eliaschacon.sailibrary.models.Result;

import java.util.Map;

public final class WorkspaceService extends BaseService {
    public WorkspaceService(HttpClientBase httpClient, String baseUrl, Map<String, String> headers) {
        super(httpClient, baseUrl, headers);
    }

    public Result<JsonNode> getWorkspaces(int resultSize, int page) {
        return get("/api/workspaces", Map.of("ResultSize", resultSize, "Page", page));
    }

    public Result<JsonNode> getWorkspace(String id) {
        return get("/api/workspaces/" + id, Map.of());
    }

    public Result<JsonNode> addTemplateToWorkspace(String workspaceId, String templateId) {
        return post("/api/workspaces/" + workspaceId + "/templates/" + templateId, null, Map.of());
    }

    public Result<JsonNode> removeTemplateFromWorkspace(String workspaceId, String templateId) {
        return delete("/api/workspaces/" + workspaceId + "/templates/" + templateId, Map.of());
    }
}
