# L061 · What Happens When You Type a URL

| | |
|---|---|
| **Module** | Networking and HTTP |
| **Level** | basic |
| **Asked in interviews** | the classic opening question |
| **Code** | [`L061_WhatHappensWhenYouTypeAURL.java`](./L061_WhatHappensWhenYouTypeAURL.java) · `./run.sh 61` |

---

## 1. The problem in plain words

You type `https://shop.example.com/tea` and a page appears. In between lie about seven steps. Whoever knows them also knows where to look when it is slow or broken.

---

## 2. Mental model

You want to phone a company: look up the number (DNS), dial and wait for "hello?" (TCP), check that it is really them and speak in private (TLS), ask your question (HTTP), get the answer.

---

## 3. The way

| # | Step | Costs | Lesson |
|---|---|---|---|
| 1 | Take the URL apart, look in the browser cache | – | |
| 2 | **DNS**: name → IP address | 0 to 100 ms | 63 |
| 3 | **TCP**: connection | 1 round trip | 62 |
| 4 | **TLS 1.3**: check the certificate, agree on keys | 1 round trip | 64 |
| 5 | **HTTP** request | 1 round trip + server time | 65 |
| 6 | At the server: load balancer → application → cache → database | | 70 |
| 7 | The browser reads the HTML, fetches CSS, JS and images, and draws | many more requests | 66 |

```
https :// shop.example.com : 8443 /tea/green ? sort=price #reviews
scheme    host               port path         query      fragment (never sent)
```

---

## 4. What is really sent

```
GET /shop?q=tea HTTP/1.1
Host: localhost
(empty line)
```
Text. The `Host` header is necessary because many sites share one IP address. The program does exactly this with a bare `Socket`, without any HTTP library.

---

## 5. Watch it happen

- The server sees `/shop?q=tea`, but nothing of `#top`.
- `Content-Length` is 15 although the text has 14 characters: `ë` takes two bytes in UTF-8.
- A redirect costs a complete second round.
- Server 50 ms away: the first request takes 350 ms, the second on the same connection 130 ms. So: keep connections open, place servers near the users.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Counting characters instead of bytes | the page is cut off, or the browser waits |
| Secrets in the query | they end up in server logs and in the browser history |
| Chain of redirects http → https → www | each one costs time |
| "ping works, so the site works" | ping tests neither TCP port nor TLS nor HTTP |

---

## 7. Debugging with the same steps

| Question | Tool |
|---|---|
| Is the name right? | `dig shop.example.com` |
| Does the port answer? | `nc -vz host 443` |
| Certificate? | `openssl s_client -connect host:443` |
| Everything, with times | `curl -v -w '%{time_namelookup} %{time_connect} %{time_appconnect} %{time_total}\n' -o /dev/null URL` |

---

## 8. Interview questions

**Q1. How deep should you answer?**
First the overview in one minute, then ask: "Where shall I go deeper?" Choose the part you know best.

**Q2. What does the browser check before it asks the network at all?**
HSTS (use https directly), its own cache, a service worker, the DNS cache, open connections.

**Q3. Where is the time usually lost?**
Many round trips and slow server work. Bandwidth is seldom the problem for small pages.

---

## 9. Cheat-sheet

> - DNS → TCP → TLS → HTTP → server → render
> - Three round trips before the first byte
> - The fragment is never sent
> - **#1 trap:** forgetting TLS in the answer

---

## 10. Try it yourself

1. Request a page with `curl -v` and assign every line to a step.
2. Remove the `Host` header in the program. What must a real server do? *(Answer 400 with HTTP/1.1.)*
3. How many round trips does a new connection with TLS 1.2 need? *(One more than 1.3.)*
