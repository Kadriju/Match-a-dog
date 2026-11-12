import type { Metadata } from "next";
import { Poppins, Kalam } from "next/font/google";
import "./globals.css";
import { cn } from "@/lib/utils";
import { AuthProvider } from "@/components/auth-provider";
import { Footer } from "@/components/footer";
import { Header } from "@/components/header";
import { RealtimeProvider } from "@/components/realtime-provider";

// Same fonts as the dog adoption platform
const poppins = Poppins({
  subsets: ["latin", "latin-ext"],
  weight: ["400", "500", "600", "700", "800", "900"],
  variable: "--nf-poppins",
  display: "swap",
});

// Used for dog names
const kalam = Kalam({
  subsets: ["latin", "latin-ext"],
  weight: ["400", "700"],
  variable: "--nf-kalam",
  display: "swap",
});

export const metadata: Metadata = {
  title: {
    default: "Match-Me | Find the dog that fits your life",
    template: "%s | Match-Me",
  },
  description: "Get matched with shelter dogs that fit your lifestyle.",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html
      lang="en"
      className={cn("h-full antialiased", poppins.variable, kalam.variable)}
    >
      <body className="min-h-full flex flex-col bg-background text-foreground font-sans">
        <AuthProvider>
          <RealtimeProvider>
          <Header />
          <div className="flex flex-1 flex-col">{children}</div>
          <Footer />
          </RealtimeProvider>
        </AuthProvider>
      </body>
    </html>
  );
}