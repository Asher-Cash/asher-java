package cash.asher;

import cash.asher.model.Customer;
import cash.asher.model.ListResult;
import cash.asher.param.CustomerCreateParams;
import cash.asher.param.CustomerListParams;
import cash.asher.param.CustomerUpdateParams;

import java.util.stream.Stream;

/**
 * Operations on customers. Requires the {@code customers:read} scope for reads and
 * {@code customers:write} for mutations.
 */
public final class Customers {

    private static final String PATH = "/v1/customers";

    private final AsherHttpClient client;

    Customers(AsherHttpClient client) {
        this.client = client;
    }

    /** Lists customers using default pagination ({@code page=1, limit=20}), no search filter. */
    public ListResult<Customer> list() {
        return list(CustomerListParams.builder().build());
    }

    /** Lists one page of customers. */
    public ListResult<Customer> list(CustomerListParams params) {
        var envelope = client.get(PATH, params.toQueryParams());
        return new ListResult<>(
                client.parseList(envelope, "customers", Customer.class),
                envelope.path("total").asInt());
    }

    /**
     * Returns a lazily-evaluated stream that walks every page of customers matching
     * {@code params}, fetching subsequent pages only as the stream is consumed.
     */
    public Stream<Customer> listAutoPaging(CustomerListParams params) {
        int startPage = params.page() != null ? params.page() : 1;
        return AutoPaging.stream(startPage,
                page -> list(params.toBuilder().page(page).build()).data());
    }

    /** Equivalent to {@code listAutoPaging(CustomerListParams.builder().build())}. */
    public Stream<Customer> listAutoPaging() {
        return listAutoPaging(CustomerListParams.builder().build());
    }

    /**
     * Creates a customer. Auto-generates a v4 UUID {@code Idempotency-Key} unless one is
     * supplied via {@link #create(CustomerCreateParams, String)}.
     */
    public Customer create(CustomerCreateParams params) {
        return create(params, null);
    }

    /** Creates a customer with an explicit idempotency key. */
    public Customer create(CustomerCreateParams params, String idempotencyKey) {
        var envelope = client.post(PATH, params, idempotencyKey);
        return client.parseObject(envelope, "customer", Customer.class);
    }

    /**
     * Replaces a customer's details. Any field left null is cleared, so set the current value of
     * everything you want to keep.
     */
    public Customer update(long id, CustomerUpdateParams params) {
        var envelope = client.put(PATH + "/" + id, params);
        return client.parseObject(envelope, "customer", Customer.class);
    }
}
