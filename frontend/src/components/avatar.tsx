// A round profile picture, or a 👤 placeholder when the user has none.

import { pictureSrc } from "@/lib/picture";

type AvatarProps = {
  name: string;
  pictureUrl: string | null;
};

export function Avatar({ name, pictureUrl }: AvatarProps) {
  if (pictureUrl) {
    return (
      // eslint-disable-next-line @next/next/no-img-element
      <img
        src={pictureSrc(pictureUrl)}
        alt={`Photo of ${name}`}
        className="size-20 shrink-0 rounded-full object-cover"
      />
    );
  }
  return (
    <div
      role="img"
      aria-label={`${name} has no photo yet`}
      className="flex size-20 shrink-0 items-center justify-center rounded-full bg-muted text-3xl"
    >
      👤
    </div>
  );
}
