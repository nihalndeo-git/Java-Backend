# L098 · Inversion of Control and the Container

| | |
|---|---|
| **Module** | Spring and Spring Boot |
| **Level** | core |
| **Code** | [`L098_InversionOfControlAndTheContainer.java`](./L098_InversionOfControlAndTheContainer.java) · `./run.sh 98` |

---

## 1. The problem in plain words

`new OrderService(new OrderRepository(new DataSource(...)))` written in every place glues classes to their concrete helpers. You cannot swap the repository for a fake in a test without editing the service.

**Inversion of control:** a class no longer creates what it needs; somebody hands it in. **The container** (`ApplicationContext`) is that somebody.

## 2. Mental model

The container is a stage manager: it reads who needs what, builds every actor once, in the right order, and hands them their props.

## 3. In Spring

```java
@Repository class JdbcOrderRepository implements OrderRepository { }

@Service
class OrderService {
    private final OrderRepository repository;          // final: cannot be forgotten
    OrderService(OrderRepository repository) { this.repository = repository; }
}

@Configuration
class AppConfig {
    @Bean Clock clock() { return Clock.systemUTC(); }  // for classes you do not own
}
```

A **bean** is an object the container manages. `@SpringBootApplication` scans its package and below for `@Component`, `@Service`, `@Repository`, `@Controller`.

## 4. Why constructor injection

| | Constructor | Field (`@Autowired`) |
|---|---|---|
| Fields can be `final` | yes | no |
| Test without Spring | `new Service(fake)` | needs reflection |
| Missing dependency | fails at start | `null` later, if built by hand |
| Cycle | fails at start | may hide it |

## 5. Under the hood

1. Read bean **definitions** (scan, `@Bean` methods, auto-configuration).
2. Create singletons; for each, create its constructor arguments first.
3. Let post-processors wrap them (this is where proxies appear, lesson 106).

## 6. Traps

| Trap | Effect |
|---|---|
| Two beans of one interface | `NoUniqueBeanDefinitionException`: use `@Primary` or `@Qualifier` |
| Class outside the scanned packages | "no bean found" |
| A → B → A | circular dependency, start fails |
| `new Service()` by hand | no injection, no transactions |

## 7. Interview questions

**Q1. IoC against dependency injection?**
IoC is the idea that the framework controls creation and flow; injection is how dependencies are supplied.

**Q2. `@Component` against `@Bean`?**
`@Component` marks your class for scanning; `@Bean` is a method that builds an object, typically of a library class.

**Q3. How do you break a cycle?**
Move the shared part into a third class, or publish an event. `@Lazy` hides the design problem.

## 8. Cheat-sheet

> - Ask for dependencies, do not build them
> - Constructor injection, `final` fields
> - Bean = object managed by the container
> - **#1 trap:** `new` on a class that needs the container

## 9. Try it yourself

1. Add a second `Repository` implementation. What must the container do? *(Refuse, until told which one.)*
2. Make `Clock` injectable and test a time-dependent rule with a fixed clock.
3. Why does the container build the repository first? *(The service's constructor needs it.)*
