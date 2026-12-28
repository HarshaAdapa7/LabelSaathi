-- AarogyaSathi Supabase (PostgreSQL) Schema
-- Hardened with per-command RLS policies, user_id ownership, indexes, and explicit grants.

-- 1. Patient Profiles
create table if not exists public.patient_profiles (
    phone_number text primary key,
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    full_name text not null,
    selected_sim_slot text default '',
    blood_group text default '',
    age integer default 0,
    gender text default '',
    updated_at timestamptz not null default now()
);
create index if not exists idx_patient_profiles_user_id on public.patient_profiles (user_id);

-- 2. Doctors directory (public read-only)
create table if not exists public.doctors (
    id text primary key,
    name text not null,
    specialization text not null,
    hospital_name text not null,
    contact_phone text default '',
    available_hours text default '09:00 AM - 05:00 PM',
    is_available boolean not null default true,
    latitude double precision default 0,
    longitude double precision default 0,
    location_name text default '',
    created_at timestamptz not null default now()
);
create index if not exists idx_doctors_specialization on public.doctors (specialization);

-- 3. Medications
create table if not exists public.medications (
    id text primary key,
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    patient_phone text not null,
    medicine_name text not null,
    dosage text not null default '1 dose',
    frequency text not null default 'DAILY',
    time_string text not null,
    start_date text not null,
    end_date text default '',
    notes text default '',
    is_active boolean not null default true,
    updated_at timestamptz not null default now()
);
create index if not exists idx_medications_user_id on public.medications (user_id);
create index if not exists idx_medications_patient_phone on public.medications (patient_phone);

-- 4. Appointments
create table if not exists public.appointments (
    id text primary key,
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    patient_phone text not null,
    doctor_name text not null,
    specialty text default '',
    hospital_clinic_name text default '',
    appointment_date text not null,
    appointment_time text not null,
    patient_name text default '',
    patient_location text default '',
    disease_description text default '',
    notes text default '',
    status text not null default 'PENDING',
    is_completed boolean not null default false,
    updated_at timestamptz not null default now()
);
create index if not exists idx_appointments_user_id on public.appointments (user_id);
create index if not exists idx_appointments_patient_phone on public.appointments (patient_phone);
create index if not exists idx_appointments_status on public.appointments (status);

-- 5. Checkups
create table if not exists public.checkups (
    id text primary key,
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    patient_phone text not null,
    checkup_type text not null,
    doctor_name text default '',
    hospital_clinic_name text default '',
    checkup_date text not null,
    checkup_time text not null,
    intervals_config text default '30d,7d,1d,1h',
    notes text default '',
    is_completed boolean not null default false,
    updated_at timestamptz not null default now()
);
create index if not exists idx_checkups_user_id on public.checkups (user_id);
create index if not exists idx_checkups_patient_phone on public.checkups (patient_phone);

-- 6. Medical Reports / Scanned Documents
create table if not exists public.medical_reports (
    id text primary key,
    user_id uuid not null default auth.uid() references auth.users(id) on delete cascade,
    patient_phone text not null,
    document_title text not null,
    category text not null default 'LAB_REPORT',
    hospital_or_lab_name text default '',
    prescribing_doctor text default '',
    extraction_date text default '',
    ocr_confidence_percent real default 98.5,
    document_scan_url text default '',
    clinical_diagnosis text default '',
    findings jsonb not null default '[]'::jsonb,
    doctor_advice text default '',
    raw_extracted_text text default '',
    updated_at timestamptz not null default now()
);
create index if not exists idx_medical_reports_user_id on public.medical_reports (user_id);
create index if not exists idx_medical_reports_patient_phone on public.medical_reports (patient_phone);

-- Explicit Data API role grants (with RLS enforced on every table)
grant usage on schema public to anon, authenticated;
grant select on table public.doctors to anon, authenticated;
grant select, insert, update, delete on table public.patient_profiles to authenticated;
grant select, insert, update, delete on table public.medications to authenticated;
grant select, insert, update, delete on table public.appointments to authenticated;
grant select, insert, update, delete on table public.checkups to authenticated;
grant select, insert, update, delete on table public.medical_reports to authenticated;

-- Enable Row Level Security (RLS) on every exposed table
alter table public.patient_profiles enable row level security;
alter table public.doctors enable row level security;
alter table public.medications enable row level security;
alter table public.appointments enable row level security;
alter table public.checkups enable row level security;
alter table public.medical_reports enable row level security;

-- Doctors: public read-only directory
drop policy if exists "doctors_public_read" on public.doctors;
create policy "doctors_public_read" on public.doctors
    for select to anon, authenticated
    using (true);

