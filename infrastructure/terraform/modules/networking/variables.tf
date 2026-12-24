variable "ingress_file" {
  description = "Kubernetes file with the address of the website."
  type        = string
}

variable "service_type" {
  description = "How Traefik is reached: LoadBalancer, NodePort or ClusterIP."
  type        = string
}
