package cash.asher.model;

import java.time.Instant;

/**
 * A customer record, aggregated automatically from payments made against the merchant's
 * payment links and invoices (or created directly via {@code Customers.create}).
 *
 * @param id                 unique identifier
 * @param email              customer's email
 * @param name               customer's name, nullable
 * @param phone              customer's phone number, nullable
 * @param notes              merchant-facing notes, nullable
 * @param totalSpent         lifetime total spent
 * @param totalSpentLocal    lifetime total in your account's currency; {@code null} when no
 *                            payment has a local value
 * @param transactionCount   number of completed transactions
 * @param lastTransactionAt  timestamp of the most recent transaction, nullable if none yet
 * @param createdAt          creation timestamp
 */
public record Customer(
        long id,
        String email,
        String name,
        String phone,
        String notes,
        double totalSpent,
        Double totalSpentLocal,
        int transactionCount,
        Instant lastTransactionAt,
        Instant createdAt
) {
}
