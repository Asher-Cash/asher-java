package cash.asher.exception;

/**
 * Base type for every exception the Asher SDK throws. Unchecked (extends
 * {@link RuntimeException}) so that call sites aren't forced to handle it on every API call —
 * callers opt in to catching the specific subtypes they care about.
 *
 * <p>Sealed to the fixed set of failure modes the SDK distinguishes: authentication/permission
 * failures, not-found, validation errors, rate limiting, generic API errors, connection
 * failures, and webhook signature verification failures.
 */
public sealed class AsherException extends RuntimeException permits
        AuthenticationException,
        PermissionException,
        NotFoundException,
        InvalidRequestException,
        RateLimitException,
        ApiException,
        ConnectionException,
        SignatureVerificationException {

    private final Integer statusCode;
    private final String body;

    /**
     * Constructs an exception representing a non-2xx HTTP response from the Asher API.
     *
     * @param message    human-readable message (usually the server's {@code message} field)
     * @param statusCode the HTTP status code
     * @param body       the raw response body, if any was available
     */
    protected AsherException(String message, Integer statusCode, String body) {
        super(message);
        this.statusCode = statusCode;
        this.body = body;
    }

    /**
     * Constructs an exception representing a failure with no HTTP response at all (a network
     * error, or a local failure such as webhook signature verification).
     */
    protected AsherException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = null;
        this.body = null;
    }

    /** The HTTP status code that caused this exception, or {@code null} if none was received. */
    public Integer getStatusCode() {
        return statusCode;
    }

    /** The raw response body that caused this exception, or {@code null} if none was received. */
    public String getBody() {
        return body;
    }
}
