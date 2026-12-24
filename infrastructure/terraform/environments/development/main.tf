locals {
  deployment = "${path.module}/../../../../deployment"
  namespace  = kubernetes_manifest.namespace.manifest.metadata.name
  key_label  = { "freebyzone/key-revision" = tostring(var.key_revision) }
}

resource "kubernetes_manifest" "namespace" {
  manifest = yamldecode(file("${local.deployment}/kubernetes/local/namespace.yaml"))
}

module "security" {
  source = "../../modules/security"

  namespace    = local.namespace
  key_revision = var.key_revision
}

module "auth_db" {
  source = "../../modules/database"

  name      = "auth-db"
  database  = "freebyzone_auth"
  namespace = local.namespace
  callers   = ["auth-service"]
}

module "core_db" {
  source = "../../modules/database"

  name      = "core-db"
  database  = "freebyzone_core"
  namespace = local.namespace
  callers   = ["core-service"]
}

module "messaging" {
  source = "../../modules/messaging"

  namespace = local.namespace
  callers   = ["auth-service", "core-service"]
}

module "cache" {
  source = "../../modules/cache"

  namespace = local.namespace
  callers   = ["core-service"]
}

module "services" {
  source = "../../modules/kubernetes"

  namespace = local.namespace
  charts    = "${local.deployment}/helm"
  image_tag = var.image_tag

  services = {
    api-gateway = {
      podAnnotations = local.key_label
    }
    auth-service = {
      podAnnotations = local.key_label
      settings = {
        SMS_PROVIDER      = var.sms_provider
        FIRST_ADMIN_PHONE = var.first_admin_phone
      }
    }
    core-service = {
      podAnnotations = local.key_label
      settings       = var.core_settings
      config         = length(var.plans) == 0 ? null : { freebyzone = { plans = var.plans } }
    }
    web = {}
  }

  depends_on = [
    module.security,
    module.auth_db,
    module.core_db,
    module.messaging,
    module.cache,
  ]
}

module "networking" {
  source = "../../modules/networking"

  ingress_file = "${local.deployment}/kubernetes/local/ingress.yaml"
  service_type = var.traefik_service_type

  depends_on = [kubernetes_manifest.namespace]
}
