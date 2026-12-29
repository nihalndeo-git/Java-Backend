# L169 · Docker

| | |
|---|---|
| **Module** | Testing, DevOps and Observability |
| **Level** | core |
| **Code** | [`L169_Docker.java`](./L169_Docker.java) · `./run.sh 169` |

---

## 1. The problem in plain words

"It works on my machine." A **container image** ships the application with everything it needs, so it runs the same everywhere.

## 2. Container against virtual machine

A container is an ordinary process isolated by **namespaces** (what it sees) and **cgroups** (what it may use), sharing the host kernel. A VM runs its own kernel: heavier, stronger isolation.

## 3. Images are layers

Each instruction adds a read-only layer, and layers are **cached**. A change rebuilds that layer and all after it, so put what changes rarely **first**.

```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B package

FROM eclipse-temurin:21-jre
USER 10001
COPY --from=build /app/target/app.jar /app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

**Multi-stage:** build tools stay out of the final image.

## 4. In real backend work

Pin versions, run as non-root, one process per container, configuration from the environment, logs to stdout, data in volumes. Add `.dockerignore`. The JVM respects container limits; size the heap with `-XX:MaxRAMPercentage`.

## 5. Traps

| Trap | Effect |
|---|---|
| Secrets in a layer | still there after `rm` |
| `latest` tag | an unknown version in production |
| Shell-form `ENTRYPOINT` | signals may not reach the app |
| Data inside the container | gone when replaced |

## 6. Interview questions

**Q1. `CMD` against `ENTRYPOINT`?** Entrypoint is the program; CMD supplies default arguments.

**Q2. How do you shrink an image?** Smaller base, multi-stage, fewer files.

## 7. Cheat-sheet

> - Order for the cache
> - Multi-stage, non-root, pinned
> - Containers are disposable
> - **#1 trap:** secrets in layers

## 8. Try it yourself

1. Copy everything before resolving dependencies and see what rebuilds.
2. Why does the runtime stage not need Maven?
