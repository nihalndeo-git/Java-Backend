# L173 · Logs, Metrics and Traces

| | |
|---|---|
| **Module** | Testing, DevOps and Observability |
| **Level** | core |
| **Code** | [`L173_LogsMetricsAndTraces.java`](./L173_LogsMetricsAndTraces.java) · `./run.sh 173` |

---

## 1. The problem in plain words

Production is broken and you cannot attach a debugger. You can only answer questions the system already records.

## 2. The three signals

| Signal | Answers | Cost |
|---|---|---|
| **Metrics** | is something wrong, how much? | cheap, aggregated |
| **Traces** | where, across services, was the time? | sampled |
| **Logs** | what exactly happened? | large |

## 3. Metrics

**RED** for services: rate, errors, duration. **USE** for resources: utilisation, saturation, errors. Types: counter, gauge, histogram. Percentiles come from histograms; do not average percentiles across instances.

Each distinct label value is a new series: never label by user id.

## 4. Logs and traces

Log **structured** JSON with a `traceId`. A trace is a tree of **spans**; the id travels in headers (W3C `traceparent`). OpenTelemetry is the common standard; Micrometer is the Java metrics facade.

## 5. In real backend work

One request id in every log line turns "a user saw an error" into a two-minute search.

## 6. Traps

| Trap | Effect |
|---|---|
| Logging passwords, tokens, card numbers | a second data leak |
| `log.error` then rethrow at every layer | the same error five times |
| Debug logging in hot paths | cost and noise |
| Context lost when changing threads | orphaned logs |

## 7. Interview questions

**Q1. Where do you start on a latency alert?** Metrics to find the route and time, a trace for the slow hop, then its logs.

**Q2. What is high cardinality?** Too many label values, which explodes storage.

## 8. Cheat-sheet

> - Metrics detect, traces locate, logs explain
> - Carry the trace id
> - Low-cardinality labels
> - **#1 trap:** secrets in logs

## 9. Try it yourself

1. Add a span for a cache call.
2. Build a latency histogram with buckets.
