# Freebyzone Core Backend Structure

Professional Spring Boot backend package layout for `org.freebyzone.fzc`.

```text
src/main/java/org/freebyzone/fzc
├── advice
├── common
├── config
├── controller
├── dto
│   ├── request
│   └── response
├── entity
├── exception
├── mapper
├── repository
├── security
├── service
│   └── impl
├── util
└── validation
```

Package intent:

- `controller` handles HTTP endpoints.
- `service` contains business logic.
- `repository` talks to persistence.
- `entity` holds JPA models.
- `dto` defines API request/response contracts.
- `mapper` converts between entities and DTOs.
- `exception` and `advice` centralize error handling.
- `config`, `security`, `validation`, and `util` host cross-cutting concerns.
