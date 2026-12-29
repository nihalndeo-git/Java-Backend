# L124 · OpenAPI and Contract First

| | |
|---|---|
| **Module** | API Design and Security |
| **Level** | core |
| **Code** | [`L124_OpenAPIAndContractFirst.java`](./L124_OpenAPIAndContractFirst.java) · `./run.sh 124` |

---

## 1. The problem in plain words

If the API's description lives in people's heads or an old wiki page, clients guess. **OpenAPI** is a machine-readable description, and machines can check it.

## 2. A small example

```yaml
openapi: 3.1.0
info: { title: Orders, version: "1.0" }
paths:
  /orders/{id}:
    get:
      parameters:
        - { name: id, in: path, required: true, schema: { type: integer } }
      responses:
        "200":
          content:
            application/json:
              schema: { $ref: "#/components/schemas/Order" }
```

## 3. Contract first or code first

| | Contract first | Code first |
|---|---|---|
| Start | write the YAML, review, generate stubs | annotate code, generate the YAML |
| Good for | several teams working in parallel | one team moving quickly |
| Risk | code drifts unless checked | the API is whatever the code happens to do |

## 4. What the file buys you

Generated clients and server stubs, documentation, **mock servers**, request validation, fuzz tests, and a **breaking-change diff** in CI.

## 5. Direction matters

| Change | In a request | In a response |
|---|---|---|
| New optional field | safe | safe |
| New required field | **breaking** | safe |
| Removed field | usually safe | **breaking** |
| New enum value | safe | **risky** |

## 6. For QA

A schema check proves the **shape**, not the behaviour: a wrong total with the right type still passes. **Consumer-driven contract tests** (for example Pact) record what each consumer actually uses, so the provider learns exactly whom a change would break.

## 7. Traps

| Trap | Effect |
|---|---|
| Spec never compared with the running service | confident, wrong documentation |
| Everything optional | generated clients check for null everywhere |
| Only the 200 response described | error handling is guesswork |

## 8. Interview questions

**Q1. Contract test against integration test?** A contract test checks each side against the agreement, without running both together.

**Q2. How do you stop drift?** Validate real traffic or test responses against the spec in CI.

## 9. Cheat-sheet

> - The spec is the contract; test it
> - Request and response rules are mirror images
> - Diff the spec on every merge
> - **#1 trap:** unverified documentation

## 10. Try it yourself

1. Add type changes to the differ.
2. Why is a new response enum value risky? *(Clients may have no branch for it.)*
