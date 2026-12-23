import type { Metadata, Viewport } from "next";
import { Noto_Sans, Noto_Sans_Sinhala, Stick_No_Bills } from "next/font/google";
import type { ReactNode } from "react";
import { SessionProvider } from "@/components/session-provider";
import { SiteFooter } from "@/components/site-footer";
import { SiteHeader } from "@/components/site-header";
import { getSessionStatus } from "@/lib/session/server";
import "./globals.css";

const noto = Noto_Sans({ subsets: ["latin"], variable: "--font-noto" });
const notoSinhala = Noto_Sans_Sinhala({ subsets: ["sinhala"], variable: "--font-noto-sinhala", preload: false });
const stick = Stick_No_Bills({ subsets: ["latin", "sinhala"], variable: "--font-stick" });

export const metadata: Metadata = {
  title: { default: "FreebyZone", template: "%s | FreebyZone" },
  description: "Free offers and discounts from shops near you.",
};

export const viewport: Viewport = { themeColor: "#c2185b" };

export default async function RootLayout({ children }: { children: ReactNode }) {
  const status = await getSessionStatus();
  return (
    <html lang="en" className={`${noto.variable} ${notoSinhala.variable} ${stick.variable}`}>
      <body className="flex min-h-dvh flex-col">
        <SessionProvider active={status === "active"}>
          <SiteHeader />
          <main className="flex flex-1 flex-col">{children}</main>
          <SiteFooter />
        </SessionProvider>
      </body>
    </html>
  );
}
