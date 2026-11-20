// All calls to the backend go through this file.
// The backend URL comes from NEXT_PUBLIC_API_URL in frontend/.env.local.
// With NEXT_PUBLIC_USE_MOCKS=true the calls use the fake backend instead.

import { ApiError } from "./api-error";
import {
  mockGetMe,
  mockLogin,
  mockLogout,
  mockRegister,
  mockRemovePicture,
  mockUploadPicture,
} from "./mock-api";
import { mockGetChats, mockGetMessages, mockSendMessage } from "./mock-chat-api";
import {
  mockAcceptRequest,
  mockDisconnect,
  mockGetConnectionIds,
  mockGetIncomingRequestIds,
  mockRejectRequest,
  mockSendConnectionRequest,
} from "./mock-connections-api";
import {
  mockGetBio,
  mockGetProfile,
  mockUpdateBio,
  mockUpdateProfile,
} from "./mock-profile-api";
import {
  mockDismissUser,
  mockGetRecommendationIds,
  mockGetUser,
  mockGetUserBio,
} from "./mock-recommendations-api";
import { mockGetUserProfile } from "./mock-user-profile-api";
import type { LoginRequest, Me, RegisterRequest } from "@/types/auth";
import type { ChatMessage, ChatSummary, MessagePage } from "@/types/chat";
import type { Bio, BioUpdate, Profile, ProfileUpdate } from "@/types/profile";
import type { UserOnline } from "@/types/online";
import type { UserSummary } from "@/types/user";

export { ApiError };

// No fallback on purpose: the URL only comes from the env variable.
export const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "";

const USE_MOCKS = process.env.NEXT_PUBLIC_USE_MOCKS === "true";

type ErrorBody = {
  message?: string;
  fieldErrors?: Record<string, string>;
};

// One function that every real call uses.
// credentials: "include" sends the login cookie with each request.
async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  if (!API_URL) {
    throw new Error(
      "NEXT_PUBLIC_API_URL is not set. Copy .env.local.example to frontend/.env.local.",
    );
  }
  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    credentials: "include",
    // A file upload (FormData) must not get a JSON Content-Type:
    // the browser sets its own, with the right boundary.
    headers:
      options.body instanceof FormData
        ? options.headers
        : { "Content-Type": "application/json", ...options.headers },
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

// ---- Profile ("about me") and bio ----

export function getMyProfile(): Promise<Profile> {
  if (USE_MOCKS) return mockGetProfile();
  return request<Profile>("/me/profile");
}

export function updateMyProfile(data: ProfileUpdate): Promise<Profile> {
  if (USE_MOCKS) return mockUpdateProfile(data);
  return request<Profile>("/me/profile", {
    method: "PUT",
    body: JSON.stringify(data),
  });
}

export function getMyBio(): Promise<Bio> {
  if (USE_MOCKS) return mockGetBio();
  return request<Bio>("/me/bio");
}

export function updateMyBio(data: BioUpdate): Promise<Bio> {
  if (USE_MOCKS) return mockUpdateBio(data);
  return request<Bio>("/me/bio", {
    method: "PUT",
    body: JSON.stringify(data),
  });
}

// ---- Recommendations ----

// Ids of up to 10 users, best match first.
export function getRecommendationIds(): Promise<number[]> {
  if (USE_MOCKS) return mockGetRecommendationIds();
  return request<number[]>("/recommendations");
}

export function getUser(id: number): Promise<UserSummary> {
  if (USE_MOCKS) return mockGetUser(id);
  return request<UserSummary>(`/users/${id}`);
}

export function getUserBio(id: number): Promise<Bio> {
  if (USE_MOCKS) return mockGetUserBio(id);
  return request<Bio>(`/users/${id}/bio`);
}


// "About me" of another user (404 when the user doesn't exist or is hidden).
export function getUserProfile(id: number): Promise<Profile> {
  if (USE_MOCKS) return mockGetUserProfile(id);
  return request<Profile>(`/users/${id}/profile`);
}

