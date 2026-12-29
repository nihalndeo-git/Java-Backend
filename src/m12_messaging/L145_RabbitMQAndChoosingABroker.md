# L145 · RabbitMQ and Choosing a Broker

| | |
|---|---|
| **Module** | Messaging and Async Processing |
| **Level** | core |
| **Code** | [`L145_RabbitMQAndChoosingABroker.java`](./L145_RabbitMQAndChoosingABroker.java) · `./run.sh 145` |

---

## 1. The problem in plain words

RabbitMQ is a **smart broker**: it routes each message to queues by rules, then removes it once a consumer acknowledges it.

## 2. The model

Producer → **exchange** → (bindings) → **queue** → consumer.

| Exchange | Routes by |
|---|---|
| direct | exact routing key |
| topic | pattern: `*` one word, `#` zero or more |
| fanout | every bound queue |
| headers | message headers |

## 3. Reliability settings

Durable queues and persistent messages, **publisher confirms**, manual **ack**, and `prefetch` so one consumer does not hoard the backlog. **Quorum queues** replicate for safety.

## 4. Choosing

| Need | Pick |
|---|---|
| Task queues, per-message routing, priorities, delays | RabbitMQ |
| High-volume event log, replay, many consumer groups | Kafka |
| Little to run yourself, simple queueing | a cloud queue (SQS, Pub/Sub) |
| Small system that already has a database | a jobs table with `FOR UPDATE SKIP LOCKED` |

## 5. In real backend work

Starting with a database table is often right: one less system, and the job is written in the same transaction as the data.

## 6. Traps

| Trap | Effect |
|---|---|
| Auto-ack | messages lost when a worker dies |
| Unlimited prefetch | one busy consumer, others idle |
| Requeue on every error | a poison message loops for ever |
| Very long queues | memory pressure and slow recovery |

## 7. Interview questions

**Q1. RabbitMQ or Kafka for sending emails?** A work queue: RabbitMQ, SQS or a table. Replay is not needed.

**Q2. What happens to unacknowledged messages?** They are redelivered when the channel closes.

## 8. Cheat-sheet

> - Exchange routes, queue holds
> - Manual ack + prefetch
> - Kafka remembers, RabbitMQ removes
> - **#1 trap:** auto-ack

## 9. Try it yourself

1. Bind `#.error` and test which keys match.
2. Write the `SKIP LOCKED` query for a jobs table.
