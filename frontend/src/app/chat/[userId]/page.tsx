"use client";

import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import {
    Suspense,
  useEffect,
  useRef,
  useState,
  type FormEvent,
  type ReactNode,
} from "react";
import { useAuth } from "@/components/auth-provider";
import { Avatar } from "@/components/avatar";
import { OnlineStatus } from "@/components/online-status";
import { Button, buttonVariants } from "@/components/ui/button";
import {
  ApiError, getMessages, getUser, markChatRead, sendMessage,
} from "@/lib/api";
import { formatDateTime } from "@/lib/format";
import type { ChatMessage } from "@/types/chat";
import type { UserSummary } from "@/types/user";
import { useRealtime } from "@/components/realtime-provider";


const MAX_LENGTH = 1000;

type State =
  | { status: "loading" }
  | { status: "error"; message: string }
  | { status: "ready"; partner: UserSummary };

// The page waits inside <Suspense> while the address part [userId] is read.
export default function ChatPage() {
  return (
    <Suspense
      fallback={
        <Shell>
          <p>Loading…</p>
        </Shell>
      }
    >
      <ChatView />
    </Suspense>
  );
}

function ChatView() {
  const router = useRouter();
  const { user: me } = useAuth();
  const { subscribe, sendTyping } = useRealtime();
  const params = useParams<{ userId: string }>();
  const userId = Number(params.userId);
  const validId = Number.isInteger(userId) && userId >= 1;

  const [state, setState] = useState<State>({ status: "loading" });
  const [messages, setMessages] = useState<ChatMessage[]>([]);
  const [hasMore, setHasMore] = useState(false);
  const [loadingOlder, setLoadingOlder] = useState(false);
  const [text, setText] = useState("");
  const [sending, setSending] = useState(false);
  const [problem, setProblem] = useState<string | null>(null);
  const bottomRef = useRef<HTMLDivElement>(null);
  const [partnerTyping, setPartnerTyping] = useState(false);
  const typingTimer = useRef<ReturnType<typeof setTimeout> | null>(null);
  const lastTypingSent = useRef(0);

  // Open the chat: the other user and the newest page of messages.
  useEffect(() => {
    if (!validId) return;
    let active = true;
    async function load() {
      try {
        const [partner, page] = await Promise.all([
          getUser(userId),
          getMessages(userId),
        ]);
        if (!active) return;
        setMessages(page.messages);
        setHasMore(page.hasMore);
        setState({ status: "ready", partner });
        // Opening the chat means the messages are read.
        void markChatRead(userId).catch(() => {});
      } catch (err) {
        if (!active) return;
        if (err instanceof ApiError && err.status === 401) {
          router.push("/login");
          return;
        }
        if (err instanceof ApiError && err.status === 404) {
          setState({
            status: "error",
            message:
              "This chat does not exist. You can only chat with people you are connected with.",
          });
          return;
        }
        setState({ status: "error", message: "Could not load the chat." });
      }
    }
    void load();
    // Leaving the chat (it may stay alive in the background): forget what it
    // showed, so coming back never shows the old messages first.
    return () => {
      active = false;
      setState({ status: "loading" });
      setMessages([]);
      setHasMore(false);
    };
  }, [userId, validId, router]);

  // Scroll down when the newest message changes (opening the chat, sending).
  // Loading older messages does not change it, so the page does not jump.
  const lastId =
    messages.length > 0 ? messages[messages.length - 1].id : null;
  useEffect(() => {
    bottomRef.current?.scrollIntoView({ block: "end" });
  }, [lastId]);
    // Live: a new message from the other user appears at once.
  useEffect(() => {
    if (!validId) return;
    const unsubscribe = subscribe({
      onMessage: (message) => {
        // A message from somebody else belongs to another chat.
        if (message.senderId !== userId) return;
        // They sent the message, so they are not typing any more.
        setPartnerTyping(false);
        setMessages((prev) =>
          prev.some((m) => m.id === message.id) ? prev : [...prev, message],
        );
        // The chat is open, so the new message is read right away.
        void markChatRead(userId).catch(() => {});
      },
      // The other user is typing: show it, and hide it after 3 quiet seconds.
      onTyping: (fromId) => {
        if (fromId !== userId) return;
        setPartnerTyping(true);
        if (typingTimer.current) clearTimeout(typingTimer.current);
        typingTimer.current = setTimeout(() => setPartnerTyping(false), 4000);
      },
      // The connection came back after a break: fetch what we may have missed.
      onResync: () => {
        getMessages(userId)
          .then((page) => {
            setMessages((prev) => {
              const known = new Set(prev.map((m) => m.id));
              return [
                ...prev,
                ...page.messages.filter((m) => !known.has(m.id)),
              ].sort((a, b) => a.id - b.id);
            });
          })
          .catch(() => {});
        void markChatRead(userId).catch(() => {});
      },
    });
    // Leaving the chat (it may stay alive in the background): forget the typing text.
    return () => {
      unsubscribe();
      if (typingTimer.current) clearTimeout(typingTimer.current);
      setPartnerTyping(false);
    };
  }, [subscribe, userId, validId]);

  async function handleLoadOlder() {
    if (messages.length === 0) return;
    setLoadingOlder(true);
    setProblem(null);
    try {
      // "before" = id of the oldest message we have: no gaps, no duplicates.
      const page = await getMessages(userId, messages[0].id);
      setMessages((prev) => {
        const known = new Set(prev.map((m) => m.id));
        return [...page.messages.filter((m) => !known.has(m.id)), ...prev];
      });
      setHasMore(page.hasMore);
    } catch {
      setProblem("Could not load older messages. Try again.");
    } finally {
      setLoadingOlder(false);
    }
  }

    // At most one "typing" event every 2 seconds, and none for an empty box.
  function notifyTyping(value: string) {
    if (value.trim() === "") return;
    const now = Date.now();
    if (now - lastTypingSent.current < 2000) return;
    lastTypingSent.current = now;
    sendTyping(userId);
  }

  async function handleSend(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const trimmed = text.trim();
    if (!trimmed || sending) return;
    setSending(true);
    setProblem(null);
    try {
      const message = await sendMessage(userId, trimmed);
      setMessages((prev) => [...prev, message]);
      setText("");
    } catch (err) {
      setProblem(
        err instanceof ApiError
          ? err.message
          : "Could not send the message. Try again.",
      );
    } finally {
      setSending(false);
    }
  }

  if (!validId) {
    return (
      <Shell>
        <p>This chat does not exist.</p>
      </Shell>
    );
  }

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
       <Link
       href="/chats"
       className={buttonVariants({ variant: "yellow", size: "touch" })}
       >
        Back to my chats
        </Link>
      </Shell>
    );
  }

  const { partner } = state;

  return (
    <Shell>
      <div className="flex items-center gap-3">
        <Link href="/chats" className={buttonVariants({ variant: "ghost" })}>
          ← Chats
        </Link>
        <Avatar name={partner.name} pictureUrl={partner.pictureUrl} size="sm" />
        <div className="min-w-0">
          <h1 className="truncate text-xl font-bold">{partner.name}</h1>
          <OnlineStatus userId={partner.id} />
        </div>
      </div>

   {hasMore && (
  <Button
    variant="yellow"
    size="touch"
    className="self-center"
    onClick={() => void handleLoadOlder()}
    disabled={loadingOlder}
  >
    {loadingOlder ? "Loading…" : "Load older messages"}
  </Button>
)}

      {messages.length === 0 ? (
        <p>No messages yet. Say hello!</p>
      ) : (
        <ul className="flex-1 space-y-3">
          {messages.map((m) => {
            const mine = m.senderId === me?.id;
            return (
              <li
                key={m.id}
                className={`flex flex-col ${mine ? "items-end" : "items-start"}`}
              >
                <p
               className={`max-w-[80%] whitespace-pre-wrap [overflow-wrap:anywhere] rounded-2xl px-4 py-2.5 text-base shadow-sm ${
                mine ? "rounded-br-md bg-primary text-primary-foreground" 
                : "rounded-bl-md bg-card text-card-foreground"
              }`}
                >
                  {m.text}
                </p>
                <time
                  dateTime={m.sentAt}
                  className="mt-1 text-xs text-foreground"
                >
                  {formatDateTime(m.sentAt)}
                </time>
              </li>
            );
          })}
        </ul>
      )}

      <p className="min-h-6 text-sm text-foreground" role="status" aria-live="polite">
        {partnerTyping ? `${partner.name} is typing…` : ""}
      </p>

      {problem && (
        <p className="text-sm text-destructive" role="alert">
          {problem}
        </p>
      )}

      <form
        onSubmit={(event) => void handleSend(event)}
        className="sticky bottom-3 flex gap-2 rounded-2xl bg-card p-3 shadow-lg"
      >
        <input
          value={text}
                   onChange={(event) => {
            setText(event.target.value);
            notifyTyping(event.target.value);
          }}
          maxLength={MAX_LENGTH}
          aria-label="Message"
          placeholder="Write a message…"
          className="min-w-0 flex-1 rounded-md border bg-background px-3 py-2 text-sm"
        />
        <Button
        type="submit"
        variant="main"
        size="touch"
        disabled={sending || text.trim() === ""}
        >
          Send
          </Button>
      </form>
      
       <div ref={bottomRef} />
    </Shell>
  );
}

function Shell({ children }: { children: ReactNode }) {
  return (
    <main className="mx-auto flex w-full min-w-0 max-w-3xl flex-1 flex-col gap-4 p-4 sm:p-6">
      {children}
    </main>
  );
}