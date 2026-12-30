---
name: frontend-screen
description: Use when building or changing a screen, form or admin page in property-leasing-web. Gives the build order, required states and the page, components, action, service flow.
---

# Frontend screen

## 1. Look first
Open the closest existing resource folder under `app/(dashboard)/`, `components/features/`, `action/` and `service/`. Copy it.

## 2. Build order
1. `types/<resource>.ts` from the API DTOs.
2. `service/<resource>.ts`: raw fetches through the shared client.
3. `action/<resource>.ts`: `"use server"`, zod validation, call service, revalidate, return field errors.
4. `components/features/<resource>/`: table, form, filters. Client components only where needed.
5. `app/(dashboard)/<resource>/page.tsx` with `<Suspense>` and a skeleton, plus `loading.tsx` and `error.tsx`; `[id]/page.tsx` for detail and edit.
6. Sidebar entry behind `PermissionGate`.

## 3. States on every screen
Loading, empty, error, no-permission, submitting, field errors from the API, delete confirmation (and the 409 "still in use" message).

## 4. Finish
Lint, type-check, build. Open the screen at phone and desktop width if a browser is available, otherwise report `PARTIAL: not looked at`.
