# Payments microservice

A small Spring Boot microservice that manages payments through a REST API.

## Stack
- Java 21
- Spring Boot 4.0.5
- Maven
- H2 embedded database (in-memory)

## Prerequisites
- JDK 21 (or use the Docker workflow)
- Docker (only if you want to run the containerised build)

## Build
```
./mvnw clean package
```
This compiles and produces `target/payments-1.0.0.jar`.

## Run locally
```
./mvnw spring-boot:run
```
or
```
java -jar target/payments-1.0.0.jar
```
The service listens on `http://localhost:8080`.

## Run in Docker
```
docker build -t payments .
docker run --rm -p 8080:8080 payments
```

## API overview

| Method | Path | Description                                 |
|---|---|---------------------------------------------|
| `POST` | `/payments` | Create a payment                            |
| `GET` | `/payments/{id}` | Get a payment by ID                         |
| `PUT` | `/payments/{id}` | Update a payment (only in `CREATED` status) |
| `DELETE` | `/payments/{id}` | Delete a payment (only in `CREATED` status) |
| `GET` | `/payments` | List all payments                           |
| `POST` | `/payments/{id}/complete` | Transition `CREATED` -> `COMPLETED`         |
| `POST` | `/payments/{id}/fail` | Transition `CREATED` -> `FAILED`            |

### Status codes
| Code | When |
|---|---|
| 200 | Successful read / update / transition |
| 201 | Successful create |
| 204 | Successful delete |
| 400 | Validation error or malformed request |
| 404 | Payment does not exist |
| 409 | Business-rule violation (mutating a finalised payment, invalid status transition) |

### Error response shape
```
{
  "timestamp": "2026-04-21T15:11:09.123Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": [
    { "field": "amount", "message": "amount must be greater than 0" }
  ]
}
```
`details` is present only for validation errors.

## Example requests for testing the API endpoints

Create a payment:
```
curl -sS -X POST http://localhost:8080/payments \
  -H 'Content-Type: application/json' \
  -d '{
        "amount": 1000000.00,
        "currency": "HUF",
        "debtorAccount": "HU123456789",
        "creditorAccount": "HU987654321"
      }'
```
Response:
```
{
  "id": "12345678-90ab-cdef-1234-567890abcdef",
  "amount": 1000000.00,
  "currency": "HUF",
  "debtorAccount": "HU123456789",
  "creditorAccount": "HU987654321",
  "status": "CREATED",
  "createdAt": "2026-04-21T15:11:09.123Z"
}
```

Get one:
```
curl -sS http://localhost:8080/payments/{id}
```

Update (only in `CREATED` status):
```
curl -sS -X PUT http://localhost:8080/payments/{id} \
  -H 'Content-Type: application/json' \
  -d '{
        "amount": 10000.00,
        "currency": "HUF",
        "debtorAccount": "HU123456789",
        "creditorAccount": "HU987654321"
      }'
```

List all:
```
curl -sS http://localhost:8080/payments
```

Status transitions:
```
curl -sS -X POST http://localhost:8080/payments/{id}/complete
curl -sS -X POST http://localhost:8080/payments/{id}/fail
```

Delete (only in `CREATED` status):
```
curl -sS -X DELETE http://localhost:8080/payments/{id} -w '%{http_code}\n'
```
