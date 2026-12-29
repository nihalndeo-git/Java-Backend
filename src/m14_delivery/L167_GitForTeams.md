# L167 · Git for Teams

| | |
|---|---|
| **Module** | Testing, DevOps and Observability |
| **Level** | basic |
| **Code** | [`L167_GitForTeams.java`](./L167_GitForTeams.java) · `./run.sh 167` |

---

## 1. The problem in plain words

Git records **snapshots** of your project and how they relate, so a team can work at once and get any version back.

## 2. The model

A **commit** points to a tree of files and to its parent commits. Its id is a hash of all that, so changing anything makes a new commit. A **branch** is just a movable name for a commit.

Three places: working tree → staging area (`add`) → repository (`commit`).

## 3. Commands that matter

| Task | Command |
|---|---|
| Combine, keeping history | `git merge` |
| Replay your commits on a new base | `git rebase` |
| Undo a pushed commit safely | `git revert` |
| Copy one commit | `git cherry-pick` |
| Find lost work | `git reflog` |
| Find the commit that broke it | `git bisect` |

## 4. The golden rule

Do not rewrite commits **others already have**. Rebase your own unpushed or personal branch; revert shared history.

## 5. In real backend work

Small branches, small pull requests, frequent integration (trunk-based development). Messages say **why**. `bisect` with an automated test finds a regression in a handful of steps.

## 6. Traps

| Trap | Effect |
|---|---|
| Committing a secret | it stays in history: rotate it |
| `push --force` | can erase a colleague's work; prefer `--force-with-lease` |
| Long-lived branches | painful merges |

## 7. Interview questions

**Q1. Merge against rebase?** Merge preserves what happened; rebase makes a straight line by rewriting.

**Q2. `reset` against `revert`?** Reset moves the branch; revert adds a new commit.

## 8. Cheat-sheet

> - Commits are immutable snapshots
> - Branches are pointers
> - Never rewrite shared history
> - **#1 trap:** force push

## 9. Try it yourself

1. Add a merge commit with two parents.
2. Why does rebase change commit ids?
