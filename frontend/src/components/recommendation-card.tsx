"use client";

import Link from "next/link";
import { Fragment } from "react";
import { Avatar } from "@/components/avatar";
import { Button } from "@/components/ui/button";
import type { Bio } from "@/types/profile";
import type { UserSummary } from "@/types/user";
import { EXPERIENCE_LABELS, label } from "@/types/values";

type Fact = { name: string; value: string };

// Stored value -> text for the screen, or null when nothing is filled in.
function text(
  value: string | null,
  map?: Record<string, string>,
): string | null {
  return value ? label(value, map) : null;
}

function ageText(age: number | null): string | null {
  if (age === null) return null;
  if (age === 0) return "Under 1 year";
  return age === 1 ? "1 year" : `${age} years`;
}

// The few bio points shown on the card. A dog is shown to adopters,
// an adopter is shown to dogs, so the two roles show different things.
function factsFor(bio: Bio): Fact[] {
  const rows: [string, string | null][] =
    bio.role === "dog"
      ? [
          ["Breed", bio.breed],
          ["Size", text(bio.size)],
          ["Age", ageText(bio.age)],
          ["Energy", text(bio.energyLevel)],
          ["Temperament", text(bio.temperament)],
        ]
      : [
          ["Living space", text(bio.livingSpace)],
          ["Yard", bio.hasYard ? "Yes" : "No"],
          ["Activity level", text(bio.activityLevel)],
          ["Experience", text(bio.experienceLevel, EXPERIENCE_LABELS)],
        ];

  return rows
    .filter((row): row is [string, string] => row[1] !== null)
    .map(([name, value]) => ({ name, value }));
}

// "sent" = the request was sent (or one already existed).
export type ConnectState = "idle" | "sending" | "sent";

type CardProps = {
  user: UserSummary;
  bio: Bio;
  busy: boolean; // true while the dismiss call is running
  connectState: ConnectState;
  onConnect: () => void;
  onDismiss: () => void;
};

export function RecommendationCard({
  user,
  bio,
  busy,
  connectState,
  onConnect,
  onDismiss,
}: CardProps) {
  const facts = factsFor(bio);

  return (
    <article className="flex flex-col gap-4 rounded-xl border bg-card p-4 text-card-foreground shadow-sm sm:flex-row sm:items-center">
      <Avatar name={user.name} pictureUrl={user.pictureUrl} />

      <div className="min-w-0 flex-1 space-y-2">
        <h2 className="text-lg font-semibold">{user.name}</h2>
        <dl className="grid grid-cols-[auto_1fr] gap-x-3 gap-y-1 text-sm">
          {facts.map((fact) => (
            <Fragment key={fact.name}>
              <dt className="text-muted-foreground">{fact.name}</dt>
              <dd>{fact.value}</dd>
            </Fragment>
          ))}
        </dl>
      </div>

      <div className="flex gap-2 sm:flex-col">
        <Button
          onClick={onConnect}
          disabled={busy || connectState !== "idle"}
        >
          {connectState === "sent"
            ? "Request sent"
            : connectState === "sending"
              ? "Sending…"
              : "Connect"}
        </Button>
        <Button variant="outline" onClick={onDismiss} disabled={busy}>
          Dismiss
        </Button>
        <Link
          href={`/users/${user.id}`}
          className="py-2 text-center text-sm font-medium underline"
        >
          View profile
        </Link>
      </div>
    </article>
  );
}