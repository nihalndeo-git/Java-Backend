# L148 · The Transactional Outbox

| | |
|---|---|
| **Module** | Messaging and Async Processing |
| **Level** | advanced |
| **Code** | [`L148_TheTransactionalOutbox.java`](./L148_TheTransactionalOutbox.java) · `./run.sh 148` |

---

## 1. The problem in plain words

Save the order, then publish "order placed". Two systems, no shared transaction. A crash between them means an order nobody hears about. Publish first and you may announce an order that was never saved. This is the **dual write** problem.

## 2. The outbox

Write the event into a table **in the same transaction** as the data:

```sql
BEGIN;
INSERT INTO orders(id, total) VALUES (42, 500);
INSERT INTO outbox(id, type, payload) VALUES ('e1', 'OrderPlaced', '{"id":42}');
COMMIT;
```

A separate **relay** reads the outbox, publishes, and marks rows sent.

## 3. Two relays

| | Polling | Change data capture |
|---|---|---|
| How | `SELECT … WHERE sent_at IS NULL FOR UPDATE SKIP LOCKED` | read the database log (Debezium) |
| Simple | yes | more to operate |
| Delay and load | poll interval | low |

## 4. What it guarantees

**At least once**: the relay can crash after publishing and before marking. Consumers must be idempotent. Order by a sequence per aggregate if order matters.

## 5. The mirror image

An **inbox** table on the consumer side records received ids: outbox plus inbox gives exactly-once effect.

## 6. Traps

| Trap | Effect |
|---|---|
| Publishing inside the transaction | the broker cannot roll back |
| Publishing after commit with no record | lost on a crash |
| Outbox never cleaned | a huge table |
| Several pollers without locking | heavy duplication and reordering |

## 7. Interview questions

**Q1. Why not two-phase commit?** Many brokers do not take part, and it blocks when the coordinator fails.

**Q2. How fast is it?** As fast as the relay: milliseconds with CDC.

## 8. Cheat-sheet

> - One transaction, two tables
> - Relay publishes later
> - Duplicates possible
> - **#1 trap:** the dual write

## 9. Try it yourself

1. Publish in batches.
2. What should happen to an event that the broker keeps rejecting?
