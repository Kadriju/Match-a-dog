"use client";

import { EMPTY_DOG_BIO, type DogBio, type DogBioUpdate, type DogIdealHome } from "@/types/dog";
import {
  ADOPTION_STATUSES, DOG_ENERGY_LEVELS, DOG_TIME_ALONE, SEXES, SIZES, TEMPERAMENTS,
  TIME_ALONE_LABELS, TRUE_FALSE_UNKNOWN, TRUE_FALSE_UNKNOWN_LABELS, YES_NO_UNKNOWN,
} from "@/types/values";
import {
  NumberField, Section, SelectField, TextField,
} from "./form-fields";

// Turns what the backend sent into the form's state (missing things become empty).
export function toFormState(b: DogBio): DogBioUpdate {
  const h = b.idealHome ?? EMPTY_DOG_BIO.idealHome;
  return {
    size: b.size ?? null,
    age: b.age ?? null,
    sex: b.sex ?? null,
    breed: b.breed ?? null,
    energyLevel: b.energyLevel ?? null,
    temperament: b.temperament ?? null,
    goodWithKids: b.goodWithKids ?? null,
    goodWithCats: b.goodWithCats ?? null,
    goodWithDogs: b.goodWithDogs ?? null,
    adoptionStatus: b.adoptionStatus ?? null,
    idealHome: {
      needsYard: h.needsYard ?? null,
      needsExperiencedOwner: h.needsExperiencedOwner ?? null,
      maxTimeAlone: h.maxTimeAlone ?? null,
      noSmallKids: h.noSmallKids ?? null,
      onlyPet: h.onlyPet ?? null,
    },
  };
}

// The dog part of the profile. It has no state and no Save button of its own:
// the profile page owns the data and the one Save button.
export function DogForm({
  bio, onChange, missing,
}: {
  bio: DogBioUpdate;
  onChange: (bio: DogBioUpdate) => void;
  missing: string[]; // keys of required fields that are still empty
}) {
  function set<K extends keyof DogBioUpdate>(key: K, value: DogBioUpdate[K]) {
    onChange({ ...bio, [key]: value });
  }

  function setHome<K extends keyof DogIdealHome>(key: K, value: DogIdealHome[K]) {
    onChange({ ...bio, idealHome: { ...bio.idealHome, [key]: value } });
  }

  const bad = (key: string) => missing.includes(key);
  const h = bio.idealHome;

  return (
    <div className="space-y-6">
      <Section title="About the dog">
        <div className="grid gap-4 sm:grid-cols-2">
          <TextField name="Breed" value={bio.breed} invalid={bad("breed")}
            onChange={(v) => set("breed", v)} />
          <NumberField
            name="Age (years)"
            value={bio.age}
            invalid={bad("age")}
            onChange={(v) => set("age", v)}
            hint={bio.age === 0 ? "Under 1 year" : undefined}
          />
          <SelectField name="Sex" value={bio.sex} options={SEXES}
            invalid={bad("sex")} onChange={(v) => set("sex", v)} />
          <SelectField name="Size" value={bio.size} options={SIZES}
            invalid={bad("size")} onChange={(v) => set("size", v)} />
          <SelectField name="Energy level" value={bio.energyLevel} options={DOG_ENERGY_LEVELS}
            invalid={bad("energyLevel")} onChange={(v) => set("energyLevel", v)} />
          <SelectField name="Temperament" value={bio.temperament} options={TEMPERAMENTS}
            invalid={bad("temperament")} onChange={(v) => set("temperament", v)} />
          <SelectField name="Good with kids" value={bio.goodWithKids} options={YES_NO_UNKNOWN}
            invalid={bad("goodWithKids")} onChange={(v) => set("goodWithKids", v)} />
          <SelectField name="Good with cats" value={bio.goodWithCats} options={YES_NO_UNKNOWN}
            invalid={bad("goodWithCats")} onChange={(v) => set("goodWithCats", v)} />
          <SelectField name="Good with other dogs" value={bio.goodWithDogs}
            options={YES_NO_UNKNOWN} invalid={bad("goodWithDogs")}
            onChange={(v) => set("goodWithDogs", v)} />
          <SelectField name="Adoption status" value={bio.adoptionStatus}
            options={ADOPTION_STATUSES} invalid={bad("adoptionStatus")}
            onChange={(v) => set("adoptionStatus", v)} />
        </div>
      </Section>

      <Section title="Ideal home">
        <div className="grid gap-4 sm:grid-cols-2">
          <SelectField name="Needs a yard" value={h.needsYard} options={TRUE_FALSE_UNKNOWN}
            labels={TRUE_FALSE_UNKNOWN_LABELS} invalid={bad("needsYard")}
            onChange={(v) => setHome("needsYard", v)} />
          <SelectField name="Needs an experienced owner" value={h.needsExperiencedOwner}
            options={TRUE_FALSE_UNKNOWN} labels={TRUE_FALSE_UNKNOWN_LABELS}
            invalid={bad("needsExperiencedOwner")}
            onChange={(v) => setHome("needsExperiencedOwner", v)} />
          <SelectField name="Longest time alone" value={h.maxTimeAlone}
            options={DOG_TIME_ALONE} labels={TIME_ALONE_LABELS}
            invalid={bad("maxTimeAlone")}
            onChange={(v) => setHome("maxTimeAlone", v)} />
          <SelectField name="Needs a home without small kids?" value={h.noSmallKids} options={YES_NO_UNKNOWN}
            invalid={bad("noSmallKids")} onChange={(v) => setHome("noSmallKids", v)} />
          <SelectField name="Must be the only pet" value={h.onlyPet} options={YES_NO_UNKNOWN}
            invalid={bad("onlyPet")} onChange={(v) => setHome("onlyPet", v)} />
        </div>
      </Section>
    </div>
  );
}