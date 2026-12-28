# L102 · REST Controllers

| | |
|---|---|
| **Module** | Spring and Spring Boot |
| **Level** | basic |
| **Code** | [`L102_RESTControllers.java`](./L102_RESTControllers.java) · `./run.sh 102` |

---

## 1. The problem in plain words

Turn an HTTP request into a method call and its return value back into HTTP.

## 2. The shape

```java
@RestController
@RequestMapping("/orders")
class OrderController {
    private final OrderService service;
    OrderController(OrderService service) { this.service = service; }

    @GetMapping("/{id}")
    OrderResponse get(@PathVariable long id) { return service.find(id); }

    @GetMapping
    List<OrderResponse> list(@RequestParam(defaultValue = "20") int limit) { ... }

    @PostMapping
    ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrder request) {
        OrderResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/orders/" + created.id())).body(created);
    }
}
```

## 3. Where values come from

| Annotation | From |
|---|---|
| `@PathVariable` | the path |
| `@RequestParam` | query string or form |
| `@RequestBody` | the body, converted by a message converter (Jackson) |
| `@RequestHeader` | a header |

## 4. Keep it thin

Controller: HTTP in and out. Service: rules and transactions. Repository: data. Do **not** return entities: use request and response types, so the database can change without breaking clients and nothing private leaks.

## 5. Traps

| Trap | Effect |
|---|---|
| Binding the body to an entity | a client sets `role=admin` (mass assignment) |
| Business logic in the controller | untestable, duplicated |
| `200` for everything | clients cannot react properly |
| State in controller fields | shared between requests |

## 6. Testing

`@WebMvcTest(OrderController.class)` with `MockMvc` checks routing, validation and status codes without a server or database.

## 7. Interview questions

**Q1. `@Controller` against `@RestController`?**
The second adds `@ResponseBody`: return values are written as the body instead of naming a view.

**Q2. How is JSON chosen?**
Content negotiation: the `Accept` header and the converters available.

**Q3. Which status for a successful create and delete?**
201 with `Location`; 204.

## 8. Cheat-sheet

> - Thin controller, DTOs at the edge
> - Right status codes
> - Singleton: no per-request fields
> - **#1 trap:** exposing entities

## 9. Try it yourself

1. Add `DELETE /orders/{id}` answering 204, then 404.
2. What should happen for `/orders/abc`? *(400: it is not a number.)*
3. Add a field to the entity and check that the response does not change.
