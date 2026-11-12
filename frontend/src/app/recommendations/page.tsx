"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useState, type ReactNode } from "react";
import {
  RecommendationCard,
  type ConnectState,
} from "@/components/recommendation-card";
import { buttonVariants } from "@/components/ui/button";
import {
  ApiError,
  dismissUser,
  getMe,
  getRecommendationIds,
  getUser,
  getUserBio,
  sendConnectionRequest,
} from "@/lib/api";
import type { Bio } from "@/types/profile";
import type { Me } from "@/types/auth";
import type { UserSummary } from "@/types/user";
import { Notice, alertIcon, heartIcon } from "@/components/notice";

type Entry = { user: UserSummary; bio: Bio };

type State =
  | { status: "loading" }
  | { status: "error"; message: string }
  | { status: "incomplete" }
  | { status: "ready"; entries: Entry[]; role: Me["role"] };

// One recommended user = two calls, put together for one card.
async function loadEntry(id: number): Promise<Entry> {
  const [user, bio] = await Promise.all([getUser(id), getUserBio(id)]);
  return { user, bio };
}

export default function RecommendationsPage() {
  const router = useRouter();
  const [state, setState] = useState<State>({ status: "loading" });
  const [dismissing, setDismissing] = useState<number | null>(null);
  const [dismissError, setDismissError] = useState<string | null>(null);
  const [connectError, setConnectError] = useState<string | null>(null);
  // Connect button state per user id. Missing = "idle".
  const [connect, setConnect] = useState<Record<number, ConnectState>>({});

  useEffect(() => {
    let active = true;
    async function load() {
      try {
        // No recommendations until the profile is complete.
        const me = await getMe();
        if (!active) return;
        if (!me.profileComplete) {
          setState({ status: "incomplete" });
          return;
        }

        const ids = await getRecommendationIds();

        // A user that can't be loaded is skipped, the others still show.
        const results = await Promise.allSettled(ids.map(loadEntry));
        const entries = results.flatMap((r) =>
          r.status === "fulfilled" ? [r.value] : [],
        );
        if (active) setState({ status: "ready", entries, role: me.role });
      } catch (err) {
        if (!active) return;
        if (err instanceof ApiError && err.status === 401) {
          router.push("/login");
          return;
        }
        setState({
          status: "error",
          message: "Could not load your recommendations.",
        });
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

  async function handleDismiss(id: number) {
    setDismissing(id);
    setDismissError(null);
    try {
      await dismissUser(id);
      setState((s) =>
        s.status === "ready"
          ? { ...s, entries: s.entries.filter((e) => e.user.id !== id) }
          : s,
      );
    } catch (err) {
      setDismissError(
        err instanceof ApiError ? err.message : "Could not dismiss. Try again.",
      );
    } finally {
      setDismissing(null);
    }
  }

  async function handleConnect(id: number) {
    setConnect((c) => ({ ...c, [id]: "sending" }));
    setConnectError(null);
    try {
      await sendConnectionRequest(id);
      setConnect((c) => ({ ...c, [id]: "sent" }));
    } catch (err) {
      // 409 = a request already exists, so for the user it is "sent".
      if (err instanceof ApiError && err.status === 409) {
        setConnect((c) => ({ ...c, [id]: "sent" }));
        return;
      }
      setConnect((c) => ({ ...c, [id]: "idle" }));
      setConnectError(
        err instanceof ApiError
          ? err.message
          : "Could not send the request. Try again.",
      );
    }
  }

   if (state.status === "loading") {
    return (
      <Shell>
        <div role="status" className="space-y-5">
          <span className="sr-only">Loading your recommendations…</span>
          <CardSkeleton />
          <CardSkeleton />
        </div>
      </Shell>
    );
  }

  if (state.status === "error") {
    return (
      <Shell>
        <Notice
          alert
          tint="bg-soft-peach"
          icon={alertIcon}
          title="Something went wrong"
        >
          <p className="text-muted-foreground">{state.message}</p>
        </Notice>
      </Shell>
    );
  }

  if (state.status === "incomplete") {
    return (
      <Shell>
        <Notice
          tint="bg-pastel-yellow"
          icon={heartIcon}
          title="One more step"
        >
          <p className="text-muted-foreground">
            Complete your profile to see your recommendations.
          </p>
          <Link
            href="/profile"
            className={buttonVariants({ variant: "main", size: "touch" })}
          >
            Go to my profile
          </Link>
        </Notice>
      </Shell>
    );
  }

  if (state.entries.length === 0) {
    // Adopters look for dogs, dogs look for adopters.
    const others = state.role === "adopter" ? "dogs" : "people";
    return (
      <Shell>
        <Notice
          tint="bg-powder-blue"
          icon={heartIcon}
          title="No recommendations right now"
        >
          <p className="text-muted-foreground">
            {`Check back later, more ${others} join all the time.`}
          </p>
          <Link
            href="/connections"
            className={buttonVariants({ variant: "yellow", size: "touch" })}
          >
            See my connections
          </Link>
        </Notice>
      </Shell>
    );
  }

  return (
    <Shell>
          {dismissError && (
        <p
          className="rounded-xl bg-card p-3 text-sm text-destructive shadow-sm"
          role="alert"
        >
          {dismissError}
        </p>
      )}
      {connectError && (
        <p
          className="rounded-xl bg-card p-3 text-sm text-destructive shadow-sm"
          role="alert"
        >
          {connectError}
        </p>
      )}
      <ul className="space-y-5">
        {state.entries.map(({ user, bio }) => (
          <li key={user.id}>
            <RecommendationCard
              user={user}
              bio={bio}
              busy={dismissing === user.id}
              connectState={connect[user.id] ?? "idle"}
              onConnect={() => void handleConnect(user.id)}
              onDismiss={() => void handleDismiss(user.id)}
            />
          </li>
        ))}
      </ul>
    </Shell>
  );
}

function Shell({ children }: { children: ReactNode }) {
  return (
    <main className="mx-auto w-full max-w-3xl space-y-6 p-4 sm:p-6">
      <header>
        <p className="font-kalam text-xl font-bold text-logo-frame">
          Waiting for you
        </p>
        <h1 className="text-3xl font-bold">
          Your{" "}
          <span className="font-kalam text-deep-green">recommendations</span>
        </h1>
      </header>
      {children}
    </main>
  );
}

// A grey placeholder card shown while the recommendations load.
function CardSkeleton() {
  return (
    <div
      aria-hidden="true"
      className="flex animate-pulse flex-col gap-5 rounded-3xl bg-card p-5 shadow-lg sm:flex-row sm:items-center sm:p-6"
    >
      <div className="size-24 shrink-0 rounded-full bg-soft-beige" />
      <div className="flex-1 space-y-3">
        <div className="h-6 w-40 max-w-full rounded-md bg-soft-beige" />
        <div className="h-4 w-56 max-w-full rounded-md bg-soft-beige" />
        <div className="h-4 w-44 max-w-full rounded-md bg-soft-beige" />
      </div>
    </div>
  );
}