// Fake backend for profile + bio, used when NEXT_PUBLIC_USE_MOCKS=true.
// Saves into the browser's localStorage, one entry per user id.
import { mockGetMe } from "./mock-api";
import { EMPTY_ADOPTER_BIO } from "@/types/adopter";
import { EMPTY_DOG_BIO } from "@/types/dog";
import type { Bio, BioUpdate, Profile, ProfileUpdate } from "@/types/profile";

const KEY = "mock-profiles";

type Stored = { profile: Profile; bio: Bio };

function readAll(): Record<string, Stored> {
  try {
    return JSON.parse(localStorage.getItem(KEY) ?? "{}") as Record<string, Stored>;
  } catch {
    return {};
  }
}

function writeAll(all: Record<string, Stored>) {
  localStorage.setItem(KEY, JSON.stringify(all));
}

const pause = () => new Promise((r) => setTimeout(r, 250));

async function load() {
  const me = await mockGetMe(); // throws "not logged in" if there is no session
  const all = readAll();
  const key = String(me.id);
  const stored: Stored = all[key] ?? {
    profile: { id: me.id, aboutMe: null, country: null, city: null },
    bio:
      me.role === "adopter"
        ? { id: me.id, role: "adopter", ...EMPTY_ADOPTER_BIO }
        : { id: me.id, role: "dog", ...EMPTY_DOG_BIO },
  };
  return { me, all, key, stored };
}

export async function mockGetRole() {
  const me = await mockGetMe();
  return me.role;
}

export async function mockGetProfile(): Promise<Profile> {
  await pause();
  return (await load()).stored.profile;
}

export async function mockUpdateProfile(data: ProfileUpdate): Promise<Profile> {
  await pause();
  const { all, key, stored } = await load();
  stored.profile = { ...stored.profile, ...data };
  all[key] = stored;
  writeAll(all);
  return stored.profile;
}

export async function mockGetBio(): Promise<Bio> {
  await pause();
  return (await load()).stored.bio;
}

export async function mockUpdateBio(data: BioUpdate): Promise<Bio> {
  await pause();
  const { all, key, stored } = await load();
  stored.bio = { ...stored.bio, ...data } as Bio;
  all[key] = stored;
  writeAll(all);
  return stored.bio;
}
