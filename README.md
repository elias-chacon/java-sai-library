# SAILibrary - Java Client for AI Services

## Visão Geral

A SAILibrary é uma biblioteca Java robusta e type-safe para interagir com serviços de IA. Projetada com princípios SOLID e padrões de projeto, oferece uma API fluente e extensível para integração com APIs de IA modernas.

## Características

- **Completo**: Suporte para chat, modelos, templates, conversas, arquivos, espaços de trabalho e mais
- **Configurável**: Builders para configuração flexível com logging, retry e timeouts
- **Resiliente**: Padrões de retry exponencial e decorators para HTTP
- **Type-safe**: Tipos seguros e imutáveis onde apropriado
- **Extensível**: Arquitetura baseada em interfaces permite customização
- **Produto**: Logging detalhado e tratamento de erros robusto

## Instalação

### Maven
```xml
<dependency>
    <groupId>io.github.barbatchov</groupId>
    <artifactId>sai-library</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

### Gradle
```gradle
implementation 'io.github.barbatchov:sai-library:1.0-SNAPSHOT'
```

## Configuração Rápida

### Usando variáveis de ambiente
```bash
export SAI_API_KEY="sua-chave-api"
export SAI_API_BASE_URL="https://api.servicedominio.com"
```

### Criação simples
```java
SAILibrary sai = SAILibrary.Factory.create("sua-chave-api");
```

### Configuração avançada com Builder
```java
SAILibrary sai = new SAILibrary.ConfigBuilder()
    .withApiKey("sua-chave-api")
    .withBaseUrl("https://api.servicedominio.com")
    .withTimeout(60)
    .enableRequestLogging()
    .enableRetryLogic(3)
    .build();
```

## Uso Básico

### Teste de conexão
```java
Result<JsonNode> health = sai.testConnection();
if (health.success) {
    System.out.println("✅ Conectado com sucesso!");
}
```

### Listar modelos disponíveis
```java
sai.refreshModels();
List<JsonNode> chatModels = sai.getChatModels();
List<JsonNode> audioModels = sai.getAudioModels();
List<JsonNode> imageModels = sai.getImageModels();
```

### Selecionar modelo
```java
sai.setModel("gpt-4-turbo");
```

### Enviar mensagem simples
```java
Result<JsonNode> response = sai.sendMessage(
    "Explique o conceito de machine learning",
    "Você é um assistente de IA útil",
    Map.of("temperature", 0.7, "max_tokens", 1000)
);

if (response.success) {
    List<String> texts = SAILibrary.Extensions.extractTextFromChatResponse(response);
    texts.forEach(System.out::println);
}
```

## Serviços Disponíveis

### Chat Service
```java
ChatService chat = sai.chat();
List<Map<String, Object>> messages = List.of(
    new ChatMessage("user", "Olá, como você está?").toMap()
);
Result<JsonNode> completion = chat.sendCompletion(messages, "gpt-4", Map.of());
```

### Model Service
```java
ModelService models = sai.models();
Result<JsonNode> allModels = models.getModels();
Result<JsonNode> realtimeModels = models.getRealtimeModels();
```

### Template Service
```java
TemplateService templates = sai.templates();
Result<JsonNode> templateList = templates.getTemplates(Map.of("category", "finance"));
Result<JsonNode> execution = templates.executeTemplate(
    "template-id",
    Map.of("input1", "valor"),
    Map.of("workspaceId", "workspace-123")
);
```

### Conversation Service
```java
ConversationService conversations = sai.conversations();
Result<JsonNode> newConversation = conversations.createConversation(
    "Minha Conversa",
    "template-id",
    "workspace-id"
);
```

### File Service
```java
FileService files = sai.files();
Result<JsonNode> upload = files.uploadFile("/caminho/para/arquivo.pdf", "gpt-4-vision");
```

### Workspace Service
```java
WorkspaceService workspaces = sai.workspaces();
Result<JsonNode> workspaceList = workspaces.getWorkspaces(20, 1);
```

### User Secrets Service
```java
UserSecretsService secrets = sai.userSecrets();
Result<JsonNode> newSecret = secrets.createSecret("API_KEY", "valor-secreto");
```

## Mensagens com Conteúdo Multimodal

```java
// Mensagem de texto simples
ChatMessage textMessage = sai.createMessage("user", "Olá mundo");

