variable "namespace" {
  description = "Namespace to run in."
  type        = string
}

variable "disk" {
  description = "Size of the disk."
  type        = string
  default     = "1Gi"
}

variable "callers" {
  description = "Services that may connect."
  type        = list(string)
}
