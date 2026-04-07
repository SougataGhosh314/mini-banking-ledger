# Mini Banking Ledger Service

A lightweight backend service simulating core banking operations using **Spring Boot** and **MongoDB**.
Designed as a learning project with production-inspired patterns like atomic updates, transactions, and proper error handling.

---

## 🚀 Features

* Create account
* Get account details
* Deposit money
* Withdraw money (with balance validation)
* Transfer money between accounts
* Transaction history logging (audit trail)

---

## 🧱 Tech Stack

* Java 17
* Spring Boot
* Spring Data MongoDB
* MongoDB Atlas (cloud database)
* Maven
* Lombok

---

## ⚙️ Setup Instructions

### 1. Clone the project

```bash
git clone <your-repo-url>
cd mini-banking-ledger
```

### 2. Configure MongoDB

Update `application.yml` or `application.properties`:

```properties
spring.data.mongodb.uri=mongodb+srv://<user>:<password>@<cluster-url>/bankdb?retryWrites=true&w=majority
spring.data.mongodb.database=bankdb
```

Ensure:

* MongoDB Atlas cluster is running
* Network access allows your IP (`0.0.0.0/0` for dev)
* Database user has proper permissions

---

### 3. Run the application

```bash
mvn spring-boot:run
```

App runs at:

```
http://localhost:8080
```

---

## 📡 API Endpoints

### Create Account

```
POST /accounts
Body:
{
  "name": "John",
  "balance": 1000
}
```

---

### Get Account

```
GET /accounts/{id}
```

---

### Deposit

```
POST /accounts/{id}/deposit?amount=500
```

---

### Withdraw

```
POST /accounts/{id}/withdraw?amount=200
```

---

### Transfer

```
POST /accounts/transfer?from={id1}&to={id2}&amount=300
```

---

## 🧠 Design Highlights

### 1. Atomic Operations

* Uses MongoDB `$inc` operator via `MongoTemplate`
* Prevents race conditions during balance updates

### 2. Conditional Updates

* Withdraw only succeeds if:

  ```
  balance >= amount
  ```
* Ensures no overdraft

### 3. Transactions

* Transfer uses `@Transactional`
* Guarantees:

  * money is deducted and credited together
  * no partial updates

### 4. Audit Logging

* Every operation creates a transaction record
* Enables traceability and debugging

### 5. Exception Handling

* Centralized via `@RestControllerAdvice`
* Maps domain errors to proper HTTP responses:

  * 400 → insufficient funds
  * 404 → account not found
  * 500 → unexpected errors

---

## ⚠️ Known Limitations

* No authentication/authorization
* No idempotency (duplicate requests may cause repeated transfers)
* Balance stored directly (not a full ledger system)
* Limited validation on inputs

---

## 🔮 Future Improvements

* Add idempotency keys for safe retries
* Move to ledger-based accounting model
* Add authentication (JWT / OAuth)
* Implement request validation (Bean Validation)
* Introduce migration tooling for index management
* Add integration and concurrency tests

---

## 🧪 Testing Tips

* Use Postman or curl
* Try concurrent withdraw/transfer requests to understand behavior
* Inspect MongoDB collections:

  * `accounts`
  * `transactions`

---

## 📚 Learning Outcomes

This project demonstrates:

* How to use MongoDB with Spring Boot
* Differences between relational and NoSQL design
* Handling concurrency in financial systems
* Using atomic operations and transactions effectively
* Structuring a backend with proper layering and error handling

---

## 🏁 Summary

This is a minimal but **production-inspired backend** that goes beyond basic CRUD:

* avoids race conditions
* ensures consistency
* models real-world financial constraints

---

Feel free to extend it further 🚀
