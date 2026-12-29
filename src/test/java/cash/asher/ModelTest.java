package cash.asher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cash.asher.model.PaymentEventData;
import cash.asher.model.PaymentLink;
import cash.asher.model.Transaction;
import cash.asher.param.InvoiceCreateParams;
import org.junit.jupiter.api.Test;

class ModelTest {
    private static final String FEES = """
            {"fee_bearer":"merchant","base_amount":2000,"platform_fee":30,"vat_amount":2.25,
             "vat_percent":7.5,"processing_fee":0,"total_charged":2000,
             "merchant_settlement":1967.75}""";

    @Test
    void transaction_readsFeesAndConversion() throws Exception {
        var tx = AsherJson.MAPPER.readValue("""
                {"id":1,"status":"COMPLETED","amount":1.5,"received_amount":1.6,"fee_amount":0.02,
                 "local_amount":2000,"conversion_rate":1460,"conversion_ngn":2190,
                 "created_at":"2026-12-29T10:00:00Z","fees":%s}""".formatted(FEES), Transaction.class);

        assertEquals(1.6, tx.receivedAmount());
        assertEquals(2000.0, tx.localAmount());
        assertEquals(1460.0, tx.conversionRate());
        assertEquals(2190.0, tx.conversionNgn());
        assertEquals("merchant", tx.fees().feeBearer());
        assertEquals(1967.75, tx.fees().merchantSettlement());
    }

    @Test
    void transaction_olderPaymentHasNoFees() throws Exception {
        var tx = AsherJson.MAPPER.readValue(
                "{\"id\":1,\"amount\":1.5,\"fee_amount\":0,\"fees\":null}", Transaction.class);

        assertNull(tx.fees());
        assertNull(tx.receivedAmount());
    }

    @Test
    void paymentEventData_readsSurplusAndFees() throws Exception {
        var data = AsherJson.MAPPER.readValue(
                "{\"amount\":1.5,\"received_amount\":1.6,\"surplus_amount\":0.1,\"fees\":" + FEES + "}",
                PaymentEventData.class);

        assertEquals(0.1, data.surplusAmount());
        assertEquals(2.25, data.fees().vatAmount());
    }

    @Test
    void paymentLink_readsProductAndFlags() throws Exception {
        var link = AsherJson.MAPPER.readValue(
                "{\"id\":1,\"is_active\":true,\"product_id\":7,\"product_name\":\"Shoes\"}", PaymentLink.class);

        assertTrue(link.isActive());
        assertEquals(7L, link.productId());
        assertEquals("Shoes", link.productName());
    }

    @Test
    void invoiceCreateParams_sendsProductAndCurrency() {
        var body = AsherJson.MAPPER.valueToTree(InvoiceCreateParams.builder()
                .amount(2000.0).customerName("Ada").currency("NGN").productId(7L).build());

        assertEquals("NGN", body.get("currency").asText());
        assertEquals(7L, body.get("product_id").asLong());
        assertFalse(body.has("productId"));
    }
}
