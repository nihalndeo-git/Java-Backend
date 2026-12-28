# L069 · Blocking, Non-blocking and Event Loops

| | |
|---|---|
| **Module** | Networking and HTTP |
| **Level** | advanced |
| **Asked in interviews** | often |
| **Code** | [`L069_BlockingNonBlockingAndEventLoops.java`](./L069_BlockingNonBlockingAndEventLoops.java) · `./run.sh 69` |

---

## 1. The problem in plain words

A server spends most of its time **waiting**: for the client, the database, another service. The question is what a thread does while it waits.

---

## 2. Three models

| Model | While waiting | Cost per idle connection | Code |
|---|---|---|---|
| Blocking, platform thread each | the thread sleeps | a whole thread stack | simple |
| **Event loop** (selector) | one thread watches thousands | a small object | callbacks, harder |
| **Virtual threads** | the virtual thread parks, the real one is reused | small | simple, looks blocking |

---

## 3. The event loop

```
loop:
  select()            which channels are ready?
  for each: accept / read / write what is possible, never wait
```

Netty, Node.js and nginx work like this.

**The one rule: never block the loop.** One slow call (a JDBC query, a `sleep`, a large computation) freezes **every** connection on that loop.

---

## 4. When does which win?

| Workload | Choice |
|---|---|
| Normal service with a database | virtual threads (or a classic pool) |
| Huge numbers of mostly idle connections, proxies | event loop |
| CPU-heavy | more cores; no I/O model helps |

Virtual threads do not create capacity downstream: 10,000 of them still share 20 database connections.

## 5. Interview answers

- **"Non-blocking against asynchronous?"** Non-blocking: the call returns at once, possibly with nothing. Asynchronous: you are told when the result is complete.
- **"Why can one thread serve 10,000 connections?"** Because they are almost all idle at any moment.

## 6. Cheat-sheet

> - Waiting is the cost, not computing
> - Event loop: never block it
> - Virtual threads: blocking style, cheap waiting
> - **#1 trap:** a blocking JDBC call on a reactive event loop

## 7. Try it yourself

1. Add `Thread.sleep(200)` inside the read branch. What happens to the total time?
2. Why can a `write` accept only part of the buffer?
3. Where would you put the CPU-heavy work of an event loop server?
