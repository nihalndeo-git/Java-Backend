# L177 · Functions, Decorators and Generators

| | |
|---|---|
| **Module** | Python for AI |
| **Level** | core |
| **Code** | [`L177_FunctionsDecoratorsAndGenerators.py`](./L177_FunctionsDecoratorsAndGenerators.py) · `./run.sh 177` |

---

## 1. The problem in plain words

Functions are values in Python. That gives two tools used everywhere in AI libraries: **decorators** wrap behaviour around a function, and **generators** produce values one at a time.

## 2. Closures and decorators

```python
import functools

def retry(times):
    def wrap(fn):
        @functools.wraps(fn)
        def call(*args, **kwargs):
            for attempt in range(times):
                try:
                    return fn(*args, **kwargs)
                except ConnectionError:
                    if attempt == times - 1:
                        raise
        return call
    return wrap

@retry(3)
def fetch():
    return "ok"

print(fetch(), fetch.__name__)
```

`@retry(3)` means `fetch = retry(3)(fetch)`. It is Spring AOP in a few lines.

## 3. Generators

```python
def batches(items, size):
    for i in range(0, len(items), size):
        yield items[i:i + size]

print(list(batches([1, 2, 3, 4, 5], 2)))
```

`yield` pauses the function and resumes on the next request. Memory stays flat, which is why token streams and large files use them.

## 4. Arguments

`*args` collects positional, `**kwargs` named. Parameters after a bare `*` must be named at the call.

## 5. Traps

| Trap | Effect |
|---|---|
| Reusing a generator | it is already empty |
| Forgetting `functools.wraps` | names and docs are lost |
| Lambdas in a loop capturing `i` | all see the last value |
| Generator never consumed | its body never runs |

## 6. Interview questions

**Q1. Generator against list?** Lazy and single-use against stored and reusable.

**Q2. What is a closure?** A function that keeps variables from where it was made.

## 7. Cheat-sheet

> - `@d` is `f = d(f)`
> - `yield` = pause and resume
> - `with` for cleanup
> - **#1 trap:** late binding in loops

## 8. Try it yourself

1. Write a `@timed` decorator.
2. Chain two generators: read lines, then filter.
