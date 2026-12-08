# Selenium & Playwright test suites on containers, managed with Kubernetes

[![compose-tests](https://github.com/Aj-jain/docker-kube/actions/workflows/ci-compose.yml/badge.svg)](https://github.com/Aj-jain/docker-kube/actions/workflows/ci-compose.yml)
[![kubernetes-tests](https://github.com/Aj-jain/docker-kube/actions/workflows/ci-k8s.yml/badge.svg)](https://github.com/Aj-jain/docker-kube/actions/workflows/ci-k8s.yml)

A learning project: the same UI test suite written twice (Selenium and Playwright, Java 17, JUnit 5) and run
**in containers** with Docker Compose and **on Kubernetes** (Jobs, a CronJob, sharding, a Selenium Grid).
The goal is test runs that are **reproducible** (pinned image, same everywhere) and **fast** (cached builds,
parallel shards, scalable browsers).

> **Application under test:** [Spring PetClinic](https://github.com/spring-projects/spring-petclinic) from the
> Spring team (Apache-2.0). It is **not my code** and is not stored here: `scripts/setup-petclinic.sh` clones it at a
> pinned commit. What is mine: the tests, Dockerfiles, Compose and Kubernetes setup, scripts and CI.

## Architecture

```mermaid
flowchart LR
  subgraph compose["Docker Compose / Kubernetes namespace"]
    DB[(Postgres)] --- APP[PetClinic]
    PW["Playwright tests<br/>(official image + deps, browsers inside)"] --> APP
    SE["Selenium tests<br/>(Java client only)"] --> HUB["Selenium Grid hub"]
    HUB --> N1[Chrome node] & N2[Chrome node] & N3[Chrome node]
    N1 & N2 & N3 --> APP
  end
```

| Concept | Docker Compose | Kubernetes (`k8s/`) |
|---|---|---|
| App + DB | services with healthchecks | Deployments + Services, ConfigMap + Secret, probes, resource limits |
| Test run | `docker compose run --rm pw-tests` (exit code = result) | `Job` |
| Parallelism | classes in parallel inside one container | Indexed `Job` shards (3 pods); Grid nodes scaled with `kubectl scale` |
| Nightly run | not needed | `CronJob` (suspended by default, triggered by hand) |

## Quick start (Docker Compose)

Needs Docker with Compose v2 and Git.

```bash
./scripts/setup-petclinic.sh       # clone PetClinic at a pinned commit into apps/
./scripts/build-images.sh          # build petclinic:v3, pw-tests:1, se-tests:1 (Maven Central)
docker compose -f docker/compose/compose.yml up -d --wait db petclinic
docker compose -f docker/compose/compose.yml --profile test run --rm pw-tests
docker compose -f docker/compose/compose.yml --profile test run --rm se-tests
docker compose -f docker/compose/compose.yml --profile test down -v
```

Reports and failure screenshots/traces land in `docker/compose/results/`.
Behind a corporate Maven mirror: `M2_SETTINGS="$HOME/.m2/settings.xml" ./scripts/build-images.sh`
(passed as a BuildKit secret, never stored in an image layer).

## Quick start (Kubernetes with minikube)

```bash
minikube start --driver=docker --cpus=4 --memory=6g
minikube image load petclinic:v3 && minikube image load pw-tests:1 && minikube image load se-tests:1
./scripts/k8s-demo.sh              # deploys the stack and runs all test Jobs; logs in results/k8s-logs/
```

The script refuses to run unless `kubectl`'s context is a local cluster (`kind-*`, `minikube`, `docker-desktop`, `colima`).
The Playwright image is about 5 GB, so loading it takes a few minutes.

## CI (GitHub Actions)

| Workflow | What it does |
|---|---|
| `ci-compose.yml` | builds the images, starts PetClinic + Postgres, runs Playwright and Selenium in containers, shows a results table on the run page and uploads reports/screenshots/traces |
| `ci-k8s.yml` | creates a [kind](https://kind.sigs.k8s.io) cluster, deploys the stack, runs the Playwright Job, the sharded Job, the CronJob (by hand) and the Selenium Grid Job |

Both run on pushes to `main` and from **Actions → Run workflow**. The nightly schedule is present but commented out.
CI runs the PetClinic tests only; the SauceDemo tests (a third-party public site) are left out because their result
depends on a site I don't control.

## Measured results

From my laptop (Apple Silicon, Colima 6 CPU / 10 GiB, minikube 4 CPU / 6 GiB). One run each, a small suite, so read
these as observations, not benchmarks.

| What | Result |
|---|---|
| PetClinic image: naive Dockerfile vs multi-stage, non-root | 1.34 GB → 574 MB |
| Playwright test image / Selenium test image | 5.02 GB / 997 MB (the Selenium image has no browser inside) |
| Rebuild of the test image after a cache hit | 2.7 s |
| 13 PetClinic tests, Playwright, one Kubernetes Job | 17 s |
| Same tests, 3 shards (4 + 5 + 4 tests) | 20 s: pod start-up cost outweighs the gain on a suite this small |
| 13 PetClinic tests, Selenium Job, 1 vs 3 Grid nodes | 35 s vs 30 s: new nodes need time to register, and all pods share one machine's CPU |
| GitHub Actions, first run: `compose-tests` / `kubernetes-tests` | about 3.5 min / 8.5 min end to end, both green (13 Playwright + 13 Selenium tests in compose; four Jobs on kind) |

## What I learned (the short version)

- Order Dockerfile layers from least to most changing; multi-stage builds keep compilers out of the shipped image.
- Never bake credentials into an image: use build secrets (`RUN --mount=type=secret`).
- "Started" is not "ready": healthchecks, `service_healthy`, readiness and liveness probes.
- Offline Maven in an image needs `_remote.repositories` cleanup and a prefetch of the surefire provider.
- Chrome needs shared memory in containers (`--shm-size`, a memory-backed `/dev/shm` in pods).
- Kubernetes Jobs: the exit code is the result; Job pods and their files disappear, so ship logs and reports out.
- More pods on one machine add no CPU; real speed-ups need more machines or smaller suites split by duration.
- Memory limit too low gives `OOMKilled` (exit 137); a failing new version never replaces a healthy old pod when readiness gates the rollout.

## Repo layout

```
playwright-tests/  selenium-tests/   the two suites (same classes and test names), parent pom.xml
docker/petclinic/                    app Dockerfiles: naive → cached → multi-stage
docker/tests/                        self-contained test images (+ per-Dockerfile .dockerignore)
docker/compose/compose.yml           app + DB + test services
k8s/                                 Deployments, Services, ConfigMap, Jobs, CronJob, Selenium Grid
scripts/                             setup-petclinic, build-images, k8s-demo, summarize-reports
.github/workflows/                   ci-compose.yml, ci-k8s.yml
docs/                                LEARNING-GUIDE.md (concepts, commands, interview points, production notes),
                                     REVISION.md (cheat sheet), running-tests-locally.md (without containers)
```

## Credits and licenses

Spring PetClinic is © its authors, Apache-2.0, and is cloned at build time, not redistributed here.
SauceDemo is Sauce Labs' public demo site, used by the `saucedemo` tests only.
