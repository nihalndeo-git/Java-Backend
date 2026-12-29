# L123 · gRPC and GraphQL

| | |
|---|---|
| **Module** | API Design and Security |
| **Level** | core |
| **Code** | [`L123_GRPCAndGraphQL.java`](./L123_GRPCAndGraphQL.java) · `./run.sh 123` |

---

## 1. The problem in plain words

REST is not the only shape. **gRPC** is a fast typed call between services. **GraphQL** lets the client choose exactly which data it wants.

## 2. gRPC

```protobuf
service Orders {
  rpc Get(GetOrder) returns (Order);
  rpc Watch(GetOrder) returns (stream OrderEvent);
}
message Order { int64 id = 1; string status = 2; }
```

- Binary Protocol Buffers over **HTTP/2**; code generated for both sides.
- Unary, server streaming, client streaming, bidirectional.
- **Deadlines** travel with the call, so downstream services can give up too.
- Browsers need gRPC-Web and a proxy.

**The field number is the contract**, not the name. A reader skips numbers it does not know. Never reuse or renumber; mark removed ones `reserved`.

## 3. GraphQL

```graphql
query { order(id: 42) { status customer { name } } }
```

- One endpoint, a typed schema, a **resolver** per field.
- No over-fetching or under-fetching.
- Errors usually arrive as an `errors` array in a `200` response.

**The N+1 problem:** 50 orders, and the `customer` resolver runs 50 queries. Fix: a **DataLoader** collects ids and asks once.

## 4. Choosing

| Need | Pick |
|---|---|
| Public API, caching, easy debugging | REST |
| Internal service-to-service, streaming, low latency | gRPC |
| Many different UIs over many sources | GraphQL |

Mixing is normal: GraphQL or REST at the edge, gRPC inside.

## 5. Traps

| Trap | Effect |
|---|---|
| gRPC behind a connection-level load balancer | one long HTTP/2 connection sticks to one server |
| No deadline | a hung call holds resources for ever |
| GraphQL with no depth or cost limit | one query can take the service down |
| Authorising only the top-level query | nested fields leak data |

## 6. Interview questions

**Q1. Why is protobuf smaller than JSON?** Numbers instead of names, and binary values.

**Q2. Why is HTTP caching harder with GraphQL?** Queries are usually `POST`s to one URL.

**Q3. How do you evolve a GraphQL schema?** Add fields and mark old ones `@deprecated`.

## 7. Cheat-sheet

> - gRPC: inside, typed, streaming
> - GraphQL: the client picks the shape
> - Protobuf numbers are permanent
> - **#1 trap:** N+1 resolvers

## 8. Try it yourself

1. Add a string field (wire type 2) to the encoder.
2. Why can a new server read an old message? *(Missing fields take defaults.)*
