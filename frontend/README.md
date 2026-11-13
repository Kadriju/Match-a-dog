# Match-Me frontend

The Next.js frontend of Match-Me Web. Setup, usage and everything else is in the [main README](../README.md).

Short version, from this folder (the backend and database must be running):

```bash
npm install
npm run build
npm run start      # normal speed, http://localhost:3000
```

Use `npm run dev` while developing (reloads on every change, slower page loads) and `npm run lint` to check the code.

- `src/app/`: the pages (one folder per route)
- `src/components/`: shared components, `src/components/ui/` for the shadcn/ui base components
- `src/lib/api.ts`: every call to the backend goes through this file
- `src/types/`: shared types and the allowed values from `docs/shared-values.md`
