# Docker & Kubernetes for Test Suites: Revision Notes

**The sentence to be able to defend:** "I used containers to make test runs fast and reproducible."

- **Reproducible:** the test image pins the OS, JDK, browsers (Playwright) and all Maven dependencies. The same image runs on a laptop, in compose and in Kubernetes, and it runs offline (`mvn -o`).
- **Fast:** layer caching makes rebuilds seconds long, shards and Grid nodes run tests in parallel, and every run starts from a clean, throwaway environment.
- **Be honest about the numbers** (small suite, one 4-CPU minikube node): one Playwright pod took 17 s and 3 shards took 20 s. Selenium took 35 s with 1 browser node and 30 s with 3. Parallelism pays off on long suites and on clusters with many machines, not on 13 tests on one machine.

Repo files: `docker/petclinic/` (3 app Dockerfiles), `docker/tests/` (test-image Dockerfiles + `.dockerignore`), `docker/compose/compose.yml`, `k8s/*.yaml`.

---

## Lesson 1: images, Dockerfile, caching, multi-stage
- **Image** = read-only stack of layers. **Container** = an image plus one writable layer. Removing the container removes that layer (`docker diff` shows what changed).
- **Dockerfile:** `FROM` (base), `WORKDIR`, `COPY`, `RUN` (build time), `ENV`, `EXPOSE`, `CMD`/`ENTRYPOINT` (run time).
- **Layer cache:** order instructions from least to most frequently changing. A changed layer invalidates every layer after it. Copy `pom.xml` and download dependencies **before** copying `src`.
- **Multi-stage:** build in a fat image (`maven` + JDK), copy only the jar into a slim runtime image (`COPY --from=build`). PetClinic: v1 1.34 GB, v2 (cached) 1.39 GB, v3 (multi-stage, non-root) 574 MB.
- **Run as non-root** (`USER app`).
- **Secrets at build time:** `RUN --mount=type=secret,id=m2settings,target=/root/.m2/settings.xml`. The file exists only during that step. `COPY` then `rm` does **not** work, because earlier layers keep the file. `ENV`/`ARG` secrets show up in `docker history`.
- Build: `docker build --secret id=m2settings,src=$HOME/.m2/settings.xml -f <Dockerfile> -t <name:tag> <context>`.
- Don't casually `docker system prune`: it deletes build cache that took 20-40 minutes to create.

