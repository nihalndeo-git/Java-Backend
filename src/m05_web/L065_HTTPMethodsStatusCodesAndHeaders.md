# L065 · HTTP Methods, Status Codes and Headers

| | |
|---|---|
| **Module** | Networking and HTTP |
| **Level** | basic |
| **Asked in interviews** | very often |
| **Code** | [`L065_HTTPMethodsStatusCodesAndHeaders.java`](./L065_HTTPMethodsStatusCodesAndHeaders.java) · `./run.sh 65` |

---

## 1. The problem in plain words

HTTP is a language that browsers, caches, proxies and monitoring all understand. If you use its words correctly, you get caching, safe repetition and good error messages for free. An API that answers everything with `200 {"error": ...}` throws that away.

---

## 2. Methods

| Method | Meaning | Safe | Idempotent |
|---|---|---|---|
| **GET** | read | yes | yes |
| **HEAD** | like GET, only headers | yes | yes |
| **POST** | create, trigger something | no | **no** |
| **PUT** | set this complete state here | no | yes |
| **PATCH** | change a part | no | not necessarily |
| **DELETE** | remove | no | yes |

**Safe** = changes nothing. **Idempotent** = twice has the same effect as once. This is not theory: proxies and clients **repeat** idempotent requests by themselves when a connection breaks.

---

## 3. Status codes

| Class | Who has to act? | The important ones |
|---|---|---|
| 2xx | nobody | 200, **201** created + `Location`, **202** accepted, done later, **204** no content |
| 3xx | client: go on somewhere else | 301/308 permanent, 302/307 temporary, **304** not changed |
| 4xx | client: change the request | 400, **401** who are you?, **403** you may not, 404, 405, **409** conflict, **412**, 422, **429** too many |
| 5xx | server: repair | 500, 502 bad answer from behind, 503 overloaded, **504** no answer from behind |

401 against 403: "log in" against "logging in again does not help".

---

## 4. Headers you should know

| Header | Purpose |
|---|---|
| `Content-Type` / `Accept` | what I send / what I want |
| `Authorization` | who I am |
| `Cache-Control` | `no-store`, `no-cache` (**ask first**, may be stored!), `max-age=60` |
| `ETag` + `If-None-Match` | "has it changed?" → 304 |
| `ETag` + `If-Match` | "only save if nobody was faster" → 412 |
| `Location`, `Retry-After` | where / when |
| `X-Forwarded-For`, `traceparent` | original client / trace |

---

## 5. Watch it happen: the lost update

Ana and Ben both read version 1. Ana saves. Ben saves too, with the old text, and Ana's change would be gone. With `If-Match: "1"`, the server answers Ben with **412**: read again, combine, save. This is optimistic locking over HTTP.

---

## 6. Traps

| Trap | Effect |
|---|---|
| GET that changes something (`/delete?id=3`) | crawlers and preloading browsers click it |
| 200 with an error inside | monitoring shows green, clients do not repeat |
| 500 for a wrong input | wakes the wrong people |
| 301 while testing | the browser remembers it for a long time |
| `no-cache` understood as "do not store" | for that use `no-store` |
| POST after a 302 | browsers turn it into a GET; use 307/308 |

---

## 7. Interview questions

**Q1. PUT against PATCH?**
PUT sends the complete new state; a missing field is removed. PATCH sends only the change.

**Q2. Which code for "e-mail already taken"?**
409 is usual. 422 is acceptable too. Consistency matters more.

**Q3. 502 against 504?**
Both come from a proxy. 502: the server behind it answered nonsense or refused. 504: it did not answer in time.

**Q4. How do you make a POST safe to repeat?**
With an `Idempotency-Key`.

---

## 8. Cheat-sheet

> - Safe ⊂ idempotent; POST is neither
> - 4xx = your fault, 5xx = mine
> - ETag: 304 saves traffic, 412 saves changes
> - **#1 trap:** 200 for errors

---

## 9. Try it yourself

1. Add `Cache-Control: max-age=60` to GET. How many requests per minute does a browser now send for the same note?
2. Require `If-Match` for PUT on existing notes. Which code if it is missing? *(428 Precondition Required.)*
3. Check an API that you test: does it answer 401 and 403 correctly?
