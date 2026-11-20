"use client";

import { useEffect, useState } from "react";
import { useRealtime } from "@/components/realtime-provider";
import { getOnlineStatus } from "@/lib/api";

// A small "Online" / "Offline" label with a coloured dot, kept up to date in real time.
export function OnlineStatus({ userId }: { userId: number }) {
  const { subscribe } = useRealtime();
  const [online, setOnline] = useState<boolean | null>(null);

  useEffect(() => {
    let active = true;

    function load() {
      getOnlineStatus(userId)
        .then((status) => {
          if (active) setOnline(status.online);
        })
        .catch(() => {});
    }
    load();

    const unsubscribe = subscribe({
      onOnline: (status) => {
        if (status.id === userId) setOnline(status.online);
      },
      // After a connection break, ask again: a change may have been missed.
      onResync: load,
    });

    return () => {
      active = false;
      unsubscribe();
    };
  }, [subscribe, userId]);

  // Nothing until the first answer, so it never shows a wrong status.
  if (online === null) return null;

  return (
    <span className="inline-flex items-center gap-1.5 text-sm text-muted-foreground">
      <span
        aria-hidden="true"
        className={`size-2.5 rounded-full ${online ? "bg-deep-green" : "bg-light-gray"}`}
      />
      {online ? "Online" : "Offline"}
    </span>
  );
}