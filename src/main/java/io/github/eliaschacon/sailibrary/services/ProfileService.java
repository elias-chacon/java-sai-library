package io.github.eliaschacon.sailibrary.services;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.eliaschacon.sailibrary.http.HttpClientBase;
import io.github.eliaschacon.sailibrary.models.Result;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

public final class ProfileService extends BaseService {
    public ProfileService(HttpClientBase httpClient, String baseUrl, Map<String, String> headers) {
        super(httpClient, baseUrl, headers);
    }

    private static String encodePath(String s) {
        try {
            return URLEncoder.encode(s, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return s;
        }
    }

    public Result<JsonNode> getConfig() {
        return get("/api/profile/config", Map.of());
    }

    public Result<JsonNode> getLanguage() {
        return get("/api/profile/language", Map.of());
    }

    public Result<JsonNode> setLanguage(String language) {
        return put("/api/profile/language/" + encodePath(language), null, Map.of());
    }

    public Result<JsonNode> getName() {
        return get("/api/profile/name", Map.of());
    }

    public Result<JsonNode> getEmail() {
        return get("/api/profile/email", Map.of());
    }

    public Result<JsonNode> isDeveloper() {
        return get("/api/profile/developer", Map.of());
    }

    public Result<JsonNode> isAdmin() {
        return get("/api/profile/admin", Map.of());
    }
}
