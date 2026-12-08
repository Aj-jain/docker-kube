# Docker & Kubernetes for Test Automation: Learning Guide

How to use it: read one lesson at a time. Each lesson has four parts:
1. **Definitions** (what it is, in plain words)
2. **Commands** (the ones we actually used, with what they mean)
3. **Interview points** (what to be able to say)
4. **In production** (what is different from this small lab)

The lab: Spring PetClinic + SauceDemo, a Playwright suite and a Selenium suite (Java 17, JUnit 5), on an Apple Silicon Mac with Colima (Docker engine) and minikube (Kubernetes).

---

# Lesson 1: Images, containers, Dockerfile, caching, multi-stage

## 1. Definitions
- **Image:** a read-only, layered package: files + the default command. Built once, run many times.
- **Container:** a running (or stopped) instance of an image, plus its own thin **writable layer**. Remove the container and that layer is gone.
- **Layer:** one step of a build. Layers are cached and shared between images.
- **Dockerfile:** the recipe. `FROM` (base image), `WORKDIR`, `COPY`, `RUN` (executes at **build** time), `ENV`, `EXPOSE`, `CMD`/`ENTRYPOINT` (what runs at **start** time).
- **Layer cache:** Docker reuses a layer if its instruction and inputs are unchanged. One changed layer invalidates **all layers after it**.
- **Multi-stage build:** several `FROM` stages in one Dockerfile. You build in a fat stage (JDK + Maven) and copy only the result (`COPY --from=build`) into a slim runtime stage. Only the last stage is shipped.
- **Build secret mount:** `RUN --mount=type=secret,...` makes a file available during one step only, and it is not stored in any layer.
- **Non-root user:** `USER app` runs the process without root rights inside the container.

## 2. Commands
| Command | Meaning |
|---|---|
| `docker build -f <Dockerfile> -t name:tag <context>` | Build an image. `-f` picks the file, `-t` names it, the last argument is the build context (the folder sent to Docker). |
| `docker build --secret id=m2settings,src=$HOME/.m2/settings.xml ...` | Provide a secret file to `--mount=type=secret` steps only. |
| `docker build --target <stage>` | Build only up to that stage. |
| `docker images` | List images and sizes. |
| `docker history [--no-trunc] <image>` | Show the layers and the command that made each. Use it to check no secret leaked. |
| `docker run --rm <image>` | Start a container, delete it when it exits. |
| `docker ps` / `docker ps -a` | Running containers / all, including stopped. |
| `docker diff <container>` | Files added (A), changed (C) or deleted (D) in the writable layer. |
| `docker exec <container> <cmd>` | Run a command inside a running container. |
| `docker rm [-f] <container>` | Delete a container (`-f` stops it first). |
| `docker system df` | Disk used by images, containers, volumes, build cache. |

## 3. Interview points
- "A container is a process with an isolated filesystem from an image, not a small VM."
- "I order the Dockerfile from least to most changing: copy `pom.xml` and download dependencies before copying source, so a code change doesn't re-download dependencies."
- "Multi-stage builds keep compilers out of the shipped image: our PetClinic image went from 1.34 GB (naive) to 574 MB."
- "Files written in a container disappear with it; data you want to keep goes in a volume."
- "Never put credentials in a layer: `COPY` then `rm` doesn't work, because earlier layers keep the file. `ENV`/`ARG` show in `docker history`. I used BuildKit secret mounts."

## 4. In production
- Images are built **once in CI**, tagged uniquely per build (commit SHA or build number), pushed to a registry, and deployed by tag or digest. `latest` is avoided.
- Base images are pinned and rebuilt regularly for security patches; images are scanned.
- Slim runtime images and non-root users are normal security requirements.
- Build cache lives on CI agents or a remote cache; blindly running `docker system prune` removes the cache (our builds took 18-40 minutes cold because of the dependency download through a slow mirror).

---

# Lesson 2: docker-compose

## 1. Definitions
- **Compose:** describes several containers (services) of one environment in one file and starts them together on one network.
- **Service name = DNS name:** `db`, `petclinic` resolve to the container IPs on the compose network.
- **`localhost` inside a container** means that container itself.
- **`ports:`** publishes a container port to your Mac. It is not needed for container-to-container traffic.
- **Healthcheck:** a command Docker runs repeatedly to decide if a service is *ready*, not just *started*.
- **`depends_on` with `condition: service_healthy`:** waits for the healthcheck to pass before starting the dependent service.
- **Profile:** a service with `profiles: ["test"]` starts only when requested.
- **Exit code:** the pass/fail signal of a test container (0 = pass).

