package cash.asher.param;

import java.util.Objects;

/**
 * Body for {@code PUT} updates made with {@link cash.asher.Customers#update}.
 *
 * <p>The update replaces the customer: any field left null is cleared.
 *
 * @param email required
 * @param name the customer's name
 * @param phone the customer's phone number
 * @param notes your own notes
 */
public record CustomerUpdateParams(
        String email,
        String name,
        String phone,
        String notes) {

    public CustomerUpdateParams {
        Objects.requireNonNull(email, "email is required");
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String email;
        private String name;
        private String phone;
        private String notes;

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder phone(String phone) {
            this.phone = phone;
            return this;
        }

        public Builder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public CustomerUpdateParams build() {
            return new CustomerUpdateParams(email, name, phone, notes);
        }
    }
}
