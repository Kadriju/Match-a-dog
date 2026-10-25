"use client";

import { useState, type FormEvent } from "react";
import { errorText, updateMyBio } from "@/lib/api";
import {
  EMPTY_ADOPTER_BIO, type AdopterBio, type AdopterBioUpdate, type AdopterPreferences,
} from "@/types/adopter";
import {
  AGE_GROUPS, AGE_GROUP_LABELS, CHILDREN_AT_HOME, CHILDREN_AT_HOME_LABELS, COUNTRIES,
  EXPERIENCE_LABELS, EXPERIENCE_LEVELS, LEVELS, LIVING_SPACES, OTHER_PETS,
  OTHER_PETS_LABELS, SIZES, TIME_ALONE, TIME_ALONE_LABELS, type Country,
} from "@/types/values";
import {
  CheckboxField, CheckboxGroup, SaveBar, Section, SelectField,
} from "./form-fields";

// Turns what the backend sent into the form's state. Missing things become empty,
// and true/false boxes never stay empty (the backend wants true or false).
function toFormState(b: AdopterBio): AdopterBioUpdate {
  const p = b.preferences ?? EMPTY_ADOPTER_BIO.preferences;
  const countries = b.adoptionCountries ?? [];
  return {
    livingSpace: b.livingSpace ?? null,
    hasYard: b.hasYard ?? false,
    activityLevel: b.activityLevel ?? null,
    timeAlone: b.timeAlone ?? null,
    childrenAtHome: b.childrenAtHome ?? null,
    otherPets: b.otherPets ?? null,
    experienceLevel: b.experienceLevel ?? null,
    preferences: {
      wantedSizes: p.wantedSizes ?? [],
      wantedAgeGroups: p.wantedAgeGroups ?? [],
      wantedEnergyLevels: p.wantedEnergyLevels ?? [],
      wantedGoodWithCats: p.wantedGoodWithCats ?? false,
      wantedGoodWithKids: p.wantedGoodWithKids ?? false,
    },
    adoptionCountries: countries,
  };
}

export function AdopterForm({
  initial, ownCountry,
}: {
  initial: AdopterBio;
  ownCountry: Country | null; // the country from "About me"; pre-selected if no country is saved yet
}) {
  const [bio, setBio] = useState<AdopterBioUpdate>(() => toFormState(initial));
  // true once the user has ticked or unticked a country themselves
  const [countriesTouched, setCountriesTouched] = useState(false);
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // While no country is saved and the user hasn't touched the list, show their own
  // country (from "About me") as ticked. It follows "About me" straight away.
  const shownCountries: Country[] =
    bio.adoptionCountries.length === 0 && !countriesTouched && ownCountry
      ? [ownCountry]
      : bio.adoptionCountries;

  function set<K extends keyof AdopterBioUpdate>(key: K, value: AdopterBioUpdate[K]) {
    setBio((b) => ({ ...b, [key]: value }));
    setSaved(false);
  }

  function setPref<K extends keyof AdopterPreferences>(key: K, value: AdopterPreferences[K]) {
    setBio((b) => ({ ...b, preferences: { ...b.preferences, [key]: value } }));
    setSaved(false);
  }

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setSaved(false);
    if (shownCountries.length === 0) {
      setError("Pick at least one country where you want to find a dog.");
      return;
    }
    setError(null);
    setSaving(true);
    try {
      const result = (await updateMyBio({ ...bio, adoptionCountries: shownCountries })) as AdopterBio;
      setBio(toFormState(result));
      setCountriesTouched(false);
      setSaved(true);
    } catch (err) {
      setError(errorText(err));
    } finally {
      setSaving(false);
    }
  }

  const p = bio.preferences;

  return (
    <form onSubmit={onSubmit} className="space-y-6">
      <Section title="About my home">
        <div className="grid gap-4 sm:grid-cols-2">
          <SelectField name="Living space" value={bio.livingSpace} options={LIVING_SPACES}
            onChange={(v) => set("livingSpace", v)} />
          <SelectField name="How active are you?" value={bio.activityLevel} options={LEVELS}
            onChange={(v) => set("activityLevel", v)} />
          <SelectField name="How long would a dog be alone?" value={bio.timeAlone}
            options={TIME_ALONE} labels={TIME_ALONE_LABELS}
            onChange={(v) => set("timeAlone", v)} />
          <SelectField name="Children at home" value={bio.childrenAtHome}
            options={CHILDREN_AT_HOME} labels={CHILDREN_AT_HOME_LABELS}
            onChange={(v) => set("childrenAtHome", v)} />
          <SelectField name="Other pets" value={bio.otherPets} options={OTHER_PETS}
            labels={OTHER_PETS_LABELS} onChange={(v) => set("otherPets", v)} />
          <SelectField name="Experience with dogs" value={bio.experienceLevel}
            options={EXPERIENCE_LEVELS} labels={EXPERIENCE_LABELS}
            onChange={(v) => set("experienceLevel", v)} />
        </div>
        <CheckboxField name="I have a yard" value={bio.hasYard}
          onChange={(v) => set("hasYard", v)} />
      </Section>

      <Section title="The dog I am looking for">
        <CheckboxGroup name="Size" values={p.wantedSizes} options={SIZES}
          onChange={(v) => setPref("wantedSizes", v)} />
        <CheckboxGroup name="Age" values={p.wantedAgeGroups} options={AGE_GROUPS}
          labels={AGE_GROUP_LABELS} onChange={(v) => setPref("wantedAgeGroups", v)} />
        <CheckboxGroup name="Energy level" values={p.wantedEnergyLevels} options={LEVELS}
          onChange={(v) => setPref("wantedEnergyLevels", v)} />
        <CheckboxField name="Must be good with cats" value={p.wantedGoodWithCats}
          onChange={(v) => setPref("wantedGoodWithCats", v)} />
        <CheckboxField name="Must be good with kids" value={p.wantedGoodWithKids}
          onChange={(v) => setPref("wantedGoodWithKids", v)} />
      </Section>

      <Section title="Where can the dog be from?">
        <CheckboxGroup name="Countries (pick at least one)" values={shownCountries}
          options={COUNTRIES}
          onChange={(v) => {
            setCountriesTouched(true);
            set("adoptionCountries", v);
          }} />
      </Section>

      <SaveBar saving={saving} saved={saved} error={error} />
    </form>
  );
}
