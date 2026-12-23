# L052 · Adapter and Facade

| | |
|---|---|
| **Module** | Design Principles and Patterns |
| **Level** | beginner |
| **Asked in interviews** | sometimes; in daily work constantly |
| **Code** | [`L052_AdapterAndFacade.java`](./L052_AdapterAndFacade.java) · `./run.sh 52` |

---

## 1. The problem in plain words

Two different problems with foreign code:

- **It does not fit.** The payment vendor wants `"19.05"` as text and answers with status 51. We calculate in cents and want "declined". → **Adapter**
- **It is too complicated.** To buy something you must reserve stock, charge, ship, and undo on failure. → **Facade**

---

## 2. Mental model

- Adapter: a **travel plug**. The socket stays, the device stays, the piece in between translates.
- Facade: the **hotel reception**. One place to go, and behind it kitchen, cleaning and booking.

---

## 3. The structure

```
Adapter:   our code ─► PaymentGateway ◄── PayFastAdapter ─► PayFastSdk
Facade:    our code ─► CheckoutFacade ─► Stock, PaymentGateway, Shipping
```
| | Adapter | Facade |
|---|---|---|
| Purpose | make it **fit** | make it **simple** |
| Interface | given by us | newly invented |
| Behind it | usually one class | several |

---

## 4. The journey

**Naive:** call the vendor's SDK straight from the business code. After a year, `status == 51` is in 30 places, and changing vendors is a project.

**Better:** a helper class with static methods. The types of the vendor still leak through.

**Production:** an interface in **our** language, one adapter per vendor, and the same **contract test** for all adapters. In domain-driven design this border is called an anti-corruption layer.

---

## 5. Watch it happen

One loop checks both vendors with the same expectations. One reports an error with code 51, the other with an exception; outside, both are `Declined("limit exceeded")`.

And one small translation bug that really happens: `1905` cents → `19` + `"."` + `5` = `"19.5"`. That is 45 cents too much.

---

## 6. Traps

| Trap | Effect |
|---|---|
| Business rules in the adapter | they are missing with the next vendor |
| Vendor types in our interface | the adapter protects nothing |
| Unknown status treated as success | money lost; throw an error |
| Facade that grows and grows | a "god class"; split it by use case |
| Facade as the only permitted way | keep the subsystems reachable for special cases |

---

## 7. In a real backend

- `Arrays.asList(array)`, `new InputStreamReader(stream)`: adapters in the JDK
- SLF4J is a **facade** for logging; `slf4j-log4j` style bindings are **adapters**
- Spring's `JdbcTemplate` is a facade in front of connection, statement, result set and error handling
- An `@Service` class with one use case per method is often a facade

---

## 8. Interview questions

**Q1. Adapter, decorator, proxy: all wrap something. Difference?**
The adapter **changes the interface**. The decorator keeps it and adds behaviour. The proxy keeps it and controls access.

**Q2. How do you test an adapter?**
With a contract test that runs against each implementation, plus a few tests against the vendor's sandbox. Mocks of the vendor only prove that you believe your own assumptions.

**Q3. When is an adapter not worth it?**
With stable, general libraries (JDK, a JSON parser), wrapping everything is only extra work. Wrap what may be replaced or speaks a foreign business language.

---

## 9. Cheat-sheet

> - Adapter = fits. Facade = simple.
> - Our words, our types, our errors on this side of the border
> - Same contract test for every adapter
> - **#1 trap:** foreign status codes in business code

---

## 10. Try it yourself

1. Add a third vendor that wants amounts in **tenths of a cent**. How many lines outside the adapter change? *(None, apart from the list in the test.)*
2. What does `CheckoutFacade` do if shipping throws after the payment? *(At the moment: the customer has paid and gets nothing. You need a refund or an outbox.)*
3. Look for an SDK type (`com.vendor...`) in imports of your business classes.
