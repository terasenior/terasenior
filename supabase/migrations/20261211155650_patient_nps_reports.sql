-- Informes firmados: se guardan por separado y contienen una instantánea del contenido impreso.
create table public.patient_nps_reports (
  id uuid primary key default gen_random_uuid(),
  patient_id uuid not null references public.patients(id) on delete cascade,
  author_id uuid not null references auth.users(id),
  author_name text not null check (length(btrim(author_name)) > 0),
  report_date date not null,
  content jsonb not null check (jsonb_typeof(content) = 'object'),
  created_at timestamptz not null default now()
);

create index patient_nps_reports_patient_date_idx
  on public.patient_nps_reports(patient_id, report_date desc, created_at desc);

alter table public.patient_nps_reports enable row level security;
revoke all on public.patient_nps_reports from public, anon, authenticated;
grant select, insert on public.patient_nps_reports to authenticated;

create policy patient_nps_reports_select_authorized on public.patient_nps_reports
  for select to authenticated using (
    exists (select 1 from public.patients p
      where p.id = patient_nps_reports.patient_id and public.can_read_entity(p.entity_id))
  );

create policy patient_nps_reports_insert_authorized on public.patient_nps_reports
  for insert to authenticated with check (
    author_id = (select auth.uid())
    and exists (select 1 from public.patients p
      where p.id = patient_nps_reports.patient_id and public.can_write_clinical_entity(p.entity_id))
  );
