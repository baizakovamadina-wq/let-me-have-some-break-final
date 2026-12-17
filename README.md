# Let Me Have Some Break

## Data-Intensive Application Development
### Final Exam Project

## 1. Project Overview

Let Me Have Some Break is a distributed vacation management
system that automates employee vacation requests, approval
workflows, vacation balance management, absence calendars
and notifications.

The application uses an event-driven microservices
architecture with Apache Kafka and PostgreSQL.

## 2. Business Logic

1. An employee submits a vacation request.
2. The Balance Service checks available vacation days.
3. If sufficient days are available, they are reserved.
4. The department manager reviews the request.
5. The CEO provides final approval.
6. Approved vacation days are deducted from the balance.
7. If the request is rejected, reserved days are released.
8. Calendar and notification services receive asynchronous updates.

The system prevents overlapping vacation reservations
and reservations exceeding the available balance.

## 3. Technology Stack

- Java 21
- Spring Boot
- Spring Data JPA
- Hibernate
- PostgreSQL 16
- Apache Kafka 3.9.1
- Kafka KRaft
- Docker Compose
- Maven
- REST API
- JSON and Jackson

## 4. Microservices

| Service | Application Port | Database Port |
|---|---:|---:|
| Vacation Request Service | 8081 | 5433 |
| Vacation Balance Service | 8082 | 5434 |
| Absence Calendar Service | 8083 | 5435 |
| Notification Service | 8084 | 5436 |

Each microservice owns an independent PostgreSQL database.

Architecture and sequence diagrams:
[System Architecture](docs/architecture.md)

## 5. Kafka Infrastructure

The application uses a three-broker Kafka cluster.

| Broker | External Port |
|---|---:|
| Broker 1 | 9092 |
| Broker 2 | 9094 |
| Broker 3 | 9096 |

Configuration:

- Brokers: 3
- Topics: 8
- Partitions per topic: 3
- Replication factor: 3
- Minimum in-sync replicas: 2
- Producer acknowledgments: all
- Producer idempotence: enabled
- Consensus mechanism: KRaft

### Kafka Topics

| Topic | Purpose |
|---|---|
| employee-registered | Employee registration |
| vacation-requested | New vacation request |
| vacation-balance-checked | Balance validation result |
| vacation-processed | Legacy processing workflow |
| vacation-approved | Final approval |
| vacation-rejected | Request rejection |
| vacation-status-changed | Workflow status updates |
| vacation-balance-updated | Balance finalization |

Employee ID is used as the event key in the main
vacation workflow to maintain per-employee ordering
within a topic partition.

## 6. Final Exam Requirements

### 6.1 Foundations of Data-Intensive Applications

The system manages employee records, vacation requests,
balances, approval history, calendar entries and notifications.

Reliability, scalability and maintainability are addressed
through independent microservices, replicated Kafka topics
and asynchronous communication.

### 6.2 Data Models and Query Languages

The application uses relational data models and SQL.

Four PostgreSQL databases contain twelve tables.
Data integrity is supported by primary keys, unique
constraints, check constraints and mandatory fields.

Spring Data JPA provides repository-based data access.

### 6.3 Storage and Retrieval

PostgreSQL provides persistent relational storage.

Secondary B-Tree indexes support employee-based searches,
approval workflows, reservation history, calendar queries
and notification retrieval.

Query execution plans were examined using EXPLAIN ANALYZE
and BUFFERS.

### 6.4 Encoding and Data Formats

REST requests, responses and Kafka event payloads use JSON.

Jackson serializes Java objects into JSON and deserializes
JSON messages into Java objects.

### 6.5 Replication

Kafka topics use replication factor 3.

Each partition has a leader and follower replicas.
If one broker fails, another eligible replica can
become the partition leader.

Single-broker failure and recovery were tested successfully.

### 6.6 Partitioning

Each Kafka topic contains three partitions.

Partitioning distributes event processing and enables
parallel consumption across partitions.

The main vacation workflow uses employee ID as the
partitioning key.

### 6.7 Transactions

The Balance Service uses local PostgreSQL transactions
through Spring's Transactional annotation.

Pessimistic write locking protects vacation balance updates.
JPA version fields support optimistic locking.

Reservation identifiers and status checks help prevent
repeated balance deductions.

Rejected requests trigger compensating transactions.

### 6.8 Distributed Systems Fundamentals

Microservices communicate asynchronously through Kafka.

The system demonstrates independent databases, partial
failure handling, asynchronous processing and broker
failover.

All components currently run on one physical machine.

### 6.9 Consistency and Consensus

Local database operations use ACID transactions.

Cross-service state is eventually consistent during
successful event processing.

Kafka KRaft uses a Raft-based metadata quorum to
coordinate cluster metadata and controller election.

The system does not use a global distributed ACID
transaction across all four databases.

### 6.10 Event-Driven Architecture

Microservices communicate through Kafka producers,
topics, partitions and consumer groups.

Events trigger balance validation, approval updates,
calendar synchronization and notifications.

The vacation workflow demonstrates saga-style
coordination with compensating business transactions.

## 7. Database Schemas

The database directory contains SQL schemas and
secondary index definitions.

- database/schemas/vacation-request-schema.sql
- database/schemas/vacation-balance-schema.sql
- database/schemas/absence-calendar-schema.sql
- database/schemas/notification-schema.sql

Schemas contain database structures without employee data.

## 8. Running the Application

### Prerequisites

- Java 21
- Docker Desktop
- Git
- PowerShell

