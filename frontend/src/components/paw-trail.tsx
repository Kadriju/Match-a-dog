// A trail of six small paw prints for the header

function Paw({ x, y, angle }: { x: number; y: number; angle: number }) {
  return (
    <g transform={`translate(${x} ${y}) rotate(${angle}) scale(0.92) translate(-12 -14)`}>
      <path d="M12 12.6c-2.7 0-6 3.3-6 6 0 1.8 1.4 2.8 3 2.8 1.2 0 1.9-.6 3-.6s1.8.6 3 .6c1.6 0 3-1 3-2.8 0-2.7-3.3-6-6-6z" />
      <ellipse cx="4.6" cy="11.2" rx="1.9" ry="2.5" transform="rotate(-28 4.6 11.2)" />
      <ellipse cx="8.7" cy="6.4" rx="2" ry="2.7" transform="rotate(-10 8.7 6.4)" />
      <ellipse cx="15.3" cy="6.4" rx="2" ry="2.7" transform="rotate(10 15.3 6.4)" />
      <ellipse cx="19.4" cy="11.2" rx="1.9" ry="2.5" transform="rotate(28 19.4 11.2)" />
    </g>
  );
}

export function PawTrail() {
  return (
    <svg
      aria-hidden="true"
      width="340"
      height="56"
      viewBox="0 0 340 56"
      className="h-auto max-w-full fill-dark-brown"
    >
      {/* Left and right paws take turns, like footsteps. */}
      <Paw x={20} y={20} angle={82} />
      <Paw x={80} y={36} angle={98} />
      <Paw x={140} y={20} angle={82} />
      <Paw x={200} y={36} angle={98} />
      <Paw x={260} y={20} angle={82} />
      <Paw x={320} y={36} angle={98} />
    </svg>
  );
}