package cash.asher.model;

import java.time.Instant;

/**
 * An invoice billed to a named customer, payable via a generated crypto deposit address.
 *
 * @param id              unique identifier
 * @param notes           merchant-facing notes, nullable
 * @param amount          invoice amount
 * @param currency        display/settlement currency
 * @param status          open string enum: {@code DRAFT}, {@code SENT}, {@code PAID}, and
 *                         potentially other values the API may introduce later — don't switch
 *                         exhaustively on this
 * @param dueDate         due date, nullable
 * @param assetId         requested settlement asset id, nullable
 * @param assetSymbol     asset symbol (e.g. {@code "USDC"}), nullable
 * @param network         blockchain network (e.g. {@code "SOL"}), nullable
 * @param depositAddress  address the customer should pay to, nullable until assigned
 * @param customerName    billed customer's name
 * @param invoiceNumber   human-readable invoice number
 * @param customerEmail   billed customer's email, nullable
 * @param businessName    merchant's business name
 * @param createdAt       creation timestamp
 * @param productId       the product shown at checkout; {@code null} means your account's
 *                         default product
 * @param productName     name of that product, nullable
 */
public record Invoice(
        long id,
        String notes,
        double amount,
        String currency,
        String status,
        Instant dueDate,
        String assetId,
        String assetSymbol,
        String network,
        String depositAddress,
        String customerName,
        String invoiceNumber,
        String customerEmail,
        String businessName,
        Instant createdAt,
        Long productId,
        String productName
) {
}
