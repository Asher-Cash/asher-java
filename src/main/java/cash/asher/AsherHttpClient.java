package cash.asher;

import cash.asher.exception.ApiException;
import cash.asher.exception.AsherException;
import cash.asher.exception.AuthenticationException;
import cash.asher.exception.ConnectionException;
import cash.asher.exception.InvalidRequestException;
import cash.asher.exception.NotFoundException;
import cash.asher.exception.PermissionException;
import cash.asher.exception.RateLimitException;
import com.fasterxml.jackson.databind.JsonNode;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Internal HTTP transport shared by every resource: builds requests, applies retry/backoff,
 * auto-generates idempotency keys, and maps non-2xx responses onto the {@link AsherException}
 * hierarchy. Not part of the SDK's public API.
 */
final class AsherHttpClient {

    private static final String USER_AGENT = "asher-java/0.1.0";
    private static final double BACKOFF_BASE_SECONDS = 0.5;
    private static final double BACKOFF_CAP_SECONDS = 8.0;

    private final HttpClient httpClient;
    private final String apiKey;
    private final String baseUrl;
    private final int maxRetries;
    private final Duration timeout;

    AsherHttpClient(String apiKey, String baseUrl, int maxRetries, Duration timeout) {
        this.apiKey = apiKey;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.maxRetries = maxRetries;
        this.timeout = timeout;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(timeout)
                .build();
    }

    JsonNode get(String path, Map<String, String> query) {
        var request = newRequestBuilder(path, query).GET().build();
        return parseEnvelope(sendWithRetry(request));
    }

    JsonNode post(String path, Object body, String idempotencyKey) {
        String key = idempotencyKey != null ? idempotencyKey : UUID.randomUUID().toString();
        var request = newRequestBuilder(path, Map.of())
                .header("Idempotency-Key", key)
                .header("Content-Type", "application/json")
                .POST(bodyPublisher(body))
                .build();
        return parseEnvelope(sendWithRetry(request));
    }

    JsonNode put(String path, Object body) {
        var builder = newRequestBuilder(path, Map.of()).header("Content-Type", "application/json");
        var request = builder.PUT(bodyPublisher(body)).build();
        return parseEnvelope(sendWithRetry(request));
    }

    /** Executes a GET expected to return a raw (non-JSON-envelope) body, e.g. CSV export. */
    byte[] getRaw(String path, Map<String, String> query) {
        var request = newRequestBuilder(path, query).GET().build();
        HttpResponse<String> response = sendWithRetry(request);
        return response.body().getBytes(StandardCharsets.UTF_8);
    }

    <T> List<T> parseList(JsonNode envelope, String field, Class<T> type) {
        JsonNode array = envelope.get(field);
        var result = new ArrayList<T>();
        if (array != null && array.isArray()) {
            for (JsonNode node : array) {
                result.add(AsherJson.MAPPER.convertValue(node, type));
            }
        }
        return result;
    }

    <T> T parseObject(JsonNode envelope, String field, Class<T> type) {
        JsonNode node = envelope.get(field);
        return node == null || node.isNull() ? null : AsherJson.MAPPER.convertValue(node, type);
    }

    private HttpRequest.Builder newRequestBuilder(String path, Map<String, String> query) {
        return HttpRequest.newBuilder(URI.create(buildUrl(path, query)))
                .timeout(timeout)
                .header("Authorization", "Bearer " + apiKey)
                .header("Accept", "application/json")
                .header("User-Agent", USER_AGENT);
    }

    private HttpRequest.BodyPublisher bodyPublisher(Object body) {
        if (body == null) {
            return HttpRequest.BodyPublishers.noBody();
        }
        try {
            String json = AsherJson.MAPPER.writeValueAsString(body);
            return HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalArgumentException("Unable to serialize request body: " + e.getMessage(), e);
        }
    }

    private String buildUrl(String path, Map<String, String> query) {
        var sb = new StringBuilder(baseUrl).append(path);
        if (query != null && !query.isEmpty()) {
            sb.append('?');
            boolean first = true;
            for (var entry : query.entrySet()) {
                if (entry.getValue() == null) {
                    continue;
                }
                if (!first) {
                    sb.append('&');
                }
                sb.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                        .append('=')
                        .append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
                first = false;
            }
        }
        return sb.toString();
    }

