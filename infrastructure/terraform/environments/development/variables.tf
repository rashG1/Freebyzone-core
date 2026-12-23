variable "kube_config" {
  description = "File with the address and login of the cluster."
  type        = string
  default     = "~/.kube/config"
}

variable "kube_context" {
  description = "Cluster to use from that file."
  type        = string
  default     = "docker-desktop"
}

variable "traefik_service_type" {
  description = "LoadBalancer for Docker Desktop. NodePort for a cluster without load balancers."
  type        = string
  default     = "LoadBalancer"
}

variable "image_tag" {
  description = "Tag of the service images."
  type        = string
  default     = "dev"
}

variable "key_revision" {
  description = "Raise this number to create new token keys."
  type        = number
  default     = 1
}

variable "sms_provider" {
  description = "Where SMS codes go. log writes them to the auth-service log."
  type        = string
  default     = "log"
}

variable "first_admin_phone" {
  description = "Phone number of the account that becomes the first admin."
  type        = string
  default     = ""
}

variable "core_settings" {
  description = "Settings of core-service to change, for example CLAIM_JOB_WORKERS."
  type        = map(string)
  default     = {}
}

variable "plans" {
  description = "Limits of the plans to change, for example free = { live-offers = 3 }."
  type        = any
  default     = {}
}
