package io.github.eliaschacon.sailibrary.http;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.eliaschacon.sailibrary.enums.RequestMethod;
import io.github.eliaschacon.sailibrary.models.Result;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

public final class JavaHttpClient implements HttpClientBase {
    private final HttpClient client;
    private final ObjectMapper mapper = new ObjectMapper();
    private int timeoutSeconds = 30;

    public JavaHttpClient() {
        this.client = HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();
    }

    @Override
    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    @Override
    public void setTimeoutSeconds(int seconds) {
        this.timeoutSeconds = seconds;
    }

    @Override
    public Result<JsonNode> makeRequest(String uri, RequestMethod method, Map<String, String> headers, String body) {
        try {
            final var builder = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .timeout(Duration.ofSeconds(timeoutSeconds));

            final var m = method;
            switch (m) {
                case GET -> builder.GET();
                case DELETE -> builder.DELETE();
                case POST -> builder.POST(HttpRequest.BodyPublishers.ofString(body == null ? "" : body));
                case PUT -> builder.PUT(HttpRequest.BodyPublishers.ofString(body == null ? "" : body));
                case PATCH -> builder.method("PATCH", HttpRequest.BodyPublishers.ofString(body == null ? "" : body));
                default -> builder.GET();
            }

            if (headers != null) {
                headers.forEach(builder::header);
            }

            final var request = builder.build();
            final var response = client.send(request, HttpResponse.BodyHandlers.ofString());
            final var status = response.statusCode();
            final var responseBody = response.body();

            if (status >= 200 && status < 300) {
                final var json = responseBody == null || responseBody.isBlank()
                    ? mapper.createObjectNode()
                    : mapper.readTree(responseBody);
                return Result.success(json, Map.of("status", status));
            } else {
                return Result.error("HTTP " + status + ": " + responseBody);
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            return Result.error("HTTP Request failed: " + e.getMessage());
        }
    }
}
