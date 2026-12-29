# L166 · Load Testing

| | |
|---|---|
| **Module** | Testing, DevOps and Observability |
| **Level** | core |
| **Code** | [`L166_LoadTesting.java`](./L166_LoadTesting.java) · `./run.sh 166` |

---

## 1. The problem in plain words

It works with one user. Load testing asks what happens with a thousand, and **where** it breaks first.

## 2. Kinds

| Test | Shape | Finds |
|---|---|---|
| Load | expected traffic | does it meet targets |
| Stress | ramp until failure | the breaking point and how it fails |
| Spike | sudden jump | scaling and queue behaviour |
| Soak | hours or days | leaks, filling disks |

## 3. Read percentiles, not averages

p95 = 95% of requests were faster. An average hides the slow tail, and users meet the tail often.

## 4. Coordinated omission

A tool that sends the next request only **after** the previous reply stops sending while the server stalls, so the stall is barely recorded. Use a fixed **arrival rate** (open model): k6 arrival-rate executors, Gatling open injection, wrk2.

## 5. In real backend work

Test against production-like data volumes; a query on 100 rows says nothing about 10 million. Watch the server too: CPU, memory, connection pool waits, GC, database locks. State the pass criteria **before** the run.

## 6. Traps

| Trap | Effect |
|---|---|
| Load generator is the bottleneck | you measure your laptop |
| Same id every request | everything comes from cache |
| No warm-up on the JVM | the first minute skews results |
| Testing third parties for real | you attack someone else |

## 7. Interview questions

**Q1. Throughput rises then latency explodes. Why?** A resource saturated and requests queue.

**Q2. Little's law?** Concurrency = throughput × latency.

## 8. Cheat-sheet

> - p50, p95, p99
> - Fixed arrival rate
> - Realistic data
> - **#1 trap:** averages

## 9. Try it yourself

1. Compute p99.9.
2. 200 requests a second at 250 ms needs how much concurrency? *(50.)*
