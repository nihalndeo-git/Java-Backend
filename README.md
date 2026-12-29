# BACKENDMASTER: Java backend and AI, from basics to mastery

**228 lessons**, to be read in order. Each has two files side by side:

- `L###_Name.md`: deep notes. The problem, the mental model, what happens under the hood, the journey from the naive way to the production way, dry runs, traps, interview questions with answers, a cheat-sheet and exercises.
- `L###_Name.java` or `.py`: runnable code that *shows* the behaviour, including the naive version failing, and checks every claim it prints.

## Run

```bash
./run.sh 3          # run lesson 3
./run.sh all        # run every lesson written so far
```
System design has its own repo, SYSTEMDESIGNMASTER.

Python lessons need Python 3.8+. Java lessons use Java 21: your own JDK if it is 21 or newer, otherwise a JDK in Docker.

## How to study one lesson (about 45 minutes)
1. Read sections 1 to 3, then close the file and explain the idea aloud.
2. Predict the output of the code, then run it.
3. Read the rest. Break something in the code and watch the check fail.
4. Answer the interview questions before reading the answers. Do the exercises.
5. Next day, reread only the cheat-sheet.

## Progress: 228 / 228 written

## Java Core for Backend

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 001 | How Java Runs: javac, Bytecode, JVM, JIT | basic | [md](src/m01_java_core/L001_HowJavaRunsJavacBytecodeJVMJIT.md) | [java](src/m01_java_core/L001_HowJavaRunsJavacBytecodeJVMJIT.java) |
| ✅ 002 | Memory: Stack, Heap and References | basic | [md](src/m01_java_core/L002_MemoryStackHeapAndReferences.md) | [java](src/m01_java_core/L002_MemoryStackHeapAndReferences.java) |
| ✅ 003 | equals and hashCode | basic | [md](src/m01_java_core/L003_EqualsAndHashCode.md) | [java](src/m01_java_core/L003_EqualsAndHashCode.java) |
| ✅ 004 | Strings, Immutability and the String Pool | basic | [md](src/m01_java_core/L004_StringsImmutabilityAndTheStringPool.md) | [java](src/m01_java_core/L004_StringsImmutabilityAndTheStringPool.java) |
| ✅ 005 | OOP: Encapsulation, Inheritance, Polymorphism, Abstraction | basic | [md](src/m01_java_core/L005_OOPEncapsulationInheritancePolymorphismAbstraction.md) | [java](src/m01_java_core/L005_OOPEncapsulationInheritancePolymorphismAbstraction.java) |
| ✅ 006 | Interfaces, Abstract Classes and Composition | basic | [md](src/m01_java_core/L006_InterfacesAbstractClassesAndComposition.md) | [java](src/m01_java_core/L006_InterfacesAbstractClassesAndComposition.java) |
| ✅ 007 | Records, Sealed Types and Pattern Matching | core | [md](src/m01_java_core/L007_RecordsSealedTypesAndPatternMatching.md) | [java](src/m01_java_core/L007_RecordsSealedTypesAndPatternMatching.java) |
| ✅ 008 | Enums | basic | [md](src/m01_java_core/L008_Enums.md) | [java](src/m01_java_core/L008_Enums.java) |
| ✅ 009 | Exceptions and Error Handling Design | core | [md](src/m01_java_core/L009_ExceptionsAndErrorHandlingDesign.md) | [java](src/m01_java_core/L009_ExceptionsAndErrorHandlingDesign.java) |
| ✅ 010 | Generics, Wildcards and Type Erasure | core | [md](src/m01_java_core/L010_GenericsWildcardsAndTypeErasure.md) | [java](src/m01_java_core/L010_GenericsWildcardsAndTypeErasure.java) |
| ✅ 011 | Collections: Choosing List, Set, Map and Queue | basic | [md](src/m01_java_core/L011_CollectionsChoosingListSetMapAndQueue.md) | [java](src/m01_java_core/L011_CollectionsChoosingListSetMapAndQueue.java) |
| ✅ 012 | HashMap Internals | core | [md](src/m01_java_core/L012_HashMapInternals.md) | [java](src/m01_java_core/L012_HashMapInternals.java) |
| ✅ 013 | Lambdas and Functional Interfaces | core | [md](src/m01_java_core/L013_LambdasAndFunctionalInterfaces.md) | [java](src/m01_java_core/L013_LambdasAndFunctionalInterfaces.java) |
| ✅ 014 | Streams | core | [md](src/m01_java_core/L014_Streams.md) | [java](src/m01_java_core/L014_Streams.java) |
| ✅ 015 | Optional | basic | [md](src/m01_java_core/L015_Optional.md) | [java](src/m01_java_core/L015_Optional.java) |
| ✅ 016 | Designing Immutable Classes | core | [md](src/m01_java_core/L016_DesigningImmutableClasses.md) | [java](src/m01_java_core/L016_DesigningImmutableClasses.java) |
| ✅ 017 | Dates, Times and Time Zones | core | [md](src/m01_java_core/L017_DatesTimesAndTimeZones.md) | [java](src/m01_java_core/L017_DatesTimesAndTimeZones.java) |
| ✅ 018 | Files, IO and NIO | core | [md](src/m01_java_core/L018_FilesIOAndNIO.md) | [java](src/m01_java_core/L018_FilesIOAndNIO.java) |
| ✅ 019 | Annotations and Reflection | advanced | [md](src/m01_java_core/L019_AnnotationsAndReflection.md) | [java](src/m01_java_core/L019_AnnotationsAndReflection.java) |

