# Roadmap: Real-Time Messaging Platform

Microservices + Spring Boot + Jakarta EE + WebSockets + JWT + CI/CD.
Four independently deployable services, each with its own database and pipeline,
communicating over REST (sync) and JMS (async).

---

## Architecture Overview

| Service | Tech | Responsibility |
|---|---|---|
| `auth-service` | Spring Boot | Registration, login, JWT issuing/refresh, user profile |
| `chat-service` | Spring Boot | Chat rooms, message persistence, WebSocket/STOMP endpoint |
| `notification-service` | **Jakarta EE (Open Liberty/WildFly) + JMS** | Async notifications (offline message alerts, email/push triggers) — the deliberate Java EE piece |
| `chat-frontend` | React + Vite (`@stomp/stompjs`) | Browser client: REST for history/rooms, STOMP over WebSocket for live messages |

Plus `gateway-service` (Spring Cloud Gateway) as the single entry point:
JWT validation at the edge, routing to all services above.

Service discovery is **Kubernetes-native DNS** (`service-name.namespace.svc.cluster.local`).
Eureka was evaluated and deliberately skipped as unnecessary for a K8s-native deployment.

Communication:

- **Synchronous**: `gateway-service` → `auth-service` / `chat-service` via REST (`WebClient`).
- **Asynchronous**: `chat-service` publishes a "message sent" event to a JMS queue
  (`notifications.queue`, ActiveMQ Artemis) → `notification-service` consumes it via an
  **MDB** and handles offline-user notification logic.

Technology responsibility matrix (kept explicit to avoid overlap):

| Technology | Purpose |
|---|---|
| REST | Request/response APIs |
| WebSocket/STOMP | Real-time client communication |
| PostgreSQL | Persistent chat data |
| ActiveMQ Artemis/JMS | Asynchronous service-to-service events |
| MDB | Consume notification events |
| JWT | Stateless authentication/authorization |
| Redis | Shared state / rate limiting / token revocation |

---

## Current Status (repo reality check)

Done or in progress:

- ✅ `chat-service` Spring Boot 4.1 (Java 25) on PostgreSQL (`chat_db`) — **Phase 2 core complete**
  - REST: users, rooms, members (DTO-mapped), messages (validated, paginated), message status (`PATCH /api/messages/{id}/status`)
  - WebSocket/STOMP: `/ws`, `/app/chat.send` → `/topic/rooms/{roomId}` — verified end-to-end
  - JMS producer: `MessageSentEvent` → `notifications.queue` via Artemis starter + Jackson-3 JMS converter; degrades gracefully when broker is down
  - Error handling: `@RestControllerAdvice` (404/409/400/500), duplicate username/email → 409
  - CORS for Vite dev server; known debt from earlier (dup pom dep) fixed
- ✅ `auth-service` Spring Boot 4.1 (Java 25) on PostgreSQL (`auth_db`) — **Phase 1 complete**
  - `POST /api/auth/register|login|refresh`, `GET /api/auth/me`
  - JWT access (15 min) + refresh (7 d), HS256 via jjwt 0.12.6; token-type separation enforced
  - BCrypt password hashing (`spring-security-crypto` only, no Spring Security yet)
  - Validation, 401/409 error mapping, unit tests for JwtService (tamper/expiry/type confusion)
  - Verified: register/login-by-email/bad-password-401/refresh/refresh-as-access-rejected/dup-register-409
- ✅ `chat-frontend` React + Vite + `@stomp/stompjs` — works against current chat-service API shapes
  - ⚠️ Still sends hardcoded rooms/senderId and no auth header — needs wiring to auth-service next
- ⚠️ Known debt / next integration steps:
  - Frontend: replace hardcoded senderId with login flow; attach Bearer token to REST + STOMP CONNECT
  - chat-service still owns local users — swap to JWT-derived identity (validate locally with shared secret) in Phase 5 prep
  - Artemis broker not running locally yet — needed before Phase 3 consumer work

Not started: `notification-service`, `gateway-service`, k8s/, ansible/, Jenkins pipelines.

---

## Phase 1: `auth-service` (Week 1)

