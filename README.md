# Match-Me Web

A dog adoption matching app that connects people who want to adopt a dog with dogs that need a home. Adopters describe their home and lifestyle and what kind of dog they are looking for. Each dog has its own account, managed by whoever cares for it: a shelter, a rescue organization, a foster home or the owner. The dog's profile describes the dog's personality, needs and its ideal home.

The app recommends matches that work for both sides: adopters see dogs, and dogs see adopters. Either side can send a connection request. Once connected, the adopter chats in real time with the person who manages the dog's account.

Built as the //Kood match-me project by a team of three.

## Project overview

Match-Me recommends dogs to people who want to adopt, and people to dogs that need a home.

**Two roles.** When registering, a user chooses one of two roles:

- **Adopter** ("I'm adopting"): describes their home and lifestyle (living space, yard, activity level, time the dog is alone, children, other pets, experience) and what kind of dog they want (size, energy level, age group and whether the dog must be good with cats or kids), plus the countries they can adopt from.
- **Dog** ("I'm listing a dog"): one account per dog. Describes the dog (size, age, sex, breed, energy level, temperament, good with kids, cats and dogs) and its ideal home (yard, experienced owner, how long it can be alone, small children, only pet).

Matches are always between an adopter and a dog. Two adopters, or two dogs, are never recommended to each other.

**How matching works, in short.** Deal-breakers rule a dog out first (for example a dog that needs a yard and an adopter without one). The rest get a score from 0 to 100 that works in both directions: does the dog fit what the adopter asked for, and does the adopter fit the dog's ideal home? Matches below 60 are never shown, and the best 10 are shown first. The full rules are in [How matching works](#how-matching-works).

**What users can do.** Complete their profile, get up to 10 recommendations, dismiss them or send a connection request, accept or reject requests, chat in real time with their connections, and disconnect.

## Tech stack

| Part | Technology | Version |
| --- | --- | --- |
| Backend | Java + Spring Boot | Java 21, Spring Boot 4.1.1 |
| Frontend | Next.js + TypeScript + Tailwind CSS + shadcn/ui | Node 24 LTS, Next.js 16.4.5, Tailwind v4, TypeScript strict |
| Database | PostgreSQL (with PostGIS) in Docker | PostgreSQL 17, PostGIS 3.5 |

## Setup and installation

You need: Git, Java 21, Node.js 24 LTS and Docker Desktop.

1. Clone the repo and go into the folder.

```bash
   git clone https://gitea.kood.tech/kadrijuhkam/web.git
   cd web
```

2. Copy `.env.example` to `.env` in the repo root and change the values:

```bash
   cp .env.example .env                  # Windows: Copy-Item .env.example .env
```

3. Copy `frontend/.env.local.example` to `frontend/.env.local`:

```bash
   cp frontend/.env.local.example frontend/.env.local   # Windows: Copy-Item frontend\.env.local.example frontend\.env.local
```

4. Make sure Docker Desktop is running, then start the database (from the repo root):

```bash
   docker compose up -d
   docker compose ps
```

   Wait until the database shows `healthy`. It runs on port **5433** (not the default 5432), so it doesn't clash with a local PostgreSQL. On Apple Silicon Macs (M1 and newer), the database runs in emulation, so the first start may take a bit longer.

5. Start the backend in a new terminal:

```bash
   cd backend
   ./mvnw spring-boot:run        # Windows: .\mvnw.cmd spring-boot:run
```

   The backend runs on http://localhost:8080. On first start it creates the `matching` schema and tables.

6. Start the frontend in another terminal:

```bash
   cd frontend
   npm install
   npm run dev
```

   The frontend runs on http://localhost:3000.

   `npm run dev` reloads on every change, but every page is slower the first time it opens. To run the app at normal speed (for example for the review), use `npm run build` and then `npm run start` instead of `npm run dev`.

Stop the database with `docker compose down` (your data is kept).

### Reset and test data

The test data is loaded and removed with two separate commands. Normal start-up never seeds or drops anything. Make sure Docker is running (`docker compose up -d`) and the backend is stopped, then run from the `backend` folder (on Mac/Linux use `./mvnw` instead of `.\mvnw.cmd`):

```
# 1. Load 100 adopters and 100 dogs (refused with a clear message if they are already loaded)
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--seed=100"

# 2. Remove the test data (only the fictitious users, never real accounts)
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--drop"

# Start again from fresh test data: both in one go
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--drop --seed=100"
```

The commands start the backend after they are done, so stop it with `Ctrl+C` when you only wanted to load or remove data.

**Logging in as a test user.** The e-mails are `adopter1@seed.example` to `adopter100@seed.example` and `dog1@seed.example` to `dog100@seed.example`. All of them have the same password: `Password123!`.