## JVM and Performance

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 020 | Class Loading | advanced | [md](src/m02_jvm/L020_ClassLoading.md) | [java](src/m02_jvm/L020_ClassLoading.java) |
| ✅ 021 | JVM Memory Areas | core | [md](src/m02_jvm/L021_JVMMemoryAreas.md) | [java](src/m02_jvm/L021_JVMMemoryAreas.java) |
| ✅ 022 | Garbage Collection Basics | core | [md](src/m02_jvm/L022_GarbageCollectionBasics.md) | [java](src/m02_jvm/L022_GarbageCollectionBasics.java) |
| ✅ 023 | Modern Collectors: G1 and ZGC | advanced | [md](src/m02_jvm/L023_ModernCollectorsG1AndZGC.md) | [java](src/m02_jvm/L023_ModernCollectorsG1AndZGC.java) |
| ✅ 024 | Memory Leaks and Heap Dumps | advanced | [md](src/m02_jvm/L024_MemoryLeaksAndHeapDumps.md) | [java](src/m02_jvm/L024_MemoryLeaksAndHeapDumps.java) |
| ✅ 025 | Thread Dumps and Profiling | advanced | [md](src/m02_jvm/L025_ThreadDumpsAndProfiling.md) | [java](src/m02_jvm/L025_ThreadDumpsAndProfiling.java) |
| ✅ 026 | Benchmarking Without Fooling Yourself | advanced | [md](src/m02_jvm/L026_BenchmarkingWithoutFoolingYourself.md) | [java](src/m02_jvm/L026_BenchmarkingWithoutFoolingYourself.java) |

## Concurrency

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 027 | Threads and Their Lifecycle | basic | [md](src/m03_concurrency/L027_ThreadsAndTheirLifecycle.md) | [java](src/m03_concurrency/L027_ThreadsAndTheirLifecycle.java) |
| ✅ 028 | Race Conditions | core | [md](src/m03_concurrency/L028_RaceConditions.md) | [java](src/m03_concurrency/L028_RaceConditions.java) |
| ✅ 029 | synchronized and Monitors | core | [md](src/m03_concurrency/L029_SynchronizedAndMonitors.md) | [java](src/m03_concurrency/L029_SynchronizedAndMonitors.java) |
| ✅ 030 | volatile and the Java Memory Model | advanced | [md](src/m03_concurrency/L030_VolatileAndTheJavaMemoryModel.md) | [java](src/m03_concurrency/L030_VolatileAndTheJavaMemoryModel.java) |
| ✅ 031 | Atomics and Compare-And-Swap | core | [md](src/m03_concurrency/L031_AtomicsAndCompareAndSwap.md) | [java](src/m03_concurrency/L031_AtomicsAndCompareAndSwap.java) |
| ✅ 032 | Locks: ReentrantLock and ReadWriteLock | core | [md](src/m03_concurrency/L032_LocksReentrantLockAndReadWriteLock.md) | [java](src/m03_concurrency/L032_LocksReentrantLockAndReadWriteLock.java) |
| ✅ 033 | wait, notify and Conditions | core | [md](src/m03_concurrency/L033_WaitNotifyAndConditions.md) | [java](src/m03_concurrency/L033_WaitNotifyAndConditions.java) |
| ✅ 034 | Producer and Consumer with BlockingQueue | core | [md](src/m03_concurrency/L034_ProducerAndConsumerWithBlockingQueue.md) | [java](src/m03_concurrency/L034_ProducerAndConsumerWithBlockingQueue.java) |
| ✅ 035 | Thread Pools and ExecutorService | core | [md](src/m03_concurrency/L035_ThreadPoolsAndExecutorService.md) | [java](src/m03_concurrency/L035_ThreadPoolsAndExecutorService.java) |
| ✅ 036 | Sizing Thread Pools | advanced | [md](src/m03_concurrency/L036_SizingThreadPools.md) | [java](src/m03_concurrency/L036_SizingThreadPools.java) |
| ✅ 037 | CompletableFuture | core | [md](src/m03_concurrency/L037_CompletableFuture.md) | [java](src/m03_concurrency/L037_CompletableFuture.java) |
| ✅ 038 | Concurrent Collections and ConcurrentHashMap | advanced | [md](src/m03_concurrency/L038_ConcurrentCollectionsAndConcurrentHashMap.md) | [java](src/m03_concurrency/L038_ConcurrentCollectionsAndConcurrentHashMap.java) |
| ✅ 039 | Semaphores, Latches and Barriers | core | [md](src/m03_concurrency/L039_SemaphoresLatchesAndBarriers.md) | [java](src/m03_concurrency/L039_SemaphoresLatchesAndBarriers.java) |
| ✅ 040 | Deadlock, Livelock and Starvation | core | [md](src/m03_concurrency/L040_DeadlockLivelockAndStarvation.md) | [java](src/m03_concurrency/L040_DeadlockLivelockAndStarvation.java) |
| ✅ 041 | ThreadLocal | advanced | [md](src/m03_concurrency/L041_ThreadLocal.md) | [java](src/m03_concurrency/L041_ThreadLocal.java) |
| ✅ 042 | Virtual Threads | advanced | [md](src/m03_concurrency/L042_VirtualThreads.md) | [java](src/m03_concurrency/L042_VirtualThreads.java) |
| ✅ 043 | Structured Concurrency and Cancellation | advanced | [md](src/m03_concurrency/L043_StructuredConcurrencyAndCancellation.md) | [java](src/m03_concurrency/L043_StructuredConcurrencyAndCancellation.java) |

