"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { Suspense, useState } from "react";
import { useAuth } from "@/components/auth-provider";
import { PawTrail } from "@/components/paw-trail";
import { useRealtime } from "@/components/realtime-provider";
import { Button, buttonVariants } from "@/components/ui/button";

const LINKS = [
  { href: "/recommendations", label: "Recommendations" },
  { href: "/connections", label: "Connections" },
  { href: "/chats", label: "Chats" },
  { href: "/profile", label: "My profile" },
];

const HEADER_CLASS = "relative z-20 border-b border-text-dark/10 bg-muted-teal/25";

function UnreadDot() {
  return (
    <>
      <span
        className="ml-1 inline-block size-2 rounded-full bg-primary"
        aria-hidden="true"
      />
      <span className="sr-only">(unread messages)</span>
    </>
  );
}

export function Header() {
  return (
    <Suspense fallback={<header className={HEADER_CLASS + " h-16 sm:h-[72px]"} />}>
      <HeaderContent />
    </Suspense>
  );
}

function StickerLogo() {
  return (
    <Link
      href="/"
      title="Back to the start page"
      className="relative block h-full w-24 shrink-0 transition-transform hover:scale-105 sm:w-[170px]"
    >
      <span
        aria-hidden="true"
        className="pointer-events-none absolute -left-[7px] top-[7px] h-[105px] w-[121px] -rotate-[8deg] rounded-[42%_58%_45%_55%/55%_45%_55%_45%] bg-muted-coral/55 sm:-left-3 sm:top-3 sm:h-[186px] sm:w-[214px]"
      />
      <span
        aria-hidden="true"
        className="pointer-events-none absolute -left-3 top-0 h-[105px] w-[121px] rounded-[58%_42%_55%_45%/50%_60%_40%_50%] bg-warm-white shadow-xl sm:-left-[22px] sm:h-[186px] sm:w-[214px]"
      />
      {/* eslint-disable-next-line @next/next/no-img-element */}
      <img
        src="/match-me-logo.svg"
        alt="Match Me home"
        className="absolute left-0 top-2 size-24 drop-shadow-lg sm:size-[170px]"
      />
    </Link>
  );
}

function HeaderContent() {
  const { user, loading, logout } = useAuth();
  const router = useRouter();
  const pathname = usePathname();
  const { hasUnread } = useRealtime();
  const [menuOpen, setMenuOpen] = useState(false);

  const loggedIn = !loading && user !== null;
  const loggedOut = !loading && user === null;
  const startPage = pathname === "/";

  function desktopLinkClass(href: string) {
    if (pathname === href) {
      return buttonVariants({ variant: "ghost", className: "h-10 bg-warm-white/70" });
    }
    return buttonVariants({ variant: "ghost", className: "h-10" });
  }

  function menuLinkClass(href: string) {
    if (pathname === href) {
      return buttonVariants({
        variant: "ghost",
        className: "h-12 w-full justify-start bg-muted text-base",
      });
    }
    return buttonVariants({
      variant: "ghost",
      className: "h-12 w-full justify-start text-base",
    });
  }

  function toggleMenu() {
    setMenuOpen(!menuOpen);
  }

  function closeMenu() {
    setMenuOpen(false);
  }

  async function handleLogout() {
    setMenuOpen(false);
    await logout();
    router.push("/login");
  }

  return (
    <>
      <header className={HEADER_CLASS}>
        <div className="mx-auto flex h-16 w-full max-w-6xl items-center justify-between gap-4 px-4 sm:h-[72px] sm:px-6">
          <div className="flex h-full items-center gap-4">
            <StickerLogo />
            <span className="hidden -rotate-3 whitespace-nowrap rounded-full bg-muted-coral px-4 py-0.5 font-kalam text-xl shadow-[0_3px_0_var(--color-rosy-brown)] md:ml-12 md:inline-block">
              Love at first sniff
            </span>
          </div>

          {loggedOut && (
            <div className="hidden min-w-0 flex-1 justify-center lg:flex">
              <PawTrail />
            </div>
          )}

          <nav aria-label="Main" className="flex min-w-0 items-center gap-2">
            {loggedIn && (
              <>
                <span className="min-w-0 max-w-24 truncate font-kalam text-base font-bold text-dark-brown sm:max-w-40 lg:mr-2">
                  Hi {user?.name}!
                </span>
                <div className="hidden items-center gap-1 lg:flex">
                  {LINKS.map((link) => (
                    <Link key={link.href} href={link.href} className={desktopLinkClass(link.href)}>
                      {link.label}
                      {link.href === "/chats" && hasUnread && <UnreadDot />}
                    </Link>
                  ))}
                  <Button variant="outline" className="h-10" onClick={handleLogout}>
                    Log out
                  </Button>
                </div>

                <Button
                  variant="outline"
                  className="h-11 px-4 lg:hidden"
                  aria-expanded={menuOpen}
                  aria-controls="phone-menu"
                  onClick={toggleMenu}
                >
                  {menuOpen ? "Close" : "Menu"}
                  {hasUnread && <UnreadDot />}
                </Button>
              </>
            )}

            {loggedOut && (
              <>
                {!startPage && (
                  <Link
                    href="/"
                    className={buttonVariants({ variant: "ghost", className: "h-11" })}
                  >
                    Home
                  </Link>
                )}
                <Link
                  href="/login"
                  className={buttonVariants({ variant: "ghost", className: "h-11" })}
                >
                  Log in
                </Link>
                <Link
                  href="/register"
                  className={buttonVariants({ variant: "main", className: "h-11 px-4" })}
                >
                  Register
                </Link>
              </>
            )}
          </nav>
        </div>

        {loggedIn && menuOpen && (
          <nav
            id="phone-menu"
            aria-label="Main"
            className="absolute inset-x-0 top-full border-b border-text-dark/10 bg-warm-white shadow-lg lg:hidden"
          >
            <ul className="mx-auto flex max-w-6xl flex-col gap-1 p-3">
              {LINKS.map((link) => (
                <li key={link.href}>
                  <Link href={link.href} onClick={closeMenu} className={menuLinkClass(link.href)}>
                    {link.label}
                    {link.href === "/chats" && hasUnread && <UnreadDot />}
                  </Link>
                </li>
              ))}
              <li>
                <Button variant="outline" className="h-12 w-full text-base" onClick={handleLogout}>
                  Log out
                </Button>
              </li>
            </ul>
          </nav>
        )}
      </header>

      {!startPage && <div aria-hidden="true" className="h-12 sm:h-32" />}
    </>
  );
}