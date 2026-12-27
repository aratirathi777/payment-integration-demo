# Payment Integration Demo

> **Portfolio project** — built by Arati Rathi to demonstrate payment-gateway integration patterns.
> It uses a **mock gateway only**: no real Paytm/PhonePe call, no credentials, no real money.
> The domain matches her professional experience integrating payment SDKs.

## What / Why / How
- **What:** Create a payment for an order, get a success/failure result, and handle gateway webhooks.
- **Why:** Two classic payment bugs are (1) double charge when the user retries, and
  (2) a duplicate/late webhook flipping a finished payment. This project prevents both.
- **How:** Every payment carries an `idempotencyKey` (unique in DB) — a retry with the same key
  returns the existing payment instead of charging again. A payment in a final state
  (`SUCCESS`/`FAILED`) never changes again, so duplicate webhooks are harmless.

## Run it
```bash
mvn test
mvn spring-boot:run
```
Needs Java 21. Demo rule: amount `999.00` fails at the mock gateway, everything else succeeds —
this makes failure testing deterministic.

## API
| Method | Path | Purpose |
|---|---|---|
| POST | /api/payments | Create payment (idempotent on `idempotencyKey`) |
| GET | /api/payments/{orderId} | Get payment status for an order |
| POST | /api/payments/webhook | Gateway webhook callback (duplicate-safe) |

Example:
```bash
curl -X POST localhost:8080/api/payments -H "Content-Type: application/json" -d '{"orderId":"ORD-1","amount":499.00,"method":"UPI","idempotencyKey":"key-1"}'
```

## Architecture
Controller → Service (idempotency + webhook rules) → Repository (JPA, unique idempotency key)
and a `MockPaymentGateway` component that stands in for a real gateway SDK. Swapping in a real
gateway means replacing that one component and adding signature verification on the webhook.

## Interview me kaise explain karein (Arati ke liye)
- "Payment me sabse important hai idempotency — user double-click kare ya network retry ho,
  paisa ek hi baar katna chahiye. Maine idempotency key ko DB me unique rakha hai."
- "Webhook ek se zyada baar aa sakta hai, isliye final state lock kar diya hai — SUCCESS ke baad
  late webhook status nahi badal sakta."
- "Real gateway jodte time webhook par signature verify karungi aur secret env variable me rakhungi,
  code me nahi."

## Contributors
- **Arati Rathi** ([@aratirathi777](https://github.com/aratirathi777)) — design, implementation and tests. Portfolio project, built to demonstrate production patterns from insurance and payments work.
