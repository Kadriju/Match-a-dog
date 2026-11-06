// Shows a time from the backend (ISO 8601, UTC) in the user's own time zone.
export function formatDateTime(iso: string): string {
  return new Date(iso).toLocaleString([], {
    dateStyle: "medium",
    timeStyle: "short",
  });
}