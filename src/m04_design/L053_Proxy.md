# L053 · Proxy

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | core |
| **Asked in interviews** | very often, disguised as "how does `@Transactional` work?" |
| **Code** | [`L053_Proxy.java`](./L053_Proxy.java) · `./run.sh 53` |

---

## 1. The problem in plain words

Before each call to a service, something should happen that is not the service's business: open a transaction, check rights, load the object only now, send the call over the network. Neither the caller nor the service should notice.

**Proxy:** a stand-in with the same interface. The caller talks to it and believes it is the real object.

---

## 2. Mental model

A secretary in front of the boss's office. You say the same sentence as you would to the boss. The secretary decides whether you get in, writes it down, or answers without disturbing the boss.

---

## 3. Kinds

| Kind | Controls | Example |
|---|---|---|
| virtual | **when** it is created | Hibernate lazy loading |
| protection | **who** may do it | `@PreAuthorize` |
| remote | **where** it runs | Feign, gRPC stub |
| "smart" | what happens around it | `@Transactional`, `@Cacheable` |

---

## 4. Under the hood: how Java creates one at run time

`Proxy.newProxyInstance(loader, {Accounts.class}, handler)` generates a class `$Proxy…` that implements `Accounts`. Each of its methods does only one thing: `handler.invoke(proxy, method, args)`. So **one** handler serves every interface.

| | JDK proxy | CGLIB / ByteBuddy |
|---|---|---|
| Works by | implementing an **interface** | generating a **subclass** |
| Cannot do | classes without an interface | `final` classes and methods, `private` methods |

Spring Boot uses CGLIB by default, even when there is an interface.

---

## 5. The journey

**Naive:** `begin(); try { ... commit(); } catch { rollback(); }` in every method.

**Better:** a hand-written proxy class per interface.

**Production:** an annotation plus one dynamic proxy. That is exactly what the program builds in about 20 lines.

---

## 6. Watch it happen: the self-invocation trap

```
caller ─► [proxy] ─► transferAll()            no annotation: no transaction
                         └─► this.transfer()   goes straight to the object, PAST the proxy
```
The log shows `transfer 10, transfer 20` without BEGIN or COMMIT, although `transfer` is annotated. This is the most frequent Spring bug with `@Transactional`, `@Async` and `@Cacheable`.

**Solutions:** annotate the outer method, or move the inner method to another bean.

---

## 7. Traps

| Trap | Effect |
|---|---|
| Self-invocation | annotation has no effect, without any error |
| `private` or `final` method annotated | the same |
| `InvocationTargetException` not unwrapped | caller gets a strange exception, its `catch` does not match |
| Lazy proxy used after the session is closed | `LazyInitializationException` |
| `getClass()` in `equals` | proxy and object are never equal |

One more about Spring: by default only `RuntimeException` and `Error` cause a rollback. A **checked** exception commits! Our own version rolls back on everything.

---

## 8. Interview questions

**Q1. How does `@Transactional` work?**
At startup, Spring sees the annotation and puts a proxy into the context instead of the bean. The proxy opens the transaction, calls the bean, then commits or rolls back.

**Q2. Why does it not work when I call the method from the same class?**
`this` is the real object, not the proxy.

**Q3. Proxy against decorator?**
Same shape. The decorator is stacked deliberately by the caller to add something. The proxy controls access and usually comes from a framework, unnoticed.

**Q4. What does a proxy cost?**
Very little per call compared with a database access. The price is readability: longer stack traces and behaviour that is not in the code.

---

## 9. Cheat-sheet

> - Same interface, controls access
> - JDK = interface, CGLIB = subclass
> - Annotation magic = proxy
> - **#1 trap:** `this.method()` bypasses the proxy

---

## 10. Try it yourself

1. Write `@Timed` with a second handler and wrap both around each other. In which order do they run? *(The outer one starts first and ends last.)*
2. Fix `transferAll` without annotating it: give the service a reference to its own proxy. Why is this considered ugly?
3. Call `accounts.toString()`. Does it go through the handler? *(Yes: `toString`, `equals` and `hashCode` do; `getClass` does not.)*
