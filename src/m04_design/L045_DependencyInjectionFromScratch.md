# L045 · Dependency Injection From Scratch

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | core |
| **Asked in interviews** | almost always (it is the heart of Spring) |
| **Code** | [`L045_DependencyInjectionFromScratch.java`](./L045_DependencyInjectionFromScratch.java) · `./run.sh 45` |

---

## 1. The problem in plain words

A class that creates its own helpers with `new` is glued to them. You cannot test it without them or swap them. **Dependency injection** means: say what you need, and let someone else hand it to you.

---

## 2. Mental model

A surgeon does not leave to fetch a scalpel. They hold out a hand, and the right tool arrives. The assistant who knows where everything is kept is the **container**.

---

## 3. Vocabulary

| Term | Meaning |
|---|---|
| Dependency | an object you need to do your job |
| Injection | receiving it from outside |
| Inversion of control | the framework calls and builds you, not the reverse |
| Container | the object that creates and connects the others |
| Bean / component | an object managed by the container |
| Scope | how long one instance lives and who shares it |

---

## 4. Under the hood: what a container does

```
get(Greeter)
  look at Greeter's constructor → needs Repository, Clock
    get(Repository) → no needs → create, remember
    get(Clock)      → find the class implementing Clock → create, remember
  call new Greeter(repository, clock) → remember → return
```
It is a **depth-first walk of a dependency graph** using reflection (lesson 23 territory). A set of classes "being built" detects cycles, exactly like cycle detection in a directed graph.

---

## 5. Three ways to inject

| Style | Verdict |
|---|---|
| **constructor** | use this: fields can be `final`, the object is never half-built, dependencies are visible |
| setter | for truly optional dependencies |
| field (`@Autowired` on a field) | avoid: needs reflection to test, hides how many dependencies there are |

A constructor with nine parameters is useful pain. It tells you the class does too much.

---

## 6. The journey

**Naive:** `new` inside the class.

**Better:** pass dependencies by hand in `main`. For a small program this is all you need.

**Production:** a container, when the graph has hundreds of objects and you want scopes, configuration and proxies.

---

## 7. Watch it happen

`Greeter` contains no trace of the container. Read the three error messages: they are the small versions of Spring's `NoSuchBeanDefinitionException`, `NoUniqueBeanDefinitionException` and `BeanCurrentlyInCreationException`.

---

## 8. Traps

| Trap | Effect |
|---|---|
| Mutable fields in a singleton | shared by all request threads: a race |
| Prototype injected into a singleton | injected once, so in practice it is a singleton too |
| Passing the container around and calling `get` | service locator: dependencies are hidden again |
| Breaking a cycle with `@Lazy` | hides a design problem; extract the shared part |

---

## 9. Interview questions

**Q1. DI against IoC?**
IoC is the general idea of handing over control. DI is one form of it.

**Q2. Why constructor injection?**
Immutability, no half-built objects, visible dependencies, tests without a framework.

**Q3. How does Spring resolve two beans of one type?**
`@Primary`, `@Qualifier`, or a parameter name that matches a bean name. Or inject a `List` or `Map` of all of them.

---

## 10. Cheat-sheet

> - Ask, do not create
> - Constructor injection
> - A container is a graph walk plus a cache
> - Default scope is singleton: keep it stateless
> - **#1 trap:** state in singletons

---

## 11. Try it yourself

1. Support `List<Clock>`: inject every implementation. *(Check the generic parameter type and collect all matches.)*
2. Add a `@Primary` annotation that resolves ambiguity.
3. Inject `RequestContext` into a singleton and show it never changes.
