"use client";

import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import { Suspense, useEffect, useState, type ReactNode } from "react";
import { Notice, alertIcon, heartIcon } from "@/components/notice";
import { useAuth } from "@/components/auth-provider";
import { Avatar } from "@/components/avatar";
import { OnlineStatus } from "@/components/online-status";
import { Button, buttonVariants } from "@/components/ui/button";
import {
  ApiError,
  getConnectionIds,
  getIncomingRequestIds,
  getUser,
  getUserBio,
  getUserProfile,
  sendConnectionRequest,
} from "@/lib/api";
import { bioFacts } from "@/lib/bio-facts";
import type { Bio, Profile } from "@/types/profile";
import type { UserSummary } from "@/types/user";

// How the logged-in user is linked to this profile.
// "other" = recommended, or a request we sent ourselves (the backend has no
// list of sent requests, so Connect answers 409 then and we show "Request sent").
type Relation = "connected" | "incoming" | "other";

type State =
  | { status: "loading" }
  | { status: "notFound" }
  | { status: "error" }
  | {
      status: "ready";
      user: UserSummary;
      profile: Profile;
      bio: Bio;
      relation: Relation;
    };

type ConnectState = "idle" | "sending" | "sent";

// The text on the Connect button.
function connectText(connect: ConnectState): string {
  if (connect === "sent") return "Request sent";
  if (connect === "sending") return "Sending…";
  return "Connect";
}

// The page waits inside <Suspense> while the address part [userId] is read.
export default function UserProfilePage() {
  return (
    <Suspense
      fallback={
        <Shell>
          <LoadingView />
        </Shell>
      }
    >
      <ProfileView />
    </Suspense>
  );
}

