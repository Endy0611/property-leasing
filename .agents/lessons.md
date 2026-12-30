# Lessons

One line each: `- <trap> -> <what to do>`. Keep it under 40 lines. Merge or delete old ones.

- Spring Boot with a plain `ddl-auto=update` hides schema mistakes -> `dev` and `prod` both use Flyway, and `ddl-auto` is `validate`
- A date-overlap check done only in Java can be raced by two requests -> back it with the PostgreSQL exclusion constraint on active leases
