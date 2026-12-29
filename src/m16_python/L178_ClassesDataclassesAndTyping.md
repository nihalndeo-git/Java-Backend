# L178 · Classes, Dataclasses and Typing

| | |
|---|---|
| **Module** | Python for AI |
| **Level** | basic |
| **Code** | [`L178_ClassesDataclassesAndTyping.py`](./L178_ClassesDataclassesAndTyping.py) · `./run.sh 178` |

---

## 1. The problem in plain words

Passing dictionaries around works until a key is misspelt. **Dataclasses** and **type hints** give structure without Java's ceremony.

## 2. Dataclasses

```python
from dataclasses import dataclass, field
from typing import List

@dataclass(frozen=True)
class Money:
    amount: int
    currency: str = "INR"

@dataclass
class Cart:
    items: List[str] = field(default_factory=list)

print(Money(5) == Money(5), Cart(), Money(5))
```

You get `__init__`, `__repr__` and `__eq__`, like a Java record.

## 3. Type hints

```python
from typing import Optional, Protocol

class Sender(Protocol):
    def send(self, to: str) -> None: ...

def notify(sender: Sender, user: Optional[str]) -> None:
    if user is not None:
        sender.send(user)
```

Hints are **not enforced at run time**. A checker (mypy, pyright) reads them. Python 3.10 and later also allow `str | None`.

A `Protocol` is matched by shape: no `implements` needed.

## 4. Special methods

`__len__`, `__getitem__`, `__iter__`, `__enter__` and `__exit__` let your class work with `len`, indexing, `for` and `with`.

## 5. Traps

| Trap | Effect |
|---|---|
| Mutable class attribute | shared by every instance |
| Trusting hints for input | wrong types flow through; validate (Pydantic) |
| Defining `__eq__` without `__hash__` | object becomes unhashable |
| Forgetting `self` | confusing argument errors |

## 6. Interview questions

**Q1. Dataclass against Pydantic model?** A dataclass stores; Pydantic also validates and converts.

**Q2. What is duck typing?** If it has the method, it can be used.

## 7. Cheat-sheet

> - `frozen=True` for values
> - `default_factory` for lists
> - Hints are for tools
> - **#1 trap:** shared class attributes

## 8. Try it yourself

1. Add `__len__` and `__iter__` to the cart.
2. Order a dataclass with `order=True`.
