#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ -f .env ]]; then
  echo "Existing .env preserved. Remove it only if you intend to reset credentials."
  exit 0
fi
umask 077
for key in DB_PASSWORD KC_ADMIN_PASSWORD DEMO_EDITOR_PASSWORD DEMO_READER_PASSWORD; do
  printf '%s=%s\n' "$key" "$(openssl rand -hex 24)"
done > .env
echo "Local credentials generated in .env (ignored by Git)."
