// The chat JSON from docs/api.md ("Chat (week 3)").

// One entry of GET /chats. unreadCount = unread messages from that user.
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

// Pushed on /user/queue/unread: the number of unread messages from `userId` changed.
export type UnreadChange = {
  userId: number;
  unreadCount: number;
};