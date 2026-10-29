// A fake backend for building the pages before the real endpoints exist.
// It follows docs/api.md. Data is kept in the browser (localStorage).
// Only used when NEXT_PUBLIC_USE_MOCKS=true in frontend/.env.local.

import { ApiError } from "./api-error";
import type { LoginRequest, Me, RegisterRequest } from "@/types/auth";

type MockUser = Me & { password: string };

const USERS_KEY = "mock-users";
const SESSION_KEY = "mock-session";

function readUsers(): MockUser[] {
  try {
    return JSON.parse(localStorage.getItem(USERS_KEY) ?? "[]");
  } catch {
    return [];
  }
}

function saveUsers(users: MockUser[]) {
  localStorage.setItem(USERS_KEY, JSON.stringify(users));
}

const pause = () => new Promise((resolve) => setTimeout(resolve, 300));

export async function mockRegister(data: RegisterRequest) {
  await pause();
  const users = readUsers();
  const email = data.email.trim().toLowerCase();

  if (users.some((user) => user.email === email)) {
    throw new ApiError(409, "Email already in use", {
      email: "Email already in use",
    });
  }

  const id = users.length + 1;
  users.push({
    id,
    name: data.name,
    pictureUrl: null,
    email,
    role: data.role,
    profileComplete: false,
    password: data.password,
  });
  saveUsers(users);
  return { id };
}

export async function mockLogin(data: LoginRequest) {
  await pause();
  const email = data.email.trim().toLowerCase();
  const user = readUsers().find(
    (u) => u.email === email && u.password === data.password,
  );

  if (!user) {
    throw new ApiError(401, "Wrong email or password");
  }
  localStorage.setItem(SESSION_KEY, String(user.id));
}

export async function mockLogout() {
  await pause();
  localStorage.removeItem(SESSION_KEY);
}

export async function mockGetMe(): Promise<Me> {
  const id = Number(localStorage.getItem(SESSION_KEY));
  const user = readUsers().find((u) => u.id === id);

  if (!user) {
    throw new ApiError(401, "Not logged in");
  }
  return {
    id: user.id,
    name: user.name,
    pictureUrl: user.pictureUrl,
    email: user.email,
    role: user.role,
    profileComplete: user.profileComplete,
  };
}

// Used by the fake profile saves: marks the logged-in user as complete or not.
export function mockSetProfileComplete(done: boolean) {
  const id = Number(localStorage.getItem(SESSION_KEY));
  const users = readUsers();
  const user = users.find((u) => u.id === id);
  if (user) {
    user.profileComplete = done;
    saveUsers(users);
  }
}

// ---- Profile picture (fake) ----

function readAsDataUrl(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result));
    reader.onerror = () => reject(reader.error);
    reader.readAsDataURL(file);
  });
}

function setPicture(pictureUrl: string | null) {
  const id = Number(localStorage.getItem(SESSION_KEY));
  const users = readUsers();
  const user = users.find((u) => u.id === id);
  if (!user) {
    throw new ApiError(401, "Not logged in");
  }
  user.pictureUrl = pictureUrl;
  try {
    saveUsers(users);
  } catch {
    // The browser's storage is small; the real backend has no such limit.
    throw new ApiError(400, "This picture is too big for the sample backend", {
      file: "Too big for the sample backend, try a smaller picture",
    });
  }
}

export async function mockUploadPicture(file: File): Promise<{ pictureUrl: string }> {
  await pause();
  const pictureUrl = await readAsDataUrl(file);
  setPicture(pictureUrl);
  return { pictureUrl };
}

export async function mockRemovePicture(): Promise<void> {
  await pause();
  setPicture(null);
}