# Simple Banking Management System

A beginner-friendly Java Full Stack learning project using Spring Boot, Thymeleaf, MySQL, Redis, Apache Kafka and Docker.

## Features
- Register and log in to a demo account
- View account balance
- Deposit, withdraw and transfer money
- View the latest 20 transactions
- BCrypt password hashing
- Redis balance caching (cache is invalidated after a transaction)
- Kafka event producer and consumer for banking events
- Docker Compose setup for the application and dependencies

## Requirements
- Java 17+ (for running without Docker)
- Docker Desktop (recommended; includes Docker Compose)

## Run the Complete Project

1. Open this folder in VS Code.
2. Start Docker Desktop.
3. Open a terminal in this folder.
4. Run:

```bash
docker compose up --build
```

5. Wait until the services start, then open http://localhost:8080
6. Register a demo account and sign in.

To stop:

```bash
docker compose down
```

To stop and delete the local MySQL data volume:

```bash
docker compose down -v
```

## Services

- Spring Boot + Thymeleaf: http://localhost:8080
- MySQL: localhost:3307 (database `banking_db`, username `root`, password `root`)
- Redis: localhost:6379
- Kafka: localhost:9092 (inside the Compose network use `kafka:9092`)

**Important:** The `root/root` credentials are for local Docker Compose demo use only. They are not production credentials. Production database credentials must be configured securely using environment variables.

### Docker Port Mapping

The MySQL Docker Compose port mapping is `3307:3306`.

- `3307` is the host machine port.
- `3306` is the internal MySQL container port.

## Important Learning Notes

- MySQL is the source of truth for balances and transaction records.
- Redis is only a cache; cached balances are cleared after successful transactions.
- Kafka receives a message after deposit, withdrawal or transfer. The demo consumer logs the event in the Spring Boot console.
- The app uses a simple HTTP session login flow to keep the first version understandable. It is a learning demo, not production-grade authentication.
- This project is not a real banking system. Do not use real money, personal data or real banking credentials.

## Render Deployment

The Dockerfile can be used for the Spring Boot web service on Render. The free-tier availability and pricing of MySQL, Redis/Key Value and Kafka hosting can change. Do not assume all dependencies can be hosted free on Render.

For a zero-cost learning setup, run MySQL, Redis and Kafka locally with Docker Compose first; deploy the web app only after choosing compatible hosted services and configuring their environment variables.

## Suggested Interview Explanation

"I built a demo Banking Management System using Java and Spring Boot. I used Thymeleaf for server-side rendered web pages and MySQL to store account and transaction data. Redis is used to cache account balances, while Kafka handles asynchronous transaction events. Docker Compose runs the application and its supporting services together."
