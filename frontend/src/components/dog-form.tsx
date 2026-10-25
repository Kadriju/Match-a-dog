"use client";

import { useState, type FormEvent } from "react";
import { errorText, updateMyBio } from "@/lib/api";
import { EMPTY_DOG_BIO, type DogBio, type DogBioUpdate, type DogIdealHome } from "@/types/dog";
import {
  ADOPTION_STATUSES, DOG_ENERGY_LEVELS, DOG_TIME_ALONE, SEXES, SIZES, TEMPERAMENTS,
  TIME_ALONE_LABELS, TRUE_FALSE_UNKNOWN, TRUE_FALSE_UNKNOWN_LABELS, YES_NO_UNKNOWN,
} from "@/types/values";
import {
  NumberField, SaveBar, Section, SelectField, TextField,
} from "./form-fields";

// Turns what the backend sent into the form's state (missing things become empty).
function toFormState(b: DogBio): DogBioUpdate {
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

export function DogForm({ initial }: { initial: DogBio }) {
  const [bio, setBio] = useState<DogBioUpdate>(() => toFormState(initial));
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);
  const [error, setError] = useState<string | null>(null);

  function set<K extends keyof DogBioUpdate>(key: K, value: DogBioUpdate[K]) {
    setBio((b) => ({ ...b, [key]: value }));
    setSaved(false);
  }

  function setHome<K extends keyof DogIdealHome>(key: K, value: DogIdealHome[K]) {
    setBio((b) => ({ ...b, idealHome: { ...b.idealHome, [key]: value } }));
    setSaved(false);
  }

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setSaved(false);
    setSaving(true);
    try {
      const result = (await updateMyBio(bio)) as DogBio;
      setBio(toFormState(result));
      setSaved(true);
    } catch (err) {
      setError(errorText(err));
    } finally {
      setSaving(false);
    }
  }

  const h = bio.idealHome;

  return (
    <form onSubmit={onSubmit} className="space-y-6">
      <Section title="About the dog">
        <div className="grid gap-4 sm:grid-cols-2">
          <TextField name="Breed" value={bio.breed} onChange={(v) => set("breed", v)} />
          <NumberField
            name="Age (years)"
            value={bio.age}
            onChange={(v) => set("age", v)}
            hint={bio.age === 0 ? "Under 1 year" : undefined}
          />
          <SelectField name="Sex" value={bio.sex} options={SEXES}
            onChange={(v) => set("sex", v)} />
          <SelectField name="Size" value={bio.size} options={SIZES}
            onChange={(v) => set("size", v)} />
          <SelectField name="Energy level" value={bio.energyLevel} options={DOG_ENERGY_LEVELS}
            onChange={(v) => set("energyLevel", v)} />
          <SelectField name="Temperament" value={bio.temperament} options={TEMPERAMENTS}
            onChange={(v) => set("temperament", v)} />
          <SelectField name="Good with kids" value={bio.goodWithKids} options={YES_NO_UNKNOWN}
            onChange={(v) => set("goodWithKids", v)} />
          <SelectField name="Good with cats" value={bio.goodWithCats} options={YES_NO_UNKNOWN}
            onChange={(v) => set("goodWithCats", v)} />
          <SelectField name="Good with other dogs" value={bio.goodWithDogs}
            options={YES_NO_UNKNOWN} onChange={(v) => set("goodWithDogs", v)} />
          <SelectField name="Adoption status" value={bio.adoptionStatus}
            options={ADOPTION_STATUSES} onChange={(v) => set("adoptionStatus", v)} />
        </div>
      </Section>

      <Section title="Ideal home">
        <div className="grid gap-4 sm:grid-cols-2">
          <SelectField name="Needs a yard" value={h.needsYard} options={TRUE_FALSE_UNKNOWN}
            labels={TRUE_FALSE_UNKNOWN_LABELS} onChange={(v) => setHome("needsYard", v)} />
          <SelectField name="Needs an experienced owner" value={h.needsExperiencedOwner}
            options={TRUE_FALSE_UNKNOWN} labels={TRUE_FALSE_UNKNOWN_LABELS}
            onChange={(v) => setHome("needsExperiencedOwner", v)} />
          <SelectField name="Longest time alone" value={h.maxTimeAlone}
            options={DOG_TIME_ALONE} labels={TIME_ALONE_LABELS}
            onChange={(v) => setHome("maxTimeAlone", v)} />
          <SelectField name="No small kids" value={h.noSmallKids} options={YES_NO_UNKNOWN}
            onChange={(v) => setHome("noSmallKids", v)} />
          <SelectField name="Must be the only pet" value={h.onlyPet} options={YES_NO_UNKNOWN}
            onChange={(v) => setHome("onlyPet", v)} />
        </div>
      </Section>

      <SaveBar saving={saving} saved={saved} error={error} />
    </form>
  );
}
