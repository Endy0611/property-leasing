# Scope, models and git

- Before a real change, show a short plan: what exists (paths), what changes, how it is tested. Wait for approval. Approved cards count as approval, also for agents. A typo, one-line or docs-only edit needs no plan.
- Change one app per card. Prefer targeted fixes over broad refactors. Create the fewest new files and classes that do the job.
- No unrelated refactors, renames or formatting. Say why before adding a dependency, table or folder.
- Never weaken a test, constraint or permission check to get a green build.
- Edit `.claude/settings*.json` and hooks only when the user asked for that change.
- Prefer a recommendation over a question. Ask only about product choices. Decide engineering details yourself.

**Models.** Sonnet 5.5 at medium effort only, for the main session and every agent. Never switch to Opus, and never use `high`, `xhigh` or `max`. A card failed twice: stop, check that the card was clear and small, split it or ask the user.

**Agents.** Use one only for a separate, big job. Under about 10 tool calls, do it yourself: each agent starts with an empty context. An agent edits only the files on its card, does not commit, and returns the handoff block in `token-saving`. Do not pass a model when starting an agent.

**Git.** Commit, push, merge or open a pull request only when the user asks. Work on a branch (`feat/`, `fix/`, `chore/`), never on main. One pull request does one thing. Read the staged diff first. No secrets or build output in a commit. Never rewrite shared history.
