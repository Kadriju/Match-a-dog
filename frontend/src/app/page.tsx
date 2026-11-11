"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, type ReactNode } from "react";
import { useAuth } from "@/components/auth-provider";
import { LoginCard } from "@/components/login-card";
import { buttonVariants } from "@/components/ui/button";

// One "How it works" card: a coloured icon tile and a title.
function StepCard({
  title,
  tileClass,
  children,
}: {
  title: string;
  tileClass: string; // background colour of the icon tile
  children: ReactNode; // the icon drawing
}) {
  return (
    <li className="flex flex-col items-start gap-3 rounded-2xl bg-card p-4">
      <span
        className={"flex size-9 items-center justify-center rounded-lg " + tileClass}
      >
        <svg
          aria-hidden="true"
          width="20"
          height="20"
          viewBox="0 0 24 24"
          fill="none"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
        >
          {children}
        </svg>
      </span>
      <h3 className="text-base font-semibold">{title}</h3>
    </li>
  );
}

export default function Home() {
  const router = useRouter();
  const { user, loading } = useAuth();

  // A logged-in user goes straight on to their recommendations.
  useEffect(() => {
    if (user) {
      router.replace("/recommendations");
    }
  }, [user, router]);

  // Show nothing while we check the login, or while a logged-in user is sent on.
  if (loading || user) {
    return null;
  }

  return (
    <main className="mx-auto grid w-full max-w-6xl flex-1 content-center items-end gap-10 px-4 pb-10 pt-16 sm:px-6 sm:pt-28 lg:grid-cols-[1fr_400px]">
      <div className="flex min-w-0 flex-col gap-8">
        <div className="flex flex-col gap-5">
          <p className="flex items-center gap-2 font-kalam text-2xl font-bold text-logo-frame sm:text-[28px]">
            Find your forever friend
            <svg
              aria-hidden="true"
              width="46"
              height="30"
              viewBox="0 0 46 30"
              fill="none"
              strokeWidth="2.2"
              strokeLinecap="round"
              strokeLinejoin="round"
              className="stroke-logo-frame"
            >
              <path d="M15 26s-12-7.2-12-15.4A6.4 6.4 0 0 1 15 7.5a6.4 6.4 0 0 1 12 3.1C27 18.8 15 26 15 26z" />
              <path d="M31 26s-12-7.2-12-15.4A6.4 6.4 0 0 1 31 7.5a6.4 6.4 0 0 1 12 3.1C43 18.8 31 26 31 26z" />
            </svg>
          </p>

          <h1 className="text-3xl font-bold leading-tight sm:text-[40px]">
            <span className="inline-block">
              The <span className="font-kalam text-deep-green">right home</span> for
              every dog.
            </span>{" "}
            <span className="inline-block">
              The <span className="font-kalam text-dark-grape">right dog</span> for
              every home.
            </span>
          </h1>

          <p className="text-lg leading-relaxed">
            Looking for a dog, or a home for one?
            <br className="hidden sm:inline" /> Tell us what matters, and we&apos;ll
            bring the right two together.
          </p>

          <div className="flex flex-wrap gap-4 pt-1">
            <Link
              href="/register?role=adopter"
              className={buttonVariants({ variant: "main", size: "touch" })}
            >
              <svg
                aria-hidden="true"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                className="size-5"
              >
                <path d="M3 11l9-7 9 7" />
                <path d="M5 10v10h14V10" />
                <path d="M12 17s-3-1.8-3-3.6A1.6 1.6 0 0 1 12 12a1.6 1.6 0 0 1 3 1.4C15 15.2 12 17 12 17z" />
              </svg>
              I&apos;m looking for a dog
            </Link>
            <Link
              href="/register?role=dog"
              className={buttonVariants({ variant: "yellow", size: "touch" })}
            >
              <svg
                aria-hidden="true"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                className="size-5"
              >
                <circle cx="12" cy="15" r="4" />
                <circle cx="6" cy="9" r="2" />
                <circle cx="10" cy="5.5" r="2" />
                <circle cx="14" cy="5.5" r="2" />
                <circle cx="18" cy="9" r="2" />
              </svg>
              I&apos;m listing a dog
            </Link>
          </div>
        </div>

        <section className="flex flex-col gap-3">
          <h2 className="text-lg font-semibold">
            How it{" "}
            <span className="font-kalam text-[22px] text-dark-grape">works</span>
          </h2>
          <ol className="grid gap-3 sm:grid-cols-3">
            <StepCard title="1. Tell us about you" tileClass="bg-pastel-yellow">
              <path className="stroke-dark-brown" d="M4 20h4L19 9l-4-4L4 16z" />
              <path className="stroke-dark-brown" d="M13.5 6.5l4 4" />
            </StepCard>
            <StepCard title="2. See your matches" tileClass="bg-muted-coral">
              <path
                className="stroke-dark-grape"
                d="M12 20s-7-4.4-7-9.5A4 4 0 0 1 12 8a4 4 0 0 1 7 2.5C19 15.6 12 20 12 20z"
              />
            </StepCard>
            <StepCard title="3. Connect and chat" tileClass="bg-powder-blue">
              <path className="stroke-text-dark" d="M4 5h16v11H9l-5 4z" />
            </StepCard>
          </ol>
        </section>
      </div>

      <LoginCard />
    </main>
  );
}