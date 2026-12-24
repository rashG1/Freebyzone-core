variable "name" {
  description = "Name of the PostgreSQL server. Services use it as the host name."
  type        = string
}

variable "database" {
  description = "Name of the database to create."
  type        = string
}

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
