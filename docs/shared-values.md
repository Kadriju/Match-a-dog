# Shared values

Our agreed values for this project. Each list exists once in the backend (a Java enum) and once in the frontend (a TypeScript type). The JSON values are the lowercase strings below.

Part A is copied from the dog adoption platform's `backend/API_CONTRACT.md`, so the same values work there later. Part B is our own, for the matching fields the platform doesn't have yet.

**Status: proposal — agree at the kickoff before B writes the tables.**

## Part A: copied from the platform

| Field | Values | Notes |
| --- | --- | --- |
| `sex` | `male`, `female` | The platform also accepts `all`, but only as a search filter, never as a stored value |
| `size` | `small`, `medium`, `large` | The platform has no extra-large size |
| `adoption_status` | `available`, `pending`, `adopted` | Adopted dogs are never recommended |
| `country` | English country name, capitalised, e.g. `Estonia` | Same as the platform's `shelter.country`. Used for the user's country and for the adoption area. The list is below |

### Countries

The platform stores the country as its English name (`Estonia`). We use the same names, from this fixed list of the 27 European Union member states:

Austria, Belgium, Bulgaria, Croatia, Cyprus, Czechia, Denmark, Estonia, Finland, France, Germany, Greece, Hungary, Ireland, Italy, Latvia, Lithuania, Luxembourg, Malta, Netherlands, Poland, Portugal, Romania, Slovakia, Slovenia, Spain, Sweden

### Age

The platform stores age as whole **years** and proposes the search groups 0–1, 2–5 and 6+ years. We store age in **months** (`age_months`), so young puppies can be told apart, and use the same groups:

| Group value | Platform label | Age in months |
| --- | --- | --- |
| `0_1` | 0–1 years | 0–23 |
| `2_5` | 2–5 years | 24–71 |
| `6_plus` | 6+ years | 72 and over |

When moving to the platform later: years = months ÷ 12, rounded down.

## Part B: our own matching values

Dog fields also accept `unknown`. An unknown value never rules a dog out, but earns fewer points.

| Field | Used by | Values |
| --- | --- | --- |
| `role` | user | `adopter`, `dog` |
| `energy_level` | dog | `low`, `medium`, `high`, `unknown` |
| `activity_level` | adopter | `low`, `medium`, `high` |
| `living_space` | adopter | `apartment`, `house` |
| `has_yard` | adopter | `true`, `false` |
| `time_alone` | adopter (hours away per day) / dog (max hours alone) | `short` (under 4 h), `medium` (4–6 h), `long` (over 6 h), `unknown` (dog only) |
| `experience_level` | adopter | `first_dog`, `some`, `experienced` |
| `needs_experienced_owner` | dog ideal home | `true`, `false`, `unknown` |
| `needs_yard` | dog ideal home | `true`, `false`, `unknown` |
| `children_at_home` | adopter | `none`, `older_only`, `young_children` |
| `good_with_kids` | dog | `yes`, `no`, `unknown` |
| `good_with_cats` | dog | `yes`, `no`, `unknown` |
| `good_with_dogs` | dog | `yes`, `no`, `unknown` |
| `other_pets` | adopter | `none`, `cats`, `dogs`, `cats_and_dogs` |
| `temperament` | dog | `calm`, `friendly`, `shy`, `independent`, `protective`, `unknown` |
| `connection_status` | connection | `pending`, `accepted` |

In the adopter's preferences, wanted size and energy level use the same values as the dog's fields, and wanted age uses the age group values (`0_1`, `2_5`, `6_plus`). An adopter can pick more than one of each.