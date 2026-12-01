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

        <Field label="البريد الإلكتروني">
          <TextInput
            type="email"
            name="email"
            autoFocus
            autoComplete="username"
            dir="ltr"
            placeholder="name@example.com"
            required
          />
        </Field>

        <div className="mt-3">
          <Field label="كلمة المرور">
            <TextInput
              type="password"
              name="password"
              autoComplete="current-password"
              placeholder="••••••••"
              required
            />
          </Field>
        </div>

        {error && (
          <p className="mt-2 text-xs font-bold text-rose">
            بيانات الدخول غير صحيحة، أو هذا الحساب ليس مشرفًا.
          </p>
        )}

        <Btn type="submit" className="mt-5 w-full">
          دخول
        </Btn>

        <p className="mt-4 text-center text-[10px] leading-relaxed text-[#948aa0]">
          الدخول بحساب Supabase حقيقي بعد منحه دور مشرف في قاعدة البيانات.
        </p>
      </form>
    </div>
  );
}
