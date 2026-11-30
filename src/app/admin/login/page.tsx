import { redirect } from "next/navigation";
import { isAdmin } from "@/lib/server/auth";
import { Btn, Field, TextInput } from "@/components/admin/ui";
import { loginAction } from "./actions";

export const dynamic = "force-dynamic";

export default async function AdminLoginPage({
  searchParams,
}: {
  searchParams: Promise<{ error?: string }>;
}) {
  if (await isAdmin()) redirect("/admin");
  const { error } = await searchParams;

  return (
    <div className="grid min-h-dvh place-items-center bg-[#08080c] px-4 text-white">
      <form
        action={loginAction}
        className="w-full max-w-sm rounded-3xl border border-white/10 bg-white/[0.03] p-6"
      >
        <div className="mb-5 flex items-center gap-3">
          <span className="grid h-11 w-11 place-items-center rounded-2xl bg-gradient-to-br from-rose to-violet text-lg">
            ◆
          </span>
          <div>
            <h1 className="text-lg font-extrabold">لوحة تحكم مشهد</h1>
            <p className="text-[11px] text-[#a99cb5]">دخول المشرفين فقط</p>
          </div>
        </div>

        <Field label="كلمة المرور">
          <TextInput
            type="password"
            name="password"
            autoFocus
            autoComplete="current-password"
            placeholder="••••••••"
            required
          />
        </Field>

        {error && <p className="mt-2 text-xs font-bold text-rose">كلمة المرور غير صحيحة</p>}

        <Btn type="submit" className="mt-5 w-full">
          دخول
        </Btn>

        <p className="mt-4 text-center text-[10px] leading-relaxed text-[#948aa0]">
          كلمة المرور الافتراضية mashhad2026 — غيّرها بمتغير البيئة ADMIN_PASSWORD.
        </p>
      </form>
    </div>
  );
}
