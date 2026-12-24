variable "namespace" {
  description = "Namespace to run in."
  type        = string
}

variable "charts" {
  description = "Folder with one Helm chart for each service."
  type        = string
}

variable "image_tag" {
  description = "Tag of the service images."
  type        = string
}

variable "services" {
  description = "Services to run, each with the chart values to change."
  type        = any
}
