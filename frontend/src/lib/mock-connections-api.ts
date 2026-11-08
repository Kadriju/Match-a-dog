// Fake connections backend for NEXT_PUBLIC_USE_MOCKS=true.
// Kept in the browser
// (localStorage), separately for each fake account.
// The other user never answers a request here: accepting and rejecting
// can be tried with the sample incoming request.

import { ApiError } from "./api-error";
import { mockGetMe } from "./mock-api";
import { mockGetUser } from "./mock-recommendations-api";
import type { Me } from "@/types/auth";

type Store = {
  connected: number[]; 
  incoming: number[]; 
  outgoing: number[]; 
};

const pause = () => new Promise((resolve) => setTimeout(resolve, 300));

function storeKey(myId: number) {
  return `mock-connections-${myId}`;
}

function seed(role: Me["role"]): Store {
  return role === "adopter"
    ? { connected: [101, 102], incoming: [103], outgoing: [] }
    : { connected: [201, 202], incoming: [203], outgoing: [] };
}

async function load(): Promise<{ myId: number; store: Store }> {
  const me = await mockGetMe();
  try {
    const saved = localStorage.getItem(storeKey(me.id));
    if (saved) return { myId: me.id, store: JSON.parse(saved) };
  } catch {
    
  }
  return { myId: me.id, store: seed(me.role) };
}

function save(myId: number, store: Store) {
  localStorage.setItem(storeKey(myId), JSON.stringify(store));
}

export async function mockGetConnectionIds(): Promise<number[]> {
  await pause();
  return (await load()).store.connected;
}

export async function mockGetIncomingRequestIds(): Promise<number[]> {
  await pause();
  return (await load()).store.incoming;
}

export async function mockSendConnectionRequest(userId: number): Promise<void> {
  await pause();
  const { myId, store } = await load();
  if (userId === myId) throw new ApiError(400, "You cannot connect to yourself");
  await mockGetUser(userId); // 404 for an unknown user
  const known = [...store.connected, ...store.incoming, ...store.outgoing];
  if (known.includes(userId)) {
    throw new ApiError(409, "A request already exists");
  }
  store.outgoing = [userId, ...store.outgoing];
  save(myId, store);
}

export async function mockAcceptRequest(userId: number): Promise<void> {
  await pause();
  const { myId, store } = await load();
  if (!store.incoming.includes(userId)) {
    throw new ApiError(404, "No pending request from this user");
  }
  store.incoming = store.incoming.filter((id) => id !== userId);
  store.connected = [userId, ...store.connected];
  save(myId, store);
}

export async function mockRejectRequest(userId: number): Promise<void> {
  await pause();
  const { myId, store } = await load();
  if (!store.incoming.includes(userId)) {
    throw new ApiError(404, "No pending request from this user");
  }
  store.incoming = store.incoming.filter((id) => id !== userId);
  save(myId, store);
}

export async function mockDisconnect(userId: number): Promise<void> {
  await pause();
  const { myId, store } = await load();
  if (!store.connected.includes(userId)) {
    throw new ApiError(404, "Not connected to this user");
  }
  store.connected = store.connected.filter((id) => id !== userId);
  save(myId, store);
}