"use client";

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { Suspense, useEffect, useState } from "react";
import type { FormEvent } from "react";
import { useAuth } from "@/components/auth-provider";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { ApiError, login, register } from "@/lib/api";
import { EMAIL_REGEX } from "@/lib/validation";
import { ROLE_LABELS, ROLES, type Role } from "@/types/values";

// First role in the list is the one selected by default.
const DEFAULT_ROLE: Role = ROLES[0];

const NAME_LABELS: Record<Role, string> = {
  adopter: "Your name",
  dog: "Dog's name",
};

const NAME_ERRORS: Record<Role, string> = {
  adopter: "Please enter your name",
  dog: "Please enter your dog's name",
};

// The page waits inside <Suspense> while the address (?role=dog) is read.
export default function RegisterPage() {
  return (
    <Suspense>
      <RegisterForm />
    </Suspense>
  );
}

function RegisterForm() {
  const router = useRouter();
  const { refresh } = useAuth();

  const [name, setName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  // The start page buttons open /register?role=adopter or /register?role=dog.
  // The address is read on every render (not only once), so the form always
  // follows it. A role the user clicks themselves wins over the address.
  const roleInAddress = useSearchParams().get("role");
  let startRole: Role = DEFAULT_ROLE;
  if (roleInAddress === "adopter" || roleInAddress === "dog") {
    startRole = roleInAddress;
  }
  const [pickedRole, setRole] = useState<Role | null>(null);
  let role: Role = startRole;
  if (pickedRole !== null) {
    role = pickedRole;
  }
  useEffect(() => {
    return () => setRole(null);
  }, []);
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
      errors.name = NAME_ERRORS[role];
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
      setRole(DEFAULT_ROLE);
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
      <div className="rounded-3xl bg-card p-6 text-card-foreground shadow-xl sm:p-7">
        <p className="font-kalam text-xl font-bold text-logo-frame">Join the pack</p>
        <h1 className="mb-6 text-2xl font-bold">
          Create your <span className="font-kalam text-deep-green">account</span>
        </h1>

        <form onSubmit={handleSubmit} noValidate className="space-y-4">
          <div className="space-y-2">
            <Label htmlFor="name">{NAME_LABELS[role]}</Label>
            <Input
              id="name"
              autoComplete="name"
              className="h-12"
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
            <Label htmlFor="password">Password</Label>
            <Input
              id="password"
              type="password"
              autoComplete="new-password"
              className="h-12"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              aria-invalid={!!fieldErrors.password}
            />
            {fieldErrors.password && (
              <p className="text-sm text-destructive">{fieldErrors.password}</p>
            )}
          </div>

          <fieldset className="space-y-2">
            <legend className="mb-2 text-sm font-medium">I am...</legend>
            <div className="grid gap-2 sm:grid-cols-2">
              {ROLES.map((r) => (
                <label
                  key={r}
                  className={`flex min-h-12 cursor-pointer items-center gap-2 rounded-xl border px-4 text-sm font-medium transition-colors ${
                    role === r
                      ? "border-primary bg-pastel-yellow"
                      : "border-input bg-field hover:bg-soft-beige"
                  }`}
                >
                  <input
                    type="radio"
                    name="role"
                    value={r}
                    className="accent-primary"
                    checked={role === r}
                    onChange={() => setRole(r)}
                  />
                  {ROLE_LABELS[r]}
                </label>
              ))}
            </div>
            {fieldErrors.role && (
              <p className="text-sm text-destructive">{fieldErrors.role}</p>
            )}
          </fieldset>

          {formError && (
            <p className="text-sm text-destructive" role="alert">
              {formError}
            </p>
          )}

          <Button
            type="submit"
            variant="main"
            size="touch"
            className="w-full"
            disabled={submitting}
          >
            {submitting ? "Creating account..." : "Register"}
          </Button>
        </form>

        <p className="mt-4 text-sm">
          Already have an account?{" "}
          <Link href="/login" className="font-semibold text-soft-dark-purple underline">
            Log in
          </Link>
        </p>
      </div>
    </div>
  );
}