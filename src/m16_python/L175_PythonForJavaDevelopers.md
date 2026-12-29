# L175 · Python for Java Developers

| | |
|---|---|
| **Module** | Python for AI |
| **Level** | basic |
| **Code** | [`L175_PythonForJavaDevelopers.py`](./L175_PythonForJavaDevelopers.py) · `./run.sh 175` |

---

## 1. The problem in plain words

You know Java. AI work happens in Python. Most ideas carry over; the habits that bite are about types, mutability and truth.

## 2. Side by side

| Java | Python |
|---|---|
| `{ }` blocks | indentation |
| declared types | types belong to **objects**, not names |
| `null` | `None` (test with `is None`) |
| `List`, `Map`, `Set` | `list`, `dict`, `set` |
| `try-with-resources` | `with` |
| interfaces | duck typing, or `Protocol` |
| `final` | convention only |

```python
def total(prices, tax=0.18):
    return sum(prices) * (1 + tax)

name = "Asha"
print(f"{name} owes {total([100, 50]):.2f}")
```

## 3. The traps Java developers hit

```python
def add(item, bag=[]):      # the default is created ONCE
    bag.append(item)
    return bag

add(1)
print(add(2))               # [1, 2]
```

Use `bag=None` and create inside. Also: `==` compares values and `is` compares identity; `b = a` copies the **reference**; empty containers, `0` and `""` are all false.

## 4. In real backend work

Use a virtual environment per project (`python -m venv .venv`), pin dependencies, add type hints and check them with mypy or pyright, format and lint with ruff, test with pytest.

## 5. The GIL

In standard CPython, one thread runs Python code at a time. Threads help **waiting** work; use processes for heavy computation. Libraries such as NumPy release it inside their own code. Newer versions offer an optional free-threaded build.

## 6. Traps

| Trap | Effect |
|---|---|
| Mutable default argument | shared state between calls |
| `except:` with nothing named | swallows even Ctrl-C |
| Naming a file `random.py` | it shadows the standard module |

## 7. Interview questions

**Q1. Is Python pass by value or reference?** Object references are passed by value.

**Q2. List against tuple?** Mutable against immutable; a tuple of immutables can be a dict key.

## 8. Cheat-sheet

> - `is None`, not `== None`
> - Never a mutable default
> - `with` for resources
> - **#1 trap:** shared references

## 9. Try it yourself

1. Rewrite a small Java class of yours.
2. Predict `[[0] * 2] * 3` after setting one cell.
