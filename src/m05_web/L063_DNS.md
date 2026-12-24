# L063 · DNS

| | |
|---|---|
| **Module** | Networking and HTTP |
| **Level** | basic |
| **Asked in interviews** | often, also in system design |
| **Code** | [`L063_DNS.java`](./L063_DNS.java) · `./run.sh 63` |

---

## 1. The problem in plain words

People remember `example.com`, computers need `93.0.0.1`. DNS is the phone book of the internet: spread over the whole world, and asked before almost every connection.

---

## 2. Mental model

You look for a person in a large company. Reception knows the departments, the department knows the teams, the team knows the person. Nobody knows everything, but everyone knows **who to ask next**. And you note the answer for next time.

---

## 3. The way of a question

```
program ─► operating system cache ─► resolver (provider, 8.8.8.8)
                                        ├─► root server:     "ask com"
                                        ├─► com server:      "ask example.com"
                                        └─► example server:  "93.0.0.1, valid for 300 s"
```
Names are read from **right to left**. The resolver does the work and caches; the program asks only once.

---

## 4. Record types

| Type | Contains |
|---|---|
| **A** / AAAA | IPv4 / IPv6 address |
| **CNAME** | "is another name for ..." |
| **NS** | which server is responsible |
| **MX** | mail server |
| **TXT** | text, for example proof of ownership, SPF |

A CNAME may not stand at the top of a domain (`example.com`) beside other records. That is why providers offer ALIAS or ANAME.

---

## 5. TTL: the most important number

The answer says how many seconds it may be remembered.

| TTL | Advantage | Disadvantage |
|---|---|---|
| long (1 day) | fast, few questions | changes take a day |
| short (60 s) | fast failover | more questions, more latency |

**Before moving a server:** lower the TTL days before, move, watch, raise it again. In the program, 299 seconds after the move visitors still go to the old server: keep it running!

---

## 6. The Java trap

The JVM has its **own** cache for addresses (`networkaddress.cache.ttl`; 30 s by default without a security manager). In addition, a **connection pool** holds connections to the old address, and never asks DNS again as long as they live. So set a maximum lifetime for connections (HikariCP: `maxLifetime`).

---

## 7. Traps

| Trap | Effect |
|---|---|
| DNS as fast failover | some clients ignore the TTL |
| "DNS propagation" | nothing is distributed; old caches expire |
| NXDOMAIN is cached too | asked too early: the new name does not exist for a while |
| Kubernetes `ndots:5` | `api.example.com` is first tried with 3–4 internal endings; a final dot helps |
| All name servers at one provider | its outage takes you down |

---

## 8. Interview questions

**Q1. Why UDP?**
One small question, one small answer: no connection needed. For long answers or loss, TCP on the same port 53.

**Q2. How does DNS distribute load?**
Several A records (round robin), or a different answer depending on the user's location (GeoDNS). Without knowledge of a server's real load.

**Q3. DNS is slow or down. What happens?**
New connections fail, existing ones go on. Typical picture: "strange timeouts everywhere at once".

---

## 9. Cheat-sheet

> - root → com → example → address, from the right
> - TTL = how long an old answer lives
> - JVM cache and connection pools keep old addresses
> - **#1 trap:** lowering the TTL only at the moment of moving

---

## 10. Try it yourself

1. Run `dig +trace example.com` and find the three levels.
2. Run `dig example.com` twice. What happens to the TTL? *(It counts down: the resolver's cache.)*
3. Extend the program with the type AAAA. *(Type 28, 16 bytes.)*
