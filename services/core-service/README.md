# core-service

Shops, rooms, offers, claims, draws and redemptions. It has its own database, `freebyzone_core`.

These parts stay in one service because taking an item and saving the claim must happen in one database transaction. That is what prevents overselling.

## How claims survive a rush

| Mode | Used for | What happens |
|---|---|---|
| Direct | Open and instant offers | The claim is saved at once. When all direct slots are busy, it becomes a RabbitMQ job, and workers save it. |
| Ordered | Instant offers with "keep the order" | Every claim is a job. One worker for each offer keeps the order. |
| Draw | Few items, many people | A tap saves an entry. Winners are picked after closing. |

- Redis answers repeated questions and limits how often one person can try. PostgreSQL always decides.
- `UNIQUE (offer_id, user_id)` stops a second claim, and `remaining > 0` in the update stops overselling.
- Events for other services are saved in the same transaction and sent to RabbitMQ afterwards, so none get lost.

## Plans

The limits are in [`plans.yml`](src/main/resources/plans.yml). Change them without a new build:

- On your computer: put an `application.yml` with the new values in a `config` folder next to the service.
- In Kubernetes: set `plans` in `terraform.tfvars`.

## Settings

On your computer, the service also reads `deployment/docker/.env`. That is where the three passwords in the table come from.

| Name | Default | Meaning |
|---|---|---|
| `SERVER_PORT` | `8082` | Port |
| `CORE_DB_URL` | `jdbc:postgresql://localhost:5432/freebyzone_core` | Database |
| `CORE_DB_USER`, `CORE_DB_PASSWORD` | `fzc`, `POSTGRES_PASSWORD` | Database login |
| `CORE_DB_POOL_SIZE` | `20` | Database connections. Must be larger than direct slots + job workers + ordered queues. |
| `CORE_RABBIT_HOST`, `CORE_RABBIT_PORT` | `localhost`, `5672` | RabbitMQ |
| `CORE_RABBIT_USER`, `CORE_RABBIT_PASSWORD` | `fzc`, `RABBITMQ_PASSWORD` | RabbitMQ login |
| `CORE_REDIS_HOST`, `CORE_REDIS_PORT`, `CORE_REDIS_PASSWORD` | `localhost`, `6379`, `REDIS_PASSWORD` | Redis |
| `JWT_SIGNING_PUBLIC_KEY` | `file:./keys/signing-public.pem` | Checks who made a token |
| `CLAIM_DIRECT_SLOTS` | `8` | Claims saved at the same time without a job |
| `CLAIM_JOB_WORKERS` | `3` | Workers for extra claims |
| `CLAIM_ORDERED_QUEUES` | `4` | Queues for ordered offers |
| `CLAIM_WAITING_JOBS` | `100000` | Jobs that may wait before people are asked to try again |
| `CLAIMS_PER_MINUTE`, `REDEMPTIONS_PER_MINUTE` | `30`, `60` | Limits for one person |
| `PAGE_CACHE_TIME` | `5s` | How long public pages stay in Redis |
| `ROOMS_PER_SHOP` | `3` | Rooms one shop can have |
| `DRAW_WINNER_CONFIRMS` | `24h` | Time a winner has to confirm |

All other settings are in [`application.yml`](src/main/resources/application.yml).

## Test it

Docker must be running. The tests start their own PostgreSQL, RabbitMQ and Redis.

```bash
./mvnw -f services/core-service/pom.xml test
```
