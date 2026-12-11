-- La base de datos genera el identificador y la fecha de creación del informe.
revoke insert on public.patient_nps_reports from authenticated;
grant insert (patient_id, author_id, author_name, report_date, content)
  on public.patient_nps_reports to authenticated;
