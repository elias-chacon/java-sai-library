package io.github.eliaschacon.sailibrary.http;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.eliaschacon.sailibrary.enums.RequestMethod;
import io.github.eliaschacon.sailibrary.models.Result;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Objects;

@Slf4j
public final class RetryHttpClient implements HttpClientBase {
    private final HttpClientBase inner;
    private final int maxRetries;
    private int timeoutSeconds;

    public RetryHttpClient(HttpClientBase inner, int maxRetries) {
        this.inner = Objects.requireNonNull(inner);
        this.maxRetries = Math.max(1, maxRetries);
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
        int attempt = 0;
        Result<JsonNode> last = null;
        do {
            attempt++;
            last = inner.makeRequest(uri, method, headers, body);
            if (last.success) {
                return last;
            }
            if (attempt < maxRetries) {
                final var delaySeconds = (long) Math.pow(2, attempt);
                log.info("🔄 Retry {}/{} in {}s ({})%n", attempt, maxRetries, delaySeconds, last.errorMessage);
                try {
                    Thread.sleep(delaySeconds * 1000L);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
            }
        } while (attempt < maxRetries);
        return last;
    }
}
