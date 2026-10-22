// Calls for the profile page: role, profile ("about me") and bio.
// Real backend by default; the fake one when NEXT_PUBLIC_USE_MOCKS=true.
import { ApiError } from "./api-error";
import {
  mockGetBio, mockGetProfile, mockGetRole, mockUpdateBio, mockUpdateProfile,
} from "./mock-profile-api";
import type { Role } from "@/types/auth";
import type { Bio, BioUpdate, Profile, ProfileUpdate } from "@/types/profile";

const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";
const USE_MOCKS = process.env.NEXT_PUBLIC_USE_MOCKS === "true";

async function call<T>(path: string, method: "GET" | "PUT", body?: unknown): Promise<T> {
  const res = await fetch(`${API_URL}${path}`, {
    method,
    credentials: "include", // sends the jwt cookie
    headers: body === undefined ? undefined : { "Content-Type": "application/json" },
    body: body === undefined ? undefined : JSON.stringify(body),
  });
  if (!res.ok) {
    const err = (await res.json().catch(() => ({}))) as {
      message?: string;
      fieldErrors?: Record<string, string>;
    };
    throw new ApiError(res.status, err.message ?? "Something went wrong", err.fieldErrors ?? {});
  }
  return (await res.json()) as T;
}

export async function getMyRole(): Promise<Role> {
  if (USE_MOCKS) return mockGetRole();
  const me = await call<{ role: Role }>("/me", "GET");
  return me.role;
}

export function getMyProfile(): Promise<Profile> {
  return USE_MOCKS ? mockGetProfile() : call<Profile>("/me/profile", "GET");
}

export function updateMyProfile(data: ProfileUpdate): Promise<Profile> {
  return USE_MOCKS ? mockUpdateProfile(data) : call<Profile>("/me/profile", "PUT", data);
}

export function getMyBio(): Promise<Bio> {
  return USE_MOCKS ? mockGetBio() : call<Bio>("/me/bio", "GET");
}

export function updateMyBio(data: BioUpdate): Promise<Bio> {
  return USE_MOCKS ? mockUpdateBio(data) : call<Bio>("/me/bio", "PUT", data);
}

export function errorText(err: unknown): string {
  if (!(err instanceof ApiError)) return "Could not save. Try again.";
  const details = Object.entries(err.fieldErrors ?? {})
    .map(([field, problem]) => `${field}: ${String(problem)}`)
    .join("; ");
  return details ? `${err.message} (${details})` : err.message;
}
