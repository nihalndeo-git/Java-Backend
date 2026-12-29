# L164 · The Test Pyramid and Test Doubles

| | |
|---|---|
| **Module** | Testing, DevOps and Observability |
| **Level** | basic |
| **Code** | [`L164_TheTestPyramidAndTestDoubles.java`](./L164_TheTestPyramidAndTestDoubles.java) · `./run.sh 164` |

---

## 1. The problem in plain words

You want to change code without fear. Tests give that only if they are fast enough to run often and fail for real reasons.

## 2. The pyramid

| Level | Many or few | Proves |
|---|---|---|
| Unit | many | logic in one piece |
| Integration | some | your code with a real database, broker, HTTP |
| End to end | few | the whole journey |

Higher means slower, flakier and harder to diagnose. An upside-down pyramid ("ice-cream cone") is mostly slow UI tests.

## 3. Test doubles

| Double | Does |
|---|---|
| Dummy | fills a parameter |
| **Stub** | returns canned answers |
| **Fake** | a working shortcut, such as an in-memory repository |
| Spy | records calls |
| **Mock** | has expectations about calls, and fails if unmet |

Prefer asserting **results** to asserting calls. Mock what you do not own behind your own interface.

## 4. In real backend work

JUnit 5, AssertJ, Mockito. Structure each test as arrange, act, assert. Name it after the behaviour: `rejectsExpiredCard`. Inject clocks and id generators so tests are deterministic.

## 5. Traps

| Trap | Effect |
|---|---|
| Mocking everything | tests pass while the system is broken |
| Shared state between tests | order-dependent failures |
| `sleep` to wait | slow and still flaky; poll for the condition |
| Chasing coverage percentage | code executed, nothing asserted |

## 6. Interview questions

**Q1. Stub against mock?** A stub supplies input; a mock verifies interaction.

**Q2. What do you do with a flaky test?** Quarantine it visibly, find the cause, fix it. Blind retries hide real bugs.

## 7. Cheat-sheet

> - Push tests down the pyramid
> - Assert behaviour
> - Deterministic time and data
> - **#1 trap:** over-mocking

## 8. Try it yourself

1. Add a fake gateway that declines over 1,000.
2. Which of your own end-to-end cases could be integration tests?
