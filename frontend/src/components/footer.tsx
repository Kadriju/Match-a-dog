// The footer of every page.

export function Footer() {
  return (
    <footer className="border-t border-text-dark/10">
      <p className="mx-auto max-w-6xl px-4 py-3 text-center text-sm">
        © 2026 Match Me · Made with love for dogs{" "}
        <svg
          aria-hidden="true"
          width="13"
          height="13"
          viewBox="0 0 24 24"
          className="inline fill-rosy-brown align-[-2px]"
        >
          <path d="M12 20s-7-4.4-7-9.5A4 4 0 0 1 12 8a4 4 0 0 1 7 2.5C19 15.6 12 20 12 20z" />
        </svg>
      </p>
    </footer>
  );
}