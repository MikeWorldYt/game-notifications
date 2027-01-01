#!/usr/bin/env bash
# Deploys one released server version on the VPS, rolling back if it is unhealthy.
set -uo pipefail

IMAGE=ghcr.io/mikeworldyt/game-notifications
KEEP_BACKUPS=10

# Exit codes are read by the n8n workflows and by whoever runs this by hand
finish() {
  echo "$2"
  exit "$1"
}

requested=${SSH_ORIGINAL_COMMAND:-${1:-}}
# The n8n SSH node prefixes the command with "cd <dir> ;"
if [[ $requested =~ ^cd\ [^\;]*\;\ *(.*)$ ]]; then
  requested=${BASH_REMATCH[1]}
fi
[[ $requested =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || finish 2 "INVALID VERSION: expected X.Y.Z"

script_dir=$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd) || finish 1 "ERROR: cannot locate the script"
cd "$script_dir/.." || finish 1 "ERROR: cannot enter the project directory"
state_file=deploy/.deployed-version

exec 9> deploy/.deploy.lock || finish 1 "ERROR: cannot open the lock file"
flock -n 9 || finish 3 "BUSY: another deploy is running, $requested was not deployed"

umask 077
mkdir -p deploy/backups || finish 4 "BACKUP FAILED: cannot create deploy/backups, nothing changed"
backup=deploy/backups/$(date -u +%Y%m%dT%H%M%SZ)-before-$requested.sql.gz
if ! docker compose exec -T db sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB"' < /dev/null | gzip > "$backup"; then
  rm -f "$backup"
  finish 4 "BACKUP FAILED: nothing changed"
fi
ls -1t deploy/backups/*.sql.gz | tail -n +$((KEEP_BACKUPS + 1)) | xargs -r rm -f

# The running image is kept under its own tag so rollback works even after "latest" moves
previous=
container=$(docker compose ps -q server)
if [[ -n $container ]]; then
  previous=$(docker inspect --format '{{.Image}}' "$container") || previous=
fi
if [[ -n $previous ]]; then
  docker tag "$previous" "$IMAGE:rollback" || finish 1 "ERROR: cannot tag the running image, nothing changed"
fi

start() {
  SERVER_VERSION=$1 docker compose up -d --no-build server < /dev/null >&2
}

healthy() {
  local address
  for _ in $(seq 30); do
    sleep 2
    address=$(docker compose port server 8080 2> /dev/null) || continue
    curl -fsS --max-time 5 "http://$address/health" > /dev/null 2>&1 && return 0
  done
  return 1
}

SERVER_VERSION=$requested docker compose pull server < /dev/null >&2 \
  || finish 5 "PULL FAILED: image $requested is not available, nothing changed"

if start "$requested" && healthy; then
  echo "$requested" > "$state_file" || finish 1 "ERROR: $requested is running but $state_file was not written"
  finish 0 "DEPLOYED: $requested"
fi

docker compose logs --tail 30 server >&2
[[ -n $previous ]] || finish 8 "FAILED: $requested is unhealthy and there is no previous image to restore"
old=$(cat "$state_file" 2> /dev/null || echo "previous image")
if start rollback && healthy; then
  finish 6 "ROLLED BACK: $requested was unhealthy, $old is running again"
fi
finish 7 "ROLLBACK FAILED: $requested and $old are both unhealthy, backup at $backup"
