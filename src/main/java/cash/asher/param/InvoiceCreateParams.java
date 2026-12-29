package cash.asher.param;

import java.time.Instant;
import java.util.Objects;

/**
 * Request body for {@code Invoices.create}.
 *
 * @param notes         nullable
 * @param amount        required
 * @param dueDate       nullable
 * @param assetId       nullable
 * @param customerName  required
 * @param customerEmail nullable
 * @param currency      optional; amounts are always in your account's currency (e.g. NGN), and
 *                       if sent, this must match it
 * @param productId     which of your products to show at checkout; omit to use your default
 *                       product
 */
public record InvoiceCreateParams(
        String notes,
        Double amount,
        Instant dueDate,
        String assetId,
        String customerName,
        String customerEmail,
        String currency,
        Long productId
) {
    public InvoiceCreateParams {
        Objects.requireNonNull(amount, "amount is required");
        Objects.requireNonNull(customerName, "customerName is required");
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String notes;
        private Double amount;
        private Instant dueDate;
        private String assetId;
        private String customerName;
        private String customerEmail;
        private String currency;
        private Long productId;

        public Builder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public Builder amount(Double amount) {
            this.amount = amount;
            return this;
        }

        public Builder dueDate(Instant dueDate) {
            this.dueDate = dueDate;
            return this;
        }

        public Builder assetId(String assetId) {
            this.assetId = assetId;
            return this;
        }

        public Builder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }

        public Builder customerEmail(String customerEmail) {
            this.customerEmail = customerEmail;
            return this;
        }

        public Builder currency(String currency) {
            this.currency = currency;
            return this;
        }

        public Builder productId(Long productId) {
            this.productId = productId;
            return this;
        }

        public InvoiceCreateParams build() {
            return new InvoiceCreateParams(notes, amount, dueDate, assetId, customerName,
                    customerEmail, currency, productId);
        }
    }
}
