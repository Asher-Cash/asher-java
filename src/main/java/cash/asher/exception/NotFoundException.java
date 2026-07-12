package cash.asher.exception;

/** Thrown when the API responds {@code 404 Not Found} — the requested resource doesn't exist. */
public final class NotFoundException extends AsherException {
    public NotFoundException(String message, int statusCode, String body) {
        super(message, statusCode, body);
    }
}
