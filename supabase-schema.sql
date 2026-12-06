-- 셀모임 기도제목 웹앱 Supabase 테이블 & RLS 정책
-- Supabase 대시보드 > SQL Editor 에서 통째로 실행하면 됩니다. (여러 번 실행해도 안전)

-- 1) 모임
create table if not exists public.prayer_groups (
  id text primary key,
  name text not null,
  created_at timestamptz not null default now()
);

-- 2) 기도제목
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

-- 3) 회원(로그인) 프로필 — Supabase Auth 사용자 1명당 1행
--    provider: 'email' | 'naver' | 'kakao'
--    네이버/카카오 아이디는 <아이디>@naver-id.cellprayer.local 형태의 내부 계정으로 매핑됩니다.
create table if not exists public.prayer_members (
  id text primary key,               -- auth.users.id
  auth_uid uuid,                     -- auth.users.id (RLS 기준)
  provider text not null default 'email',
  login_id text not null,            -- 이메일 또는 네이버/카카오 아이디
  display_name text not null,        -- 이름(닉네임)
  created_at timestamptz not null default now()
);

create index if not exists idx_prayers_group_id on public.prayers(group_id);
create unique index if not exists pm_login_idx on public.prayer_members (provider, lower(login_id));

-- 기본 모임 1개 생성
insert into public.prayer_groups (id, name)
values ('default', '우리 셀모임')
on conflict (id) do nothing;

-- 4) RLS: 모임·기도제목은 공개 링크(비로그인 셀원)도 읽고 쓰기 가능
alter table public.prayer_groups enable row level security;
alter table public.prayers enable row level security;
alter table public.prayer_members enable row level security;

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

-- 회원 프로필은 본인 행만 조회·수정할 수 있습니다. (아이디 목록이 공개되지 않도록)
drop policy if exists "Allow public read members" on public.prayer_members;
drop policy if exists "Allow public insert members" on public.prayer_members;
drop policy if exists "Allow public update members" on public.prayer_members;
drop policy if exists "read own member" on public.prayer_members;
drop policy if exists "insert own member" on public.prayer_members;
drop policy if exists "update own member" on public.prayer_members;

create policy "read own member" on public.prayer_members for select to authenticated using (auth.uid() = auth_uid);
create policy "insert own member" on public.prayer_members for insert to authenticated with check (auth.uid() = auth_uid);
create policy "update own member" on public.prayer_members for update to authenticated using (auth.uid() = auth_uid) with check (auth.uid() = auth_uid);

-- 5) Data API 권한 (테이블을 SQL Editor로 만들면 자동 부여되지 않습니다)
grant usage on schema public to anon, authenticated;
grant all on all tables in schema public to anon, authenticated;
alter default privileges in schema public grant all on tables to anon, authenticated;

-- 회원 프로필 테이블은 로그인한 사용자만 접근
revoke all on public.prayer_members from anon;
grant select, insert, update on public.prayer_members to authenticated;
