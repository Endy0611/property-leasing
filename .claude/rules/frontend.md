---
paths:
  - "**/property-leasing-web/**/*.ts"
  - "**/property-leasing-web/**/*.tsx"
---

# Frontend

- Folders as in master prompt section 6. Flow is `page → components → action → service → API`. Never skip a step. A component does not import from `service/`. A page does not call `fetch`.
- Pages are server components. Wrap slow parts in `<Suspense>`. Each route has `loading.tsx` and `error.tsx`.
- `action/` is `"use server"`: validate with zod, call `service/`, set or clear the auth cookie, `revalidatePath`, return field errors.
- `service/` holds raw fetches through one shared client that adds the token and parses the error body.
- `types/` mirrors the backend DTOs. If a shape is unclear, read the Swagger JSON, do not guess.
- Zustand only for auth state and UI state. Server data is not copied into the store.
- No secrets in `NEXT_PUBLIC_` variables. No money arithmetic: show API values.
- Every screen: loading, empty, error, no-permission. A button says what happens ("Terminate lease").
- Use existing components first. Add a shared component only when a second screen needs it. See skill `frontend-screen`.
