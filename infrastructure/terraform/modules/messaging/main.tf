module "store" {
  source = "../storage"

  name         = "rabbitmq"
  namespace    = var.namespace
  image        = "rabbitmq:4.4-management-alpine"
  user         = 100
  port         = 5672
  memory       = "512Mi"
  data_path    = "/var/lib/rabbitmq"
  disk         = var.disk
  callers      = var.callers
  password_env = ["RABBITMQ_DEFAULT_PASS"]
  health       = ["rabbitmq-diagnostics", "-q", "check_port_connectivity"]

  env = {
    RABBITMQ_DEFAULT_USER = "freebyzone"
  }
}
