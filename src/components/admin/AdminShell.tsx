"use client";

import { AdminProvider } from "@/components/admin/AdminProvider";
import AdminNav from "@/components/admin/AdminNav";
import type { SiteData } from "@/lib/site";

export default function AdminShell({
  children,
  initialSite,
}: {
  children: React.ReactNode;
  initialSite: SiteData;
}) {
  return (
    <AdminProvider initialSite={initialSite}>
      <div className="flex min-h-dvh flex-col bg-[#08080c] text-white md:flex-row">
        <AdminNav />
        <main className="min-w-0 flex-1 p-4 md:p-8">{children}</main>
      </div>
    </AdminProvider>
  );
}
