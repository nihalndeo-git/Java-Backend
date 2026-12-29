# L119 · REST Resource Design

| | |
|---|---|
| **Module** | API Design and Security |
| **Level** | core |
| **Code** | [`L119_RESTResourceDesign.java`](./L119_RESTResourceDesign.java) · `./run.sh 119` |

---

## 1. The problem in plain words

An API is a promise to people you will never meet. REST design is making that promise predictable: a caller who has used one endpoint can guess the next.

## 2. Resources and methods

URLs name **things** (nouns, plural). The method says what to do.

| Call | Meaning | Safe | Idempotent | Usual success |
|---|---|---|---|---|
| `GET /orders/42` | read | yes | yes | 200 |
| `POST /orders` | create, server picks the id | no | **no** | 201 + `Location` |
| `PUT /orders/42` | replace the whole resource | no | yes | 200 / 204 |
| `PATCH /orders/42` | change some fields | no | not guaranteed | 200 |
| `DELETE /orders/42` | remove | no | yes | 204 |

**Safe** = changes nothing. **Idempotent** = doing it twice leaves the same state as doing it once.

## 3. Status codes worth knowing

`400` malformed · `401` not authenticated · `403` not allowed · `404` not found · `409` conflicts with current state · `412` precondition failed · `422` understood but invalid · `429` slow down · `503` try later.

## 4. Pagination

**Offset** (`?page=2&size=20`) is simple, but the database still reads the skipped rows, and inserts shift every page: items repeat or vanish. **Cursor / keyset** (`?after=5&limit=20`) means "continue after the last thing you saw": stable and indexed. Its cost: no jumping to page 37.

## 5. Conditional requests

The server sends `ETag: "v3"`. An update sends `If-Match: "v3"`; if the resource has moved on, the answer is `412` and no lost update happens. `If-None-Match` on a `GET` gives `304 Not Modified`.

## 6. In real backend work

- Nest only one level: `/customers/7/orders`, then `/orders/42`.
- Actions that are not CRUD become sub-resources: `POST /orders/42/cancellation`.
- Long jobs: `202 Accepted` with a URL to poll.
- Always cap `limit` on the server.

## 7. Traps

| Trap | Why it hurts |
|---|---|
| `GET /deleteUser?id=1` | crawlers and prefetchers will call it |
| `200` with `{"error": ...}` | monitoring, retries and caches think it worked |
| Returning database entities | your table layout becomes the public contract |
| Unbounded lists | works in test, times out in production |

## 8. Interview questions

**Q1. `PUT` against `PATCH`?** `PUT` sends the full new state; `PATCH` sends the change.

**Q2. Is a second `DELETE` returning 404 still idempotent?** Yes. Idempotency is about server state, not the response.

**Q3. Why cursor pagination for a feed?** New posts arrive constantly, so offsets drift.

## 9. Cheat-sheet

> - Nouns in URLs, verbs in methods
> - POST is the one that is not idempotent
> - Cursor for big or changing lists
> - **#1 trap:** success codes on failures

## 10. Try it yourself

1. Design endpoints for a library: books, members, loans.
2. Which status for a duplicate email on sign-up? *(409.)*
3. Add `previous` cursor support to the program.
