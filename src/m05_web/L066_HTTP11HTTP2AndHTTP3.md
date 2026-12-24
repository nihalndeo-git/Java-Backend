# L066 · HTTP/1.1, HTTP/2 and HTTP/3

| | |
|---|---|
| **Module** | Networking and HTTP |
| **Level** | core |
| **Asked in interviews** | often |
| **Code** | [`L066_HTTP11HTTP2AndHTTP3.java`](./L066_HTTP11HTTP2AndHTTP3.java) · `./run.sh 66` |

---

## 1. The problem in plain words

Methods, status codes and headers mean the same in all three versions. What differs is **how they are transported**. A modern page needs 100 files, and each version removes a queue that the previous one still had.

---

## 2. Mental model

- **1.1:** a checkout where one customer is served at a time. Browsers open 6 checkouts.
- **2:** one checkout that works on all baskets at the same time, item by item. But there is one conveyor belt: if it stops, everyone waits.
- **3:** every basket has its own belt.

---

## 3. Comparison

| | HTTP/1.1 | HTTP/2 | HTTP/3 |
|---|---|---|---|
| Transport | TCP | TCP | **QUIC** (UDP) |
| Format | text | binary frames | binary frames |
| At the same time per connection | 1 | many streams | many streams |
| Headers | complete each time | HPACK | QPACK |
| Queue in HTTP | yes | no | no |
| Queue in the transport | yes | **yes** | no |
| Before the first request | 2 round trips (TLS 1.3) | 2 | 1, or 0 |

---

## 4. Under the hood

**HTTP/2** cuts everything into frames with a 9-byte header: length, type, flags, **stream number**. Answers are mixed on the line and sorted out by the number.

**HPACK:** both sides keep the same table. A cookie of 400 bytes is sent once, afterwards one number is enough.

**QUIC** brings TCP's work (confirmation, repetition, congestion) into the program, with TLS 1.3 built in. Order holds only **per stream**. The connection is recognised by an id, not by the IP address: changing from Wi-Fi to mobile does not break it.

---

## 5. Watch it happen

- 120 small files, 50 ms round trip: 1200 ms with 6 connections, 60 ms with HTTP/2 (without transfer time).
- One slow file in front: over a single 1.1 connection, the second waits 610 ms instead of 60.
- One lost packet: with HTTP/2 all three streams wait, with HTTP/3 only the one concerned.

This is a calculation model. In reality, bandwidth and priorities reduce the difference.

---

## 6. Consequences for the backend

- gRPC needs HTTP/2, also through every proxy in between.
- **Load balancing:** HTTP/2 holds **one** long connection. A balancer working on connections (L4) sends everything to one server. Use one that understands requests (L7), or balance in the client. A classic in Kubernetes with gRPC.
- Often: HTTP/3 or 2 outside, HTTP/1.1 with a connection pool inside. That is fine.
- Old tricks (bundling everything into one file, several domains for images) are less useful or even harmful with HTTP/2.

---

## 7. Traps

| Trap | Effect |
|---|---|
| "HTTP/2 removes head-of-line blocking" | only in HTTP, not in TCP |
| Server push | removed from Chrome; use `103 Early Hints` or preload |
| Port 443/**UDP** closed | HTTP/3 silently falls back to 2 |
| Unlimited streams | "rapid reset" attacks; limit them and update the server |

---

## 8. Interview questions

**Q1. Why is HTTP/3 built on UDP?**
TCP sits in the operating systems and in network devices, and can hardly be changed. UDP is let through, and everything else is done by QUIC in the program.

**Q2. How does a browser know that a server can do HTTP/3?**
Through the header `Alt-Svc: h3=":443"` on the first answer, or a DNS record (HTTPS type). HTTP/2 is agreed in the TLS handshake (ALPN).

**Q3. When does HTTP/3 help most?**
On mobile networks with loss and changing addresses. Hardly at all inside a data centre.

---

## 9. Cheat-sheet

> - Same meaning, different transport
> - 2: frames + streams + HPACK; 3: + QUIC, no TCP queue
> - One long connection → L7 balancing
> - **#1 trap:** gRPC behind an L4 balancer

---

## 10. Try it yourself

1. `curl -sI --http2 https://example.com | head -1`. Which version answers?
2. How does the result change for 120 files at a round trip of 5 ms? *(6 connections: 20 rounds of 15 ms = 300 ms, against 15 ms.)*
3. Write a frame of type HEADERS (type 1).