## Design Principles and Patterns

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 044 | SOLID | core | [md](src/m04_design/L044_SOLID.md) | [java](src/m04_design/L044_SOLID.java) |
| ✅ 045 | Dependency Injection From Scratch | core | [md](src/m04_design/L045_DependencyInjectionFromScratch.md) | [java](src/m04_design/L045_DependencyInjectionFromScratch.java) |
| ✅ 046 | Singleton | core | [md](src/m04_design/L046_Singleton.md) | [java](src/m04_design/L046_Singleton.java) |
| ✅ 047 | Factory and Abstract Factory | core | [md](src/m04_design/L047_FactoryAndAbstractFactory.md) | [java](src/m04_design/L047_FactoryAndAbstractFactory.java) |
| ✅ 048 | Builder | basic | [md](src/m04_design/L048_Builder.md) | [java](src/m04_design/L048_Builder.java) |
| ✅ 049 | Strategy | basic | [md](src/m04_design/L049_Strategy.md) | [java](src/m04_design/L049_Strategy.java) |
| ✅ 050 | Observer | core | [md](src/m04_design/L050_Observer.md) | [java](src/m04_design/L050_Observer.java) |
| ✅ 051 | Decorator | core | [md](src/m04_design/L051_Decorator.md) | [java](src/m04_design/L051_Decorator.java) |
| ✅ 052 | Adapter and Facade | basic | [md](src/m04_design/L052_AdapterAndFacade.md) | [java](src/m04_design/L052_AdapterAndFacade.java) |
| ✅ 053 | Proxy | core | [md](src/m04_design/L053_Proxy.md) | [java](src/m04_design/L053_Proxy.java) |
| ✅ 054 | Template Method and Chain of Responsibility | core | [md](src/m04_design/L054_TemplateMethodAndChainOfResponsibility.md) | [java](src/m04_design/L054_TemplateMethodAndChainOfResponsibility.java) |
| ✅ 055 | State Machines | core | [md](src/m04_design/L055_StateMachines.md) | [java](src/m04_design/L055_StateMachines.java) |
| ✅ 056 | LLD: LRU Cache | core | [md](src/m04_design/L056_LLDLRUCache.md) | [java](src/m04_design/L056_LLDLRUCache.java) |
| ✅ 057 | LLD: Parking Lot | core | [md](src/m04_design/L057_LLDParkingLot.md) | [java](src/m04_design/L057_LLDParkingLot.java) |
| ✅ 058 | LLD: Rate Limiter | core | [md](src/m04_design/L058_LLDRateLimiter.md) | [java](src/m04_design/L058_LLDRateLimiter.java) |
| ✅ 059 | LLD: Splitwise | advanced | [md](src/m04_design/L059_LLDSplitwise.md) | [java](src/m04_design/L059_LLDSplitwise.java) |
| ✅ 060 | LLD: Elevator | advanced | [md](src/m04_design/L060_LLDElevator.md) | [java](src/m04_design/L060_LLDElevator.java) |

## Networking and HTTP

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 061 | What Happens When You Type a URL | basic | [md](src/m05_web/L061_WhatHappensWhenYouTypeAURL.md) | [java](src/m05_web/L061_WhatHappensWhenYouTypeAURL.java) |
| ✅ 062 | TCP and UDP | core | [md](src/m05_web/L062_TCPAndUDP.md) | [java](src/m05_web/L062_TCPAndUDP.java) |
| ✅ 063 | DNS | basic | [md](src/m05_web/L063_DNS.md) | [java](src/m05_web/L063_DNS.java) |
| ✅ 064 | TLS and HTTPS | core | [md](src/m05_web/L064_TLSAndHTTPS.md) | [java](src/m05_web/L064_TLSAndHTTPS.java) |
| ✅ 065 | HTTP Methods, Status Codes and Headers | basic | [md](src/m05_web/L065_HTTPMethodsStatusCodesAndHeaders.md) | [java](src/m05_web/L065_HTTPMethodsStatusCodesAndHeaders.java) |
| ✅ 066 | HTTP/1.1, HTTP/2 and HTTP/3 | core | [md](src/m05_web/L066_HTTP11HTTP2AndHTTP3.md) | [java](src/m05_web/L066_HTTP11HTTP2AndHTTP3.java) |
| ✅ 067 | Cookies, Sessions and Tokens | core | [md](src/m05_web/L067_CookiesSessionsAndTokens.md) | [java](src/m05_web/L067_CookiesSessionsAndTokens.java) |
| ✅ 068 | Build an HTTP Server From Sockets | core | [md](src/m05_web/L068_BuildAnHTTPServerFromSockets.md) | [java](src/m05_web/L068_BuildAnHTTPServerFromSockets.java) |
| ✅ 069 | Blocking, Non-blocking and Event Loops | advanced | [md](src/m05_web/L069_BlockingNonBlockingAndEventLoops.md) | [java](src/m05_web/L069_BlockingNonBlockingAndEventLoops.java) |
| ✅ 070 | Load Balancers and Reverse Proxies | core | [md](src/m05_web/L070_LoadBalancersAndReverseProxies.md) | [java](src/m05_web/L070_LoadBalancersAndReverseProxies.java) |
| ✅ 071 | WebSockets, SSE and Polling | core | [md](src/m05_web/L071_WebSocketsSSEAndPolling.md) | [java](src/m05_web/L071_WebSocketsSSEAndPolling.java) |
| ✅ 072 | Timeouts | core | [md](src/m05_web/L072_Timeouts.md) | [java](src/m05_web/L072_Timeouts.java) |

## Databases and SQL

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 073 | The Relational Model and Keys | basic | [md](src/m06_sql/L073_TheRelationalModelAndKeys.md) | [py](src/m06_sql/L073_TheRelationalModelAndKeys.py) |
| ✅ 074 | SELECT, WHERE and NULL | basic | [md](src/m06_sql/L074_SELECTWHEREAndNULL.md) | [py](src/m06_sql/L074_SELECTWHEREAndNULL.py) |
| ✅ 075 | Joins | basic | [md](src/m06_sql/L075_Joins.md) | [py](src/m06_sql/L075_Joins.py) |
| ✅ 076 | Aggregation, GROUP BY and HAVING | basic | [md](src/m06_sql/L076_AggregationGROUPBYAndHAVING.md) | [py](src/m06_sql/L076_AggregationGROUPBYAndHAVING.py) |
| ✅ 077 | Subqueries and CTEs | core | [md](src/m06_sql/L077_SubqueriesAndCTEs.md) | [py](src/m06_sql/L077_SubqueriesAndCTEs.py) |
| ✅ 078 | Window Functions | core | [md](src/m06_sql/L078_WindowFunctions.md) | [py](src/m06_sql/L078_WindowFunctions.py) |
| ✅ 079 | Normalisation and Denormalisation | core | [md](src/m06_sql/L079_NormalisationAndDenormalisation.md) | [py](src/m06_sql/L079_NormalisationAndDenormalisation.py) |
| ✅ 080 | Constraints and Schema Design | core | [md](src/m06_sql/L080_ConstraintsAndSchemaDesign.md) | [py](src/m06_sql/L080_ConstraintsAndSchemaDesign.py) |
| ✅ 081 | B-Tree Indexes | core | [md](src/m06_sql/L081_BTreeIndexes.md) | [py](src/m06_sql/L081_BTreeIndexes.py) |
| ✅ 082 | Composite, Covering and Partial Indexes | advanced | [md](src/m06_sql/L082_CompositeCoveringAndPartialIndexes.md) | [py](src/m06_sql/L082_CompositeCoveringAndPartialIndexes.py) |
| ✅ 083 | Reading Query Plans | advanced | [md](src/m06_sql/L083_ReadingQueryPlans.md) | [py](src/m06_sql/L083_ReadingQueryPlans.py) |
| ✅ 084 | JDBC and Prepared Statements | basic | [md](src/m06_sql/L084_JDBCAndPreparedStatements.md) | [py](src/m06_sql/L084_JDBCAndPreparedStatements.py) |
| ✅ 085 | Connection Pools | core | [md](src/m06_sql/L085_ConnectionPools.md) | [py](src/m06_sql/L085_ConnectionPools.py) |
| ✅ 086 | Pagination | core | [md](src/m06_sql/L086_Pagination.md) | [py](src/m06_sql/L086_Pagination.py) |
| ✅ 087 | Migrations Without Downtime | advanced | [md](src/m06_sql/L087_MigrationsWithoutDowntime.md) | [py](src/m06_sql/L087_MigrationsWithoutDowntime.py) |
| ✅ 088 | NoSQL: Key-Value, Document, Column and Graph | core | [md](src/m06_sql/L088_NoSQLKeyValueDocumentColumnAndGraph.md) | [py](src/m06_sql/L088_NoSQLKeyValueDocumentColumnAndGraph.py) |

