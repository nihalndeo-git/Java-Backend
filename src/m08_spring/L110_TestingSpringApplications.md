# L110 · Testing Spring Applications

| | |
|---|---|
| **Module** | Spring and Spring Boot |
| **Level** | core |
| **Code** | [`L110_TestingSpringApplications.java`](./L110_TestingSpringApplications.java) · `./run.sh 110` |

---

## 1. The problem in plain words

Tests let you change code without fear. Spring offers several sizes of test; the big ones are slow.

## 2. The kinds

| Test | Starts | Use for |
|---|---|---|
| Unit (plain JUnit + Mockito) | nothing | business rules, **most** tests |
| `@WebMvcTest` | web layer | routing, validation, status codes |
| `@DataJpaTest` | JPA and a database | queries, mappings |
| `@SpringBootTest` | everything | a few end-to-end flows |

```java
@WebMvcTest(OrderController.class)
class OrderControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean OrderService service;          // @MockBean in older versions
    @Test void unknownOrderGives404() throws Exception {
        when(service.find(9)).thenThrow(new OrderNotFound(9));
        mvc.perform(get("/orders/9")).andExpect(status().isNotFound());
    }
}
```

## 3. Use the real database

**Testcontainers** starts the same database as production in a container. An in-memory substitute accepts different SQL and hides bugs.

## 4. Fakes and mocks

A **fake** is a small working implementation; a **mock** records expected calls. Mock what you do not own or cannot run (payment gateway), not your own value objects.

## 5. Traps

| Trap | Effect |
|---|---|
| Everything `@SpringBootTest` | slow suite, nobody runs it |
| Verifying every internal call | tests break on refactoring |
| `@Transactional` tests | rollback hides flush and lazy-loading errors |
| Sleeping for async work | flaky: wait for a condition |
| Shared data between tests | order-dependent failures |

## 6. Interview questions

**Q1. What is the test pyramid?**
Many fast unit tests, fewer integration tests, very few end-to-end.

**Q2. Why can a test pass and production fail with JPA?**
The test ran in one transaction, against another database, with tiny data.

**Q3. How do you test time-dependent code?**
Inject a `Clock`.

## 7. Cheat-sheet

> - Smallest test that can fail for the reason you care about
> - Real database for queries
> - Inject clock and randomness
> - **#1 trap:** mocking everything, testing nothing

## 8. Try it yourself

1. Test the expiry exactly at the boundary.
2. Replace the fake with a mock that counts calls: which test is more brittle?
3. Make a flaky sleep-based test deterministic.
