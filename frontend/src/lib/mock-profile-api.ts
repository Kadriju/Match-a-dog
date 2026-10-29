// Fake backend for profile + bio, used when NEXT_PUBLIC_USE_MOCKS=true.
// Saves into the browser's localStorage, one entry per user id.
import { mockGetMe, mockSetProfileComplete } from "./mock-api";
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

const filled = (value: unknown) =>
  value !== null && value !== undefined && value !== "";

const notEmpty = (list: readonly unknown[] | undefined) => (list?.length ?? 0) > 0;

// The same rule as "Profile complete" in docs/api.md.
function isComplete({ profile, bio }: Stored): boolean {
  if (!filled(profile.aboutMe) || !filled(profile.country)) return false;

  if (bio.role === "adopter") {
    return (
      [
        bio.livingSpace, bio.hasYard, bio.activityLevel, bio.timeAlone,
        bio.childrenAtHome, bio.otherPets, bio.experienceLevel,
      ].every(filled) &&
      notEmpty(bio.preferences?.wantedSizes) &&
      notEmpty(bio.preferences?.wantedAgeGroups) &&
      notEmpty(bio.preferences?.wantedEnergyLevels) &&
      notEmpty(bio.adoptionCountries)
    );
  }

  return (
    [
      bio.size, bio.age, bio.sex, bio.breed, bio.energyLevel, bio.temperament,
      bio.goodWithKids, bio.goodWithCats, bio.goodWithDogs, bio.adoptionStatus,
    ].every(filled) && Object.values(bio.idealHome ?? {}).every(filled)
  );
}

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
  mockSetProfileComplete(isComplete(stored));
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
  mockSetProfileComplete(isComplete(stored));
  return stored.bio;
}
