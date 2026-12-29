package cash.asher;

import cash.asher.exception.SignatureVerificationException;
import com.fasterxml.jackson.databind.JsonNode;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;

/**
 * Local helper for verifying inbound webhook deliveries from Asher. Not an HTTP client — this
 * only validates a payload/signature pair you've already received.
 *
 * <p>Asher signs webhook bodies with an {@code Asher-Signature} header shaped like
 * {@code t=1699999999,v1=<hex-hmac-sha256>}. {@link #constructEvent(String, String, String)}
 * recomputes the HMAC over {@code "{t}.{raw_body}"} using your webhook signing secret, compares
 * it to {@code v1} in constant time, checks the timestamp is within tolerance, and — only if all
 * of that succeeds — parses and returns the body as an {@link Event}.
 *
 * <p><b>Important:</b> {@code payload} must be the exact raw request body bytes (as a String),
 * not a re-serialized/re-parsed version of it — re-serializing JSON can reorder keys or change
 * whitespace and will break the signature. See the README for framework-specific examples of
 * capturing the raw body (e.g. bypassing Spring's automatic {@code @RequestBody} deserialization).
 */
public final class Webhook {

    /** Default replay-protection tolerance, in seconds, if the caller doesn't specify one. */
    public static final long DEFAULT_TOLERANCE_SECONDS = 300;

    private Webhook() {
    }

    /** Equivalent to {@code constructEvent(payload, sigHeader, secret, 300)}. */
    public static Event constructEvent(String payload, String sigHeader, String secret) {
        return constructEvent(payload, sigHeader, secret, DEFAULT_TOLERANCE_SECONDS);
    }

    /**
     * Verifies {@code sigHeader} against {@code payload} using {@code secret}, then parses and
     * returns {@code payload} as an {@link Event}.
     *
     * @param payload         the exact raw request body
     * @param sigHeader       the value of the {@code Asher-Signature} request header
     * @param secret          the webhook signing secret
     * @param toleranceSeconds maximum allowed difference between the header's timestamp and now
     * @throws SignatureVerificationException if the header is malformed, the signature doesn't
     *                                         match, the timestamp is outside tolerance, or the
     *                                         payload isn't valid JSON
     */
    public static Event constructEvent(String payload, String sigHeader, String secret, long toleranceSeconds) {
        if (payload == null) {
            throw new SignatureVerificationException("payload must not be null", null);
        }
        if (sigHeader == null || sigHeader.isBlank()) {
            throw new SignatureVerificationException("Missing Asher-Signature header", payload);
        }
        if (secret == null || secret.isBlank()) {
            throw new SignatureVerificationException("Webhook signing secret must not be null/blank", payload);
        }

        Map<String, String> parts = parseSignatureHeader(sigHeader, payload);
        String timestampPart = parts.get("t");
        String signaturePart = parts.get("v1");
        if (timestampPart == null || signaturePart == null) {
            throw new SignatureVerificationException(
                    "Unable to extract a 't' and 'v1' pair from the Asher-Signature header", payload);
        }

        long timestamp;
        try {
            timestamp = Long.parseLong(timestampPart);
        } catch (NumberFormatException e) {
            throw new SignatureVerificationException(
                    "Asher-Signature header's 't' value is not a valid unix timestamp: " + timestampPart, payload);
        }

        String expectedSignature = hmacSha256Hex(secret, timestampPart + "." + payload);
        boolean matches = MessageDigest.isEqual(
                expectedSignature.getBytes(StandardCharsets.UTF_8),
                signaturePart.getBytes(StandardCharsets.UTF_8));
        if (!matches) {
            throw new SignatureVerificationException(
                    "Signature mismatch: no v1 signature in the Asher-Signature header matched the "
                            + "expected signature computed from the payload and secret", payload);
        }

        long now = Instant.now().getEpochSecond();
        if (Math.abs(now - timestamp) > toleranceSeconds) {
            throw new SignatureVerificationException(
                    "Timestamp outside the tolerance zone: event timestamp " + timestamp
                            + " differs from current time " + now + " by more than " + toleranceSeconds
                            + " second(s)", payload);
        }

        JsonNode root;
        try {
            root = AsherJson.MAPPER.readTree(payload);
        } catch (IOException e) {
            throw new SignatureVerificationException(
                    "Signature verified, but the payload is not valid JSON: " + e.getMessage(), payload);
        }

        String id = root.path("id").asText(null);
        String type = root.path("type").asText(null);
        long created = root.path("created").asLong();
        boolean livemode = root.path("livemode").asBoolean();
        JsonNode data = root.get("data");
        return new Event(id, type, created, livemode, data);
    }

    private static Map<String, String> parseSignatureHeader(String header, String payload) {
        var map = new HashMap<String, String>();
        for (String segment : header.split(",")) {
            String[] kv = segment.split("=", 2);
            if (kv.length == 2) {
                map.put(kv[0].trim(), kv[1].trim());
            }
        }
        if (map.isEmpty()) {
            throw new SignatureVerificationException(
                    "Unable to parse Asher-Signature header: expected a comma-separated list of "
                            + "key=value pairs (e.g. 't=...,v1=...'), got: " + header, payload);
        }
        return map;
    }

    private static String hmacSha256Hex(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("HmacSHA256 is not available in this JVM", e);
        }
    }
}
