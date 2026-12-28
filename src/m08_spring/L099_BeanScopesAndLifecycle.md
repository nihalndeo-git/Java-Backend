# L099 · Bean Scopes and Lifecycle

| | |
|---|---|
| **Module** | Spring and Spring Boot |
| **Level** | core |
| **Code** | [`L099_BeanScopesAndLifecycle.java`](./L099_BeanScopesAndLifecycle.java) · `./run.sh 99` |

---

## 1. The problem in plain words

How many instances of a bean exist, when are they made, and where do you put start-up and shut-down work?

## 2. Scopes

| Scope | One instance per | Use |
|---|---|---|
| **singleton** (default) | container | stateless services |
| prototype | each request to the container | rare, stateful helpers |
| request | HTTP request | per-request context |
| session | HTTP session | per-user web state |

**A singleton is shared by all threads.** A field that holds "the current user" is a bug that only appears under load.

## 3. Lifecycle

```
constructor → injection → @PostConstruct → post-processors (proxy) → in use → @PreDestroy
```

```java
@PostConstruct void warmUp() { ... }
@PreDestroy    void close()  { ... }
```
For work that needs the whole application ready, listen for `ApplicationReadyEvent` or implement `ApplicationRunner`.

## 4. A prototype inside a singleton

It is injected **once**, so the singleton keeps that one instance. To get a new one each time inject `ObjectProvider<T>` and call `getObject()`. Spring does not call `@PreDestroy` on prototypes.

## 5. Traps

| Trap | Effect |
|---|---|
| Mutable field in a singleton | data of one user leaks to another |
| `@Transactional` work in `@PostConstruct` | the proxy is not in place yet |
| Heavy work in the constructor | slow start, hard to test |
| Request-scoped bean used from an async thread | no request bound |

## 6. Real use

Pools, caches and clients are singletons with `close()` on shutdown. Readiness should only turn on after warm-up.

## 7. Interview questions

**Q1. Are Spring singletons thread-safe?**
No. There is one instance; safety depends on what it holds. Keep it stateless or use concurrent types.

**Q2. Singleton in Spring against the Singleton pattern?**
Spring's is one per container, not one per JVM, and the class itself does not enforce it.

**Q3. When is a request-scoped bean injected into a singleton possible?**
Through a scoped proxy, which forwards each call to the current request's instance.

## 8. Cheat-sheet

> - Default singleton, shared by threads
> - Init in `@PostConstruct`, release in `@PreDestroy`
> - Prototype in singleton needs a provider
> - **#1 trap:** per-user state in a field

## 9. Try it yourself

1. Make the unsafe counter safe three ways. *(`AtomicInteger`, `synchronized`, or keep it local.)*
2. Why is a local variable safe? *(Each thread has its own stack.)*
3. Where would you close a client's connection pool?