// Mensagem com imagem
ChatMessage imageMessage = sai.createMessageWithImage(
    "user",
    "Descreva esta imagem",
    "https://example.com/image.jpg",
    "high"
);
```

## Padrões Avançados

### Decorators HTTP
A biblioteca utiliza o padrão Decorator para funcionalidades HTTP:

```java
HttpClientBase client = new JavaHttpClient();
client = new LoggingHttpClient(client);    // Adiciona logging
client = new RetryHttpClient(client, 3);   // Adiciona retry

SAILibrary sai = SAILibrary.Factory.createWithCustomHttpClient(
    "api-key",
    "base-url",
    client
);
```

### Retry com Backoff Exponencial
```java
// Uso interno automático via ConfigBuilder
SAILibrary sai = new SAILibrary.ConfigBuilder()
    .enableRetryLogic(3)  // Retry com backoff exponencial
    .build();

// Ou uso manual via Extensions
Result<JsonNode> result = SAILibrary.Extensions.sendMessageWithRetry(
    sai,
    "Mensagem importante",
    "Sistema de contexto",
    3
);
```

### Builder Pattern para Configuração
```java
SAILibrary sai = new SAILibrary.ConfigBuilder()
    .withApiKey(System.getenv("SAI_API_KEY"))
    .withBaseUrl("https://api.custom-domain.com")
    .withTimeout(120)                    // 2 minutos de timeout
    .enableRequestLogging()              // Logs detalhados
    .enableRetryLogic(5)                 // 5 tentativas com backoff
    .build();
```

## Tratamento de Erros

### Padrão Result<T>
Todos os métodos retornam `Result<T>` para tratamento consistente de erros:

```java
Result<JsonNode> result = sai.sendMessage("mensagem", null, null);

if (result.success) {
    // Processar dados
    JsonNode data = result.data;
    Map<String, Object> metadata = result.metadata;
} else {
    // Tratar erro
    String error = result.errorMessage;
    System.err.println("Erro: " + error);
}
```

### Exceções para Erros de Configuração
```java
try {
    SAILibrary sai = SAILibrary.Factory.create(null); // API key ausente
} catch (IllegalArgumentException e) {
    System.err.println("Configuração inválida: " + e.getMessage());
}

try {
    sai.setModel("modelo-inexistente");
} catch (IllegalStateException e) {
    System.err.println("Modelo não disponível: " + e.getMessage());
}
```

## Utilitários

### Extração de Texto de Respostas
```java
Result<JsonNode> chatResponse = sai.sendMessage("Pergunta", null, null);
List<String> texts = SAILibrary.Extensions.extractTextFromChatResponse(chatResponse);
```

### Análise de Contexto de Conversação
```java
List<Map<String, Object>> messages = List.of(
    Map.of("role", "user", "content", "Olá"),
    Map.of("role", "assistant", "content", "Oi! Como posso ajudar?")
);

Map<String, Object> context = SAILibrary.Extensions.createConversationContext(messages);
// Resultado: {MessageCount=2, Roles=["user","assistant"], TotalLength=24, ...}
```

## Configuração de Ambiente

### Variáveis de Ambiente Suportadas
```bash
SAI_API_KEY=sua-chave-aqui
SAI_API_BASE_URL=https://api.dominio.com
```

### Prioridade de Configuração
1. Parâmetros explícitos no código
2. Variáveis de ambiente
3. Valor padrão (se houver)

## Estrutura do Projeto

```
sailibrary/
├── enums/
│   ├── Env.java          # Variáveis de ambiente
│   ├── ModelType.java    # Tipos de modelo (Chat, Audio, Image)
│   └── RequestMethod.java # Métodos HTTP
├── http/
│   ├── HttpClientBase.java     # Interface HTTP
│   ├── JavaHttpClient.java     # Implementação Java 11+
│   ├── LoggingHttpClient.java  # Decorator de logging
│   └── RetryHttpClient.java    # Decorator de retry
├── models/
│   ├── ChatMessage.java # Modelo de mensagem
│   └── Result.java      # Resultado de operações
├── services/
│   ├── BaseService.java          # Serviço base
│   ├── ChatService.java          # Serviço de chat
│   ├── ModelService.java         # Serviço de modelos
│   ├── TemplateService.java      # Serviço de templates
│   ├── ConversationService.java  # Serviço de conversas
│   ├── WorkspaceService.java     # Serviço de workspaces
│   ├── FileService.java          # Serviço de arquivos
│   ├── UserSecretsService.java   # Serviço de segredos
│   ├── HealthService.java        # Serviço de health check
│   ├── ProfileService.java       # Serviço de perfil
│   ├── NotificationService.java  # Serviço de notificações
│   ├── CategoryService.java      # Serviço de categorias
│   └── ToolHistoryService.java   # Serviço de histórico
├── utils/
│   ├── UriBuilder.java          # Construtor de URIs
│   └── QueryParamEncoder.java   # Codificador de parâmetros
└── SAILibrary.java              # Classe principal
```

## Requisitos

- Java 17 ou superior
- Dependências:
    - Jackson Databind 2.15.2+
    - Lombok 1.18.42+
    - SLF4J (via com.guicedee.services:sl4j)

## Melhores Práticas

### 1. Reutilização de Instância
```java
// Criar uma vez, usar muitas vezes
SAILibrary sai = new SAILibrary.ConfigBuilder().build();

