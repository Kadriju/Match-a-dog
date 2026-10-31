# API

Endpoints and their JSON are agreed here **before** building, so the frontend can work against sample data while the backend is built. Update this file whenever an endpoint changes.

## General rules

From the brief and the Project Plan:

- RESTful and generic. No endpoint returns authentication data (password hash, token, other users' email).
- Every user response includes the `id`.
- `/users/...` returns **404** when the id doesn't exist **or** the caller isn't allowed to see it. The full visibility rule comes in week 3. Until then any existing user can be read, and only an unknown id returns 404.
- The logged-in user is identified by the JWT in an httpOnly cookie.

Our conventions:

- **JSON field names** are camelCase. **Values** are exactly the strings in `docs/shared-values.md` (`adopter`, `2_5`, `6_plus`, `unknown`). Countries are capitalised English names (`Estonia`).
- **Cookies:** the frontend sends every request with `credentials: "include"`. The backend allows CORS for `http://localhost:3000` with credentials. The frontend never reads the cookie.
- **Not filled in yet:** a field the user hasn't saved is `null`, and a list is `[]`.
- **Errors** always look like this. `fieldErrors` is `{}` when no single field is to blame:

```json
{ "status": 409, "message": "Email already in use", "fieldErrors": { "email": "Email already in use" } }
```

- **Status codes:** 200 OK, 201 created, 204 no content, 400 validation, 401 not logged in or wrong login, 404 unknown or hidden user, 409 email already in use.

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
| GET | `/recommendations` | max 10 ids, best first | week 2 | agreed |
| POST | `/dismissals` | nothing (the user is hidden from recommendations) | week 2 | agreed |
| GET | `/connections` | ids of connected users | week 3 | planned |

Picture upload, connection requests, chat history and the chat list are added here as they are agreed.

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