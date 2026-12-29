# L147 · Idempotent Consumers

| | |
|---|---|
| **Module** | Messaging and Async Processing |
| **Level** | core |
| **Code** | [`L147_IdempotentConsumers.java`](./L147_IdempotentConsumers.java) · `./run.sh 147` |

---

## 1. The problem in plain words

At-least-once delivery means your consumer **will** see some message twice. It has to end up in the same state.

## 2. Ways to do it

| Technique | Example |
|---|---|
| Naturally idempotent write | `SET status = 'PAID'`, not `balance = balance - 10` |
| **Processed-message table** | insert the message id under a unique constraint |
| Conditional update | `… WHERE status = 'NEW'` |
| Version check | apply only if the event's version is newer |

## 3. The important detail

Record the id and make the change **in one transaction**:

```sql
BEGIN;
INSERT INTO processed(consumer, message_id) VALUES ('billing', 'evt-9'); -- fails if seen
UPDATE account SET balance = balance - 10 WHERE id = 1;
COMMIT;
```

Separately, a crash between them loses or repeats the effect.

## 4. Where the id comes from

The **producer** assigns it, so a re-sent message keeps it. A broker-assigned offset changes if the message is published again.

## 5. External effects

For email or payments, pass your own idempotency key to the provider. If it offers none, accept rare duplicates and say so.

## 6. Traps

| Trap | Effect |
|---|---|
| Deduplication in memory | forgotten on restart |
| Table that never expires | grows for ever; keep longer than redelivery is possible |
| One key space for all consumers | the second consumer skips everything |

## 7. Interview questions

**Q1. Is `DELETE` idempotent?** Yes. An `INSERT` with a generated id is not.

**Q2. Events arrive out of order. Does deduplication help?** No: order needs versions.

## 8. Cheat-sheet

> - Same transaction
> - Producer-assigned ids
> - Per-consumer record
> - **#1 trap:** check then act

## 9. Try it yourself

1. Add the consumer name to the key.
2. Apply only newer versions to a profile.
