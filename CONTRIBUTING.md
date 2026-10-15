# Contributing to Match-Me

How we work together. The full plans are in the **Project Plan** (what we build) and the **Team Work Plan** (who does what and when).

**PR = pull request:** a request in Gitea to add your branch's changes to `main`. A teammate reviews it before it's merged.

## Git workflow

Every change goes through a branch and a PR, so `main` always works.

### Starting a new issue

1. Move your issue to **In progress** on the board.
2. Update your local `main`:

```bash
   git checkout main
   git pull origin main
```

3. Create a branch named after the issue: `git checkout -b feature/12-login`.

### Every time BEFORE you write new code

Do this at the start of every work session, even if you worked on the branch yesterday:

```bash
git checkout main
git pull origin main
git checkout feature/12-login
git merge main
```

Fix any conflicts, then start coding.

### While coding

4. Commit small steps with clear messages: `git add .`, then `git commit -m "Add login form"`.
5. Push the branch: `git push -u origin feature/12-login` (after the first time, `git push` is enough).

### Before opening a PR

6. Do the **exact same update again** (`checkout main` → `pull origin main` → `checkout` your branch → `merge main`), fix conflicts if needed, and run the checks in **Before you open a PR** below. Push again.
7. Open a PR in Gitea, fill in the template, link the issue (`Closes #12`) and move the card to **In review**.
8. A teammate reviews. Fix what they ask for by pushing more commits to the same branch.
9. After approval, the reviewer merges and deletes the branch. The card moves to **Done**.

## Rules

- Never commit directly to `main`; it's protected.
- One issue per branch, one feature per PR. Small PRs get reviewed faster.
- Review teammates' PRs within one day. Anyone can review, not only the lead.
- Never commit `.env`, passwords or the JWT secret. If it happens, tell the lead right away: the secret must be changed, not just deleted.
- **Merge conflict?** Don't guess. Post in Discord and fix it together.
- Branch names: `feature/...` for new features, `fix/...` for bug fixes, `docs/...` for documentation.

## Database conventions

All tables live in our own `matching` PostgreSQL schema, created in `backend/src/main/resources/schema.sql`. Hibernate only validates; it never creates tables.

- Names in lowercase `snake_case`; table names singular (`app_user`, `chat_message`).
- Primary key `id`; foreign keys named after the table they point to, ending in `_id` (`app_user_id`).
- Audit fields on every table: `date_created`, `date_updated` (`timestamp with time zone`).
- Constraint and index prefixes: `pk_` primary key, `fk_` foreign key, `idx_` index, `uq_` unique, `ck_` check.
- `schema.sql` runs on every start, so every statement must be safe to repeat (`CREATE TABLE IF NOT EXISTS`).

## Shared values

Value lists (dog size, sex, countries, energy level and so on) are agreed in `docs/shared-values.md`.

- Each list exists once in the backend (a Java enum) and once in the frontend (a TypeScript type in `frontend/src/types/`).
- Never write a value like `"medium"` directly in a page, query or test.

## Parts copied from the platform (don't change without asking the lead)

These come from the dog adoption platform, so Match-Me looks similar and can be connected to it later.

**Shared values, Part A: persons B and C** (`docs/shared-values.md`)

- `sex`: `male`, `female`
- `size`: `small`, `medium`, `large` (no `xlarge`)
- `adoption_status`: `available`, `pending`, `adopted`
- `country`: English names, e.g. `Estonia` (EU countries only)
- Write them exactly like this: lowercase, same spelling. Don't add or rename values; ask the lead first.
- **B:** these become the Java enums.
- **C:** these become the TypeScript types in `frontend/src/types/`.
- Both must match the file exactly.

**Age: persons B and C**

- Stored as whole years in `age`, the same as the platform. 
- Age groups for preferences: 0–1, 2–5 and 6+ years, worked out from `age`, never stored.
- **B:** store and compare age in whole years.
- **C:** show `0` as "under 1 year"; show the age groups in the preference form.

**Theme: person C ** (`frontend/src/app/globals.css`, `frontend/src/app/layout.tsx`)

- The colours are the platform's palette. Don't change the hex values.
- Use colour names in components (`bg-primary`, `text-foreground`, `bg-card`, `bg-deep-green`), never hex codes like `bg-[#3b6f58]`.
- Fonts: Poppins (main text) and Kalam (accents, `font-kalam`). Don't add other fonts.
- Never run `npx shadcn init` again: it overwrites the theme and brings back the Geist font.
- `npx shadcn add ...` is fine, but answer **no** if it asks to overwrite `globals.css` or an existing file.

**Database: person B** (`backend/src/main/resources/schema.sql`)

- The naming rules in **Database conventions** above are the platform's. Keep them exactly.
- All tables go in our own `matching` schema, never in `public`, so they don't clash with the platform's tables.
- Keep the nullable `platform_dog_id` column in `dog_profile`, even though nothing uses it yet. It links a dog to the real platform later.

**Framework: person C**

- Next.js needs to stay on version 16, the same as the platform. Don't upgrade or downgrade it.

**Not copied: the endpoints**

- We share values with the platform, never its API. Our endpoints follow the school brief (`/users/{id}`, `/me`, `/recommendations`…), not the platform's.


## Code rules

- The matching engine is plain Java: no Spring annotations, no JPA, no database calls inside.
- School-only rules (hidden profiles, max 10 recommendations, dogs as accounts, 404 when not allowed) stay in one clearly named place.
- All frontend calls to the backend go through `frontend/src/lib/api.ts`. Never hard-code the backend URL.
- Endpoints and their JSON are agreed in `docs/api.md` before building. Update it when an endpoint changes.

## Before you open a PR

Run these and fix any errors first:

- Frontend (from `frontend/`): `npm run lint` and `npm run build`
- Backend (from `backend/`): `.\mvnw.cmd test` (Mac/Linux: `./mvnw test`)
- Start the app and click through what you changed.

## Definition of done

- Merged into `main` through an approved PR.
- Works in the browser, not just in Postman or in theory.
- Lint, build and tests pass.
- Backend endpoints tested in Postman and described in `docs/api.md`.
- The matching engine has passing unit tests for every rule it adds.
- Follows the design rules in the Project Plan.
- README updated if setup or usage changed.
- Issue closed and card in **Done**.