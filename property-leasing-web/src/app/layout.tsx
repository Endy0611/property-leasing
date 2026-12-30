import type { Metadata } from "next";
import { MotionProvider } from "@/components/ui/motion";
import "./globals.css";

export const metadata: Metadata = {
  title: "Property Leasing",
  description: "Property leasing management: properties, leases and rent payments",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="en" className="h-full antialiased">
      <body className="min-h-full flex flex-col"><MotionProvider>{children}</MotionProvider></body>
    </html>
  );
}
