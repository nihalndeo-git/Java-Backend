# L161 · Service Discovery and API Gateways

| | |
|---|---|
| **Module** | Distributed Systems |
| **Level** | core |
| **Code** | [`L161_ServiceDiscoveryAndAPIGateways.java`](./L161_ServiceDiscoveryAndAPIGateways.java) · `./run.sh 161` |

---

## 1. The problem in plain words

Instances come and go with every deploy and scale event. Callers need to find the healthy ones, and outside clients need one front door.

## 2. Service discovery

| | How |
|---|---|
| Client-side | ask a registry (Consul, Eureka) and pick an instance |
| Server-side | call one stable name; a load balancer picks |

In Kubernetes a `Service` name resolves to a stable virtual address over the ready pods.

**Health checks:** *liveness* (restart me?) and *readiness* (send me traffic?).

## 3. API gateway

One entry point that handles: routing, TLS, authentication, rate limits, request size limits, logging, CORS. A **backend for frontend** is a gateway shaped for one kind of client.

## 4. Load balancing choices

Round robin, least connections, random of two, or consistent hashing for stickiness.

## 5. In real backend work

Keep the gateway **thin**. Business rules there turn it into a new monolith owned by nobody. Services must still authorise: the gateway knows who you are, not whether this order is yours.

## 6. Traps

| Trap | Effect |
|---|---|
| Liveness check that tests the database | every pod restarts when the database blips |
| Stale DNS cached forever | calls to dead instances |
| Internal services trusting all traffic | one breach reaches everything |

## 7. Interview questions

**Q1. Liveness against readiness?** Liveness: is the process stuck? Readiness: can it serve now?

**Q2. Is a gateway a single point of failure?** Only if you run one.

## 8. Cheat-sheet

> - Discover, then balance over healthy instances
> - Gateway: cross-cutting concerns only
> - Authorise in the service
> - **#1 trap:** liveness with dependencies

## 9. Try it yourself

1. Add least-connections balancing.
2. Add a per-client rate limit to the gateway.
