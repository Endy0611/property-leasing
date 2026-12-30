# Saving tokens

Correct work comes first. A wrong shortcut costs more than a file read.

- Search first, then read only the lines you need. For a file over 300 lines, find the line number and read that part. Do not re-read a file that has not changed.
- Do not list or scan the whole repository. Start from the module, route or table in the card.
- Read only the master prompt section named in `.agents/project.md`. Never the whole file.
- Never open lockfiles, `build/`, `.next/`, `node_modules/` or minified files. For a log, search for the error and read around it.
- Keep command output small: `./gradlew -q`, `git diff --stat` before a full diff, one test class before the whole suite. Run the full suite once, before `DONE`.
- Join related edits to one file into one edit. Do not print code in chat that you already wrote to a file.
- Copy the closest existing resource (same layers, names, tests) instead of designing again.
- Reports are under 30 lines. Give `path:line`, not pasted code.
- When a new, unrelated task starts, suggest `/clear`. The board holds the plan, so nothing is lost.

**Stop the line.** A check fails: fix it first. The same fix fails twice: stop, and write down what you tried, the exact error and your best theory.

**Handoff** (agents, 10 lines or fewer):
```md
- Result: DONE | PARTIAL | BLOCKED
- Changed: `path` (why)
- Checks: `command` -> real result
- Next needs to know: facts, or none
- Risks: one line each, or none
```
**Lessons.** A trap others will hit: add `- <trap> -> <what to do>` to `.agents/lessons.md`.
