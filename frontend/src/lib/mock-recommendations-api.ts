// Fake recommendations for building the page before the real endpoints exist.
// Follows docs/api.md. Dismissed users are kept in localStorage per account.
// Only used when NEXT_PUBLIC_USE_MOCKS=true in frontend/.env.local.

import { ApiError } from "./api-error";
import { mockGetMe } from "./mock-api";
import { EMPTY_ADOPTER_BIO } from "@/types/adopter";
import { EMPTY_DOG_BIO } from "@/types/dog";
import type { Bio } from "@/types/profile";
import type { UserSummary } from "@/types/user";

type Sample = { user: UserSummary; bio: Bio };

// Dogs are shown to adopters. Age 0 is there to test "under 1 year".
const DOGS: Sample[] = [
  {
    user: { id: 101, name: "Rex", pictureUrl: null },
    bio: {
      ...EMPTY_DOG_BIO,
      id: 101,
      role: "dog",
      size: "medium",
      age: 3,
      sex: "male",
      breed: "Mixed",
      energyLevel: "medium",
      temperament: "friendly",
      adoptionStatus: "available",
    },
  },
  {
    user: { id: 102, name: "Luna", pictureUrl: null },
    bio: {
      ...EMPTY_DOG_BIO,
      id: 102,
      role: "dog",
      size: "small",
      age: 0,
      sex: "female",
      breed: "Beagle",
      energyLevel: "medium",
      temperament: "friendly",
      adoptionStatus: "available",
    },
  },
  {
    user: { id: 103, name: "Bella", pictureUrl: null },
    bio: {
      ...EMPTY_DOG_BIO,
      id: 103,
      role: "dog",
      size: "large",
      age: 7,
      sex: "female",
      breed: "Labrador",
      energyLevel: "medium",
      temperament: "friendly",
      adoptionStatus: "available",
    },
  },
  {
    user: { id: 104, name: "Max", pictureUrl: null },
    bio: {
      ...EMPTY_DOG_BIO,
      id: 104,
      role: "dog",
      size: "small",
      age: 1,
      sex: "male",
      breed: "Terrier",
      energyLevel: "medium",
      temperament: "friendly",
      adoptionStatus: "available",
    },
  },
];

// Adopters are shown to dogs.
const ADOPTERS: Sample[] = [
  {
    user: { id: 201, name: "Mari", pictureUrl: null },
    bio: {
      ...EMPTY_ADOPTER_BIO,
      id: 201,
      role: "adopter",
      livingSpace: "house",
      hasYard: true,
      activityLevel: "medium",
      timeAlone: "short",
      childrenAtHome: "none",
      otherPets: "none",
      experienceLevel: "some",
      adoptionCountries: ["Estonia"],
    },
  },
  {
    user: { id: 202, name: "Jaan", pictureUrl: null },
    bio: {
      ...EMPTY_ADOPTER_BIO,
      id: 202,
      role: "adopter",
      livingSpace: "house",
      hasYard: false,
      activityLevel: "medium",
      timeAlone: "short",
      childrenAtHome: "none",
      otherPets: "none",
      experienceLevel: "some",
      adoptionCountries: ["Estonia", "Latvia"],
    },
  },
  {
    user: { id: 203, name: "Kati", pictureUrl: null },
    bio: {
      ...EMPTY_ADOPTER_BIO,
      id: 203,
      role: "adopter",
      livingSpace: "house",
      hasYard: true,
      activityLevel: "medium",
      timeAlone: "short",
      childrenAtHome: "none",
      otherPets: "none",
      experienceLevel: "some",
      adoptionCountries: ["Estonia"],
    },
  },
];

const ALL = [...DOGS, ...ADOPTERS];

const pause = () => new Promise((resolve) => setTimeout(resolve, 300));

function dismissedKey(myId: number) {
  return `mock-dismissed-${myId}`;
}

function readDismissed(myId: number): number[] {
  try {
    return JSON.parse(localStorage.getItem(dismissedKey(myId)) ?? "[]");
  } catch {
    return [];
  }
}

// An adopter gets dog ids, a dog gets adopter ids. Max 10, best first.
// The real backend also returns [] for an incomplete profile; the mock does not.
export async function mockGetRecommendationIds(): Promise<number[]> {
  await pause();
  const me = await mockGetMe();
  const samples = me.role === "adopter" ? DOGS : ADOPTERS;
  const dismissed = readDismissed(me.id);
  return samples
    .map((s) => s.user.id)
    .filter((id) => !dismissed.includes(id))
    .slice(0, 10);
}

export async function mockGetUser(id: number): Promise<UserSummary> {
  await pause();
  const sample = ALL.find((s) => s.user.id === id);
  if (!sample) throw new ApiError(404, "User not found");
  return sample.user;
}

export async function mockGetUserBio(id: number): Promise<Bio> {
  await pause();
  const sample = ALL.find((s) => s.user.id === id);
  if (!sample) throw new ApiError(404, "User not found");
  return sample.bio;
}

export async function mockDismissUser(userId: number): Promise<void> {
  await pause();
  const me = await mockGetMe();
  if (!ALL.some((s) => s.user.id === userId)) {
    throw new ApiError(404, "User not found");
  }
  const dismissed = readDismissed(me.id);
  if (!dismissed.includes(userId)) {
    localStorage.setItem(
      dismissedKey(me.id),
      JSON.stringify([...dismissed, userId]),
    );
  }
}
