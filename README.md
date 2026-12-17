<p align="center"><img src="docs/assets/readme-banner.svg" alt="Let me have some break — four services, four databases, three Kafka brokers and 17 tests" width="100%"></p>
<p align="center">
<img src="https://img.shields.io/badge/Java-21-d8fa80?style=flat-square&labelColor=232720" alt="Java 21">
<img src="https://img.shields.io/badge/Spring_Boot-3.4.5-d8fa80?style=flat-square&labelColor=232720" alt="Spring Boot">
<img src="https://img.shields.io/badge/PostgreSQL-16-d8fa80?style=flat-square&labelColor=232720" alt="PostgreSQL">
<img src="https://img.shields.io/badge/Kafka-3.9.1-d8fa80?style=flat-square&labelColor=232720" alt="Kafka">
<img src="https://img.shields.io/badge/Docker-Compose-d8fa80?style=flat-square&labelColor=232720" alt="Docker">
</p>

[About](#about-the-project) · [Architecture](#how-i-organized-the-project) · [Course topics](#what-i-used-from-the-course) · [Testing](#how-i-tested-it) · [Run locally](#how-to-run-it)

## About the project

This is my final project for Data-Intensive Application Development. I wanted to build something based on a real business process, so I chose employee vacation management. The idea is simple: instead of keeping track of vacation days and approvals manually, employees can submit requests and see what happens to them in one application.

The interesting part for me was making four separate services work together without sharing one database.

### How a vacation request works

An employee chooses the start date and number of days. The balance service checks whether there are enough days and whether the dates overlap with another reservation. If everything is fine, it reserves the days. For a regular employee, the department head approves first, and then the CEO makes the final decision.

| Status | What happens |
|---|---|
| `PENDING` | Waiting for approval after the balance check |
| `MANAGER_APPROVED` | Waiting for the final decision |
| `APPROVED` | Reserved days are converted into used days |
| `REJECTED` | Reserved days are returned to the available balance, if applicable |

The calendar and notifications are updated through events. They do not need to share the request service's database.

## How I organized the project

I divided the application into four Spring Boot services. Each service has its own PostgreSQL database, because I wanted to practice the database-per-service approach.

| Service | What it does | App port | DB port |
|---|---|---:|---:|
| [Vacation Request](vacation-request-service/) | Employees, requests and approvals | 8081 | 5433 |
| [Vacation Balance](vacation-balance-service/) | Accrual, reservations and balance transactions | 8082 | 5434 |
| [Absence Calendar](absence-calendar-service/) | Vacation dates and statuses | 8083 | 5435 |
| [Notification](notification-service/) | Notifications and read status | 8084 | 5436 |

[Architecture and sequence diagrams](docs/architecture.md) · [Database schemas and indexes](database/)

I use Java 21, Spring Boot, Spring Data JPA, Hibernate, Maven, PostgreSQL 16 and Apache Kafka 3.9.1. Docker Compose runs the infrastructure, while the services expose REST APIs and exchange JSON events using Jackson.

### Kafka setup

I started with one broker and later changed the configuration to three brokers so I could actually test replication and failure recovery.

| Setting | Value |
|---|---|
| Broker ports | 9092, 9094, 9096 |
| Topics | 8 |
| Partitions per topic | 3 |
| Replication factor | 3 |
| Minimum in-sync replicas | 2 |
| Producer acknowledgments | all |
| Producer idempotence | enabled |
| Metadata quorum | KRaft |

<details>
<summary>All Kafka topics</summary>

| Topic | Purpose |
|---|---|
| `employee-registered` | Employee registration |
| `vacation-requested` | New request |
| `vacation-balance-checked` | Balance check result |
| `vacation-processed` | Legacy workflow |
| `vacation-approved` | Final approval |
| `vacation-rejected` | Rejection |
| `vacation-status-changed` | Status changes |
| `vacation-balance-updated` | Balance finalization |

</details>

## What I used from the course

### Data-intensive applications, data models and storage

The application stores employees, vacation requests, approval history, balances, reservations, calendar entries and notifications. I used a relational model because these records have a clear structure. There are 12 tables across the four databases, with primary keys, unique constraints, check constraints and required fields. I use SQL and Spring Data JPA repositories to retrieve the data.

I also added secondary B-tree indexes for employee IDs, approval status, calendar dates and notification queries. I checked query plans using `EXPLAIN (ANALYZE, BUFFERS)`. PostgreSQL sometimes prefers a sequential scan because my demo tables are small. I verified index availability, including a forced index scan, rather than claiming a performance improvement.

### Encoding and data formats

I use JSON for REST requests and Kafka messages. Jackson converts Java objects into JSON (serialization) and back into Java objects (deserialization). This makes it easier for the services to exchange data. I added tests for round-trip conversion, ISO dates and invalid JSON.

### Replication and partitioning

Every Kafka topic has three partitions and three replicas per partition. A partition has a leader and follower replicas. If a broker stops, an eligible replica can become the new leader. With two in-sync replicas and `acks=all`, the cluster can continue accepting writes after one broker fails, provided the remaining replicas are in sync.

I use employee ID as the event key in the main vacation workflow. Events with the same key go to the same partition within a topic, so their order is preserved there. Different partitions can be processed in parallel. This does not guarantee ordering across different topics. PostgreSQL itself is not replicated or sharded in my project.

### Transactions

The balance service uses `@Transactional` for local database operations, pessimistic write locks when changing an employee's balance, and JPA `@Version` fields for optimistic locking. Reservation IDs and status checks help avoid repeated deductions.

The balance formula is `available = accrued - used - reserved`. When a request is approved, reserved days become used days, so the available balance is not reduced twice. If a reserved request is rejected, the service releases the reservation as a compensating transaction.

### Distributed systems, consistency and consensus

The services have independent databases and communicate asynchronously. This means that a request may already be approved while the balance service is still processing the event. In a successful workflow, the services eventually reach a consistent state. Local transactions use ACID, but there is no global ACID transaction across all databases.

Kafka uses a Raft-based KRaft metadata quorum for controller election and cluster metadata. I tested stopping one broker, continuing to process a request, and starting the broker again. All components run on one physical machine, so this demonstrates broker-level failure handling, not protection against losing the entire machine.

### Event-driven architecture

Instead of calling every service directly when a vacation request is created, the request service publishes an event. Kafka consumers process events in their own consumer groups. The balance service sends a validation result, and the calendar and notification services react to workflow updates. This is a saga-style workflow with compensation rather than a single distributed transaction.

## How I tested it

Testing date: December 17, 2026.

| Automated tests | Count |
|---|---:|
| VacationBalanceTest | 5 |
| KazakhstanHolidayServiceTest | 7 |
| EventSerializationTest | 5 |
| **Total** | **17** |

The unit tests cover balance calculations, fixed holiday dates and JSON encoding. Distributed behavior was tested separately with the running services.

```powershell
.\mvnw.cmd verify
```

I also tested the full workflow from employee registration to manager and CEO approval, including balance deduction, calendar updates and notifications.

**Broker failure:** I stopped broker 1, observed leader election, and submitted a new three-day vacation request. The request was processed with two brokers running. After restarting broker 1, all three replicas of the tested topic were in sync again.

**Concurrent requests:** An employee had 28 available days. I submitted two requests for 20 days at the same time. One was reserved and the other rejected, leaving 8 days. When the manager rejected the reserved request, the balance returned to 28 days. This demonstrates the workflow's over-reservation protection and compensation.

### Small load test

I sent 100 GET requests using five parallel workers on my local machine. All 100 succeeded, with an overall average response time of 26.58 ms.

| Endpoint | Requests | Avg (ms) | Min (ms) | Max (ms) |
|---|---:|---:|---:|---:|
| Employees | 20 | 19.90 | 8 | 158 |
| Applications | 20 | 18.55 | 6 | 202 |
| Balances | 20 | 51.75 | 31 | 250 |
| Calendar | 20 | 22.35 | 8 | 184 |
| Notifications | 20 | 20.35 | 8 | 154 |

This is a small local test, not a production-scale benchmark.

## How to run it

You need Java 21, Docker Desktop, Git and PowerShell. Run the commands from the project root.

**1. Start PostgreSQL and Kafka, and initialize the topics.**

```powershell
powershell -ExecutionPolicy Bypass -File scripts/start-infrastructure.ps1
docker compose ps
```

**2. Build the project.**

```powershell
.\mvnw.cmd clean package
```

**3. Start each service in a separate terminal.**

```powershell
.\mvnw.cmd -pl vacation-request-service spring-boot:run
.\mvnw.cmd -pl vacation-balance-service spring-boot:run
.\mvnw.cmd -pl absence-calendar-service spring-boot:run
.\mvnw.cmd -pl notification-service spring-boot:run
```

**4. Create indexes after Hibernate initializes the tables.**

```powershell
powershell -ExecutionPolicy Bypass -File scripts/create-indexes.ps1
```

For an empty database, optionally create demo employees:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/seed-employees.ps1
```

**5. Open the application:** [http://localhost:8081](http://localhost:8081)

To inspect the infrastructure:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/check-system.ps1
```

The SQL schema exports in `database/schemas/` contain structures, not employee data. The database credentials are for local development only.

<details>
<summary>Main API endpoints</summary>

| Method | Endpoint | Port |
|---|---|---:|
| GET / POST | `/api/employees` | 8081 |
| GET / POST | `/api/applications` | 8081 |
| POST | `/api/applications/{id}/decision` | 8081 |
| GET | `/api/applications/{id}/history` | 8081 |
| GET | `/api/balances/{employeeId}` | 8082 |
| GET | `/api/balances/{employeeId}/reservations` | 8082 |
| GET | `/api/balances/{employeeId}/transactions` | 8082 |
| GET | `/api/calendar/entries` | 8083 |
| GET | `/api/notifications` | 8084 |

</details>

## What I would improve next

If I continued working on this project, I would add PostgreSQL replication, run the brokers on separate machines and implement a transactional outbox. Right now, saving data and publishing an event are separate operations, so a failure between them can leave services out of sync. Producer idempotence does not guarantee exactly-once processing across the whole application.

I would also improve authentication and authorization for production, test larger workloads, and support the full Kazakhstan holiday calendar, including transferred holidays.

---
<p align="center"><sub>let me have some break. / Data-Intensive Application Development / 2026</sub></p>
