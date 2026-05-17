# AI-Powered Payment Orchestration Platform

A production-grade distributed payment orchestration platform built with Java 21, Spring Boot 3, and modern cloud-native technologies.

## Project Overview

This platform simulates real-world fintech infrastructure with:
- **Asynchronous Payment Processing** via Kafka event streaming
- **Distributed Tracing** and correlation IDs
- **Redis-based Idempotency** for retry-safe APIs
- **Prometheus Metrics** and Grafana dashboards for observability
- **RAG-powered AI Analytics** using LangChain4j and Ollama
- **Spring Cloud Gateway** for intelligent request routing
- **PostgreSQL** for persistent data storage

## Tech Stack

### Backend
- **Java 21** with Spring Boot 3.2.4
- **Spring Cloud Gateway** - API routing and load balancing
- **Spring Security** - JWT authentication
- **Spring Data JPA** - ORM and persistence

### Messaging & Streaming
- **Apache Kafka 3.6.1** - Event-driven architecture
- **Spring Kafka** - Kafka integration

### Databases
- **PostgreSQL 16** - Primary data store
- **Redis 7** - Caching and idempotency
- **pgvector** - Vector embeddings for AI

### Observability
- **Micrometer** - Metrics collection
- **Prometheus** - Time-series database
- **Grafana** - Visualization dashboards
- **Structured Logging** - Centralized log aggregation

### AI/ML
- **LangChain4j** - RAG framework
- **Ollama** - Local LLM inference

### DevOps
- **Docker & Docker Compose** - Containerization
- **Maven** - Build automation
- **GitHub Actions** - CI/CD pipelines

## Project Structure

```
paypilot/
├── api-gateway/              # Spring Cloud Gateway
│   ├── src/main/java/...
│   └── src/main/resources/application.yml
├── payment-service/          # Core payment processing
│   ├── src/main/java/...
│   └── src/main/resources/application.yml
├── notification-service/     # Event-driven notifications
│   ├── src/main/java/...
│   └── src/main/resources/application.yml
├── ai-ops-service/          # RAG-powered AI analytics
│   ├── src/main/java/...
│   └── src/main/resources/application.yml
├── common/                   # Shared utilities and DTOs
│   └── src/main/java/...
├── pom.xml                   # Root Maven POM
├── docker-compose.yml        # Complete infrastructure
├── prometheus.yml            # Metrics configuration
├── init-db.sql              # Database initialization
└── README.md                 # This file
```

## Microservices

### 1. API Gateway (Port 8080)
- Request routing to downstream services
- Request/response filtering
- Load balancing
- Rate limiting (future)

### 2. Payment Service (Port 8081)
- Create payment transactions
- Fetch payment status
- Idempotent payment processing
- Redis-based idempotency cache
- Kafka event publishing
- PostgreSQL persistence

### 3. Notification Service (Port 8082)
- Consumes payment events from Kafka
- Processes notifications
- Audit logging
- Event-driven architecture

### 4. AI Ops Service (Port 8083)
- RAG-powered incident analysis
- Semantic search over logs and incidents
- AI-assisted troubleshooting
- Vector embeddings storage (pgvector)
- LangChain4j integration

## Getting Started

### Prerequisites
- Java 21 or later
- Maven 3.8+
- Docker & Docker Compose 20.10+

### Clone Repository
```bash
cd paypilot
git init
git add .
git commit -m "Initial Phase 1 setup"
```

### Build the Project
```bash
mvn clean install
```

### Start Infrastructure with Docker Compose
```bash
docker-compose up -d
```

This starts:
- PostgreSQL (port 5432)
- Redis (port 6379)
- Zookeeper (port 2181)
- Kafka (port 9092)
- Prometheus (port 9090)
- Grafana (port 3000)
- Ollama (port 11434)
- All microservices

### Verify Services
```bash
# Check all services are healthy
docker-compose ps

# View logs for a service
docker-compose logs -f payment-service

# Access health endpoints
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8081/actuator/health  # Payment Service
curl http://localhost:8082/actuator/health  # Notification Service
curl http://localhost:8083/actuator/health  # AI Ops Service
```

## API Endpoints

### Payment Service
```
POST   /api/v1/payments              - Create payment
GET    /api/v1/payments/{id}         - Get payment status
GET    /api/v1/payments              - List payments
```

