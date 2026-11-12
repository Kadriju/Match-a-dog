import { LoginCard } from "@/components/login-card";

export default function LoginPage() {
  return (
    <div className="mx-auto flex w-full max-w-md flex-1 flex-col justify-center px-4 py-8">
      {/* The card has a smaller heading; this gives the page its main heading. */}
      <h1 className="sr-only">Log in</h1>
      <LoginCard />
    </div>
  );
}