#!/bin/sh
set -eu
cd "$(dirname "$0")/../.."

auth=services/auth-service/keys
gateway=services/api-gateway/keys
core=services/core-service/keys
mkdir -p "$auth" "$gateway" "$core"

create() {
    [ -f "$1" ] || openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out "$1"
}

create "$auth/signing-private.pem"
create "$gateway/encryption-private.pem"
openssl pkey -in "$auth/signing-private.pem" -pubout -out "$gateway/signing-public.pem"
openssl pkey -in "$gateway/encryption-private.pem" -pubout -out "$auth/encryption-public.pem"
cp "$gateway/signing-public.pem" "$core/signing-public.pem"
