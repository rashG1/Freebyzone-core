resource "helm_release" "service" {
  for_each = var.services

  name              = each.key
  namespace         = var.namespace
  chart             = "${var.charts}/${each.key}"
  dependency_update = true
  max_history       = 5
  timeout           = 600

  values = [
    yamlencode({ image = { tag = var.image_tag } }),
    yamlencode(each.value),
  ]
}
