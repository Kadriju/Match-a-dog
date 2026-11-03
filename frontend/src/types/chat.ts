// The chat JSON from docs/api.md ("Chat (week 3)").

// One entry of GET /chats. unreadCount is always 0 until week 4.
export type ChatSummary = {
  userId: number;
  lastMessage: string;
  lastMessageAt: string; // ISO 8601, UTC, ends with Z
  unreadCount: number;
};

export type ChatMessage = {
  id: number;
  senderId: number;
  text: string;
  sentAt: string; // ISO 8601, UTC, ends with Z
};

// One page of GET /chats/{userId}/messages, oldest message first.
export type MessagePage = {
  messages: ChatMessage[];
  hasMore: boolean;
};