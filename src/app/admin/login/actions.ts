"use server";

import { cookies } from "next/headers";
import { redirect } from "next/navigation";
import { ADMIN_COOKIE, encodeSession, sessionCookieMaxAge, signInAdmin } from "@/lib/server/auth";

export async function loginAction(formData: FormData) {
  const email = String(formData.get("email") ?? "");
  const password = String(formData.get("password") ?? "");
  const result = await signInAdmin(email, password);
  if (!result.ok) {
    redirect("/admin/login?error=1");
  }
  const jar = await cookies();
  jar.set(ADMIN_COOKIE, encodeSession({ userId: result.userId, expires: result.expires }), {
    httpOnly: true,
    sameSite: "lax",
    path: "/",
    maxAge: sessionCookieMaxAge(),
  });
  redirect("/admin");
}
