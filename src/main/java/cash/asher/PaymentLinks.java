package cash.asher;

import cash.asher.model.ListResult;
import cash.asher.model.PaymentLink;
import cash.asher.param.PaymentLinkCreateParams;
import cash.asher.param.PaymentLinkListParams;
import cash.asher.param.PaymentLinkUpdateParams;

import java.util.stream.Stream;

/**
 * Operations on hosted payment links. Requires the {@code payment_links:read} scope for reads
 * and {@code payment_links:write} for mutations.
 */
public final class PaymentLinks {

    private static final String PATH = "/v1/payment-links";

    private final AsherHttpClient client;

    PaymentLinks(AsherHttpClient client) {
        this.client = client;
    }

    /** Lists payment links using default pagination ({@code page=1, limit=20}). */
    public ListResult<PaymentLink> list() {
        return list(PaymentLinkListParams.builder().build());
    }

    /** Lists one page of payment links. */
    public ListResult<PaymentLink> list(PaymentLinkListParams params) {
        var envelope = client.get(PATH, params.toQueryParams());
        return new ListResult<>(
                client.parseList(envelope, "payment_links", PaymentLink.class),
                envelope.path("total").asInt());
    }

    /**
     * Returns a lazily-evaluated stream that walks every page of payment links matching
     * {@code params}, fetching subsequent pages only as the stream is consumed.
     */
    public Stream<PaymentLink> listAutoPaging(PaymentLinkListParams params) {
        int startPage = params.page() != null ? params.page() : 1;
        return AutoPaging.stream(startPage,
                page -> list(params.toBuilder().page(page).build()).data());
    }

    /** Equivalent to {@code listAutoPaging(PaymentLinkListParams.builder().build())}. */
    public Stream<PaymentLink> listAutoPaging() {
        return listAutoPaging(PaymentLinkListParams.builder().build());
    }

    /**
     * Creates a payment link. Auto-generates a v4 UUID {@code Idempotency-Key} unless one is
     * supplied via {@link #create(PaymentLinkCreateParams, String)}.
     */
    public PaymentLink create(PaymentLinkCreateParams params) {
        return create(params, null);
    }

    /** Creates a payment link with an explicit idempotency key. */
    public PaymentLink create(PaymentLinkCreateParams params, String idempotencyKey) {
        var envelope = client.post(PATH, params, idempotencyKey);
        return client.parseObject(envelope, "payment_link", PaymentLink.class);
    }

    /**
     * Replaces a payment link's details. Any field left null is cleared (a null expiry removes it),
     * so set the current value of everything you want to keep. The one exception is the product:
     * left null, the link keeps it. The amount, asset and currency can't be changed.
     */
    public PaymentLink update(long id, PaymentLinkUpdateParams params) {
        var envelope = client.put(PATH + "/" + id, params);
        return client.parseObject(envelope, "payment_link", PaymentLink.class);
    }

    /** Deactivates a payment link so it no longer accepts payments. */
    public void deactivate(long id) {
        client.put(PATH + "/" + id + "/deactivate", null);
    }
}
