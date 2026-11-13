"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useState, type ReactNode } from "react";
import { Avatar } from "@/components/avatar";
import { Button, buttonVariants } from "@/components/ui/button";
import {
  ApiError,
  acceptRequest,
  disconnect,
  getConnectionIds,
  getIncomingRequestIds,
  getUser,
  rejectRequest,
} from "@/lib/api";
import type { UserSummary } from "@/types/user";
import { Notice, alertIcon, bubbleIcon, heartIcon } from "@/components/notice";

type State =
  | { status: "loading" }
  | { status: "error"; message: string }
  | { status: "ready"; requests: UserSummary[]; connections: UserSummary[] };

// Name and picture for each id. A user that can't be loaded is skipped.
async function loadUsers(ids: number[]): Promise<UserSummary[]> {
  const results = await Promise.allSettled(ids.map(getUser));
  return results.flatMap((r) => (r.status === "fulfilled" ? [r.value] : []));
}

export default function ConnectionsPage() {
  const router = useRouter();
  const [state, setState] = useState<State>({ status: "loading" });
  const [busyId, setBusyId] = useState<number | null>(null); // call running
  const [confirmId, setConfirmId] = useState<number | null>(null); // "Are you sure?"
  const [problem, setProblem] = useState<string | null>(null);
  const [matched, setMatched] = useState<UserSummary | null>(null); // just accepted

  useEffect(() => {
    let active = true;
    async function load() {
      try {
        const [requestIds, connectionIds] = await Promise.all([
          getIncomingRequestIds(),
          getConnectionIds(),
        ]);
        const [requests, connections] = await Promise.all([
          loadUsers(requestIds),
          loadUsers(connectionIds),
        ]);
        if (active) setState({ status: "ready", requests, connections });
      } catch (err) {
        if (!active) return;
        if (err instanceof ApiError && err.status === 401) {
          router.push("/login");
          return;
        }
        setState({
          status: "error",
          message: "Could not load your connections.",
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

  // Runs one call for one user and shows a message if it fails.
  async function run(user: UserSummary, call: () => Promise<void>) {
    setBusyId(user.id);
    setProblem(null);
    try {
      await call();
      return true;
    } catch (err) {
      setProblem(
        err instanceof ApiError ? err.message : "Something went wrong. Try again.",
      );
      return false;
    } finally {
      setBusyId(null);
    }
  }

  async function handleAccept(user: UserSummary) {
    if (!(await run(user, () => acceptRequest(user.id)))) return;
    // Move the user from the requests to the top of the connections.
    setState((s) =>
      s.status === "ready"
        ? {
            ...s,
            requests: s.requests.filter((u) => u.id !== user.id),
            connections: [user, ...s.connections],
          }
        : s,
    );
    setMatched(user);
  }

  async function handleReject(user: UserSummary) {
    if (!(await run(user, () => rejectRequest(user.id)))) return;
    setState((s) =>
      s.status === "ready"
        ? { ...s, requests: s.requests.filter((u) => u.id !== user.id) }
        : s,
    );
  }

  async function handleDisconnect(user: UserSummary) {
    setConfirmId(null);
    if (!(await run(user, () => disconnect(user.id)))) return;
    setState((s) =>
      s.status === "ready"
        ? { ...s, connections: s.connections.filter((u) => u.id !== user.id) }
        : s,
    );
    if (matched?.id === user.id) setMatched(null);
  }

    if (state.status === "loading") {
    return (
      <Shell>
        <div role="status" className="space-y-3">
          <span className="sr-only">Loading your connections…</span>
          <RowSkeleton />
          <RowSkeleton />
          <RowSkeleton />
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

  return (
    <Shell>
      {/* The happy message after accepting. role="status" reads it out
          to screen readers. */}
      <div role="status">
        {matched && (
          <div className="space-y-4 rounded-3xl bg-card p-6 shadow-lg">
            <div className="flex size-10 items-center justify-center rounded-[10px] bg-pastel-yellow text-foreground">
              {heartIcon}
            </div>
            <p className="text-xl font-bold">
              A match made in heaven. Oh my dog! 🎉
            </p>
            <p>You can now chat with {matched.name}.</p>
            <div className="grid grid-cols-2 gap-2 sm:flex">
              <Link
                href={`/chat/${matched.id}`}
                className={buttonVariants({ variant: "main", size: "touch" })}
              >
                Open chat
              </Link>
              <Button
                variant="yellow"
                size="touch"
                onClick={() => setMatched(null)}
              >
                Close
              </Button>
            </div>
          </div>
        )}
      </div>

      {problem && (
        <p
          className="rounded-xl bg-card p-3 text-sm text-destructive shadow-sm"
          role="alert"
        >
          {problem}
        </p>
      )}

      <section className="space-y-3">
        <h2 className="text-xl font-bold">Requests</h2>
        {state.requests.length === 0 ? (
          <Notice
            tint="bg-powder-blue"
            icon={bubbleIcon}
            title="No requests right now"
          >
            <p className="text-muted-foreground">
              When someone wants to connect with you, you will see it here.
            </p>
          </Notice>
        ) : (
          <ul className="space-y-3">
            {state.requests.map((user) => (
              <li key={user.id}>
                <UserRow user={user}>
                  <Button
                    variant="main"
                    size="touch"
                    className="w-full sm:w-auto"
                    onClick={() => void handleAccept(user)}
                    disabled={busyId !== null}
                  >
                    Accept
                  </Button>
                  <Button
                    variant="yellow"
                    size="touch"
                    className="w-full sm:w-auto"
                    onClick={() => void handleReject(user)}
                    disabled={busyId !== null}
                  >
                    Reject
                  </Button>
                </UserRow>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section className="space-y-3">
        <h2 className="text-xl font-bold">Your connections</h2>
        {state.connections.length === 0 ? (
          <Notice
            tint="bg-pastel-yellow"
            icon={heartIcon}
            title="No connections yet"
          >
            <p className="text-muted-foreground">
              Send a request to someone from your recommendations.
            </p>
            <Link
              href="/recommendations"
              className={buttonVariants({ variant: "yellow", size: "touch" })}
            >
              See my recommendations
            </Link>
          </Notice>
        ) : (
          <ul className="space-y-3">
            {state.connections.map((user) =>
              confirmId === user.id ? (
                <li key={user.id}>
                  <UserRow user={user}>
                    <span className="col-span-2 text-base font-medium sm:col-span-1">
                      Disconnect from {user.name}?
                    </span>
                    <Button
                      variant="destructive"
                      size="touch"
                      className="w-full sm:w-auto"
                      onClick={() => void handleDisconnect(user)}
                      disabled={busyId !== null}
                    >
                      Yes, disconnect
                    </Button>
                    <Button
                      variant="yellow"
                      size="touch"
                      className="w-full sm:w-auto"
                      onClick={() => setConfirmId(null)}
                    >
                      Cancel
                    </Button>
                  </UserRow>
                </li>
              ) : (
                <li key={user.id}>
                  <UserRow user={user}>
                    <Link
                      href={`/chat/${user.id}`}
                      className={buttonVariants({
                        variant: "main",
                        size: "touch",
                        className: "w-full sm:w-auto",
                      })}
                    >
                      Open chat
                    </Link>
                    <Button
                      variant="yellow"
                      size="touch"
                      className="w-full sm:w-auto"
                      onClick={() => setConfirmId(user.id)}
                      disabled={busyId !== null}
                    >
                      Disconnect
                    </Button>
                  </UserRow>
                </li>
              ),
            )}
          </ul>
        )}
      </section>
    </Shell>
  );
}

// One person: picture and name (links to the profile), buttons next to it.
// On a phone the buttons go under the name, side by side.
function UserRow({ user, children }: { user: UserSummary; children: ReactNode }) {
  return (
    <div className="flex flex-col gap-4 rounded-2xl bg-card p-4 shadow-md sm:flex-row sm:items-center">
      <Link
        href={`/users/${user.id}`}
        className="flex min-h-12 min-w-0 flex-1 items-center gap-3 hover:underline"
      >
        <Avatar name={user.name} pictureUrl={user.pictureUrl} size="sm" />
        <span className="truncate text-lg font-semibold">{user.name}</span>
      </Link>
      <div className="grid grid-cols-2 items-center gap-2 sm:flex">
        {children}
      </div>
    </div>
  );
}

// A grey placeholder row shown while the connections load.
function RowSkeleton() {
  return (
    <div
      aria-hidden="true"
      className="flex animate-pulse items-center gap-3 rounded-2xl bg-card p-4 shadow-md"
    >
      <div className="size-12 shrink-0 rounded-full bg-soft-beige" />
      <div className="h-5 w-32 rounded-md bg-soft-beige" />
    </div>
  );
}

function Shell({ children }: { children: ReactNode }) {
  return (
    <main className="mx-auto w-full max-w-3xl space-y-6 p-4 sm:p-6">
      <header>
        <p className="font-kalam text-xl font-bold text-logo-frame">
          Tail wags and hellos
        </p>
        <h1 className="text-3xl font-bold">
          Your <span className="font-kalam text-deep-green">connections</span>
        </h1>
      </header>
      {children}
    </main>
  );
}