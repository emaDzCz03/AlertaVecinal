-- =====================================================================
-- AlertaVecinal: esquema, seguridad (RLS) y funciones de Supabase
-- Ejecutar completo en: Supabase -> SQL Editor
-- Es seguro volver a ejecutarlo (usa "if not exists" y "on conflict").
-- =====================================================================

-- 1. Extensión para consultas geográficas
create extension if not exists postgis;

-- 2. Reportes ciudadanos
create table if not exists public.incident_reports (
  id uuid primary key default gen_random_uuid(),
  title text not null check (char_length(title) between 1 and 120),
  description text not null check (char_length(description) >= 10),
  category text not null check (category in ('BACHE','ALUMBRADO','BASURA','INSEGURIDAD','FUGA_AGUA','OTRO')),
  status text not null default 'PENDIENTE' check (status in ('PENDIENTE','EN_REVISION','RESUELTO')),
  latitude double precision not null check (latitude between -90 and 90),
  longitude double precision not null check (longitude between -180 and 180),
  photo_url text,
  author_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
  votes integer not null default 0,
  created_at timestamptz not null default now()
);

-- Índice espacial sobre la misma expresión que usa la consulta de cercanía
create index if not exists incident_reports_geo_idx
  on public.incident_reports
  using gist ((st_makepoint(longitude, latitude)::geography));

-- 3. Votos: la clave compuesta impide votar dos veces el mismo reporte
create table if not exists public.incident_votes (
  report_id uuid not null references public.incident_reports(id) on delete cascade,
  user_id uuid not null references auth.users(id) on delete cascade,
  created_at timestamptz not null default now(),
  primary key (report_id, user_id)
);

-- 4. Contador de votos sincronizado
-- security definer: el trigger necesita actualizar reportes aunque el usuario no tenga permiso directo
create or replace function public.bump_votes()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  if tg_op = 'INSERT' then
    update public.incident_reports set votes = votes + 1 where id = new.report_id;
  elsif tg_op = 'DELETE' then
    update public.incident_reports set votes = votes - 1 where id = old.report_id;
  end if;
  return null;
end;
$$;

drop trigger if exists incident_votes_count on public.incident_votes;
create trigger incident_votes_count
after insert or delete on public.incident_votes
for each row execute function public.bump_votes();

-- 5. Consulta por proximidad (radio en km)
create or replace function public.nearby_incidents(
  lat double precision,
  lng double precision,
  radius_km double precision
)
returns setof public.incident_reports
language sql
stable
as $$
  select *
  from public.incident_reports
  where st_dwithin(
    st_makepoint(longitude, latitude)::geography,
    st_makepoint(lng, lat)::geography,
    radius_km * 1000
  )
  order by created_at desc
  limit 200;
$$;

-- 6. Permisos de tabla (requeridos además de RLS)
grant usage on schema public to anon, authenticated;
grant select on public.incident_reports to anon, authenticated;
grant select on public.incident_votes to anon, authenticated;
grant insert on public.incident_reports to authenticated;
grant insert, delete on public.incident_votes to authenticated;
grant execute on function public.nearby_incidents(double precision, double precision, double precision)
  to anon, authenticated;

-- 7. Seguridad por filas (RLS)
alter table public.incident_reports enable row level security;
alter table public.incident_votes enable row level security;

drop policy if exists "reportes visibles para todos" on public.incident_reports;
create policy "reportes visibles para todos"
  on public.incident_reports for select using (true);

drop policy if exists "autenticados crean sus reportes" on public.incident_reports;
create policy "autenticados crean sus reportes"
  on public.incident_reports for insert to authenticated
  with check (auth.uid() = author_id);

drop policy if exists "votos visibles para todos" on public.incident_votes;
create policy "votos visibles para todos"
  on public.incident_votes for select using (true);

drop policy if exists "votar una vez y no en propio reporte" on public.incident_votes;
create policy "votar una vez y no en propio reporte"
  on public.incident_votes for insert to authenticated
  with check (
    auth.uid() = user_id
    and not exists (
      select 1 from public.incident_reports r
      where r.id = report_id and r.author_id = auth.uid()
    )
  );

drop policy if exists "quitar mi voto" on public.incident_votes;
create policy "quitar mi voto"
  on public.incident_votes for delete to authenticated
  using (auth.uid() = user_id);

-- No existe política de UPDATE para reportes: el estado (Pendiente, En revisión, Resuelto)
-- lo cambia el administrador desde el panel de Supabase, no el ciudadano.

-- 8. Bucket público de fotos. Cada usuario sube solo dentro de su carpeta: {auth.uid()}/archivo.jpg
insert into storage.buckets (id, name, public)
values ('incident-photos', 'incident-photos', true)
on conflict (id) do nothing;

drop policy if exists "subir fotos en mi carpeta" on storage.objects;
create policy "subir fotos en mi carpeta"
  on storage.objects for insert to authenticated
  with check (
    bucket_id = 'incident-photos'
    and (storage.foldername(name))[1] = auth.uid()::text
  );

-- 9. Tiempo real: publica los cambios de reportes y votos
do $$
begin
  if not exists (select 1 from pg_publication_tables
                 where pubname = 'supabase_realtime' and tablename = 'incident_reports') then
    alter publication supabase_realtime add table public.incident_reports;
  end if;
  if not exists (select 1 from pg_publication_tables
                 where pubname = 'supabase_realtime' and tablename = 'incident_votes') then
    alter publication supabase_realtime add table public.incident_votes;
  end if;
end $$;
