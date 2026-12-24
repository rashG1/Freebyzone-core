variable "namespace" {
  description = "Namespace to run in."
  type        = string
}

variable "key_revision" {
  description = "Raise this number to create new token keys."
  type        = number
}
