# L171 · CI and CD

| | |
|---|---|
| **Module** | Testing, DevOps and Observability |
| **Level** | core |
| **Code** | [`L171_CIAndCD.java`](./L171_CIAndCD.java) · `./run.sh 171` |

---

## 1. The problem in plain words

Releasing by hand is slow and error-prone, so people release rarely, so each release is huge and risky. Automate it and release small changes often.

## 2. The words

| Term | Meaning |
|---|---|
| **CI** | every push is built and tested against the main line |
| **Continuous delivery** | every good build can be released at a button press |
| **Continuous deployment** | every good build goes to production by itself |

## 3. A pipeline

```
lint → unit → build image → integration → security scan → deploy staging → smoke → production
```

Fast checks first. **Build once** and promote the same artifact; only configuration differs per environment.

## 4. In real backend work

Protect main: review and green checks required. Keep the pipeline under about ten minutes with caching and parallel jobs. Database migrations must work with both the old and new code (expand and contract). **Feature flags** separate deploying from releasing.

## 5. Traps

| Trap | Effect |
|---|---|
| Red main tolerated | nobody trusts the signal |
| Rebuilding per environment | you ship something you did not test |
| Flaky tests retried forever | real failures hide |
| Secrets printed in job logs | leaked |

## 6. Interview questions

**Q1. How do you roll back?** Redeploy the previous artifact, or turn the flag off. Data migrations need a forward fix.

**Q2. Which metrics show a healthy pipeline?** Deployment frequency, lead time, change failure rate, time to restore (the DORA four).

## 7. Cheat-sheet

> - Build once, promote
> - Fail fast
> - Flags decouple release
> - **#1 trap:** ignored red builds

## 8. Try it yourself

1. Run independent stages in parallel and recompute the time.
2. Write a migration that renames a column safely.
