import { redirect } from "next/navigation";
import { isAdmin } from "@/lib/server/auth";
import { readSite } from "@/lib/server/content";
import AdminShell from "@/components/admin/AdminShell";

export const dynamic = "force-dynamic";

export default async function PanelLayout({ children }: { children: React.ReactNode }) {
  if (!(await isAdmin())) redirect("/admin/login");
  const site = await readSite();
  return <AdminShell initialSite={site}>{children}</AdminShell>;
}