## 2. Commands
| Command | Meaning |
|---|---|
| `docker-compose up -d --wait` | Start the stack in the background and wait until healthchecks pass. |
| `docker-compose run --rm <service>` | Run one service once (and its dependencies), delete it afterwards. Its exit code is the result. |
| `docker-compose ps [-a]` | Status of the project's containers (`-a` includes stopped). |
| `docker-compose logs --tail 40 <svc>` / `-f` | Last 40 log lines / follow live. |
| `docker-compose exec <svc> <cmd>` | Run a command in a running service container. |
| `docker-compose config` | Validate the file and print the resolved result (variables filled in). |
| `docker-compose down` / `down -v` | Remove containers and network / also volumes. |
| `echo "exit: $?"` | Print the exit code of the previous command. |

Healthcheck patterns we used: Postgres `pg_isready -U petclinic -d petclinicdb`; PetClinic `curl -fs http://localhost:9090/actuator/health || exit 1`.

## 3. Interview points
- "Started is not ready: a database container can be running seconds before it accepts connections. I used healthchecks and `service_healthy`."
- "The test run is a compose profile; its exit code gates the pipeline."
- "Inside the network I use service names, never localhost or IPs."
- "Environment variable names must match exactly what each program reads: a wrong name fails silently or at startup."

## 4. In production
- Compose is mostly for developer machines and CI. Real environments run on Kubernetes or a managed platform.
- Databases are usually managed services, not containers, except for throwaway test databases.
- Credentials come from CI secrets or a secret manager, not from the compose file.

---

# Lesson 3: Running the suites in containers

## 1. Definitions
- **Bind mount:** a Mac folder mapped into a container (`-v "$PWD":/work`). Writes inside show up on the Mac, deletes too.
- **Official Playwright image:** `mcr.microsoft.com/playwright/java:v<version>-noble` contains the browsers, JDK and Maven. **Its tag must equal the Playwright version in the pom** (1.65.0).
- **Self-contained test image:** dependencies and compiled tests baked in, so it runs offline with no mounts.
- **Selenium remote model:** the browser runs in a separate server container; the tests connect over HTTP via `RemoteWebDriver` (`REMOTE_URL`).
- **`--shm-size`:** shared memory for the container. Docker's default 64 MB makes Chrome crash.
- **`maxSessions`:** how many browsers one Selenium node runs at once. Extra requests queue.
- **Headless:** browser without a visible window.

## 2. Commands
| Command | Meaning |
|---|---|
| `docker run --rm -v "$PWD":/work -w /work <img> mvn ...` | Dev loop: run tests from your source without building an image. |
| `docker run --rm -e BROWSER=firefox <img> ...` | `-e` sets an environment variable inside the container. |
| `docker build --secret id=m2settings,src=$HOME/.m2/settings.xml -f docker/tests/Dockerfile.playwright -t pw-tests:1 .` | Build the self-contained Playwright test image (same for `Dockerfile.selenium` → `se-tests:1`). |
| `docker run --rm pw-tests:1 mvn -B -o test -pl playwright-tests -Dgroups=saucedemo` | Run the tests; `-o` offline, `-pl` one module, `-Dgroups` a JUnit tag. |
| `docker run -d --rm --name chrome -p 4444:4444 -p 7900:7900 --shm-size=2g selenium/standalone-chromium:latest` | Start a browser server; 4444 is the Selenium API, 7900 is a live viewer (password `secret`). |
| `curl -s localhost:4444/status` | `"ready": true` means a browser can start. |
| `REMOTE_URL=http://localhost:4444 mvn -B -pl selenium-tests test -Dgroups=saucedemo` | Local tests, remote browser. |
| `HEADLESS=false ...` | Show the browser in the viewer. |
| `-v "$PWD/results/surefire-reports":/work/playwright-tests/target/surefire-reports` | Get reports and failure screenshots out of the container. |

Two gotchas baked into the test Dockerfiles: delete `_remote.repositories` (offline Maven otherwise says "present, but unavailable"), and run once with `-Dgroups=no-such-tag` during the build so the surefire provider is downloaded.

