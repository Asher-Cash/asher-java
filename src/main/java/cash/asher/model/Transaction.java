package cash.asher.model;

import java.time.Instant;

/**
 * A completed (or in-flight) payment. Transactions are produced by the system when a payment
 * link or invoice is paid — there is no create endpoint.
 *
 * @param id              unique identifier
 * @param status          transaction status (e.g. {@code "COMPLETED"})
 * @param txHash          on-chain transaction hash, nullable until confirmed
 * @param amount          gross amount received
 * @param assetId         settlement asset id, nullable
 * @param network         blockchain network, nullable
 * @param invoiceId       associated invoice id, nullable (only set for invoice payments)
 * @param amountUsd       USD-equivalent amount, nullable
 * @param feeAmount       Asher's fee amount
 * @param customerId      associated customer id, nullable
 * @param localAmount     local-currency amount; currently always {@code null} (a known
 *                         server-side gap) — don't rely on this field being populated
 * @param feeCurrency     currency the fee was charged in
 * @param assetSymbol     asset symbol (e.g. {@code "USDC"}), nullable
 * @param assetNetwork    network the asset was received on, nullable
 * @param customerEmail   payer's email, nullable
 * @param paymentLinkId   associated payment link id, nullable (only set for payment-link payments)
 * @param localCurrency   merchant's local settlement currency
 * @param senderAddress   payer's on-chain address, nullable
 * @param receiverAddress deposit address funds were received at, nullable
 * @param createdAt       creation timestamp
 */
public record Transaction(
        long id,
        String status,
        String txHash,
        double amount,
        String assetId,
        String network,
        Long invoiceId,
        Double amountUsd,
        double feeAmount,
        Long customerId,
        Double localAmount,
        String feeCurrency,
        String assetSymbol,
        String assetNetwork,
        String customerEmail,
        Long paymentLinkId,
        String localCurrency,
        String senderAddress,
        String receiverAddress,
        Instant createdAt
) {
}
