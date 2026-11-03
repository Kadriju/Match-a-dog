// A round profile picture, or a 👤 placeholder when the user has none.

import { pictureSrc } from "@/lib/picture";

type AvatarProps = {
  name: string;
  pictureUrl: string | null;
  size?: "sm" | "md";
};

const SIZES = {
    sm: { box: "size: 10", emoji: "text-lg" },
    md: { box: "size-20", emoji: "text-3xl" },
}

export function Avatar({ name, pictureUrl, size = "md" }: AvatarProps) {
  const { box, emoji } = SIZES[size];
  if (pictureUrl) {
    return (
      // eslint-disable-next-line @next/next/no-img-element
      <img
        src={pictureSrc(pictureUrl)}
        alt={`Photo of ${name}`}
        className={`${box} shrink-0 rounded-full object-cover`}
      />
    );
  }
  return (
    <div
      role="img"
      aria-label={`${name} has no photo yet`}
      className={`flex ${box} shrink-0 items-center justify-center rounded-full bg-muted ${emoji}`}
    >
      👤
    </div>
  );
}