// Reutilizar para múltiplas operações
sai.setModel("gpt-4");
Result<JsonNode> r1 = sai.sendMessage("Pergunta 1", null, null);
Result<JsonNode> r2 = sai.sendMessage("Pergunta 2", null, null);
```

### 2. Configuração de Timeout
```java
// Ajustar timeout para operações longas
SAILibrary sai = new SAILibrary.ConfigBuilder()
    .withTimeout(300) // 5 minutos para processamento longo
    .build();
```

### 3. Monitoramento com Logging
```java
// Habilitar logging para debugging
SAILibrary sai = new SAILibrary.ConfigBuilder()
    .enableRequestLogging() // Logs de requisição/resposta
    .build();
```

## Exemplo Completo

```java
import io.github.eliaschacon.sailibrary.SAILibrary;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.Map;

public class AIClientExample {
    public static void main(String[] args) {
        // Configuração
        SAILibrary ai = new SAILibrary.ConfigBuilder()
            .withApiKey(System.getenv("SAI_API_KEY"))
            .withBaseUrl("https://api.ai-service.com")
            .enableRequestLogging()
            .enableRetryLogic(3)
            .build();
        
        // Health check
        if (!ai.testConnection().success) {
            System.err.println("❌ Falha na conexão");
            return;
        }
        
        // Carregar e selecionar modelo
        ai.refreshModels();
        ai.setModel("gpt-4-turbo");
        
        // Enviar mensagem
        Result<JsonNode> response = ai.sendMessage(
            "Explique blockchain em termos simples",
            "Você é um professor de tecnologia paciente",
            Map.of("temperature", 0.5, "max_tokens", 500)
        );
        
        // Processar resposta
        if (response.success) {
            SAILibrary.Extensions.extractTextFromChatResponse(response)
                .forEach(text -> System.out.println("🤖: " + text));
        } else {
            System.err.println("Erro: " + response.errorMessage);
        }
    }
}
```

## Solução de Problemas

### Erro: "No model selected"
```java
// Certifique-se de selecionar um modelo antes de enviar mensagens
sai.refreshModels(); // Carrega modelos disponíveis
sai.setModel("nome-do-modelo"); // Seleciona modelo
```

### Erro: "Environment variable not found"
```bash
# Configure as variáveis de ambiente
export SAI_API_KEY="sua-chave"
export SAI_API_BASE_URL="https://api.dominio.com"
```

### Erro: "HTTP Request failed"
```java
// Aumente timeout ou habilite retry
SAILibrary sai = new SAILibrary.ConfigBuilder()
    .withTimeout(120)
    .enableRetryLogic(5)
    .build();
```

## Contribuição

1. Fork o repositório
2. Crie uma branch para sua feature (`git checkout -b feature/incrivel`)
3. Commit suas mudanças (`git commit -am 'Adiciona feature incrível'`)
4. Push para a branch (`git push origin feature/incrivel`)
5. Abra um Pull Request

## Licença

Este projeto está licenciado sob a MIT License - veja o arquivo LICENSE para detalhes.

## Suporte

Para suporte, reporte issues no repositório GitHub ou consulte a documentação da API.