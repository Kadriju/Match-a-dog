// All allowed values, copied from docs/shared-values.md.
// If a list changes in shared-values.md, change it here too.
// `as const` makes TypeScript treat each list as exact words (not just "string").

export const SEXES = ["male", "female"] as const;
export type Sex = (typeof SEXES)[number];

export const SIZES = ["small", "medium", "large"] as const;
export type Size = (typeof SIZES)[number];

export const ADOPTION_STATUSES = ["available", "pending", "adopted"] as const;
export type AdoptionStatus = (typeof ADOPTION_STATUSES)[number];

export const COUNTRIES = [
  "Austria", "Belgium", "Bulgaria", "Croatia", "Cyprus", "Czechia", "Denmark",
  "Estonia", "Finland", "France", "Germany", "Greece", "Hungary", "Ireland",
  "Italy", "Latvia", "Lithuania", "Luxembourg", "Malta", "Netherlands", "Poland",
  "Portugal", "Romania", "Slovakia", "Slovenia", "Spain", "Sweden",
] as const;
export type Country = (typeof COUNTRIES)[number];

export const AGE_GROUPS = ["0_1", "2_5", "6_plus"] as const;
export type AgeGroup = (typeof AGE_GROUPS)[number];

export const LEVELS = ["low", "medium", "high"] as const;
export type Level = (typeof LEVELS)[number];

export const DOG_ENERGY_LEVELS = ["low", "medium", "high", "unknown"] as const;
export type DogEnergyLevel = (typeof DOG_ENERGY_LEVELS)[number];

export const LIVING_SPACES = ["apartment", "house"] as const;
export type LivingSpace = (typeof LIVING_SPACES)[number];

export const TIME_ALONE = ["short", "medium", "long"] as const;
export type TimeAlone = (typeof TIME_ALONE)[number];

export const DOG_TIME_ALONE = ["short", "medium", "long", "unknown"] as const;
export type DogTimeAlone = (typeof DOG_TIME_ALONE)[number];

export const EXPERIENCE_LEVELS = ["first_dog", "some", "experienced"] as const;
export type ExperienceLevel = (typeof EXPERIENCE_LEVELS)[number];

export const CHILDREN_AT_HOME = ["none", "older_only", "young_children"] as const;
export type ChildrenAtHome = (typeof CHILDREN_AT_HOME)[number];

export const OTHER_PETS = ["none", "cats", "dogs", "cats_and_dogs"] as const;
export type OtherPets = (typeof OTHER_PETS)[number];

export const TEMPERAMENTS = [
  "calm", "friendly", "shy", "independent", "protective", "unknown",
] as const;
export type Temperament = (typeof TEMPERAMENTS)[number];

export const YES_NO_UNKNOWN = ["yes", "no", "unknown"] as const;
export type YesNoUnknown = (typeof YES_NO_UNKNOWN)[number];

export const TRUE_FALSE_UNKNOWN = ["true", "false", "unknown"] as const;
export type TrueFalseUnknown = (typeof TRUE_FALSE_UNKNOWN)[number];

// ---- Nice words to show on screen (the stored value stays as above) ----

export const AGE_GROUP_LABELS: Record<string, string> = {
  "0_1": "0–1 years",
  "2_5": "2–5 years",
  "6_plus": "6+ years",
};

export const TIME_ALONE_LABELS: Record<string, string> = {
  short: "Short (under 4 hours)",
  medium: "Medium (4–6 hours)",
  long: "Long (over 6 hours)",
  unknown: "Unknown",
};

export const EXPERIENCE_LABELS: Record<string, string> = {
  first_dog: "This is my first dog",
  some: "Some experience",
  experienced: "Experienced",
};

export const CHILDREN_AT_HOME_LABELS: Record<string, string> = {
  none: "No children",
  older_only: "Older children only",
  young_children: "Young children",
};

export const OTHER_PETS_LABELS: Record<string, string> = {
  none: "No other pets",
  cats: "Cats",
  dogs: "Dogs",
  cats_and_dogs: "Cats and dogs",
};

export const TRUE_FALSE_UNKNOWN_LABELS: Record<string, string> = {
  true: "Yes",
  false: "No",
  unknown: "Unknown",
};

// Turns a stored value into text for the screen.
// Uses the label map if given, otherwise "first_dog" -> "First dog".
export function label(value: string, map?: Record<string, string>): string {
  if (map && map[value]) return map[value];
  const text = value.replace(/_/g, " ");
  return text.charAt(0).toUpperCase() + text.slice(1);
}

export const ROLES = ["adopter", "dog"] as const;
export type Role = (typeof ROLES)[number];

export const ROLE_LABELS: Record<Role, string> = {
  adopter: "I'm adopting",
  dog: "I'm listing a dog",
};