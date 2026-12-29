package cash.asher.model;

/**
 * How the fee on a payment was worked out, in the payment's local currency.
 *
 * @param feeBearer           who paid the fee: {@code "merchant"} (you) or {@code "customer"}
 * @param baseAmount          the price before any fee was added
 * @param platformFee         Asher's fee, before VAT
 * @param vatAmount           VAT, charged on the platform fee only
 * @param vatPercent          VAT rate applied, e.g. {@code 7.5}
 * @param processingFee       what the customer paid on top of {@link #baseAmount()}, VAT
 *                             included, when they bore the fee
 * @param totalCharged        what the customer was charged in total
 * @param merchantSettlement  what you receive after fees
 */
public record FeeBreakdown(
        String feeBearer,
        double baseAmount,
        double platformFee,
        double vatAmount,
        double vatPercent,
        double processingFee,
        double totalCharged,
        double merchantSettlement
) {
}
