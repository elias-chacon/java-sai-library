package io.github.eliaschacon.sailibrary.services;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.eliaschacon.sailibrary.enums.RequestMethod;
import io.github.eliaschacon.sailibrary.http.HttpClientBase;
import io.github.eliaschacon.sailibrary.models.Result;
import io.github.eliaschacon.sailibrary.utils.UriBuilder;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public abstract class BaseService {
    protected final HttpClientBase httpClient;
    protected final String baseUrl;
    protected final Map<String, String> headers;
    protected final ObjectMapper mapper = new ObjectMapper();

    protected BaseService(HttpClientBase httpClient, String baseUrl, Map<String, String> headers) {
        this.httpClient = Objects.requireNonNull(httpClient);
        this.baseUrl = Objects.requireNonNull(baseUrl).replaceAll("/+$", "");
        this.headers = headers == null ? new HashMap<>() : new HashMap<>(headers);
    }

    private static String encode(String s) {
        try {
            return URLEncoder.encode(s, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return s;
        }
    }

    protected Result<JsonNode> get(String endpoint, Map<String, Object> queryParams) {
        final var uri = UriBuilder.build(baseUrl, endpoint, queryParams);
        return httpClient.makeRequest(uri, RequestMethod.GET, headers, null);
    }

    protected Result<JsonNode> post(String endpoint, Object data, Map<String, Object> queryParams) {
        final var uri = UriBuilder.build(baseUrl, endpoint, queryParams);
        final var body = toJson(data);
        return httpClient.makeRequest(uri, RequestMethod.POST, headers, body);
    }

    protected Result<JsonNode> put(String endpoint, Object data, Map<String, Object> queryParams) {
        final var uri = UriBuilder.build(baseUrl, endpoint, queryParams);
        final var body = toJson(data);
        return httpClient.makeRequest(uri, RequestMethod.PUT, headers, body);
    }

    protected Result<JsonNode> patch(String endpoint, Object data, Map<String, Object> queryParams) {
        final var uri = UriBuilder.build(baseUrl, endpoint, queryParams);
        final var body = toJson(data);
        return httpClient.makeRequest(uri, RequestMethod.PATCH, headers, body);
    }

    protected Result<JsonNode> delete(String endpoint, Map<String, Object> queryParams) {
        final var uri = UriBuilder.build(baseUrl, endpoint, queryParams);
        return httpClient.makeRequest(uri, RequestMethod.DELETE, headers, null);
    }

    protected String toJson(Object data) {
        if (data == null) return null;
        try {
            return mapper.writeValueAsString(data);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize JSON", e);
        }
    }
}