**What the test data looks like.** Every user has a complete profile, so everyone gets recommendations. The data is varied on purpose: users from several countries, good and poor pairs, some dogs that are `adopted` or `pending` (adopted dogs are never recommended), some `unknown` values and different household situations. For example, `adopter1@seed.example` has young children, a cat and a dog, and wants a medium dog, so they get only a few recommendations, while `adopter2@seed.example` gets the full 10.

To start from an empty system, run only the drop command. To reset the whole database, use `docker compose down -v` and `docker compose up -d` (this removes real accounts too).

## Usage guide

The flow is the same for both roles; only the profile questions differ. To try both sides at once, use a normal browser window for one user and a private window for the other.

1. **Register.** Click **Register**, enter a name, e-mail and password, and choose "I'm adopting" or "I'm listing a dog". You are logged in straight away.
2. **Complete your profile.** Open **My profile** and fill in everything: about me, country and city, a profile picture (optional; JPEG, PNG or WebP up to 5 MB), and the matching questions. Adopters also choose what dog they want and at least one adoption country (their own country is selected already). Until the profile is complete, the recommendations page asks you to finish it. You can change everything later on the same page, including changing or removing the picture.
3. **Recommendations.** Open **Recommendations** to see up to 10 matches, best first. When nobody matches (for example when you are the only user), the page says so instead of showing an error. Each card shows the main facts. **View profile** opens the full profile, **Dismiss** hides the match for good, and **Connect** sends a connection request.
4. **Accept or reject.** The other user sees the request under **Connections → Requests** and can **Accept** or **Reject** it. After accepting, both users are connected.
5. **Chat.** Only connected users can chat, and both see the same history. Open a chat with **Open chat** on the Connections page or on the connected user's profile. **Chats** lists all conversations, most recently active first. Messages arrive in real time, show the date and time, and an unread dot appears in the header and the chat list when a new message arrives. Older messages load page by page. While the other user types, the chat shows "Name is typing…". The chat, the chat list and the user's profile also show whether the other user is online.
6. **Disconnect.** On the Connections page, click **Disconnect** and confirm. The two users can no longer see each other's profiles or chat, and they are not recommended to each other again.
7. **Log out** with **Log out** in the header.

**Location.** Adopters choose the countries they can adopt from, and only dogs in those countries are recommended. This is how we define "a match that is not impractically far away": a dog is close enough when it is in a country the adopter said they would adopt from. Two users in different countries are therefore not matched until the adopter adds the dog's country.

**Who can see a profile.** A profile is visible only when it is in your current recommendations, when there is a pending connection request between you (in either direction), or when you are connected. Any other profile answers "not found", the same as a user that does not exist. A user's e-mail is shown only to themselves.

## API

The backend is a REST API on http://localhost:8080. Every endpoint is described in [`docs/api.md`](docs/api.md); these are the ones the review checks:

