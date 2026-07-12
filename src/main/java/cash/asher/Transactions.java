package cash.asher;

import cash.asher.model.ListResult;
import cash.asher.model.Transaction;
import cash.asher.param.TransactionExportParams;
import cash.asher.param.TransactionListParams;

import java.util.stream.Stream;

/**
 * Read-only operations on transactions (produced by completed payments — there is no create
 * endpoint). Requires the {@code transactions:read} scope.
 */
public final class Transactions {

    private static final String PATH = "/v1/transactions";

    private final AsherHttpClient client;

    Transactions(AsherHttpClient client) {
        this.client = client;
    }

    /** Lists transactions using default pagination ({@code page=1, limit=20}), no filters. */
    public ListResult<Transaction> list() {
        return list(TransactionListParams.builder().build());
    }

    /** Lists one page of transactions. */
    public ListResult<Transaction> list(TransactionListParams params) {
        var envelope = client.get(PATH, params.toQueryParams());
        return new ListResult<>(
                client.parseList(envelope, "transactions", Transaction.class),
                envelope.path("total").asInt());
    }

    /**
     * Returns a lazily-evaluated stream that walks every page of transactions matching
     * {@code params}, fetching subsequent pages only as the stream is consumed.
     */
    public Stream<Transaction> listAutoPaging(TransactionListParams params) {
        int startPage = params.page() != null ? params.page() : 1;
        return AutoPaging.stream(startPage,
                page -> list(params.toBuilder().page(page).build()).data());
    }

    /** Equivalent to {@code listAutoPaging(TransactionListParams.builder().build())}. */
    public Stream<Transaction> listAutoPaging() {
        return listAutoPaging(TransactionListParams.builder().build());
    }

    /**
     * Exports every transaction matching {@code params} (no pagination) as a raw CSV file. The
     * caller decides what to do with the bytes (write to disk, parse, stream to a client, etc).
     */
    public byte[] export(TransactionExportParams params) {
        return client.getRaw(PATH + "/export", params.toQueryParams());
    }

    /** Equivalent to {@code export(TransactionExportParams.builder().build())}. */
    public byte[] export() {
        return export(TransactionExportParams.builder().build());
    }
}
