package io.github.eliaschacon.sailibrary.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.eliaschacon.sailibrary.http.HttpClientBase;
import io.github.eliaschacon.sailibrary.http.JavaHttpClient;
import io.github.eliaschacon.sailibrary.models.Result;
import io.github.eliaschacon.sailibrary.utils.UriBuilder;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.time.Duration;
import java.util.*;

public final class FileService extends BaseService {
    public FileService(HttpClientBase httpClient, String baseUrl, Map<String, String> headers) {
        super(httpClient, baseUrl, headers);
    }

    private static byte[] buildMultipartBytes(File file, String boundary) throws IOException {
        final var nl = "\r\n";
        final var bb = new ArrayList<byte[]>();
        final var prefix = ("--" + boundary + nl).getBytes();
        bb.add(prefix);
        final var disposition = ("Content-Disposition: form-data; name=\"file\"; filename=\"" + file.getName() + "\"" + nl).getBytes();
        bb.add(disposition);
        final var contentType = ("Content-Type: application/octet-stream" + nl + nl).getBytes();
        bb.add(contentType);
        bb.add(Files.readAllBytes(file.toPath()));
        bb.add(nl.getBytes());
        final var end = ("--" + boundary + "--" + nl).getBytes();
        bb.add(end);
        final var totalLen = bb.stream().mapToInt(b -> b.length).sum();
        final var out = new byte[totalLen];
        var pos = 0;
        for (var part : bb) {
            System.arraycopy(part, 0, out, pos, part.length);
            pos += part.length;
        }
        return out;
    }

    public Result<JsonNode> getUploadToken(String containerName, String filename, String folder) {
        final var q = new HashMap<String, Object>();
        q.put("folder", folder == null ? "useruploads" : folder);
        Optional.ofNullable(containerName).ifPresent(v -> q.put("containerName", v));
        Optional.ofNullable(filename).ifPresent(v -> q.put("filename", v));
        return get("/api/storage/uploadtoken", q);
    }

    /**
     * Upload a file using multipart/form-data.
     * Simple implementation that builds multipart body in memory.
     */
    public Result<JsonNode> uploadFile(String filePath, String model) {
        final var file = new File(filePath);
        if (!file.exists()) return Result.error("File not found: " + filePath);

        final var q = new HashMap<String, Object>();
        Optional.ofNullable(model).ifPresent(v -> q.put("model", v));
        final var uri = UriBuilder.build(baseUrl, "/api/provider-files/upload", q);

        try {
            final var boundary = UUID.randomUUID().toString();
            final var bytes = buildMultipartBytes(file, boundary);
            final var headersForUpload = new HashMap<>(headers);
            headersForUpload.remove("Content-Type"); // let set below
            headersForUpload.put("Content-Type", "multipart/form-data; boundary=" + boundary);
            // delegate to http client via a very small adapter: since our HttpClientBase doesn't accept raw bytes directly,
            // We create a temporary JSON wrapper approach: call endpoint with raw multipart via a custom JavaHttpClient extension.
            if (httpClient instanceof JavaHttpClient jhc) {
                // we will use a direct java.net.http call for multipart (bypass base http client)
                final var http = HttpClient.newBuilder().build();
                final var request = HttpRequest.newBuilder()
                    .uri(URI.create(uri))
                    .timeout(Duration.ofSeconds(httpClient.getTimeoutSeconds()))
                    .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                    .POST(HttpRequest.BodyPublishers.ofByteArray(bytes))
                    .build();
                final var response = http.send(request, HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    final var mapper = new ObjectMapper();
                    final var json = mapper.readTree(response.body());
                    return Result.success(json, Map.of("status", response.statusCode()));
                } else {
                    return Result.error("HTTP " + response.statusCode() + ": " + response.body());
                }
            } else {
                return Result.error("Multipart upload is only supported when using the built-in JavaHttpClient");
            }
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            return Result.error("File upload failed: " + e.getMessage());
        }
    }

    public Result<JsonNode> downloadFile(String model, String fileId) {
        final var q = new HashMap<String, Object>();
        Optional.ofNullable(model).ifPresent(v -> q.put("model", v));
        Optional.ofNullable(fileId).ifPresent(v -> q.put("fileId", v));
        return get("/api/provider-files/download", q);
    }
}
