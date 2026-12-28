#!/usr/bin/env python3
"""Writes README.md from curriculum.txt, ticking the lessons whose notes exist."""
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
LEVELS = {"b": "basic", "c": "core", "a": "advanced"}


def lessons():
    """Yields (module_folder, module_title, language, number, title, level)."""
    module, number = None, 0
    for line in (ROOT / "tools" / "curriculum.txt").read_text().splitlines():
        if not line.strip() or line.startswith("#"):
            continue
        if line.startswith("@ "):
            module = [part.strip() for part in line[2:].split("|")]
        else:
            title, level = (part.strip() for part in line.rsplit("|", 1))
            number += 1
            yield (*module, number, title, LEVELS[level])


def stem(number, title):
    words = re.findall(r"[A-Za-z0-9]+", title)
    return f"L{number:03d}_" + "".join(w[0].upper() + w[1:] for w in words)


def main():
    rows = list(lessons())
    done = 0
    body = []
    current = None
    for folder, module, language, number, title, level in rows:
        if folder != current:
            current = folder
            body.append(f"\n## {module}\n\n| # | Lesson | Level | Notes | Code |\n|---|---|---|---|---|")
        base = f"src/{folder}/{stem(number, title)}"
        ext = "java" if language == "java" else "py"
        if (ROOT / f"{base}.md").exists():  # a lesson may use the other language, for example JDBC
            ext = "java" if (ROOT / f"{base}.java").exists() else "py"
        written = (ROOT / f"{base}.md").exists()
        done += written
        links = f"[md]({base}.md) | [{ext}]({base}.{ext})" if written else " | "
        body.append(f"| {'✅ ' if written else ''}{number:03d} | {title} | {level} | {links} |")

    head = f"""# BACKENDMASTER: Java backend and AI, from basics to mastery

**{len(rows)} lessons**, to be read in order. Each has two files side by side:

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

## Progress: {done} / {len(rows)} written
"""
    (ROOT / "README.md").write_text(head + "\n".join(body) + "\n")
    print(f"README: {done}/{len(rows)}")


if __name__ == "__main__":
    main()
