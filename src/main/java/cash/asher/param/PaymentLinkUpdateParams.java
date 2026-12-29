package cash.asher.param;

import java.time.Instant;
import java.util.Objects;

/**
 * Body for {@code PUT} updates made with {@link cash.asher.PaymentLinks#update}.
 *
 * <p>The update replaces the link: any field left null is cleared, except {@code productId},
 * which keeps its value.
 *
 * @param title required
 * @param expiresAt null removes the expiry
 * @param minAmount lowest amount a customer may pay
 * @param maxAmount highest amount a customer may pay
 * @param description shown to the customer
 * @param redirectUrl full http(s) address
 * @param productId null keeps the current product; 0 goes back to your default product
 */
public record PaymentLinkUpdateParams(
        String title,
        Instant expiresAt,
        Double minAmount,
        Double maxAmount,
        String description,
        String redirectUrl,
        Long productId) {

    public PaymentLinkUpdateParams {
        Objects.requireNonNull(title, "title is required");
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String title;
        private Instant expiresAt;
        private Double minAmount;
        private Double maxAmount;
        private String description;
        private String redirectUrl;
        private Long productId;

        public Builder title(String title) {
            this.title = title;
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

        public Builder productId(Long productId) {
            this.productId = productId;
            return this;
        }

        public PaymentLinkUpdateParams build() {
            return new PaymentLinkUpdateParams(title, expiresAt, minAmount, maxAmount, description, redirectUrl, productId);
        }
    }
}
