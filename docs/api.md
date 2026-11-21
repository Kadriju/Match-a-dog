# API

Endpoints and their JSON are agreed here **before** building, so the frontend can work against sample data while the backend is built. Update this file whenever an endpoint changes.

## General rules

From the brief and the Project Plan:

- RESTful and generic. No endpoint returns authentication data (password hash, token, other users' email).
- Every user response includes the `id`.
- `/users/...` returns **404** when the id doesn't exist **or** the caller isn't allowed to see it, so nobody can tell the two apart. A profile is visible only when it is the caller's own, when it is in the caller's `/recommendations`, or when there is a pending connection request (in either direction) or a connection between the two users.
- The logged-in user is identified by the JWT in an httpOnly cookie.

Our conventions:

- **JSON field names** are camelCase. **Values** are exactly the strings in `docs/shared-values.md` (`adopter`, `2_5`, `6_plus`, `unknown`). Countries are capitalised English names (`Estonia`).
- **Cookies:** the frontend sends every request with `credentials: "include"`. The backend allows CORS for `http://localhost:3000` with credentials. The frontend never reads the cookie.
- **Not filled in yet:** a field the user hasn't saved is `null`, and a list is `[]`.
- **Errors** always look like this. `fieldErrors` is `{}` when no single field is to blame:

```json
{ "status": 409, "message": "Email already in use", "fieldErrors": { "email": "Email already in use" } }
```

- **Status codes:** 200 OK, 201 created, 204 no content, 400 validation, 401 not logged in or wrong login, 404 unknown or hidden user, 409 already exists (email in use, connection request already sent), 413 file too large.

## Endpoints

| Method | Path | Returns | Issue | Status |
| --- | --- | --- | --- | --- |
| POST | `/auth/register` | `{ id }` | #2 | done |
| POST | `/auth/login` | nothing (sets the cookie) | #2 | done |
| POST | `/auth/logout` | nothing (clears the cookie) | #2 | done |
| GET, PUT | `/me` | the logged-in user | #3 | done |
| GET, PUT | `/me/profile` | "about me" data | #3 | done |
| GET, PUT | `/me/bio` | data used for matching | #3 | done |
| GET | `/users/{id}` | id, name, picture link | #3 | done |
| GET | `/users/{id}/profile` | id + "about me" data | #3 | done |
| GET | `/users/{id}/bio` | id + data used for matching | #3 | done |
| GET | `/users/{id}/online` | `{ id, online }`: whether the user is online right now | online indicator | done |
| GET | `/recommendations` | max 10 ids, best first | week 2 | done |
| POST | `/dismissals` | nothing (the user is hidden from recommendations) | week 2 | done |
| PUT | `/me/picture` | `{ pictureUrl }` | #21 | done |
| DELETE | `/me/picture` | nothing | #21 | done |
| GET | `/connections` | ids of connected users | week 3 | done |
| POST | `/connections/requests` | nothing (sends a request) | week 3 | done |
| GET | `/connections/requests` | ids of users who sent you a request | week 3 | done |
| POST | `/connections/requests/{userId}/accept` | nothing | week 3 | done |
| POST | `/connections/requests/{userId}/reject` | nothing | week 3 | done |
| DELETE | `/connections/{userId}` | nothing (disconnect) | week 3 | done |
| GET | `/chats` | chat list, most recently active first | week 3 | done |
| GET | `/chats/{userId}/messages` | one page of messages | week 3 | done |
| POST | `/chats/{userId}/messages` | the saved message | week 3 | done |
| POST | `/chats/{userId}/read` | nothing (marks the chat as read) | #55 | done |

Real-time delivery over the WebSocket is described under "WebSocket" below.

## Authentication (issue #2)

### `POST /auth/register`

- **Who can call it:** anyone
- **Request body:**

```json
{ "email": "mari@example.com", "password": "secret123", "name": "Mari", "role": "adopter" }
```

`role` is `adopter` or `dog`. The email must be valid and unique (compared in lowercase), the password at least 8 characters, the name 1 to 100 characters.

- **Response (201):**

```json
{ "id": 12 }
```

It does **not** log the user in. The frontend calls `/auth/login` right after.

- **Errors:** 400 validation (`fieldErrors`), 409 email already in use

### `POST /auth/login`

- **Who can call it:** anyone
- **Request body:**

```json
{ "email": "mari@example.com", "password": "secret123" }
```

- **Response (200):** no body. The JWT cookie is set.
- **Errors:** 401 wrong email or password (the same answer for both, so nobody can find out which emails exist)

### `POST /auth/logout`

- **Who can call it:** anyone
- **Response (204):** no body. The cookie is cleared. It also answers 204 when there was no cookie.

## Users (issue #3)

### `GET /users/{id}`

- **Who can call it:** a logged-in user
- **Response (200):**

```json
{ "id": 12, "name": "Mari", "pictureUrl": null }
```

- **Errors:** 401 not logged in, 404 unknown or hidden user

### `GET /me`

The same fields as `/users/{id}`, plus three fields only the owner sees.

- **Who can call it:** a logged-in user
- **Response (200):**

```json
{ "id": 12, "name": "Mari", "pictureUrl": null, "email": "mari@example.com", "role": "adopter", "profileComplete": false }
```

- **Errors:** 401 not logged in

### `PUT /me`

- **Who can call it:** a logged-in user
- **Request body:**

```json
{ "name": "Mari" }
```

- **Response (200):** the same as `GET /me`
- **Errors:** 400 validation (name 1 to 100 characters), 401 not logged in

### `GET /users/{id}/profile` and `GET /me/profile`

- **Response (200):**

```json
{ "id": 12, "role": "adopter", "aboutMe": "I love long walks.", "country": "Estonia", "city": "Tartu" }
```

For an adopter `country` is the user's own country, and for a dog it is where the dog is. `city` is optional.

- **Errors:** 401 not logged in, 404 unknown or hidden user

### `PUT /me/profile`

- **Who can call it:** a logged-in user
- **Request body:**

```json
{ "aboutMe": "I love long walks.", "country": "Estonia", "city": null }
```

`aboutMe` and `country` are required. `country` is one of the 27 values in `docs/shared-values.md`.

- **Response (200):** the same as `GET /me/profile`
- **Errors:** 400 validation (`fieldErrors`), 401 not logged in

Before the first save, `aboutMe`, `country` and `city` are `null`.

### `GET /users/{id}/bio` and `GET /me/bio`

The shape depends on the account's `role`.

**Adopter:**

```json
{
  "id": 12,
  "role": "adopter",
  "livingSpace": "house",
  "hasYard": true,
  "activityLevel": "medium",
  "timeAlone": "short",
  "childrenAtHome": "none",
  "otherPets": "none",
  "experienceLevel": "some",
  "preferences": {
    "wantedSizes": ["medium"],
    "wantedAgeGroups": ["2_5"],
    "wantedEnergyLevels": ["medium"],
    "wantedGoodWithCats": false,
    "wantedGoodWithKids": false
  },
  "adoptionCountries": ["Estonia"]
}
```

**Dog:**

```json
{
  "id": 40,
  "role": "dog",
  "size": "medium",
  "age": 3,
  "sex": "male",
  "breed": "Mixed",
  "energyLevel": "medium",
  "temperament": "friendly",
  "goodWithKids": "yes",
  "goodWithCats": "yes",
  "goodWithDogs": "yes",
  "adoptionStatus": "available",
  "idealHome": {
    "needsYard": "false",
    "needsExperiencedOwner": "false",
    "maxTimeAlone": "medium",
    "noSmallKids": "no",
    "onlyPet": "no"
  }
}
```

`age` is whole years (0 means under 1 year). Before the first save every field is `null` and every list is `[]`.

- **Errors:** 401 not logged in, 404 unknown or hidden user

### `PUT /me/bio`

- **Who can call it:** a logged-in user
- **Request body:** the same as the GET for the account's role, without `id` and `role`. Everything is required except where the allowed values include `unknown`.
- **Response (200):** the same as `GET /me/bio`
- **Errors:** 400 validation (`fieldErrors`). The wanted lists and `adoptionCountries` must not be empty, and values must be from `docs/shared-values.md`. 401 not logged in.

## Profile complete

`profileComplete` in `GET /me` is `true` when:

- **Adopter:** `aboutMe` and `country` are saved, all seven bio fields are filled in, the three wanted lists are not empty, and there is at least one adoption country.
- **Dog:** `aboutMe` and `country` are saved, all bio fields are filled in, and `idealHome` is filled in.

Recommendations (week 2) only work for complete profiles.

## Recommendations (week 2)

### `GET /recommendations`

- **Who can call it:** a logged-in user
- **Response (200):** 

```json
[40, 17, 23]
```

Up to 10 user ids, best match first. The ids are only account numbers, with no other data. An adopter gets dog ids and a dog gets adopter ids. The frontend reads each one with `GET /users/{id}` (name, picture) and `GET /users/{id}/bio` (the data on the card).

The list is `[]` when the caller's profile is not complete (see "Profile complete"), when nobody matches, or when everyone who matches was dismissed. The frontend tells these cases apart with `profileComplete` from `GET /me`. A dismissed user is never in the list again.

- **Errors:** 401 not logged in

### `POST /dismissals`

- **Who can call it:** a logged-in user
- **Request body:**

```json
{ "userId": 40 }
```

- **Response (204):** no body. Dismissing the same user twice also answers 204.
- **Errors:** 400 `userId` missing or the caller's own id, 401 not logged in, 404 unknown or hidden user

## Profile picture (issue #21)

### `PUT /me/picture`

Adds or changes the logged-in user's picture. A new picture replaces the old one.

- **Who can call it:** a logged-in user
- **Request:** `multipart/form-data` with one field named `file` (JPEG, PNG or WebP, up to 5 MB)
- **Response (200):**

```json
{ "pictureUrl": "/pictures/12-3f9a.jpg" }
```

- **Errors:** 400 no file, empty file or a type other than JPEG, PNG and WebP; 401 not logged in; 413 file larger than 5 MB

### `DELETE /me/picture`

- **Who can call it:** a logged-in user
- **Response (204):** no body. Also 204 when there was no picture. `pictureUrl` is `null` again, and the frontend shows the 👤 placeholder.
- **Errors:** 401 not logged in

### `GET {pictureUrl}`

`pictureUrl` (from `GET /users/{id}` and `GET /me`) is a path on the backend, so the frontend shows the picture at `API_URL + pictureUrl`. Reading a picture needs a logged-in user (401 otherwise).

A picture follows the same visibility rule as the profile of its owner: it is shown only to the owner and to users who may see the owner (recommended, pending request or connected). For anyone else, and for a file that does not exist, the answer is the same 404. After a disconnect, an old picture link stops working for the other user.

## Connections

Connections are always between an adopter and a dog. A request can only be sent to a user the caller is allowed to see (see the visibility rule in the Project Plan); otherwise the answer is 404, so nobody can tell "doesn't exist" from "not allowed".

### `GET /connections`

- **Who can call it:** a logged-in user
- **Response (200):** the ids of connected users, nothing else, most recently connected first.

```json
[12, 7]
```

- **Errors:** 401 not logged in

### `POST /connections/requests`

Sends a connection request. After that, neither user sees the other in `/recommendations` (pending requests are left out in both directions).

- **Who can call it:** a logged-in user
- **Request body:**

```json
{ "userId": 40 }
```

- **Response (204):** no body.
- **Errors:** 400 `userId` missing or the caller's own id; 401 not logged in; 404 unknown user or not visible to the caller; 409 a request already exists in either direction, or the users are already connected

### `GET /connections/requests`

Incoming requests that are waiting for the caller's answer.

- **Who can call it:** a logged-in user
- **Response (200):** the ids of the users who sent a request, newest first.

```json
[40, 23]
```

- **Errors:** 401 not logged in

### `POST /connections/requests/{userId}/accept`

`{userId}` is the user who sent the request. After accepting, both users are connected and can chat.

- **Who can call it:** the user who received the request
- **Response (204):** no body.
- **Errors:** 401 not logged in; 404 no pending request from this user

### `POST /connections/requests/{userId}/reject`

The request is deleted, and the two users are hidden from each other in `/recommendations` (dismissed in both directions). The rejected user can't see the caller again or send a new request.

- **Who can call it:** the user who received the request
- **Response (204):** no body.
- **Errors:** 401 not logged in; 404 no pending request from this user

### `DELETE /connections/{userId}`

Disconnects from a connected user. The connection is deleted for both users, and they are hidden from each other in `/recommendations` (dismissed in both directions). The chat history is kept but can no longer be opened.

- **Who can call it:** a logged-in user who is connected to `{userId}`
- **Response (204):** no body.
- **Errors:** 401 not logged in; 404 not connected to this user

## Chat

Only connected users can chat. Both users see the same history. Messages are sent with `POST /chats/{userId}/messages` and saved. The saved message is also pushed to the receiver in real time over the STOMP WebSocket (no polling), see "WebSocket" below.

### `GET /chats`

The chat list: one entry per connected user the caller has messages with, most recently active first.

- **Who can call it:** a logged-in user
- **Response (200):**

```json
[
  { "userId": 12, "lastMessage": "See you on Saturday!", "lastMessageAt": "2026-11-02T14:05:00Z", "unreadCount": 2 },
  { "userId": 7, "lastMessage": "Is she good with cats?", "lastMessageAt": "2026-11-01T09:30:00Z", "unreadCount": 0 }
]
```

`lastMessageAt` is in UTC (ISO 8601). `unreadCount` is the number of messages from that user the caller hasn't read yet. Name and picture come from `GET /users/{id}`.

- **Errors:** 401 not logged in

### `GET /chats/{userId}/messages`

One page of the history with `{userId}`. Paginated with `before` (a message id), so loading older messages never skips or repeats a message.

- **Who can call it:** a user connected to `{userId}`
- **Query parameters:**
  - `before` (optional): only messages older than this message id. Leave it out for the newest page.
  - `size` (optional): messages per page, default 20, max 50.
- **Response (200):** the page in time order (oldest first), and whether older messages exist.

```json
{
  "messages": [
    { "id": 101, "senderId": 7, "text": "Hi! Is Luna still available?", "sentAt": "2026-11-01T09:28:00Z" },
    { "id": 102, "senderId": 12, "text": "Yes, she is!", "sentAt": "2026-11-01T09:29:00Z" }
  ],
  "hasMore": true
}
```

To load older messages, call again with `before` = the id of the first message on the page.

- **Errors:** 400 invalid `before` or `size`; 401 not logged in; 404 unknown user or not connected

### `POST /chats/{userId}/messages`

- **Who can call it:** a user connected to `{userId}`
- **Request body:**

```json
{ "text": "Hi! Is Luna still available?" }
```

`text` is trimmed and must be 1–1000 characters.

- **Response (201):** the saved message, the same shape as in the history.

```json
{ "id": 103, "senderId": 7, "text": "Hi! Is Luna still available?", "sentAt": "2026-11-01T09:31:00Z" }
```

- **Errors:** 400 empty or too long `text`; 401 not logged in; 404 unknown user or not connected

### `POST /chats/{userId}/read`

Marks every message from `{userId}` to the caller as read. The frontend calls it when the chat is opened, and when a new message arrives in an open chat. If something was marked, the unread change (`unreadCount` 0) is pushed to the caller's `/user/queue/unread`, so the caller's other windows update too.

- **Who can call it:** a user connected to `{userId}`
- **Response (204):** no body. Also 204 when there was nothing to mark.
- **Errors:** 401 not logged in; 404 unknown user or not connected

## WebSocket

Real-time messages come over STOMP on a WebSocket. The browser connects once, and the server pushes new messages, unread changes, typing events and online status changes to the user, so the frontend never has to poll.

- **Connect to:** `ws://localhost:8080/ws` (use the same host as `API_URL`, with `ws://` or `wss://` instead of `http://` or `https://`).
- **Login:** the browser sends the same httpOnly JWT cookie as for the REST API, so the frontend sends no token. A connection without a valid cookie is refused.
- **Subscribe to:** `/user/queue/messages`, `/user/queue/unread`, `/user/queue/typing` and `/user/queue/online`. Every user has their own queues, and a user only receives what is meant for them.
- **Sending:** chat messages are not sent over the WebSocket. They are sent with `POST /chats/{userId}/messages`, and the saved message is then pushed to the receiver (see below). The sender gets the saved message in the response, not over the WebSocket. The only thing the browser sends over the WebSocket is the typing event (see below).
- **What is refused:** the server checks every message that comes in from a browser. A browser may subscribe only to the four queues above and may send only to `/app/typing`. Any other subscription, or sending straight into a queue (`/queue/...` or `/user/...`), is refused. A connection that is not logged in cannot do either.

### New message: `/user/queue/messages`

When a user sends a message, the receiver gets it here, in the same shape as the `POST /chats/{userId}/messages` response. `senderId` tells which chat it belongs to.

```json
{ "id": 103, "senderId": 7, "text": "Hi! Is Luna still available?", "sentAt": "2026-11-01T09:31:00Z" }
```

### Unread change: `/user/queue/unread`

When the number of unread messages from one user changes (a new message arrives, or the chat is read), the user gets this. `userId` is the user the messages come from, and `unreadCount` is the new number from that user.

```json
{ "userId": 7, "unreadCount": 3 }
```

The frontend can show the unread icon (any `unreadCount` above 0) and move the chat to the top of the list without a refresh. A user only receives what is meant for them.

### Typing: send to `/app/typing`, receive on `/user/queue/typing`

While a user types a message, the browser tells the other user. Nothing is saved in the database.

**Send** (browser to server, destination `/app/typing`): `userId` is the user the typing is meant for.

```json
{ "userId": 7 }
```

**Receive** (on `/user/queue/typing`): the other user gets this. `userId` is the user who is typing.

```json
{ "userId": 3 }
```

The server passes the event on only if the two users are connected. For anyone else, and for an unknown user, it does nothing and sends no error. The frontend sends the event at most once every 2 seconds while the user types, and shows "is typing" until no new event has arrived for a few seconds, or until the message arrives.

### Online status: `GET /users/{id}/online` and `/user/queue/online`

A user is online while at least one of their browser tabs has the WebSocket open. Nothing is saved in the database.

**`GET /users/{id}/online`** answers whether the user is online right now. Like the other `/users/{id}` endpoints, it answers 404 when the user does not exist or the caller may not see them.

```json
{ "id": 7, "online": true }
```

- **Errors:** 401 not logged in, 404 unknown or hidden user

**Receive** (on `/user/queue/online`): when a user comes online (first tab) or goes offline (last tab closed), everyone with a connection or a request with that user gets the same JSON. Others see the status when they open the profile.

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