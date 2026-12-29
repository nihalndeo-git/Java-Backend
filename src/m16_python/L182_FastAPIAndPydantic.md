# L182 · FastAPI and Pydantic

| | |
|---|---|
| **Module** | Python for AI |
| **Level** | core |
| **Code** | [`L182_FastAPIAndPydantic.py`](./L182_FastAPIAndPydantic.py) · `./run.sh 182` |

---

## 1. The problem in plain words

Your model or script needs to be called by other services. **FastAPI** turns typed functions into an HTTP API, and **Pydantic** checks every input.

## 2. Pydantic

```python
from pydantic import BaseModel, Field, ValidationError

class Ask(BaseModel):
    question: str = Field(min_length=1, max_length=500)
    top_k: int = Field(default=3, ge=1, le=20)

print(Ask(question="hi", top_k="5"))      # "5" is converted to 5
try:
    Ask(question="", top_k=99)
except ValidationError as e:
    print(len(e.errors()), "problems")
```

## 3. FastAPI

```python
from fastapi import FastAPI, HTTPException
from fastapi.testclient import TestClient
from pydantic import BaseModel

app = FastAPI()
DOCS = {1: "refund policy"}

class Doc(BaseModel):
    text: str

@app.get("/docs-store/{doc_id}", response_model=Doc)
def read(doc_id: int):
    if doc_id not in DOCS:
        raise HTTPException(404, "no such document")
    return {"text": DOCS[doc_id], "secret": "dropped by response_model"}

client = TestClient(app)
print(client.get("/docs-store/1").json())
print(client.get("/docs-store/abc").status_code)
```

Types give parsing, validation (`422`), and OpenAPI docs at `/docs`. `Depends` injects shared things such as a database session.

## 4. `def` or `async def`?

`async def` only if everything inside awaits. A plain `def` route runs in a thread pool, which is the safe choice for blocking libraries.

## 5. In real backend work

Run with `uvicorn`, load models **once** at startup (lifespan), set timeouts, add health endpoints, and put authentication in a dependency.

## 6. Traps

| Trap | Effect |
|---|---|
| Blocking call in `async def` | all requests stall |
| No `response_model` | internal fields leak |
| Loading the model per request | unusable latency |

## 7. Interview questions

**Q1. Where does validation happen?** Before your function runs.

**Q2. Compared with Spring?** `Depends` is injection; models are DTOs with Bean Validation.

## 8. Cheat-sheet

> - Models in, models out
> - 422 for invalid input
> - Load heavy things once
> - **#1 trap:** blocking the loop

The program builds the routing and validation itself, so it runs without FastAPI.

## 9. Try it yourself

1. Add a length limit to the program's validator.
2. Add an authentication dependency.
