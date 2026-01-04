package io.github.eliaschacon.sailibrary.http;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.eliaschacon.sailibrary.enums.RequestMethod;
import io.github.eliaschacon.sailibrary.models.Result;

import java.util.Map;

public interface HttpClientBase {
    int getTimeoutSeconds();

    void setTimeoutSeconds(int seconds);

    Result<JsonNode> makeRequest(String uri, RequestMethod method, Map<String, String> headers, String body);
}
