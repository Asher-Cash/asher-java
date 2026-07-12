package cash.asher.exception;

/**
 * Thrown when the API responds {@code 403 Forbidden} — the API key is valid but lacks the scope
 * required for the requested operation.
 */
public final class PermissionException extends AsherException {
    public PermissionException(String message, int statusCode, String body) {
        super(message, statusCode, body);
    }
}