// Hides this user from the recommendations for good.
export function dismissUser(userId: number): Promise<void> {
  if (USE_MOCKS) return mockDismissUser(userId);
  return request<void>("/dismissals", {
    method: "POST",
    body: JSON.stringify({ userId }),
  });
}

// ---- Profile picture ----

export function uploadPicture(file: File): Promise<{ pictureUrl: string }> {
  if (USE_MOCKS) return mockUploadPicture(file);
  const form = new FormData();
  form.append("file", file);
  return request<{ pictureUrl: string }>("/me/picture", {
    method: "PUT",
    body: form,
  });
}

export function removePicture(): Promise<void> {
  if (USE_MOCKS) return mockRemovePicture();
  return request<void>("/me/picture", { method: "DELETE" });
}

// ---- Connections ----

// Ids of the users the logged-in user is connected with, newest first.
export function getConnectionIds(): Promise<number[]> {
  if (USE_MOCKS) return mockGetConnectionIds();
  return request<number[]>("/connections");
}

// Ids of the users who sent the logged-in user a request, newest first.
export function getIncomingRequestIds(): Promise<number[]> {
  if (USE_MOCKS) return mockGetIncomingRequestIds();
  return request<number[]>("/connections/requests");
}

// 409 when a request already exists (either direction) or already connected.
export function sendConnectionRequest(userId: number): Promise<void> {
  if (USE_MOCKS) return mockSendConnectionRequest(userId);
  return request<void>("/connections/requests", {
    method: "POST",
    body: JSON.stringify({ userId }),
  });
}

// userId = the user who sent the request.
export function acceptRequest(userId: number): Promise<void> {
  if (USE_MOCKS) return mockAcceptRequest(userId);
  return request<void>(`/connections/requests/${userId}/accept`, {
    method: "POST",
  });
}

export function rejectRequest(userId: number): Promise<void> {
  if (USE_MOCKS) return mockRejectRequest(userId);
  return request<void>(`/connections/requests/${userId}/reject`, {
    method: "POST",
  });
}

export function disconnect(userId: number): Promise<void> {
  if (USE_MOCKS) return mockDisconnect(userId);
  return request<void>(`/connections/${userId}`, { method: "DELETE" });
}

// ---- Chat ----

// The chats of the logged-in user, most recently active first.
export function getChats(): Promise<ChatSummary[]> {
  if (USE_MOCKS) return mockGetChats();
  return request<ChatSummary[]>("/chats");
}

// One page of the history, oldest first. Pass "before" (the id of the oldest
// message you already have) to get the page before it.
export function getMessages(
  userId: number,
  before?: number,
): Promise<MessagePage> {
  if (USE_MOCKS) return mockGetMessages(userId, before);
  const query = before === undefined ? "" : `?before=${before}`;
  return request<MessagePage>(`/chats/${userId}/messages${query}`);
}

export function sendMessage(
  userId: number,
  text: string,
): Promise<ChatMessage> {
  if (USE_MOCKS) return mockSendMessage(userId, text);
  return request<ChatMessage>(`/chats/${userId}/messages`, {
    method: "POST",
    body: JSON.stringify({ text }),
  });
}

// Marks the messages from this user as read (204). 404 if you are not connected.
export function markChatRead(userId: number): Promise<void> {
  if (USE_MOCKS) return Promise.resolve();
  return request<void>(`/chats/${userId}/read`, { method: "POST" });
}

// Whether a user is online right now: { id, online }. 404 if you may not see them.
export function getOnlineStatus(userId: number): Promise<UserOnline> {
  if (USE_MOCKS) return Promise.resolve({ id: userId, online: false });
  return request<UserOnline>(`/users/${userId}/online`);
}

// Turns a failed save into one line of text for the screen,
// including the field names the backend complained about.
export function errorText(err: unknown): string {
  if (!(err instanceof ApiError)) return "Could not save. Try again.";
  const details = Object.entries(err.fieldErrors ?? {})
    .map(([field, problem]) => `${field}: ${String(problem)}`)
    .join("; ");
  return details ? `${err.message} (${details})` : err.message;
}