locals {
  user = "freebyzone"
}

module "store" {
  source = "../storage"

  name         = var.name
  namespace    = var.namespace
  image        = "postgres:17-alpine"
  user         = 70
  port         = 5432
  memory       = "256Mi"
  data_path    = "/var/lib/postgresql/data"
  disk         = var.disk
  writable     = ["/tmp", "/var/run/postgresql"]
  callers      = var.callers
  password_env = ["POSTGRES_PASSWORD"]
  health       = ["pg_isready", "-h", "127.0.0.1", "-U", local.user, "-d", var.database]

  env = {
    POSTGRES_DB   = var.database
    POSTGRES_USER = local.user
    PGDATA        = "/var/lib/postgresql/data/pgdata"
  }
}
