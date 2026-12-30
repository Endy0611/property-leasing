#!/usr/bin/env bash
# Runs database, backend and frontend together.
#   scripts/run-all.sh            database in Docker, API and web on this machine (dev mode, Ctrl+C stops both)
#   scripts/run-all.sh --docker   everything in containers (docker compose --profile full)
#   scripts/run-all.sh --down     stop the containers (data is kept)
# Ports: database 5433, API 8081, web 3001.
set -euo pipefail
cd "$(dirname "$0")/.."
export MSYS_NO_PATHCONV=1

if [ -f .env ]; then set -a; . ./.env; set +a; fi

case "${1:-}" in
  --down) docker compose --profile full --profile tools down; exit 0 ;;
  --docker)
    docker compose --profile full up -d --build
    echo "Web: http://localhost:${WEB_PORT:-3001}   API docs: http://localhost:8081/swagger-ui.html"
    echo "Logs: docker compose logs -f api web      Stop: scripts/run-all.sh --down"
    exit 0 ;;
esac

command -v docker >/dev/null || { echo "Docker is required for the database." >&2; exit 1; }

echo "Starting database..."
docker compose up -d postgres
for _ in $(seq 1 40); do
  [ "$(docker inspect -f '{{.State.Health.Status}}' leasing-postgres 2>/dev/null)" = healthy ] && break
  sleep 2
done
[ "$(docker inspect -f '{{.State.Health.Status}}' leasing-postgres)" = healthy ] || { echo "Database did not become healthy." >&2; exit 1; }

mkdir -p logs
pids=()
cleanup() {
  echo; echo "Stopping API and web..."
  for p in "${pids[@]:-}"; do [ -n "$p" ] && kill "$p" 2>/dev/null || true; done
  wait 2>/dev/null || true
}
trap cleanup EXIT INT TERM

echo "Starting API on :8081 (log: logs/api.log)..."
(cd property-leasing-api && ./gradlew bootRun -q --console=plain) > logs/api.log 2>&1 &
pids+=($!)

for _ in $(seq 1 90); do
  [ "$(curl -s -o /dev/null -w '%{http_code}' http://localhost:8081/api/v1/auth/me || true)" = 401 ] && break
  sleep 2
done

echo "Starting web on :3001 (log: logs/web.log)..."
(cd property-leasing-web && { [ -d node_modules ] || npm ci; } && npm run dev) > logs/web.log 2>&1 &
pids+=($!)

echo
echo "Web:  http://localhost:3001   (admin@leasing.local / Admin#2026)"
echo "API:  http://localhost:8081/swagger-ui.html"
echo "Press Ctrl+C to stop the API and web. The database container keeps running."
wait
