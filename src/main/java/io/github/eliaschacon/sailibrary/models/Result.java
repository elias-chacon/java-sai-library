package io.github.eliaschacon.sailibrary.models;

import java.util.Map;

public final class Result<T> {
    public final boolean success;
    public final T data;
    public final String errorMessage;
    public final Map<String, Object> metadata;

    private Result(boolean success, T data, String errorMessage, Map<String, Object> metadata) {
        this.success = success;
        this.data = data;
        this.errorMessage = errorMessage;
        this.metadata = metadata == null ? Map.of() : Map.copyOf(metadata);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(true, data, "", Map.of());
    }

    public static <T> Result<T> success(T data, Map<String, Object> metadata) {
        return new Result<>(true, data, "", metadata);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(false, null, message, Map.of());
    }
}
