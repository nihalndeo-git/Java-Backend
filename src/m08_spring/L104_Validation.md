# L104 · Validation

| | |
|---|---|
| **Module** | Spring and Spring Boot |
| **Level** | basic |
| **Code** | [`L104_Validation.java`](./L104_Validation.java) · `./run.sh 104` |

---

## 1. The problem in plain words

Never trust input. Check it at the edge and answer with something the client can act on.

## 2. Bean Validation

```java
record CreateUser(
    @NotBlank @Email String email,
    @Size(min = 12, max = 128) String password,
    @Min(13) int age,
    @Valid Address address) {}             // @Valid to check nested objects

@PostMapping("/users")
ResponseEntity<Void> create(@Valid @RequestBody CreateUser body) { ... }
```

Without `@Valid` nothing is checked. Failures raise `MethodArgumentNotValidException`, which you turn into a 400 with a list of fields (lesson 105).

| Annotation | Rejects |
|---|---|
| `@NotNull` | null |
| `@NotEmpty` | null or size 0 |
| `@NotBlank` | null, empty or only spaces |

Most other constraints accept null: combine them.

## 3. Three levels

| Level | Example |
|---|---|
| Shape (edge) | is it an e-mail, is the age a number |
| Business (service) | is the e-mail already used, is there enough balance |
| Database | unique, foreign key, check |

The first does not replace the others.

## 4. Traps

| Trap | Effect |
|---|---|
| Missing `@Valid` | silently no validation |
| Stopping at the first error | the user fixes one per attempt |
| Echoing the rejected value | secrets in responses and logs |
| No maximum length | huge input reaches expensive code |

## 5. Real use

Custom constraints (`@Constraint`) cover domain formats such as a VIN. Allow what you expect; do not try to list bad input.

## 6. Interview questions

**Q1. Where should validation live?**
Format at the edge, rules in the domain, guarantees in the database.

**Q2. `@Valid` against `@Validated`?**
`@Validated` is Spring's variant; it supports groups and enables method validation on beans.

**Q3. Is client-side validation enough?**
No: anyone can call the API directly. It is only for comfort.

## 7. Cheat-sheet

> - `@Valid` or nothing happens
> - Report all errors, without the values
> - Limit every size
> - **#1 trap:** trusting the front end

## 8. Try it yourself

1. Add a cross-field rule: end date after start date.
2. Which of the three levels checks "e-mail already registered", and why is a unique constraint still needed?
3. What should the error for a too long password contain?
