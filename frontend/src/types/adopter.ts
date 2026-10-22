import type {
  AgeGroup, ChildrenAtHome, Country, ExperienceLevel, Level,
  LivingSpace, OtherPets, Size, TimeAlone,
} from "./values";

// Shape from docs/api.md: the preferences are nested, the names are plural.
export type AdopterPreferences = {
  wantedSizes: Size[];
  wantedAgeGroups: AgeGroup[];
  wantedEnergyLevels: Level[];
  wantedGoodWithCats: boolean;
  wantedGoodWithKids: boolean;
};

// What we send when saving (PUT /me/bio). null = not chosen yet.
export type AdopterBioUpdate = {
  livingSpace: LivingSpace | null;
  hasYard: boolean;
  activityLevel: Level | null;
  timeAlone: TimeAlone | null;
  childrenAtHome: ChildrenAtHome | null;
  otherPets: OtherPets | null;
  experienceLevel: ExperienceLevel | null;
  preferences: AdopterPreferences;
  adoptionCountries: Country[];
};

// What GET /me/bio returns: the same, plus id and role.
export type AdopterBio = { id: number; role: "adopter" } & AdopterBioUpdate;

export const EMPTY_ADOPTER_BIO: AdopterBioUpdate = {
  livingSpace: null,
  hasYard: false,
  activityLevel: null,
  timeAlone: null,
  childrenAtHome: null,
  otherPets: null,
  experienceLevel: null,
  preferences: {
    wantedSizes: [],
    wantedAgeGroups: [],
    wantedEnergyLevels: [],
    wantedGoodWithCats: false,
    wantedGoodWithKids: false,
  },
  adoptionCountries: [],
};
