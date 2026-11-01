"use client";

import { useRef, useState, type ChangeEvent } from "react";
import { useAuth } from "@/components/auth-provider";
import { Avatar } from "@/components/avatar";
import { Section } from "@/components/form-fields";
import { Button } from "@/components/ui/button";
import { ApiError, removePicture, uploadPicture } from "@/lib/api";
import { checkPicture, PICTURE_MAX_MB, PICTURE_TYPES } from "@/lib/picture";

// The backend says which field is wrong; show that text if there is one.
// 413 means the file is larger than the backend allows.
function pictureErrorText(err: unknown): string {
  if (err instanceof ApiError) {
    if (err.status === 413) {
      return `This picture is too large. The maximum size is ${PICTURE_MAX_MB} MB.`;
    }
    return err.fieldErrors?.file ?? err.message;
  }
  return "Could not update the picture. Try again.";
}

// Profile picture on the profile page: upload, change and remove.
export function PictureControl() {
  const { user, refresh } = useAuth();
  const fileInput = useRef<HTMLInputElement>(null);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [done, setDone] = useState<string | null>(null);

  const pictureUrl = user?.pictureUrl ?? null;

  async function onChoose(e: ChangeEvent<HTMLInputElement>) {
    const file = e.target.files?.[0];
    // Reset the input, so choosing the same file again still works.
    e.target.value = "";
    if (!file) return;

    setError(null);
    setDone(null);

    // Check type and size here first, so the message comes at once.
    const problem = checkPicture(file);
    if (problem) {
      setError(problem);
      return;
    }

    setBusy(true);
    try {
      await uploadPicture(file);
      await refresh(); // the new picture shows everywhere in the app
      setDone("Picture saved.");
    } catch (err) {
      setError(pictureErrorText(err));
    } finally {
      setBusy(false);
    }
  }

  async function onRemove() {
    setError(null);
    setDone(null);
    setBusy(true);
    try {
      await removePicture();
      await refresh();
      setDone("Picture removed.");
    } catch (err) {
      setError(pictureErrorText(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <Section title="Profile picture">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center">
        <Avatar name={user?.name ?? ""} pictureUrl={pictureUrl} />

        <div className="space-y-2">
          <div className="flex flex-wrap gap-2">
            <Button
              type="button"
              variant="outline"
              disabled={busy}
              onClick={() => fileInput.current?.click()}
            >
              {pictureUrl ? "Change picture" : "Upload picture"}
            </Button>
            {pictureUrl && (
              <Button
                type="button"
                variant="outline"
                disabled={busy}
                onClick={() => void onRemove()}
              >
                Remove picture
              </Button>
            )}
          </div>
          <p className="text-sm text-muted-foreground">
            JPEG, PNG or WebP, up to {PICTURE_MAX_MB} MB.
          </p>
          {busy && <p className="text-sm">Please wait…</p>}
          {error && (
            <p className="text-sm text-destructive" role="alert">
              {error}
            </p>
          )}
          {done && (
            <p className="text-sm" role="status">
              {done}
            </p>
          )}
        </div>
      </div>

      {/* The real file chooser is hidden; the buttons above open it. */}
      <input
        ref={fileInput}
        type="file"
        accept={PICTURE_TYPES.join(",")}
        className="hidden"
        onChange={(e) => void onChoose(e)}
      />
    </Section>
  );
}
