# auth-service

Accounts, phone checks, logins and tokens. It has its own database, `freebyzone_auth`.

- Passwords are stored as Argon2 hashes.
- An access token lives 10 minutes. It is signed (JWT) and then encrypted (JWE).
- A refresh token works once and is replaced each time. If an old one is used again, the whole session ends.
- When core-service approves a shop, it sends an event through RabbitMQ, and the owner gets the `SHOP_OWNER` role here.
- When an admin deletes a user, core-service hears about it the same way.

## Settings

On your computer, the service also reads `deployment/docker/.env`. That is where `POSTGRES_PASSWORD` and `RABBITMQ_PASSWORD` come from.

| Name | Default | Meaning |
|---|---|---|
| `SERVER_PORT` | `8081` | Port |
| `AUTH_DB_URL` | `jdbc:postgresql://localhost:5432/freebyzone_auth` | Database |
| `AUTH_DB_USER`, `AUTH_DB_PASSWORD` | `fzc`, `POSTGRES_PASSWORD` | Database login |
| `AUTH_DB_POOL_SIZE` | `10` | Database connections |
| `AUTH_RABBIT_HOST`, `AUTH_RABBIT_PORT` | `localhost`, `5672` | RabbitMQ |
| `AUTH_RABBIT_USER`, `AUTH_RABBIT_PASSWORD` | `fzc`, `RABBITMQ_PASSWORD` | RabbitMQ login |
| `JWT_SIGNING_PRIVATE_KEY` | `file:./keys/signing-private.pem` | Signs tokens |
| `JWE_PUBLIC_KEY` | `file:./keys/encryption-public.pem` | Encrypts tokens |
| `ACCESS_TOKEN_TTL`, `SESSION_TTL` | `10m`, `30d` | How long a token and a login last |
| `SMS_PROVIDER` | `none` | `log` writes codes to the log, `screen` returns them to the Join page. Use both only on your own computer. |
| `FIRST_ADMIN_PHONE` | empty | Join with this number, then start the service again with this setting to become the first admin |

The service doesn't start with `SMS_PROVIDER=none`, because no real SMS company is connected yet.

## Test it

Docker must be running. The tests start their own PostgreSQL and RabbitMQ.

```bash
./mvnw -f services/auth-service/pom.xml test
```
