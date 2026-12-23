# What happens during a request

## Login

```mermaid
sequenceDiagram
    actor P as Person
    participant W as Website
    participant G as API gateway
    participant A as auth-service
    P->>W: Phone number and password
    W->>G: Login
    G->>A: Login
    A-->>W: Access token (10 minutes) and refresh token (30 days)
    W-->>P: Cookies that scripts can't read
    Note over P,W: 10 minutes later
    P->>W: Opens another page
    W->>G: Refresh token
    G->>A: Refresh token
    A-->>W: Two new tokens
    W-->>P: The page, without a new login
```

A refresh token works once. If an old one is used again, it may have been stolen, so the whole login ends.

## Claiming an offer

```mermaid
sequenceDiagram
    actor P as Person
    participant C as core-service
    participant R as Redis
    participant D as PostgreSQL
    participant Q as RabbitMQ
    P->>C: Claim
    C->>R: Too many tries? Already sold out?
    alt A direct slot is free
        C->>D: Save the claim and take one item
        C-->>P: Your code, or "Sold out"
    else All slots are busy, or the shop keeps the order
        C->>Q: Claim job
        C-->>P: Request received
        Q->>C: A worker takes the job
        C->>D: Save the claim and take one item
        P->>C: The website asks for the answer
        C-->>P: Your code, or "Sold out"
    end
```

Both paths use the same transaction:

```sql
INSERT INTO claims (offer_id, user_id, …) VALUES (…);
UPDATE offers SET remaining = remaining - 1 WHERE id = … AND remaining > 0;
```

- A unique key on offer and person stops a second claim.
- If no item is left, the update changes no row and the claim is undone.
- If too many jobs wait, people are asked to try again. The website does this by itself.

## Draws

1. People enter until the draw closes. Everyone has one entry.
2. After closing, the number of entries and a fingerprint of the list are published.
3. At the promised time, a random seed is created. It decides the order of the list. The first people win, and the next ones are on standby.
4. Winners confirm in time, or the prize goes to the next person on standby.

The seed is published too, so anyone who has the entry list can check the result.

## Using a code in the shop

1. The customer shows the QR code. Staff scan it.
2. core-service checks that the code belongs to this shop and is still valid.
3. Staff confirm, and the code is marked as used. It never works again.
