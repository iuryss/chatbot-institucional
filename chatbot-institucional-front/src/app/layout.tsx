import type { Metadata } from "next";
import { AppShell } from "@/components/app-shell";
import "./globals.css";

export const metadata: Metadata = {
  title: "Chatbot Institucional Unifor",
  description: "Chatbot informativo e formativo para apoio academico.",
  icons: {
    icon: "/assets/unifor/unifor-logo-07.png",
    shortcut: "/assets/unifor/unifor-logo-07.png",
    apple: "/assets/unifor/unifor-logo-07.png",
  },
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="pt-BR">
      <body className="antialiased">
        <AppShell>{children}</AppShell>
      </body>
    </html>
  );
}

