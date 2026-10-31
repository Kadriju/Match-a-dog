// Rules for profile pictures, from issue #21 (backend).
// Keep them in sync with the backend and docs/api.md.

export const PICTURE_TYPES = ["image/jpeg", "image/png", "image/webp"] as const;
export const PICTURE_MAX_MB = 5;
export const PICTURE_MAX_BYTES = PICTURE_MAX_MB * 1024 * 1024;

// Returns a message for the screen, or null when the file is fine.
export function checkPicture(file: File): string | null {
  if (!(PICTURE_TYPES as readonly string[]).includes(file.type)) {
    return "Please choose a JPEG, PNG or WebP picture.";
  }
  if (file.size > PICTURE_MAX_BYTES) {
    return `This picture is too large. The maximum size is ${PICTURE_MAX_MB} MB.`;
  }
  return null;
}

// The backend sends only a path like "/pictures/12-3f9a.jpg".
// The picture lives on the backend, so we put its address in front.
// The fake backend (mocks) sends a full "data:" address, which stays as it is.
export function pictureSrc(pictureUrl: string): string {
  if (pictureUrl.startsWith("data:") || pictureUrl.startsWith("http")) {
    return pictureUrl;
  }
  return `${process.env.NEXT_PUBLIC_API_URL ?? ""}${pictureUrl}`;
}
