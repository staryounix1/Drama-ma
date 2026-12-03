"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { AdminProvider, useAdmin } from "@/components/admin/AdminProvider";
import AdminSidebar, { AdminDock } from "@/components/admin/AdminNav";
import type { SiteData } from "@/lib/site";

function DraftBar() {
  const { draft, changes, publish, discard } = useAdmin();
  const [busy, setBusy] = useState<"publish" | "discard" | null>(null);
  const [note, setNote] = useState<string | null>(null);

  if (!draft) return null;

  const act = async (kind: "publish" | "discard") => {
    setBusy(kind);
    const ok = kind === "publish" ? await publish() : await discard();
    setBusy(null);
    setNote(ok ? (kind === "publish" ? "تم النشر على الموقع." : "أُلغيت التعديلات.") : null);
  };

  return (
    <div className="flex flex-wrap items-center gap-2 border-b border-amber-300/25 bg-[#2a2110] px-4 py-2 text-xs font-bold text-amber-50 md:px-6">
      <span className="inline-flex items-center gap-1.5">
        <span className="h-1.5 w-1.5 animate-pulse rounded-full bg-amber-300" />
        تعديلات غير منشورة
      </span>
      <span className="rounded-full bg-amber-300/15 px-2 py-0.5 text-amber-200">
        {changes || 1} تغيير
      </span>
      <span className="text-amber-100/85">الزوار يرون النسخة المنشورة فقط</span>
      <span className="ms-auto flex items-center gap-2">
        {note && <span className="text-emerald-300">{note}</span>}
        <Link
          href="/?draft=1"
          target="_blank"
          className="rounded-lg border border-white/15 px-2.5 py-1 text-white/80 hover:bg-white/10"
        >
          معاينة المسودة
        </Link>
        <button
          type="button"
          onClick={() => act("discard")}
          disabled={busy !== null}
          className="rounded-lg border border-white/15 px-2.5 py-1 text-white/70 hover:bg-white/10 disabled:opacity-50"
        >
          تجاهل
        </button>
        <button
          type="button"
          onClick={() => act("publish")}
          disabled={busy !== null}
          className="rounded-lg bg-rose px-3 py-1 text-white shadow-[0_8px_20px_-10px_#ff4f75] disabled:opacity-50"
        >
          {busy === "publish" ? "جارٍ النشر…" : "نشر على الموقع"}
        </button>
      </span>
    </div>
  );
}

function Header() {
  const router = useRouter();
  const { loading } = useAdmin();
  const [busy, setBusy] = useState(false);

  const logout = async () => {
    setBusy(true);
    await fetch("/api/admin/logout", { method: "POST" });
    router.replace("/admin/login");
    router.refresh();
  };

  return (
    <header className="sticky top-0 z-30 border-b border-white/8 bg-[#06060a]/75 backdrop-blur-xl">
      <div className="flex items-center gap-3 px-4 py-3 md:px-6">
        <Link href="/admin" className="flex min-w-0 items-center gap-2 md:hidden">
          <span className="grid h-8 w-8 shrink-0 place-items-center rounded-xl bg-gradient-to-br from-rose to-[#7a2a52] text-white">
            ◆
          </span>
          <span className="text-sm font-extrabold whitespace-nowrap">استوديو مشهد</span>
        </Link>
        <span className="hidden text-sm font-extrabold md:block">مركز التحكم</span>
        <span className="inline-flex shrink-0 items-center gap-1.5 whitespace-nowrap rounded-full border border-emerald-400/50 bg-[#0b2a20] px-2.5 py-1 text-[11px] font-bold text-[#e9fdf4]">
          <span className="h-1.5 w-1.5 rounded-full bg-emerald-400" />
          {loading ? "جارٍ المزامنة" : (
            <>
              <span className="sm:hidden">متصل</span>
              <span className="hidden sm:inline">متصل — البث يعمل</span>
            </>
          )}
        </span>
        <div className="ms-auto flex shrink-0 items-center gap-1.5 sm:gap-2">
          <Link
            href="/"
            target="_blank"
            className="hidden rounded-xl border border-white/12 px-3 py-1.5 text-[11px] font-bold text-white hover:bg-white/5 sm:block"
          >
            ↗ عرض الموقع
          </Link>
          <button
            type="button"
            onClick={logout}
            disabled={busy}
            className="rounded-xl border border-rose/30 px-3 py-1.5 text-[11px] font-bold text-rose hover:bg-rose/10 disabled:opacity-50"
          >
            خروج
          </button>
          <span className="grid h-8 w-8 place-items-center rounded-full bg-gradient-to-br from-rose/80 to-violet/80 text-[11px] font-black">
            م
          </span>
        </div>
      </div>
      <DraftBar />
    </header>
  );
}

export default function AdminShell({
  children,
  initialSite,
}: {
  children: React.ReactNode;
  initialSite: SiteData;
}) {
  return (
    <AdminProvider initialSite={initialSite}>
      <div dir="rtl" className="flex min-h-dvh flex-col bg-[#06060a] text-white">
        <Header />
        <div className="flex flex-1 items-start">
          <AdminSidebar />
          <main className="min-w-0 flex-1 px-4 pb-28 pt-4 md:px-6 md:pb-10 md:pt-6">
            <div className="mx-auto w-full max-w-5xl">{children}</div>
          </main>
        </div>
        <AdminDock />
      </div>
    </AdminProvider>
  );
}