### Monitoring
```
GET    /actuator/health              - Service health
GET    /actuator/metrics             - Metrics
GET    /actuator/prometheus          - Prometheus metrics
```

## Kafka Topics

- `payment-created` - Triggered when payment is created
- `payment-success` - Triggered when payment succeeds
- `payment-failed` - Triggered when payment fails
- `notification-events` - Internal notification events

## Database Schema

### Payment Service DB (payment_db)
```sql
payments (
  id UUID PRIMARY KEY,
  amount DECIMAL,
  currency VARCHAR,
  status VARCHAR,
  created_at TIMESTAMP,
  updated_at TIMESTAMP
)

idempotency_keys (
  key VARCHAR PRIMARY KEY,
  response TEXT,
  expires_at TIMESTAMP
)
```

## Monitoring & Dashboards

### Prometheus
- URL: http://localhost:9090
- Scrapes metrics every 15 seconds
- Stores time-series data

### Grafana
- URL: http://localhost:3000
- Username: admin
- Password: admin
- Dashboard: Payment Platform Metrics (auto-provisioned)

## Configuration

### Application Properties
Each service has `application.yml` with:
- Database connections
- Redis configuration
- Kafka bootstrap servers
- Logging levels
- Prometheus metrics export

### Environment-Specific
```yaml
# docker profile (docker-compose environment)
spring.profiles.active: docker

# local profile (for local development)
spring.profiles.active: local
```

## Logging

All services use SLF4J with Logback:
- Console output for development
- File output in `logs/` directory
- Structured JSON logging ready (Phase 5)

## Error Handling

Global exception handling with:
- `PaymentPlatformException` - Base exception
- `PaymentValidationException` - Validation errors
- Consistent `ApiResponse` format
- Error codes for debugging

## Future Phases

1. **Phase 2** - Payment Service implementation
2. **Phase 3** - Kafka event-driven workflows
3. **Phase 4** - Redis idempotency patterns
4. **Phase 5** - Observability & monitoring setup
5. **Phase 6** - AI/RAG incident assistant
6. **Phase 7** - Docker optimization
7. **Phase 8** - CI/CD pipelines
8. **Phase 9** - Production README
9. **Phase 10** - System design documentation

## Development

### Build Single Module
```bash
mvn clean install -pl common
mvn clean install -pl payment-service
```

### Run Tests
```bash
mvn test
mvn verify
```

### Code Quality
```bash
# Format code
mvn spotless:apply

# Check for issues
mvn checkstyle:check
```

## Docker Commands

```bash
# Build all images
docker-compose build

# Start all services
docker-compose up -d

# Stop all services
docker-compose down

# View logs
docker-compose logs -f <service-name>

# Execute command in container
docker-compose exec postgresql psql -U postgres -d payment_db
```

## Troubleshooting

### Services not connecting to Kafka
- Verify Kafka is running: `docker-compose logs kafka`
- Check bootstrap servers: `kafka:9092`
- Verify network: `docker network ls`

### Database connection issues
- Verify PostgreSQL is running and healthy
- Check credentials in application.yml
- Connect directly: `psql -h localhost -U postgres`

### Redis connection issues
- Verify Redis is running: `docker-compose logs redis`
- Test connection: `redis-cli -h localhost`

## Performance Considerations

- **Kafka Partitioning** - Scale payment processing horizontally
- **Redis Replication** - High availability for idempotency cache
- **Database Indexing** - Optimize payment queries
- **Connection Pooling** - Hikari CP configuration
- **Circuit Breakers** - Resilience4j (Phase 5)

## Security Notes

- JWT tokens for service-to-service communication
- Spring Security configured (basic auth)
- PostgreSQL with strong passwords (update in production)
- Redis authentication (add in production)
- TLS for inter-service communication (Phase 7)

## Contributing

1. Create feature branch
2. Make changes
3. Run tests
4. Commit with clear messages
5. Push to GitHub
6. Create Pull Request

## License

Proprietary - AI-Powered Payment Orchestration Platform

## Contact

For questions or issues, please reach out to the development team.

---

**Status**: Phase 1 - Foundation Complete ✅
**Next**: Phase 2 - Payment Service Implementation
