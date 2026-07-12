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
 */
public record InvoiceCreateParams(
        String notes,
        Double amount,
        Instant dueDate,
        String assetId,
        String customerName,
        String customerEmail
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

        public InvoiceCreateParams build() {
            return new InvoiceCreateParams(notes, amount, dueDate, assetId, customerName,
                    customerEmail);
        }
    }
}
