"use client";

import {
  EMPTY_ADOPTER_BIO, type AdopterBio, type AdopterBioUpdate, type AdopterPreferences,
} from "@/types/adopter";
import {
  AGE_GROUPS, AGE_GROUP_LABELS, CHILDREN_AT_HOME, CHILDREN_AT_HOME_LABELS, COUNTRIES,
  EXPERIENCE_LABELS, EXPERIENCE_LEVELS, LEVELS, LIVING_SPACES, OTHER_PETS,
  OTHER_PETS_LABELS, SIZES, TIME_ALONE, TIME_ALONE_LABELS, type Country,
} from "@/types/values";
import {
  CheckboxField, CheckboxGroup, Section, SelectField,
} from "./form-fields";

// Turns what the backend sent into the form's state. Missing things become empty,
// and true/false boxes never stay empty (the backend wants true or false).
export function toFormState(b: AdopterBio): AdopterBioUpdate {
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

// The adopter part of the profile. It has no state and no Save button of its own:
// the profile page owns the data and the one Save button.
export function AdopterForm({
  bio, onChange, countries, onCountriesChange, missing,
}: {
  bio: AdopterBioUpdate;
  onChange: (bio: AdopterBioUpdate) => void;
  countries: Country[]; // the ticked countries (the page decides what is shown)
  onCountriesChange: (countries: Country[]) => void;
  missing: string[]; // keys of required fields that are still empty
}) {
  function set<K extends keyof AdopterBioUpdate>(key: K, value: AdopterBioUpdate[K]) {
    onChange({ ...bio, [key]: value });
  }

  function setPref<K extends keyof AdopterPreferences>(key: K, value: AdopterPreferences[K]) {
    onChange({ ...bio, preferences: { ...bio.preferences, [key]: value } });
  }

  const bad = (key: string) => missing.includes(key);
  const allSelected = countries.length === COUNTRIES.length;
  const p = bio.preferences;

  return (
    <div className="space-y-6">
      <Section title="About my home">
        <div className="grid gap-4 sm:grid-cols-2">
          <SelectField name="Living space" value={bio.livingSpace} options={LIVING_SPACES}
            invalid={bad("livingSpace")} onChange={(v) => set("livingSpace", v)} />
          <SelectField name="How active are you?" value={bio.activityLevel} options={LEVELS}
            invalid={bad("activityLevel")} onChange={(v) => set("activityLevel", v)} />
          <SelectField name="How long would a dog be alone?" value={bio.timeAlone}
            options={TIME_ALONE} labels={TIME_ALONE_LABELS} invalid={bad("timeAlone")}
            onChange={(v) => set("timeAlone", v)} />
          <SelectField name="Children at home" value={bio.childrenAtHome}
            options={CHILDREN_AT_HOME} labels={CHILDREN_AT_HOME_LABELS}
            invalid={bad("childrenAtHome")} onChange={(v) => set("childrenAtHome", v)} />
          <SelectField name="Other pets" value={bio.otherPets} options={OTHER_PETS}
            labels={OTHER_PETS_LABELS} invalid={bad("otherPets")}
            onChange={(v) => set("otherPets", v)} />
          <SelectField name="Experience with dogs" value={bio.experienceLevel}
            options={EXPERIENCE_LEVELS} labels={EXPERIENCE_LABELS}
            invalid={bad("experienceLevel")} onChange={(v) => set("experienceLevel", v)} />
        </div>
        <CheckboxField name="I have a yard" value={bio.hasYard}
          onChange={(v) => set("hasYard", v)} />
      </Section>

      <Section title="The dog I am looking for">
        <CheckboxGroup name="Size" values={p.wantedSizes} options={SIZES}
          invalid={bad("wantedSizes")} onChange={(v) => setPref("wantedSizes", v)} />
        <CheckboxGroup name="Age" values={p.wantedAgeGroups} options={AGE_GROUPS}
          labels={AGE_GROUP_LABELS} invalid={bad("wantedAgeGroups")}
          onChange={(v) => setPref("wantedAgeGroups", v)} />
        <CheckboxGroup name="Energy level" values={p.wantedEnergyLevels} options={LEVELS}
          invalid={bad("wantedEnergyLevels")}
          onChange={(v) => setPref("wantedEnergyLevels", v)} />
        <CheckboxField name="Must be good with cats" value={p.wantedGoodWithCats}
          onChange={(v) => setPref("wantedGoodWithCats", v)} />
        <CheckboxField name="Must be good with kids" value={p.wantedGoodWithKids}
          onChange={(v) => setPref("wantedGoodWithKids", v)} />
      </Section>

      <Section title="Where can the dog be from?">
        <CheckboxField
          name="All countries"
          value={allSelected}
          onChange={(on) => onCountriesChange(on ? [...COUNTRIES] : [])}
        />
        <CheckboxGroup name="Countries (pick at least one)" values={countries}
          options={COUNTRIES} invalid={bad("adoptionCountries")}
          onChange={onCountriesChange} />
      </Section>
    </div>
  );
}