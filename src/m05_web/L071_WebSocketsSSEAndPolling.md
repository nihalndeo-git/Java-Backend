# L071 · WebSockets, SSE and Polling

| | |
|---|---|
| **Module** | Networking and HTTP |
| **Level** | core |
| **Asked in interviews** | often |
| **Code** | [`L071_WebSocketsSSEAndPolling.java`](./L071_WebSocketsSSEAndPolling.java) · `./run.sh 71` |

---

## 1. The problem in plain words

In HTTP the client asks and the server answers. How does the server tell the client something **new**?

---

## 2. The four ways

| Way | How | Delay | Cost | Direction |
|---|---|---|---|---|
| Short polling | ask every N seconds | up to N | many empty requests | client asks |
| Long polling | server holds the request until there is news | small | one waiting request per client | client asks |
| **SSE** | one response that never ends, text events | small | one connection | server → client |
| **WebSocket** | upgraded to a two-way message channel | small | one connection, stateful | both |

---

## 3. Choosing

- Rare updates, delay fine → **polling**. It is the simplest and survives everything.
- Feed, notifications, progress, **token streaming from an LLM** → **SSE**. Plain HTTP, the browser reconnects and sends `Last-Event-ID`.
- Chat, games, collaborative editing → **WebSocket**.

## 4. The SSE format

```
id: 42
event: price
data: {"symbol":"X","value":10}
          <- an empty line ends the event
```

## 5. What long-lived connections cost

| Issue | Answer |
|---|---|
| Proxies close idle connections | heartbeats |
| Servers are now **stateful** | a shared pub/sub so any node can deliver |
| Deploys cut everyone off at once | drain gradually; reconnect with **backoff and jitter** |
| Missed messages while disconnected | sequence ids and replay |

## 6. In real backend work

In Spring: `SseEmitter` for server-sent events, `@MessageMapping` or a `WebSocketHandler` for WebSockets, `DeferredResult` for long polling. Behind nginx, turn response buffering off for SSE and raise the idle timeout, or events arrive late in one lump.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Keeping connections in one instance's memory | a message produced elsewhere never arrives |
| No heartbeat | dead connections stay open |
| No authentication refresh | a socket outlives the user's permission |
| Unbounded send buffer for a slow client | memory grows until the crash |

---

## 8. Interview questions

**Q1. How does a WebSocket start?**
As an HTTP request with `Upgrade: websocket`; the server answers `101 Switching Protocols`, then both send frames on the same TCP connection.

**Q2. How do you push to a user connected to another server?**
A pub/sub channel (Redis, Kafka): every server subscribes for its connected users.

**Q3. Why SSE for LLM answers?**
One direction, plain HTTP, works through proxies, and tokens arrive as they are produced.

---

## 9. Cheat-sheet

> - Simplest that meets the delay: polling → SSE → WebSocket
> - One way → SSE · two way → WebSocket
> - Ids for replay, heartbeats, jittered reconnect
> - **#1 trap:** WebSocket for a page that updates once a minute

## 10. Try it yourself

1. Halve the polling interval. Recompute requests and delay.
2. Reconnect with `Last-Event-ID: 1`. What arrives?
3. 100,000 clients reconnect after a deploy. What spreads them out?