## Transactions and Storage

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 089 | ACID | core | [md](src/m07_transactions/L089_ACID.md) | [java](src/m07_transactions/L089_ACID.java) |
| ✅ 090 | Isolation Levels and Anomalies | advanced | [md](src/m07_transactions/L090_IsolationLevelsAndAnomalies.md) | [java](src/m07_transactions/L090_IsolationLevelsAndAnomalies.java) |
| ✅ 091 | MVCC | advanced | [md](src/m07_transactions/L091_MVCC.md) | [java](src/m07_transactions/L091_MVCC.java) |
| ✅ 092 | Pessimistic and Optimistic Locking | core | [md](src/m07_transactions/L092_PessimisticAndOptimisticLocking.md) | [java](src/m07_transactions/L092_PessimisticAndOptimisticLocking.java) |
| ✅ 093 | Database Deadlocks | core | [md](src/m07_transactions/L093_DatabaseDeadlocks.md) | [java](src/m07_transactions/L093_DatabaseDeadlocks.java) |
| ✅ 094 | Write-Ahead Logging and Durability | advanced | [md](src/m07_transactions/L094_WriteAheadLoggingAndDurability.md) | [java](src/m07_transactions/L094_WriteAheadLoggingAndDurability.java) |
| ✅ 095 | B-Trees vs LSM Trees | advanced | [md](src/m07_transactions/L095_BTreesVsLSMTrees.md) | [java](src/m07_transactions/L095_BTreesVsLSMTrees.java) |
| ✅ 096 | Replication | core | [md](src/m07_transactions/L096_Replication.md) | [java](src/m07_transactions/L096_Replication.java) |
| ✅ 097 | Partitioning and Sharding | advanced | [md](src/m07_transactions/L097_PartitioningAndSharding.md) | [java](src/m07_transactions/L097_PartitioningAndSharding.java) |

## Spring and Spring Boot

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 098 | Inversion of Control and the Container | core | [md](src/m08_spring/L098_InversionOfControlAndTheContainer.md) | [java](src/m08_spring/L098_InversionOfControlAndTheContainer.java) |
| ✅ 099 | Bean Scopes and Lifecycle | core | [md](src/m08_spring/L099_BeanScopesAndLifecycle.md) | [java](src/m08_spring/L099_BeanScopesAndLifecycle.java) |
| ✅ 100 | Auto-configuration and Starters | core | [md](src/m08_spring/L100_AutoConfigurationAndStarters.md) | [java](src/m08_spring/L100_AutoConfigurationAndStarters.java) |
| ✅ 101 | Configuration and Profiles | basic | [md](src/m08_spring/L101_ConfigurationAndProfiles.md) | [java](src/m08_spring/L101_ConfigurationAndProfiles.java) |
| ✅ 102 | REST Controllers | basic | [md](src/m08_spring/L102_RESTControllers.md) | [java](src/m08_spring/L102_RESTControllers.java) |
| ✅ 103 | Request Lifecycle: Filters, Interceptors, DispatcherServlet | core | [md](src/m08_spring/L103_RequestLifecycleFiltersInterceptorsDispatcherServlet.md) | [java](src/m08_spring/L103_RequestLifecycleFiltersInterceptorsDispatcherServlet.java) |
| ✅ 104 | Validation | basic | [md](src/m08_spring/L104_Validation.md) | [java](src/m08_spring/L104_Validation.java) |
| ✅ 105 | Global Error Handling | core | [md](src/m08_spring/L105_GlobalErrorHandling.md) | [java](src/m08_spring/L105_GlobalErrorHandling.java) |
| ✅ 106 | AOP and Proxies | advanced | [md](src/m08_spring/L106_AOPAndProxies.md) | [java](src/m08_spring/L106_AOPAndProxies.java) |
| ✅ 107 | @Transactional Deep Dive | advanced | [md](src/m08_spring/L107_TransactionalDeepDive.md) | [java](src/m08_spring/L107_TransactionalDeepDive.java) |
| ✅ 108 | Scheduling and Async | core | [md](src/m08_spring/L108_SchedulingAndAsync.md) | [java](src/m08_spring/L108_SchedulingAndAsync.java) |
| ✅ 109 | Actuator | core | [md](src/m08_spring/L109_Actuator.md) | [java](src/m08_spring/L109_Actuator.java) |
| ✅ 110 | Testing Spring Applications | core | [md](src/m08_spring/L110_TestingSpringApplications.md) | [java](src/m08_spring/L110_TestingSpringApplications.java) |

