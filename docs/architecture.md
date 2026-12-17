# System Architecture

## Microservices Architecture

```mermaid
flowchart TD
    U[Employee / Manager / CEO] -->|REST JSON| R[Vacation Request Service :8081]
    U -->|REST JSON| B[Vacation Balance Service :8082]
    U -->|REST JSON| C[Absence Calendar Service :8083]
    U -->|REST JSON| N[Notification Service :8084]

    R <--> K
    B <--> K
    K --> C
    K --> N

    subgraph K[Apache Kafka KRaft Cluster]
        K1[Broker 1 :9092] <--> K2[Broker 2 :9094]
        K2 <--> K3[Broker 3 :9096]
        K3 <--> K1
    end

    R --> D1[(Request PostgreSQL :5433)]
    B --> D2[(Balance PostgreSQL :5434)]
    C --> D3[(Calendar PostgreSQL :5435)]
    N --> D4[(Notification PostgreSQL :5436)]
```

## Infrastructure

- Java 21 and Spring Boot
- PostgreSQL 16
- Apache Kafka 3.9.1
- Docker Compose
- REST API and JSON
- Database-per-service pattern
- Three Kafka brokers
- Eight Kafka topics
- Three partitions per topic
- Replication factor: 3
- Minimum in-sync replicas: 2
- KRaft consensus

## Limitations

All containers run on a single physical machine.
Kafka replication provides broker-level fault tolerance.
PostgreSQL databases are independent but not replicated.
Cross-service consistency is eventual.
A transactional outbox is a future improvement.

## Vacation Approval Sequence

```mermaid
sequenceDiagram
    actor E as Employee
    participant R as Request Service
    participant K as Kafka
    participant B as Balance Service
    participant C as Calendar Service
    participant N as Notification Service
    actor M as Manager
    actor D as CEO

    E->>R: Submit vacation request
    R->>K: vacation-requested
    K->>B: Consume request
    B->>B: Reserve vacation days
    B->>K: vacation-balance-checked
    K->>R: Confirm reservation
    R->>K: vacation-status-changed
    M->>R: Approve request
    R->>K: vacation-status-changed
    D->>R: Final approval
    R->>K: vacation-approved
    K->>B: Finalize reservation
    B->>B: Deduct reserved days
    B->>K: vacation-balance-updated
    K->>R: Confirm finalization
    K->>N: Balance update
    K->>C: Status update
```

## Rejection and Compensation

When a manager rejects a vacation request, the Request
Service publishes a vacation-rejected event. The Balance
Service releases the reserved days in a local database
transaction and publishes a vacation-balance-updated event.
This implements a compensating business transaction.
