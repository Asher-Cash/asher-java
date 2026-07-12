package cash.asher.exception;

/**
 * Thrown when the API responds {@code 429 Too Many Requests}, and only after the SDK's
 * automatic retries (if any) have been exhausted.
 */
public final class RateLimitException extends AsherException {

    private final Double retryAfter;

    public RateLimitException(String message, int statusCode, String body, Double retryAfter) {
        super(message, statusCode, body);
        this.retryAfter = retryAfter;
    }

    /**
     * The number of seconds the server asked the client to wait before retrying (the response
     * body's {@code retry_after} field), or {@code null} if the server didn't include one.
     */
    public Double getRetryAfter() {
        return retryAfter;
    }
}
