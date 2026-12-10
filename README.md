# SprintReview Journal

Private journal MVP with a static HTML/CSS/JavaScript frontend and a Spring Boot REST API. The backend uses Java 21, Maven, Spring Data JPA, and MySQL. Liquibase and authentication are intentionally deferred.

## Architecture at a glance

![SprintReview full-stack architecture](docs/backend-architecture.svg)

## Run with Docker

From the `SprintReview` project root:

```sh
docker compose up --build
```

Compose builds and starts three containers: the frontend, Spring Boot API, and MySQL database. Open the journal at [http://localhost:5500](http://localhost:5500). The API is available at `http://localhost:8080`; MySQL is exposed on port `3306`.

### Open Swagger UI

1. Start the containers with `docker compose up --build` from `SprintReview`.
2. Wait for the API container to finish starting.
3. Open [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) in your browser. You can try each endpoint from the page.

The raw OpenAPI document is at [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs).

To stop the services, press Ctrl+C, then run `docker compose down`. The database volume remains so entries survive a restart. To remove it too, use `docker compose down -v`.

## Run locally

For backend-only local development, start a MySQL server and create a database named `journal`, then set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` as needed. From `SprintReview/Backend`, run:

```sh
mvn spring-boot:run
```

## API

All endpoints use `/api/entries`. Request bodies for create and update:

```json
{
  "title": "A journal entry",
  "content": "Today I...",
  "hashtags": ["Travel", "Outdoors"]
}
```

| Method | Path | Result |
| --- | --- | --- |
| `POST` | `/api/entries` | Creates an entry (`201 Created`) |
| `GET` | `/api/entries` | Lists all entries |
| `GET` | `/api/entries/{id}` | Gets one entry |
| `PUT` | `/api/entries/{id}` | Replaces its title and content |
| `DELETE` | `/api/entries/{id}` | Deletes it (`204 No Content`) |

An entry response includes `id`, `title`, `content`, `createdAt`, `updatedAt`, and `hashtags`. Missing IDs return `404`; blank titles or content are rejected.

Hashtags are reusable records. Entry requests may omit `hashtags` or provide an array of names. Names are stored without `#`, normalized to a capitalized form, and reused across entries. Repeating the same tag on one entry does not create a duplicate.

## Hashtag API

All hashtag endpoints use `/api/hashtags`. Create and update request bodies:

```json
{
  "name": "Travel"
}
```

| Method | Path | Result |
| --- | --- | --- |
| `POST` | `/api/hashtags` | Creates a hashtag (`201 Created`); duplicate names return `409 Conflict` |
| `GET` | `/api/hashtags` | Lists saved hashtags |
| `GET` | `/api/hashtags/{id}` | Gets one hashtag |
| `PUT` | `/api/hashtags/{id}` | Renames a hashtag |
| `DELETE` | `/api/hashtags/{id}` | Deletes the hashtag and unlinks it from entries (`204 No Content`) |

Hashtag names are case-insensitively unique and capitalized (for example, `travel` becomes `Travel`). The `#` symbol is not stored. Deleting an entry leaves its hashtags available for reuse; deleting a hashtag removes its links from entries.

Authentication is not implemented yet, so these endpoints do not enforce private access. Keep the service on a trusted local network until login is added.
