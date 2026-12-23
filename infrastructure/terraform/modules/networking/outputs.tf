output "host" {
  description = "Host name of the website."
  value       = kubernetes_manifest.ingress.manifest.spec.rules[0].host
}
