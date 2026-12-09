# Ledger-Flow

Ledger-Flow is a backend MVP for processing **synthetic** financial transactions. It demonstrates Java 21, Spring Boot, Spring Batch, Spring Data JPA, PostgreSQL and Flyway with chunked CSV ingestion. It is not a production financial system.

## What works today

- A seeded, streaming generator produces repeatable CSV datasets, including 100,000 or more records.
- A Spring Batch job validates records, commits chunks, skips malformed records within a configurable limit, and stores job/step history and restart checkpoints in PostgreSQL.
- Transaction UUIDs are unique. PostgreSQL `ON CONFLICT DO NOTHING` makes repeated imports idempotent, including duplicates in a single file. The first record wins; a conflicting payload is not compared or reported.
- Read-only transaction and recent batch history APIs, JSON console logs, Flyway migrations, OpenAPI, unit tests and PostgreSQL Testcontainers integration tests.

**Not implemented yet:** bank-statement ingestion and reconciliation, discrepancy and anomaly detection, financial reports, scheduled launches, configurable retries, an upload/launch API, detailed rejected-record storage, and the React/TypeScript dashboard. Batch history shows read, write and skip counts; write counts are attempted writes, not a count of newly inserted rows. Consult Batch metadata and logs for failure details.

## Requirements

Java 21, Maven 3.9+, Docker and Docker Compose. Use synthetic data only. The API has no authentication or authorization: keep it on a trusted local machine and do not expose it or use real financial data.

## Local setup

Choose a local database password and keep it out of source control. Compose uses a persistent volume: changing the password later does not change the password already initialized in that volume.

```sh
export DB_PASSWORD='<choose-a-local-password>'
mkdir -p data
docker compose up -d --build
```

The app is at `http://localhost:8080`, with Swagger UI at `/swagger-ui/index.html` and the OpenAPI document at `/v3/api-docs`. PostgreSQL and the app bind to localhost. To stop the services run `docker compose down`; add `-v` only when you want to delete all local database data.

Alternatively, run just the database (`docker compose up -d db`) and start the application locally with `mvn spring-boot:run`. Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` for other databases. Flyway initializes both the Spring Batch metadata tables and the transaction table; Hibernate validates the schema on startup.

## Generate and import data

```sh
mvn -B -DskipTests compile
java -cp target/classes com.ledgerflow.generator.SyntheticDataGenerator data/transactions.csv 100000 42
docker compose run --rm app --spring.main.web-application-type=none \
  --spring.batch.job.enabled=true inputFile=/data/transactions.csv run.id=1
```

The arguments are output path, non-negative record count, and random seed. The generator streams the output and overwrites the specified file. With the local application rather than Compose, run:

```sh
mvn -B package
java -jar target/ledger-flow-0.0.1-SNAPSHOT.jar --spring.main.web-application-type=none \
  --spring.batch.job.enabled=true inputFile="$(pwd)/data/transactions.csv" run.id=1
```

The CSV header must be exactly `id,account_id,booked_on,amount,currency`, followed by one record per line: UUID, non-empty account ID (at most 64 characters), ISO date, decimal amount (up to 17 integer and 2 fractional digits), and three uppercase currency letters. Quoted CSV fields are supported but multiline fields are not. Amounts are represented as `BigDecimal`, without rounding. Invalid records are skipped up to `BATCH_SKIP_LIMIT` (default 1000); a missing file, incorrect header, database error or exceeded limit fails the job. Set `BATCH_CHUNK_SIZE` to change the default of 500.

Spring Batch identifies an instance by its job parameters. Restart a **failed** job using exactly the same arguments and the same unchanged input file; committed chunks are not replayed. A completed instance cannot be restarted: change `run.id` to intentionally execute another instance. Keep the input file immutable and available at the same path until the job finishes or is restarted. The job does not verify a file checksum. A hard-killed process can leave an execution marked `STARTED`; operator recovery of stale metadata is not automated in this MVP. Do not run imports concurrently against the same file/instance.

## API

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/api/transactions?page=0&size=50` | Paginated transactions; size 1–200 |
| GET | `/api/transactions/{id}` | Transaction by UUID |
| GET | `/api/batch/executions` | Executions for up to 20 recent import instances |

For example: `curl 'http://localhost:8080/api/transactions?size=5'`.

## Tests and design notes

Run `mvn -B verify` with Docker running. Unit tests cover parsing and deterministic generation. Integration tests use Testcontainers PostgreSQL to exercise migrations, duplicate handling, malformed input, restart checkpoints and API validation; they are skipped if Docker is unavailable. CI checks Docker availability first so those tests are expected to run.

The application separates CSV parsing, persistence, HTTP and batch configuration. JDBC batching and a unique primary key provide an atomic duplicate decision per record; Spring Batch commits the writer and checkpoint in the same chunk transaction. `NUMERIC(19,2)` avoids floating-point money errors. The Batch schema migration comes from Spring Batch 5.2.4 and must be reviewed when upgrading Batch. This MVP deliberately uses a local file and CLI job launch instead of exposing arbitrary server file paths over HTTP. It has no record-level rejection table, payload conflict detection, authentication, rate limiting, encryption configuration, or operational controls needed for production.

## Roadmap

1. Persist rejected record diagnostics and duplicate-payload conflicts; add retries, scheduling, controlled job launch and recovery operations.
2. Ingest synthetic bank statements, reconcile by stable identifiers and amount, and persist unmatched items and discrepancies.
3. Add configurable anomaly rules, financial reporting and secured APIs.
4. Build a React/TypeScript dashboard for transaction volume, reconciliation rates, discrepancies, alerts and batch history.