## Lesson 2: docker-compose
- A compose file describes services on one project network. **Service names are DNS names.**
- **`localhost` inside a container means that container.** `ports:` publishes to your Mac and is not needed for container-to-container traffic.
- **Started is not ready.** Use `healthcheck:` plus `depends_on: {svc: {condition: service_healthy}}`. `docker-compose up -d --wait` blocks until healthy.
- **`profiles: ["test"]`** keeps the test service out of a plain `up`. `docker-compose run --rm tests` runs it, and its exit code is the pass/fail result (0 = pass, curl 22 = HTTP error).
- Env var names must match what each program reads (Postgres image: `POSTGRES_PASSWORD`; PetClinic: `POSTGRES_URL/USER/PASS`, `SPRING_PROFILES_ACTIVE=postgres`; `SERVER_PORT` changes Spring's port).
- Validate with `docker-compose config`.

## Lesson 3: suites in containers
- **Playwright:** official image `mcr.microsoft.com/playwright/java:v<version>-noble`. **The tag must match the Playwright version in the pom** (1.65.0). Java inside may differ from the project (25 vs 17). The image is about 4-5 GB.
- Dev loop: mount the repo, `-v "$PWD":/work`. A bind mount maps a Mac folder into the container, and deletes inside it delete on the Mac.
- **Self-contained test image** (`docker/tests/Dockerfile.playwright`, `Dockerfile.selenium`): copy poms, `dependency:go-offline`, then copy `src`. Two gotchas:
  - `_remote.repositories` marker files make Maven refuse jars when the mirror's `settings.xml` is absent, so delete them at the end of the build.
  - The surefire JUnit provider is only downloaded when a test run starts, so run once with `-Dgroups=no-such-tag` during the build.
  - Prove it with `mvn -o` and no mounts. `.dockerignore` keeps `.git`, `apps` and `target` out of the build context.
- **Selenium:** browser in a separate container (`selenium/standalone-chromium`; the `chrome` image has no arm64 build). The test image needs no browser (997 MB, Java 17). Tests choose it with `REMOTE_URL` (`DriverFactory` uses `RemoteWebDriver` when set).
- **`--shm-size=2g`** (`shm_size` in compose) or Chrome crashes. Standalone node `maxSessions: 1` makes parallel classes queue.
- `HEADLESS=false` is needed to watch the browser (port 7900, password `secret`).
- **Reports and screenshots die with the container** unless you mount or copy them out (`-v` on `target/surefire-reports` and `target/failures`).
- Pin image tags in real projects (`latest` can change browser versions overnight).

## Lesson 4: volumes, networking, env, debugging
- **Named volume** (`-v pgdata:/path`) outlives containers. Without `-v`, an image that declares `VOLUME` (Postgres) gets a throwaway anonymous volume per container. These pile up; clean with `--rm`, `down -v`, `docker volume prune`.
- **DNS by name works only on user-defined networks** (compose creates one). The default bridge has none.
- Compose variables: shell env > `.env` > `${VAR:-default}`. `.env` values are literal text (stray characters become part of the value). Never commit `.env`. Env vars are readable with `docker inspect`.
- **Debug order:** `docker-compose ps -a` → `logs --tail N <svc>` → `exec`. In Java traces the **last** `Caused by:` is the root cause. Pass `-U` and `-d` to `psql`.

## Lesson 5: Kubernetes objects (minikube)
- **Declarative:** you describe desired state in YAML, `kubectl apply -f` sends it to the API server, and controllers keep reality matching it.
- **Cluster** = control plane (API server, etcd, scheduler, controllers) + **nodes** (kubelet runs containers). **Pod** = one or more containers sharing one IP; disposable. **Namespace** = partition for names/access/quotas. **Context** = which cluster `kubectl` talks to (`kubectl config current-context`).
- **Deployment → ReplicaSet → Pods.** Delete a pod and the ReplicaSet recreates it with a new name and IP. Updates are rolling (new pod ready before the old one stops).
- **Service:** stable name + virtual IP in front of pods chosen by **label selector**. Endpoints update automatically. Type `ClusterIP` is internal. A wrong label gives a Service with no endpoints (connection refused).
- **ConfigMap** (settings) and **Secret** (passwords; base64 is encoding, not encryption). Protection comes from RBAC, encryption at rest, and not committing them. Changing them does not restart running pods: use `kubectl rollout restart`.
- Create ConfigMaps/Secrets **before** the pods that use them, or you get `CreateContainerConfigError`.
- minikube's node has its own image store: `minikube image load <img>`. Use `imagePullPolicy: IfNotPresent`, because the `latest` tag defaults to `Always`.
- `kubectl port-forward svc/<name> <local>:<port>` is a debugging tunnel, not production exposure.
- Manifests: `k8s/db.yaml`, `config.yaml`, `app.yaml`.

## Lesson 6: Job and CronJob
- **Job** runs a pod to completion. Exit code 0 = succeeded; non-zero retries up to `backoffLimit`, then the Job fails. `restartPolicy: Never` is required.
- Jobs are immutable: delete before re-running. Files inside the pod disappear with it, so copy out reports.
- **CronJob** = Job template + cron schedule (`minute hour day-of-month month day-of-week`; "weekdays 02:30" = `30 2 * * 1-5`). `concurrencyPolicy: Forbid` skips a run if the previous one is still going. History limits keep the last N Jobs. Trigger manually: `kubectl create job --from=cronjob/<name> <job>`. Default time zone is the controller's (usually UTC).
- A pod's `/dev/shm` is 64 MB by default: mount an `emptyDir` with `medium: Memory`.
- Files: `job-pw.yaml`, `cronjob-pw.yaml`.

## Lesson 7: parallelism
- **Indexed Job** (`completions`, `parallelism`, `completionMode: Indexed`): each pod gets `JOB_COMPLETION_INDEX` (0, 1, 2) and runs its own shard of test classes. 13 tests ran as 4 + 5 + 4. `kubectl logs -l ... --prefix` shows only the last 10 lines per pod unless you add `--tail=-1`.
- **Selenium Grid:** the hub is one Deployment + Service (ports 4442/4443 event bus, 4444 for tests). Nodes are a second Deployment. Scale browsers with `kubectl scale deploy/chrome-node --replicas=N`. Keep hub and node versions identical.
- **Pod `Running` does not mean the node has registered with the hub.** That is why probes exist. More pods on one machine add no CPU.
- Files: `job-shards.yaml`, `grid.yaml`, `job-se.yaml`.

## Lesson 8: resources, probes, kubectl
- **requests** are reserved by the scheduler; **limits** are the ceiling. A request must be ≤ its limit (the API rejects it otherwise). CPU over the limit is throttled; memory over the limit is **killed** (`OOMKilled`, exit 137 = 128 + SIGKILL). `CrashLoopBackOff` = restarts with growing delays.
- **Readiness probe** fails → pod removed from the Service, not restarted. **Liveness probe** fails → container restarted. **Startup probe** protects slow starters. `httpGet` probes need no `curl` in the image.
- A failing new version never replaces a healthy old pod, because readiness gates the rolling update. `kubectl rollout undo deploy/<name>` goes back; re-applying the corrected file is cleaner.
- **kubectl cheat sheet:** `get` (`-A`, `-o wide`, `-o yaml`, `-l`), `describe` (read **Events**), `logs` (`-f`, `--tail`, `--prefix`), `exec`, `apply -f`, `delete`, `scale`, `rollout status|undo|restart`, `wait --for=condition=complete`, `port-forward`, `create job --from=cronjob/...`.

---

## Troubleshooting table (errors we actually hit)
| Symptom | Cause | Fix |
|---|---|---|
| `present, but unavailable` for a jar in offline Maven | `_remote.repositories` records a mirror that no longer exists | delete those files at end of build |
| `surefire-junit-platform ... absent` offline | provider downloaded only when tests start | run once with `-Dgroups=no-such-tag` in the build |
| curl exit 6 between containers | no DNS on default bridge, or Mac outside the network | use a user-defined network / service name |
| `role "root" does not exist` | `psql` defaults to the OS user | pass `-U` and `-d` |
| TLS handshake timeout on `docker pull` | network/CDN blip | re-run `docker pull` |
| `(END)` and `~` after `psql` in a pod | `less` pager on a TTY | press `q`, use `-P pager=off` |
| `requests must be <= limit` | invalid resources | fix the numbers |
| `OOMKilled` / `CrashLoopBackOff` | memory limit too low | raise the limit, `describe pod` for Reason and Exit Code |

## Clean-up commands
```bash
kubectl delete job --all          # finished Jobs in the current namespace
kubectl scale deploy/chrome-node --replicas=0
minikube stop                     # keeps the cluster, frees CPU/memory
colima stop                       # stops the Docker VM (images are kept)
```
