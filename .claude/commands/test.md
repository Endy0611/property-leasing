---
description: Run only the tests that the current changes need
disable-model-invocation: true
---

1. `git diff --stat` in each app folder to see what changed.
2. Run the test class of each changed backend class, and lint plus type-check for changed UI files. Quiet mode.
3. Run the full suite only if asked, or once before `DONE`.
4. Report passed, failed, not run. For each failure: `path:line` and one-line cause. Fix nothing unless asked.
