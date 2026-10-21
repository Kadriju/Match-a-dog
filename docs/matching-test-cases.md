## Matching test cases

Values are from `docs/shared-values.md`. Profiles are reused where possible.

### Profiles used

**Adopter Mari**

| Field | Value |
|---|---|
| countries | Estonia |
| living_space / has_yard | house / true |
| activity_level | medium |
| time_alone | short |
| experience_level | some |
| children_at_home / other_pets | none / none |
| wants: size / energy / age | medium / medium / 2_5 |

**Dog Cookie**

| Field | Value |
|---|---|
| country / sex / size / age | Estonia / male / medium / 3 |
| adoption_status | available |
| energy_level / temperament | medium / friendly |
| time_alone (max) | medium |
| needs_experienced_owner / needs_yard | false / false |
| good_with_kids / cats / dogs | yes / yes / yes |

**Adopter Liis**

| Field | Value |
|---|---|
| countries | Estonia |
| living_space / has_yard | apartment / false |
| activity_level | low |
| time_alone | long |
| experience_level | first_dog |
| children_at_home / other_pets | young_children / cats |
| wants: size / energy / age | small / low / 6_plus |

**Dog Rocky**

| Field | Value |
|---|---|
| country / sex / size / age | Estonia / male / large / 2 |
| adoption_status | available |
| energy_level / temperament | high / protective |
| time_alone (max) | short |
| needs_experienced_owner / needs_yard | true / true |
| good_with_kids / cats / dogs | no / no / no |

**Adopter Taaniel**

| Field | Value |
|---|---|
| countries | Estonia |
| living_space / has_yard | house / true |
| activity_level | high |
| time_alone | short |
| experience_level | experienced |
| children_at_home / other_pets | none / none |
| wants: size / energy / age | large / high / 2_5 |

**Dog Bruno**

| Field | Value |
|---|---|
| country / sex / size / age | Estonia / male / large / 4 |
| adoption_status | available |
| energy_level / temperament | high / independent |
| time_alone (max) | medium |
| needs_experienced_owner / needs_yard | true / true |
| good_with_kids / cats / dogs | yes / yes / yes |

### Case 1: obviously good pair
- **Profiles:** Mari and Cookie.
- **Expected:** Cookie is recommended to Mari. Every preference matches, nothing conflicts, and the score is clearly above the threshold. Mari also fits Cookie's ideal home (no yard or experienced owner needed).

### Case 2: obviously poor pair
- **Profiles:** Liis and Rocky. Both are in Estonia, so the country filter does not reject him.
- **Expected:** Rocky is NOT recommended to Liis. Several rules reject him: size, energy, age, yard, experience, kids, cats and time alone. The result does not depend on one exact weight.

### Case 3: dog outside the adopter's countries
- **Profiles:** Mari (countries: Estonia) and Cookie, but Cookie's country is Latvia. Nothing else changes, so he would otherwise be a perfect match.
- **Expected:** Cookie is NOT recommended, however good the rest of the match is.
- **Follow-up:** add Latvia to Mari's countries, and Cookie IS now recommended. This shows the country was the only thing that changed the result.

### Case 4: dismissed dog
- **Profiles:** Taaniel and Bruno. Before any dismissal, Bruno is recommended to Taaniel (a strong match).
- **Action:** Taaniel dismisses Bruno.
- **Expected:** Bruno is NOT recommended to Taaniel, and stays out even after Taaniel edits his profile.

### Case 5: more than 10 good matches
- **Adopter:** Mari. **Dogs:** 12, all in Estonia, available, and like Cookie (sex alternates between male and female, medium, ages spread between 2 and 5, energy medium, friendly, time_alone medium, needs_experienced_owner false, needs_yard false, good_with_kids / cats / dogs yes).

| Dogs | Fields that are `unknown` |
|---|---|
| D1-D10 | none |
| D11-D12 | time_alone |

- **Expected:** exactly 10 ids are returned, not 12. These are D1-D10. D11 and D12 are left out, because they score lower (one unknown value) and the cap cuts the list at 10 (from the assignment: The user can get a maximum of 10 recommendations at a time). The order of D1-D10 is not tested. The response contains only ids.
- **What this shows:** the list is capped at 10, and dogs with unknown values rank below equally good dogs with known values.

### Case 6: adopted dog
- **Profiles:** Mari and Luna. Luna is the same as Cookie, except adoption_status is `adopted`.
- **Expected:** Luna is NOT recommended to Mari, although everything else is a perfect match. Adopted dogs are never recommended.