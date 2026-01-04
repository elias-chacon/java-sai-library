package io.github.eliaschacon.sailibrary.services;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.eliaschacon.sailibrary.http.HttpClientBase;
import io.github.eliaschacon.sailibrary.models.Result;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class CategoryService extends BaseService {
    public CategoryService(HttpClientBase httpClient, String baseUrl, Map<String, String> headers) {
        super(httpClient, baseUrl, headers);
    }

    public Result<JsonNode> getCategories(List<Integer> types, String parentCategoryKeyName, String name) {
        final var q = new HashMap<String, Object>();
        if (types != null && !types.isEmpty()) q.put("types", types);
        Optional.ofNullable(parentCategoryKeyName).ifPresent(v -> q.put("parentCategoryKeyName", v));
        Optional.ofNullable(name).ifPresent(v -> q.put("name", v));
        return get("/api/category", q);
    }

    public Result<JsonNode> getCategoryTypes() {
        return get("/api/category/types", Map.of());
    }

    public Result<JsonNode> getCategory(String id) {
        return get("/api/category/" + id, Map.of());
    }
}
