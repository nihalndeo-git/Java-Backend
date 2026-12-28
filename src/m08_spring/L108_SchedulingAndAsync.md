# L108 · Scheduling and Async

| | |
|---|---|
| **Module** | Spring and Spring Boot |
| **Level** | core |
| **Code** | [`L108_SchedulingAndAsync.java`](./L108_SchedulingAndAsync.java) · `./run.sh 108` |

---

## 1. The problem in plain words

Some work should happen later or on the side: a nightly report, sending mail without making the user wait.

## 2. Scheduling

```java
@EnableScheduling
@Scheduled(cron = "0 0 2 * * *", zone = "Asia/Kolkata") void nightly() {}
@Scheduled(fixedDelay = 5000) void poll() {}      // 5 s after the previous run ENDS
@Scheduled(fixedRate  = 5000) void tick() {}      // every 5 s from the start
```

Spring cron has **six** fields, seconds first. By default the scheduler has a small pool (one thread unless configured): a slow job delays the others.

With several instances **each one runs the job**. Use a shared lock (ShedLock) or one scheduler.

## 3. Async

```java
@EnableAsync
@Async("mailExecutor") CompletableFuture<Void> send(...) {}
```
It is a proxy (lesson 106): self-calls run synchronously. Define the executor: size, **bounded queue**, rejection policy.

## 4. What is lost

The new thread has no transaction, no security context and no logging context unless you pass them. Exceptions from a `void` method go to a handler, not to the caller.

A restart loses queued work. If it must happen, store it (outbox, queue).

## 5. Traps

| Trap | Effect |
|---|---|
| Unbounded queue | memory grows, rejection never happens |
| Job longer than its interval | pile-up with rate, drift with delay |
| `@Async` for work that must not be lost | silently lost on deploy |
| No metrics | nobody notices the job stopped |

## 6. Interview questions

**Q1. `fixedRate` against `fixedDelay`?**
From start to start, against from end to start.

**Q2. Three instances, one nightly job?**
A distributed lock with expiry, and an idempotent job.

**Q3. What happens when the async queue is full?**
The rejection policy: fail, or run in the caller (natural backpressure).

## 7. Cheat-sheet

> - Bounded executor, named
> - One runner per job across instances
> - Durable work needs a durable queue
> - **#1 trap:** default pools

## 8. Try it yourself

1. Change the policy to abort and catch the rejection.
2. Compute start times for rate and delay with a 7 s job and 5 s setting.
3. How do you pass the request id to the worker?
