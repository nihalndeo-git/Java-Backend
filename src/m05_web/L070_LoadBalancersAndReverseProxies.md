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

## 7. Cheat-sheet

> - L4 forwards, L7 understands
> - Round robin · least connections · two choices · hash
> - Shallow health checks, drain on deploy
> - **#1 trap:** trusting `X-Forwarded-For` from anyone

## 8. Try it yourself

1. Make one server ten times slower. Compare the two algorithms.
2. Add "two random choices".
3. What should the balancer do when all health checks fail?