- Spring Boot, Spring Data JPA, PostgreSQL (own DB — `authdb`).
- Endpoints: `POST /register`, `POST /login`, `POST /refresh`, `GET /me`.
- Issues JWTs (access + refresh) signed so other services can verify independently —
  decentralized auth verification, no central session store.
- BCrypt password hashing, input validation (`jakarta.validation`).
- Dockerized independently; own Jenkinsfile stage/pipeline.
- **Migration**: move user identity/profile out of `chat-service` into here.

**Deliverable:** standalone, independently deployable auth microservice with its own DB and CI pipeline.

## Phase 2: `chat-service` (Weeks 2–3)

- Own DB (`chatdb`) — rooms, messages, message status.
- REST APIs: `POST /rooms`, `GET /rooms/{id}/messages`, `POST /messages`.
- WebSocket/STOMP endpoint (`/ws`), broker-backed (Redis Pub/Sub or RabbitMQ STOMP relay)
  so multiple pods share broadcast state — horizontally scalable.
- Verifies JWT locally (stateless, no round-trip to auth-service).
- Publishes events to JMS on new message: sends to `notifications.queue`
  when the recipient is offline.

**Deliverable:** independently scalable, stateless chat microservice emitting domain events
instead of calling other services synchronously for non-critical work.

## Phase 3: `notification-service` — the Java EE component (Weeks 4–5)

1. **Runtime**: Open Liberty or WildFly (real Jakarta EE application servers) instead of
   Spring Boot's embedded Tomcat.
2. **JMS (`jakarta.jms`)**: `@MessageDriven` bean listening on `notifications.queue`.
3. **CDI**: `@Inject`, `@ApplicationScoped` beans for notification logic (not Spring DI).
4. **JAX-RS (`jakarta.ws.rs`)**: REST endpoint `GET /notifications/{userId}` using
   `@Path`, `@GET`, `@Produces`.
5. **JPA (`jakarta.persistence`)**: container-managed `EntityManager`, own DB (`notifdb`)
   — no Spring Data repositories.
6. **Bean Validation (`jakarta.validation`)**: validate incoming payloads.

**Deliverable:** working Jakarta EE microservice — MDB + JAX-RS + CDI + container-managed
JPA — containerized and in the same CI/CD pipeline as the Spring Boot services.

## Phase 4: `gateway-service` (Week 6)

- Spring Cloud Gateway as single entry point.
- Routes: `/api/auth/**` → `auth-service`; `/api/chat/**`, `/ws` → `chat-service`;
  `/api/notifications/**` → `notification-service`.
- Global JWT filter validates tokens once; downstream services trust headers
  (`X-User-Id`, `X-Roles`).
- Centralized rate limiting (Redis-backed) and CORS.

**Deliverable:** one entry point in front of 3+ independently deployable services.

## Phase 5: Security — Spring Security + JWT (Week 7)

- `auth-service` issues tokens; `chat-service` and `gateway-service` verify statelessly.
- `notification-service` verifies via a JAX-RS `ContainerRequestFilter` — same security
  pattern implemented in both stacks.
- WebSocket CONNECT-frame JWT validation in `chat-service` (frontend attaches token).
- Token revocation via Redis shared across services.

## Phase 6: CI/CD — Jenkins, Docker, Kubernetes (Weeks 8–9)

- Four separate Dockerfiles (Spring services on JRE-slim; notification-service on an
  Open Liberty/WildFly base image). Frontend built as static assets served via nginx image.
- Per-service Jenkins pipelines: build/test/push each service independently.
- K8s: one Deployment + Service per microservice, Ingress → gateway-service,
  ConfigMap/Secret per service, HPA per service (scale chat-service independently of
  notification-service under load).
- ActiveMQ Artemis as its own StatefulSet so JMS traffic survives pod restarts.
- Ansible stage inside the Jenkinsfile itself (`ansible-playbook deploy-app.yml`) —
  Build → Test → Docker Build/Push → Ansible-driven K8s deploy/config as ONE pipeline.

## Phase 7: Ansible Cluster Provisioning + Disaster Recovery (Week 10)

1. **Cluster provisioning** — playbooks provisioning K8s from bare VMs
   (kubeadm init, CNI, node join). Run before the app pipeline exists.
