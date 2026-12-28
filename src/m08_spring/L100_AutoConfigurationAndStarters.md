# L100 · Auto-configuration and Starters

| | |
|---|---|
| **Module** | Spring and Spring Boot |
| **Level** | core |
| **Code** | [`L100_AutoConfigurationAndStarters.java`](./L100_AutoConfigurationAndStarters.java) · `./run.sh 100` |

---

## 1. The problem in plain words

Plain Spring needs you to declare the web server, the JSON mapper, the data source and more. Spring Boot guesses sensible beans from **what is on the classpath** and what you have not defined yourself.

## 2. Two pieces

| Piece | What it is |
|---|---|
| **Starter** | a dependency that pulls in a matching set of libraries (`spring-boot-starter-web`) |
| **Auto-configuration** | `@Configuration` classes guarded by conditions |

## 3. Conditions

```java
@AutoConfiguration
@ConditionalOnClass(DataSource.class)                 // the library is present
@ConditionalOnProperty("app.db.url")                  // you configured it
class DbAutoConfiguration {
    @Bean @ConditionalOnMissingBean                   // you did not define your own
    DataSource dataSource(DbProperties p) { ... }
}
```

**Your beans win.** Boot fills only the gaps.

## 4. How it is found

`@SpringBootApplication` = `@Configuration` + `@ComponentScan` + `@EnableAutoConfiguration`. The last reads the list in `META-INF/spring/org.springframework.boot.autoconfigure.AutoConfiguration.imports` inside each jar.

## 5. Debugging

Run with `--debug` for the **condition evaluation report**: which configurations applied, which did not and why. Actuator's `/conditions` shows the same. Exclude one with `@SpringBootApplication(exclude = ...)`.

## 6. Traps

| Trap | Effect |
|---|---|
| Adding a starter "just in case" | unexpected beans, for example security locking every endpoint |
| Overriding by the same name by accident | your bean or theirs disappears |
| Fighting the defaults in code | a property would have done |
| Version chosen by hand against the Boot BOM | subtle incompatibilities |

## 7. Interview questions

**Q1. What does Boot add over Spring?**
Starters, auto-configuration, an embedded server, externalised configuration and Actuator.

**Q2. How does it know not to override my `DataSource`?**
`@ConditionalOnMissingBean`, evaluated after your configuration.

**Q3. How would you write your own starter?**
An auto-configuration class with conditions, listed in the imports file, plus a small starter module with the dependencies.

## 8. Cheat-sheet

> - Classpath + properties + what you defined → beans
> - Yours wins
> - `--debug` explains
> - **#1 trap:** treating it as magic instead of reading the report

## 9. Try it yourself

1. Which conditions fail when the URL is missing?
2. Define your own data source and see the default step back.
3. Find the auto-configuration of the JSON mapper in your project.
