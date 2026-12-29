package cash.asher.model;

import java.time.Instant;

/**
 * The typed shape of {@code Event.data()} for {@code payment.succeeded}, {@code payment.failed},
 * and {@code invoice.paid} webhook events. Use {@code event.dataAs(PaymentEventData.class)} to
 * convert. Not applicable to {@code ping} events, whose data is just {@code {"message": "..."}}.
 *
 * @param transactionId   the transaction id
 * @param status          transaction status (e.g. {@code "COMPLETED"})
 * @param amount          gross amount
 * @param amountUsd       USD-equivalent amount, nullable
 * @param localAmount     amount in {@link #localCurrency()}; {@code null} when no local value was
 *                         recorded
 * @param localCurrency   merchant's local settlement currency, nullable
 * @param assetSymbol     asset symbol (e.g. {@code "USDC"}), nullable
 * @param network         blockchain network, nullable
 * @param txHash          on-chain transaction hash, nullable
 * @param customerEmail   payer's email, nullable
 * @param paymentLinkId   associated payment link id, nullable
 * @param invoiceId       associated invoice id, nullable
 * @param invoiceNumber   associated invoice number, nullable
 * @param createdAt       transaction creation timestamp
 * @param receivedAmount  what actually arrived, in the crypto asset; can differ from
 *                         {@link #amount()}
 * @param surplusAmount   how much more than {@link #amount()} arrived; 0 if none
 * @param fees            fee and VAT breakdown; {@code null} on older payments
 */
public record PaymentEventData(
        Long transactionId,
        String status,
        Double amount,
        Double amountUsd,
        Double localAmount,
        String localCurrency,
        String assetSymbol,
        String network,
        String txHash,
        String customerEmail,
        Long paymentLinkId,
        Long invoiceId,
        String invoiceNumber,
        Instant createdAt,
        Double receivedAmount,
        Double surplusAmount,
        FeeBreakdown fees
) {
}
