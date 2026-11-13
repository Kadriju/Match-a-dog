"use client";

// The login form of the start page, in a card with a photo on top.
// Works like the login page (app/login/page.tsx): same checks, same messages.

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState, type FormEvent } from "react";
import { useAuth } from "@/components/auth-provider";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { ApiError, login } from "@/lib/api";
import { EMAIL_REGEX } from "@/lib/validation";

export function LoginCard() {
  const router = useRouter();
  const { refresh } = useAuth();

  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [formError, setFormError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setFieldErrors({});
    setFormError("");

    const errors: Record<string, string> = {};
    if (!email.trim()) {
      errors.email = "Please enter your email";
    } else if (!EMAIL_REGEX.test(email.trim())) {
      errors.email = "Please enter a valid email address (e.g. name@example.com)";
    }
    if (!password) {
      errors.password = "Please enter your password";
    }
    if (Object.keys(errors).length > 0) {
      setFieldErrors(errors);
      return;
    }

    setSubmitting(true);
    try {
      await login({ email: email.trim(), password });
      await refresh();
      router.push("/recommendations");
    } catch (error) {
      if (error instanceof ApiError) {
        setFieldErrors(error.fieldErrors);
        if (Object.keys(error.fieldErrors).length === 0) {
          setFormError(error.message);
        }
      } else {
        setFormError("Could not reach the server. Please try again.");
      }
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="mx-auto w-full max-w-md overflow-hidden rounded-3xl bg-card text-card-foreground shadow-xl">
      {/* eslint-disable-next-line @next/next/no-img-element */}
      <img
        src="/dog-hug.webp"
        alt="A man hugging a happy golden retriever on a mountain top"
        className="h-40 w-full object-cover object-[55%_72%]"
      />
      <form onSubmit={handleSubmit} noValidate className="space-y-4 p-6 sm:p-7">
        <div className="space-y-1">
          <h2 className="flex items-center gap-2 text-2xl font-bold">
            Welcome back!
            <svg
              aria-hidden="true"
              width="22"
              height="22"
              viewBox="0 0 24 24"
              fill="none"
              strokeWidth="2"
              strokeLinecap="round"
              strokeLinejoin="round"
              className="stroke-muted-lavender"
            >
              <circle cx="12" cy="15" r="4" />
              <circle cx="6" cy="9" r="2" />
              <circle cx="10" cy="5.5" r="2" />
              <circle cx="14" cy="5.5" r="2" />
              <circle cx="18" cy="9" r="2" />
            </svg>
          </h2>
          <p className="text-sm text-muted-foreground">
            Log in to see your matches and chats.
          </p>
        </div>

        <div className="space-y-2">
          <Label htmlFor="start-email">Email</Label>
          <Input
            id="start-email"
            type="email"
            autoComplete="email"
            className="h-12"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            aria-invalid={!!fieldErrors.email}
          />
          {fieldErrors.email && (
            <p className="text-sm text-destructive">{fieldErrors.email}</p>
          )}
        </div>

        <div className="space-y-2">
          <Label htmlFor="start-password">Password</Label>
          <Input
            id="start-password"
            type="password"
            autoComplete="current-password"
            className="h-12"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            aria-invalid={!!fieldErrors.password}
          />
          {fieldErrors.password && (
            <p className="text-sm text-destructive">{fieldErrors.password}</p>
          )}
        </div>

        {formError && (
          <p className="text-sm text-destructive" role="alert">
            {formError}
          </p>
        )}

        <Button type="submit" variant="main" size="touch" className="w-full font-semibold" disabled={submitting}>
          {submitting ? "Logging in..." : "Log in"}
        </Button>

        <p className="text-sm">
          New here?{" "}
          <Link href="/register" className="font-semibold text-soft-dark-purple underline">
            Register to find your match
          </Link>
        </p>
      </form>
    </div>
  );
}