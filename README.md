# asher-java

Official Java/Kotlin SDK for [Asher](https://asher.cash) — crypto-to-fiat payments for African
businesses. Merchants get paid in stablecoins; this SDK talks to Asher's public `/v1` REST API
from your JVM backend to create payment links and invoices, look up transactions, and manage
customers.

- Java 17+, zero reflection magic beyond Jackson databind
- Built on `java.net.http.HttpClient` — no OkHttp/Retrofit
- Single runtime dependency: `jackson-databind`
- Synchronous/blocking API (no reactive types)
- Automatic retries with backoff+jitter, automatic idempotency keys
- Typed exception hierarchy, typed webhook verification

## Install

The package is not on Maven Central yet. Until it is, install it from GitHub through
[JitPack](https://jitpack.io).

### Gradle (Kotlin DSL)

```kotlin
repositories {
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    implementation("com.github.Asher-Cash:asher-java:main-SNAPSHOT")
}
```

### Gradle (Groovy DSL)

```groovy
repositories {
    mavenCentral()
    maven { url 'https://jitpack.io' }
}

dependencies {
    implementation 'com.github.Asher-Cash:asher-java:main-SNAPSHOT'
}
```

### Maven

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.Asher-Cash</groupId>
    <artifactId>asher-java</artifactId>
    <version>main-SNAPSHOT</version>
</dependency>
```

## Quickstart

```java
import cash.asher.Asher;
import cash.asher.model.PaymentLink;
import cash.asher.param.PaymentLinkCreateParams;

Asher client = new Asher("sk_test_...");

PaymentLink link = client.paymentLinks().create(
        PaymentLinkCreateParams.builder()
                .title("Invoice #1042")
                .amount(25.00)
                .currency("USD")
                .build());

System.out.println(link.slug());
```

Customize retries, timeout, or the base URL with the builder:

```java
import java.time.Duration;

Asher client = Asher.builder()
        .apiKey("sk_test_...")
        .baseUrl("https://api.asher.cash") // default; override for a staging/mock server
        .maxRetries(3)                     // default is 2 (3 attempts total)
        .timeout(Duration.ofSeconds(20))   // default is 30s
        .build();
```

A single `Asher` instance is thread-safe and cheap to reuse — construct one per API key at
startup and share it across requests. It wraps a single `java.net.http.HttpClient`.

## Method reference

Every resource is reachable off the client: `client.paymentLinks()`, `client.invoices()`,
`client.transactions()`, `client.customers()`.

| Resource       | Method                                            | HTTP                                    | Scope                    |
|----------------|----------------------------------------------------|------------------------------------------|---------------------------|
| `paymentLinks` | `list()` / `list(PaymentLinkListParams)`          | `GET /v1/payment-links`                  | `payment_links:read`     |
| `paymentLinks` | `listAutoPaging(...)` → `Stream<PaymentLink>`     | `GET /v1/payment-links` (repeated)       | `payment_links:read`     |
| `paymentLinks` | `create(PaymentLinkCreateParams[, idemKey])`      | `POST /v1/payment-links`                 | `payment_links:write`    |
| `paymentLinks` | `update(long id, PaymentLinkUpdateParams)`        | `PUT /v1/payment-links/{id}`             | `payment_links:write`    |
| `paymentLinks` | `deactivate(long id)`                             | `PUT /v1/payment-links/{id}/deactivate`  | `payment_links:write`    |
| `invoices`     | `list()` / `list(InvoiceListParams)`              | `GET /v1/invoices`                       | `invoices:read`          |
| `invoices`     | `listAutoPaging(...)` → `Stream<Invoice>`         | `GET /v1/invoices` (repeated)            | `invoices:read`          |
| `invoices`     | `create(InvoiceCreateParams[, idemKey])`          | `POST /v1/invoices`                      | `invoices:write`         |
| `invoices`     | `update(long id, InvoiceUpdateParams)`            | `PUT /v1/invoices/{id}`                  | `invoices:write`         |
| `invoices`     | `send(long id[, idemKey])`                        | `POST /v1/invoices/{id}/send`            | `invoices:write`         |
| `transactions` | `list()` / `list(TransactionListParams)`          | `GET /v1/transactions`                   | `transactions:read`      |
| `transactions` | `listAutoPaging(...)` → `Stream<Transaction>`     | `GET /v1/transactions` (repeated)        | `transactions:read`      |
| `transactions` | `export(TransactionExportParams)` → `byte[]`      | `GET /v1/transactions/export`            | `transactions:read`      |
| `customers`    | `list()` / `list(CustomerListParams)`             | `GET /v1/customers`                      | `customers:read`         |
| `customers`    | `listAutoPaging(...)` → `Stream<Customer>`        | `GET /v1/customers` (repeated)           | `customers:read`         |
| `customers`    | `create(CustomerCreateParams[, idemKey])`         | `POST /v1/customers`                     | `customers:write`        |
| `customers`    | `update(long id, CustomerUpdateParams)`           | `PUT /v1/customers/{id}`                 | `customers:write`        |
| —              | `Webhook.constructEvent(payload, sig, secret[, tolerance])` | *(local verification only, no HTTP)* | — |

`paymentLinks().update` and `customers().update` replace the record: any field you leave out is
cleared, so pass the current value of everything you want to keep. The one exception
is a payment link's `productId`, which stays as it is when you leave it out (`0` goes
back to your default product). A link's amount, asset and currency can't be changed
after it is created.

```java
client.customers().update(customer.id(), CustomerUpdateParams.builder()
        .email(customer.email())
        .name(customer.name())
        .phone("+2348012345678")
        .notes(customer.notes())
        .build());
```

`list(...)` methods return a `ListResult<T>` with `.data()` (the current page, `List<T>`) and
`.total()` (the grand total matching the query across *all* pages, not just this one).

### Auto-pagination

Every list resource also exposes a lazy `Stream<T>` that transparently walks every page:

```java
client.transactions()
        .listAutoPaging(TransactionListParams.builder().status("COMPLETED").build())
        .filter(tx -> tx.amountUsd() != null && tx.amountUsd() > 100)
        .forEach(tx -> System.out.println(tx.id()));
```

Pages are only fetched as the stream is consumed (it's backed by `Stream.iterate` +
`takeWhile`), and it stops once an empty page comes back — so `.limit(n)` / early termination on
the stream won't over-fetch.

## Idempotency

Every mutating (`POST`) method — `paymentLinks().create`, `invoices().create`, `invoices().send`,
`customers().create` — automatically generates a random UUID v4 and sends it as the
`Idempotency-Key` header. Asher caches the first response for a given key for 24h (scoped per API
key) and replays it verbatim on retry, including cached error responses — so it's safe for the
SDK to auto-retry these calls.

If you need to control the key yourself (e.g. to tie it to your own order id so a retry from
*your* application layer is also deduplicated), pass it explicitly — every mutating method has an
overload for this:

```java
client.paymentLinks().create(params, "order-8f21c1a2");
```

## Retries

The SDK automatically retries:

- network/connection failures
- `429 Too Many Requests`
- `500`, `502`, `503`, `504`

It does **not** retry other 4xx statuses (`400`, `401`, `403`, `404`, `422`) — those indicate a
problem with the request itself, not a transient failure.

Backoff is exponential with jitter: starting around 0.5s, doubling each attempt, capped at ~8s,
plus up to 50% random jitter on top. Default is 2 retries (3 attempts total); configure via
`Asher.builder().maxRetries(n)`. On a `429`, the SDK prefers the server's `retry_after` value
(from the response body, falling back to the `Retry-After` header) over the computed backoff,
when present.

Because the same auto-generated `Idempotency-Key` is reused across retries of a single logical
call, retried `POST`s are safe from double-processing.

## Errors

All SDK exceptions extend `cash.asher.exception.AsherException` (an unchecked
`RuntimeException`), which exposes:

- `getMessage()` — the server's message (or a local description for connection/signature errors)
- `getStatusCode()` — the HTTP status code, or `null` if no response was received
- `getBody()` — the raw response body, or `null` if no response was received

| Exception                     | When                                                      |
|--------------------------------|-------------------------------------------------------------|
| `AuthenticationException`     | `401` — missing/invalid/inactive API key                   |
| `PermissionException`         | `403` — key valid but missing the required scope           |
| `NotFoundException`           | `404` — resource doesn't exist                              |
| `InvalidRequestException`     | `400` / `422` — validation failure                          |
| `RateLimitException`          | `429`, after retries are exhausted; adds `getRetryAfter()`  |
| `ApiException`                | any other non-2xx                                            |
| `ConnectionException`         | network failure, after retries are exhausted                |
| `SignatureVerificationException` | `Webhook.constructEvent` failed verification              |

```java
import cash.asher.exception.*;

try {
    client.paymentLinks().create(params);
} catch (InvalidRequestException e) {
    // e.getStatusCode() == 400 or 422
} catch (RateLimitException e) {
    Double retryAfter = e.getRetryAfter(); // seconds, may be null
} catch (AsherException e) {
    // catch-all for anything else the SDK throws
}
```

## Webhook verification

Asher signs webhook POST bodies with an `Asher-Signature` header shaped like
`t=1699999999,v1=<hex-hmac-sha256>`. `Webhook.constructEvent` recomputes the signature over the
**exact raw request body bytes** and compares it in constant time — it does not need a live
`Asher` client instance.

```java
import cash.asher.Event;
import cash.asher.Webhook;
import cash.asher.exception.SignatureVerificationException;
import cash.asher.model.PaymentEventData;

Event event = Webhook.constructEvent(rawPayload, sigHeader, webhookSecret); // tolerance defaults to 300s

switch (event.type()) {
    case "payment.succeeded" -> {
        PaymentEventData data = event.dataAs(PaymentEventData.class);
        // mark order data.invoiceId() / data.paymentLinkId() as paid
    }
    case "invoice.paid" -> {
        PaymentEventData data = event.dataAs(PaymentEventData.class);
    }
    case "payment.failed" -> {
        PaymentEventData data = event.dataAs(PaymentEventData.class);
    }
    case "ping" -> {
        String message = event.data().get("message").asText();
    }
    default -> {
        // forward-compatible: ignore event types you don't recognize yet
    }
}
```

**The raw body matters.** Signature verification is computed over the exact bytes Asher sent —
re-serializing parsed JSON (which can reorder keys or change whitespace) will break verification.
This means you must read the request body as raw bytes/text *before* any framework JSON binding
touches it.

### Plain `HttpServlet`

```java
@Override
protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
    String payload = new String(req.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    String sigHeader = req.getHeader("Asher-Signature");

    Event event;
    try {
        event = Webhook.constructEvent(payload, sigHeader, System.getenv("ASHER_WEBHOOK_SECRET"));
    } catch (SignatureVerificationException e) {
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        return;
    }

    // handle event...
    resp.setStatus(HttpServletResponse.SC_OK);
}
```

### Spring `@RestController`

Spring's default `@RequestBody` binding deserializes the body through Jackson *before* your
handler runs, which defeats raw-body signature verification. Read the raw body explicitly
instead — either via `HttpServletRequest`, or by declaring the parameter as a raw `String`/
`byte[]` (do **not** bind it to a POJO):

```java
@RestController
public class AsherWebhookController {

    private final String webhookSecret = System.getenv("ASHER_WEBHOOK_SECRET");

    @PostMapping(value = "/webhooks/asher", consumes = MediaType.ALL_VALUE)
    public ResponseEntity<Void> handleWebhook(
            @RequestBody String rawPayload, // String, not a @JsonProperty-mapped DTO
            @RequestHeader("Asher-Signature") String sigHeader) {

        Event event;
        try {
            event = Webhook.constructEvent(rawPayload, sigHeader, webhookSecret);
        } catch (SignatureVerificationException e) {
            return ResponseEntity.badRequest().build();
        }

        // handle event...
        return ResponseEntity.ok().build();
    }
}
```

If you have a global `HttpMessageConverter` or filter that consumes the input stream earlier
(e.g. request logging, `ContentCachingRequestWrapper`), make sure whatever you pass to
`constructEvent` is byte-for-byte identical to what Asher sent — don't route it through anything
that re-encodes it.

### Replay protection

`constructEvent` rejects payloads whose `t` timestamp is more than `toleranceSeconds` away from
the current time (default 300s / 5 minutes). Pass a custom tolerance as the fourth argument if
your infrastructure has significant clock skew or delivery latency:

```java
Webhook.constructEvent(payload, sigHeader, secret, 600); // 10 minutes
```

## Models

Every resource is an immutable Java `record`. Nullable fields are boxed types (`Double`,
`Long`, `String`, `Instant`) — see the Javadoc on each record for exactly which fields can be
`null`, matching the API spec. `Instant` fields are parsed from the API's ISO-8601 datetime
strings.

- `cash.asher.model.PaymentLink`
- `cash.asher.model.Invoice`
- `cash.asher.model.Transaction`
- `cash.asher.model.Customer`
- `cash.asher.model.ListResult<T>` — `data()` + `total()`
- `cash.asher.model.PaymentEventData` — typed shape of `Event.data()` for payment/invoice webhook events

## Requirements

- Java 17+
- No other runtime dependencies beyond `jackson-databind` (which brings in `jackson-core` and
  `jackson-annotations` transitively)

## License

MIT
