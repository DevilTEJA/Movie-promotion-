-- CineSutra Production PostgreSQL Schema (Supabase)
-- Enforces UUID PKs, foreign keys, segregated ledgers, and Row Level Security (RLS).

create extension if not exists "pgcrypto";

create table if not exists profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  full_name text not null,
  email text unique,
  mobile text unique,
  city text,
  preferred_languages text[] default array['Telugu','Hindi']::text[],
  privacy_consent_at timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists user_roles (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references profiles(id) on delete cascade,
  role text not null check (role in ('MEMBER','PRODUCER','SUPER_ADMIN','COMPLIANCE_ADMIN','FINANCE_ADMIN','CONTENT_ADMIN')),
  granted_at timestamptz not null default now(),
  unique(user_id, role)
);

create table if not exists producer_profiles (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null unique references profiles(id) on delete cascade,
  production_company text not null,
  cin_or_registration text,
  bio text,
  website_url text,
  created_at timestamptz not null default now()
);

create table if not exists producer_verifications (
  id uuid primary key default gen_random_uuid(),
  producer_id uuid not null references producer_profiles(id) on delete cascade,
  status text not null default 'PENDING' check (status in ('PENDING','VERIFIED','REJECTED','SUSPENDED')),
  document_path text not null, -- private storage bucket path; served via signed URL only
  reviewed_by uuid references profiles(id),
  reviewed_at timestamptz,
  notes text
);

create table if not exists membership_plans (
  id uuid primary key default gen_random_uuid(),
  slug text not null unique,
  name text not null,
  price_inr numeric(10,2) not null check (price_inr >= 0),
  duration_days int not null check (duration_days > 0),
  gst_percent numeric(5,2) not null default 18.00,
  tier_level int not null unique,
  max_members int,
  is_available boolean not null default true,
  benefits jsonb not null default '[]'::jsonb,
  exclusions jsonb not null default '[]'::jsonb,
  terms_text text,
  updated_at timestamptz not null default now()
);

create table if not exists subscriptions (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references profiles(id) on delete cascade,
  plan_id uuid not null references membership_plans(id),
  status text not null check (status in ('PENDING','ACTIVE','EXPIRED','CANCELLED')),
  starts_at timestamptz,
  expires_at timestamptz,
  auto_renew boolean not null default false,
  created_at timestamptz not null default now()
);

create table if not exists digital_membership_cards (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references profiles(id) on delete cascade,
  subscription_id uuid not null references subscriptions(id) on delete cascade,
  card_code text not null unique,
  qr_payload text not null,
  issued_at timestamptz not null default now()
);

create table if not exists movie_categories (
  id uuid primary key default gen_random_uuid(),
  kind text not null check (kind in ('LANGUAGE','GENRE')),
  name text not null,
  unique(kind, name)
);

create table if not exists movie_projects (
  id uuid primary key default gen_random_uuid(),
  producer_id uuid references producer_profiles(id),
  title text not null,
  tagline text,
  language text not null,
  genre text not null,
  release_status text not null,
  approval_status text not null default 'DRAFT'
    check (approval_status in ('DRAFT','SUBMITTED','UNDER_REVIEW','APPROVED','REJECTED','SUSPENDED')),
  release_window text,
  runtime_minutes int,
  director_name text not null,
  synopsis text not null,
  proposed_budget_inr numeric(14,2),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);
create index if not exists idx_movies_approval_lang on movie_projects(approval_status, language);

create table if not exists movie_media (
  id uuid primary key default gen_random_uuid(),
  movie_id uuid not null references movie_projects(id) on delete cascade,
  media_type text not null check (media_type in ('POSTER','BANNER','TRAILER','BTS','DOCUMENT')),
  storage_path text not null,
  is_private boolean not null default false,
  min_tier_level int not null default 1,
  created_at timestamptz not null default now()
);

create table if not exists movie_cast (
  id uuid primary key default gen_random_uuid(),
  movie_id uuid not null references movie_projects(id) on delete cascade,
  person_name text not null,
  role_kind text not null check (role_kind in ('CAST','CREW')),
  credit_title text not null
);

