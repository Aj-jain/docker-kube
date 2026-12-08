#!/usr/bin/env bash
# Fetches the application under test: Spring PetClinic, from the Spring team
# (https://github.com/spring-projects/spring-petclinic, Apache-2.0). It is not part of this repo.
# A pinned commit keeps every run identical; change PETCLINIC_SHA to upgrade deliberately.
set -euo pipefail

PETCLINIC_REPO="https://github.com/spring-projects/spring-petclinic.git"
PETCLINIC_SHA="500158f732419217507c7656904b8e6aa1bcc0d6"   # 2026-09-29

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
DEST="$ROOT/apps/spring-petclinic"

if [ -d "$DEST/.git" ] && [ "$(git -C "$DEST" rev-parse HEAD 2>/dev/null || true)" = "$PETCLINIC_SHA" ]; then
  echo "PetClinic already at $PETCLINIC_SHA"
  exit 0
fi

mkdir -p "$DEST"
git -C "$DEST" init -q
git -C "$DEST" remote remove origin 2>/dev/null || true
git -C "$DEST" remote add origin "$PETCLINIC_REPO"
git -C "$DEST" fetch -q --depth 1 origin "$PETCLINIC_SHA"
git -C "$DEST" checkout -q --detach FETCH_HEAD
echo "PetClinic ready at $(git -C "$DEST" rev-parse --short HEAD)"
