ephemeral "tls_private_key" "signing" {
  algorithm = "RSA"
  rsa_bits  = 2048
}

ephemeral "tls_private_key" "encryption" {
  algorithm = "RSA"
  rsa_bits  = 2048
}

resource "kubernetes_secret_v1" "token_keys" {
  metadata {
    name      = "token-keys"
    namespace = var.namespace
    labels = {
      "app.kubernetes.io/part-of"    = "freebyzone"
      "app.kubernetes.io/managed-by" = "Terraform"
    }
  }

  data_wo = {
    "signing-private.pem"    = ephemeral.tls_private_key.signing.private_key_pem_pkcs8
    "signing-public.pem"     = ephemeral.tls_private_key.signing.public_key_pem
    "encryption-private.pem" = ephemeral.tls_private_key.encryption.private_key_pem_pkcs8
    "encryption-public.pem"  = ephemeral.tls_private_key.encryption.public_key_pem
  }
  data_wo_revision = var.key_revision
}
