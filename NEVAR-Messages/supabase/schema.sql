-- NEVAR Messages v1.0.0
-- Run this in the Supabase SQL Editor.
create table if not exists public.sms_messages (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  device_id text not null,
  sender text not null,
  body text not null,
  received_at timestamptz not null,
  created_at timestamptz not null default now()
);
create index if not exists sms_messages_user_received_idx
  on public.sms_messages(user_id, received_at desc);
alter table public.sms_messages enable row level security;
drop policy if exists "Users read own SMS" on public.sms_messages;
create policy "Users read own SMS" on public.sms_messages
  for select to authenticated using (auth.uid() = user_id);
drop policy if exists "Users insert own SMS" on public.sms_messages;
create policy "Users insert own SMS" on public.sms_messages
  for insert to authenticated with check (auth.uid() = user_id);
drop policy if exists "Users delete own SMS" on public.sms_messages;
create policy "Users delete own SMS" on public.sms_messages
  for delete to authenticated using (auth.uid() = user_id);
-- No public access and no UPDATE policy by default.
