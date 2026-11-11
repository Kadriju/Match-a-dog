# Match-Me Web

A dog adoption matching app: adopters are matched with shelter dogs based on lifestyle and needs, can connect, and chat in real time. //Kood match-me project.

## Project overview

TODO: short description, the two roles (adopter and dog), and how matching works.

## Tech stack

| Part | Technology | Version |
| --- | --- | --- |
| Backend | Java + Spring Boot | Java 21, Spring Boot 4.1.1 |
| Frontend | Next.js + TypeScript + Tailwind CSS + shadcn/ui | Node 24 LTS, Next.js 16.4.1, Tailwind v4, TypeScript strict |
| Database | PostgreSQL (with PostGIS) in Docker | PostgreSQL 17, PostGIS 3.5 |

## Setup and installation

You need: Git, Java 21, Node.js 24 LTS and Docker Desktop.

1. Clone the repo and go into the folder.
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

TODO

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

## Notes

- Dog profiles are visible only when recommended, requested or connected, because the assignment requires it.
- Each dog is its own account in this version; on a real adoption platform, dogs would be listings owned by shelters.

## Extra and bonus features

TODO