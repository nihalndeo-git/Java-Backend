# L121 · Idempotency

| | |
|---|---|
| **Module** | API Design and Security |
| **Level** | core |
| **Code** | [`L121_Idempotency.java`](./L121_Idempotency.java) · `./run.sh 121` |

---

## 1. The problem in plain words

A client sends "charge 500". The network drops before the reply. Did it happen? The client cannot know, so it retries. An **idempotency key** makes the retry harmless.

## 2. Mental model

The client makes a unique key **per intention**, not per attempt:

```
POST /payments
Idempotency-Key: 7f3c…
```

The server remembers the key and its result. Same key again: return the stored result, do nothing.

## 3. The server's steps

1. **Claim the key atomically** (unique constraint, or `putIfAbsent`).
2. Compare a fingerprint of the body: same key with a different body is a client bug, reject it.
3. Do the work.
4. Store status and response.
5. A duplicate that arrives while work is running waits, or gets `409`.

"Check, then insert" is not enough: two requests can both pass the check.

## 4. Where to keep it

```sql
CREATE TABLE idempotency (
  client_id  bigint, key text,
  request_hash text, status int, response jsonb,
  PRIMARY KEY (client_id, key)
);
```

Write it in the **same transaction** as the business change, so there is no window where the money moved and the key was forgotten. When the side effect is in another system, pass your key on to that system.

## 5. In real backend work

Payments, order creation, sending email, and every message consumer (most queues deliver **at least once**). Expire keys after a set period, often 24 hours, and document it.

## 6. Traps

| Trap | Effect |
|---|---|
| New key on every retry | no protection at all |
| Key shared between customers | one sees another's response |
| Stored in one server's memory | the retry lands on another instance |
| Caching a temporary failure for ever | the client can never succeed |

## 7. Interview questions

**Q1. Which methods need a key?** `POST`, and any `PATCH` that is relative (`add 10`).

**Q2. Exactly-once delivery?** Across a network you get it in effect: at-least-once delivery plus idempotent processing.

**Q3. What if the server crashes mid-way?** The transaction rolls back and the claim with it; the retry starts clean.

## 8. Cheat-sheet

> - One key per intention
> - Claim atomically, then work
> - Same transaction as the change
> - **#1 trap:** check-then-act

## 9. Try it yourself

1. Add expiry with an injected clock.
2. Make a failed charge release the claim so a retry can run.