## 3. Interview points
- "Playwright publishes official images; I match the tag to the library version, because the browser build and the library must agree."
- "Selenium: tests in one container, browsers in another; same test code locally and in CI, switched by an environment variable."
- "Chrome in containers needs enough shared memory (`--shm-size` / `/dev/shm`)."
- "Flaky tests under parallel load were a CPU problem: four browsers on four CPUs. The levers are less parallelism, more CPU, resource requests, or a more robust test."
- "Reports die with the container, so I mount a folder or upload them as artifacts."

## 4. In production
- Large images (Playwright is about 5 GB) are **pre-pulled** onto build machines or nodes; pulling them per run is slow and can hit registry rate limits or timeouts.
- Browser versions are pinned (image tag or digest) so a run next month uses the same browser.
- Pipelines save reports, screenshots and traces as build artifacts for every run.
- Corporate Maven mirrors must be reachable from the build; that is why the build uses a secret `settings.xml`.

---

# Lesson 4: Volumes, networking, environment variables, debugging

## 1. Definitions
- **Named volume:** storage managed by Docker (inside the Colima VM), referred to by name; it outlives containers.
- **Anonymous volume:** a random-named volume created automatically when an image declares `VOLUME` (Postgres does). One per container; they pile up.
- **Default bridge network:** no name lookup. **User-defined network** (also each compose project): Docker DNS resolves container/service names.
- **Environment variable sources in compose:** shell > `.env` file > `${VAR:-default}`.
- **Debug order:** status → logs → exec.