-- Patient Profiles: owner-only per-command policies
drop policy if exists "patient_profiles_auth_all" on public.patient_profiles;
drop policy if exists "patient_profiles_select_own" on public.patient_profiles;
drop policy if exists "patient_profiles_insert_own" on public.patient_profiles;
drop policy if exists "patient_profiles_update_own" on public.patient_profiles;
drop policy if exists "patient_profiles_delete_own" on public.patient_profiles;
create policy "patient_profiles_select_own" on public.patient_profiles
    for select to authenticated
    using ((select auth.uid()) = user_id);
create policy "patient_profiles_insert_own" on public.patient_profiles
    for insert to authenticated
    with check ((select auth.uid()) = user_id);
create policy "patient_profiles_update_own" on public.patient_profiles
    for update to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);
create policy "patient_profiles_delete_own" on public.patient_profiles
    for delete to authenticated
    using ((select auth.uid()) = user_id);

-- Medications: owner-only per-command policies
drop policy if exists "medications_auth_all" on public.medications;
drop policy if exists "medications_select_own" on public.medications;
drop policy if exists "medications_insert_own" on public.medications;
drop policy if exists "medications_update_own" on public.medications;
drop policy if exists "medications_delete_own" on public.medications;
create policy "medications_select_own" on public.medications
    for select to authenticated
    using ((select auth.uid()) = user_id);
create policy "medications_insert_own" on public.medications
    for insert to authenticated
    with check ((select auth.uid()) = user_id);
create policy "medications_update_own" on public.medications
    for update to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);
create policy "medications_delete_own" on public.medications
    for delete to authenticated
    using ((select auth.uid()) = user_id);

-- Appointments: owner-only per-command policies
drop policy if exists "appointments_auth_all" on public.appointments;
drop policy if exists "appointments_select_own" on public.appointments;
drop policy if exists "appointments_insert_own" on public.appointments;
drop policy if exists "appointments_update_own" on public.appointments;
drop policy if exists "appointments_delete_own" on public.appointments;
create policy "appointments_select_own" on public.appointments
    for select to authenticated
    using ((select auth.uid()) = user_id);
create policy "appointments_insert_own" on public.appointments
    for insert to authenticated
    with check ((select auth.uid()) = user_id);
create policy "appointments_update_own" on public.appointments
    for update to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);
create policy "appointments_delete_own" on public.appointments
    for delete to authenticated
    using ((select auth.uid()) = user_id);

-- Checkups: owner-only per-command policies
drop policy if exists "checkups_select_own" on public.checkups;
drop policy if exists "checkups_insert_own" on public.checkups;
drop policy if exists "checkups_update_own" on public.checkups;
drop policy if exists "checkups_delete_own" on public.checkups;
create policy "checkups_select_own" on public.checkups
    for select to authenticated
    using ((select auth.uid()) = user_id);
create policy "checkups_insert_own" on public.checkups
    for insert to authenticated
    with check ((select auth.uid()) = user_id);
create policy "checkups_update_own" on public.checkups
    for update to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);
create policy "checkups_delete_own" on public.checkups
    for delete to authenticated
    using ((select auth.uid()) = user_id);

-- Medical Reports: owner-only per-command policies
drop policy if exists "medical_reports_auth_all" on public.medical_reports;
drop policy if exists "medical_reports_select_own" on public.medical_reports;
drop policy if exists "medical_reports_insert_own" on public.medical_reports;
drop policy if exists "medical_reports_update_own" on public.medical_reports;
drop policy if exists "medical_reports_delete_own" on public.medical_reports;
create policy "medical_reports_select_own" on public.medical_reports
    for select to authenticated
    using ((select auth.uid()) = user_id);
create policy "medical_reports_insert_own" on public.medical_reports
    for insert to authenticated
    with check ((select auth.uid()) = user_id);
create policy "medical_reports_update_own" on public.medical_reports
    for update to authenticated
    using ((select auth.uid()) = user_id)
    with check ((select auth.uid()) = user_id);
create policy "medical_reports_delete_own" on public.medical_reports
    for delete to authenticated
    using ((select auth.uid()) = user_id);

-- Seed sample doctor record
insert into public.doctors (id, name, specialization, hospital_name, contact_phone, available_hours, is_available, latitude, longitude, location_name)
values (
    'd4',
    'Dr. Kumar',
    'Skin Care Specialist',
    'Skin Wellness Center',
    '+91 9014353991',
    '09:00 AM - 07:00 PM',
    true,
    17.4401,
    78.3489,
    'Gachibowli'
)
on conflict (id) do nothing;
