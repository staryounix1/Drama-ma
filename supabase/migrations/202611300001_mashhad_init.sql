-- Mashhad (مشهد) — initial schema for the short-drama app.
-- The connected Supabase project already hosts another product's schema in
-- public (profiles, notifications, transactions, ...), so every table here is
-- prefixed with `mashhad_` to avoid collisions. RLS is enabled on every table;
-- coin, unlock and VIP writes only happen through SECURITY DEFINER functions.

create extension if not exists pgcrypto;

-- ---------------------------------------------------------------------------
-- helpers
-- ---------------------------------------------------------------------------

-- plpgsql so the body is not resolved at creation time: `mashhad_profiles`
-- is created further down this same file.
create or replace function public.mashhad_is_admin()
returns boolean
language plpgsql
stable
security definer
set search_path = public
as $$
begin
  return exists (
    select 1 from public.mashhad_profiles p
    where p.id = auth.uid() and p.role = 'admin'
  );
end;
$$;

-- ---------------------------------------------------------------------------
-- catalogue
-- ---------------------------------------------------------------------------

create table if not exists public.mashhad_series (
  id text primary key,
  title text not null,
  tagline text not null default '',
  synopsis text not null default '',
  genres text[] not null default '{}',
  mood smallint not null default 1,
  episode_count integer not null default 0,
  free_episodes integer not null default 5,
  unlock_cost integer not null default 50 check (unlock_cost >= 0),
  rating numeric(3,1) not null default 0,
  views bigint not null default 0,
  year integer not null default extract(year from now())::int,
  status text not null default 'يُعرض',
  cast_members text[] not null default '{}',
  tags text[] not null default '{}',
  special_episodes jsonb not null default '{}'::jsonb,
  hot boolean not null default false,
  is_new boolean not null default false,
  published boolean not null default true,
  sort_order integer not null default 0,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.mashhad_episodes (
  id uuid primary key default gen_random_uuid(),
  series_id text not null references public.mashhad_series(id) on delete cascade,
  n integer not null check (n > 0),
  title text,
  src text not null,
  hook text,
  poster text,
  duration integer,
  vip_access boolean not null default false,
  draft boolean not null default false,
  publish_at timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (series_id, n)
);

create table if not exists public.mashhad_settings (
  id smallint primary key default 1 check (id = 1),
  data jsonb not null default '{}'::jsonb,
  updated_at timestamptz not null default now()
);

-- The site document the app and the website render: `site` is what visitors
-- see, `draft` is the admin working copy. One row (id = 1). Keeping the whole
-- document here means the draft/publish contract is the same on every client.
create table if not exists public.mashhad_content (
  id smallint primary key default 1 check (id = 1),
  site jsonb not null default '{}'::jsonb,
  draft jsonb,
  updated_at timestamptz not null default now()
);

create table if not exists public.mashhad_coin_packs (
  id text primary key,
  coins integer not null check (coins > 0),
  bonus integer not null default 0,
  price numeric(8,2) not null check (price >= 0),
  active boolean not null default true,
  sort_order integer not null default 0
);

create table if not exists public.mashhad_vip_plans (
  id text primary key,
  days integer not null check (days > 0),
  label text not null,
  note text,
  price numeric(8,2) not null check (price >= 0),
  best boolean not null default false,
  active boolean not null default true,
  sort_order integer not null default 0
);

create table if not exists public.mashhad_message_templates (
  id text primary key,
  title text not null,
  body text not null,
  active boolean not null default true
);

create table if not exists public.mashhad_announcements (
  id uuid primary key default gen_random_uuid(),
  message text not null,
  kind text not null default 'banner' check (kind in ('banner', 'ticker', 'push')),
  starts_at timestamptz not null default now(),
  ends_at timestamptz,
  active boolean not null default true,
  created_at timestamptz not null default now()
);

-- ---------------------------------------------------------------------------
-- accounts and user state
-- ---------------------------------------------------------------------------

create table if not exists public.mashhad_profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  display_name text,
  email text,
  coins integer not null default 0 check (coins >= 0),
  vip_until timestamptz,
  role text not null default 'user' check (role in ('user', 'admin')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.mashhad_coin_transactions (
  id bigserial primary key,
  user_id uuid not null references public.mashhad_profiles(id) on delete cascade,
  amount integer not null,
  reason text not null,
  reference text,
  balance_after integer not null,
  created_at timestamptz not null default now()
);

create index if not exists mashhad_coin_tx_user_idx
  on public.mashhad_coin_transactions (user_id, created_at desc);

create table if not exists public.mashhad_episode_unlocks (
  user_id uuid not null references public.mashhad_profiles(id) on delete cascade,
  episode_id uuid not null references public.mashhad_episodes(id) on delete cascade,
  coins_spent integer not null default 0,
  created_at timestamptz not null default now(),
  primary key (user_id, episode_id)
);

create table if not exists public.mashhad_favorites (
  user_id uuid not null references public.mashhad_profiles(id) on delete cascade,
  series_id text not null references public.mashhad_series(id) on delete cascade,
  created_at timestamptz not null default now(),
  primary key (user_id, series_id)
);

create table if not exists public.mashhad_watch_history (
  user_id uuid not null references public.mashhad_profiles(id) on delete cascade,
  episode_id uuid not null references public.mashhad_episodes(id) on delete cascade,
  position_seconds integer not null default 0,
  completed boolean not null default false,
  updated_at timestamptz not null default now(),
  primary key (user_id, episode_id)
);

create table if not exists public.mashhad_vip_subscriptions (
  id bigserial primary key,
  user_id uuid not null references public.mashhad_profiles(id) on delete cascade,
  plan_id text references public.mashhad_vip_plans(id),
  days integer not null,
  price numeric(8,2) not null default 0,
  starts_at timestamptz not null default now(),
  ends_at timestamptz not null,
  created_at timestamptz not null default now()
);

create table if not exists public.mashhad_purchases (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.mashhad_profiles(id) on delete cascade,
  kind text not null check (kind in ('coins', 'vip')),
  item_id text not null,
  amount numeric(8,2) not null default 0,
  status text not null default 'recorded' check (status in ('recorded', 'paid', 'failed', 'refunded')),
  provider text not null default 'manual',
  provider_ref text,
  created_at timestamptz not null default now()
);

create table if not exists public.mashhad_notifications (
  id uuid primary key default gen_random_uuid(),
  user_id uuid references public.mashhad_profiles(id) on delete cascade,
  title text not null,
  body text not null,
  series_id text references public.mashhad_series(id) on delete set null,
  episode_n integer,
  channel text not null default 'in_app' check (channel in ('in_app', 'push', 'sms')),
  sent_at timestamptz,
  created_by uuid references public.mashhad_profiles(id) on delete set null,
  created_at timestamptz not null default now()
);

-- ---------------------------------------------------------------------------
-- row level security
-- ---------------------------------------------------------------------------

alter table public.mashhad_profiles           enable row level security;
alter table public.mashhad_series             enable row level security;
alter table public.mashhad_episodes           enable row level security;
alter table public.mashhad_settings           enable row level security;
alter table public.mashhad_content            enable row level security;
alter table public.mashhad_coin_packs         enable row level security;
alter table public.mashhad_vip_plans          enable row level security;
alter table public.mashhad_message_templates  enable row level security;
alter table public.mashhad_announcements      enable row level security;
alter table public.mashhad_coin_transactions  enable row level security;
alter table public.mashhad_episode_unlocks    enable row level security;
alter table public.mashhad_favorites          enable row level security;
alter table public.mashhad_watch_history      enable row level security;
alter table public.mashhad_vip_subscriptions  enable row level security;
alter table public.mashhad_purchases          enable row level security;
alter table public.mashhad_notifications      enable row level security;

-- catalogue: anyone reads what is published
drop policy if exists mashhad_series_read on public.mashhad_series;
create policy mashhad_series_read on public.mashhad_series
  for select to anon, authenticated
  using (published or public.mashhad_is_admin());

drop policy if exists mashhad_series_admin on public.mashhad_series;
create policy mashhad_series_admin on public.mashhad_series
  for all to authenticated
  using (public.mashhad_is_admin())
  with check (public.mashhad_is_admin());

drop policy if exists mashhad_episodes_read on public.mashhad_episodes;
create policy mashhad_episodes_read on public.mashhad_episodes
  for select to anon, authenticated
  using (
    public.mashhad_is_admin()
    or (not draft and (publish_at is null or publish_at <= now()))
  );

drop policy if exists mashhad_episodes_admin on public.mashhad_episodes;
create policy mashhad_episodes_admin on public.mashhad_episodes
  for all to authenticated
  using (public.mashhad_is_admin())
  with check (public.mashhad_is_admin());

drop policy if exists mashhad_settings_read on public.mashhad_settings;
create policy mashhad_settings_read on public.mashhad_settings
  for select to anon, authenticated using (true);

drop policy if exists mashhad_settings_admin on public.mashhad_settings;
create policy mashhad_settings_admin on public.mashhad_settings
  for all to authenticated
  using (public.mashhad_is_admin())
  with check (public.mashhad_is_admin());

-- content: everyone reads the published document; only admins write.
drop policy if exists mashhad_content_read on public.mashhad_content;
create policy mashhad_content_read on public.mashhad_content
  for select to anon, authenticated using (true);

drop policy if exists mashhad_content_admin on public.mashhad_content;
create policy mashhad_content_admin on public.mashhad_content
  for all to authenticated
  using (public.mashhad_is_admin())
  with check (public.mashhad_is_admin());

drop policy if exists mashhad_packs_read on public.mashhad_coin_packs;
create policy mashhad_packs_read on public.mashhad_coin_packs
  for select to anon, authenticated using (active);

drop policy if exists mashhad_packs_admin on public.mashhad_coin_packs;
create policy mashhad_packs_admin on public.mashhad_coin_packs
  for all to authenticated
  using (public.mashhad_is_admin())
  with check (public.mashhad_is_admin());

drop policy if exists mashhad_plans_read on public.mashhad_vip_plans;
create policy mashhad_plans_read on public.mashhad_vip_plans
  for select to anon, authenticated using (active);

drop policy if exists mashhad_plans_admin on public.mashhad_vip_plans;
create policy mashhad_plans_admin on public.mashhad_vip_plans
  for all to authenticated
  using (public.mashhad_is_admin())
  with check (public.mashhad_is_admin());

drop policy if exists mashhad_templates_read on public.mashhad_message_templates;
create policy mashhad_templates_read on public.mashhad_message_templates
  for select to authenticated using (public.mashhad_is_admin());

drop policy if exists mashhad_templates_admin on public.mashhad_message_templates;
create policy mashhad_templates_admin on public.mashhad_message_templates
  for all to authenticated
  using (public.mashhad_is_admin())
  with check (public.mashhad_is_admin());

drop policy if exists mashhad_announcements_read on public.mashhad_announcements;
create policy mashhad_announcements_read on public.mashhad_announcements
  for select to anon, authenticated
  using (
    (active and starts_at <= now() and (ends_at is null or ends_at > now()))
    or public.mashhad_is_admin()
  );

drop policy if exists mashhad_announcements_admin on public.mashhad_announcements;
create policy mashhad_announcements_admin on public.mashhad_announcements
  for all to authenticated
  using (public.mashhad_is_admin())
  with check (public.mashhad_is_admin());

-- profiles: a user reads their own row; only display_name is writable.
drop policy if exists mashhad_profiles_read on public.mashhad_profiles;
create policy mashhad_profiles_read on public.mashhad_profiles
  for select to authenticated
  using (id = auth.uid() or public.mashhad_is_admin());

drop policy if exists mashhad_profiles_update on public.mashhad_profiles;
create policy mashhad_profiles_update on public.mashhad_profiles
  for update to authenticated
  using (id = auth.uid())
  with check (id = auth.uid());

revoke update on public.mashhad_profiles from anon, authenticated;
grant update (display_name) on public.mashhad_profiles to authenticated;

drop policy if exists mashhad_profiles_admin on public.mashhad_profiles;
create policy mashhad_profiles_admin on public.mashhad_profiles
  for all to authenticated
  using (public.mashhad_is_admin())
  with check (public.mashhad_is_admin());

-- user-owned rows
drop policy if exists mashhad_unlocks_read on public.mashhad_episode_unlocks;
create policy mashhad_unlocks_read on public.mashhad_episode_unlocks
  for select to authenticated using (user_id = auth.uid());

drop policy if exists mashhad_favorites_rw on public.mashhad_favorites;
create policy mashhad_favorites_rw on public.mashhad_favorites
  for all to authenticated
  using (user_id = auth.uid())
  with check (user_id = auth.uid());

drop policy if exists mashhad_history_read on public.mashhad_watch_history;
create policy mashhad_history_read on public.mashhad_watch_history
  for select to authenticated using (user_id = auth.uid());

drop policy if exists mashhad_tx_read on public.mashhad_coin_transactions;
create policy mashhad_tx_read on public.mashhad_coin_transactions
  for select to authenticated using (user_id = auth.uid() or public.mashhad_is_admin());

drop policy if exists mashhad_vip_read on public.mashhad_vip_subscriptions;
create policy mashhad_vip_read on public.mashhad_vip_subscriptions
  for select to authenticated using (user_id = auth.uid() or public.mashhad_is_admin());

drop policy if exists mashhad_purchases_read on public.mashhad_purchases;
create policy mashhad_purchases_read on public.mashhad_purchases
  for select to authenticated using (user_id = auth.uid() or public.mashhad_is_admin());

drop policy if exists mashhad_notifications_read on public.mashhad_notifications;
create policy mashhad_notifications_read on public.mashhad_notifications
  for select to authenticated
  using (user_id = auth.uid() or user_id is null or public.mashhad_is_admin());

drop policy if exists mashhad_notifications_admin on public.mashhad_notifications;
create policy mashhad_notifications_admin on public.mashhad_notifications
  for all to authenticated
  using (public.mashhad_is_admin())
  with check (public.mashhad_is_admin());

-- ---------------------------------------------------------------------------
-- granted privileges (Supabase roles are created by the platform)
-- ---------------------------------------------------------------------------

grant usage on schema public to anon, authenticated;
grant select on public.mashhad_series, public.mashhad_episodes, public.mashhad_settings,
  public.mashhad_content, public.mashhad_coin_packs, public.mashhad_vip_plans,
  public.mashhad_announcements
  to anon, authenticated;
grant select on public.mashhad_profiles, public.mashhad_message_templates,
  public.mashhad_coin_transactions, public.mashhad_episode_unlocks, public.mashhad_favorites,
  public.mashhad_watch_history, public.mashhad_vip_subscriptions, public.mashhad_purchases,
  public.mashhad_notifications
  to authenticated;
grant select, insert, update, delete on public.mashhad_series, public.mashhad_episodes,
  public.mashhad_settings, public.mashhad_content, public.mashhad_coin_packs,
  public.mashhad_vip_plans,
  public.mashhad_message_templates, public.mashhad_announcements, public.mashhad_notifications
  to authenticated;
grant insert, delete on public.mashhad_favorites to authenticated;
grant usage, select on all sequences in schema public to authenticated;

-- ---------------------------------------------------------------------------
-- new account -> profile
-- ---------------------------------------------------------------------------

create or replace function public.mashhad_handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
  starting integer;
begin
  select coalesce((data ->> 'startingCoins')::int, 0)
    into starting
    from public.mashhad_settings where id = 1;

  insert into public.mashhad_profiles (id, display_name, email, coins)
  values (
    new.id,
    coalesce(new.raw_user_meta_data ->> 'display_name', new.raw_user_meta_data ->> 'name', split_part(coalesce(new.email, ''), '@', 1)),
    new.email,
    coalesce(starting, 0)
  )
  on conflict (id) do nothing;

  return new;
end;
$$;

drop trigger if exists mashhad_on_auth_user_created on auth.users;
create trigger mashhad_on_auth_user_created
  after insert on auth.users
  for each row execute function public.mashhad_handle_new_user();

-- ---------------------------------------------------------------------------
-- coin / unlock / vip functions — the only write path for balances
-- ---------------------------------------------------------------------------

create or replace function public.mashhad_unlock_episode(p_episode_id uuid)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  uid uuid := auth.uid();
  ep record;
  ser record;
  bal integer;
  price integer;
  vip_active boolean;
begin
  if uid is null then
    raise exception 'AUTH_REQUIRED' using errcode = '28000';
  end if;

  select * into ep from public.mashhad_episodes where id = p_episode_id;
  if not found then
    raise exception 'EPISODE_NOT_FOUND' using errcode = 'P0002';
  end if;

  select * into ser from public.mashhad_series where id = ep.series_id;

  if exists (select 1 from public.mashhad_episode_unlocks where user_id = uid and episode_id = ep.id) then
    return jsonb_build_object('unlocked', true, 'spent', 0, 'already', true);
  end if;

  select coins, (vip_until is not null and vip_until > now()) into bal, vip_active
    from public.mashhad_profiles where id = uid for update;

  if ep.n <= coalesce(ser.free_episodes, 0) then
    insert into public.mashhad_episode_unlocks (user_id, episode_id, coins_spent)
      values (uid, ep.id, 0);
    return jsonb_build_object('unlocked', true, 'spent', 0, 'free', true);
  end if;

  if ep.vip_access and not vip_active then
    raise exception 'VIP_REQUIRED' using errcode = 'P0003';
  end if;

  price := coalesce(ser.unlock_cost, 50);

  if vip_active then
    insert into public.mashhad_episode_unlocks (user_id, episode_id, coins_spent)
      values (uid, ep.id, 0);
    return jsonb_build_object('unlocked', true, 'spent', 0, 'vip', true);
  end if;

  if bal < price then
    raise exception 'INSUFFICIENT_COINS' using errcode = 'P0004';
  end if;

  update public.mashhad_profiles set coins = coins - price, updated_at = now() where id = uid
    returning coins into bal;

  insert into public.mashhad_episode_unlocks (user_id, episode_id, coins_spent)
    values (uid, ep.id, price);

  insert into public.mashhad_coin_transactions (user_id, amount, reason, reference, balance_after)
    values (uid, -price, 'unlock', ep.id::text, bal);

  return jsonb_build_object('unlocked', true, 'spent', price, 'balance', bal);
end;
$$;

create or replace function public.mashhad_claim_daily_reward()
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  uid uuid := auth.uid();
  reward integer;
  bal integer;
begin
  if uid is null then
    raise exception 'AUTH_REQUIRED' using errcode = '28000';
  end if;

  if exists (
    select 1 from public.mashhad_coin_transactions
    where user_id = uid and reason = 'daily' and created_at > now() - interval '24 hours'
  ) then
    raise exception 'ALREADY_CLAIMED' using errcode = 'P0005';
  end if;

  select coalesce((data ->> 'dailyReward')::int, 50) into reward
    from public.mashhad_settings where id = 1;

  update public.mashhad_profiles set coins = coins + coalesce(reward, 0), updated_at = now()
    where id = uid returning coins into bal;

  insert into public.mashhad_coin_transactions (user_id, amount, reason, balance_after)
    values (uid, coalesce(reward, 0), 'daily', bal);

  return jsonb_build_object('coins', coalesce(reward, 0), 'balance', bal);
end;
$$;

create or replace function public.mashhad_purchase_pack(p_pack_id text)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  uid uuid := auth.uid();
  pack record;
  total integer;
  bal integer;
begin
  if uid is null then
    raise exception 'AUTH_REQUIRED' using errcode = '28000';
  end if;

  select * into pack from public.mashhad_coin_packs where id = p_pack_id and active;
  if not found then
    raise exception 'PACK_NOT_FOUND' using errcode = 'P0002';
  end if;

  total := pack.coins + pack.bonus;

  update public.mashhad_profiles set coins = coins + total, updated_at = now()
    where id = uid returning coins into bal;

  insert into public.mashhad_coin_transactions (user_id, amount, reason, reference, balance_after)
    values (uid, total, 'purchase', pack.id, bal);

  insert into public.mashhad_purchases (user_id, kind, item_id, amount, status, provider)
    values (uid, 'coins', pack.id, pack.price, 'recorded', 'manual');

  return jsonb_build_object('coins', total, 'balance', bal);
end;
$$;

create or replace function public.mashhad_grant_vip(p_plan_id text)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  uid uuid := auth.uid();
  plan record;
  base timestamptz;
  until timestamptz;
begin
  if uid is null then
    raise exception 'AUTH_REQUIRED' using errcode = '28000';
  end if;

  select * into plan from public.mashhad_vip_plans where id = p_plan_id and active;
  if not found then
    raise exception 'PLAN_NOT_FOUND' using errcode = 'P0002';
  end if;

  select greatest(coalesce(vip_until, now()), now()) into base
    from public.mashhad_profiles where id = uid for update;

  until := base + make_interval(days => plan.days);

  update public.mashhad_profiles set vip_until = until, updated_at = now() where id = uid;

  insert into public.mashhad_vip_subscriptions (user_id, plan_id, days, price, starts_at, ends_at)
    values (uid, plan.id, plan.days, plan.price, base, until);

  insert into public.mashhad_purchases (user_id, kind, item_id, amount, status, provider)
    values (uid, 'vip', plan.id, plan.price, 'recorded', 'manual');

  return jsonb_build_object('vip_until', until);
end;
$$;

create or replace function public.mashhad_record_progress(
  p_episode_id uuid,
  p_position integer default 0,
  p_completed boolean default false
)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  uid uuid := auth.uid();
begin
  if uid is null then
    raise exception 'AUTH_REQUIRED' using errcode = '28000';
  end if;

  insert into public.mashhad_watch_history (user_id, episode_id, position_seconds, completed, updated_at)
  values (uid, p_episode_id, greatest(coalesce(p_position, 0), 0), coalesce(p_completed, false), now())
  on conflict (user_id, episode_id) do update
    set position_seconds = excluded.position_seconds,
        completed = excluded.completed,
        updated_at = now();
end;
$$;

revoke all on function public.mashhad_unlock_episode(uuid) from public;
revoke all on function public.mashhad_claim_daily_reward() from public;
revoke all on function public.mashhad_purchase_pack(text) from public;
revoke all on function public.mashhad_grant_vip(text) from public;
revoke all on function public.mashhad_record_progress(uuid, integer, boolean) from public;

grant execute on function public.mashhad_unlock_episode(uuid) to authenticated;
grant execute on function public.mashhad_claim_daily_reward() to authenticated;
grant execute on function public.mashhad_purchase_pack(text) to authenticated;
grant execute on function public.mashhad_grant_vip(text) to authenticated;
grant execute on function public.mashhad_record_progress(uuid, integer, boolean) to authenticated;
grant execute on function public.mashhad_is_admin() to anon, authenticated;

-- ---------------------------------------------------------------------------
-- keep updated_at fresh
-- ---------------------------------------------------------------------------

create or replace function public.mashhad_touch_updated_at()
returns trigger language plpgsql as $$
begin
  new.updated_at := now();
  return new;
end;
$$;

drop trigger if exists mashhad_touch_series on public.mashhad_series;
create trigger mashhad_touch_series before update on public.mashhad_series
  for each row execute function public.mashhad_touch_updated_at();

drop trigger if exists mashhad_touch_episodes on public.mashhad_episodes;
create trigger mashhad_touch_episodes before update on public.mashhad_episodes
  for each row execute function public.mashhad_touch_updated_at();

drop trigger if exists mashhad_touch_settings on public.mashhad_settings;
create trigger mashhad_touch_settings before update on public.mashhad_settings
  for each row execute function public.mashhad_touch_updated_at();

drop trigger if exists mashhad_touch_content on public.mashhad_content;
create trigger mashhad_touch_content before update on public.mashhad_content
  for each row execute function public.mashhad_touch_updated_at();

drop trigger if exists mashhad_touch_profiles on public.mashhad_profiles;
create trigger mashhad_touch_profiles before update on public.mashhad_profiles
  for each row execute function public.mashhad_touch_updated_at();
