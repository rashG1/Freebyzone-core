output "site" {
  description = "Address of the website."
  value       = "http://${module.networking.host}"
}
