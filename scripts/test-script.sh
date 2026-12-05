#!/usr/bin/env bash

set -e

# Autograding action запускает команду с урезанным env, но передаёт HOME.
# Поэтому значения, записанные workflow в $HOME/.rsoi-env, читаем здесь.
if [[ -f "$HOME/.rsoi-env" ]]; then
  set -a
  # shellcheck disable=SC1090
  source "$HOME/.rsoi-env"
  set +a
fi

variant=${1:-${VARIANT:-v1}}
base_url=${BASE_URL:-http://localhost:8080}

newman_args=()
if [[ -n ${BASE_URL:-} ]]; then
  newman_args+=(--env-var "serviceUrl=$base_url")
fi

idp_url=${AUTH0_DOMAIN:-${OIDC_ISSUER_URI:-}}
idp_url=${idp_url%/}
if [[ -n $idp_url ]]; then
  newman_args+=(--env-var "identityProviderUrl=$idp_url")
fi
if [[ -n ${OIDC_USERNAME:-} ]]; then
  newman_args+=(--env-var "username=$OIDC_USERNAME")
fi
if [[ -n ${OIDC_PASSWORD:-} ]]; then
  newman_args+=(--env-var "password=$OIDC_PASSWORD")
fi
if [[ -n ${OIDC_CLIENT_ID:-} ]]; then
  newman_args+=(--env-var "clientId=$OIDC_CLIENT_ID")
fi
if [[ -n ${OIDC_CLIENT_SECRET:-} ]]; then
  newman_args+=(--env-var "clientSecret=$OIDC_CLIENT_SECRET")
fi
if [[ -n ${OIDC_AUDIENCE:-} ]]; then
  newman_args+=(--env-var "audience=$OIDC_AUDIENCE")
fi

printf "=== Run API tests for %s against %s ===\n" "$variant" "$base_url"

newman run \
  --delay-request=100 \
  --environment "$variant"/postman/environment.json \
  "${newman_args[@]}" \
  "$variant"/postman/collection.json
