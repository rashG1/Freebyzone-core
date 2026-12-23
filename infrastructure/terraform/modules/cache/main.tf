module "store" {
  source = "../storage"

  name         = "redis"
  namespace    = var.namespace
  image        = "redis:8.12-alpine"
  user         = 999
  port         = 6379
  memory       = "192Mi"
  callers      = var.callers
  password_env = ["REDIS_PASSWORD", "REDISCLI_AUTH"]
  health       = ["sh", "-c", "redis-cli ping | grep -q PONG"]

  args = [
    "redis-server",
    "--requirepass", "$(REDIS_PASSWORD)",
    "--maxmemory", "128mb",
    "--maxmemory-policy", "allkeys-lru",
    "--save", "",
  ]
}
