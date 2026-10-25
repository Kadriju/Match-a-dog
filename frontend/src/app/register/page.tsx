"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import type { FormEvent } from "react";
import { useAuth } from "@/components/auth-provider";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { ApiError, login, register } from "@/lib/api";
import { EMAIL_REGEX } from "@/lib/validation";
import type { Role } from "@/types/auth";

export default function RegisterPage() {
  const router = useRouter();
  const { refresh } = useAuth();

  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [role, setRole] = useState<Role>("adopter");
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [formError, setFormError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setFieldErrors({});
    setFormError("");

    const errors: Record<string, string> = {};

    // Name check
    if (!name.trim()) {
      errors.name =
        role === "dog" ? "Please enter your dog's name" : "Please enter your name";
    }

    // Email checks
    if (!email.trim()) {
      errors.email = "Please enter your email";
    } else if (!EMAIL_REGEX.test(email.trim())) {
      errors.email = "Please enter a valid email address (e.g. name@example.com)";
    }

    // Password check
    if (password.length < 8) {
      errors.password = "Password must be at least 8 characters";
    }

    if (Object.keys(errors).length > 0) {
      setFieldErrors(errors);
      return; // Stop here and show the errors
    }

    setSubmitting(true);
    try {
      await register({ name: name.trim(), email: email.trim(), password, role });
      await login({ email: email.trim(), password });
      await refresh();
      setName("");
      setEmail("");
      setPassword("");
      setRole("adopter");
      setFieldErrors({});
      router.push("/");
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
    <div className="mx-auto flex w-full max-w-md flex-1 flex-col justify-center px-4 py-8">
      <div className="rounded-xl border bg-card p-6 text-card-foreground shadow-sm">
        <h1 className="mb-6 text-2xl font-bold">Create your account</h1>

        <form onSubmit={handleSubmit} noValidate className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="name">
              {role === "dog" ? "Dog's name" : "Your name"}
            </Label>
            <Input
              id="name"
              autoComplete="name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              aria-invalid={!!fieldErrors.name}
            />
            {fieldErrors.name && (
              <p className="text-sm text-destructive">{fieldErrors.name}</p>
            )}
          </div>

          <div className="space-y-2">
            <Label htmlFor="email">Email</Label>
            <Input
              id="email"
              type="email"
              autoComplete="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              aria-invalid={!!fieldErrors.email}
            />
            {fieldErrors.email && (
              <p className="text-sm text-destructive">{fieldErrors.email}</p>
            )}
          </div>

          <div className="space-y-2">
            <Label htmlFor="password">Password</Label>
            <Input
              id="password"
              type="password"
              autoComplete="new-password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              aria-invalid={!!fieldErrors.password}
            />
            {fieldErrors.password && (
              <p className="text-sm text-destructive">{fieldErrors.password}</p>
            )}
          </div>

          <fieldset className="space-y-2">
            <legend className="text-sm font-medium">I am...</legend>
            <label className="flex items-center gap-2 text-sm">
              <input
                type="radio"
                name="role"
                value="adopter"
                checked={role === "adopter"}
                onChange={() => setRole("adopter")}
              />
              I&apos;m adopting
            </label>
            <label className="flex items-center gap-2 text-sm">
              <input
                type="radio"
                name="role"
                value="dog"
                checked={role === "dog"}
                onChange={() => setRole("dog")}
              />
              I&apos;m listing a dog
            </label>
            {fieldErrors.role && (
              <p className="text-sm text-destructive">{fieldErrors.role}</p>
            )}
          </fieldset>

          {formError && (
            <p className="text-sm text-destructive" role="alert">
              {formError}
            </p>
          )}

          <Button type="submit" className="w-full" disabled={submitting}>
            {submitting ? "Creating account..." : "Register"}
          </Button>
        </form>

        <p className="mt-4 text-sm">
          Already have an account?{" "}
          <Link href="/login" className="font-medium underline">
            Log in
          </Link>
        </p>
      </div>
    </div>
  );
}
