"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import {
  useCallback,
  useEffect,
  useRef,
  useState,
  type ReactNode,
} from "react";
import { Avatar } from "@/components/avatar";
import { useRealtime } from "@/components/realtime-provider";
import { ApiError, getChats, getUser } from "@/lib/api";
import { formatDateTime } from "@/lib/format";
import type { ChatSummary } from "@/types/chat";
import type { UserSummary } from "@/types/user";

type Entry = { chat: ChatSummary; user: UserSummary };

type State =
  | { status: "loading" }
  | { status: "error"; message: string }
  | { status: "ready"; entries: Entry[] };

// The chats with the other person's name and picture.
// A user that can't be loaded is skipped, the other chats still show.
async function fetchEntries(): Promise<Entry[]> {
  const chats = await getChats();
  const results = await Promise.allSettled(
    chats.map(async (chat) => ({ chat, user: await getUser(chat.userId) })),
  );
  return results.flatMap((r) => (r.status === "fulfilled" ? [r.value] : []));
}

export default function ChatsPage() {
  const router = useRouter();
  const { subscribe } = useRealtime();
  const [state, setState] = useState<State>({ status: "loading" });

  // The newest state, for the live handlers below.
  const stateRef = useRef(state);
  useEffect(() => {
    stateRef.current = state;
  }, [state]);

   // Open the page: load the chats.
  useEffect(() => {
    let active = true;
    async function load() {
      try {
        const entries = await fetchEntries();
        if (active) setState({ status: "ready", entries });
      } catch (err) {
        if (!active) return;
        if (err instanceof ApiError && err.status === 401) {
          router.push("/login");
          return;
        }
        setState({ status: "error", message: "Could not load your chats." });
      }
    }
    void load();
    // Leaving the page (it may stay alive in the background): forget what it
    // showed, so coming back never shows the old list first.
    return () => {
      active = false;
      setState({ status: "loading" });
    };
  }, [router]);

  // Load again for the live updates. A failure keeps what is on the screen.
  const reload = useCallback(async () => {
    try {
      setState({ status: "ready", entries: await fetchEntries() });
    } catch {
      // keep the list as it is
    }
  }, []);

  // Live: a new message moves its chat to the top, the unread badge follows.
  useEffect(() => {
    return subscribe({
      onMessage: (message) => {
        const current = stateRef.current;
        const known =
          current.status === "ready" &&
          current.entries.some((e) => e.chat.userId === message.senderId);
        // A brand new chat is not in the list yet: load the list again.
        if (!known) {
          void reload();
          return;
        }
        setState((prev) => {
          if (prev.status !== "ready") return prev;
          const index = prev.entries.findIndex(
            (e) => e.chat.userId === message.senderId,
          );
          if (index === -1) return prev;
          const entry = prev.entries[index];
          const updated: Entry = {
            ...entry,
            chat: {
              ...entry.chat,
              lastMessage: message.text,
              lastMessageAt: message.sentAt,
            },
          };
          return {
            status: "ready",
            entries: [updated, ...prev.entries.filter((_, i) => i !== index)],
          };
        });
      },
      onUnread: (change) => {
        setState((prev) =>
          prev.status !== "ready"
            ? prev
            : {
                status: "ready",
                entries: prev.entries.map((e) =>
                  e.chat.userId === change.userId
                    ? { ...e, chat: { ...e.chat, unreadCount: change.unreadCount } }
                    : e,
                ),
              },
        );
      },
      // The connection came back after a break: start from the server's data.
      onResync: () => void reload(),
    });
  }, [subscribe, reload]);

    if (state.status === "loading") {
    return (
      <Shell>
        <div role="status" className="space-y-3">
          <span className="sr-only">Loading your chats…</span>
          {[0, 1, 2].map((i) => (
            <div
              key={i}
              aria-hidden="true"
              className="flex h-[88px] items-center gap-3 rounded-2xl bg-card p-4 shadow-md motion-safe:animate-pulse"
            >
              <div className="size-10 shrink-0 rounded-full bg-soft-beige" />
              <div className="flex-1 space-y-2">
                <div className="h-4 w-1/3 rounded bg-soft-beige" />
                <div className="h-3 w-2/3 rounded bg-soft-beige" />
              </div>
            </div>
          ))}
        </div>
      </Shell>
    );
  }

  if (state.status === "error") {
    return (
      <Shell>
        <Notice tint="bg-soft-peach" icon={alertIcon} title="Something went wrong" alert>
          <p className="text-muted-foreground">{state.message}</p>
        </Notice>
      </Shell>
    );
  }

  if (state.entries.length === 0) {
    return (
      <Shell>
        <Notice tint="bg-powder-blue" icon={bubbleIcon} title="No chats yet">
          <p className="text-muted-foreground">
            When you are connected with someone, you can chat here.
          </p>
          <Link href="/recommendations" className={mainButton}>
            Find your match
          </Link>
        </Notice>
      </Shell>
    );
  }

  return (
    <Shell>
      <ul className="space-y-3">
        {state.entries.map(({ chat, user }) => {
          const unread = chat.unreadCount > 0;
          return (
            <li key={chat.userId}>
              <Link
                href={`/chat/${chat.userId}`}
                className="flex min-h-[72px] items-center gap-3 rounded-2xl bg-card p-4 shadow-md transition-colors hover:bg-soft-beige"
              >
                <Avatar name={user.name} pictureUrl={user.pictureUrl} size="sm" />
                <div className="min-w-0 flex-1">
                  <div className="flex items-baseline justify-between gap-2">
                    <span
                      className={`truncate ${unread ? "font-bold" : "font-semibold"}`}
                    >
                      {user.name}
                    </span>
                    <time
                      dateTime={chat.lastMessageAt}
                      className="shrink-0 text-xs text-muted-foreground"
                    >
                      {formatDateTime(chat.lastMessageAt)}
                    </time>
                  </div>
                  <p
                    className={`truncate text-sm ${
                      unread
                        ? "font-medium text-foreground"
                        : "text-muted-foreground"
                    }`}
                  >
                    {chat.lastMessage}
                  </p>
                </div>
                {unread && (
                  <span
                    className="flex h-6 min-w-6 shrink-0 items-center justify-center rounded-full bg-primary px-1.5 text-xs font-semibold text-primary-foreground"
                    aria-label={`${chat.unreadCount} unread messages`}
                  >
                    {chat.unreadCount}
                  </span>
                )}
              </Link>
            </li>
          );
        })}
      </ul>
    </Shell>
  );
}