    private HttpResponse<String> sendWithRetry(HttpRequest request) {
        int attempt = 0;
        while (true) {
            try {
                HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                int status = response.statusCode();
                if (status >= 200 && status < 300) {
                    return response;
                }
                if (!isRetryable(status) || attempt >= maxRetries) {
                    throw mapError(status, response.body(), retryAfterHeader(response));
                }
                sleep(delayForResponse(attempt, response));
                attempt++;
            } catch (IOException e) {
                if (attempt >= maxRetries) {
                    throw new ConnectionException(
                            "Connection to the Asher API failed after " + (attempt + 1)
                                    + " attempt(s): " + e.getMessage(), e);
                }
                try {
                    sleep(exponentialBackoffSeconds(attempt));
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new ConnectionException("Interrupted while waiting to retry an Asher API request", interrupted);
                }
                attempt++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new ConnectionException("Interrupted while waiting to retry an Asher API request", e);
            }
        }
    }

    private static boolean isRetryable(int status) {
        return status == 429 || status == 500 || status == 502 || status == 503 || status == 504;
    }

    private double delayForResponse(int attempt, HttpResponse<String> response) {
        if (response.statusCode() == 429) {
            Double retryAfter = retryAfterFromBody(response.body());
            if (retryAfter == null) {
                retryAfter = retryAfterHeader(response);
            }
            if (retryAfter != null) {
                return retryAfter;
            }
        }
        return exponentialBackoffSeconds(attempt);
    }

    private static double exponentialBackoffSeconds(int attempt) {
        double base = Math.min(BACKOFF_BASE_SECONDS * Math.pow(2, attempt), BACKOFF_CAP_SECONDS);
        double jitter = base * ThreadLocalRandom.current().nextDouble(0.0, 0.5);
        return base + jitter;
    }

    private static void sleep(double seconds) throws InterruptedException {
        Thread.sleep(Math.max(0L, (long) (seconds * 1000)));
    }

    private static Double retryAfterHeader(HttpResponse<String> response) {
        return response.headers().firstValue("Retry-After")
                .map(AsherHttpClient::parseDoubleOrNull)
                .orElse(null);
    }

    private static Double retryAfterFromBody(String body) {
        JsonNode json = tryParseJson(body);
        if (json != null && json.hasNonNull("retry_after")) {
            return json.get("retry_after").asDouble();
        }
        return null;
    }

    private static Double parseDoubleOrNull(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static JsonNode tryParseJson(String body) {
        if (body == null || body.isBlank()) {
            return null;
        }
        try {
            return AsherJson.MAPPER.readTree(body);
        } catch (IOException e) {
            return null;
        }
    }

    private static AsherException mapError(int status, String body, Double retryAfterHeader) {
        JsonNode json = tryParseJson(body);
        String message = extractMessage(json, body);
        Double retryAfter = retryAfterHeader;
        if (json != null && json.hasNonNull("retry_after")) {
            retryAfter = json.get("retry_after").asDouble();
        }
        return switch (status) {
            case 401 -> new AuthenticationException(message, status, body);
            case 403 -> new PermissionException(message, status, body);
            case 404 -> new NotFoundException(message, status, body);
            case 400, 422 -> new InvalidRequestException(message, status, body);
            case 429 -> new RateLimitException(message, status, body, retryAfter);
            default -> new ApiException(message, status, body);
        };
    }

    private static String extractMessage(JsonNode json, String rawBody) {
        if (json != null) {
            if (json.hasNonNull("message")) {
                return json.get("message").asText();
            }
            if (json.hasNonNull("error")) {
                return json.get("error").asText();
            }
        }
        return rawBody == null || rawBody.isBlank() ? "Asher API request failed" : rawBody;
    }

    private JsonNode parseEnvelope(HttpResponse<String> response) {
        JsonNode json = tryParseJson(response.body());
        if (json == null) {
            throw new ApiException(
                    "Asher API returned a non-JSON response body", response.statusCode(), response.body());
        }
        return json;
    }
}