create table if not exists movie_updates (
  id uuid primary key default gen_random_uuid(),
  movie_id uuid not null references movie_projects(id) on delete cascade,
  title text not null,
  body text not null,
  category text not null,
  published_at timestamptz not null default now()
);

create table if not exists promotional_campaigns (
  id uuid primary key default gen_random_uuid(),
  movie_id uuid not null references movie_projects(id) on delete cascade,
  producer_id uuid not null references producer_profiles(id),
  title text not null,
  campaign_type text not null,
  description text,
  target_audience text,
  budget_inr numeric(12,2) not null,
  start_date date,
  end_date date,
  status text not null default 'DRAFT'
    check (status in ('DRAFT','PENDING_APPROVAL','ACTIVE','PAUSED','COMPLETED','REJECTED')),
  reach_count bigint not null default 0,
  engagement_percent numeric(5,2) not null default 0,
  created_at timestamptz not null default now()
);

create table if not exists payment_transactions (
  id uuid primary key default gen_random_uuid(),
  user_id uuid references profiles(id),
  account_ledger text not null check (account_ledger in ('MEMBERSHIP','REWARD','DONATION','SPONSORSHIP','PROMOTION','RESTRICTED_FINANCING')),
  gateway_order_id text unique,
  gateway_payment_id text unique,
  idempotency_key text not null unique,
  base_amount_inr numeric(12,2) not null,
  gst_amount_inr numeric(12,2) not null default 0,
  total_amount_inr numeric(12,2) not null,
  method text,
  status text not null check (status in ('CREATED','PENDING','VERIFIED','FAILED','REFUNDED')),
  signature_verified boolean not null default false,
  created_at timestamptz not null default now()
);

create table if not exists membership_transactions (
  id uuid primary key default gen_random_uuid(),
  subscription_id uuid not null references subscriptions(id),
  payment_transaction_id uuid not null unique references payment_transactions(id)
);

create table if not exists campaign_transactions (
  id uuid primary key default gen_random_uuid(),
  campaign_id uuid not null references promotional_campaigns(id),
  payment_transaction_id uuid not null unique references payment_transactions(id)
);

create table if not exists events (
  id uuid primary key default gen_random_uuid(),
  movie_id uuid references movie_projects(id),
  title text not null,
  city text not null,
  venue text not null,
  event_at timestamptz not null,
  category text not null,
  min_tier_level int not null default 1,
  seats_total int not null,
  is_published boolean not null default false
);

create table if not exists event_bookings (
  id uuid primary key default gen_random_uuid(),
  event_id uuid not null references events(id) on delete cascade,
  user_id uuid not null references profiles(id) on delete cascade,
  status text not null default 'REQUESTED' check (status in ('REQUESTED','CONFIRMED','CANCELLED','WAITLISTED')),
  created_at timestamptz not null default now(),
  unique(event_id, user_id)
);

create table if not exists reward_campaigns (
  id uuid primary key default gen_random_uuid(),
  movie_id uuid not null references movie_projects(id),
  category text not null check (category in ('DONATION','REWARD','SPONSORSHIP')),
  title text not null,
  target_inr numeric(14,2) not null,
  deliverables_text text not null,
  disclaimer_text text not null,
  status text not null default 'UNDER_REVIEW',
  created_at timestamptz not null default now()
);

create table if not exists reward_contributions (
  id uuid primary key default gen_random_uuid(),
  reward_campaign_id uuid not null references reward_campaigns(id),
  user_id uuid not null references profiles(id),
  payment_transaction_id uuid not null unique references payment_transactions(id),
  amount_inr numeric(12,2) not null,
  created_at timestamptz not null default now()
);

-- STRICTLY RESTRICTED FINANCING MODULE (DISABLED BY DEFAULT)
create table if not exists legal_documents (
  id uuid primary key default gen_random_uuid(),
  slug text not null,
  version text not null,
  storage_path text not null,
  uploaded_by uuid references profiles(id),
  created_at timestamptz not null default now(),
  unique(slug, version)
);

create table if not exists legal_approvals (
  id uuid primary key default gen_random_uuid(),
  document_id uuid not null references legal_documents(id),
  compliance_admin_id uuid not null references profiles(id),
  status text not null check (status in ('PENDING','APPROVED','REVOKED')),
  notes text,
  decided_at timestamptz not null default now()
);

