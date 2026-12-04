# Banking Service Application

A payment platform built as multiple Spring Boot services, created as a Nagarro training project.
Built by **Amit Saini**.

A payment is first funded from the customer's account. The vendor is then paid by **ACH** or **cheque**,
depending on the vendor's payment type, and an email alert is sent when the payment is **PAID**.
Services talk to each other through **RabbitMQ** (asynchronous messages) and **WebClient** (REST calls),
and Spring Batch jobs handle the bank and cheque files.

## Payment flow

Status lifecycle: `CREATED -> WAITING -> FUNDED -> ISSUED -> PAID`

### 1. Create and fund

![Payment creation and funding flow](docs/payment-creation-and-funding.png)

1. **APIService**: `POST /payments/` saves the payment as `CREATED` and publishes it to RabbitMQ (`payment_queue`).
2. **PaymentHandler** consumes the message, creates the ACH funding record and sets the status to `WAITING` through a WebClient call to APIService.
3. **AchPaymentInitiator** writes the ACH bank file and marks the records as sent.
4. **BankResponseProcessor** reads the bank response file and sets the payment to `FUNDED`.

### 2. Pay the vendor and notify

![Vendor payout and notification flow](docs/vendor-payout-and-notification.png)

5. When a payment is `FUNDED`, **PaymentHandler** checks the vendor's payment type, sets the status to `ISSUED` and creates a cheque payment or an ACH payment.
6. The matching batch jobs (**ChequeFileProcessor** and **ClearChequeProcessor** for cheques, **AchPaymentInitiator** and **BankResponseProcessor** for ACH) generate the files, process the clearing or bank response and set `PAID`.
7. **APIService** publishes the `PAID` status to `notification_queue`, and **NotificationsService** sends an email alert.

Supported payment methods: ACH and cheque. A new method needs a new payment creator in PaymentHandler and a matching batch job.

## Services

| Folder | Port | Purpose |
|---|---|---|
| `APIService/APIService` | 8086 | REST APIs for customers, vendors and payments, with Swagger documentation |
| `ConsumerRepo/PaymentHandler` | 9090 | RabbitMQ consumer; creates the ACH or cheque payment for the vendor |
| `JPARepo/JpaRepos` | 8085 | Shared entities, repositories and Liquibase changelogs (used as a dependency by the other services) |
| `SpringBatch/AchPaymentInitiator` | 9098 | Spring Batch job: writes the ACH bank file |
| `SpringBatch/BankResponseProcessor` | 8088 | Spring Batch job: reads the bank response and updates payment status |
| `SpringBatch/ChequeFileProcessor` | 9099 | Spring Batch job: writes the cheque issue file |
| `SpringBatch/ClearChequeProcessor` | 9095 | Spring Batch job: reads the cheque clearing file and marks payments as paid |
| `SpringBatch/NotificationsService` | 999 | RabbitMQ consumer; sends email alerts when a payment is `PAID` |

## APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/customers/` | Create a customer |
| GET | `/customers/{customerId}` | Get a customer |
| POST | `/vendors/` | Create a vendor |
| POST | `/payments/` | Create a payment |
| PUT | `/payments/{id}/status` | Update a payment's status |

Swagger UI (APIService running): `http://localhost:8086/swagger-ui/`

## RabbitMQ

Exchange `payment_exchange`, with these queues:

| Queue | Routing key | Used for |
|---|---|---|
| `payment_queue` | `payment.Created_routingKey` | New payments |
| `paymentStatus_queue` | `payment.status.updated` | Status updates |
| `notification_queue` | `payment.status.paid` | Email alerts |

## Tech stack

Java, Spring Boot, Spring Batch, Spring Data JPA, Hibernate, RabbitMQ, WebClient, MySQL, Liquibase, JavaMail, Swagger (springfox), JUnit, Maven

## How to run

1. Install Java, Maven, MySQL and RabbitMQ.
2. Create the MySQL database `BankDetail`. Update the datasource username and password in each service's `application.properties` if yours are not `root`/`root`.
3. Build and install the shared module first:
   ```bash
   cd JPARepo/JpaRepos
   mvn clean install
   ```
4. Set the mail environment variables for NotificationsService. Use a Gmail app password, never your real password:
   ```
   MAIL_USERNAME=<your gmail address>
   MAIL_PASSWORD=<gmail app password>
   NOTIFY_TO=<recipient email>
   NOTIFY_CC=<optional cc emails, comma separated>
   ```
5. Start the services with `mvn spring-boot:run` in each folder, in this order:
   APIService, PaymentHandler, NotificationsService, then the batch services.
6. Create a customer and a vendor, then create a payment with `POST /payments/` from Swagger UI.

## Notes

- Each batch application runs its job when it starts.
- Database credentials in the configuration files are local development values.
- Secrets are read from environment variables and are not stored in the repository.