# Card

Copy the block. Delete a line only where it says that you may.

```md
### C-000 <what works afterwards, in a few words>
- Phase: P4
- Agent: <architect | backend-developer | frontend-developer | test-engineer | main session>
- Model: sonnet-medium <leave out for the agent's normal level>
- Size: S | M
- Risk: none | schema | security | rule
- Outcome: <one sentence a user would notice>
- Checks: <test cases or commands that prove it>
- Files: <paths it may edit>
- Out of scope: <what not to touch>
- Needs: <card ids, or nothing>
- Context: <path:line of the closest code; master prompt section>
- Blocked: <one question. Delete this line when nothing blocks>
```

S is about 25 tool calls, M about 60. No bigger: split by behavior. When finished, add the handoff block (see `rules/token-saving.md`) below the card.

## Example

```md
### C-020 A lease cannot overlap another active lease on the same property
- Phase: P4
- Agent: backend-developer
- Size: M
- Risk: rule, schema
- Outcome: Creating or activating an overlapping lease is refused with a clear message
- Checks: overlap rejected (409); starts the day after another ends accepted; DRAFT lease may overlap; two parallel requests leave one ACTIVE; constraint also blocks a direct insert
- Files: LeaseServiceImpl, LeaseRepository, migration V6, lease tests
- Out of scope: lease screens
- Needs: C-019
- Context: LeaseServiceImpl.java:60; master prompt 2 (BR-3), 9
```
