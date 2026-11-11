// Turns a bio into lines of text for a profile page ("Breed: Labrador").
// Stored values become words with the label maps from values.ts.

import type { Bio } from "@/types/profile";
import {
  AGE_GROUP_LABELS,
  CHILDREN_AT_HOME_LABELS,
  EXPERIENCE_LABELS,
  OTHER_PETS_LABELS,
  TIME_ALONE_LABELS,
  COUNTRIES,
  TRUE_FALSE_UNKNOWN_LABELS,
  label,
} from "@/types/values";

export type Fact = { name: string; value: string };
export type FactGroup = { title: string; facts: Fact[] };

type Row = [string, string | null];

function text(value: string | null, map?: Record<string, string>): string | null {
  if (!value) return null;
  return label(value, map);
}

function list(values: readonly string[], map?: Record<string, string>): string | null {
  if (values.length === 0) return null;
  return values.map((v) => label(v, map)).join(", ");
}

function ageText(age: number | null): string | null {
  if (age === null) return null;
  if (age === 0) return "Under 1 year";
  if (age === 1) return "1 year";
  return `${age} years`;
}

function groups(raw: { title: string; rows: Row[] }[]): FactGroup[] {
  const result: FactGroup[] = [];
  for (const group of raw) {
    const facts: Fact[] = [];
    for (const [name, value] of group.rows) {
      if (value !== null) {
        facts.push({ name, value });
      }
    }
    if (facts.length > 0) {
      result.push({ title: group.title, facts });
    }
  }
  return result;
}

// An adopter who ticked every country sees "All countries" instead of 27 names.
function countriesText(countries: readonly string[]): string | null {
  if (countries.length === COUNTRIES.length) return "All countries";
  return list(countries);
}

export function bioFacts(bio: Bio): FactGroup[] {
  if (bio.role === "dog") {
    const h = bio.idealHome;
    return groups([
      {
        title: "About the dog",
        rows: [
          ["Breed", bio.breed],
          ["Sex", text(bio.sex)],
          ["Age", ageText(bio.age)],
          ["Size", text(bio.size)],
          ["Energy level", text(bio.energyLevel)],
          ["Temperament", text(bio.temperament)],
          ["Good with kids", text(bio.goodWithKids)],
          ["Good with cats", text(bio.goodWithCats)],
          ["Good with other dogs", text(bio.goodWithDogs)],
          ["Adoption status", text(bio.adoptionStatus)],
        ],
      },
      {
        title: "Ideal home",
        rows: [
          ["Needs a yard", text(h.needsYard, TRUE_FALSE_UNKNOWN_LABELS)],
          ["Needs an experienced owner", text(h.needsExperiencedOwner, TRUE_FALSE_UNKNOWN_LABELS)],
          ["Longest time alone", text(h.maxTimeAlone, TIME_ALONE_LABELS)],
          ["Needs a home without small kids", text(h.noSmallKids)],
          ["Must be the only pet", text(h.onlyPet)],
        ],
      },
    ]);
  }

  const p = bio.preferences;
  return groups([
    {
      title: "About my home",
      rows: [
        ["Living space", text(bio.livingSpace)],
        ["Yard", bio.hasYard ? "Yes" : "No"],
        ["Activity level", text(bio.activityLevel)],
        ["Time a dog would be alone", text(bio.timeAlone, TIME_ALONE_LABELS)],
        ["Children at home", text(bio.childrenAtHome, CHILDREN_AT_HOME_LABELS)],
        ["Other pets", text(bio.otherPets, OTHER_PETS_LABELS)],
        ["Experience with dogs", text(bio.experienceLevel, EXPERIENCE_LABELS)],
      ],
    },
    {
      title: "The dog I am looking for",
      rows: [
        ["Size", list(p.wantedSizes)],
        ["Age", list(p.wantedAgeGroups, AGE_GROUP_LABELS)],
        ["Energy level", list(p.wantedEnergyLevels)],
        ["Must be good with cats", p.wantedGoodWithCats ? "Yes" : "No"],
        ["Must be good with kids", p.wantedGoodWithKids ? "Yes" : "No"],
        ["Countries", countriesText(bio.adoptionCountries)],
      ],
    },
  ]);
}