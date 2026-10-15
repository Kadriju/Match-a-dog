# API

Endpoints and their JSON are agreed here **before** building, so the frontend can work against sample data while the backend is built. Update this file whenever an endpoint changes.

General rules (from the brief and the Project Plan):

- RESTful and generic; no endpoint returns authentication data (password hash, tokens, other users' email).
- Every user response includes the `id`.
- `/users/...` returns **404** when the id doesn't exist **or** the caller isn't allowed to see it.
- The logged-in user is identified by the JWT in an httpOnly cookie.

## Endpoints

| Method | Path | Returns | Status |
| --- | --- | --- | --- |
| GET | `/users/{id}` | id, name, profile picture link | planned |
| GET | `/users/{id}/profile` | id + "about me" information | planned |
| GET | `/users/{id}/bio` | id + biographical data used for matching | planned |
| GET | `/me`, `/me/profile`, `/me/bio` | the same for the logged-in user | planned |
| GET | `/recommendations` | max 10 ids, best first | planned |
| GET | `/connections` | ids of connected users | planned |

Register, login, logout, profile editing, connection requests, dismissals, chat history and the chat list are added here as they are agreed.

## Template for each endpoint

### `METHOD /path`

- **Who can call it:**
- **Request body:**

```json
{}
```

- **Response (200):**

```json
{}
```

- **Errors:**
