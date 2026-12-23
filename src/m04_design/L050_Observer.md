# L050 · Observer

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | core |
| **Asked in interviews** | often; also as "design an event bus" |
| **Code** | [`L050_Observer.java`](./L050_Observer.java) · `./run.sh 50` |

---

## 1. The problem in plain words

An order is placed. Now a mail must go out, stock must be reserved, analytics wants to count. If `OrderService` calls all three, it knows all three, and it changes every time a fourth one comes along.

**Observer:** `OrderService` only says "an order was placed". Whoever is interested has registered beforehand.

---

## 2. Mental model

A newsletter. The author does not know the readers and does not write to each one personally. Readers subscribe and unsubscribe themselves.

---

## 3. The structure

```
OrderService ──publish(OrderPlaced)──► EventBus ──► Mail listener
                                                ──► Stock listener
                                                ──► Analytics listener
```
The dependency is reversed: the listeners know the event, and the publisher knows nobody.

An event is a **fact in the past**: `OrderPlaced`, not `SendMail`. It is immutable (a record).

---

## 4. The journey

**Naive:** a list of listeners and a loop. The program shows two failures: one listener throws and the rest are never called; one listener unsubscribes during the loop and it ends with `ConcurrentModificationException`.

**Better:** `CopyOnWriteArrayList` (the loop runs over a snapshot, lesson 38) and a `try/catch` around **each** listener.

**Production:** decide per listener:

| Question | Answer |
|---|---|
| Must it succeed together with the order? | synchronous, same transaction |
| May it come a little later, and may it get lost? | asynchronous, thread pool |
| Later, but it must **never** get lost? | outbox table plus message broker |

---

## 5. Watch it happen

1. Naive: analytics is down, so the customer gets no mail, and the order call itself fails.
2. Bus: the failure is recorded, and mail and revenue still work.
3. 1000 forgotten subscriptions stay in the list: the classic listener leak.
4. The listener runs in the publisher's thread. An observer is **not** asynchronous by itself.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Never unsubscribing | memory leak, and work is done for dead objects |
| Slow listener in the request thread | every order becomes slow |
| Relying on the order of listeners | breaks at the next refactoring |
| Listener publishes events that trigger itself | endless loop |
| Mail sent **before** the commit | the order is rolled back, the mail is already gone |

A subtle one: removing the **second to last** element inside a for-each over an `ArrayList` gives no exception. The last listener is just silently skipped.

---

## 7. In a real backend

```java
publisher.publishEvent(new OrderPlaced(order.id()));          // Spring

@TransactionalEventListener(phase = AFTER_COMMIT)             // only if the order is really saved
void sendMail(OrderPlaced e) { ... }
```
`@EventListener` alone runs synchronously in the same transaction. Between services, Kafka or RabbitMQ takes the place of the bus: then this is called publish/subscribe.

---

## 8. Interview questions

**Q1. Observer against publish/subscribe?**
With observer, publisher and listeners live in one process, and the publisher usually holds the list. With pub/sub, a broker stands between them; they need not even run at the same time.

**Q2. What happens if a listener throws?**
You have to decide. Without handling, it stops the rest and the caller. Usually: catch per listener, log, count, retry if necessary.

**Q3. Disadvantage of events?**
The flow is no longer visible in the code: "who reacts to this?" needs a search. Do not use events for steps that **must** happen in a fixed order.

**Q4. Why is `java.util.Observable` deprecated?**
It is a class (so it uses up the inheritance), has no typed events and guarantees no order between notifications.

---

## 9. Cheat-sheet

> - Event = immutable fact in the past
> - try/catch per listener, `CopyOnWriteArrayList`, return a way to unsubscribe
> - Synchronous by default!
> - **#1 trap:** side effects before the commit

---

## 10. Try it yourself

1. Give the bus an `Executor` so that listeners run asynchronously. Which check in the program then fails? *(The one about the thread name; and the mail checks become a race.)*
2. Publish a subclass of an event. Who gets it? *(Nobody who registered for the parent: the bus looks up the exact class. Change that.)*
3. Write a listener that may be called twice for the same order without sending two mails. *(Remember the order id: idempotency.)*
