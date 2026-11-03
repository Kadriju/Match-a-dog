"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useState, type ReactNode } from "react";
import { Avatar } from "@/components/avatar";
import { ApiError, getChats, getUser } from "@/lib/api";
import { formatDateTime } from "@/lib/format";
import type { ChatSummary } from "@/types/chat";
import type { UserSummary } from "@/types/user";

type Entry = { chat: ChatSummary; user: UserSummary };

type State =
  | { status: "loading" }
  | { status: "error"; message: string }
  | { status: "ready"; entries: Entry[] };

export default function ChatsPage() {
  const router = useRouter();
  const [state, setState] = useState<State>({ status: "loading" });

  useEffect(() => {
    async function load() {
      try {
        const chats = await getChats();
        // A user that can't be loaded is skipped, the other chats still show.
        const results = await Promise.allSettled(
          chats.map(async (chat) => ({ chat, user: await getUser(chat.userId) })),
        );
        const entries = results.flatMap((r) =>
          r.status === "fulfilled" ? [r.value] : [],
        );
        setState({ status: "ready", entries });
      } catch (err) {
        if (err instanceof ApiError && err.status === 401) {
          router.push("/login");
          return;
        }
        setState({ status: "error", message: "Could not load your chats." });
      }
    }
    void load();
  }, [router]);

  if (state.status === "loading") {
    return (
      <Shell>
        <p>Loading…</p>
      </Shell>
    );
  }

  if (state.status === "error") {
    return (
      <Shell>
        <p className="text-destructive" role="alert">
          {state.message}
        </p>
      </Shell>
    );
  }

  if (state.entries.length === 0) {
    return (
      <Shell>
        <p>No chats yet. When you are connected with someone, you can chat here.</p>
      </Shell>
    );
  }

  return (
    <Shell>
      <ul className="space-y-2">
        {state.entries.map(({ chat, user }) => (
          <li key={chat.userId}>
            <Link
              href={`/chat/${chat.userId}`}
              className="flex items-center gap-3 rounded-lg border p-3 hover:bg-muted"
            >
              <Avatar name={user.name} pictureUrl={user.pictureUrl} size="sm" />
              <div className="min-w-0 flex-1">
                <div className="flex items-baseline justify-between gap-2">
                  <span className="truncate font-semibold">{user.name}</span>
                  <time
                    dateTime={chat.lastMessageAt}
                    className="shrink-0 text-xs text-muted-foreground"
                  >
                    {formatDateTime(chat.lastMessageAt)}
                  </time>
                </div>
                <p className="truncate text-sm text-muted-foreground">
                  {chat.lastMessage}
                </p>
              </div>
              {chat.unreadCount > 0 && (
                <span
                  className="shrink-0 rounded-full bg-primary px-2 py-0.5 text-xs text-primary-foreground"
                  aria-label={`${chat.unreadCount} unread messages`}
                >
                  {chat.unreadCount}
                </span>
              )}
            </Link>
          </li>
        ))}
      </ul>
    </Shell>
  );
}

function Shell({ children }: { children: ReactNode }) {
  return (
    <main className="mx-auto max-w-3xl space-y-6 p-4 sm:p-6">
      <h1 className="text-2xl font-bold">Your chats</h1>
      {children}
    </main>
  );
}