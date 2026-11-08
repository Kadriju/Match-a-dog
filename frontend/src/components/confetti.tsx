// A short burst of falling confetti, drawn with plain CSS (no extra package).
// The pieces are decorative, so screen readers skip them (aria-hidden).
// People with "reduce motion" turned on don't see it (motion-reduce:hidden).

const COLORS = ["#f5c542", "#6aa84f", "#2f5d3a", "#f28b82", "#8ab4f8"];

// Fixed numbers worked out from the position, so every render looks the same.
const PIECES = Array.from({ length: 48 }, (_, i) => ({
  left: (i * 37) % 100, // % from the left edge
  delay: (i % 12) * 0.12, // seconds before it starts to fall
  duration: 2.6 + (i % 5) * 0.35, // seconds it takes to fall
  width: 6 + (i % 4) * 3,
  color: COLORS[i % COLORS.length],
}));

export function Confetti() {
  return (
    <div
      aria-hidden="true"
      className="pointer-events-none fixed inset-0 z-50 overflow-hidden motion-reduce:hidden"
    >
      {PIECES.map((p, i) => (
        <span
          key={i}
          className="confetti-piece"
          style={{
            left: `${p.left}%`,
            width: p.width,
            height: p.width * 1.6,
            backgroundColor: p.color,
            animationDelay: `${p.delay}s`,
            animationDuration: `${p.duration}s`,
          }}
        />
      ))}
    </div>
  );
}