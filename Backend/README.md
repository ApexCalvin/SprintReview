# Journal API

Small Spring Boot REST API for creating and managing journal entries. It uses Java 21, Maven, Spring Data JPA, and MySQL. Liquibase and authentication are intentionally deferred.

## Run with Docker

From the `SprintReview/Backend` directory:

```sh
docker compose up --build
```

The API listens at `http://localhost:8080`; MySQL is exposed on port `3306`.

### Open Swagger UI

1. Start the containers with `docker compose up --build` from `SprintReview/Backend`.
2. Wait for the API container to finish starting.
3. Open [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) in your browser. You can try each endpoint from the page.

The raw OpenAPI document is at [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs).

To stop the services, press Ctrl+C, then run `docker compose down`. The database volume remains so entries survive a restart. To remove it too, use `docker compose down -v`.

## Run locally

Start a MySQL server and create a database named `journal`, then set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` as needed. From `SprintReview/Backend`, run:

```sh
mvn spring-boot:run
```

## API

All endpoints use `/api/entries`. Request bodies for create and update:

```json
{
  "title": "A journal entry",
  "content": "Today I..."
}
```

| Method | Path | Result |
| --- | --- | --- |
| `POST` | `/api/entries` | Creates an entry (`201 Created`) |
| `GET` | `/api/entries` | Lists all entries |
| `GET` | `/api/entries/{id}` | Gets one entry |
| `PUT` | `/api/entries/{id}` | Replaces its title and content |
| `DELETE` | `/api/entries/{id}` | Deletes it (`204 No Content`) |

An entry response includes `id`, `title`, `content`, `createdAt`, and `updatedAt`. Missing IDs return `404`; blank titles or content are rejected.

Authentication is not implemented yet, so these endpoints do not enforce private access. Keep the service on a trusted local network until login is added.
