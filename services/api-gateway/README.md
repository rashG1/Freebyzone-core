# API gateway

The only entrance to the backend. It checks the login token and sends each request to the right service.

| Path | Goes to |
|---|---|
| `/api/auth/**` | auth-service |
| `/api/plans`, `/api/shops/**`, `/api/rooms/**`, `/api/images/**`, `/api/offers/**`, `/api/claims/**`, `/api/redemptions/**`, `/api/admin/**` | core-service |

- The browser sends an encrypted token (JWE). The gateway decrypts it and passes on only the signed token (JWT) inside.
- Everyone can read offers, shops, rooms, pictures and plans. Everything else needs a login.
- Every request gets an `X-Correlation-Id`, so one request can be followed through all logs.

## Settings

| Name | Default | Meaning |
|---|---|---|
| `SERVER_PORT` | `8080` | Port |
| `AUTH_SERVICE_URL` | `http://localhost:8081` | Address of auth-service |
| `CORE_SERVICE_URL` | `http://localhost:8082` | Address of core-service |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000` | Websites that may call the gateway from a browser |
| `JWT_SIGNING_PUBLIC_KEY` | `file:./keys/signing-public.pem` | Checks who made a token |
| `JWE_PRIVATE_KEY` | `file:./keys/encryption-private.pem` | Opens tokens |
| `TOKEN_ISSUER`, `TOKEN_AUDIENCE` | `freebyzone-auth`, `freebyzone-api` | Must match auth-service |
| `GATEWAY_CONNECT_TIMEOUT`, `GATEWAY_READ_TIMEOUT` | `2s`, `10s` | How long to wait for a service |

## Test it

```bash
./mvnw -f services/api-gateway/pom.xml test
```
