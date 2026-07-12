package cash.asher.param;

import java.util.Objects;

/**
 * Request body for {@code Customers.create}.
 *
 * @param name   nullable
 * @param email  required
 * @param phone  nullable
 * @param notes  nullable
 */
public record CustomerCreateParams(String name, String email, String phone, String notes) {

    public CustomerCreateParams {
        Objects.requireNonNull(email, "email is required");
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private String name;
        private String email;
        private String phone;
        private String notes;

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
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

        public CustomerCreateParams build() {
            return new CustomerCreateParams(name, email, phone, notes);
        }
    }
}