### Start infrastructure

```powershell
docker compose up -d
docker compose ps
```

### Build the project

```powershell
.\mvnw.cmd clean package -DskipTests
```

### Start microservices

Run each command in a separate terminal.

```powershell
.\mvnw.cmd -pl vacation-request-service spring-boot:run
```

```powershell
.\mvnw.cmd -pl vacation-balance-service spring-boot:run
```

```powershell
.\mvnw.cmd -pl absence-calendar-service spring-boot:run
```

```powershell
.\mvnw.cmd -pl notification-service spring-boot:run
```

The services use Hibernate schema update for local
development. Apply the SQL index files after the tables
have been initialized.

## 9. API Endpoints

| Method | Endpoint | Port |
|---|---|---:|
| GET | /api/employees | 8081 |
| POST | /api/employees | 8081 |
| GET | /api/applications | 8081 |
| POST | /api/applications | 8081 |
| POST | /api/applications/{id}/decision | 8081 |
| GET | /api/applications/{id}/history | 8081 |
| GET | /api/balances/{employeeId} | 8082 |
| GET | /api/balances/{employeeId}/reservations | 8082 |
| GET | /api/balances/{employeeId}/transactions | 8082 |
| GET | /api/calendar/entries | 8083 |
| GET | /api/notifications | 8084 |

## 10. Testing Results

Tests performed on December 17, 2026.

| Test | Result |
|---|---|
| Employee registration event | Passed |
| Vacation balance reservation | Passed |
| Manager approval | Passed |
| CEO approval | Passed |
| Vacation balance deduction | Passed |
| Calendar synchronization | Passed |
| Notification generation | Passed |
| Kafka broker failure | Passed |
| Automatic leader election | Passed |
| Broker recovery | Passed |
| Concurrent vacation requests | Passed |
| Insufficient balance rejection | Passed |
| Compensating transaction | Passed |
| Index availability and query plan | Passed |

### Fault Tolerance Test

Broker 1 was stopped while the application was running.
The remaining two brokers maintained Kafka availability.

A new vacation request was created and three vacation
days were successfully reserved.

After restarting Broker 1, all three replicas of the
tested topic returned to the in-sync replica set.

### Concurrent Request Test

Initial available balance: 28 days.

Two requests of 20 days each were submitted concurrently.

- Request A: 20 days reserved.
- Request B: rejected due to insufficient balance.
- Remaining available balance: 8 days.

The test confirmed that the application prevented
over-reservation.

### Compensating Transaction Test

The manager rejected the reserved 20-day request.

- Available balance before rejection: 8 days.
- Released vacation days: 20 days.
- Available balance after rejection: 28 days.

### Storage and Retrieval Test

EXPLAIN ANALYZE confirmed that PostgreSQL can use the
employee ID secondary index.

For small tables, PostgreSQL may prefer sequential scans.
No large-scale performance improvement is claimed.

## 11. Current Limitations and Future Improvements

- All brokers run on a single physical machine.
- PostgreSQL replication is not implemented.
- Transactional outbox should be added to address
  database and Kafka dual-write failures.
- End-to-end exactly-once processing is not guaranteed.
- Large-scale performance and load testing remain future work.
- Production authentication, authorization and deployment
  hardening require additional work.

## 12. Conclusion

This project demonstrates the main principles of
data-intensive application development through a practical
vacation management system.

It combines relational databases, distributed messaging,
replication, partitioning, transactions, eventual
consistency, consensus and event-driven architecture.

## 13. Automation Scripts

Run from the project root using PowerShell.

Start infrastructure and initialize Kafka topics:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/start-infrastructure.ps1
```

After starting all four microservices and initializing
their database tables, create secondary indexes:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/create-indexes.ps1
```

Inspect the running system:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/check-system.ps1
```

Database credentials are intended for local development only.

## Final Testing Results

Testing date: December 17, 2026

### Automated Unit Tests

| Test Class | Tests |
|---|---:|
| VacationBalanceTest | 5 |
| KazakhstanHolidayServiceTest | 7 |
| EventSerializationTest | 5 |
| Total | 17 |

Run all tests:

    .\mvnw.cmd verify

### Concurrent Load Testing

Environment: local machine.
Concurrent workers: 5.
Total HTTP GET requests: 100.
Successful requests: 100.
Failed requests: 0.
Success rate: 100%.
Average response time: 26.58 ms.

| Endpoint | Requests | Average (ms) | Min (ms) | Max (ms) |
|---|---:|---:|---:|---:|
| Employees | 20 | 19.90 | 8 | 158 |
| Applications | 20 | 18.55 | 6 | 202 |
| Balances | 20 | 51.75 | 31 | 250 |
| Calendar | 20 | 22.35 | 8 | 184 |
| Notifications | 20 | 20.35 | 8 | 154 |

### Distributed System Verification

- Kafka broker failure and recovery: passed.
- Kafka controller leader election: passed.
- Event processing with one unavailable broker: passed.
- Concurrent vacation requests: passed.
- Insufficient balance rejection: passed.
- Reservation compensation: passed.
- Manager and CEO approval workflow: passed.
- Calendar and notification synchronization: passed.

### Testing Limitations

The load test represents a small local workload,
not production-scale performance.

Unit tests verify balance calculations, holiday
calculations and JSON encoding.

Distributed workflows were verified through
manual end-to-end testing.

### Optional Demo Data

For an empty database, after starting all services:

    powershell -ExecutionPolicy Bypass -File scripts/seed-employees.ps1

