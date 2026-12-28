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

## 6. Cheat-sheet

> - Simplest that meets the delay: polling → SSE → WebSocket
> - One way → SSE · two way → WebSocket
> - Ids for replay, heartbeats, jittered reconnect
> - **#1 trap:** WebSocket for a page that updates once a minute

## 7. Try it yourself

1. Halve the polling interval. Recompute requests and delay.
2. Reconnect with `Last-Event-ID: 1`. What arrives?
3. 100,000 clients reconnect after a deploy. What spreads them out?