## 2. Commands
| Command | Meaning |
|---|---|
| `docker run -v pgdata:/var/lib/postgresql postgres:18.4` | Mount a named volume (created automatically). Postgres 18 uses this path. |
| `docker volume ls` / `rm <name>` / `prune` | List / delete / delete unused. |
| `docker network create testnet` / `ls` / `inspect` / `rm` | Manage networks. |
| `docker run --network testnet ...` | Attach a container to a network. |
| `docker rm -f pg1 pg2` | Delete containers (a volume can't be removed while in use). |
| `curl -s -o /dev/null -w "%{http_code}\n" http://web2` | Print only the HTTP status. Exit code 6 means "could not resolve host". |
| `docker-compose logs --tail 40 petclinic` | Read the last log lines. |
| `docker-compose exec db psql -U petclinic -d petclinicdb -c "select 1"` | Always pass `-U` and `-d`. |
| `DB_PASSWORD=x docker-compose config \| grep PASS` | See how variables resolve. |

## 3. Interview points
- "A volume survives container deletion; without one, a new container starts with empty data. For tests that's a feature: every run starts clean."
- "Name-based DNS works only on user-defined networks, which compose gives me automatically."
- "`.env` values are taken literally, so a stray character becomes part of the password. `.env` is never committed; `.env.example` is."
- "In a Java stack trace the **last** `Caused by:` is the root cause. Our wrong DB password showed as `password authentication failed for user`."

## 4. In production
- Leftover anonymous volumes fill disks on long-lived CI machines; pipelines clean them (`--rm`, `down -v`, prune).
- You usually can't open a shell in production. You get **logs** (collected centrally) and, with permission, exec.
- Environment variables are visible to anyone who can `docker inspect` or `kubectl exec`; real secrets come from a secret store.
- Minimal production images may contain no shell or `curl`.

---

# Lesson 5: Kubernetes objects

## 1. Definitions
- **Kubernetes (K8s):** runs containers across many machines and keeps the real state equal to the state you declared.
- **Declarative:** you write what you want in YAML; `kubectl apply` sends it; controllers reconcile continuously.
- **Cluster / node / control plane:** the whole system / one machine (runs containers via the kubelet) / the brain: API server (front door), etcd (database), scheduler (picks a node), controllers (fix drift).
- **Pod:** smallest unit; one or more containers sharing one IP. Disposable; a replacement gets a new name and IP.
- **Deployment → ReplicaSet → Pods:** the Deployment declares N copies and update strategy; the ReplicaSet keeps N pods alive. Updates are rolling.
- **Service:** stable name and virtual IP in front of pods chosen by a **label selector**; endpoints update automatically. `ClusterIP` = internal only.
- **Label / selector:** key=value tags on objects, and the query that matches them.
- **Namespace:** a partition for names, access and quotas.
- **ConfigMap:** non-secret settings. **Secret:** sensitive values; base64 is encoding, not encryption.
- **Context:** which cluster/namespace `kubectl` currently talks to.

Mapping from compose: container → container in a pod; service → Deployment + Service; env → ConfigMap/Secret; healthcheck → probes; `docker run --rm` for tests → Job; `depends_on` → no equivalent (use probes/retries).

## 2. Commands
| Command | Meaning |
|---|---|
| `minikube start --driver=docker --cpus=4 --memory=6g` | Create a one-node cluster as a container in Colima. |
| `minikube image load <img>` / `minikube image ls` | Copy an image from your Docker into the node / list node images. |
| `kubectl config current-context` | Which cluster am I about to change? |
| `kubectl create namespace petclinic` | New namespace. |
| `kubectl config set-context --current --namespace=petclinic` | Make it the default for later commands. |
| `kubectl apply -f file.yaml` | Create or update objects from a file. |
| `kubectl get nodes \| pods [-A] [-o wide] \| all` | List objects (`-A` all namespaces). `all` does not include ConfigMaps/Secrets. |
| `kubectl get deployment,replicaset,pods` | Several types at once. |
| `kubectl describe <type> <name>` | Details and **Events** (first place to look when a pod won't start). |
| `kubectl get <type> <name> -o yaml` | The object as stored. |
| `kubectl logs deploy/db --tail 5` | Logs of a pod of that Deployment. |
| `kubectl exec deploy/db -- env \| grep POSTGRES` | Command inside a pod. |
| `kubectl delete pod -l app=db` | Delete by label. |
| `kubectl create secret generic db-credentials --from-literal=password=...` | Create a Secret without a YAML file. |
| `kubectl get secret db-credentials -o jsonpath='{.data.password}' \| base64 -d` | Decode a stored value (shows why access control matters). |
| `kubectl run psql-test --rm -it --restart=Never --image=postgres:18.4 ... -- psql -h db ...` | One-off test pod; `-P pager=off` avoids the `less` pager. |
| `kubectl port-forward svc/petclinic 8989:9090` | Temporary tunnel Mac:8989 → Service:9090. |
| `kubectl rollout status deploy/petclinic` | Wait for a rollout. |

Files: `k8s/db.yaml`, `config.yaml`, `app.yaml`.

## 3. Interview points
- "Kubernetes is declarative: I declare 'one DB pod, one app pod'. If a pod dies the ReplicaSet replaces it; I didn't run anything."
- "Pods are disposable and get new IPs, so everything talks through Services by name."
- "A Service with a wrong selector has no endpoints: connection refused. First check: `kubectl describe service`."
- "Secrets are base64, not encryption. Protection is RBAC, encryption at rest, an external secret manager, and never committing them."
- "A pod stuck at `CreateContainerConfigError` usually references a ConfigMap or Secret that doesn't exist yet."
- "Changing a ConfigMap or Secret doesn't restart pods that read it as env vars; `kubectl rollout restart`."

## 4. In production
- The control plane is run for you (EKS, GKE, AKS or an internal platform); you receive a kubeconfig with several contexts. **Check the context and namespace before any change.**
- Teams get a namespace in a shared cluster, with quotas and RBAC.
- Secrets sync from Vault or a cloud secret manager; etcd encryption is enabled.
- Images come from a private registry (no `minikube image load`); `imagePullPolicy` defaults and `latest` tags cause surprises, so use pinned tags.
- Databases for tests are throwaway; persistent data uses PersistentVolumes or managed services.
- NetworkPolicies can block pod-to-pod traffic: "works in compose, not in the cluster" is often a policy or a wrong namespace in the URL.
- `port-forward` is for debugging; real traffic uses an Ingress or LoadBalancer.

---

# Lesson 6: Job and CronJob

## 1. Definitions
- **Job:** runs a pod **to completion**. Exit code 0 → pod `Succeeded` → Job `Complete`. Non-zero → pod `Failed` → retried up to `backoffLimit`, then the Job fails.
- **`restartPolicy: Never`/`OnFailure`:** required for Job pods.
- **`ttlSecondsAfterFinished`:** auto-delete finished Jobs.
- **Job immutability:** you can't edit a Job; delete and recreate.
- **CronJob:** a Job template plus a cron schedule. Cron format: `minute hour day-of-month month day-of-week`.
- **`concurrencyPolicy: Forbid`:** skip a run if the previous one is still running.
- **History limits:** how many finished Jobs are kept for logs.
- **`emptyDir` with `medium: Memory`:** a RAM-backed scratch folder; used for `/dev/shm`, because a pod's default is 64 MB.

## 2. Commands
| Command | Meaning |
|---|---|
| `kubectl apply -f k8s/job-pw.yaml` | Run the Playwright suite as a Job against `http://petclinic:9090`. |
| `kubectl wait --for=condition=complete job/pw-tests --timeout=300s` | Block until it finishes (times out if the tests fail). |
| `kubectl get job pw-tests` | `COMPLETIONS 1/1` = success. |
| `kubectl logs job/pw-tests \| grep -E "Tests run:\|BUILD"` | The result summary. |
| `kubectl delete job pw-tests` | Required before re-running the same Job. |
| `kubectl apply -f k8s/cronjob-pw.yaml` | Create the scheduled run. |
| `kubectl get cronjob,jobs` | Schedule, last run, active runs, and Jobs created. |
| `kubectl create job --from=cronjob/pw-nightly manual-run-1` | Trigger a scheduled job now. |
| `kubectl delete cronjob pw-nightly` | Also deletes the Jobs it created. |

Cron examples: `* * * * *` every minute; `0 2 * * *` 02:00 daily; `30 2 * * 1-5` weekdays 02:30.

## 3. Interview points
- "A test run is a Job: fresh pod, pinned image, exit code is the result."
- "Weekdays at 02:30 is `30 2 * * 1-5`: the fifth field is the day of the week."
- "`concurrencyPolicy: Forbid`, so two nightly runs never hit the same environment at the same time."
- "Files in the pod are lost with the pod; reports must be written to a volume or uploaded."

## 4. In production
- CI (Jenkins, GitHub Actions) usually creates the Job: `apply`, `wait`, read the exit code, copy out reports, delete. CronJobs are for recurring work inside the cluster.
- Watch for suspended or missed CronJobs (`LAST SCHEDULE`), and Jobs piling up if history limits are high.
- Cron time zones: default is the controller's (often UTC); newer clusters support `timeZone`.
- Retries (`backoffLimit`) can hide flaky tests: decide on purpose.
- Logs and artifacts are shipped off the cluster; finished pods are cleaned up automatically.

---

# Lesson 7: Parallelism: shards and Selenium Grid

## 1. Definitions
- **Shard:** a slice of the test suite run by one pod.
- **`completions` / `parallelism`:** how many pods must succeed / how many run at once.
- **Indexed Job (`completionMode: Indexed`):** each pod gets `JOB_COMPLETION_INDEX` (0, 1, 2 ...), used to choose its slice.
- **Selenium Grid:** a **hub** (single URL, session queue, distributor, event bus on 4442/4443) and **nodes** (browser containers that register with the hub).
- **Scaling:** `replicas` on the node Deployment.

## 2. Commands
| Command | Meaning |
|---|---|
| `kubectl apply -f k8s/job-shards.yaml` | 3 shards at once; the script picks every 3rd test class. |
| `kubectl get pods -w` | Watch changes (Ctrl+C to stop). |
| `kubectl logs -l job-name=pw-shards --prefix --tail=-1` | Logs of all pods of the Job. **`-l` shows only 10 lines per pod unless `--tail=-1`.** |
| `kubectl apply -f k8s/grid.yaml` | Hub + Service + 2 Chrome nodes. |
| `kubectl scale deploy/chrome-node --replicas=3` | Add a browser. |
| `kubectl port-forward svc/selenium-hub 4445:4444` | Reach the hub from the Mac. |
| `curl -s localhost:4445/status \| grep -o '"availability": "UP"' \| wc -l` | Count registered nodes. |
| `kubectl apply -f k8s/job-se.yaml` | Run the Selenium Job with `REMOTE_URL=http://selenium-hub:4444`. |

Results we measured: 13 tests = 4 + 5 + 4 across 3 shards (20 s vs 17 s for one pod); Selenium 35 s with 1 node vs 30 s with 3.

## 3. Interview points
- "I shard with an Indexed Job: pod N runs the Nth slice of the test classes, and the totals still add up to the full suite."
- "Sharding helps long suites; on a 13-test suite the start-up cost per pod ate the gain."
- "A Grid separates one URL (hub) from capacity (nodes), so scaling browsers is one `kubectl scale`."
- "A pod being `Running` doesn't mean the Grid node registered; readiness matters."
- "More pods on one machine add no CPU; real speedup needs more machines or less contention."

## 4. In production
- Good sharding balances by **duration**, not by class count.
- Many shards at once need cluster capacity and pre-pulled images (5 GB each node).
- Grids are deployed with the official Helm chart, with autoscaling on the session queue (for example with KEDA), and hub and node versions pinned together.
- Shared test data limits parallelism: tests that change shared state interfere.
- A browser can crash mid-test; retries and per-node limits are part of the design.

---

# Lesson 8: Resources, probes and kubectl

## 1. Definitions
- **Request:** what the scheduler reserves; a pod only goes to a node with that much free. A request must be ≤ its limit.
- **Limit:** the ceiling. CPU over limit → **throttled** (slow, flaky tests). Memory over limit → **killed** (`OOMKilled`, exit code 137 = 128 + SIGKILL).
- **Units:** `250m` = quarter CPU; `512Mi` = 512 mebibytes.
- **Readiness probe:** "can it take traffic?" Failing → removed from the Service endpoints, **not restarted**.
- **Liveness probe:** "is it stuck?" Failing repeatedly → **container restarted**.
- **Startup probe:** protects slow starters from the liveness probe.
- **`READY 1/1`:** ready containers / total containers in the pod.
- **`CrashLoopBackOff`:** the container keeps crashing; Kubernetes waits longer between restarts.
- **Rolling update gating:** a new pod must become ready before the old one is stopped.

## 2. Commands
| Command | Meaning |
|---|---|
| `kubectl apply -f k8s/app.yaml` | Apply probes and resources. |
| `kubectl get pods -w` | Watch `READY` go `0/1` → `1/1` and the old pod terminate. |
| `kubectl describe pod -l app=petclinic \| grep -E -A4 "Last State"` | Why the previous container ended: `Reason: OOMKilled`, `Exit Code`. |
| `kubectl rollout undo deploy/petclinic` | Roll back to the previous version. |
| `kubectl rollout restart deploy/<name>` | Restart pods (to pick up new ConfigMap/Secret values). |
| `kubectl scale deploy/<name> --replicas=N` | Change replicas. |

The probe block we used: readiness and liveness `httpGet` on `/actuator/health` port 9090; requests `cpu: 250m, memory: 512Mi`; limit `memory: 1Gi`.

What we saw: with a 200Mi limit the new pod went `OOMKilled` within seconds → `CrashLoopBackOff`, while the old pod stayed `1/1 Running`; restoring `1Gi` made the new pod ready in about 8 s.

## 3. Interview points
- "Readiness controls traffic; liveness controls restarts. A readiness failure never restarts anything."
- "A failing new version doesn't replace a healthy old pod: the rolling update waits for readiness."
- "`OOMKilled` with exit code 137 means the memory limit is too low; `kubectl describe` shows it under Last State."
- "I set CPU requests so the scheduler spreads test pods, and memory limits so one pod can't take down a node."
- "Debugging order in Kubernetes: `get` → `describe` (Events) → `logs` → `exec`."

## 4. In production
- Namespaces have **quotas**; pods without requests may be rejected or evicted first.
- CPU limits on latency-sensitive apps are often avoided (throttling); memory limits are always set.
- Probes are tuned per app: too strict causes restart storms, too lax sends traffic to broken pods.
- Test Jobs set CPU **requests** so shards spread across nodes instead of stacking on one.
- `kubectl exec` and `get secret` are restricted; most debugging is logs and events.
- Autoscaling (HPA, KEDA) and node autoscaling handle bursts of test pods.

---

# Cross-cutting: the story in one minute
1. **Image:** a pinned, self-contained test image (browsers, dependencies, compiled tests; no secrets), built once and reused everywhere.
2. **Compose:** app + DB + tests with healthchecks; the exit code is the result.
3. **Kubernetes:** app and DB as Deployments + Services, settings in ConfigMap/Secret; tests as Jobs; nightly runs as a CronJob.
4. **Scale:** shards with Indexed Jobs and browsers with a Selenium Grid; limits and probes keep it stable.
5. **Be honest:** on this small suite the speedups were modest; the big wins are reproducibility, isolation and capacity on demand.

# Clean-up
```bash
kubectl delete job --all
kubectl scale deploy/chrome-node --replicas=0
minikube stop     # keeps the cluster
colima stop       # keeps images; restart with: colima start --cpu 6 --memory 10
```
