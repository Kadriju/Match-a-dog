import type { ReactNode } from "react";

export const bubbleIcon = (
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

export const heartIcon = (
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
    <path d="M12 20s-7-4.4-7-9.5A4 4 0 0 1 12 8a4 4 0 0 1 7 2.5C19 15.6 12 20 12 20z" />
  </svg>
);

export const alertIcon = (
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
export function Notice({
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