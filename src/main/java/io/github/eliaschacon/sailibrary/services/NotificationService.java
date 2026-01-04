package io.github.eliaschacon.sailibrary.services;

import com.fasterxml.jackson.databind.JsonNode;
import io.github.eliaschacon.sailibrary.http.HttpClientBase;
import io.github.eliaschacon.sailibrary.models.Result;

import java.util.Map;

public final class NotificationService extends BaseService {
    public NotificationService(HttpClientBase httpClient, String baseUrl, Map<String, String> headers) {
        super(httpClient, baseUrl, headers);
    }

    public Result<JsonNode> getNotifications() {
        return get("/api/notifications", Map.of());
    }

    public Result<JsonNode> markNotificationAsRead(String id) {
        return patch("/api/notifications/" + id + "/read", null, Map.of());
    }

    public Result<JsonNode> markAllNotificationsAsRead() {
        return patch("/api/notifications/mark-all-read", null, Map.of());
    }

    public Result<JsonNode> dismissNotification(String id) {
        return patch("/api/notifications/" + id + "/dismiss", null, Map.of());
    }

    public Result<JsonNode> getUnreadCount() {
        return get("/api/notifications/count/unread", Map.of());
    }
}
