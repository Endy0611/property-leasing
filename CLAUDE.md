# Property Leasing Management

Database System course, Project 07. A property leasing agency: properties, owners, tenants, agents, leases, rent payments, with login and role-based access control.

- `property-leasing-api/`: Java 25, Spring Boot, Gradle, PostgreSQL, Flyway, Spring Data JPA, Lombok, Swagger
- `property-leasing-web/`: Next.js App Router, TypeScript
- `docs/`: course deliverables (data dictionary, ER diagram, relational model, class diagram, test report)
- `.agents/board.md`: the cards of work, the only shared plan. `.agents/project.md`: commands, shared files, and which section of the master prompt covers what. `.agents/lessons.md`: known traps
- `.claude/templates/`: fill one in instead of inventing a format
- `PROPERTY_LEASING_MASTER_PROMPT.md`: the full spec, about 4,000 tokens. Do not read it whole. Find the section in `.agents/project.md` and read only that

When sources disagree: the owner's latest message, then `.claude/rules/business-invariants.md`, then code and applied migrations for what exists, then the master prompt for what we want.

Pick what fits: `/plan-feature` for a new feature, `/build` for approved cards, `/fix-bug` for something broken. Skills: `backend-endpoint`, `frontend-screen`, `database-migration`.

The two apps may be separate git repositories. Run git and build commands inside the app folder.

# Compact instructions

Keep: the card in progress, decisions, changed files, migration numbers, the last test result and open problems. Drop file contents and command output.
