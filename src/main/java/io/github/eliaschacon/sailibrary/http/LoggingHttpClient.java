package io.github.eliaschacon.sailibrary.http;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.eliaschacon.sailibrary.enums.RequestMethod;
import io.github.eliaschacon.sailibrary.models.Result;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Slf4j
public final class LoggingHttpClient implements HttpClientBase {
    private final HttpClientBase inner;
    private int timeoutSeconds;

    public LoggingHttpClient(HttpClientBase inner) {
        this.inner = Objects.requireNonNull(inner);
        this.timeoutSeconds = inner.getTimeoutSeconds();
    }

    @Override
    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    @Override
    public void setTimeoutSeconds(int seconds) {
        this.timeoutSeconds = seconds;
        inner.setTimeoutSeconds(seconds);
    }

    @Override
    public Result<JsonNode> makeRequest(String uri, RequestMethod method, Map<String, String> headers, String body) {
        final var start = System.nanoTime();
        log.info("🌐 {} {}%n", method, uri);
        final var result = inner.makeRequest(uri, method, headers, body);
        final var elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        final var status = result.success ? "✅" : "❌";
        log.info("{} Completed in {}ms%n", status, elapsedMs);
        return result;
    }
}
