#!/usr/bin/env bash
# Deploys PetClinic + Postgres to the CURRENT local Kubernetes cluster and runs the test Jobs:
#   1. Playwright Job            2. Playwright sharded Job (3 pods)
#   3. Playwright CronJob (triggered by hand)    4. Selenium Grid + Selenium Job
# Images petclinic:v3, pw-tests:1 and se-tests:1 must already be inside the cluster
#   minikube: minikube image load petclinic:v3   (then the same for pw-tests:1 and se-tests:1)
#   kind:     kind load docker-image petclinic:v3 pw-tests:1 se-tests:1 --name <cluster>
# Never touches non-local clusters (see the context check below).
# Logs go to results/k8s-logs/. Exit code is non-zero if any Job failed.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

NS="${NS:-petclinic}"
DB_PASSWORD="${DB_PASSWORD:-petclinic}"   # demo value, not a real secret
LOGS="$ROOT/results/k8s-logs"
SUMMARY="${GITHUB_STEP_SUMMARY:-/dev/stdout}"
mkdir -p "$LOGS"

# Safety: never run against a cluster that is not a local one.
ctx="$(kubectl config current-context)"
case "$ctx" in
  kind-*|minikube|docker-desktop|colima) ;;
  *) echo "Refusing to run against context '$ctx' (allowed: kind-*, minikube, docker-desktop, colima)." >&2; exit 1 ;;
esac
echo "Cluster context: $ctx | namespace: $NS"

k() { kubectl -n "$NS" "$@"; }

diagnostics() {
  {
    echo "== pods"; k get pods -o wide || true
    echo "== describe pods"; k describe pods || true
    echo "== events"; k get events --sort-by=.lastTimestamp || true
  } > "$LOGS/diagnostics.txt" 2>&1
}
on_exit() {
  local rc=$?
  if [ "$rc" -ne 0 ]; then diagnostics; fi
  exit "$rc"
}
trap on_exit EXIT

wait_job() { # <job> <timeout-seconds>
  local job="$1" timeout="$2" waited=0
  while [ "$waited" -lt "$timeout" ]; do
    if [ "$(k get job "$job" -o jsonpath='{.status.conditions[?(@.type=="Complete")].status}')" = "True" ]; then return 0; fi
    if [ "$(k get job "$job" -o jsonpath='{.status.conditions[?(@.type=="Failed")].status}')" = "True" ]; then return 1; fi
    sleep 5; waited=$((waited + 5))
  done
  echo "Job $job timed out after ${timeout}s" >&2
  return 1
}

failures=0
{
  echo "### Kubernetes jobs (context: \`$ctx\`)"
  echo
  echo "| Job | Result | Seconds | Test totals |"
  echo "|---|---|---:|---|"
} > "$SUMMARY"

run_job() { # <job> <timeout-seconds> <started-at-SECONDS>
  local job="$1" timeout="$2" t0="$3" result="passed" totals
  wait_job "$job" "$timeout" || { result="FAILED"; failures=$((failures + 1)); }
  k logs -l "job-name=$job" --tail=-1 --prefix > "$LOGS/$job.log" 2>&1 || true
  totals="$(grep -hE "Tests run: [0-9]+, Failures: [0-9]+, Errors: [0-9]+, Skipped: [0-9]+$" "$LOGS/$job.log" \
            | sed -E 's/.*Tests run: ([0-9]+), Failures: ([0-9]+), Errors: ([0-9]+), Skipped: ([0-9]+)$/\1 run, \2 failed, \3 errors, \4 skipped/' \
            | paste -sd';' - || true)"
  echo "| $job | $result | $((SECONDS - t0)) | ${totals:--} |" >> "$SUMMARY"
}

echo "==> Namespace, Secret, ConfigMaps"
kubectl get namespace "$NS" >/dev/null 2>&1 || kubectl create namespace "$NS"
k delete secret db-credentials --ignore-not-found
k create secret generic db-credentials --from-literal=password="$DB_PASSWORD"
k delete job pw-tests pw-shards pw-from-cronjob se-tests --ignore-not-found
k apply -f k8s/config.yaml

echo "==> Database and application"
k apply -f k8s/db.yaml -f k8s/app.yaml
k rollout status deploy/db --timeout=300s
k rollout status deploy/petclinic --timeout=300s

echo "==> 1/4 Playwright Job"
t0=$SECONDS; k apply -f k8s/job-pw.yaml;     run_job pw-tests 900 "$t0"

echo "==> 2/4 Playwright sharded Job (3 pods)"
t0=$SECONDS; k apply -f k8s/job-shards.yaml; run_job pw-shards 900 "$t0"

echo "==> 3/4 Playwright CronJob, triggered by hand"
k apply -f k8s/cronjob-pw.yaml
t0=$SECONDS; k create job pw-from-cronjob --from=cronjob/pw-nightly; run_job pw-from-cronjob 900 "$t0"

echo "==> 4/4 Selenium Grid + Selenium Job"
k apply -f k8s/grid.yaml
k rollout status deploy/selenium-hub --timeout=300s
k rollout status deploy/chrome-node --timeout=300s
# A running pod is not yet a registered Grid node: ask the hub until 2 nodes are UP.
for i in $(seq 1 24); do
  up="$( { k run "grid-check-$i" --rm -i --restart=Never --quiet --image=curlimages/curl -- \
        -s http://selenium-hub:4444/status 2>/dev/null | grep -o '"availability": *"UP"' | wc -l | tr -d ' '; } || true )"
  [ "${up:-0}" -ge 2 ] && break
  sleep 5
done
echo "Grid nodes UP: ${up:-0}"
t0=$SECONDS; k apply -f k8s/job-se.yaml;     run_job se-tests 900 "$t0"

k get pods
if [ "$failures" -gt 0 ]; then
  echo "$failures job(s) failed" >&2
  exit 1
fi
echo "All jobs passed"
