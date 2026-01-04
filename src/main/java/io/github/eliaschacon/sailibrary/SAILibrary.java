package io.github.eliaschacon.sailibrary;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.eliaschacon.sailibrary.enums.Env;
import io.github.eliaschacon.sailibrary.enums.ModelType;
import io.github.eliaschacon.sailibrary.http.HttpClientBase;
import io.github.eliaschacon.sailibrary.http.JavaHttpClient;
import io.github.eliaschacon.sailibrary.http.LoggingHttpClient;
import io.github.eliaschacon.sailibrary.http.RetryHttpClient;
import io.github.eliaschacon.sailibrary.models.ChatMessage;
import io.github.eliaschacon.sailibrary.models.Result;
import io.github.eliaschacon.sailibrary.services.*;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * SAILibrary - Java 17 port of the PowerShell SAI Library client.
 * Cohesive single-file implementation intended to be split across files for production.
 * <p>
 * Notes:
 * - Uses Jackson (ObjectMapper) for JSON handling.
 * - Uses java.net.http.HttpClient for HTTP requests.
 * - Result<T> is used to wrap success/error and payload.
 * - Services extend BaseService and return Result<JsonNode>.
 * <pre>
 *     // Example: create library with builder
 *     final var lib = new SAILibrary.ConfigBuilder()
 *             .withApiKey(System.getenv("SAI_API_KEY")) // optional
 *             .withBaseUrl(System.getenv("SAI_API_BASE_URL")) // optional
 *             .withTimeout(30)
 *             .enableRequestLogging()
 *             .enableRetryLogic(3)
 *             .build();
 *
 *         final var connection = lib.testConnection();
 *         if (connection.success) {
 *             System.out.println("Connection OK");
 *         } else {
 *             System.err.println("Connection failed: " + connection.errorMessage);
 *         }
 * </pre>
 */
@Slf4j
public final class SAILibrary {
    private HealthService health;
    private ProfileService profile;
    private ModelService models;
    private ChatService chat;
    private TemplateService templates;
    private ConversationService conversations;
    private WorkspaceService workspaces;
    private ToolHistoryService toolHistory;
    private CategoryService categories;
    private FileService files;
    private UserSecretsService userSecrets;
    private NotificationService notifications;

    private final HttpClientBase httpClient;
    private String selectedModel;
    private List<JsonNode> availableModels = List.of();

    private SAILibrary(String apiKey, String baseUrl, HttpClientBase httpClient) {
        baseUrl = normalizeBaseUrl(checkForBaseUrl(baseUrl));
        apiKey = checkForApiKey(apiKey);
        final var client = Objects.requireNonNull(httpClient);
        final var headers = createDefaultHeaders(apiKey);

        this.httpClient = client;
        initializeServices(headers, baseUrl, client);
        loadModels();
    }

