# L106 · AOP and Proxies

| | |
|---|---|
| **Module** | Spring and Spring Boot |
| **Level** | advanced |
| **Code** | [`L106_AOPAndProxies.java`](./L106_AOPAndProxies.java) · `./run.sh 106` |

---

## 1. The problem in plain words

Transactions, security, caching and metrics are wanted on many methods. You do not want that code inside each one. **Aspect-oriented programming** wraps the method from outside.

## 2. The words

| Word | Meaning |
|---|---|
| Aspect | the cross-cutting code |
| Advice | when it runs: before, after, **around** |
| Pointcut | which methods |
| Join point | one such call |

```java
@Aspect @Component
class Timing {
    @Around("@annotation(Timed)")
    Object time(ProceedingJoinPoint call) throws Throwable {
        long start = System.nanoTime();
        try { return call.proceed(); }
        finally { record(call.getSignature(), System.nanoTime() - start); }
    }
}
```

## 3. Under the hood: a proxy

Spring gives callers a **stand-in object** that runs the advice and then calls your object.

```
caller → proxy [advice] → target
```

JDK proxies implement interfaces; CGLIB proxies subclass the class (the Boot default).

## 4. The consequence everyone meets

A call **inside** the object (`this.other()`) does not pass through the proxy, so the advice does not run. The same for `private`, `static` and `final` methods.

Fixes: move the method to another bean (best), or inject the bean into itself.

## 5. Traps

| Trap | Effect |
|---|---|
| Self-invocation | annotation silently ignored |
| `@Around` without `proceed()` | the method never runs |
| Broad pointcut | surprising slowness everywhere |
| Business rules hidden in aspects | nobody can follow the flow |

## 6. Interview questions

**Q1. Why does `@Transactional` not work on a method called from the same class?**
The call does not go through the proxy.

**Q2. Spring AOP against AspectJ?**
Spring wraps beans at run time, method calls only; AspectJ weaves bytecode and can do more.

**Q3. Which other features use proxies?**
`@Transactional`, `@Cacheable`, `@Async`, method security.

## 7. Cheat-sheet

> - Proxy around the bean
> - Self-calls skip it
> - **#1 trap:** annotating a method only called from inside

## 8. Try it yourself

1. Move `second` to another object and count again.
2. Add an aspect order: timing outside, logging inside.
3. Why can a JDK proxy not wrap a class without an interface?
