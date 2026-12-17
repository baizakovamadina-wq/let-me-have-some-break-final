$ErrorActionPreference = "Stop"

$topics = @(
    "employee-registered",
    "vacation-requested",
    "vacation-balance-checked",
    "vacation-processed",
    "vacation-approved",
    "vacation-rejected",
    "vacation-status-changed",
    "vacation-balance-updated"
)

foreach ($topic in $topics) {
    docker exec vacation-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:19092 --create --if-not-exists --topic $topic --partitions 3 --replication-factor 3 --config min.insync.replicas=2

    if ($LASTEXITCODE -ne 0) {
        throw "Failed to create topic: $topic"
    }
}

docker exec vacation-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:19092 --describe
