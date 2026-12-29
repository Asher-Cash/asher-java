package cash.asher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import cash.asher.param.CustomerUpdateParams;
import cash.asher.param.PaymentLinkUpdateParams;
import com.sun.net.httpserver.HttpServer;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UpdateTest {
    private HttpServer server;
    private Asher client;
    private volatile String request;
    private volatile String idempotencyKey;
    private volatile String body;

    @BeforeEach
    void startServer() throws Exception {
        byte[] reply = """
                {"status":true,"customer":{"id":7,"email":"ada@example.com"},
                 "payment_link":{"id":9,"title":"Hoodie"}}""".getBytes();
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", exchange -> {
            request = exchange.getRequestMethod() + " " + exchange.getRequestURI();
            idempotencyKey = exchange.getRequestHeaders().getFirst("Idempotency-Key");
            body = new String(exchange.getRequestBody().readAllBytes());
            exchange.sendResponseHeaders(200, reply.length);
            exchange.getResponseBody().write(reply);
            exchange.close();
        });
        server.start();
        client = Asher.builder()
                .apiKey("sk_test_x")
                .baseUrl("http://127.0.0.1:" + server.getAddress().getPort())
                .maxRetries(0)
                .build();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void customerUpdate_sendsOmittedFieldsAsNull() throws Exception {
        var customer = client.customers().update(7,
                CustomerUpdateParams.builder().email("ada@example.com").phone("+2348012345678").build());

        assertEquals(7, customer.id());
        assertEquals("PUT /v1/customers/7", request);
        assertNull(idempotencyKey);
        assertEquals(AsherJson.MAPPER.readTree("""
                {"email":"ada@example.com","name":null,"phone":"+2348012345678","notes":null}"""), AsherJson.MAPPER.readTree(body));
    }

    @Test
    void paymentLinkUpdate_sendsOmittedFieldsAsNull() throws Exception {
        var link = client.paymentLinks().update(9,
                PaymentLinkUpdateParams.builder().title("Hoodie").productId(0L).build());

        assertEquals(9, link.id());
        assertEquals("PUT /v1/payment-links/9", request);
        assertNull(idempotencyKey);
        assertEquals(AsherJson.MAPPER.readTree("""
                {"title":"Hoodie","expires_at":null,"min_amount":null,"max_amount":null,
                 "description":null,"redirect_url":null,"product_id":0}"""), AsherJson.MAPPER.readTree(body));
    }
}
