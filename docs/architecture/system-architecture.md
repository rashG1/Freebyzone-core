# System architecture

![People open the website through Traefik. The website calls the API gateway, which sends requests to auth-service and core-service.](architecture.svg)

| Part | Technology | Job |
|---|---|---|
| Entrance | Traefik | Receives all requests from outside. It can reach only the website. |
| Website | Next.js | Pages for customers, shops and admins. Keeps the login in cookies that scripts can't read. |
| API gateway | Spring Cloud Gateway | Checks every token and sends the request to the right service |
| auth-service | Spring Boot | Accounts, phone checks, logins and roles |
| core-service | Spring Boot | Shops, rooms, plans, offers, claims, draws and redemptions |
| Databases | PostgreSQL | One for each service. They always make the final decision. |
| Messages | RabbitMQ | Claim jobs during a rush, and events between the services |
| Cache | Redis | Public pages for a few seconds, limits for each person, and sold-out offers |

## Why it is built this way

- **One core-service instead of many small ones.** Taking an item and saving the claim must happen in one database transaction. Splitting them would make overselling much harder to prevent.
- **RabbitMQ for rushes.** Only a few claims use the database at the same time. The others wait as jobs, so web requests never pile up.
- **Redis can fail.** Pages get slower and the limits per minute pause, but nobody can claim twice and nothing is oversold. PostgreSQL enforces those rules.
- **Tokens are signed and encrypted.** Browsers and other people can't read or change them. Inside the cluster, each service checks the signature again.
- **Settings live outside the code.** Limits, plans and addresses come from Helm and Terraform.

Read more: [services](microservices.md), [what happens during a request](request-flow.md), [deployment](../deployment/deployment-guide.md).

Icons: [Devicon](https://github.com/devicons/devicon), MIT license.
