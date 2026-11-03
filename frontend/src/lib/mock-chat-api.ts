// Fake chat backend (sample data) for NEXT_PUBLIC_USE_MOCKS=true.
// Follows docs/api.md. Messages are kept in the browser (localStorage).

import { ApiError } from "./api-error";
import type { ChatMessage, ChatSummary, MessagePage } from "@/types/chat";

type StoredMessage = {
  id: number;
  fromMe: boolean;
  text: string;
  sentAt: string;
};
type Store = { nextId: number; chats: Record<string, StoredMessage[]> };

const STORE_KEY = "mock-chats";
// mock-api.ts keeps the logged-in user's id under this key.
const SESSION_KEY = "mock-session";

const pause = () => new Promise((resolve) => setTimeout(resolve, 300));

const HOUR = 60 * 60 * 1000;

function seed(): Store {
  const now = Date.now();
  let id = 1;
  const chats: Record<string, StoredMessage[]> = {};

  // 45 messages, so that loading older pages can be tested.
  chats["40"] = Array.from({ length: 45 }, (_, i) => ({
    id: id++,
    fromMe: i % 3 !== 0,
    text: `Sample message number ${i + 1}`,
    sentAt: new Date(now - (45 - i) * HOUR).toISOString(),
  }));

  chats["17"] = [
    { id: id++, fromMe: false, text: "Hi! Nice to meet you.", sentAt: new Date(now - 3 * HOUR).toISOString() },
    { id: id++, fromMe: true, text: "Hello! Likewise.", sentAt: new Date(now - 2 * HOUR).toISOString() },
    { id: id++, fromMe: false, text: "Shall we meet this weekend?", sentAt: new Date(now - 1 * HOUR).toISOString() },
  ];

  return { nextId: id, chats };
}

function saveStore(store: Store) {
  localStorage.setItem(STORE_KEY, JSON.stringify(store));
}

function readStore(): Store {
  try {
    const saved = localStorage.getItem(STORE_KEY);
    if (saved) return JSON.parse(saved);
  } catch {
    // Broken data: fall through and start again with the sample data.
  }
  const store = seed();
  saveStore(store);
  return store;
}

function meId(): number {
  const id = Number(localStorage.getItem(SESSION_KEY));
  if (!id) throw new ApiError(401, "Not logged in");
  return id;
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
  meId();
  const store = readStore();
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
  const me = meId();
  const all = requireChat(readStore(), userId);
  const older = before === undefined ? all : all.filter((m) => m.id < before);
  const page = older.slice(-size);
  return {
    messages: page.map((m) => toMessage(m, me, userId)),
    hasMore: older.length > size,
  };
}

export async function mockSendMessage(
  userId: number,
  text: string,
): Promise<ChatMessage> {
  await pause();
  const me = meId();
  const trimmed = text.trim();
  if (trimmed.length < 1 || trimmed.length > 1000) {
    throw new ApiError(400, "Invalid text", {
      text: "The message must be 1 to 1000 characters",
    });
  }
  const store = readStore();
  const chat = requireChat(store, userId);
  const message: StoredMessage = {
    id: store.nextId++,
    fromMe: true,
    text: trimmed,
    sentAt: new Date().toISOString(),
  };
  chat.push(message);
  saveStore(store);
  return toMessage(message, me, userId);
}