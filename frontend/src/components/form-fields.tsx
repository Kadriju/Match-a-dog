"use client";

import { useId, type ReactNode } from "react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { label } from "@/types/values";

// Same look as the shadcn Input, for the <select> and <textarea> we use.
const controlClass =
  "w-full rounded-md border border-input bg-field px-3 py-2 text-sm shadow-xs outline-none focus-visible:border-ring focus-visible:ring-[3px] focus-visible:ring-ring/50";

export function Section({ title, children }: { title: string; children: ReactNode }) {
  return (
    <section className="space-y-4 rounded-xl border bg-card p-4 text-card-foreground shadow-sm sm:p-6">
      <h2 className="text-lg font-semibold">{title}</h2>
      {children}
    </section>
  );
}

export function Field({
  name, id, invalid, children,
}: {
  name: string;
  id: string;
  invalid?: boolean; // true = required and still empty
  children: ReactNode;
}) {
  return (
    <div className="relative space-y-2">
      <Label htmlFor={id}>{name}</Label>
      {invalid && (
        <span className="absolute right-0 top-0 text-sm leading-none text-destructive">
          Required
        </span>
      )}
      {children}
    </div>
  );
}

export function TextField({
  name, value, onChange, invalid,
}: {
  name: string;
  value: string | null;
  onChange: (v: string | null) => void;
  invalid?: boolean;
}) {
  const id = useId();
  return (
    <Field name={name} id={id} invalid={invalid}>
      <Input
        id={id}
        aria-invalid={invalid || undefined}
        value={value ?? ""}
        onChange={(e) => onChange(e.target.value === "" ? null : e.target.value)}
      />
    </Field>
  );
}

export function NumberField({
  name, value, onChange, hint, invalid,
}: {
  name: string;
  value: number | null;
  onChange: (v: number | null) => void;
  hint?: string; // small grey text on the label line, at the right
  invalid?: boolean;
}) {
  const id = useId();
  return (
    <Field name={name} id={id} invalid={invalid}>
      {hint && (
        <span className="absolute right-0 top-0 text-sm leading-none text-muted-foreground">
          {hint}
        </span>
      )}
      <Input
        id={id}
        type="number"
        min={0}
        step={1}
        aria-invalid={invalid || undefined}
        value={value ?? ""}
        onChange={(e) => onChange(e.target.value === "" ? null : Number(e.target.value))}
      />
    </Field>
  );
}

export function TextAreaField({
  name, value, onChange, invalid,
}: {
  name: string;
  value: string | null;
  onChange: (v: string | null) => void;
  invalid?: boolean;
}) {
  const id = useId();
  return (
    <Field name={name} id={id} invalid={invalid}>
      <textarea
        id={id}
        rows={4}
        aria-invalid={invalid || undefined}
        className={`${controlClass} ${invalid ? "border-destructive" : ""}`}
        value={value ?? ""}
        onChange={(e) => onChange(e.target.value === "" ? null : e.target.value)}
      />
    </Field>
  );
}

// A drop-down list. `options` are the exact allowed values from values.ts.
export function SelectField<T extends string>({
  name, value, options, labels, onChange, invalid,
}: {
  name: string;
  value: T | null;
  options: readonly T[];
  labels?: Record<string, string>;
  onChange: (v: T | null) => void;
  invalid?: boolean;
}) {
  const id = useId();
  return (
    <Field name={name} id={id} invalid={invalid}>
      <select
        id={id}
        aria-invalid={invalid || undefined}
        className={`${controlClass} ${invalid ? "border-destructive" : ""}`}
        value={value ?? ""}
        onChange={(e) => {
          const picked = options.find((o) => o === e.target.value);
          onChange(picked ?? null);
        }}
      >
        <option value="">Choose…</option>
        {options.map((o) => (
          <option key={o} value={o}>
            {label(o, labels)}
          </option>
        ))}
      </select>
    </Field>
  );
}

// Several tick boxes; the user may pick more than one.
export function CheckboxGroup<T extends string>({
  name, values, options, labels, onChange, invalid,
}: {
  name: string;
  values: T[];
  options: readonly T[];
  labels?: Record<string, string>;
  onChange: (v: T[]) => void;
  invalid?: boolean;
}) {
  function toggle(o: T) {
    onChange(values.includes(o) ? values.filter((v) => v !== o) : [...values, o]);
  }
  return (
        <fieldset className="relative space-y-2">
      <legend className={`text-sm font-medium ${invalid ? "text-destructive" : ""}`}>
        {name}
      </legend>
            {invalid && (
        <span className="absolute right-0 top-0 text-sm leading-none text-destructive">
          Required
        </span>
      )}
      <div className="grid grid-cols-1 gap-2 sm:grid-cols-3">
        {options.map((o) => (
          <label key={o} className="flex items-center gap-2 text-sm">
            <input
              type="checkbox"
              className="accent-primary"
              checked={values.includes(o)}
              onChange={() => toggle(o)}
            />
            {label(o, labels)}
          </label>
        ))}
      </div>
    </fieldset>
  );
}

// One single tick box (yes/no).
export function CheckboxField({
  name, value, onChange,
}: {
  name: string;
  value: boolean | null;
  onChange: (v: boolean) => void;
}) {
  const id = useId();
  return (
    <div className="flex items-center gap-2">
      <input
        id={id}
        type="checkbox"
        className="accent-primary"
        checked={value === true}
        onChange={(e) => onChange(e.target.checked)}
      />
      <Label htmlFor={id}>{name}</Label>
    </div>
  );
}

export function SaveBar({
  saving, error, children,
}: {
  saving: boolean;
  error: string | null;
  children?: ReactNode;
}) {
  return (
    <div className="space-y-3">
      <Button type="submit" disabled={saving}>
        {saving ? "Saving…" : "Save"}
      </Button>
            <div className="min-h-24">
        {error && (
          <p className="rounded-xl bg-card px-4 py-3 text-base text-destructive shadow-sm" role="alert">
            {error}
          </p>
        )}
      </div>
      <div role="status">{children}</div>
    </div>
  );
}
