package cash.asher;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * A verified webhook event, as returned by {@code Webhook.constructEvent}.
 *
 * <p>{@link #data()} is intentionally loosely typed (a raw {@link JsonNode}) since its shape
 * varies by {@link #type()}. Use {@link #dataAs(Class)} to convert it to a typed record — for
 * example {@code cash.asher.model.PaymentEventData} for {@code payment.succeeded},
 * {@code payment.failed}, and {@code invoice.paid} events. For {@code ping} events, {@code data}
 * is just {@code {"message": "..."}}; read it directly off {@link #data()}.
 *
 * @param id      event id, e.g. {@code "evt_..."}
 * @param type    event type, e.g. {@code "payment.succeeded"}, {@code "payment.failed"},
 *                {@code "invoice.paid"}, or {@code "ping"}
 * @param created unix timestamp (seconds) the event was created
 * @param livemode {@code true} for real payments, {@code false} for test mode
 * @param data    event payload, shape depends on {@link #type()}
 */
public record Event(String id, String type, long created, boolean livemode, JsonNode data) {

    /** Converts {@link #data()} into the given type, e.g. {@code cash.asher.model.PaymentEventData}. */
    public <T> T dataAs(Class<T> type) {
        if (data == null || data.isNull()) {
            return null;
        }
        return AsherJson.MAPPER.convertValue(data, type);
    }
}
