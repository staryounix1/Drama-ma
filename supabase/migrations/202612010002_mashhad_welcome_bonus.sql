-- مكافأة الترحيب: 50 عملة تُمنح مرة واحدة لكل حساب جديد.
-- تُستدعى من التطبيق عبر PostgREST: POST /rest/v1/rpc/mashhad_claim_welcome_bonus

alter table public.mashhad_profiles
  add column if not exists welcome_bonus_at timestamptz;

create or replace function public.mashhad_claim_welcome_bonus()
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  uid uuid := auth.uid();
  granted integer := 50;
  bal integer;
  claimed timestamptz;
begin
  if uid is null then
    raise exception 'not authenticated' using errcode = '28000';
  end if;

  select welcome_bonus_at, coins
    into claimed, bal
    from public.mashhad_profiles
   where id = uid
     for update;

  if not found then
    raise exception 'profile not found' using errcode = 'P0002';
  end if;

  if claimed is not null then
    return jsonb_build_object('granted', 0, 'coins', bal);
  end if;

  update public.mashhad_profiles
     set coins = coins + granted,
         welcome_bonus_at = now()
   where id = uid
   returning coins into bal;

  insert into public.mashhad_coin_transactions (user_id, amount, reason, balance_after)
  values (uid, granted, 'welcome_bonus', bal);

  return jsonb_build_object('granted', granted, 'coins', bal);
end;
$$;

revoke all on function public.mashhad_claim_welcome_bonus() from public;
grant execute on function public.mashhad_claim_welcome_bonus() to authenticated;
