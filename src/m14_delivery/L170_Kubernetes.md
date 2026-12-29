# L170 · Kubernetes

| | |
|---|---|
| **Module** | Testing, DevOps and Observability |
| **Level** | advanced |
| **Code** | [`L170_Kubernetes.java`](./L170_Kubernetes.java) · `./run.sh 170` |

---

## 1. The problem in plain words

Many containers on many machines: something must place them, restart them and route to them. In **Kubernetes** you declare the state you want, and controllers keep making reality match.

## 2. The objects

| Object | Meaning |
|---|---|
| Pod | one or more containers scheduled together |
| Deployment | N identical pods, rolling updates |
| Service | a stable name and address over pods |
| Ingress / Gateway | HTTP from outside |
| ConfigMap / Secret | configuration (Secrets are only base64 by default) |
| StatefulSet | pods with stable identity and storage |
| Job / CronJob | run to completion |

## 3. Resources and probes

`requests` are used for **scheduling**; `limits` are enforced: over the CPU limit you are throttled, over the memory limit you are **killed** (`OOMKilled`). Readiness gates traffic; liveness restarts; startup protects slow starters.

## 4. Debugging

```bash
kubectl get pods
kubectl describe pod NAME      # events: why it is not running
kubectl logs NAME --previous   # the crashed container
```

`CrashLoopBackOff`: it starts and dies. `ImagePullBackOff`: cannot fetch the image. `Pending`: nowhere to put it.

## 5. In real backend work

At least two replicas, a PodDisruptionBudget, graceful shutdown, and autoscaling on a metric that reflects load.

## 6. Traps

| Trap | Effect |
|---|---|
| No requests or limits | noisy neighbours |
| Liveness too strict | restart loops under load |
| Editing live resources by hand | the next deploy overwrites it |

## 7. Interview questions

**Q1. What happens when a node dies?** Its pods are recreated elsewhere by their controller.

**Q2. How does a Service find pods?** Label selectors over ready pods.

## 8. Cheat-sheet

> - Declare; controllers reconcile
> - Requests schedule, limits enforce
> - `describe` and `logs --previous`
> - **#1 trap:** bad probes

## 9. Try it yourself

1. Add a rolling update that replaces one pod at a time.
2. Why is a pod `Pending` when requests exceed every node?