    private static String normalizeBaseUrl(String baseUrl) {
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    private static Map<String, String> createDefaultHeaders(String apiKey) {
        return Map.of("X-Api-Key", apiKey, "Content-Type", "application/json");
    }

    private void initializeServices(Map<String, String> headers, String baseUrl, HttpClientBase client) {
        this.health = new HealthService(client, baseUrl, headers);
        this.profile = new ProfileService(client, baseUrl, headers);
        this.models = new ModelService(client, baseUrl, headers);
        this.chat = new ChatService(client, baseUrl, headers);
        this.templates = new TemplateService(client, baseUrl, headers);
        this.conversations = new ConversationService(client, baseUrl, headers);
        this.workspaces = new WorkspaceService(client, baseUrl, headers);
        this.toolHistory = new ToolHistoryService(client, baseUrl, headers);
        this.categories = new CategoryService(client, baseUrl, headers);
        this.files = new FileService(client, baseUrl, headers);
        this.userSecrets = new UserSecretsService(client, baseUrl, headers);
        this.notifications = new NotificationService(client, baseUrl, headers);
    }

    private List<Map<String, Object>> buildMessageList(String userMessage, String systemPrompt) {
        final var messages = new ArrayList<Map<String, Object>>();
        if (systemPrompt != null && !systemPrompt.isBlank()) {
            messages.add(new ChatMessage("system", systemPrompt).toMap());
        }
        messages.add(new ChatMessage("user", userMessage).toMap());
        return messages;
    }

    private static String checkForEnv(Env envEnum, String value) {
        if (value != null && !value.isBlank()) return value;
        final var env = envEnum.getEnvValue();
        if (env != null && !env.isBlank()) return env;
        throw new IllegalArgumentException(String.format("%s is required. Provide parameter or set %s environment variable.", envEnum.getDescription(), envEnum.name()));
    }

    private static String checkForBaseUrl(String baseUrl) {
        return checkForEnv(Env.SAI_API_BASE_URL, baseUrl);
    }

    private static String checkForApiKey(String apiKey) {
        return checkForEnv(Env.SAI_API_KEY, apiKey);
    }

    public HealthService health() {
        return health;
    }

    public ProfileService profile() {
        return profile;
    }

    public ModelService models() {
        return models;
    }

    public ChatService chat() {
        return chat;
    }

    public TemplateService templates() {
        return templates;
    }

    public ConversationService conversations() {
        return conversations;
    }

    public WorkspaceService workspaces() {
        return workspaces;
    }

    public ToolHistoryService toolHistory() {
        return toolHistory;
    }

    public CategoryService categories() {
        return categories;
    }

    public FileService files() {
        return files;
    }

    public UserSecretsService userSecrets() {
        return userSecrets;
    }

    public NotificationService notifications() {
        return notifications;
    }

    public Result<JsonNode> testConnection() {
        return health.checkHealth();
    }

    private void loadModels() {
        final var res = models.getModels();
        if (!res.success) {
            log.info("Failed to load models: {}", res.errorMessage); // removido %n
            availableModels = List.of();
            return;
        }

        if (res.data.isArray()) {
            availableModels = convertJsonArrayToList(res.data);
            log.info("Loaded {} models", availableModels.size()); // removido %n
        } else {
            availableModels = List.of();
        }
    }

    private List<JsonNode> convertJsonArrayToList(JsonNode arrayNode) {
        final var list = new ArrayList<JsonNode>();
        arrayNode.forEach(list::add);
        return Collections.unmodifiableList(list);
    }

    public void setModel(String modelName) {
        final var found = availableModels.stream()
            .filter(n -> n.has("name") && n.get("name").asText().equals(modelName))
            .findFirst();
        if (found.isPresent()) {
            selectedModel = modelName;
            log.info("Model set to: {}%n", modelName);
            return;
        }
        final var names = availableModels.stream().map(n -> n.has("name") ? n.get("name").asText() : "<unknown>").collect(Collectors.joining(", "));
        throw new IllegalStateException("Model '" + modelName + "' not found. Available: " + names);
    }

    public List<JsonNode> getChatModels() {
        return models.filterModelsByType(mapListToArrayNode(availableModels), ModelType.Chat);
    }

    public List<JsonNode> getAudioModels() {
        return models.filterModelsByType(mapListToArrayNode(availableModels), ModelType.Audio);
    }

    public List<JsonNode> getImageModels() {
        return models.filterModelsByType(mapListToArrayNode(availableModels), ModelType.Image);
    }

    private JsonNode mapListToArrayNode(List<JsonNode> list) {
        final var mapper = new ObjectMapper();
        final var arr = mapper.createArrayNode();
        list.forEach(arr::add);
        return arr;
    }

    private void validateModelIsSelected() {
        if (selectedModel == null || selectedModel.isBlank()) {
            throw new IllegalStateException("No model selected. Use setModel() to select a model.");
        }
    }

    public Result<JsonNode> sendMessage(String message, String systemPrompt, Map<String, Object> options) {
        validateModelIsSelected();
        final var messages = buildMessageList(message, systemPrompt);
        final var finalOptions = options == null ? Map.<String, Object>of() : options;
        return chat.sendCompletion(messages, selectedModel, finalOptions);
    }

    public Result<JsonNode> sendChatWithHistory(List<Map<String, Object>> messages, Map<String, Object> options) {
        if (selectedModel == null || selectedModel.isBlank())
            return Result.error("No model selected. Use setModel() to select a model.");
        return chat.sendCompletion(messages, selectedModel, options == null ? Map.of() : options);
    }

    public ChatMessage createMessage(String role, String content) {
        return new ChatMessage(role, content);
    }

    public ChatMessage createMessageWithImage(String role, String text, String imageUrl, String detail) {
        final var content = new ArrayList<Map<String, Object>>();
        content.add(Map.of("type", "text", "text", text));
        content.add(Map.of("type", "image_url", "image_url", Map.of("url", imageUrl, "detail", detail == null ? "auto" : detail)));
        return new ChatMessage(role, content);
    }

    public Map<String, Object> getApiInfo() {
        return Map.of(
            "SelectedModel", selectedModel,
            "AvailableModelsCount", availableModels.size(),
            "ChatModelsCount", getChatModels().size(),
            "AudioModelsCount", getAudioModels().size(),
            "ImageModelsCount", getImageModels().size(),
            "ServicesLoaded", List.of("Health", "Profile", "Models", "Chat", "Templates", "Conversations", "Workspaces", "ToolHistory", "Categories", "Files", "UserSecrets", "Notifications")
        );
    }

    public void refreshModels() {
        loadModels();
    }

    public static final class Factory {
        public static SAILibrary create(String apiKey) {
            return create(apiKey, Env.SAI_API_BASE_URL.getEnvValue());
        }

        public static SAILibrary create(String apiKey, String baseUrl) {
            final var client = new JavaHttpClient();
            return new SAILibrary(apiKey, baseUrl, client);
        }

        public static SAILibrary createWithCustomHttpClient(String apiKey, String baseUrl, HttpClientBase client) {
            return new SAILibrary(apiKey, baseUrl, client);
        }
    }

    public static final class ConfigBuilder {
        private String apiKey = Env.SAI_API_KEY.getEnvValue();
        private String baseUrl = Env.SAI_API_BASE_URL.getEnvValue();
        private int timeoutSeconds = 30;
        private boolean enableRetry = false;
        private int maxRetries = 3;
        private boolean enableLogging = false;

        public ConfigBuilder withApiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        public ConfigBuilder withBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public ConfigBuilder withTimeout(int seconds) {
            this.timeoutSeconds = seconds;
            return this;
        }

        public ConfigBuilder enableRetryLogic(int maxRetries) {
            this.enableRetry = true;
            this.maxRetries = maxRetries;
            return this;
        }

        public ConfigBuilder enableRequestLogging() {
            this.enableLogging = true;
            return this;
        }

        public SAILibrary build() {
            final var key = SAILibrary.checkForApiKey(apiKey);
            HttpClientBase httpClient = new JavaHttpClient();
            httpClient.setTimeoutSeconds(timeoutSeconds);
            if (enableLogging) httpClient = new LoggingHttpClient(httpClient);
            if (enableRetry) httpClient = new RetryHttpClient(httpClient, maxRetries);
            return Factory.createWithCustomHttpClient(key, baseUrl, httpClient);
        }
    }

    public static final class Extensions {
        private static <T> Result<T> executeWithRetry(Supplier<Result<T>> operation, int maxRetries) {
            int attempt = 0;
            Result<T> lastResult = null;

            while (attempt < maxRetries) {
                attempt++;
                lastResult = operation.get();

                if (lastResult.success) {
                    return lastResult;
                }

                if (attempt < maxRetries) {
                    waitBeforeRetry(attempt);
                }
            }

            return lastResult;
        }

        private static void waitBeforeRetry(int attempt) {
            try {
                final var delayMillis = (long) Math.pow(2, attempt) * 1000L;
                Thread.sleep(delayMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Retry interrupted", e);
            }
        }

        public static Result<JsonNode> executeTemplateWithRetry(SAILibrary sai, String templateId,
                                                                Map<String, Object> inputs, int maxRetries) {
            return executeWithRetry(() -> sai.templates.executeTemplate(templateId, inputs, Map.of()), maxRetries);
        }

        public static Result<JsonNode> sendMessageWithRetry(SAILibrary sai, String message,
                                                            String systemPrompt, int maxRetries) {
            return executeWithRetry(() -> sai.sendMessage(message, systemPrompt, Map.of()), maxRetries);
        }

        public static List<String> extractTextFromChatResponse(Result<JsonNode> chatResult) {
            if (chatResult == null || !chatResult.success || chatResult.data == null) return List.of();
            final var list = new ArrayList<String>();
            final var root = chatResult.data;
            if (root.has("choices") && root.get("choices").isArray()) {
                root.get("choices").forEach(choice -> {
                    if (choice.has("message") && choice.get("message").has("content")) {
                        list.add(choice.get("message").get("content").toString());
                    }
                });
            }
            return list;
        }

        public static Map<String, Object> createConversationContext(List<Map<String, Object>> messages) {
            final var context = new HashMap<String, Object>();
            context.put("MessageCount", messages == null ? 0 : messages.size());
            final var roles = new ArrayList<String>();
            int totalLength = 0;
            if (messages != null) {
                for (var m : messages) {
                    final var r = (String) m.get("role");
                    if (r != null) roles.add(r);
                    final var c = m.get("content");
                    if (c instanceof String s) totalLength += s.length();
                }
            }
            context.put("Roles", roles);
            context.put("TotalLength", totalLength);
            context.put("UniqueRoles", roles.stream().distinct().collect(Collectors.toList()));
            return context;
        }
    }
}