| Endpoint | Returns |
| --- | --- |
| `GET /users/{id}` | id, name and profile picture link |
| `GET /users/{id}/profile` | id + "about me" information |
| `GET /users/{id}/bio` | id + the biographical data used for matching |
| `GET /users/{id}/online` | `{ id, online }`: whether the user is online right now |
| `GET /me`, `/me/profile`, `/me/bio` | the same for the logged-in user (`/me` also has the user's own e-mail, role and whether the profile is complete) |
| `GET /recommendations` | at most 10 ids, best first, nothing else |
| `GET /connections` | ids of connected users, nothing else |
| `GET /chats/{userId}/messages` | one page of chat history (paginated with `before` and `size`) |

- Every user response includes the `id`.
- `/users/{id}` endpoints answer **404** both when the user does not exist and when you are not allowed to see them, so nobody can tell the two apart.
- Every endpoint except register, login and logout needs a logged-in user (401 otherwise).
- Real-time messages, unread changes, typing events and online status changes are pushed over a STOMP WebSocket (`ws://localhost:8080/ws`), so the frontend never polls. The only thing the browser sends over the WebSocket is the typing event, and the server passes it on only between connected users. Online status changes only go to users with a connection or request with that user.

## How matching works

Matching has three steps: hard filters remove impossible matches, a weighted two-way score ranks the rest, and matches below a minimum score are dropped. At most 10 ids are returned, best first. The engine is plain Java in `com.matchme.matching` (no Spring, no database) and works in both directions: an adopter gets dogs, a dog gets adopters.

### 1. Hard filters (deal-breakers)

A dog is never recommended, however well it scores, if:

- the dog is outside the adopter's adoption countries
- the dog is `adopted`
- either profile is incomplete
- the dog needs a yard and the adopter has none
- the dog needs no small children and the adopter has young children
- the dog must be the only pet and the adopter has other pets
- the dog needs an experienced owner and this is the adopter's first dog
- the adopter is away "long" and the dog can only be alone "short" (two steps apart on alone-time)
- the adopter's activity is "low" and the dog's energy is "high" (two steps apart)
- the adopter's activity is "high" and the dog's energy is "low", unless the adopter ticked "low" in the wanted energy levels (some active adopters choose a calm dog on purpose, so a match they asked for is never blocked)

Dismissed users, existing connections and pending requests are also left out. The database knows these, so the engine receives them as a list of ids to exclude.

An `unknown` value never triggers a filter: it never rules a dog out.

### 2. Two-way score (0 to 100)

The final score is the average of two scores, so a good match has to work for both sides.

**Adopter → dog: does the dog fit what the adopter asked for?**

| Part | Weight |
| --- | --- |
| Energy level wanted | 3 |
| Size wanted | 2 |
| Age group wanted | 2 |
| Must be good with cats (only if the adopter ticked it) | 1 |
| Must be good with kids (only if the adopter ticked it) | 1 |

**Dog → adopter: does the adopter fit the dog's ideal home?**

| Part | Weight | How it is scored |
| --- | --- | --- |
| Activity level vs. dog's energy | 3 | same level 1, one step apart 0.5, two steps 0 |
| Alone-time | 3 | adopter away no longer than the dog can cope with 1, one step more 0.3, two steps 0 |
| Experience | 3 | matters only if the dog needs an experienced owner: experienced 1, some 0.6, first dog 0 |
| Household (children, cats, dogs at home) | 2 | average of how good the dog is with what is at home; nothing at home is 1 |

**Why these weights.** What decides whether an adoption works (energy vs. activity, alone-time, experience) weighs 3. Size and age weigh 2. Nice-to-haves weigh 1.

**Why alone-time is one-directional.** An adopter who is home more than the dog needs is no problem. An adopter who is away longer than the dog can cope with is, so that is punished harder (0.3) than an energy mismatch (0.5).

**Unknown values.** An `unknown` dog field earns half the points of that part. It is never ruled out and never gets full marks.

**Breed and sex are not scored.** The Project Plan calls them nice-to-haves, but adopters cannot choose a preferred breed or sex in their profile yet, so there is nothing to compare them with.

**Temperament is not scored.** It is shown on the card and the profile so the adopter can decide, but adopters cannot choose a wanted temperament in their profile, so there is nothing to compare it with. The parts of temperament that decide whether an adoption works are covered by their own fields: energy level, and whether the dog is good with kids, cats and dogs.

**Living space is not scored.** An apartment alone does not rule a dog out. What matters is whether the dog needs a yard, and that is a hard filter (a dog that needs a yard is never recommended to an adopter without one). Size and energy are scored separately. The "about me" texts are free text and are not used for matching either.

### 3. Threshold: 60

Matches below 60 are never returned. The idea: a dog may have one weak spot, but not several. Examples from the weights above:

| Pair | Score | Result |
| --- | --- | --- |
| Mari and Cookie (everything matches) | 100 | recommended |
| Same, but the dog is not the wanted size | 88.9 | recommended |
| Same, but the dog's energy is one step off | 76.5 | recommended |
| Same, but a dog with an unknown alone-time | 93.2 | recommended, ranked below Cookie |
| Energy, size and age all differ from what the adopter wants | 54.3 | not recommended |
| Liis and Rocky (poor pair) | 11.1 | not recommended (and stopped by the hard filters) |

The weights and the threshold are our own choice, not from the assignment. They are constants at the top of `MatchScorer`, so they are easy to change and the unit tests show the effect.

### Tests

The tests need the database to be running (`docker compose up -d`), because `BackendApplicationTests` starts the whole app. All tests:

```
cd backend
.\mvnw.cmd test
```

Only the matching tests (no database needed):

```
.\mvnw.cmd test -Dtest="Match*Test,HardFiltersTest"
```

### How to test matching

The tests cover every case in `docs/matching-test-cases.md` and every rule the engine has. A good pair to try by hand in an empty system is Mari and Cookie, a poor one is Liis and Rocky (the four profiles are described in `docs/matching-test-cases.md`).

**Good pair: adopter Mari and dog Cookie.** Both in Estonia.

- Mari: house with a yard, medium activity, alone short (under 4 hours), some experience, no children, no other pets; wants a medium dog, medium energy, 2–5 years.
- Cookie: medium male, 3 years, available, medium energy, friendly, can be alone medium, needs no yard or experienced owner, good with kids, cats and dogs.
- **Expected:** Cookie is recommended to Mari, and Mari to Cookie.

**Poor pair: adopter Liis and dog Rocky.** Both in Estonia, so the country does not decide it.

- Liis: apartment without a yard, low activity, alone long (over 6 hours), first dog, young children, cats; wants a small dog, low energy, 6+ years.
- Rocky: large male, 2 years, available, high energy, protective, can be alone short, needs a yard and an experienced owner, not good with kids, cats or dogs.
- **Expected:** Rocky is not recommended to Liis, and Liis is not recommended to Rocky. Several rules reject him at once, so the result does not depend on one exact weight.

To see the location rule, change Cookie's country to Latvia: Mari no longer gets him, although everything else matches.

## Notes

- Dog profiles are visible only when recommended, requested or connected, because the assignment requires it.
- Each dog is its own account in this version; on a real adoption platform, dogs would be listings owned by shelters.
- Passwords are stored as BCrypt hashes. The login token is a JWT in an HTTP-only cookie, so the frontend never reads it. No API response contains a password hash, a token or another user's e-mail.
- The full API is described in `docs/api.md`, and the allowed values (sizes, age groups, countries and so on) in `docs/shared-values.md`.

## Extra and bonus features

- **Typing indicator:**
  - While a user types, the other user sees "Name is typing…" in the chat, in real time. It disappears a few seconds after they stop typing, or as soon as the message arrives. The server passes typing events on only between connected users, and nothing is saved.
- **Online indicator:**
  - The profile page, the open chat and the chat list show "Online" or "Offline" for the other user, updated in real time. A user is online while at least one of their tabs is open. Only users with a connection or request get live updates, and the status endpoint follows the same visibility rule as the profiles (404 otherwise).
- **User experience:**  
  - Our own design with a consistent palette and fonts (Poppins and Kalam), 48 px touch-friendly buttons, and a friendly "Hi Name!" greeting in the header on every screen size.
  - An onboarding start page whose buttons open the register page with the right role already chosen; the form's wording follows the role ("Your name" or "Dog's name").
  - Designed loading placeholders, empty states and error messages; every empty state links onward (for example "See my recommendations").
  - The profile form highlights which required fields are still missing, pre-selects the adopter's own country, and shows confetti when the profile is completed for the first time.
  - Profiles show readable facts instead of raw codes, and a "Back" button returns to where you came from.
  - A "match made in heaven" message with an "Open chat" shortcut when a request is accepted, and a confirmation step before disconnecting.
  - Loading older messages does not make the chat jump.
- **Accessibility:** loading and error messages are announced to screen readers, every page has a main heading, the role choice and all forms work with the keyboard, and links and buttons have clear labels.
- **Recommendation algorithm:** on top of the required scoring and minimum score: deal-breaker filters, a score that has to work for both the adopter and the dog, fair handling of `unknown` values, and documented weights (see [How matching works](#how-matching-works)).
- **Security beyond the requirements:**
  - The JWT is kept in an HTTP-only cookie, so JavaScript on the page can never read it.
  - Uploaded pictures are checked by their first bytes, not by the file name or the type the browser sends, because those can be faked. Stored files get random names, and the server checks every path, so a crafted file name cannot reach other files.
  - Profile pictures follow the same visibility rule as profiles: only the owner and users who may see the owner get the picture (404 otherwise).
  - The WebSocket only accepts what the app uses: a browser may subscribe only to its own four queues and may send only typing events.
  - Next.js is updated to 16.4.5, which fixes the security vulnerabilities published in November 2026.
- **Automated tests:** 130 backend tests: every matching rule, the review rules (at most 10 ids, profile visibility), connections, chat history, unread counts, real-time delivery over the WebSocket, the typing event, online status, picture access, what a browser may do over the WebSocket, and a check that the fast recommendations give the same result as the slow way.
- **Fast with many users:** recommendations load all profiles in a few database queries instead of one query per user.
- **Safe test data tools:** seeding twice is refused with a clear message, and the drop command only removes the fictitious `@seed.example` users, never real accounts.
- **Documentation:** the full API in `docs/api.md`, the allowed values shared by the frontend and backend in `docs/shared-values.md`, and the matching test cases in `docs/matching-test-cases.md`.

## Troubleshooting

- **`docker compose up` says the name `matchme-db` is already in use:** another copy of the project is running its database. Run `docker compose down` in that copy's folder, then try again.
- **The backend cannot connect to the database:** check that Docker Desktop is running and `docker compose ps` shows `healthy`, and that `.env` is in the repo root (not in `backend`).
- **The frontend shows an old page or a strange build error after switching branches:** stop it, delete the `frontend/.next` folder (Windows: `Remove-Item -Recurse -Force .next` in the `frontend` folder), and start it again.
