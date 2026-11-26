import "server-only";
import { createHash, timingSafeEqual } from "node:crypto";
import { cookies } from "next/headers";

export const ADMIN_COOKIE = "mashhad_admin";

function adminPassword(): string {
  return process.env.ADMIN_PASSWORD || "mashhad2026";
}

export function tokenFor(password: string): string {
  return createHash("sha256").update(`${password}::mashhad-admin-v1`).digest("hex");
}

export function isDefaultPassword(): boolean {
  return !process.env.ADMIN_PASSWORD;
}

export function checkPassword(input: string): boolean {
  const a = Buffer.from(tokenFor(input));
  const b = Buffer.from(tokenFor(adminPassword()));
  return a.length === b.length && timingSafeEqual(a, b);
}

export async function isAdmin(): Promise<boolean> {
  const jar = await cookies();
  const value = jar.get(ADMIN_COOKIE)?.value;
  if (!value) return false;
  const expected = tokenFor(adminPassword());
  return value.length === expected.length && timingSafeEqual(Buffer.from(value), Buffer.from(expected));
}
