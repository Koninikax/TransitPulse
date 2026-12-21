#!/usr/bin/env bash
# Downloads GTFS feed zips from reclaimchennai/India_GTFS and imports them
# into a running backend. Usage: ./scripts/import-gtfs.sh [name-filter]
# Example: ./scripts/import-gtfs.sh pune   (only feeds with "pune" in the path)
set -euo pipefail

FILTER="${1:-}"
API="${API_URL:-http://localhost:8080}"
SRC="$(mktemp -d)"
trap 'rm -rf "$SRC"' EXIT

echo "Cloning GTFS feed repository (shallow)..."
git clone --depth 1 https://github.com/reclaimchennai/India_GTFS "$SRC/repo" -q

mapfile -t ZIPS < <(find "$SRC/repo" -iname '*.zip' | grep -i "$FILTER" || true)
if [ "${#ZIPS[@]}" -eq 0 ]; then
  echo "No zip files found${FILTER:+ matching '$FILTER'}"
  exit 1
fi

for zip in "${ZIPS[@]}"; do
  echo "Importing $(basename "$zip") -> $API"
  curl -sf -F "file=@$zip" "$API/api/admin/gtfs/import" && echo
 done
