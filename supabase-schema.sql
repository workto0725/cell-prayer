-- 셀모임 기도제목 웹앱 Supabase 테이블 & RLS 정책
create table if not exists public.prayer_groups (
  id text primary key,
  name text not null,
  created_at timestamptz not null default now()
);

create table if not exists public.prayers (
  id text primary key,
  group_id text not null references public.prayer_groups(id) on delete cascade,
  author text not null,
  category text not null default '중보',
  content text not null,
  updates jsonb not null default '[]'::jsonb,
  answered boolean not null default false,
  pray_count integer not null default 0,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index if not exists idx_prayers_group_id on public.prayers(group_id);

-- 기본 모임 1개 생성
insert into public.prayer_groups (id, name)
values ('default', '우리 셀모임')
on conflict (id) do nothing;

-- 공개 링크(비로그인 셀원)도 읽고 쓰기 가능하도록 RLS 설정
alter table public.prayer_groups enable row level security;
alter table public.prayers enable row level security;

drop policy if exists "Allow public read groups" on public.prayer_groups;
create policy "Allow public read groups" on public.prayer_groups for select using (true);

drop policy if exists "Allow public insert groups" on public.prayer_groups;
create policy "Allow public insert groups" on public.prayer_groups for insert with check (true);

drop policy if exists "Allow public update groups" on public.prayer_groups;
create policy "Allow public update groups" on public.prayer_groups for update using (true);

drop policy if exists "Allow public delete groups" on public.prayer_groups;
create policy "Allow public delete groups" on public.prayer_groups for delete using (true);

drop policy if exists "Allow public read prayers" on public.prayers;
create policy "Allow public read prayers" on public.prayers for select using (true);

drop policy if exists "Allow public insert prayers" on public.prayers;
create policy "Allow public insert prayers" on public.prayers for insert with check (true);

drop policy if exists "Allow public update prayers" on public.prayers;
create policy "Allow public update prayers" on public.prayers for update using (true);

drop policy if exists "Allow public delete prayers" on public.prayers;
create policy "Allow public delete prayers" on public.prayers for delete using (true);
