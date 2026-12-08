#!/usr/bin/env bash
# Builds the three images the stack needs: petclinic:v3, pw-tests:1, se-tests:1.
# Maven Central is used by default. Behind a corporate mirror, pass your settings file:
#   M2_SETTINGS="$HOME/.m2/settings.xml" ./scripts/build-images.sh
# The file is mounted as a build secret: it is never copied into an image layer.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

secret_args=()
if [ -n "${M2_SETTINGS:-}" ]; then
  secret_args=(--secret "id=m2settings,src=${M2_SETTINGS}")
fi

export DOCKER_BUILDKIT=1

# ${arr[@]+"${arr[@]}"} expands to nothing when the array is empty (bash 3.2 on macOS + set -u).
echo "==> petclinic:v3 (multi-stage, non-root)"
docker build ${secret_args[@]+"${secret_args[@]}"} -f docker/petclinic/Dockerfile.v3-multistage -t petclinic:v3 apps/spring-petclinic

echo "==> pw-tests:1 (Playwright, offline-capable)"
docker build ${secret_args[@]+"${secret_args[@]}"} -f docker/tests/Dockerfile.playwright -t pw-tests:1 .

echo "==> se-tests:1 (Selenium client; browser runs in the Grid/standalone container)"
docker build ${secret_args[@]+"${secret_args[@]}"} -f docker/tests/Dockerfile.selenium -t se-tests:1 .
