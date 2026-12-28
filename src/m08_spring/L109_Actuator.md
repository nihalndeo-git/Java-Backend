# L109 · Actuator

| | |
|---|---|
| **Module** | Spring and Spring Boot |
| **Level** | core |
| **Code** | [`L109_Actuator.java`](./L109_Actuator.java) · `./run.sh 109` |

---

## 1. The problem in plain words

In production you cannot attach a debugger to ask "are you alive, what are you doing?". **Actuator** answers over HTTP.

## 2. Endpoints worth knowing

| Endpoint | Shows |
|---|---|
| `/actuator/health` | up or down, with components |
| `/actuator/health/liveness`, `/readiness` | for the orchestrator |
| `/actuator/metrics`, `/prometheus` | numbers |
| `/actuator/info` | build and version |
| `/actuator/loggers` | change log levels live |
| `/actuator/threaddump`, `/heapdump` | diagnosis |

Only `health` is exposed over HTTP by default:

```yaml
management:
  endpoints.web.exposure.include: health,info,prometheus
  server.port: 9090          # a separate, internal port
```

## 3. Metrics with Micrometer

```java
Counter.builder("orders.placed").tag("channel", "web").register(registry).increment();
registry.timer("payment.time").record(() -> gateway.charge(order));
```
Keep tag values few: a user id as a tag creates a series per user.

## 4. Liveness against readiness

**Liveness** false → restart me. **Readiness** false → stop sending traffic. A database outage should affect readiness at most; restarting the app does not fix a database.

## 5. Traps

| Trap | Effect |
|---|---|
| Exposing `*` publicly | heap dumps with secrets |
| External services in liveness | restart storm |
| Health check that is slow | false failures |
| Metrics nobody alerts on | decoration |

## 6. Interview questions

**Q1. What do you monitor first?**
Request rate, error rate, latency percentiles, saturation (pools, memory, CPU).

**Q2. How do you debug a hanging service?**
Thread dump: look for many threads waiting on the same lock or pool.

**Q3. Counter, gauge, timer?**
Only rising; current value; count plus duration.

## 7. Cheat-sheet

> - Expose little, on an internal port
> - Liveness is narrow
> - Few tag values
> - **#1 trap:** public heapdump

## 8. Try it yourself

1. Add a disk space component to readiness.
2. Why are percentiles better than the average here?
3. Which endpoint helps with a memory leak?