## JPA and Hibernate

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 111 | Entities and the Persistence Context | core | [md](src/m09_persistence/L111_EntitiesAndThePersistenceContext.md) | [java](src/m09_persistence/L111_EntitiesAndThePersistenceContext.java) |
| ✅ 112 | Relationships | core | [md](src/m09_persistence/L112_Relationships.md) | [java](src/m09_persistence/L112_Relationships.java) |
| ✅ 113 | Lazy Loading and the N+1 Problem | advanced | [md](src/m09_persistence/L113_LazyLoadingAndTheN1Problem.md) | [java](src/m09_persistence/L113_LazyLoadingAndTheN1Problem.java) |
| ✅ 114 | Fetch Strategies and Projections | advanced | [md](src/m09_persistence/L114_FetchStrategiesAndProjections.md) | [java](src/m09_persistence/L114_FetchStrategiesAndProjections.java) |
| ✅ 115 | Spring Data Repositories | core | [md](src/m09_persistence/L115_SpringDataRepositories.md) | [java](src/m09_persistence/L115_SpringDataRepositories.java) |
| ✅ 116 | Locking and Versioning in JPA | core | [md](src/m09_persistence/L116_LockingAndVersioningInJPA.md) | [java](src/m09_persistence/L116_LockingAndVersioningInJPA.java) |
| ✅ 117 | Batching and Performance | advanced | [md](src/m09_persistence/L117_BatchingAndPerformance.md) | [java](src/m09_persistence/L117_BatchingAndPerformance.java) |
| ✅ 118 | When to Skip the ORM | core | [md](src/m09_persistence/L118_WhenToSkipTheORM.md) | [java](src/m09_persistence/L118_WhenToSkipTheORM.java) |

## API Design and Security

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 119 | REST Resource Design | core | [md](src/m10_api_security/L119_RESTResourceDesign.md) | [java](src/m10_api_security/L119_RESTResourceDesign.java) |
| ✅ 120 | Versioning and Compatibility | core | [md](src/m10_api_security/L120_VersioningAndCompatibility.md) | [java](src/m10_api_security/L120_VersioningAndCompatibility.java) |
| ✅ 121 | Idempotency | core | [md](src/m10_api_security/L121_Idempotency.md) | [java](src/m10_api_security/L121_Idempotency.java) |
| ✅ 122 | Errors and Problem Details | core | [md](src/m10_api_security/L122_ErrorsAndProblemDetails.md) | [java](src/m10_api_security/L122_ErrorsAndProblemDetails.java) |
| ✅ 123 | gRPC and GraphQL | core | [md](src/m10_api_security/L123_GRPCAndGraphQL.md) | [java](src/m10_api_security/L123_GRPCAndGraphQL.java) |
| ✅ 124 | OpenAPI and Contract First | core | [md](src/m10_api_security/L124_OpenAPIAndContractFirst.md) | [java](src/m10_api_security/L124_OpenAPIAndContractFirst.java) |
| ✅ 125 | Password Storage | core | [md](src/m10_api_security/L125_PasswordStorage.md) | [java](src/m10_api_security/L125_PasswordStorage.java) |
| ✅ 126 | Authentication with Sessions and JWT | core | [md](src/m10_api_security/L126_AuthenticationWithSessionsAndJWT.md) | [java](src/m10_api_security/L126_AuthenticationWithSessionsAndJWT.java) |
| ✅ 127 | OAuth 2.0 and OpenID Connect | advanced | [md](src/m10_api_security/L127_OAuth20AndOpenIDConnect.md) | [java](src/m10_api_security/L127_OAuth20AndOpenIDConnect.java) |
| ✅ 128 | Authorisation: RBAC, ABAC and IDOR | core | [md](src/m10_api_security/L128_AuthorisationRBACABACAndIDOR.md) | [java](src/m10_api_security/L128_AuthorisationRBACABACAndIDOR.java) |
| ✅ 129 | SQL Injection and Input Handling | core | [md](src/m10_api_security/L129_SQLInjectionAndInputHandling.md) | [py](src/m10_api_security/L129_SQLInjectionAndInputHandling.py) |
| ✅ 130 | XSS, CSRF and CORS | core | [md](src/m10_api_security/L130_XSSCSRFAndCORS.md) | [java](src/m10_api_security/L130_XSSCSRFAndCORS.java) |
| ✅ 131 | Secrets and Encryption | core | [md](src/m10_api_security/L131_SecretsAndEncryption.md) | [java](src/m10_api_security/L131_SecretsAndEncryption.java) |

## Caching and Redis

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 132 | Caching Strategies | core | [md](src/m11_caching/L132_CachingStrategies.md) | [java](src/m11_caching/L132_CachingStrategies.java) |
| ✅ 133 | Eviction Policies | core | [md](src/m11_caching/L133_EvictionPolicies.md) | [java](src/m11_caching/L133_EvictionPolicies.java) |
| ✅ 134 | Invalidation and Consistency | advanced | [md](src/m11_caching/L134_InvalidationAndConsistency.md) | [java](src/m11_caching/L134_InvalidationAndConsistency.java) |
| ✅ 135 | Cache Stampede, Penetration and Avalanche | advanced | [md](src/m11_caching/L135_CacheStampedePenetrationAndAvalanche.md) | [java](src/m11_caching/L135_CacheStampedePenetrationAndAvalanche.java) |
| ✅ 136 | Redis Data Structures | core | [md](src/m11_caching/L136_RedisDataStructures.md) | [java](src/m11_caching/L136_RedisDataStructures.java) |
| ✅ 137 | Redis Persistence and Replication | advanced | [md](src/m11_caching/L137_RedisPersistenceAndReplication.md) | [java](src/m11_caching/L137_RedisPersistenceAndReplication.java) |
| ✅ 138 | Distributed Locks | advanced | [md](src/m11_caching/L138_DistributedLocks.md) | [java](src/m11_caching/L138_DistributedLocks.java) |
| ✅ 139 | Distributed Rate Limiting | advanced | [md](src/m11_caching/L139_DistributedRateLimiting.md) | [java](src/m11_caching/L139_DistributedRateLimiting.java) |
| ✅ 140 | CDNs | basic | [md](src/m11_caching/L140_CDNs.md) | [java](src/m11_caching/L140_CDNs.java) |

