import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "Property Leasing",
  description: "Property leasing management: properties, leases and rent payments",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="en" className="h-full antialiased">
      <body className="min-h-full flex flex-col">{children}</body>
    </html>
  );
}
