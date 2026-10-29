"use client";

import { useEffect, useState, type FormEvent } from "react";
import { useRouter } from "next/navigation";
import { AdopterForm } from "@/components/adopter-form";
import { DogForm } from "@/components/dog-form";
import { PictureControl } from "@/components/picture-control";
import { SaveBar, Section, SelectField, TextAreaField, TextField } from "@/components/form-fields";
import {
  ApiError, errorText, getMe, getMyBio, getMyProfile, updateMyProfile,
} from "@/lib/api";
import type { AdopterBio } from "@/types/adopter";
import type { Role } from "@/types/auth";
import type { DogBio } from "@/types/dog";
import type { Bio, Profile } from "@/types/profile";
import { COUNTRIES } from "@/types/values";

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
      <AboutMe
        initial={data.profile}
        onSaved={(profile) => setData((d) => (d ? { ...d, profile } : d))}
      />
      {data.role === "adopter" ? (
        <AdopterForm initial={data.bio as AdopterBio} ownCountry={data.profile.country} />
      ) : (
        <DogForm initial={data.bio as DogBio} />
      )}
    </main>
  );
}

function AboutMe({ initial, onSaved }: { initial: Profile; onSaved: (p: Profile) => void }) {
  const [form, setForm] = useState(initial);
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function onSubmit(e: FormEvent) {
    e.preventDefault();
    setSaving(true);
    setSaved(false);
    setError(null);
    try {
      const profile = await updateMyProfile({
        aboutMe: form.aboutMe, country: form.country, city: form.city,
      });
      setForm(profile);
      onSaved(profile);
      setSaved(true);
    } catch (err) {
      setError(errorText(err));
    } finally {
      setSaving(false);
    }
  }

  return (
    <form onSubmit={onSubmit}>
      <Section title="About me">
        <TextAreaField name="About me" value={form.aboutMe}
          onChange={(v) => { setForm({ ...form, aboutMe: v }); setSaved(false); }} />
        <div className="grid gap-4 sm:grid-cols-2">
          <SelectField name="Country" value={form.country} options={COUNTRIES}
            onChange={(v) => { setForm({ ...form, country: v }); setSaved(false); }} />
          <TextField name="City" value={form.city}
            onChange={(v) => { setForm({ ...form, city: v }); setSaved(false); }} />
        </div>
        <SaveBar saving={saving} saved={saved} error={error} />
      </Section>
    </form>
  );
}
