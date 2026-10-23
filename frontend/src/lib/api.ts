// All calls to the backend go through this file.
// The backend URL comes from NEXT_PUBLIC_API_URL in frontend/.env.local.
// With NEXT_PUBLIC_USE_MOCKS=true the calls use the fake backend instead.

import { ApiError } from "./api-error";
import {
  mockGetMe,
  mockLogin,
  mockLogout,
  mockRegister,
} from "./mock-api";
import type { LoginRequest, Me, RegisterRequest } from "@/types/auth";

export { ApiError };

export const API_URL =
  process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

const USE_MOCKS = process.env.NEXT_PUBLIC_USE_MOCKS === "true";

type ErrorBody = {
  message?: string;
  fieldErrors?: Record<string, string>;
};

// One function that every real call uses.
// credentials: "include" sends the login cookie with each request.
async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    credentials: "include",
    headers: { "Content-Type": "application/json", ...options.headers },
  });

  const text = await response.text();
  let body: unknown;
  try {
    body = text ? JSON.parse(text) : undefined;
  } catch {
    body = undefined;
  }

  if (!response.ok) {
    const error = body as ErrorBody | undefined;
    throw new ApiError(
      response.status,
      error?.message ?? "Something went wrong",
      error?.fieldErrors ?? {},
    );
  }

  return body as T;
}

export function register(data: RegisterRequest) {
  if (USE_MOCKS) return mockRegister(data);
  return request<{ id: number }>("/auth/register", {
    method: "POST",
    body: JSON.stringify(data),
  });
}

export function login(data: LoginRequest) {
  if (USE_MOCKS) return mockLogin(data);
  return request<void>("/auth/login", {
    method: "POST",
    body: JSON.stringify(data),
  });
}

export function logout() {
  if (USE_MOCKS) return mockLogout();
  return request<void>("/auth/logout", { method: "POST" });
}

export function getMe() {
  if (USE_MOCKS) return mockGetMe();
  return request<Me>("/me");
}
