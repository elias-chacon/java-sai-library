package io.github.eliaschacon.sailibrary.models;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class ChatMessage {
    private final String role;
    private final List<Map<String, Object>> content;

    public ChatMessage(String role, String text) {
        this.role = Objects.requireNonNull(role);
        this.content = List.of(Map.of("type", "text", "text", text));
    }

    public ChatMessage(String role, List<Map<String, Object>> content) {
        this.role = Objects.requireNonNull(role);
        this.content = List.copyOf(content);
    }

    public Map<String, Object> toMap() {
        return Map.of("role", role, "content", content);
    }
}
