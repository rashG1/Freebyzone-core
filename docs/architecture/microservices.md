# Services

| | auth-service | core-service |
|---|---|---|
| Owns | People, passwords, phone codes, logins, roles | Shops, rooms, pictures, offers, claims, draws |
| Database | `freebyzone_auth` | `freebyzone_core` |
| Tables | `users`, `user_roles`, `phone_codes`, `login_sessions`, `admin_actions`, `outbox` | `shops`, `rooms`, `images`, `offers`, `claims`, `admin_actions`, `outbox` |
| Uses | PostgreSQL, RabbitMQ | PostgreSQL, RabbitMQ, Redis |

A service never reads the database of another service. core-service knows people only by the user id in their token.

## Events between the services

| Event | Sent by | What happens |
|---|---|---|
| `shop.approved` | core-service | auth-service gives the owner the `SHOP_OWNER` role |
| `shop.removed` | core-service | auth-service takes the role away |
| `user.deleted` | auth-service | core-service closes the person's shop and cancels their claims |

An event is first saved in the `outbox` table, in the same transaction as the change itself. A sender then passes it to RabbitMQ and waits for the confirmation. If RabbitMQ is down, the event is sent later.

## Who may do what

| Role | May |
|---|---|
| Guest | See offers, shops, rooms and plans |
| `CUSTOMER` | Claim offers, enter draws, register a shop |
| `SHOP_OWNER` | Run the shop, its rooms and offers, and scan codes |
| `SHOP_STAFF` | Planned for people who work in a shop |
| `ADMIN` | Review shops and rooms, remove offers, suspend or delete people |

core-service also checks the owner of each shop, room and offer, so a shop can never change something of another shop.

## Planned

- **Notifications.** A separate service can listen to the same events later.
- **Billing.** Plans have limits but no prices yet.
