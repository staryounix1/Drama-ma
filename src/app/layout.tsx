import type { Metadata, Viewport } from "next";
import "./globals.css";
import { StoreProvider } from "@/lib/store";
import { ContentProvider } from "@/lib/content-client";
import AppChrome from "@/components/AppChrome";

export const metadata: Metadata = {
  title: "مشهد — دراما قصيرة في جيبك",
  description:
    "مشهد: منصة دراما قصيرة عمودية. مسلسلات من 20 إلى 40 حلقة، كل حلقة دقيقة أو دقيقتان، بالعربية ومتاحة على الجوال والحاسب.",
  manifest: "/manifest.webmanifest",
  applicationName: "مشهد",
  appleWebApp: { capable: true, title: "مشهد", statusBarStyle: "black-translucent" },
  icons: { icon: "/icon.svg", apple: "/icon.svg" },
};

export const viewport: Viewport = {
  themeColor: "#06060a",
  width: "device-width",
  initialScale: 1,
  viewportFit: "cover",
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="ar" dir="rtl" suppressHydrationWarning>
      <body className="bg-ink antialiased">
        <ContentProvider>
          <StoreProvider>
            <AppChrome>{children}</AppChrome>
          </StoreProvider>
        </ContentProvider>
      </body>
    </html>
  );
}
