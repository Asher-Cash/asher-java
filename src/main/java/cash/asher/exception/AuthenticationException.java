package cash.asher.exception;

/**
 * Thrown when the API responds {@code 401 Unauthorized} — the secret key is missing, malformed,
 * or invalid/inactive.
 */
public final class AuthenticationException extends AsherException {
    public AuthenticationException(String message, int statusCode, String body) {
        super(message, statusCode, body);
    }
}
