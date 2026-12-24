variable "name" {
  description = "Name of the store. Services use it as the host name."
  type        = string
}

variable "namespace" {
  description = "Namespace to run in."
  type        = string
}

variable "image" {
  description = "Container image."
  type        = string
}

variable "args" {
  description = "Arguments for the program in the image."
  type        = list(string)
  default     = null
}

variable "user" {
  description = "User id that the image runs with."
  type        = number
}

variable "port" {
  description = "Port that services connect to."
  type        = number
}

variable "env" {
  description = "Settings of the image."
  type        = map(string)
  default     = {}
}

variable "password_env" {
  description = "Settings that receive the created password."
  type        = list(string)
}

variable "health" {
  description = "Command that succeeds when the store is ready."
  type        = list(string)
}

variable "memory" {
  description = "Memory for the container."
  type        = string
}

variable "data_path" {
  description = "Folder to keep on a disk. Leave it empty when nothing has to be kept."
  type        = string
  default     = null
}

variable "disk" {
  description = "Size of the disk."
  type        = string
  default     = "1Gi"
}

variable "writable" {
  description = "Folders the program can write to. They are empty after a restart."
  type        = list(string)
  default     = ["/tmp"]
}

variable "callers" {
  description = "Services that may connect."
  type        = list(string)
}
