# L150 · Event Sourcing and CQRS

| | |
|---|---|
| **Module** | Messaging and Async Processing |
| **Level** | advanced |
| **Code** | [`L150_EventSourcingAndCQRS.java`](./L150_EventSourcingAndCQRS.java) · `./run.sh 150` |

---

## 1. The problem in plain words

A table stores how things **are**. **Event sourcing** stores everything that **happened**, and works out how things are from that. A bank statement, not just a balance.

## 2. Event sourcing

Events are the source of truth, appended and never edited. Current state = fold over the events. Writing checks an **expected version**, so two writers cannot both append on the same state. **Snapshots** avoid replaying from the beginning.

## 3. CQRS

Separate the **write model** (enforces rules) from **read models** (shaped for queries). Projections consume events and update the read side, a little **later**.

The two are independent: you can have CQRS with a normal database.

## 4. What you gain and pay

| Gain | Pay |
|---|---|
| Full audit history | old events live for ever, so their schemas need versioning |
| Rebuild any new view by replay | eventual consistency on reads |
| Answer "what did it look like then?" | harder queries, unfamiliar to many |

## 5. In real backend work

It fits ledgers, order lifecycles and audit-heavy domains. It is the wrong default for ordinary CRUD. Personal data in an immutable log clashes with deletion requests: keep it outside, or encrypt per user and destroy the key.

## 6. Traps

| Trap | Effect |
|---|---|
| Events named `RowUpdated` | no meaning to replay |
| Side effects during replay | emails sent again |
| Reading your own write from the projection | it may not be there yet |

## 7. Interview questions

**Q1. How do you fix a wrong event?** Append a correcting one.

**Q2. How do you add a new report?** A new projection, replayed from the start.

## 8. Cheat-sheet

> - State is derived
> - Append with expected version
> - Projections are disposable
> - **#1 trap:** using it everywhere

## 9. Try it yourself

1. Add snapshots every 100 events.
2. Build a projection of the largest withdrawal.
