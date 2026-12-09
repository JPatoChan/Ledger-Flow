# Ledger-Flow

A financial transaction processing and reconciliation platform built with Spring Boot, PostgreSQL, and Spring Batch.

## Overview

Ledger-Flow processes financial transactions from multiple sources, detects discrepancies, and provides comprehensive reconciliation reports. It supports:

- Multi-account transaction processing with PostgreSQL
- Batch ingestion of internal transactions and external bank statements
- Duplicate detection and duplicate transaction handling
- Flexible reconciliation workflows
- RESTful APIs with Swagger UI documentation

## Technology Stack

- **Java 21**, Spring Boot 3.4.0, Spring Batch, Spring Data JPA
- **PostgreSQL 16.6**, Flyway migrations
- **Maven 3.9.9** with Maven Wrapper
- **JUnit 5**, H2 for testing
- **Swagger UI** (SpringDoc OpenAPI)

## Project Structure

```
com.ledgerflow/
├── account/           Account entities and repositories
├── transaction/       Transaction models and processing
├── batch/            Batch job configurations and processors
├── config/           Spring configuration
├── exception/        Exception handling
├── logging/          Logging utilities
├── shared/           Health endpoints and utilities
├── generator/        Synthetic data generation
└── web/              REST controllers
```

## Quick Start

### Prerequisites
- Java 21+
- Docker and Docker Compose

### Setup

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd Ledger-Flow
   ```

2. Start PostgreSQL:
   ```bash
   docker-compose up -d postgres
   ```

3. Build and run:
   ```bash
   ./mvnw clean install
   ./mvnw spring-boot:run
   ```

4. Access Swagger UI:
   ```
   http://localhost:8080/swagger-ui.html
   ```

### Configuration

Set environment variables in `docker-compose.yml` or `.env`:

```env
DB_HOST=localhost
DB_PORT=5432
DB_NAME=ledgerflow
DB_USER=ledgerflow
DB_PASSWORD=ledgerflow
```

## Running Tests

```bash
# Run all tests
./mvnw test

# Run with coverage
./mvnw test jacoco:report
```

## API Endpoints

### Health & Monitoring
- `GET /actuator/health` - Application health
- `GET /actuator/metrics` - Application metrics

### Synthetic Data
- `POST /api/generator/create-dataset` - Generate synthetic dataset

### Batch Processing
- `POST /api/batch/ingest` - Ingest transaction files
- `GET /api/batch/status/{jobId}` - Get job status
- `GET /api/transactions` - List imported transactions
- `GET /api/transactions/stats` - Ingestion statistics

## Development

### Build without tests:
```bash
./mvnw clean package -DskipTests
```

### Database access:
```bash
docker-compose exec postgres psql -U ledgerflow -d ledgerflow
```

### View logs:
```bash
docker-compose logs -f postgres
docker-compose logs -f
```

### Stop services:
```bash
docker-compose down -v
```

## Architecture

**Data Model**: Accounts, internal transactions, external bank statements, and reconciliation results.

**Batch Pipeline**: CSV reader → validator → deduplicate filter → JPA writer with error handling.

**Error Handling**: Global exception handler with structured error responses and trace ID correlation.

**Logging**: Structured logging with automatic trace ID propagation.

## License

MIT License - see LICENSE file for details.
