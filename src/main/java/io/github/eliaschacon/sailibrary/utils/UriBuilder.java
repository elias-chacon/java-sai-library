package io.github.eliaschacon.sailibrary.utils;

import java.util.Map;
import java.util.stream.Collectors;

public class UriBuilder {
    private UriBuilder() {}

    public static String build(String baseUri, String endpoint, Map<String, Object> queryParams) {
        final var uriBuilder = new StringBuilder();
        uriBuilder.append(baseUri);

        if (!endpoint.startsWith("/")) {
            uriBuilder.append('/');
        }
        uriBuilder.append(endpoint);

        if (queryParams != null && !queryParams.isEmpty()) {
            appendQueryParams(uriBuilder, queryParams); // método novo
        }

        return uriBuilder.toString();
    }

    private static void appendQueryParams(StringBuilder builder, Map<String, Object> queryParams) { // método novo
        final var queryString = queryParams.entrySet().stream()
            .flatMap(QueryParamEncoder::toQueryParamStream)
            .collect(Collectors.joining("&"));

        if (!queryString.isBlank()) {
            builder.append('?').append(queryString);
        }
    }
}
