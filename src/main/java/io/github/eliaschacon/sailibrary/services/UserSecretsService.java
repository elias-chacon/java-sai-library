package io.github.eliaschacon.sailibrary.services;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.eliaschacon.sailibrary.http.HttpClientBase;
import io.github.eliaschacon.sailibrary.models.Result;

import java.util.Map;

public final class UserSecretsService extends BaseService {
    public UserSecretsService(HttpClientBase httpClient, String baseUrl, Map<String, String> headers) {
        super(httpClient, baseUrl, headers);
    }

    public Result<JsonNode> getSecrets() {
        return get("/api/secrets", Map.of());
    }

    public Result<JsonNode> createSecret(String variable, String secret) {
        return post("/api/secrets", Map.of("variable", variable, "secret", secret), Map.of());
    }

    public Result<JsonNode> updateSecret(String id, String variable, String secret) {
        return put("/api/secrets/" + id, Map.of("variable", variable, "secret", secret), Map.of());
    }

    public Result<JsonNode> deleteSecret(String id) {
        return delete("/api/secrets/" + id, Map.of());
    }
}
