// Fake chat backend (sample data) for NEXT_PUBLIC_USE_MOCKS=true.
// Follows docs/api.md. Messages are kept in the browser (localStorage),
// separately for each fake account.

import { ApiError } from "./api-error";
import { mockGetMe } from "./mock-api";
import type { Me } from "@/types/auth";
import type { ChatMessage, ChatSummary, MessagePage } from "@/types/chat";

type StoredMessage = {
  id: number;
  fromMe: boolean;
  text: string;
  sentAt: string;
};
type Store = { nextId: number; chats: Record<string, StoredMessage[]> };

const HOUR = 60 * 60 * 1000;

const pause = () => new Promise((resolve) => setTimeout(resolve, 300));

function storeKey(myId: number) {
  return `mock-chats-${myId}`;
}

// The sample partners are the fake users of mock-recommendations-api.ts:
// adopters chat with dogs (101, 102), dogs chat with adopters (201, 202).
function seed(role: Me["role"]): Store {
  const [many, few] = role === "adopter" ? ["101", "102"] : ["201", "202"];
  const now = Date.now();
  let id = 1;
  const chats: Record<string, StoredMessage[]> = {};

  // 45 messages, so that loading older pages can be tested.
  chats[many] = Array.from({ length: 45 }, (_, i) => ({
    id: id++,
    fromMe: i % 3 !== 0,
    text: `Sample message number ${i + 1}`,
    sentAt: new Date(now - (45 - i) * HOUR).toISOString(),
  }));

  chats[few] = [
    { id: id++, fromMe: false, text: "Hi! Nice to meet you.", sentAt: new Date(now - 3 * HOUR).toISOString() },
    { id: id++, fromMe: true, text: "Hello! Likewise.", sentAt: new Date(now - 2 * HOUR).toISOString() },
    { id: id++, fromMe: false, text: "Shall we meet this weekend?", sentAt: new Date(now - HOUR / 2).toISOString() },
  ];

  return { nextId: id, chats };
}

function saveStore(myId: number, store: Store) {
  localStorage.setItem(storeKey(myId), JSON.stringify(store));
}

// Gives the logged-in fake user and their chats (401 when not logged in).
async function load(): Promise<{ me: number; store: Store }> {
  const me = await mockGetMe();
  try {
    const saved = localStorage.getItem(storeKey(me.id));
    if (saved) return { me: me.id, store: JSON.parse(saved) };
  } catch {
    // Broken data: fall through and start again with the sample data.
  }
  const store = seed(me.role);
  saveStore(me.id, store);
  return { me: me.id, store };
}

// Like the real backend: an unknown chat is a 404.
function requireChat(store: Store, userId: number): StoredMessage[] {
  const chat = store.chats[String(userId)];
  if (!chat) throw new ApiError(404, "Not found");
  return chat;
}

function toMessage(m: StoredMessage, me: number, partner: number): ChatMessage {
  return {
    id: m.id,
    senderId: m.fromMe ? me : partner,
    text: m.text,
    sentAt: m.sentAt,
  };
}

// Most recently active chat first.
export async function mockGetChats(): Promise<ChatSummary[]> {
  await pause();
  const { store } = await load();
  return Object.entries(store.chats)
    .filter(([, messages]) => messages.length > 0)
    .map(([partner, messages]) => {
      const last = messages[messages.length - 1];
      return {
        userId: Number(partner),
        lastMessage: last.text,
        lastMessageAt: last.sentAt,
        unreadCount: 0,
      };
    })
    .sort((a, b) => b.lastMessageAt.localeCompare(a.lastMessageAt));
}

// One page, oldest first. "before" = id of the oldest message you already have.
export async function mockGetMessages(
  userId: number,
  before?: number,
  size = 20,
): Promise<MessagePage> {
  await pause();
  const { me, store } = await load();
  const all = requireChat(store, userId);
  const older = before === undefined ? all : all.filter((m) => m.id < before);
  return {
    messages: older.slice(-size).map((m) => toMessage(m, me, userId)),
    hasMore: older.length > size,
  };
}

export async function mockSendMessage(
  userId: number,
  text: string,
): Promise<ChatMessage> {
  await pause();
  const { me, store } = await load();
  const trimmed = text.trim();
  if (trimmed.length < 1 || trimmed.length > 1000) {
    throw new ApiError(400, "Invalid text", {
      text: "The message must be 1 to 1000 characters",
    });
  }
  const chat = requireChat(store, userId);
  const message: StoredMessage = {
    id: store.nextId++,
    fromMe: true,
    text: trimmed,
    sentAt: new Date().toISOString(),
  };
  chat.push(message);
  saveStore(me, store);
  return toMessage(message, me, userId);
}