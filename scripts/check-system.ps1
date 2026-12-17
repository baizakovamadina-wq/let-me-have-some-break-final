Write-Host "=== Docker Containers ==="
docker compose ps

Write-Host "=== Kafka Topics ==="
docker exec vacation-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:19092 --describe

Write-Host "=== KRaft Consensus ==="
docker exec vacation-kafka /opt/kafka/bin/kafka-metadata-quorum.sh --bootstrap-server kafka:19092 describe --status

Write-Host "=== Consumer Groups ==="
docker exec vacation-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server kafka:19092 --describe --all-groups

Write-Host "=== Microservices ==="

foreach ($port in @(8081, 8082, 8083, 8084)) {
    $running = Test-NetConnection localhost -Port $port -InformationLevel Quiet
    Write-Host "Port ${port}: $running"
}
