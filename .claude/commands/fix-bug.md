---
description: Find the cause of a bug, prove it with a failing test, then make the smallest fix
argument-hint: <what is wrong, with the error text>
disable-model-invocation: true
---

Bug: $ARGUMENTS

1. Search `.agents/lessons.md` for the error text first.
2. Find the cause (`path:line`) by searching from the error, not by reading whole modules. Reproduce it with a failing test when it is code.
3. Show the cause and the planned smallest fix. Wait for approval before changing code.
4. Fix, run that test and the related tests. Report: cause, fix, checks. If others can hit the same trap, add one line to `.agents/lessons.md`.

Cause unclear, crosses layers, or one fix already failed: use `architect` once, with what you learned.
