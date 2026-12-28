# L070 · Load Balancers and Reverse Proxies

| | |
|---|---|
| **Module** | Networking and HTTP |
| **Level** | core |
| **Asked in interviews** | often |
| **Code** | [`L070_LoadBalancersAndReverseProxies.java`](./L070_LoadBalancersAndReverseProxies.java) · `./run.sh 70` |

---

## 1. The problem in plain words

One server is not enough, and it will die one day. Put something in front that spreads requests over several and stops sending to the broken ones.

A **forward proxy** acts for clients; a **reverse proxy** acts for servers. A load balancer is a reverse proxy whose job is spreading load.

---

## 2. Layer 4 or layer 7

| | L4 | L7 |
|---|---|---|
| Looks at | addresses and ports | the HTTP request |
| Can | forward connections | route by path, terminate TLS, retry, add headers |
| Cost | very cheap | more work |

---

## 3. Choosing a server

| Algorithm | Good when | Weak when |
|---|---|---|
| Round robin | requests and servers are alike | some requests are much slower |
| Least connections | durations differ | a failing server answers fast and looks idle |
| Two random choices | large fleets, several balancers | |
| Hash of a key | stickiness, cache locality | hot keys |

---

## 4. Health checks

- **Liveness:** is the process running? **Readiness:** should it get traffic now?
- Remove after several failures, add back after several successes, to avoid flapping.
- A deep check that tests the database can mark **every** server unhealthy at once. Keep it shallow, or fail open when all are down.

---

## 5. Behind a proxy

Your server sees the proxy's address. The client address is in `X-Forwarded-For`, which a client can also **forge**: trust only the entries added by your own proxies, reading from the right.

Deploys need **draining**: stop new requests, let running ones finish, then stop.

## 6. Interview answers

- **"Is the load balancer not a single point of failure?"** Run two or more, with a floating address or DNS.
- **"Sticky sessions?"** They work, but a dead server loses them and load skews. Keep state outside (lesson 67).

## 7. In real backend work

Typical chain: DNS → cloud L4 balancer → nginx, Envoy or a Kubernetes Ingress (L7) → pods. In Kubernetes the readiness probe decides whether a pod receives traffic and the liveness probe whether it is restarted. Spring Boot exposes both through Actuator, and `server.shutdown=graceful` drains requests.

---

## 8. Traps

| Trap | Effect |
|---|---|
| Liveness probe that checks the database | a database blip restarts every pod |
| No draining on deploy | users see 502 |
| Retries at the balancer for POST | duplicated actions |
| Long-lived connections (HTTP/2, gRPC) behind L4 | all requests stick to one backend |

---

## 9. Interview questions

**Q1. 502 against 504?**
502: the backend answered badly or refused. 504: it did not answer in time.

**Q2. How does the balancer itself scale?**
Several instances behind DNS or anycast, with a floating address for failover.

**Q3. Where do you terminate TLS?**
Usually at the L7 proxy, which can then route by path; re-encrypt to the backends if the network is not trusted.

---

## 10. Cheat-sheet

> - L4 forwards, L7 understands
> - Round robin · least connections · two choices · hash
> - Shallow health checks, drain on deploy
> - **#1 trap:** trusting `X-Forwarded-For` from anyone

## 11. Try it yourself

1. Make one server ten times slower. Compare the two algorithms.
2. Add "two random choices".
3. What should the balancer do when all health checks fail?
