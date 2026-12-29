package cash.asher.model;

import java.time.Instant;

/**
 * A hosted payment page merchants can share with customers to collect a one-off or repeat
 * crypto payment.
 *
 * @param id              unique identifier
 * @param slug            URL slug identifying the hosted checkout page
 * @param title           merchant-facing title
 * @param amount          fixed amount, or {@code null} if the customer sets the amount at checkout
 * @param assetId         requested settlement asset id, nullable
 * @param currency        display/settlement currency
 * @param isActive        whether the link currently accepts payments
 * @param expiresAt       expiration timestamp, nullable if the link never expires
 * @param minAmount       minimum payable amount, nullable
 * @param maxAmount       maximum payable amount, nullable
 * @param description     merchant-facing description, nullable
 * @param assetSymbol     asset symbol (e.g. {@code "USDC"}), nullable
 * @param redirectUrl     URL to redirect to after a successful payment, nullable
 * @param paymentCount    number of payments made against this link
 * @param isFixedAmount   whether {@link #amount()} is fixed vs. customer-specified
 * @param isSingleUse     whether the link deactivates itself after one successful payment
 * @param isRecurring     whether the link supports recurring/subscription-style payments
 * @param source          {@code "dashboard"} or {@code "api"} depending on how the link was created
 * @param totalCollected  running total collected through this link
 * @param createdAt       creation timestamp
 * @param productId       the product shown at checkout; {@code null} means your account's
 *                         default product
 * @param productName     name of that product, nullable
 */
public record PaymentLink(
        long id,
        String slug,
        String title,
        Double amount,
        String assetId,
        String currency,
        boolean isActive,
        Instant expiresAt,
        Double minAmount,
        Double maxAmount,
        String description,
        String assetSymbol,
        String redirectUrl,
        int paymentCount,
        boolean isFixedAmount,
        boolean isSingleUse,
        boolean isRecurring,
        String source,
        double totalCollected,
        Instant createdAt,
        Long productId,
        String productName
) {
}
