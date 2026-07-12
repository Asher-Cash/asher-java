package cash.asher;

import java.time.Duration;
import java.util.Objects;

/**
 * Entry point for the Asher Java SDK. Construct one client per API key and reuse it — it's
 * thread-safe and holds a single underlying {@link java.net.http.HttpClient}.
 *
 * <pre>{@code
 * Asher client = new Asher("sk_test_...");
 *
 * // or, to customize timeouts/retries/base URL:
 * Asher client = Asher.builder()
 *         .apiKey("sk_test_...")
 *         .maxRetries(3)
 *         .timeout(Duration.ofSeconds(20))
 *         .build();
 *
 * PaymentLink link = client.paymentLinks().create(
 *         PaymentLinkCreateParams.builder().title("Invoice #1").amount(25.0).build());
 * }</pre>
 */
public final class Asher {

    /** Default base URL for the Asher public API. */
    public static final String DEFAULT_BASE_URL = "https://api.asher.cash";

    /** Default number of retries for retryable failures (3 attempts total). */
    public static final int DEFAULT_MAX_RETRIES = 2;

    /** Default per-request timeout. */
    public static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(30);

    private final String apiKey;
    private final String baseUrl;
    private final int maxRetries;
    private final Duration timeout;

    private final PaymentLinks paymentLinks;
    private final Invoices invoices;
    private final Transactions transactions;
    private final Customers customers;

    /** Constructs a client with default base URL, retry, and timeout settings. */
    public Asher(String apiKey) {
        this(builder().apiKey(apiKey));
    }

    private Asher(Builder builder) {
        this.apiKey = Objects.requireNonNull(builder.apiKey, "apiKey must not be null");
        if (apiKey.isBlank()) {
            throw new IllegalArgumentException("apiKey must not be blank");
        }
        this.baseUrl = builder.baseUrl;
        this.maxRetries = builder.maxRetries;
        this.timeout = builder.timeout;

        var httpClient = new AsherHttpClient(apiKey, baseUrl, maxRetries, timeout);
        this.paymentLinks = new PaymentLinks(httpClient);
        this.invoices = new Invoices(httpClient);
        this.transactions = new Transactions(httpClient);
        this.customers = new Customers(httpClient);
    }

    public static Builder builder() {
        return new Builder();
    }

    public PaymentLinks paymentLinks() {
        return paymentLinks;
    }

    public Invoices invoices() {
        return invoices;
    }

    public Transactions transactions() {
        return transactions;
    }

    public Customers customers() {
        return customers;
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public int getMaxRetries() {
        return maxRetries;
    }

    public Duration getTimeout() {
        return timeout;
    }

    /** Builder for {@link Asher}. */
    public static final class Builder {
        private String apiKey;
        private String baseUrl = DEFAULT_BASE_URL;
        private int maxRetries = DEFAULT_MAX_RETRIES;
        private Duration timeout = DEFAULT_TIMEOUT;

        private Builder() {
        }

        /** The secret key ({@code sk_test_...} or {@code sk_live_...}). Required. */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /** Overrides the API base URL. Defaults to {@link #DEFAULT_BASE_URL}. */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = Objects.requireNonNull(baseUrl, "baseUrl must not be null");
            return this;
        }

        /**
         * Maximum number of retries for retryable failures (network errors, 429, and 500/502/
         * 503/504). Defaults to {@link #DEFAULT_MAX_RETRIES} (3 attempts total). Set to 0 to
         * disable retries.
         */
        public Builder maxRetries(int maxRetries) {
            if (maxRetries < 0) {
                throw new IllegalArgumentException("maxRetries must not be negative");
            }
            this.maxRetries = maxRetries;
            return this;
        }

        /** Per-request connect + response timeout. Defaults to {@link #DEFAULT_TIMEOUT}. */
        public Builder timeout(Duration timeout) {
            this.timeout = Objects.requireNonNull(timeout, "timeout must not be null");
            return this;
        }

        public Asher build() {
            return new Asher(this);
        }
    }
}
