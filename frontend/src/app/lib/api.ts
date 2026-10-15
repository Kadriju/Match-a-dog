// All calls to the backend go through this file.
// The backend URL comes from NEXT_PUBLIC_API_URL in frontend/.env.local.

export const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";
