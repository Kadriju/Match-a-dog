import type {
  AdoptionStatus, DogEnergyLevel, DogTimeAlone, Sex, Size,
  Temperament, TrueFalseUnknown, YesNoUnknown,
} from "./values";

// Shape from docs/api.md: the ideal-home answers are nested in "idealHome".
export type DogIdealHome = {
  needsYard: TrueFalseUnknown | null;
  needsExperiencedOwner: TrueFalseUnknown | null;
  maxTimeAlone: DogTimeAlone | null;
  noSmallKids: YesNoUnknown | null;
  onlyPet: YesNoUnknown | null;
};

// What we send when saving (PUT /me/bio). null = not chosen yet.
export type DogBioUpdate = {
  size: Size | null;
  age: number | null;
  sex: Sex | null;
  breed: string | null;
  energyLevel: DogEnergyLevel | null;
  temperament: Temperament | null;
  goodWithKids: YesNoUnknown | null;
  goodWithCats: YesNoUnknown | null;
  goodWithDogs: YesNoUnknown | null;
  adoptionStatus: AdoptionStatus | null;
  idealHome: DogIdealHome;
};

// What GET /me/bio returns: the same, plus id and role.
export type DogBio = { id: number; role: "dog" } & DogBioUpdate;

export const EMPTY_DOG_BIO: DogBioUpdate = {
  size: null,
  age: null,
  sex: null,
  breed: null,
  energyLevel: null,
  temperament: null,
  goodWithKids: null,
  goodWithCats: null,
  goodWithDogs: null,
  adoptionStatus: null,
  idealHome: {
    needsYard: null,
    needsExperiencedOwner: null,
    maxTimeAlone: null,
    noSmallKids: null,
    onlyPet: null,
  },
};
