"use client";

import { Client } from "@stomp/stompjs";
import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useRef,
  useState,
} from "react";
import type { ReactNode } from "react";
import { useAuth } from "@/components/auth-provider";
import { API_URL, getChats } from "@/lib/api";
import type { ChatMessage, UnreadChange } from "@/types/chat";
import type { UserOnline } from "@/types/online";

const USE_MOCKS = process.env.NEXT_PUBLIC_USE_MOCKS === "true";

// A page that wants to hear about live changes hands in one of these.
export type RealtimeListener = {
  onMessage?: (message: ChatMessage) => void;
  onUnread?: (change: UnreadChange) => void;
  // A connected user is typing to me. The number is the id of that user.
  onTyping?: (userId: number) => void;
  // A related user came online or went offline.
  onOnline?: (status: UserOnline) => void;
  // The connection came back after a break: reload your data, something may be missed.
  onResync?: () => void;
};

type RealtimeValue = {
  hasUnread: boolean;
  subscribe: (listener: RealtimeListener) => () => void;
  // Tell a connected user that I am typing to them.
  sendTyping: (toUserId: number) => void;
};

const RealtimeContext = createContext<RealtimeValue | null>(null);

// One WebSocket connection for the whole app, only while someone is logged in.
// Real connection details: docs/api.md, section "WebSocket".
export function RealtimeProvider({ children }: { children: ReactNode }) {
  const { user } = useAuth();
  const userId = user?.id;
  // unread messages per chat partner: { partnerId: count }
  const [unread, setUnread] = useState<Record<number, number>>({});
  const listeners = useRef(new Set<RealtimeListener>());
  // The open connection, so sendTyping can use it.
  const clientRef = useRef<Client | null>(null);

  useEffect(() => {
    if (userId === undefined) return;
    let active = true;

    // The starting point for the unread icon: what the backend says right now.
    function loadUnread() {
      getChats()
        .then((chats) => {
          if (!active) return;
          setUnread(
            Object.fromEntries(chats.map((c) => [c.userId, c.unreadCount])),
          );
        })
        .catch(() => {});
    }
    loadUnread();

    // With sample data there is no server to connect to.
    if (USE_MOCKS || !API_URL) {
      return () => {
        active = false;
      };
    }

    let connectedBefore = false;
    const client = new Client({
      // http://... becomes ws://..., https://... becomes wss://...
      brokerURL: `${API_URL.replace(/^http/, "ws")}/ws`,
      reconnectDelay: 5000,
      onConnect: () => {
        // Back after a break: some pushes may have been missed, so catch up.
        if (connectedBefore) {
          loadUnread();
          listeners.current.forEach((l) => l.onResync?.());
        }
        connectedBefore = true;

        client.subscribe("/user/queue/messages", (frame) => {
          try {
            const message = JSON.parse(frame.body) as ChatMessage;
            listeners.current.forEach((l) => l.onMessage?.(message));
          } catch {
            // a broken frame is ignored
          }
        });

        client.subscribe("/user/queue/unread", (frame) => {
          try {
            const change = JSON.parse(frame.body) as UnreadChange;
            setUnread((prev) => ({ ...prev, [change.userId]: change.unreadCount }));
            listeners.current.forEach((l) => l.onUnread?.(change));
          } catch {
            // a broken frame is ignored
          }
        });

        client.subscribe("/user/queue/typing", (frame) => {
          try {
            const { userId: fromId } = JSON.parse(frame.body) as { userId: number };
            listeners.current.forEach((l) => l.onTyping?.(fromId));
          } catch {
            // a broken frame is ignored
          }
        });

        client.subscribe("/user/queue/online", (frame) => {
          try {
            const status = JSON.parse(frame.body) as UserOnline;
            listeners.current.forEach((l) => l.onOnline?.(status));
          } catch {
            // a broken frame is ignored
          }
        });
      },
    });
    client.activate();
    clientRef.current = client;

    return () => {
      active = false;
      clientRef.current = null;
      void client.deactivate();
    };
  }, [userId]);

  const subscribe = useCallback((listener: RealtimeListener) => {
    listeners.current.add(listener);
    return () => {
      listeners.current.delete(listener);
    };
  }, []);

  // "/app/typing" is the address the backend listens on (TypingController).
  const sendTyping = useCallback((toUserId: number) => {
    const client = clientRef.current;
    if (!client?.connected) return;
    client.publish({
      destination: "/app/typing",
      body: JSON.stringify({ userId: toUserId }),
    });
  }, []);

  const hasUnread =
    userId !== undefined && Object.values(unread).some((n) => n > 0);

  const value = useMemo(
    () => ({ hasUnread, subscribe, sendTyping }),
    [hasUnread, subscribe, sendTyping],
  );

  return (
    <RealtimeContext.Provider value={value}>{children}</RealtimeContext.Provider>
  );
}

export function useRealtime() {
  const value = useContext(RealtimeContext);
  if (!value) {
    throw new Error("useRealtime must be used inside RealtimeProvider");
  }
  return value;
}