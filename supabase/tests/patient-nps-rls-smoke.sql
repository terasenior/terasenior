-- Prueba transaccional con una ficha temporal: no deja pacientes ni informes guardados.
begin;

select set_config('nps_test.actor', (select id::text from public.user_profiles where is_active and role_id in ('TERAPEUTA', 'ADMIN_CENTRO') and entity_id is not null order by id limit 1), true);
select set_config('nps_test.other_actor', (select id::text from public.user_profiles where is_active and role_id in ('TERAPEUTA', 'ADMIN_CENTRO') and entity_id is not null and entity_id <> (select entity_id from public.user_profiles where id = current_setting('nps_test.actor')::uuid) order by id limit 1), true);
select set_config('nps_test.patient', gen_random_uuid()::text, true);

insert into public.patients (id, entity_id, first_name, last_name)
select current_setting('nps_test.patient')::uuid, entity_id, 'Prueba', 'Temporal'
from public.user_profiles where id = current_setting('nps_test.actor')::uuid;

set local role authenticated;
select set_config('request.jwt.claim.sub', current_setting('nps_test.actor'), true);

insert into public.patient_nps_reports (patient_id, author_id, author_name, report_date, content)
values (current_setting('nps_test.patient')::uuid, current_setting('nps_test.actor')::uuid, 'Prueba temporal', '2026-01-01', '{"patientName":"Prueba temporal"}'::jsonb);

do $$
begin
  if (select count(*) from public.patient_nps_reports where patient_id = current_setting('nps_test.patient')::uuid) <> 1 then
    raise exception 'El profesional autorizado no puede recuperar su informe';
  end if;
  begin
    insert into public.patient_nps_reports (patient_id, author_id, author_name, report_date, content)
    values (current_setting('nps_test.patient')::uuid, current_setting('nps_test.other_actor')::uuid, 'Prueba temporal', '2026-01-01', '{}'::jsonb);
    raise exception 'Se ha permitido suplantar la autoría';
  exception when insufficient_privilege then null;
  end;
end $$;

select set_config('request.jwt.claim.sub', current_setting('nps_test.other_actor'), true);
do $$
begin
  if exists (select 1 from public.patient_nps_reports where patient_id = current_setting('nps_test.patient')::uuid) then
    raise exception 'Un profesional de otro centro puede leer el informe';
  end if;
  begin
    insert into public.patient_nps_reports (patient_id, author_id, author_name, report_date, content)
    values (current_setting('nps_test.patient')::uuid, current_setting('nps_test.other_actor')::uuid, 'Prueba temporal', '2026-01-01', '{}'::jsonb);
    raise exception 'Un profesional de otro centro puede crear un informe';
  exception when insufficient_privilege then null;
  end;
end $$;

rollback;
select 'Pruebas de acceso superadas; datos temporales revertidos' as resultado;
