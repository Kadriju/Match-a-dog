"use client";

import { useEffect, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import { AdopterForm, toFormState as toAdopterState } from "@/components/adopter-form";
import { useAuth } from "@/components/auth-provider";
import { DogForm, toFormState as toDogState } from "@/components/dog-form";
import { PictureControl } from "@/components/picture-control";
import { SaveBar, Section, SelectField, TextAreaField, TextField } from "@/components/form-fields";
import {
  ApiError, errorText, getMe, getMyBio, getMyProfile, updateMyBio, updateMyProfile,
} from "@/lib/api";
import { missingAdopterFields, missingDogFields, type Missing } from "@/lib/profile-check";
import { EMPTY_ADOPTER_BIO, type AdopterBio, type AdopterBioUpdate } from "@/types/adopter";
import type { Role } from "@/types/auth";
import { EMPTY_DOG_BIO, type DogBio, type DogBioUpdate } from "@/types/dog";
import type { Bio, Profile } from "@/types/profile";
import { COUNTRIES, type Country } from "@/types/values";

type Loaded = { role: Role; profile: Profile; bio: Bio };

export default function ProfilePage() {
  const router = useRouter();
  const [data, setData] = useState<Loaded | null>(null);
  const [loadError, setLoadError] = useState<string | null>(null);

  useEffect(() => {
    async function load() {
      try {
        const { role } = await getMe();
        const [profile, bio] = await Promise.all([getMyProfile(), getMyBio()]);
        setData({ role, profile, bio });
      } catch (err) {
        if (err instanceof ApiError && err.status === 401) {
          router.push("/login");
        } else {
          setLoadError("Could not load your profile.");
        }
      }
    }
    void load();
  }, [router]);

  if (loadError) return <main className="p-6 text-destructive">{loadError}</main>;
  if (!data) return <main className="p-6">Loading…</main>;

  return (
    <main className="mx-auto max-w-3xl space-y-8 p-4 sm:p-6">
      <h1 className="text-2xl font-bold">My profile</h1>
      <PictureControl />
      <ProfileEditor role={data.role} initialProfile={data.profile} initialBio={data.bio} />
    </main>
  );
}

// "About me" + the adopter or dog part, with ONE Save button at the end.
function ProfileEditor({
  role, initialProfile, initialBio,
}: {
  role: Role;
  initialProfile: Profile;
  initialBio: Bio;
}) {
  const { refresh } = useAuth();
  const [about, setAbout] = useState(initialProfile);
  const [adopterBio, setAdopterBio] = useState<AdopterBioUpdate>(() =>
    role === "adopter" ? toAdopterState(initialBio as AdopterBio) : EMPTY_ADOPTER_BIO,
  );
  const [dogBio, setDogBio] = useState<DogBioUpdate>(() =>
    role === "dog" ? toDogState(initialBio as DogBio) : EMPTY_DOG_BIO,
  );
  // true once the user has ticked or unticked a country themselves
  const [countriesTouched, setCountriesTouched] = useState(false);
  // true after a Save click with empty required fields: only then we mark them
  const [tried, setTried] = useState(false);
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);
  const [error, setError] = useState<string | null>(null);

  // While no country is saved and the user hasn't touched the list, the country from
  // "About me" is shown as ticked.
  const shownCountries: Country[] =
    adopterBio.adoptionCountries.length === 0 && !countriesTouched && about.country
      ? [about.country]
      : adopterBio.adoptionCountries;

  // Which required fields are empty right now?
  const aboutMissing: Missing[] = [];
  if (!about.aboutMe?.trim()) aboutMissing.push({ key: "aboutMe", label: "About me" });
  if (!about.country) aboutMissing.push({ key: "country", label: "Country" });
  const bioMissing =
    role === "adopter"
      ? missingAdopterFields(adopterBio, shownCountries)
      : missingDogFields(dogBio);
  const allMissing = [...aboutMissing, ...bioMissing];

  // Shown only after a failed Save click; it shrinks while the user fills things in.
  const marked = tried ? allMissing : [];
  const keys = marked.map((m) => m.key);
  const problemText =
    marked.length > 0
      ? `Nothing was saved. Please fill in: ${marked.map((m) => m.label).join(", ")}.`
      : null;

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setSaved(false);
    setError(null);

    // Something required is empty: save nothing, mark the fields.
    if (allMissing.length > 0) {
      setTried(true);
      return;
    }

    setSaving(true);
    try {
      const savedAbout = await updateMyProfile({
        aboutMe: about.aboutMe, country: about.country, city: about.city,
      });
      setAbout(savedAbout);

      if (role === "adopter") {
        const result = (await updateMyBio({
          ...adopterBio, adoptionCountries: shownCountries,
        })) as AdopterBio;
        setAdopterBio(toAdopterState(result));
        setCountriesTouched(false);
      } else {
        const result = (await updateMyBio(dogBio)) as DogBio;
        setDogBio(toDogState(result));
      }

      setTried(false);
      await refresh();
      setSaved(true);
    } catch (err) {
      setError(errorText(err));
    } finally {
      setSaving(false);
    }
  }

  return (
    // onChange on the form hears every edit: the old "Changes saved" disappears.
    <form onSubmit={onSubmit} onChange={() => setSaved(false)} className="space-y-6">
      <Section title="About me">
        <TextAreaField name="About me" value={about.aboutMe}
          invalid={keys.includes("aboutMe")}
          onChange={(v) => setAbout({ ...about, aboutMe: v })} />
        <div className="grid gap-4 sm:grid-cols-2">
          <SelectField name="Country" value={about.country} options={COUNTRIES}
            invalid={keys.includes("country")}
            onChange={(v) => setAbout({ ...about, country: v })} />
          <TextField name="City" value={about.city}
            onChange={(v) => setAbout({ ...about, city: v })} />
        </div>
      </Section>

      {role === "adopter" ? (
        <AdopterForm
          bio={adopterBio}
          onChange={setAdopterBio}
          countries={shownCountries}
          onCountriesChange={(c) => {
            setCountriesTouched(true);
            setAdopterBio({ ...adopterBio, adoptionCountries: c });
            setSaved(false);
          }}
          missing={keys}
        />
      ) : (
        <DogForm bio={dogBio} onChange={setDogBio} missing={keys} />
      )}

      <SaveBar saving={saving} error={problemText ?? error}>
        {saved && <p className="text-sm text-primary">Changes saved</p>}
      </SaveBar>
    </form>
  );
}