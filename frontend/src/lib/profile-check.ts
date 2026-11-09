import type { AdopterBioUpdate } from "@/types/adopter";
import type { DogBioUpdate } from "@/types/dog";

// One empty required field: `key` is used to mark it, `label` is shown in the message.
export type Missing = { key: string; label: string };

// Adopter: six drop-downs, the three "wanted" lists and at least one country.
// (hasYard and the two "must be good with" boxes are always true or false.)
export function missingAdopterFields(
  bio: AdopterBioUpdate,
  countries: readonly string[],
): Missing[] {
  const list: Missing[] = [];
  if (!bio.livingSpace) list.push({ key: "livingSpace", label: "Living space" });
  if (!bio.activityLevel) list.push({ key: "activityLevel", label: "How active are you?" });
  if (!bio.timeAlone) list.push({ key: "timeAlone", label: "How long would a dog be alone?" });
  if (!bio.childrenAtHome) list.push({ key: "childrenAtHome", label: "Children at home" });
  if (!bio.otherPets) list.push({ key: "otherPets", label: "Other pets" });
  if (!bio.experienceLevel) list.push({ key: "experienceLevel", label: "Experience with dogs" });
  const p = bio.preferences;
  if (p.wantedSizes.length === 0) list.push({ key: "wantedSizes", label: "Size" });
  if (p.wantedAgeGroups.length === 0) list.push({ key: "wantedAgeGroups", label: "Age" });
  if (p.wantedEnergyLevels.length === 0) list.push({ key: "wantedEnergyLevels", label: "Energy level" });
  if (countries.length === 0) list.push({ key: "adoptionCountries", label: "Countries" });
  return list;
}

// Dog: every bio field and every "ideal home" answer must be chosen ("unknown" counts).
export function missingDogFields(bio: DogBioUpdate): Missing[] {
  const list: Missing[] = [];
  if (!bio.breed?.trim()) list.push({ key: "breed", label: "Breed" });
  if (bio.age === null) list.push({ key: "age", label: "Age (years)" });
  if (!bio.sex) list.push({ key: "sex", label: "Sex" });
  if (!bio.size) list.push({ key: "size", label: "Size" });
  if (!bio.energyLevel) list.push({ key: "energyLevel", label: "Energy level" });
  if (!bio.temperament) list.push({ key: "temperament", label: "Temperament" });
  if (!bio.goodWithKids) list.push({ key: "goodWithKids", label: "Good with kids" });
  if (!bio.goodWithCats) list.push({ key: "goodWithCats", label: "Good with cats" });
  if (!bio.goodWithDogs) list.push({ key: "goodWithDogs", label: "Good with other dogs" });
  if (!bio.adoptionStatus) list.push({ key: "adoptionStatus", label: "Adoption status" });
  const h = bio.idealHome;
  if (!h.needsYard) list.push({ key: "needsYard", label: "Needs a yard" });
  if (!h.needsExperiencedOwner) list.push({ key: "needsExperiencedOwner", label: "Needs an experienced owner" });
  if (!h.maxTimeAlone) list.push({ key: "maxTimeAlone", label: "Longest time alone" });
  if (!h.noSmallKids) list.push({ key: "noSmallKids", label: "Needs a home without small kids?" });
  if (!h.onlyPet) list.push({ key: "onlyPet", label: "Must be the only pet" });
  return list;
}