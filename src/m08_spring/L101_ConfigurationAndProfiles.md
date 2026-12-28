# L101 · Configuration and Profiles

| | |
|---|---|
| **Module** | Spring and Spring Boot |
| **Level** | basic |
| **Code** | [`L101_ConfigurationAndProfiles.java`](./L101_ConfigurationAndProfiles.java) · `./run.sh 101` |

---

## 1. The problem in plain words

The same program must run on your laptop, in test and in production with different addresses, limits and secrets, **without rebuilding it**.

## 2. Sources and precedence

Later entries here win (simplified):

```
application.yml in the jar
application-<profile>.yml
files outside the jar
environment variables        APP_DB_URL → app.db.url
command line                 --app.db.url=...
```

## 3. Typed properties

```java
@ConfigurationProperties("app.payment")
@Validated
record PaymentProperties(@NotBlank String url, Duration timeout, @Min(1) int retries) {}
```
Fails **at start** if something is wrong, instead of at the first request. Better than scattering `@Value("${...}")`.

## 4. Profiles

`spring.profiles.active=prod` switches files and `@Profile("prod")` beans. Use them for environments, not for feature switches, and never have a profile that only production runs without testing it somewhere.

## 5. Secrets

Not in the repository. Use environment variables, mounted files or a secret manager. Do not log the whole environment; Actuator's `env` endpoint masks values and should not be public.

## 6. Traps

| Trap | Effect |
|---|---|
| Password committed once | it stays in history: rotate it |
| Typo in a property name | silently the default |
| Different keys per environment | failures only in production |
| Timeout written as a bare number | unit guessed |

## 7. Interview questions

**Q1. How do you override one value in a container?**
An environment variable, using relaxed binding.

**Q2. `@Value` against `@ConfigurationProperties`?**
The second is grouped, typed, validated and documented.

**Q3. Where do you keep secrets?**
Outside the image and the repository; injected at run time, rotated.

## 8. Cheat-sheet

> - One build, configuration outside
> - Later source wins
> - Typed + validated = fail at start
> - **#1 trap:** secrets in git

## 9. Try it yourself

1. Add a command-line layer above the environment.
2. Make a missing URL stop the program.
3. Why is `retries=0` worth rejecting or allowing explicitly?
