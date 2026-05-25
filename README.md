# SwiftPay

A high-performance fintech-style distributed payment processing system built using Java 21, Spring Boot, Kafka, PostgreSQL, Redis, Docker, K6, and Wireshark.

This project demonstrates:

Event-driven microservices architecture
Asynchronous Kafka communication
High-throughput transaction processing
Redis-based idempotency handling
PostgreSQL persistence
Load testing (~238 TPS)
Real packet capture validation using PCAP
📌 Architecture
Client / K6 Load Test
        ↓
Transaction Gateway Service (8080)
        ↓
PostgreSQL (5433)
        ↓
Kafka Topic (payment-initiated)
        ↓
Ledger Service Consumer (8081)
        ↓
Redis Idempotency Validation
🛠 Technologies Used
Technology	Purpose
Java 21	Backend development
Spring Boot	Microservices framework
Spring Kafka	Event-driven messaging
PostgreSQL	Transaction persistence
Redis	Idempotency / duplicate prevention
Docker Compose	Infrastructure orchestration
Apache Kafka	Async communication
K6	Load testing
Wireshark	Packet capture analysis
Maven	Build management
📂 Project Structure
SwiftPay/
│
├── transaction-gateway/
├── ledger-service/
├── docker-compose.yml
├── load-test.js
├── swiftpay-loadtest.pcapng
└── README.md
⚙️ Infrastructure Setup
Start Kafka, PostgreSQL and Redis
docker-compose up -d
🚀 Running Services
Run Transaction Gateway
cd transaction-gateway
mvn spring-boot:run

Runs on:

http://localhost:8080
Run Ledger Service
cd ledger-service
mvn spring-boot:run

Runs on:

http://localhost:8081
📡 Payment API
Create Payment
Endpoint
POST /v1/payments
URL
http://localhost:8080/v1/payments
Request Body
{
  "transactionId": "TXN1001",
  "senderId": 1,
  "receiverId": 2,
  "amount": 500,
  "currency": "INR"
}
Response
{
  "id": 1,
  "transactionId": "TXN1001",
  "senderId": 1,
  "receiverId": 2,
  "amount": 500,
  "currency": "INR",
  "status": "INITIATED"
}
🔥 Kafka Event Flow

When payment API is triggered:

Payment saved into PostgreSQL
Kafka producer publishes event
Ledger service consumes event asynchronously

Example Kafka Producer Log:

Payment event published to Kafka:
TXN_ID=TXN1001, AMOUNT=500, STATUS=INITIATED

Example Kafka Consumer Log:

Received payment event from Kafka:
TXN_ID=TXN1001, AMOUNT=500, STATUS=INITIATED
🧠 Redis Idempotency

Redis is used to prevent duplicate transactions.

If the same transactionId is sent again:

Duplicate transaction detected
📈 Load Testing using K6
Run Load Test
k6 run load-test.js
📊 Load Test Results
Metric	Result
Virtual Users	250
Duration	1 Minute
Total Requests	14561
Throughput	~238 TPS
Avg Response Time	35ms
Success Rate	98.68%
📦 PCAP Packet Capture

Wireshark packet capture file included:

swiftpay-loadtest.pcapng

The PCAP contains:

HTTP API traffic
Kafka producer/consumer packets
PostgreSQL communication
Redis traffic
TCP packet flow during load testing

This validates that the distributed system handled real network traffic during execution.

🧪 Packet Validation Examples
Kafka Traffic

Wireshark filter:

kafka
PostgreSQL Traffic
tcp.port == 5433
REST API Traffic
tcp.port == 8080
Redis Traffic
tcp.port == 6379
✅ Assignment Objectives Achieved
RESTful payment APIs
Distributed microservices
Kafka event-driven architecture
PostgreSQL persistence
Redis integration
Dockerized infrastructure
High TPS load testing
Packet capture verification
End-to-end async transaction flow
