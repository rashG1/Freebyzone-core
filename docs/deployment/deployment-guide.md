# Deployment guide

There are three ways to run FreebyZone.

| Way | Use it for | Needs |
|---|---|---|
| [Development](#development) | Writing code | Docker, Java 21, Node 22.12 or newer |
| [Docker Compose](#docker-compose) | Trying the whole system on one computer | Docker |
| [Kubernetes](#kubernetes) | Running it the way a real cluster does | Docker, a Kubernetes cluster, Terraform 1.11 or newer |

Run all commands in the main folder of the project.

## Keys and passwords

Do this once.

1. Create the token keys. On Windows, use Git Bash:

   ```bash
   sh deployment/docker/create-keys.sh
   ```

   The script never replaces keys that already exist.

2. Create the settings file and fill in the three passwords:

   ```bash
   cp deployment/docker/.env.example deployment/docker/.env
   ```

Git ignores the keys and `.env`.

## Development

Docker runs PostgreSQL, RabbitMQ and Redis. The services run in IntelliJ, and the website runs with Node.

```bash
docker compose -f deployment/docker/docker-compose.dev.yml up -d --wait
```

Set `SMS_PROVIDER=screen` in `.env` to see the SMS code on the Join page. Then start these three in IntelliJ, each with its own folder as the working directory:

- `AuthApplication`
- `CoreApplication`
- `ApiGatewayApplication`

They read the passwords from `.env`. Or use a terminal for each one:

```bash
./mvnw -f services/auth-service/pom.xml spring-boot:run
./mvnw -f services/core-service/pom.xml spring-boot:run
./mvnw -f services/api-gateway/pom.xml spring-boot:run
```

Then start the website:

```bash
cd frontend/web
cp .env.example .env.local
npm ci
npm run dev
```

Open http://localhost:3000. The RabbitMQ page is at http://localhost:15672.

**First admin:** join on the website, set `FIRST_ADMIN_PHONE` in `.env` to that number, and start auth-service again. Remove the setting afterwards.

## Docker Compose

```bash
docker compose -f deployment/docker/docker-compose.yml up -d --build --wait
```

Open http://localhost:3000. Only the website is reachable from outside the containers.

- The code for joining is in the log: `docker compose -f deployment/docker/docker-compose.yml logs auth-service`.
- For the first admin, set `FIRST_ADMIN_PHONE` in `.env` and run the command above again.
- To try the system without keeping any data, add `-f deployment/docker/docker-compose.test.yml` after the first file.
- On Linux, run `chmod a+r services/*/keys/*.pem` first, because the containers run as another user.

## Kubernetes

| Tool | Job | Folder |
|---|---|---|
| Docker | Packs each service into an image | `services/*/Dockerfile`, `frontend/web/Dockerfile` |
| Helm | Describes how a service runs: settings, health checks, limits, scaling | `deployment/helm` |
| Kubernetes files | The namespace and the address of the website | `deployment/kubernetes/local` |
| Terraform | Creates everything in the right order, with keys and passwords | `infrastructure/terraform` |

### Start it

1. Turn on Kubernetes in Docker Desktop. Give Docker at least 6 GB of memory. If your computer has less, the **Deployment** workflow on GitHub runs the same steps for you.
2. Build the images:

   ```bash
   docker compose -f deployment/docker/docker-compose.yml build
   ```

3. Create everything:

   ```bash
   cd infrastructure/terraform/environments/development
   terraform init
   terraform apply
   ```

4. Open http://freebyzone.localhost.

The code for joining is in the log: `kubectl -n freebyzone logs deploy/auth-service`.

### What runs there

- Four services: `web`, `api-gateway`, `auth-service` and `core-service`.
- One PostgreSQL server for each of the two databases, one RabbitMQ and one Redis.
- Traefik, which receives all requests and sends them to `web`.

Safety rules that are already set:

- Containers run without root rights, with a read-only disk.
- Each part accepts connections only from the parts that need it. For example, only `core-service` can open its database.
- Terraform creates the keys and passwords and stores them only in Kubernetes. They are not in the Terraform state.

### Change something

Copy `terraform.tfvars.example` to `terraform.tfvars`, change the values, and run `terraform apply` again. Only the parts that changed are restarted.

```hcl
plans = {
  free = {
    live-offers = 3
  }
}

core_settings = {
  CLAIM_JOB_WORKERS = "5"
}
```

| Setting | Meaning |
|---|---|
| `kube_context` | Cluster to use |
| `image_tag` | Version of the images |
| `plans` | Limits of the plans. The names are the ones in [`plans.yml`](../../services/core-service/src/main/resources/plans.yml). |
| `core_settings` | Any setting from the [core-service README](../../services/core-service/README.md) |
| `first_admin_phone` | Account that becomes the first admin |
| `key_revision` | Raise it by 1 to replace the token keys |
| `traefik_service_type` | `NodePort` for clusters without load balancers |

More instances of a service: set `replicas`, or `autoscaling.enabled`, in its `values.yaml`. Autoscaling needs the Kubernetes metrics server.

### Remove it

`terraform destroy` removes everything, **including all accounts, shops and offers**.

## Checks on GitHub

| Workflow | What it does |
|---|---|
| API gateway, Auth service, Core service | Runs the tests and builds the image |
| Website | Runs lint, types, tests and a security check, and builds the image |
| Deployment | Checks Terraform and Helm, starts everything with Docker Compose, then installs it in a new Kubernetes cluster and opens the website |

## Before real customers

These parts are not ready yet, so `environments/production` is still empty:

- **SMS company.** Codes are only written to a log. auth-service refuses to start without a provider.
- **Cloud and domain.** The website needs a real address with HTTPS.
- **Database backups.** Use a managed PostgreSQL, RabbitMQ and Redis instead of the ones in the cluster.
- **Image registry.** The cluster needs a place to download the images from.
