# L062 · TCP and UDP

| | |
|---|---|
| **Module** | Networking and HTTP |
| **Level** | core |
| **Asked in interviews** | very often |
| **Code** | [`L062_TCPAndUDP.java`](./L062_TCPAndUDP.java) · `./run.sh 62` |

---

## 1. The problem in plain words

The network delivers small packets, and it may lose them, swap them or deliver them twice.

- **TCP** hides that: everything arrives, in order, once.
- **UDP** passes it on as it is: quick, simple, no promises.

---

## 2. Mental model

TCP is a **phone call**: connect, talk, confirm, hang up. UDP is a **postcard**: write, drop in, done.

---

## 3. Comparison

| | TCP | UDP |
|---|---|---|
| Connection | yes, 1 round trip first | no |
| Lost data | sent again | your problem |
| Order | guaranteed | no |
| Message borders | **no: a stream of bytes** | yes, one packet = one message |
| Slows down when the network is full | yes | your problem |
| Used by | HTTP/1.1 and 2, databases, SSH | DNS, video calls, games, QUIC (HTTP/3) |

---

## 4. Under the hood: TCP

**Start:** `SYN` → `SYN-ACK` → `ACK`. Both sides exchange their starting numbers.

**Running:** each byte has a number; the receiver confirms. No confirmation → send again.
- *Flow control:* the receiver says how much space it has (backpressure).
- *Congestion control:* the sender begins slowly and speeds up until loss appears.

**End:** `FIN` in both directions. Whoever closes first stays in `TIME_WAIT` for a while, so that late packets do not land in a new connection.

---

## 5. The most frequent programming mistake

`write` twice does **not** mean `read` twice. The program shows: `PAY 100` + `PAY 200` arrive as `PAY 100PAY 200`; and a read may return just a part.

So every protocol on top of TCP needs a rule for where a message ends:
1. **Length first** (HTTP/2, Kafka, databases)
2. **Separator** (`\r\n` in HTTP/1.1 headers, Redis)
3. **Closing the connection** (HTTP/1.0)

And: check the length before you reserve memory for it.

---

## 6. Distance and speed

`throughput ≤ window / round trip time`. With 64 KB: about 500 Mbit/s at 1 ms, about 5 Mbit/s at 100 ms. That is why modern systems enlarge the window, and why a CDN near the user helps.

---

## 7. Traps

| Trap | Effect |
|---|---|
| "One read = one message" | works on your own machine, breaks in production |
| New connection per request | a round trip each time, plus thousands of `TIME_WAIT` |
| Nagle + delayed ACK | mysterious 40 ms with small messages; `TCP_NODELAY` |
| No read timeout | the other side was unplugged: you wait forever |
| UDP packets over about 1200 bytes | get split up, and one lost piece loses everything |

---

## 8. Interview questions

**Q1. Why three steps and not two?**
Both sides must know that their own starting number arrived. With two, the server would not know this.

**Q2. When UDP?**
When late data is worthless (voice, position in a game), or when one question and one answer are enough (DNS).

**Q3. What is head-of-line blocking?**
One lost packet holds back everything after it, although that has already arrived. This is the reason for HTTP/3 over QUIC (lesson 66).

**Q4. "Connection refused" against "connection timed out"?**
Refused: the machine answers, but nobody listens on the port. Timeout: no answer at all; usually a firewall or a wrong address.

---

## 9. Cheat-sheet

> - TCP: reliable stream, no message borders
> - UDP: single packets, no promises
> - Length prefix + upper limit
> - **#1 trap:** one `write` = one `read`

---

## 10. Try it yourself

1. Change the framing to "separator `\n`". What if the message contains a `\n`? *(Escape it, or use a length.)*
2. Estimate the packets for 10 % loss each way. *(1 / (0.9 · 0.9) ≈ 1.23 per message.)*
3. Look at `ss -tan` while a program runs, and find `ESTABLISHED` and `TIME_WAIT`.
