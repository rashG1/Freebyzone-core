variable "namespace" {
  description = "Namespace to run in."
  type        = string
}

variable "callers" {
  description = "Services that may connect."
  type        = list(string)
}
