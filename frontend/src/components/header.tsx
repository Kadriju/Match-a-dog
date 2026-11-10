"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useAuth } from "@/components/auth-provider";
import { Button, buttonVariants } from "@/components/ui/button";
import { useRealtime } from "@/components/realtime-provider";

export function Header() {
  const { user, loading, logout } = useAuth();
  const router = useRouter();
  const { hasUnread } = useRealtime();

  async function handleLogout() {
    await logout();
    router.push("/login");
  }

  return (
    <header className="border-b bg-background">
      <div className="mx-auto flex w-full max-w-5xl items-center justify-between gap-4 px-4 py-3">
        <Link href="/" className="text-lg font-bold">
          Match-Me
        </Link>

        <nav className="flex flex-wrap items-center justify-end gap-2">
          {loading ? null : user ? (
            <>
              <span className="hidden text-sm sm:inline">{user.name}</span>
              <Link
              href="/recommendations"
                className={buttonVariants({ variant: "ghost" })}
              >
                Recommendations
              </Link>
              <Link
                href="/connections"
                className={buttonVariants({ variant: "ghost" })}
              >
                Connections
              </Link>
              <Link
                href="/chats"
                className={buttonVariants({ variant: "ghost" })}
              >
                Chats
                {hasUnread && (
                  <>
                    <span
                      className="ml-1 inline-block size-2 rounded-full bg-primary"
                      aria-hidden="true"
                    />
                    <span className="sr-only">(unread messages)</span>
                  </>
                )}
              </Link>
              <Link
                href="/profile"
                className={buttonVariants({ variant: "ghost" })}
              >
                My profile
              </Link>
              <Button variant="outline" onClick={handleLogout}>
                Log out
              </Button>
            </>
          ) : (
            <>
              <Link
                href="/login"
                className={buttonVariants({ variant: "ghost" })}
              >
                Log in
              </Link>
              <Link href="/register" className={buttonVariants()}>
                Register
              </Link>
            </>
          )}
        </nav>
      </div>
    </header>
  );
}