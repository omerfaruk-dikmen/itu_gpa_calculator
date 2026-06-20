-- Run once in Supabase SQL Editor after importing the catalog data.
alter table public.programs enable row level security;
alter table public.plans enable row level security;
alter table public.plan_courses enable row level security;
alter table public.user_profiles enable row level security;
alter table public.user_grades enable row level security;

grant usage on schema public to authenticated;
grant select on public.programs, public.plans, public.plan_courses to authenticated;
grant select, insert, update on public.user_profiles to authenticated;
grant select, insert, update, delete on public.user_grades to authenticated;

drop policy if exists "Authenticated users can read programs" on public.programs;
create policy "Authenticated users can read programs"
on public.programs for select to authenticated using (true);

drop policy if exists "Authenticated users can read plans" on public.plans;
create policy "Authenticated users can read plans"
on public.plans for select to authenticated using (true);

drop policy if exists "Authenticated users can read plan courses" on public.plan_courses;
create policy "Authenticated users can read plan courses"
on public.plan_courses for select to authenticated using (true);

drop policy if exists "Users can read own profile" on public.user_profiles;
create policy "Users can read own profile"
on public.user_profiles for select to authenticated
using ((select auth.uid()) = user_id);

drop policy if exists "Users can insert own profile" on public.user_profiles;
create policy "Users can insert own profile"
on public.user_profiles for insert to authenticated
with check ((select auth.uid()) = user_id);

drop policy if exists "Users can update own profile" on public.user_profiles;
create policy "Users can update own profile"
on public.user_profiles for update to authenticated
using ((select auth.uid()) = user_id)
with check ((select auth.uid()) = user_id);

drop policy if exists "Users can read own grades" on public.user_grades;
create policy "Users can read own grades"
on public.user_grades for select to authenticated
using ((select auth.uid()) = user_id);

drop policy if exists "Users can insert own grades" on public.user_grades;
create policy "Users can insert own grades"
on public.user_grades for insert to authenticated
with check ((select auth.uid()) = user_id);

drop policy if exists "Users can update own grades" on public.user_grades;
create policy "Users can update own grades"
on public.user_grades for update to authenticated
using ((select auth.uid()) = user_id)
with check ((select auth.uid()) = user_id);

drop policy if exists "Users can delete own grades" on public.user_grades;
create policy "Users can delete own grades"
on public.user_grades for delete to authenticated
using ((select auth.uid()) = user_id);

select count(*) as imported_program_count from public.programs;

select tablename, policyname, roles, cmd
from pg_policies
where schemaname = 'public'
  and tablename in ('programs', 'plans', 'plan_courses')
order by tablename, policyname;
