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

  return (
    <Shell>
      {/* The happy message after accepting. role="status" reads it out
          to screen readers. */}
      <div role="status">
        {matched && (
          <div className="space-y-3 rounded-xl border bg-card p-4 shadow-sm">
            <p className="text-lg font-semibold">
              A match made in heaven. Oh my dog! 🎉
            </p>
            <p>You can now chat with {matched.name}.</p>
            <div className="flex flex-wrap gap-2">
              <Link href={`/chat/${matched.id}`} className={buttonVariants()}>
                Open chat
              </Link>
              <Button variant="ghost" onClick={() => setMatched(null)}>
                Close
              </Button>
            </div>
          </div>
        )}
      </div>

      {problem && (
        <p className="text-sm text-destructive" role="alert">
          {problem}
        </p>
      )}

      <section className="space-y-3">
        <h2 className="text-xl font-semibold">Requests</h2>
        {state.requests.length === 0 ? (
          <p className="text-muted-foreground">
            No requests right now. When someone wants to connect with you, you
            will see it here.
          </p>
        ) : (
          <ul className="space-y-2">
            {state.requests.map((user) => (
              <li key={user.id}>
                <UserRow user={user}>
                  <Button
                    onClick={() => void handleAccept(user)}
                    disabled={busyId !== null}
                  >
                    Accept
                  </Button>
                  <Button
                    variant="outline"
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
        <h2 className="text-xl font-semibold">Your connections</h2>
        {state.connections.length === 0 ? (
          <div className="space-y-3">
            <p className="text-muted-foreground">
              No connections yet. Send a request to someone from your
              recommendations.
            </p>
            <Link
              href="/recommendations"
              className={buttonVariants({ variant: "outline" })}
            >
              See my recommendations
            </Link>
          </div>
        ) : (
          <ul className="space-y-2">
            {state.connections.map((user) =>
              confirmId === user.id ? (
                <li key={user.id}>
                  <UserRow user={user}>
                    <span className="text-sm">Disconnect from {user.name}?</span>
                    <Button
                      variant="destructive"
                      onClick={() => void handleDisconnect(user)}
                      disabled={busyId !== null}
                    >
                      Yes, disconnect
                    </Button>
                    <Button variant="ghost" onClick={() => setConfirmId(null)}>
                      Cancel
                    </Button>
                  </UserRow>
                </li>
              ) : (
                <li key={user.id}>
                  <UserRow user={user}>
                    <Link
                      href={`/chat/${user.id}`}
                      className={buttonVariants()}
                    >
                      Open chat
                    </Link>
                    <Button
                      variant="outline"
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

// One person: picture and name (links to the profile), buttons on the right.
// On a phone the buttons go under the name.
function UserRow({ user, children }: { user: UserSummary; children: ReactNode }) {
  return (
    <div className="flex flex-col gap-3 rounded-lg border p-3 sm:flex-row sm:items-center">
      <Link
        href={`/users/${user.id}`}
        className="flex min-w-0 flex-1 items-center gap-3 hover:underline"
      >
        <Avatar name={user.name} pictureUrl={user.pictureUrl} size="sm" />
        <span className="truncate font-semibold">{user.name}</span>
      </Link>
      <div className="flex flex-wrap items-center gap-2">{children}</div>
    </div>
  );
}

function Shell({ children }: { children: ReactNode }) {
  return (
    <main className="mx-auto max-w-3xl space-y-6 p-4 sm:p-6">
      <h1 className="text-2xl font-bold">Connections</h1>
      {children}
    </main>
  );
}