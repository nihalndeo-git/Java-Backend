# L165 · Testcontainers and Integration Tests

| | |
|---|---|
| **Module** | Testing, DevOps and Observability |
| **Level** | core |
| **Code** | [`L165_TestcontainersAndIntegrationTests.java`](./L165_TestcontainersAndIntegrationTests.java) · `./run.sh 165` |

---

## 1. The problem in plain words

An in-memory database is not your database. Queries that pass on H2 can fail on PostgreSQL. **Testcontainers** starts the real thing in Docker for the test, then throws it away.

## 2. What it looks like

```java
@Testcontainers
class OrderRepositoryTest {
    @Container
    static PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", db::getJdbcUrl);
        r.add("spring.datasource.username", db::getUsername);
        r.add("spring.datasource.password", db::getPassword);
    }
}
```

## 3. Keeping it fast and clean

- Start one container per test **run**, not per test.
- Isolate data: roll back a transaction, truncate tables, or use a schema per test.
- Pin image versions to match production.

## 4. What integration tests should cover

Real queries and migrations, constraints, transaction behaviour, serialisation, broker consumers, and external HTTP with a stand-in server such as WireMock.

## 5. Traps

| Trap | Effect |
|---|---|
| Rollback-per-test hiding commit problems | constraints deferred to commit and after-commit hooks never run |
| Fixed host ports | parallel runs collide |
| Tests depending on rows from other tests | random failures |
| CI without Docker access | everything fails there only |

## 6. Interview questions

**Q1. Why not H2?** Different SQL dialect, types, locking and constraints.

**Q2. How do you wait for a container?** A readiness check, never a fixed sleep.

## 7. Cheat-sheet

> - Same engine as production
> - One container, isolated data
> - Wait on readiness
> - **#1 trap:** shared dirty data

## 8. Try it yourself

1. Add a migration step before the tests.
2. Give each test its own key prefix.
