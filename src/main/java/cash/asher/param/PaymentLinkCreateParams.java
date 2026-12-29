package cash.asher.param;

import java.time.Instant;
import java.util.Objects;

/**
 * Request body for {@code PaymentLinks.create}.
 *
 * @param title         required
 * @param amount        nullable — omit for a merchant-sets-amount-at-checkout link
 * @param assetId       nullable
 * @param currency      nullable
 * @param expiresAt     nullable
 * @param minAmount     nullable
 * @param maxAmount     nullable
 * @param description   nullable
 * @param redirectUrl   nullable — overrides the account default if set
 * @param isFixedAmount nullable
 * @param isSingleUse   nullable
 * @param isRecurring   nullable
 * @param productId     which of your products to show at checkout; omit to use your default
 *                       product
 */
public record PaymentLinkCreateParams(
        String title,
        Double amount,
        String assetId,
        String currency,
        Instant expiresAt,
        Double minAmount,
        Double maxAmount,
        String description,
        String redirectUrl,
        Boolean isFixedAmount,
        Boolean isSingleUse,
        Boolean isRecurring,
        Long productId
) {
    public PaymentLinkCreateParams {
        Objects.requireNonNull(title, "title is required");
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String title;
        private Double amount;
        private String assetId;
        private String currency;
        private Instant expiresAt;
        private Double minAmount;
        private Double maxAmount;
        private String description;
        private String redirectUrl;
        private Boolean isFixedAmount;
        private Boolean isSingleUse;
        private Boolean isRecurring;
        private Long productId;

        public Builder title(String title) {
            this.title = title;
            return this;
        }

        public Builder amount(Double amount) {
            this.amount = amount;
            return this;
        }

        public Builder assetId(String assetId) {
            this.assetId = assetId;
            return this;
        }

        public Builder currency(String currency) {
            this.currency = currency;
            return this;
        }

        public Builder expiresAt(Instant expiresAt) {
            this.expiresAt = expiresAt;
            return this;
        }

        public Builder minAmount(Double minAmount) {
            this.minAmount = minAmount;
            return this;
        }

        public Builder maxAmount(Double maxAmount) {
            this.maxAmount = maxAmount;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder redirectUrl(String redirectUrl) {
            this.redirectUrl = redirectUrl;
            return this;
        }

        public Builder isFixedAmount(Boolean isFixedAmount) {
            this.isFixedAmount = isFixedAmount;
            return this;
        }

        public Builder isSingleUse(Boolean isSingleUse) {
            this.isSingleUse = isSingleUse;
            return this;
        }

        public Builder isRecurring(Boolean isRecurring) {
            this.isRecurring = isRecurring;
            return this;
        }

        public Builder productId(Long productId) {
            this.productId = productId;
            return this;
        }

        public PaymentLinkCreateParams build() {
            return new PaymentLinkCreateParams(title, amount, assetId, currency, expiresAt,
                    minAmount, maxAmount, description, redirectUrl, isFixedAmount, isSingleUse,
                    isRecurring, productId);
        }
    }
}