## Messaging and Async Processing

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 141 | Queues and Publish-Subscribe | core | [md](src/m12_messaging/L141_QueuesAndPublishSubscribe.md) | [java](src/m12_messaging/L141_QueuesAndPublishSubscribe.java) |
| ✅ 142 | Delivery Guarantees | core | [md](src/m12_messaging/L142_DeliveryGuarantees.md) | [java](src/m12_messaging/L142_DeliveryGuarantees.java) |
| ✅ 143 | Kafka: Topics, Partitions and Consumer Groups | core | [md](src/m12_messaging/L143_KafkaTopicsPartitionsAndConsumerGroups.md) | [java](src/m12_messaging/L143_KafkaTopicsPartitionsAndConsumerGroups.java) |
| ✅ 144 | Kafka: Ordering, Offsets and Rebalancing | advanced | [md](src/m12_messaging/L144_KafkaOrderingOffsetsAndRebalancing.md) | [java](src/m12_messaging/L144_KafkaOrderingOffsetsAndRebalancing.java) |
| ✅ 145 | RabbitMQ and Choosing a Broker | core | [md](src/m12_messaging/L145_RabbitMQAndChoosingABroker.md) | [java](src/m12_messaging/L145_RabbitMQAndChoosingABroker.java) |
| ✅ 146 | Retries, Backoff and Dead Letter Queues | core | [md](src/m12_messaging/L146_RetriesBackoffAndDeadLetterQueues.md) | [java](src/m12_messaging/L146_RetriesBackoffAndDeadLetterQueues.java) |
| ✅ 147 | Idempotent Consumers | core | [md](src/m12_messaging/L147_IdempotentConsumers.md) | [java](src/m12_messaging/L147_IdempotentConsumers.java) |
| ✅ 148 | The Transactional Outbox | advanced | [md](src/m12_messaging/L148_TheTransactionalOutbox.md) | [java](src/m12_messaging/L148_TheTransactionalOutbox.java) |
| ✅ 149 | Sagas | advanced | [md](src/m12_messaging/L149_Sagas.md) | [java](src/m12_messaging/L149_Sagas.java) |
| ✅ 150 | Event Sourcing and CQRS | advanced | [md](src/m12_messaging/L150_EventSourcingAndCQRS.md) | [java](src/m12_messaging/L150_EventSourcingAndCQRS.java) |

## Distributed Systems

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 151 | Why Distributed Systems Are Hard | core | [md](src/m13_distributed/L151_WhyDistributedSystemsAreHard.md) | [java](src/m13_distributed/L151_WhyDistributedSystemsAreHard.java) |
| ✅ 152 | CAP and PACELC | core | [md](src/m13_distributed/L152_CAPAndPACELC.md) | [java](src/m13_distributed/L152_CAPAndPACELC.java) |
| ✅ 153 | Consistency Models | advanced | [md](src/m13_distributed/L153_ConsistencyModels.md) | [java](src/m13_distributed/L153_ConsistencyModels.java) |
| ✅ 154 | Quorums | advanced | [md](src/m13_distributed/L154_Quorums.md) | [java](src/m13_distributed/L154_Quorums.java) |
| ✅ 155 | Leader Election and Raft | advanced | [md](src/m13_distributed/L155_LeaderElectionAndRaft.md) | [java](src/m13_distributed/L155_LeaderElectionAndRaft.java) |
| ✅ 156 | Clocks and Ordering | advanced | [md](src/m13_distributed/L156_ClocksAndOrdering.md) | [java](src/m13_distributed/L156_ClocksAndOrdering.java) |
| ✅ 157 | Consistent Hashing | core | [md](src/m13_distributed/L157_ConsistentHashing.md) | [java](src/m13_distributed/L157_ConsistentHashing.java) |
| ✅ 158 | Unique Id Generation | core | [md](src/m13_distributed/L158_UniqueIdGeneration.md) | [java](src/m13_distributed/L158_UniqueIdGeneration.java) |
| ✅ 159 | Bloom Filters and Sketches | advanced | [md](src/m13_distributed/L159_BloomFiltersAndSketches.md) | [java](src/m13_distributed/L159_BloomFiltersAndSketches.java) |
| ✅ 160 | Circuit Breakers and Bulkheads | core | [md](src/m13_distributed/L160_CircuitBreakersAndBulkheads.md) | [java](src/m13_distributed/L160_CircuitBreakersAndBulkheads.java) |
| ✅ 161 | Service Discovery and API Gateways | core | [md](src/m13_distributed/L161_ServiceDiscoveryAndAPIGateways.md) | [java](src/m13_distributed/L161_ServiceDiscoveryAndAPIGateways.java) |
| ✅ 162 | Monolith or Microservices | core | [md](src/m13_distributed/L162_MonolithOrMicroservices.md) | [java](src/m13_distributed/L162_MonolithOrMicroservices.java) |
| ✅ 163 | Two-Phase Commit and Why to Avoid It | advanced | [md](src/m13_distributed/L163_TwoPhaseCommitAndWhyToAvoidIt.md) | [java](src/m13_distributed/L163_TwoPhaseCommitAndWhyToAvoidIt.java) |

## Testing, DevOps and Observability

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 164 | The Test Pyramid and Test Doubles | basic | [md](src/m14_delivery/L164_TheTestPyramidAndTestDoubles.md) | [java](src/m14_delivery/L164_TheTestPyramidAndTestDoubles.java) |
| ✅ 165 | Testcontainers and Integration Tests | core | [md](src/m14_delivery/L165_TestcontainersAndIntegrationTests.md) | [java](src/m14_delivery/L165_TestcontainersAndIntegrationTests.java) |
| ✅ 166 | Load Testing | core | [md](src/m14_delivery/L166_LoadTesting.md) | [java](src/m14_delivery/L166_LoadTesting.java) |
| ✅ 167 | Git for Teams | basic | [md](src/m14_delivery/L167_GitForTeams.md) | [java](src/m14_delivery/L167_GitForTeams.java) |
| ✅ 168 | Linux for Backend Engineers | basic | [md](src/m14_delivery/L168_LinuxForBackendEngineers.md) | [java](src/m14_delivery/L168_LinuxForBackendEngineers.java) |
| ✅ 169 | Docker | core | [md](src/m14_delivery/L169_Docker.md) | [java](src/m14_delivery/L169_Docker.java) |
| ✅ 170 | Kubernetes | advanced | [md](src/m14_delivery/L170_Kubernetes.md) | [java](src/m14_delivery/L170_Kubernetes.java) |
| ✅ 171 | CI and CD | core | [md](src/m14_delivery/L171_CIAndCD.md) | [java](src/m14_delivery/L171_CIAndCD.java) |
| ✅ 172 | Deployment Strategies | core | [md](src/m14_delivery/L172_DeploymentStrategies.md) | [java](src/m14_delivery/L172_DeploymentStrategies.java) |
| ✅ 173 | Logs, Metrics and Traces | core | [md](src/m14_delivery/L173_LogsMetricsAndTraces.md) | [java](src/m14_delivery/L173_LogsMetricsAndTraces.java) |
| ✅ 174 | SLOs, Alerting and Incidents | core | [md](src/m14_delivery/L174_SLOsAlertingAndIncidents.md) | [java](src/m14_delivery/L174_SLOsAlertingAndIncidents.java) |

