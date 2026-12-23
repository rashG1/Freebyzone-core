resource "helm_release" "traefik" {
  name             = "traefik"
  namespace        = "traefik"
  create_namespace = true
  repository       = "https://traefik.github.io/charts"
  chart            = "traefik"
  version          = "43.3.1"
  skip_crds        = true

  values = [yamlencode({
    api       = { dashboard = false }
    global    = { checkNewVersion = false }
    ports     = { websecure = { expose = { default = false } } }
    providers = { kubernetesCRD = { enabled = false } }
    service   = { spec = { type = var.service_type } }
  })]
}

resource "kubernetes_manifest" "ingress" {
  manifest = yamldecode(file(var.ingress_file))

  depends_on = [helm_release.traefik]
}