2. **App-config automation invoked BY Jenkins** — `deploy-app.yml`,
   `configure-secrets.yml`: template manifests, roll out Deployments, manage
   Secrets/ConfigMaps via the Ansible `k8s` module.
3. **Disaster recovery workflows**
   - etcd snapshot backup/restore (scheduled `etcdctl snapshot save` + restore playbook)
   - Velero for resource + PV backup/restore to S3/MinIO
   - Automated PostgreSQL backups with restore playbook — all three DBs
     (`authdb`, `chatdb`, `notifdb`)
   - DR check specifically for Artemis broker (message durability across restarts)
4. **High availability** — multi-master control plane (or documented single-master trade-off),
   pod anti-affinity, PodDisruptionBudgets.
5. **Prove it** — chaos test: kill node/pod, run recovery playbook, time it;
   document actual RTO/RPO numbers.

**Deliverable:** `ansible-playbook provision-cluster.yml` builds a cluster from bare VMs;
Jenkins calls the Ansible deploy stage every release; tested, timed DR runbook.

---

## Repo Structure (target)

```
Realtime-chat-application/
├── auth-service/              # Spring Boot          (Phase 1)
├── chat-service/              # Spring Boot          (Phase 2) — exists, refactoring
├── chat-frontend/             # React + Vite + STOMP — exists, tracks phases 2–7
├── notification-service/      # Jakarta EE           (Phase 3)
├── gateway-service/           # Spring Cloud Gateway (Phase 4)
├── k8s/
│   ├── auth-service/
│   ├── chat-service/
│   ├── notification-service/
│   └── gateway-service/
├── ansible/
├── Jenkinsfile(s)
└── docs/
    ├── ROADMAP.md             # this file
    ├── architecture-diagram.png
    ├── event-flow.png         # JMS event: chat-service -> notification-service
    ├── auth-flow.png
    └── dr-runbook.md
```

---

## Resume Bullet → Roadmap Mapping

| Resume Bullet | Covered In |
|---|---|
| Real-time messaging with Spring Boot, WebSockets, stateless REST | Phase 2: STOMP/WebSocket + REST, broker-backed multi-pod scaling, stateless JWT |
| Secured endpoints with Spring Security + JWT sessions | Phase 5 across all four services incl. JAX-RS filter equivalent |
| Unified CI/CD via Jenkins, Docker, Kubernetes, Ansible | Phase 6: per-service Dockerfiles + Jenkins + Ansible stage inside the pipeline |
| K8s provisioning via Ansible + disaster recovery workflows | Phase 7: kubeadm-from-VMs playbooks, etcd/Velero/DB backups, timed chaos tests, HA |

## Skill-to-JD Mapping

| JD Skill | Where genuinely demonstrated |
|---|---|
| Spring Boot | `auth-service`, `chat-service`, `gateway-service` |
| Microservices | 4 independently deployable/scalable services, own DBs, async decoupling via JMS |
| Lightweight Architecture | Stateless JWT, embedded servers, centralized cross-cutting concerns at gateway |
| Java Enterprise Edition | `notification-service` on Open Liberty/WildFly: real JMS (MDB), JAX-RS, CDI, container-managed JPA |

## Timeline

| Week | Focus |
|---|---|
| 1 | `auth-service` (+ user migration out of chat-service) |
| 2–3 | `chat-service` refactor + REST/WebSocket + broker + JMS producer |
| 4–5 | `notification-service` (Jakarta EE: MDB, JAX-RS, CDI, JPA) |
| 6 | `gateway-service` |
| 7 | Security across all services |
| 8–9 | Docker, per-service Jenkins pipelines, K8s + HPA |
| 10 | Ansible provisioning + DR, load testing, documentation |

## Interview-Readiness Notes

- Explain **why** services are split this way: independent scaling, independent deploys,
  failure isolation (notifications vs core chat).
- **JMS vs WebSocket**: WebSocket is for live connected clients; JMS/MDB handles durable
  async work (offline users) — different problems, both present here.
- Contrast **Spring DI vs CDI** and **Spring MVC vs JAX-RS** in one sentence each —
  that's the actual test of "do you know Java EE or just Spring."