## Python for AI

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 175 | Python for Java Developers | basic | [md](src/m16_python/L175_PythonForJavaDevelopers.md) | [py](src/m16_python/L175_PythonForJavaDevelopers.py) |
| ✅ 176 | Data Structures and Comprehensions | basic | [md](src/m16_python/L176_DataStructuresAndComprehensions.md) | [py](src/m16_python/L176_DataStructuresAndComprehensions.py) |
| ✅ 177 | Functions, Decorators and Generators | core | [md](src/m16_python/L177_FunctionsDecoratorsAndGenerators.md) | [py](src/m16_python/L177_FunctionsDecoratorsAndGenerators.py) |
| ✅ 178 | Classes, Dataclasses and Typing | basic | [md](src/m16_python/L178_ClassesDataclassesAndTyping.md) | [py](src/m16_python/L178_ClassesDataclassesAndTyping.py) |
| ✅ 179 | asyncio | core | [md](src/m16_python/L179_Asyncio.md) | [py](src/m16_python/L179_Asyncio.py) |
| ✅ 180 | NumPy and Vectorised Thinking | core | [md](src/m16_python/L180_NumPyAndVectorisedThinking.md) | [py](src/m16_python/L180_NumPyAndVectorisedThinking.py) |
| ✅ 181 | pandas | core | [md](src/m16_python/L181_Pandas.md) | [py](src/m16_python/L181_Pandas.py) |
| ✅ 182 | FastAPI and Pydantic | core | [md](src/m16_python/L182_FastAPIAndPydantic.md) | [py](src/m16_python/L182_FastAPIAndPydantic.py) |

## Machine Learning Foundations

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 183 | What Learning From Data Means | basic | [md](src/m17_ml/L183_WhatLearningFromDataMeans.md) | [py](src/m17_ml/L183_WhatLearningFromDataMeans.py) |
| ✅ 184 | Vectors, Matrices and Dot Products | basic | [md](src/m17_ml/L184_VectorsMatricesAndDotProducts.md) | [py](src/m17_ml/L184_VectorsMatricesAndDotProducts.py) |
| ✅ 185 | Probability You Actually Need | core | [md](src/m17_ml/L185_ProbabilityYouActuallyNeed.md) | [py](src/m17_ml/L185_ProbabilityYouActuallyNeed.py) |
| ✅ 186 | Linear Regression and Gradient Descent | core | [md](src/m17_ml/L186_LinearRegressionAndGradientDescent.md) | [py](src/m17_ml/L186_LinearRegressionAndGradientDescent.py) |
| ✅ 187 | Logistic Regression and Classification | core | [md](src/m17_ml/L187_LogisticRegressionAndClassification.md) | [py](src/m17_ml/L187_LogisticRegressionAndClassification.py) |
| ✅ 188 | Train, Validation, Test and Overfitting | core | [md](src/m17_ml/L188_TrainValidationTestAndOverfitting.md) | [py](src/m17_ml/L188_TrainValidationTestAndOverfitting.py) |
| ✅ 189 | Precision, Recall and Other Metrics | core | [md](src/m17_ml/L189_PrecisionRecallAndOtherMetrics.md) | [py](src/m17_ml/L189_PrecisionRecallAndOtherMetrics.py) |
| ✅ 190 | Decision Trees and Ensembles | core | [md](src/m17_ml/L190_DecisionTreesAndEnsembles.md) | [py](src/m17_ml/L190_DecisionTreesAndEnsembles.py) |
| ✅ 191 | A Neural Network From Scratch | advanced | [md](src/m17_ml/L191_ANeuralNetworkFromScratch.md) | [py](src/m17_ml/L191_ANeuralNetworkFromScratch.py) |
| ✅ 192 | Backpropagation | advanced | [md](src/m17_ml/L192_Backpropagation.md) | [py](src/m17_ml/L192_Backpropagation.py) |
| ✅ 193 | Embeddings | core | [md](src/m17_ml/L193_Embeddings.md) | [py](src/m17_ml/L193_Embeddings.py) |

## How LLMs Work

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 194 | Next-Word Prediction, Temperature and Sampling | basic | [md](src/m18_llm/L194_NextWordPredictionTemperatureAndSampling.md) | [py](src/m18_llm/L194_NextWordPredictionTemperatureAndSampling.py) |
| ✅ 195 | Tokens and Tokenisers | basic | [md](src/m18_llm/L195_TokensAndTokenisers.md) | [py](src/m18_llm/L195_TokensAndTokenisers.py) |
| ✅ 196 | From N-grams to Neural Language Models | core | [md](src/m18_llm/L196_FromNGramsToNeuralLanguageModels.md) | [py](src/m18_llm/L196_FromNGramsToNeuralLanguageModels.py) |
| ✅ 197 | Attention | advanced | [md](src/m18_llm/L197_Attention.md) | [py](src/m18_llm/L197_Attention.py) |
| ✅ 198 | The Transformer Block | advanced | [md](src/m18_llm/L198_TheTransformerBlock.md) | [py](src/m18_llm/L198_TheTransformerBlock.py) |
| ✅ 199 | Positions and Context Windows | core | [md](src/m18_llm/L199_PositionsAndContextWindows.md) | [py](src/m18_llm/L199_PositionsAndContextWindows.py) |
| ✅ 200 | How Models Are Trained: Pretraining to Preference Tuning | core | [md](src/m18_llm/L200_HowModelsAreTrainedPretrainingToPreferenceTuning.md) | [py](src/m18_llm/L200_HowModelsAreTrainedPretrainingToPreferenceTuning.py) |
| ✅ 201 | Fine-Tuning and LoRA | advanced | [md](src/m18_llm/L201_FineTuningAndLoRA.md) | [py](src/m18_llm/L201_FineTuningAndLoRA.py) |
| ✅ 202 | Inference: KV Cache, Batching and Quantisation | advanced | [md](src/m18_llm/L202_InferenceKVCacheBatchingAndQuantisation.md) | [py](src/m18_llm/L202_InferenceKVCacheBatchingAndQuantisation.py) |
| ✅ 203 | Hallucination and Its Limits | core | [md](src/m18_llm/L203_HallucinationAndItsLimits.md) | [py](src/m18_llm/L203_HallucinationAndItsLimits.py) |

