# Property Leasing: Claude Code setup

## Install
1. Put this `.claude` folder, `CLAUDE.md`, `PROPERTY_LEASING_MASTER_PROMPT.md` and `.agents/` in the project root. `property-leasing-api/` and `property-leasing-web/` will sit beside them.
2. Run `claude` from the root folder. Check with `/agents`, `/hooks` and `/context`.

Needs a recent Claude Code and Node.js (for the hooks).

## What to type

| Type | For |
|---|---|
| `/plan-feature <resource>` | A plan and small cards to approve, no code |
| `/build [card ids]` | Build Ready cards, then one review |
| `/fix-bug <error>` | Cause first, then the smallest fix |
| `/test` | Only the tests the changes need |
| `/review-changes` | Review the current branch |

Start with `/build C-001`, or ask for the cards you want first.

## Using fewer tokens
- `/clear` when you start a different task. The board keeps the plan.
- Name the file, screen or endpoint in your message.
- One resource at a time, end to end.
- Everything runs on Sonnet 5.5 medium, agents included. `/usage` and `/context` show what uses the limit.
- Turn off MCP servers you do not need with `/mcp`.

## What is loaded when
| Part | Loaded |
|---|---|
| `CLAUDE.md` | Always, so it is short |
| Rules with `paths:` | When Claude opens a matching file |
| `scope` and `token-saving` rules | Always |
| Skills and agents | One-line description until used |
| Master prompt | Only the section named in `.agents/project.md` |

## Hooks
| Hook | Effect |
|---|---|
| `protect-files` | Blocks secret files, secrets in `application-prod.yml`, and edits to applied Flyway migrations. Asks before settings and hooks |
| `block-dangerous-commands` | Blocks force push, Flyway clean, dropping the database or volumes, printing `.env` |
| `session-start-status` | Shows branches and the board status |

The guards catch mistakes. They are not a security boundary.
