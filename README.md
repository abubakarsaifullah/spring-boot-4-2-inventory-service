# Spring Boot 4.2 Features and a Tested 4.1 to 4.2 Upgrade Guide

A small inventory service upgraded from Spring Boot 4.1.3 to 4.2.0 on Java 21 that demonstrates new Spring Framework 7.1 and Boot 4.2 capabilities: the HTTP QUERY method, problem details for every unhandled exception, JdbcClient batch updates, and property placeholders in @DefaultValue.

Companion article: [Spring Boot 4.2 Features and a Tested 4.1 to 4.2 Upgrade Guide](https://www.abubakarsaifullah.com/blog/spring-boot-4-2-new-features-upgrade-guide)

## Architecture and flow

1. POST /api/stock/import validates a batch of stock levels and writes them with one JdbcClient batch upsert.
2. QUERY /api/stock carries structured search criteria in a JSON body instead of the URL.
3. GET /api/stock/{sku} returns stock per warehouse or an RFC 9457 problem detail.
4. A WebMvcConfigurer renders every unhandled exception as a problem detail without exposing its message.
5. Typed configuration properties default the import source to the application name through a @DefaultValue placeholder.
6. Actuator exposes health and http.server.requests metrics for runtime checks.

## Prerequisites

- JDK 21 (Spring Boot 4.2 supports Java 17 to 27)
- Maven 3.9 or newer
- curl 7.x or newer for the QUERY request

## Technology baseline

| Component | Version or choice |
| --- | --- |
| Java | 21 |
| Spring Boot | 4.2.0 |
| Spring Framework | 7.1.0 |
| Database | H2 2.5.252 (in memory) |
| Build | Maven |

## Environment variables

Copy the example file and export the values in your shell. Spring Boot does not automatically load a repository-root `.env` file.

```bash
cp .env.example .env
set -a
. ./.env
set +a
```

| Variable | Local default | Purpose |
| --- | --- | --- |


Never commit a populated `.env` file or real credentials.

## Build, test, and run

```bash
mvn clean verify
java -jar target/inventory-service-0.0.1-SNAPSHOT.jar
```

## Usage example

```bash
curl --fail-with-body \
  -H 'Content-Type: application/json' \
  -d '{"items":[{"sku":"BOLT-M8","warehouse":"LHR-1","quantity":120},{"sku":"NUT-M8","warehouse":"LHR-1","quantity":8}]}' \
  http://localhost:8080/api/stock/import

curl --fail-with-body -X QUERY \
  -H 'Content-Type: application/json' \
  -d '{"warehouse":"LHR-1","minQuantity":10}' \
  http://localhost:8080/api/stock

curl -i http://localhost:8080/api/stock/NOPE-1
curl --fail http://localhost:8080/actuator/health
```

## Testing

Run the complete Maven verification lifecycle:

```bash
mvn clean verify
```

The included tests focus on the deterministic boundaries described in the article. Provider-backed behaviour still requires valid model access and environment-specific integration testing.

## Troubleshooting

- A 405 with Allow: QUERY on /api/stock means the client sent GET or POST; send QUERY with a JSON body.
- If QUERY works locally but not through a gateway, the proxy or WAF is rejecting the method; allow it explicitly.
- If importSource contains ${...} as text, a @DefaultValue placeholder could not be resolved and had no fallback.
- An ERROR from ProblemDetailExceptionHandler is an unexpected exception; the client only received a generic 500.

## Security and production notes

- Replace in-memory H2 with a managed database and translate the MERGE upsert to the target dialect (for example INSERT ... ON CONFLICT on PostgreSQL).
- Authenticate the API and restrict Actuator exposure.
- Enable forwarded-header processing only behind a proxy that overwrites X-Forwarded-* headers.
- Remove spring-boot-properties-migrator once every configuration key is migrated; never ship it.
- Review dashboards and alerts that read the http.server.requests error tag after upgrading to Framework 7.1.

## Source synchronization

The Java, XML, YAML, SQL, JSON, and text source files in this folder are synchronized from the matching article code fences. The portfolio command `npm run sync:projects` regenerates them, and `npm run validate:projects` checks that article and repository source still match. Files such as this README, `.env.example`, and local Compose helpers are repository support files and are not presented as article snippets.
