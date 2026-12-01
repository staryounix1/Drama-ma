-- Admin role: one real account, not a shared password.
--
-- `mashhad_profiles.role` already exists ('user' | 'admin') and drives
-- `mashhad_is_admin()`, which every write policy on the catalogue checks.
-- The 202611300001 migration already revokes UPDATE on the table from
-- `authenticated` and grants UPDATE only on `display_name`, so a signed-in user
-- cannot promote themselves; promotion happens here, out of band.

create or replace function public.mashhad_promote_admin(target_email text)
returns public.mashhad_profiles
language plpgsql
security definer
set search_path = public
as $$
declare
  result public.mashhad_profiles;
begin
  update public.mashhad_profiles p
     set role = 'admin',
         updated_at = now()
   where lower(p.email) = lower(btrim(target_email))
  returning * into result;

  if result.id is null then
    raise exception 'mashhad_profiles has no row for % — sign the account up first', target_email;
  end if;

  return result;
end;
$$;

revoke all on function public.mashhad_promote_admin(text) from public, anon, authenticated;

-- Run once per admin account, for example:
--   select id, email, role from public.mashhad_promote_admin('younix.lox@gmail.com');
