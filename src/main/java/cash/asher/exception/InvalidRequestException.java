package cash.asher.exception;

/**
 * Thrown when the API responds {@code 400 Bad Request} or {@code 422 Unprocessable Entity} —
 * request validation failed. Asher's validation messages are generic (e.g. {@code "Bad
 * request."}), not field-level, so this exception does not attempt to expose per-field errors.
 */
public final class InvalidRequestException extends AsherException {
    public InvalidRequestException(String message, int statusCode, String body) {
        super(message, statusCode, body);
    }
}