function ProfileView() {
  const router = useRouter();
  const { user: me } = useAuth();
  const params = useParams<{ userId: string }>();
  const userId = Number(params.userId);
  const validId = Number.isInteger(userId) && userId >= 1;

  const [state, setState] = useState<State>({ status: "loading" });
  const [connect, setConnect] = useState<ConnectState>("idle");
  const [problem, setProblem] = useState<string | null>(null);

  // Your own profile has its own page.
  useEffect(() => {
    if (me && me.id === userId) router.replace("/profile");
  }, [me, userId, router]);

  useEffect(() => {
    if (!validId) return;
    async function load() {
      try {
        // The backend answers 404 for a hidden profile, the same as for an
        // unknown one, so both show the "not found" view below.
        const [user, profile, bio, connectionIds, requestIds] =
          await Promise.all([
            getUser(userId),
            getUserProfile(userId),
            getUserBio(userId),
            getConnectionIds(),
            getIncomingRequestIds(),
          ]);

        let relation: Relation = "other";
        if (connectionIds.includes(userId)) {
          relation = "connected";
        } else if (requestIds.includes(userId)) {
          relation = "incoming";
        }

        setState({ status: "ready", user, profile, bio, relation });
      } catch (err) {
        if (err instanceof ApiError && err.status === 401) {
          router.push("/login");
          return;
        }
        if (err instanceof ApiError && err.status === 404) {
          setState({ status: "notFound" });
          return;
        }
        setState({ status: "error" });
      }
    }
    void load();

    // Runs when the user leaves this page or opens another profile.
    // Next.js keeps visited pages alive (cacheComponents), so without this the
    // old profile would show first on the next visit. Reset to "Loading…".
    return () => {
      setState({ status: "loading" });
      setConnect("idle");
      setProblem(null);
    };
  }, [userId, validId, router]);

  async function handleConnect() {
    setConnect("sending");
    setProblem(null);
    try {
      await sendConnectionRequest(userId);
      setConnect("sent");
    } catch (err) {
      // 409 = a request already exists, so for the user it is "sent".
      if (err instanceof ApiError && err.status === 409) {
        setConnect("sent");
        return;
      }
      setConnect("idle");
      if (err instanceof ApiError) {
        setProblem(err.message);
      } else {
        setProblem("Could not send the request. Try again.");
      }
    }
  }

   if (!validId || state.status === "notFound") {
    return (
      <Shell>
        <h1 className="sr-only">Profile not found</h1>
        <Notice
          tint="bg-powder-blue"
          icon={heartIcon}
          title="Profile not found"
        >
          <p className="text-muted-foreground">
            This profile doesn&apos;t exist or isn&apos;t available to you.
          </p>
          <Link
            href="/recommendations"
            className={buttonVariants({ variant: "yellow", size: "touch" })}
          >
            Back to my recommendations
          </Link>
        </Notice>
      </Shell>
    );
  }

  if (state.status === "loading") {
    return (
      <Shell>
        <LoadingView />
      </Shell>
    );
  }

  if (state.status === "error") {
    return (
      <Shell>
        <h1 className="sr-only">Profile</h1>
        <Notice
          alert
          tint="bg-soft-peach"
          icon={alertIcon}
          title="Something went wrong"
        >
          <p className="text-muted-foreground">Could not load this profile.</p>
          <Link
            href="/recommendations"
            className={buttonVariants({ variant: "yellow", size: "touch" })}
          >
            Back to my recommendations
          </Link>
        </Notice>
      </Shell>
    );
  }

  const { user, profile, bio, relation } = state;
  const place = [profile.city, profile.country].filter(Boolean).join(", ");

  return (
    <Shell>
      {/* Goes back to where the user came from: recommendations, connections or a chat. */}
      <Button
        variant="ghost"
        className="h-12 self-start px-3 text-base"
        onClick={() => router.back()}
      >
        ← Back
      </Button>

      <div className="flex flex-col gap-4 rounded-3xl bg-card p-5 text-card-foreground shadow-lg sm:flex-row sm:items-center sm:p-6">
        <Avatar name={user.name} pictureUrl={user.pictureUrl} />
        <div className="min-w-0 flex-1">
          <h1 className="text-2xl font-bold">{user.name}</h1>
          {place && <p className="text-muted-foreground">{place}</p>}
          <OnlineStatus userId={user.id} />
        </div>

        <div className="flex flex-col gap-2 sm:w-44">
          {relation === "connected" && (
            <Link
              href={`/chat/${user.id}`}
              className={buttonVariants({
                variant: "main",
                size: "touch",
                className: "w-full",
              })}
            >
              Open chat
            </Link>
          )}
          {relation === "incoming" && (
            <Link
              href="/connections"
              className={buttonVariants({
                variant: "main",
                size: "touch",
                className: "w-full",
              })}
            >
              Answer request
            </Link>
          )}
          {relation === "other" && (
            <Button
              variant="main"
              size="touch"
              className="w-full"
              onClick={() => void handleConnect()}
              disabled={connect !== "idle"}
            >
              {connectText(connect)}
            </Button>
          )}
        </div>
      </div>

      {relation === "incoming" && (
        <p className="rounded-xl bg-card p-3 shadow-sm">
          {user.name} wants to connect with you.
        </p>
      )}

      {problem && (
        <p
          className="rounded-xl bg-card px-4 py-3 text-base text-destructive shadow-sm"
          role="alert"
        >
          {problem}
        </p>
      )}

      <section className="space-y-3 rounded-3xl bg-card p-5 text-card-foreground shadow-lg sm:p-6">
        <h2 className="text-xl font-bold">About me</h2>
        <p className="whitespace-pre-line">
          {profile.aboutMe || "Nothing written yet."}
        </p>
      </section>

      {bioFacts(bio).map((group) => (
        <section
          key={group.title}
          className="space-y-3 rounded-3xl bg-card p-5 text-card-foreground shadow-lg sm:p-6"
        >
          <h2 className="text-xl font-bold">{group.title}</h2>
          <dl className="divide-y divide-text-dark/10">
            {group.facts.map((fact) => (
              <div
                key={fact.name}
                className="flex items-baseline justify-between gap-4 py-2.5"
              >
                <dt className="max-w-[55%] text-muted-foreground">
                  {fact.name}
                </dt>
                <dd className="min-w-0 text-right font-semibold">
                  {fact.value}
                </dd>
              </div>
            ))}
          </dl>
        </section>
      ))}
    </Shell>
  );
}

// A grey placeholder shown while the profile loads.
function LoadingView() {
  return (
    <div role="status" className="space-y-5">
      <span className="sr-only">Loading the profile…</span>
      <div
        aria-hidden="true"
        className="flex animate-pulse items-center gap-4 rounded-3xl bg-card p-5 shadow-lg"
      >
        <div className="size-20 shrink-0 rounded-full bg-soft-beige" />
        <div className="space-y-3">
          <div className="h-6 w-40 max-w-full rounded-md bg-soft-beige" />
          <div className="h-4 w-24 rounded-md bg-soft-beige" />
        </div>
      </div>
      <div
        aria-hidden="true"
        className="h-40 animate-pulse rounded-3xl bg-card shadow-lg"
      />
    </div>
  );
}

function Shell({ children }: { children: ReactNode }) {
  return (
    <main className="mx-auto flex w-full min-w-0 max-w-3xl flex-1 flex-col gap-5 p-4 sm:p-6">
      {children}
    </main>
  );
}