# L162 · Monolith or Microservices

| | |
|---|---|
| **Module** | Distributed Systems |
| **Level** | core |
| **Code** | [`L162_MonolithOrMicroservices.java`](./L162_MonolithOrMicroservices.java) · `./run.sh 162` |

---

## 1. The problem in plain words

Microservices solve problems of **teams and independent scaling**, and charge you in network failures, distributed data and operations. Small teams often pay without receiving.

## 2. The options

| | Monolith | **Modular monolith** | Microservices |
|---|---|---|---|
| Deploy | one | one | many |
| Calls | in memory | in memory, through module interfaces | network |
| Data | one database | separate schemas | one per service |
| Transactions | easy | easy | sagas |

A modular monolith is the usual good start.

## 3. When to split

Teams blocking each other's releases; one part needing very different scaling or reliability; different security boundary; a genuinely different technology.

Split along **business capabilities**, not technical layers.

## 4. The distributed monolith

Services that share a database, must deploy together, or call each other in long chains. All the costs, none of the benefits.

## 5. Migrating

**Strangler fig:** put a router in front, move one capability at a time, and keep the old path until the new one is proven.

## 6. In real backend work

Before splitting you need: CI/CD, central logs, tracing, alerting and someone on call per service.

## 7. Traps

| Trap | Effect |
|---|---|
| A service per table | chatty and coupled |
| Shared database | no independent change |
| Synchronous chains | latency adds, availability multiplies down |

## 8. Interview questions

**Q1. How do you find boundaries?** Domain-driven design's bounded contexts; data that changes together stays together.

**Q2. Why not microservices for a startup?** The boundaries are not yet known, and moving them across a network is expensive.

## 9. Cheat-sheet

> - Modules first
> - Split for team or scaling reasons
> - Own your data
> - **#1 trap:** distributed monolith

## 10. Try it yourself

1. Sketch modules for an e-commerce monolith.
2. Which call chain in it must not be synchronous?
