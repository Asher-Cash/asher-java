package cash.asher.exception;

/**
 * Thrown when a request fails at the network level (no HTTP response was ever received), after
 * the SDK's automatic retries (if any) have been exhausted.
 */
public final class ConnectionException extends AsherException {
    public ConnectionException(String message, Throwable cause) {
        super(message, cause);
    }
}
