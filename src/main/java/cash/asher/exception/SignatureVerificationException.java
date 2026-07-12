package cash.asher.exception;

/**
 * Thrown by {@code Webhook.constructEvent} when an inbound webhook payload fails signature
 * verification: a malformed {@code Asher-Signature} header, a signature mismatch, or a
 * timestamp outside the allowed tolerance. The exception message identifies which of those
 * failed.
 */
public final class SignatureVerificationException extends AsherException {

    /**
     * @param message human-readable description of which verification step failed
     * @param payload the raw payload that failed verification, made available via {@link #getBody()}
     */
    public SignatureVerificationException(String message, String payload) {
        super(message, null, payload);
    }
}
