package cash.asher;

import cash.asher.model.Invoice;
import cash.asher.model.ListResult;
import cash.asher.param.InvoiceCreateParams;
import cash.asher.param.InvoiceListParams;
import cash.asher.param.InvoiceUpdateParams;

import java.util.stream.Stream;

/**
 * Operations on invoices. Requires the {@code invoices:read} scope for reads and
 * {@code invoices:write} for mutations.
 */
public final class Invoices {

    private static final String PATH = "/v1/invoices";

    private final AsherHttpClient client;

    Invoices(AsherHttpClient client) {
        this.client = client;
    }

    /** Lists invoices using default pagination ({@code page=1, limit=20}), no status filter. */
    public ListResult<Invoice> list() {
        return list(InvoiceListParams.builder().build());
    }

    /** Lists one page of invoices. */
    public ListResult<Invoice> list(InvoiceListParams params) {
        var envelope = client.get(PATH, params.toQueryParams());
        return new ListResult<>(
                client.parseList(envelope, "invoices", Invoice.class),
                envelope.path("total").asInt());
    }

    /**
     * Returns a lazily-evaluated stream that walks every page of invoices matching
     * {@code params}, fetching subsequent pages only as the stream is consumed.
     */
    public Stream<Invoice> listAutoPaging(InvoiceListParams params) {
        int startPage = params.page() != null ? params.page() : 1;
        return AutoPaging.stream(startPage,
                page -> list(params.toBuilder().page(page).build()).data());
    }

    /** Equivalent to {@code listAutoPaging(InvoiceListParams.builder().build())}. */
    public Stream<Invoice> listAutoPaging() {
        return listAutoPaging(InvoiceListParams.builder().build());
    }

    /**
     * Creates an invoice. Auto-generates a v4 UUID {@code Idempotency-Key} unless one is
     * supplied via {@link #create(InvoiceCreateParams, String)}.
     */
    public Invoice create(InvoiceCreateParams params) {
        return create(params, null);
    }

    /** Creates an invoice with an explicit idempotency key. */
    public Invoice create(InvoiceCreateParams params, String idempotencyKey) {
        var envelope = client.post(PATH, params, idempotencyKey);
        return client.parseObject(envelope, "invoice", Invoice.class);
    }

    /**
     * Updates an invoice. Only invoices in {@code DRAFT} status can be edited — the API returns
     * a 400 ({@code InvalidRequestException}) otherwise; this method does not pre-check status
     * client-side.
     */
    public Invoice update(long id, InvoiceUpdateParams params) {
        var envelope = client.put(PATH + "/" + id, params);
        return client.parseObject(envelope, "invoice", Invoice.class);
    }

    /**
     * Sends an invoice to its customer. Auto-generates a v4 UUID {@code Idempotency-Key} unless
     * one is supplied via {@link #send(long, String)}.
     */
    public void send(long id) {
        send(id, null);
    }

    /** Sends an invoice to its customer with an explicit idempotency key. */
    public void send(long id, String idempotencyKey) {
        client.post(PATH + "/" + id + "/send", null, idempotencyKey);
    }
}
