---
description: Build the next Ready cards, or the ones you name, then review them as one batch
argument-hint: "[card ids]"
disable-model-invocation: true
---

Build: $ARGUMENTS (if empty, the top Ready cards whose Needs are done)

1. Read `.agents/board.md` and `.agents/lessons.md`. Approved cards are the plan. No card: run the steps of `/plan-feature` and stop for approval.
2. If a card's Context no longer matches the code, correct the card first.
3. Small card: build it yourself with the matching skill. Big or separate: send it to the agent named on the card.
4. Order for a resource: migration, API, tests, then UI. Run cards in the same shared file one after the other.
5. Write each handoff under its card and move it. Update the board after every card, so a stopped session loses nothing.
6. When a batch is ready, run one `code-reviewer` for the batch.
7. Report in 5 lines or fewer.

Stop and ask if a card needs files outside its list, or the same card fails twice.
