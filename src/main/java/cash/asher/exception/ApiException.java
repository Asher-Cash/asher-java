package cash.asher.exception;

/**
 * Thrown for any non-2xx response that doesn't map to a more specific exception type (e.g. an
 * unexpected 5xx after retries are exhausted, or a status code not otherwise enumerated).
 */
public final class ApiException extends AsherException {
    public ApiException(String message, int statusCode, String body) {
        super(message, statusCode, body);
    }
}
