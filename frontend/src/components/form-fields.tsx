"use client";

import type { ReactNode } from "react";
import { label } from "@/types/values";

const inputClass =
  "w-full rounded-md border border-gray-300 bg-white px-3 py-2 text-base text-gray-900 focus:outline-none focus:ring-2 focus:ring-gray-400";

export function Section({ title, children }: { title: string; children: ReactNode }) {
  return (
    <section className="space-y-4 rounded-lg border border-gray-200 p-4 sm:p-6">
      <h2 className="text-lg font-semibold">{title}</h2>
      {children}
    </section>
  );
}

export function Field({ name, children }: { name: string; children: ReactNode }) {
  return (
    <div className="space-y-1">
      <label className="block text-sm font-medium">{name}</label>
      {children}
    </div>
  );
}

export function TextField({
  name, value, onChange, placeholder,
}: {
  name: string;
  value: string | null;
  onChange: (v: string | null) => void;
  placeholder?: string;
}) {
  return (
    <Field name={name}>
      <input
        className={inputClass}
        value={value ?? ""}
        placeholder={placeholder}
        onChange={(e) => onChange(e.target.value === "" ? null : e.target.value)}
      />
    </Field>
  );
}

export function NumberField({
  name, value, onChange,
}: {
  name: string;
  value: number | null;
  onChange: (v: number | null) => void;
}) {
  return (
    <Field name={name}>
      <input
        type="number"
        min={0}
        className={inputClass}
        value={value ?? ""}
        onChange={(e) => onChange(e.target.value === "" ? null : Number(e.target.value))}
      />
    </Field>
  );
}

export function TextAreaField({
  name, value, onChange,
}: {
  name: string;
  value: string | null;
  onChange: (v: string | null) => void;
}) {
  return (
    <Field name={name}>
      <textarea
        rows={4}
        className={inputClass}
        value={value ?? ""}
        onChange={(e) => onChange(e.target.value === "" ? null : e.target.value)}
      />
    </Field>
  );
}

// A drop-down list. `options` are the exact allowed values from values.ts.
export function SelectField<T extends string>({
  name, value, options, labels, onChange,
}: {
  name: string;
  value: T | null;
  options: readonly T[];
  labels?: Record<string, string>;
  onChange: (v: T | null) => void;
}) {
  return (
    <Field name={name}>
      <select
        className={inputClass}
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
  name, values, options, labels, onChange,
}: {
  name: string;
  values: T[];
  options: readonly T[];
  labels?: Record<string, string>;
  onChange: (v: T[]) => void;
}) {
  function toggle(o: T) {
    onChange(values.includes(o) ? values.filter((v) => v !== o) : [...values, o]);
  }
  return (
    <Field name={name}>
      <div className="grid grid-cols-1 gap-2 sm:grid-cols-3">
        {options.map((o) => (
          <label key={o} className="flex items-center gap-2 text-sm">
            <input type="checkbox" checked={values.includes(o)} onChange={() => toggle(o)} />
            {label(o, labels)}
          </label>
        ))}
      </div>
    </Field>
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
  return (
    <label className="flex items-center gap-2 text-sm font-medium">
      <input type="checkbox" checked={value === true} onChange={(e) => onChange(e.target.checked)} />
      {name}
    </label>
  );
}

export function SaveBar({
  saving, saved, error,
}: {
  saving: boolean;
  saved: boolean;
  error: string | null;
}) {
  return (
    <div className="flex flex-wrap items-center gap-3">
      <button
        type="submit"
        disabled={saving}
        className="rounded-md bg-gray-900 px-4 py-2 text-white disabled:opacity-50"
      >
        {saving ? "Saving…" : "Save"}
      </button>
      {saved && <span className="text-sm text-green-700">Saved ✓</span>}
      {error && <span className="text-sm text-red-700">{error}</span>}
    </div>
  );
}
