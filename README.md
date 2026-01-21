# 📨 Resilient Notification Microservice

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.2-green)
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-Messaging-orange)
![MongoDB](https://img.shields.io/badge/MongoDB-Database-green)
![Docker](https://img.shields.io/badge/Docker-Enabled-blue)

A robust, fault-tolerant microservice designed to decouple notification delivery from core application logic. This project demonstrates advanced distributed system patterns, ensuring **zero data loss** even when third-party services (like SMTP providers) experience downtime.

---

## 🏗 Architecture & Design Pattern

The service implements an **Event-Driven Architecture** using RabbitMQ. It focuses on reliability through the **Retry Pattern** with Exponential Backoff and a **Dead Letter Queue (DLQ)** strategy.

### 🔄 The Flow
```mermaid
graph LR
    P[Producer / Checkout Service] -->|1. Async Message| E(RabbitMQ Exchange)
    E -->|2. Route| Q[Notification Queue]
    Q -->|3. Consume| C[Java Consumer]
    C -->|4. Send Email| SMTP[SMTP Server / Mailtrap]

    subgraph "Resiliency Strategy"
    %% A correção principal está na linha abaixo, adicionando aspas dentro dos colchetes
    C -- "❌ Error (SMTP Down)" --> R["Retry Wait (1s, 2s, 4s)"]
    R -- "Retry Exhausted" --> DLQ[Dead Letter Queue]
    end

    C -- "✅ Success" --> DB[(MongoDB Audit)]
```

1.  **Decoupling:** The main application pushes a payload to RabbitMQ and returns immediately, preventing user latency.
2.  **Processing:** The Consumer reads the message and attempts to send an email via JavaMailSender.
3.  **Audit:** Every notification status (SENT/ERROR) is logged in MongoDB for historical tracking.

---

## 🛡️ Key Features (Why this project matters)

* **Fault Tolerance:** Implements `Spring Retry` with **Exponential Backoff**. If the email server is down, the system waits 1s, then 2s, then 4s before trying again, avoiding "thundering herd" problems.
* **Dead Letter Queue (DLQ):** Messages that fail after 3 attempts are NOT discarded. They are moved to a specific `dlq` queue for manual analysis and reprocessing, ensuring critical notifications are never lost.
* **Infrastructure as Code:** Fully containerized environment using **Docker Compose** for RabbitMQ and MongoDB.
* **Security:** Sensitive credentials (SMTP passwords, DB URIs) are completely externalized using Environment Variables, adhering to **12-Factor App** principles.

---

## 🛠 Tech Stack

* **Language:** Java 21 (LTS)
* **Framework:** Spring Boot 3 (Web, AMQP, Data MongoDB, Mail)
* **Messaging:** RabbitMQ (Exchange, Queue, DLQ bindings)
* **Database:** MongoDB (NoSQL for flexible log storage)
* **Containerization:** Docker & Docker Compose
* **Tools:** Maven, Lombok, IntelliJ IDEA / VS Code

---

## 🚀 How to Run locally

### Prerequisites
* Java 21+
* Docker & Docker Compose
* Maven

### 1. Clone the repository
```bash
git clone https://github.com/ArthurDeFaria/notification-service.git
cd notification-service
```

### 2. Configure Environment Variables
Create a `.env` file in the root directory (based on `.env.example`) or configure your IDE environment variables:

```env
# Mailtrap (or your SMTP provider)
MAIL_USERNAME=your_username
MAIL_PASSWORD=your_password

# RabbitMQ
RABBITMQ_USER=admin
RABBITMQ_PASS=admin
```

### 3. Start Infrastructure (RabbitMQ + Mongo)
```bash
docker-compose up -d
```

### 4. Run the Application
```bash
mvn spring-boot:run
```

The application will start on port `8080`.

---

## 🧪 Testing the Resiliency

To verify the **Retry and DLQ** mechanisms:

1.  Set an invalid password in the environment variables.
2.  Send a POST request or publish a message to RabbitMQ.
3.  Observe the application logs:
    * *Attempt 1* (Fail) -> Wait 1s
    * *Attempt 2* (Fail) -> Wait 2s
    * *Attempt 3* (Fail) -> **Moved to DLQ**
4.  Check RabbitMQ Management Console (`http://localhost:15672`). The message will be safely stored in `notifications.dlq`.

---

## 📌 Project Status
This project is part of my portfolio to demonstrate proficiency in **Backend Development** and **Distributed Systems**.

---

### 👤 Author
**Arthur** *Systems Analysis and Development Graduate from IFSP* [LinkedIn](www.linkedin.com/in/arthur-defaria) | [GitHub](https://github.com/ArthurDeFaria)