create table if not exists funding_offers (
  id uuid primary key default gen_random_uuid(),
  movie_id uuid not null references movie_projects(id),
  legal_approval_id uuid references legal_approvals(id),
  public_offer_enabled boolean not null default false check (public_offer_enabled = false or legal_approval_id is not null),
  document_version text not null,
  status text not null default 'RESTRICTED_DEV_MODE',
  created_at timestamptz not null default now()
);

create table if not exists funding_eligibility (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references profiles(id),
  offer_id uuid not null references funding_offers(id),
  kyc_verified boolean not null default false,
  eligible boolean not null default false,
  reviewed_at timestamptz
);

create table if not exists funding_subscriptions (
  id uuid primary key default gen_random_uuid(),
  offer_id uuid not null references funding_offers(id),
  user_id uuid not null references profiles(id),
  payment_transaction_id uuid unique references payment_transactions(id),
  status text not null default 'BLOCKED_PENDING_CLEARANCE'
);

create table if not exists refunds (
  id uuid primary key default gen_random_uuid(),
  payment_transaction_id uuid not null references payment_transactions(id),
  reason text not null,
  status text not null default 'REQUESTED' check (status in ('REQUESTED','APPROVED','PROCESSED','REJECTED')),
  created_at timestamptz not null default now()
);

create table if not exists invoices (
  id uuid primary key default gen_random_uuid(),
  payment_transaction_id uuid not null unique references payment_transactions(id),
  invoice_number text not null unique,
  gstin_snapshot text,
  storage_path text,
  issued_at timestamptz not null default now()
);

create table if not exists notifications (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references profiles(id) on delete cascade,
  title text not null,
  message text not null,
  channel text not null default 'IN_APP' check (channel in ('IN_APP','EMAIL','SMS','WHATSAPP')),
  is_read boolean not null default false,
  created_at timestamptz not null default now()
);

create table if not exists support_tickets (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references profiles(id),
  category text not null,
  subject text not null,
  message text not null,
  status text not null default 'OPEN',
  created_at timestamptz not null default now()
);

create table if not exists audit_logs (
  id uuid primary key default gen_random_uuid(),
  actor_id uuid references profiles(id),
  actor_role text not null,
  action text not null,
  entity_ref text,
  metadata jsonb default '{}'::jsonb,
  created_at timestamptz not null default now()
);

create table if not exists platform_settings (
  key text primary key,
  value jsonb not null,
  updated_at timestamptz not null default now()
);

-- Enable Row Level Security across private tables
alter table profiles enable row level security;
alter table subscriptions enable row level security;
alter table digital_membership_cards enable row level security;
alter table payment_transactions enable row level security;
alter table notifications enable row level security;
alter table support_tickets enable row level security;
alter table funding_offers enable row level security;
alter table funding_eligibility enable row level security;
alter table funding_subscriptions enable row level security;
alter table audit_logs enable row level security;

create or replace function public.has_role(target_role text)
returns boolean language sql stable security definer as $$
  select exists (
    select 1 from user_roles where user_id = auth.uid() and role = target_role
  );
$$;

-- Example Zero-Trust RLS Policies
create policy "members_read_own_profile" on profiles for select using (id = auth.uid() or public.has_role('SUPER_ADMIN'));
create policy "members_update_own_profile" on profiles for update using (id = auth.uid());
create policy "members_read_own_subs" on subscriptions for select using (user_id = auth.uid() or public.has_role('SUPER_ADMIN'));
create policy "members_read_own_tx" on payment_transactions for select using (user_id = auth.uid() or public.has_role('FINANCE_ADMIN') or public.has_role('SUPER_ADMIN'));
create policy "members_read_own_cards" on digital_membership_cards for select using (user_id = auth.uid());
create policy "restricted_financing_compliance_only" on funding_offers for all using (public.has_role('COMPLIANCE_ADMIN') or public.has_role('SUPER_ADMIN'));
create policy "audit_logs_admin_read" on audit_logs for select using (public.has_role('SUPER_ADMIN') or public.has_role('COMPLIANCE_ADMIN'));
