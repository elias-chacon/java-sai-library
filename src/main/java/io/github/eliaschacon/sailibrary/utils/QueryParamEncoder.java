package io.github.eliaschacon.sailibrary.utils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

public class QueryParamEncoder {
    private QueryParamEncoder() {}

    static String encode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8);
        } catch (Exception e) {
            return value;
        }
    }

    public static Stream<String> toQueryParamStream(Map.Entry<String, Object> entry) {
        final var key = entry.getKey();
        final var value = entry.getValue();

        if (value == null) {
            return Stream.empty();
        }

        if (value instanceof Iterable<?> iterable) {
            return StreamSupport.stream(iterable.spliterator(), false)
                .map(v -> buildParam(key, v));
        }

        return Stream.of(buildParam(key, value));
    }

    private static String buildParam(String key, Object value) {
        return encode(key) + "=" + encode(value.toString());
    }
}