// The main button of the mockup: deep green with a darker "pressable" edge.
const mainButton =
  "inline-flex h-12 items-center justify-center rounded-xl bg-primary px-6 font-semibold text-primary-foreground shadow-[0_4px_0_var(--color-deep-green-teal)] active:translate-y-0.5 active:shadow-[0_2px_0_var(--color-deep-green-teal)]";

const bubbleIcon = (
  <svg
    aria-hidden="true"
    width="20"
    height="20"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <path d="M4 5h16v11H9l-5 4z" />
  </svg>
);

const alertIcon = (
  <svg
    aria-hidden="true"
    width="20"
    height="20"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <circle cx="12" cy="12" r="9" />
    <path d="M12 8v5M12 16.5v.01" />
  </svg>
);

// A friendly card for empty and error states: small icon in a pastel square,
// a title and some text, like the "How it works" cards of the mockup.
function Notice({
  tint,
  icon,
  title,
  alert,
  children,
}: {
  tint: string;
  icon: ReactNode;
  title: string;
  alert?: boolean;
  children?: ReactNode;
}) {
  return (
    <div
      role={alert ? "alert" : undefined}
      className="flex flex-col items-start gap-3 rounded-2xl bg-card p-6 shadow-md"
    >
      <div
        className={`flex size-10 items-center justify-center rounded-[10px] text-foreground ${tint}`}
      >
        {icon}
      </div>
      <h2 className="text-lg font-semibold">{title}</h2>
      {children}
    </div>
  );
}

function Shell({ children }: { children: ReactNode }) {
  return (
    <main className="mx-auto w-full max-w-3xl space-y-6 p-4 sm:p-6">
      <div>
        <p className="font-kalam text-xl font-bold text-logo-frame">Say hello</p>
        <h1 className="text-3xl font-bold">
          Your <span className="font-kalam text-deep-green">chats</span>
        </h1>
      </div>
      {children}
    </main>
  );
}