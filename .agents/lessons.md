# Lessons

One line each: `- <trap> -> <what to do>`. Keep it under 40 lines. Merge or delete old ones.

- Spring Boot with a plain `ddl-auto=update` hides schema mistakes -> `dev` and `prod` both use Flyway, and `ddl-auto` is `validate`
- A date-overlap check done only in Java can be raced by two requests -> back it with the PostgreSQL exclusion constraint on active leases
- Tailwind 4 on Next 16 shows "Unknown at rule @theme" -> add `turbopack.rules['*.css'].loaders=['@tailwindcss/turbopack']` in next.config.ts
- Deleting a route leaves stale `.next/types` and typecheck fails -> `rm -rf .next` then rebuild
- Default ports 5432/8080/3000 are taken on this machine -> use Postgres 5433, API 8081, web 3001
- JDK 21 only is installed -> Java 25 comes from the Gradle toolchain (foojay), do not change `languageVersion`
- Docker Desktop may be stopped -> start it and wait for `docker info` before `docker compose up`
- mermaid-cli finds no Chrome -> point `executablePath` at Edge in the puppeteer config
- Git Bash rewrites arguments starting with `/` -> `export MSYS_NO_PATHCONV=1`; `/tmp` is not visible to Windows python, use the scratchpad
- Traycer browser `repl` can hang after navigation -> wrap in `Promise.race` with a timeout, verify via server logs or curl
- Docker Desktop lives at %LOCALAPPDATA%\Programs\DockerDesktop\Docker Desktop.exe (not Program Files) -> start it from there
- A null Long parameter in a JPQL `is null` test binds as bytea in PostgreSQL (500) -> pass 0 as 'no filter' (ids start at 1) or use a Specification
- Test field initializer like `private final String t = bearerFor("ADMIN")` runs before Spring injects beans (NPE) -> use a `@BeforeEach` that sets the token.
- Null `Long`/`Boolean` JPQL params bind as bytea on PostgreSQL -> use a sentinel (`0L`, or an int 0/1/2) in the query instead of `:p is null`.
- Git Bash turns a leading `/path` argument into `C:/Program Files/Git/path` -> `export MSYS_NO_PATHCONV=1` before passing URL paths to scripts.
- Docker Desktop is not started after a reboot (`docker` fails on the npipe) -> start it from `%LOCALAPPDATA%\Programs\DockerDesktop` and wait for `docker info`.
- `docker compose --profile full down` also removes the postgres container (volume stays) -> run `docker compose up -d postgres` again afterwards.
- Dashboard totals use the first 100 records of each list (API page cap) -> add a summary endpoint if the data grows past 100 rows.
