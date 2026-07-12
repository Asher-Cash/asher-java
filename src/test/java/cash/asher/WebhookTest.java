package cash.asher;

import cash.asher.exception.SignatureVerificationException;
import org.junit.jupiter.api.Test;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebhookTest {

    private static final String SECRET = "whsec_test_secret";

    @Test
    void constructEvent_validSignature_returnsParsedEvent() {
        String payload = """
                {"id":"evt_123","type":"payment.succeeded","created":%d,\
                "data":{"transaction_id":123,"status":"COMPLETED","amount":25.0,\
                "amount_usd":25.0,"local_amount":null,"local_currency":"NGN",\
                "asset_symbol":"USDC","network":"SOL","tx_hash":"abc",\
                "customer_email":"buyer@example.com","payment_link_id":5,\
                "invoice_id":null,"invoice_number":null,\
                "created_at":"2026-07-12T10:00:00Z"}}\
                """.formatted(Instant.now().getEpochSecond());
        String sigHeader = sign(payload, Instant.now().getEpochSecond());

        Event event = Webhook.constructEvent(payload, sigHeader, SECRET);

        assertEquals("evt_123", event.id());
        assertEquals("payment.succeeded", event.type());
        assertEquals("COMPLETED", event.data().get("status").asText());

        var data = event.dataAs(cash.asher.model.PaymentEventData.class);
        assertEquals(123L, data.transactionId());
        assertEquals("USDC", data.assetSymbol());
        assertEquals(null, data.invoiceId());
    }

    @Test
    void constructEvent_pingEvent_parsesLooseDataShape() {
        long now = Instant.now().getEpochSecond();
        String payload = "{\"id\":\"evt_ping\",\"type\":\"ping\",\"created\":" + now
                + ",\"data\":{\"message\":\"This is a test event from Asher.\"}}";
        String sigHeader = sign(payload, now);

        Event event = Webhook.constructEvent(payload, sigHeader, SECRET);

        assertEquals("ping", event.type());
        assertEquals("This is a test event from Asher.", event.data().get("message").asText());
    }

    @Test
    void constructEvent_signatureMismatch_throws() {
        long now = Instant.now().getEpochSecond();
        String payload = "{\"id\":\"evt_1\",\"type\":\"ping\",\"created\":" + now + ",\"data\":{}}";
        String badHeader = "t=" + now + ",v1=" + "0".repeat(64);

        var thrown = assertThrows(SignatureVerificationException.class,
                () -> Webhook.constructEvent(payload, badHeader, SECRET));
        assertTrue(thrown.getMessage().toLowerCase().contains("mismatch"));
    }

    @Test
    void constructEvent_expiredTimestamp_throws() {
        long old = Instant.now().getEpochSecond() - 3600;
        String payload = "{\"id\":\"evt_1\",\"type\":\"ping\",\"created\":" + old + ",\"data\":{}}";
        String header = sign(payload, old);

        var thrown = assertThrows(SignatureVerificationException.class,
                () -> Webhook.constructEvent(payload, header, SECRET, 300));
        assertTrue(thrown.getMessage().toLowerCase().contains("tolerance"));
    }

    @Test
    void constructEvent_malformedHeader_throws() {
        String payload = "{\"id\":\"evt_1\",\"type\":\"ping\",\"created\":0,\"data\":{}}";

        assertThrows(SignatureVerificationException.class,
                () -> Webhook.constructEvent(payload, "not-a-valid-header", SECRET));
    }

    @Test
    void constructEvent_tamperedPayload_throws() {
        long now = Instant.now().getEpochSecond();
        String originalPayload = "{\"id\":\"evt_1\",\"type\":\"ping\",\"created\":" + now + ",\"data\":{}}";
        String header = sign(originalPayload, now);
        String tamperedPayload = "{\"id\":\"evt_1\",\"type\":\"ping\",\"created\":" + now + ",\"data\":{\"x\":1}}";

        assertThrows(SignatureVerificationException.class,
                () -> Webhook.constructEvent(tamperedPayload, header, SECRET));
    }

    private static String sign(String payload, long timestamp) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal((timestamp + "." + payload).getBytes(StandardCharsets.UTF_8));
            String hex = HexFormat.of().formatHex(hash);
            return "t=" + timestamp + ",v1=" + hex;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