## Building With LLMs

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 204 | Calling a Model API | basic | [md](src/m19_llm_apps/L204_CallingAModelAPI.md) | [py](src/m19_llm_apps/L204_CallingAModelAPI.py) |
| ✅ 205 | Prompt Engineering | core | [md](src/m19_llm_apps/L205_PromptEngineering.md) | [py](src/m19_llm_apps/L205_PromptEngineering.py) |
| ✅ 206 | Structured Output | core | [md](src/m19_llm_apps/L206_StructuredOutput.md) | [py](src/m19_llm_apps/L206_StructuredOutput.py) |
| ✅ 207 | Streaming | core | [md](src/m19_llm_apps/L207_Streaming.md) | [py](src/m19_llm_apps/L207_Streaming.py) |
| ✅ 208 | Tool Use | core | [md](src/m19_llm_apps/L208_ToolUse.md) | [py](src/m19_llm_apps/L208_ToolUse.py) |
| ✅ 209 | Conversation State and Context Management | advanced | [md](src/m19_llm_apps/L209_ConversationStateAndContextManagement.md) | [py](src/m19_llm_apps/L209_ConversationStateAndContextManagement.py) |
| ✅ 210 | Prompt Caching, Cost and Latency | core | [md](src/m19_llm_apps/L210_PromptCachingCostAndLatency.md) | [py](src/m19_llm_apps/L210_PromptCachingCostAndLatency.py) |
| ✅ 211 | Errors, Retries and Rate Limits | core | [md](src/m19_llm_apps/L211_ErrorsRetriesAndRateLimits.md) | [py](src/m19_llm_apps/L211_ErrorsRetriesAndRateLimits.py) |
| ✅ 212 | Prompt Injection and Safety | advanced | [md](src/m19_llm_apps/L212_PromptInjectionAndSafety.md) | [py](src/m19_llm_apps/L212_PromptInjectionAndSafety.py) |

## Retrieval and Agents

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 213 | Vector Search | core | [md](src/m20_rag_agents/L213_VectorSearch.md) | [py](src/m20_rag_agents/L213_VectorSearch.py) |
| ✅ 214 | Approximate Nearest Neighbours: HNSW and IVF | advanced | [md](src/m20_rag_agents/L214_ApproximateNearestNeighboursHNSWAndIVF.md) | [py](src/m20_rag_agents/L214_ApproximateNearestNeighboursHNSWAndIVF.py) |
| ✅ 215 | Chunking | core | [md](src/m20_rag_agents/L215_Chunking.md) | [py](src/m20_rag_agents/L215_Chunking.py) |
| ✅ 216 | Retrieval Augmented Generation End to End | core | [md](src/m20_rag_agents/L216_RetrievalAugmentedGenerationEndToEnd.md) | [py](src/m20_rag_agents/L216_RetrievalAugmentedGenerationEndToEnd.py) |
| ✅ 217 | Hybrid Search and Reranking | advanced | [md](src/m20_rag_agents/L217_HybridSearchAndReranking.md) | [py](src/m20_rag_agents/L217_HybridSearchAndReranking.py) |
| ✅ 218 | Evaluating Retrieval | core | [md](src/m20_rag_agents/L218_EvaluatingRetrieval.md) | [py](src/m20_rag_agents/L218_EvaluatingRetrieval.py) |
| ✅ 219 | The Agent Loop | core | [md](src/m20_rag_agents/L219_TheAgentLoop.md) | [py](src/m20_rag_agents/L219_TheAgentLoop.py) |
| ✅ 220 | Designing Tools for Agents | core | [md](src/m20_rag_agents/L220_DesigningToolsForAgents.md) | [py](src/m20_rag_agents/L220_DesigningToolsForAgents.py) |
| ✅ 221 | Model Context Protocol | core | [md](src/m20_rag_agents/L221_ModelContextProtocol.md) | [py](src/m20_rag_agents/L221_ModelContextProtocol.py) |
| ✅ 222 | Memory and Multi-Agent Patterns | advanced | [md](src/m20_rag_agents/L222_MemoryAndMultiAgentPatterns.md) | [py](src/m20_rag_agents/L222_MemoryAndMultiAgentPatterns.py) |

## Evals and AI in Production

| # | Lesson | Level | Notes | Code |
|---|---|---|---|---|
| ✅ 223 | Evals: Measuring LLM Systems | core | [md](src/m21_ai_production/L223_EvalsMeasuringLLMSystems.md) | [py](src/m21_ai_production/L223_EvalsMeasuringLLMSystems.py) |
| ✅ 224 | LLM as a Judge | advanced | [md](src/m21_ai_production/L224_LLMAsAJudge.md) | [py](src/m21_ai_production/L224_LLMAsAJudge.py) |
| ✅ 225 | Guardrails | core | [md](src/m21_ai_production/L225_Guardrails.md) | [py](src/m21_ai_production/L225_Guardrails.py) |
| ✅ 226 | Monitoring AI Systems | core | [md](src/m21_ai_production/L226_MonitoringAISystems.md) | [py](src/m21_ai_production/L226_MonitoringAISystems.py) |
| ✅ 227 | Serving AI Behind a Java Backend | core | [md](src/m21_ai_production/L227_ServingAIBehindAJavaBackend.md) | [py](src/m21_ai_production/L227_ServingAIBehindAJavaBackend.py) |
| ✅ 228 | AI System Design: A Support Assistant | advanced | [md](src/m21_ai_production/L228_AISystemDesignASupportAssistant.md) | [py](src/m21_ai_production/L228_AISystemDesignASupportAssistant.py) |
