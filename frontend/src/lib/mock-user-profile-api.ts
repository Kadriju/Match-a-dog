// Fake "about me" of another user (GET /users/{id}/profile) for
// NEXT_PUBLIC_USE_MOCKS=true. Uses the sample users in mock-recommendations-api.ts.

import { mockGetUser } from "./mock-recommendations-api";
import type { Profile } from "@/types/profile";

export async function mockGetUserProfile(id: number): Promise<Profile> {
  const user = await mockGetUser(id); // 404 for an unknown user
  return {
    id,
    aboutMe: `Hi, I'm ${user.name}! This is sample text for the profile page.`,
    country: "Estonia",
    city: "Tartu",
  };
}