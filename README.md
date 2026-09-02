<div align="center">

# 💳 PhonePe Payment Gateway Integration

**A Spring Boot service demonstrating end-to-end PhonePe Standard Checkout integration**
*Initiate a payment → redirect to PhonePe → handle the callback → track status → process refunds.*

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen?logo=springboot)
![PhonePe SDK](https://img.shields.io/badge/PhonePe-PG--SDK--Java-5f259f)
![H2](https://img.shields.io/badge/H2-In--Memory%20DB-lightblue)
![License](https://img.shields.io/badge/License-MIT-lightgrey)

</div>

---

## 📌 Overview

This project is a hands-on integration of **PhonePe's Standard Checkout payment gateway** using their official Java SDK (`pg-sdk-java`), wired into a Spring Boot backend. It covers the full payment lifecycle: creating a payment order, redirecting the user to PhonePe's hosted checkout, handling the post-payment callback, persisting order status, and processing refunds — all backed by a JPA-managed order record.

> **Why this project matters:** Payment gateway integration is a common, high-stakes real-world backend task — it requires correctly modeling asynchronous state (pending → completed/failed), handling redirects and callbacks safely, and reconciling gateway state with your own database. This project demonstrates that full order lifecycle rather than just a single "make a payment" call.

---

## ✨ Features

- 💰 **Payment Initiation** — Creates a unique merchant order ID, persists a `PENDING` order record, and redirects the customer to PhonePe's Standard Checkout page
- 🔁 **Callback Handling** — After payment, PhonePe redirects back with the `merchantOrderId`; the app queries PhonePe for the authoritative order status and updates the local record
- 📄 **Order Persistence** — Every payment attempt is tracked in a database record (`PaymentOrder`) with amount, status, timestamp, and refund ID
- 💸 **Refund Processing** — Refunds are triggered for completed (or partially refunded) orders, with the refund status polled and persisted back to the order
- 🧪 **Sandbox-Ready** — Configured against PhonePe's `SANDBOX` environment for safe end-to-end testing without real money

---

## 🏗️ How It Works

```
 User clicks "Pay"
        │
        ▼
 GET /pay ──► Paymentservice.startPayment()
        │        ├─ generates merchantOrderId (UUID)
        │        ├─ saves PaymentOrder(status=PENDING) to DB
        │        └─ calls StandardCheckoutClient.pay(request)
        ▼
 Redirect to PhonePe Hosted Checkout
        │
        │  (user completes payment on PhonePe's page)
        ▼
 GET /callback?merchantOrderId=...
        │        ├─ queries PhonePe for authoritative order status
        │        └─ updates PaymentOrder.status in DB
        ▼
 Redirect back to app UI

 GET /refund?merchantOrderId=...
        │        ├─ verifies order is COMPLETED / PARTIALLY_REFUNDED
        │        ├─ calls StandardCheckoutClient.refund(...)
        │        └─ polls refund status and updates the order record
        ▼
 Refund result returned
```

- **`PhonePayConfig`** builds a singleton `StandardCheckoutClient` from environment-driven client ID, secret, version, and sandbox/production `Env`.
- **`Paymentservice`** owns the business logic: order creation, callback reconciliation, and refund orchestration.
- **`Orderjpa`** is a Spring Data JPA repository exposing lookup by `merchantOrderId` for status updates.

---

## 🚀 Tech Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.2.5 |
| Payment Gateway | PhonePe `pg-sdk-java` 2.1.0 (Standard Checkout v2) |
| Persistence | Spring Data JPA |
| Database | H2 (in-memory, for easy local testing) |
| Utilities | Lombok |
| Build Tool | Maven (with Maven Wrapper) |

---

## 📂 Project Structure

```
payment/
├── config/
│   └── PhonePayConfig.java        # Builds the StandardCheckoutClient bean
├── controller/
│   └── Paymentcontroller.java     # /home, /pay, /callback, /refund endpoints
├── service/
│   └── Paymentservice.java        # Payment initiation, callback handling, refunds
├── model/
│   └── PaymentOrder.java          # JPA entity: id, merchantOrderId, amount, status, refundId
├── Dao/
│   └── Orderjpa.java              # Spring Data JPA repository
└── src/main/resources/
    ├── application.properties     # PhonePe credentials & H2 config
    ├── static/htm.html, test.html
    └── templates/pay.html
```

---

## ⚙️ Getting Started

### Prerequisites

- JDK 21
- Maven 3.9+ (or the included Maven Wrapper)
- A PhonePe **Sandbox** merchant account (Client ID & Client Secret from the [PhonePe Business Dashboard](https://business.phonepe.com/))

### 1. Configure Credentials

Update `src/main/resources/application.properties`:

```properties
phonepe.clientId=<your_test_client_id>
phonepe.clientSecret=<your_test_client_secret>
phonepe.clientVersion=1
phonepe.env=SANDBOX
phonepe.redirect.url=http://localhost:8080/callback?merchantOrderId=
```

> ⚠️ **The repo currently has live sandbox credentials committed to `application.properties`.** Even for sandbox/test keys, this is bad practice — see [Roadmap](#-roadmap) for externalizing them before treating this as a portfolio-safe reference.

### 2. Run the Application

```bash
./mvnw spring-boot:run
```

### 3. Try a Payment

1. Visit `http://localhost:8080/home` (redirects to the test UI).
2. Trigger `GET /pay` — you'll be redirected to PhonePe's sandbox checkout page.
3. Complete the test payment; PhonePe redirects back to `/callback`, which updates the order status.
4. Call `GET /refund?merchantOrderId=<id>` to process a refund on a completed order.

### 4. Inspect Orders (H2 Console)

Visit `http://localhost:8080/h2-console` and connect using the datasource URL/credentials in `application.properties` to inspect the `payment_Order` table directly.

---

## 🛣️ Roadmap

- [ ] Move PhonePe client ID/secret out of source control into environment variables
- [ ] Replace H2 with a persistent database for any non-sandbox use
- [ ] Add webhook signature verification for server-to-server callback security (currently only the redirect-based flow is implemented)
- [ ] Add idempotency handling in case the callback is triggered more than once
- [ ] Add proper error pages/responses instead of relying on default redirects on failure
- [ ] Add integration tests mocking the PhonePe SDK responses

---

## 🎯 What This Project Demonstrates

- Integrating a **real third-party payment gateway SDK** into a Spring Boot service, not just calling a generic REST API
- Modeling **asynchronous payment state** (`PENDING` → `COMPLETED`/`FAILED`) and reconciling it against gateway-reported truth
- Implementing the full **payment lifecycle**: initiation, redirect, callback, and refund
- Understanding **redirect-based payment flows**, a pattern common to most hosted checkout gateways (Stripe Checkout, Razorpay, PayPal, etc.)

---

## 👤 Author

**Utkarsh Gupta**
Backend Developer | Java & Spring Boot

---

## 📄 License

This project is available under the [MIT License](LICENSE).
