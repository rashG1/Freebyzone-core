locals {
  selector = {
    "app.kubernetes.io/name" = var.name
  }
  labels = merge(local.selector, {
    "app.kubernetes.io/part-of"    = "freebyzone"
    "app.kubernetes.io/managed-by" = "Terraform"
  })
}

ephemeral "random_password" "password" {
  length  = 32
  special = false
}

resource "kubernetes_secret_v1" "password" {
  metadata {
    name      = var.name
    namespace = var.namespace
    labels    = local.labels
  }

  data_wo = {
    password = ephemeral.random_password.password.result
  }
  data_wo_revision = 1
}

resource "kubernetes_stateful_set_v1" "store" {
  metadata {
    name      = var.name
    namespace = var.namespace
    labels    = local.labels
  }

  spec {
    service_name = var.name
    replicas     = 1

    selector {
      match_labels = local.selector
    }

    template {
      metadata {
        labels = local.labels
      }

      spec {
        automount_service_account_token = false
        enable_service_links            = false

        security_context {
          run_as_non_root        = true
          run_as_user            = var.user
          fs_group               = var.user
          fs_group_change_policy = "OnRootMismatch"

          seccomp_profile {
            type = "RuntimeDefault"
          }
        }

        container {
          name  = var.name
          image = var.image
          args  = var.args

          security_context {
            allow_privilege_escalation = false
            read_only_root_filesystem  = true
            run_as_non_root            = true

            capabilities {
              drop = ["ALL"]
            }
          }

          port {
            name           = "main"
            container_port = var.port
          }

          dynamic "env" {
            for_each = var.password_env

            content {
              name = env.value

              value_from {
                secret_key_ref {
                  name = kubernetes_secret_v1.password.metadata[0].name
                  key  = "password"
                }
              }
            }
          }

          dynamic "env" {
            for_each = var.env

            content {
              name  = env.key
              value = env.value
            }
          }

          startup_probe {
            period_seconds    = 5
            timeout_seconds   = 10
            failure_threshold = 36

            exec {
              command = var.health
            }
          }

          readiness_probe {
            period_seconds  = 10
            timeout_seconds = 10

            exec {
              command = var.health
            }
          }

          liveness_probe {
            period_seconds    = 30
            timeout_seconds   = 10
            failure_threshold = 5

            exec {
              command = var.health
            }
          }

          resources {
            requests = {
              cpu    = "50m"
              memory = var.memory
            }
            limits = {
              memory = var.memory
            }
          }

          dynamic "volume_mount" {
            for_each = var.data_path == null ? [] : [var.data_path]

            content {
              name       = "data"
              mount_path = volume_mount.value
            }
          }

          dynamic "volume_mount" {
            for_each = var.writable

            content {
              name       = "writable-${volume_mount.key}"
              mount_path = volume_mount.value
            }
          }
        }

        dynamic "volume" {
          for_each = var.writable

          content {
            name = "writable-${volume.key}"

            empty_dir {}
          }
        }
      }
    }

    dynamic "volume_claim_template" {
      for_each = var.data_path == null ? [] : [var.disk]

      content {
        metadata {
          name = "data"
        }

        spec {
          access_modes = ["ReadWriteOnce"]

          resources {
            requests = {
              storage = volume_claim_template.value
            }
          }
        }
      }
    }
  }

  timeouts {
    create = "5m"
    update = "5m"
  }
}

resource "kubernetes_service_v1" "store" {
  metadata {
    name      = var.name
    namespace = var.namespace
    labels    = local.labels
  }

  spec {
    selector = local.selector

    port {
      name        = "main"
      port        = var.port
      target_port = "main"
    }
  }
}

resource "kubernetes_network_policy_v1" "store" {
  metadata {
    name      = var.name
    namespace = var.namespace
    labels    = local.labels
  }

  spec {
    policy_types = ["Ingress"]

    pod_selector {
      match_labels = local.selector
    }

    ingress {
      ports {
        port = "main"
      }

      dynamic "from" {
        for_each = var.callers

        content {
          pod_selector {
            match_labels = {
              "app.kubernetes.io/name" = from.value
            }
          }
        }
      }
    }
  }
}
