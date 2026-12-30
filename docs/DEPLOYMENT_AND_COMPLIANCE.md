# CineSutra — Deployment, Payment & Compliance Blueprint

## 1. Environment Variables (Secrets Only — Never Commit Real Keys)
- `SUPABASE_URL` — Public project URL (client-safe)
- `SUPABASE_ANON_KEY` — Public anon key (enforced by RLS)
- `SUPABASE_SERVICE_ROLE_KEY` — **Server/Edge Functions ONLY** (never ship in Android APK or frontend JS)
- `RAZORPAY_KEY_ID` / `RAZORPAY_KEY_SECRET` (or Cashfree equivalents) — Server-side order creation & HMAC webhook verification
- `WHATSAPP_PROVIDER_TOKEN` / `SMS_GATEWAY_KEY` / `EMAIL_PROVIDER_API_KEY` — Server-side notifications

## 2. Server-Side Payment Workflow (Razorpay / Cashfree)
1. Client sends `plan_id` + `idempotency_key` to `POST /functions/v1/create-order`.
2. Edge Function reads authoritative price & GST from `membership_plans` (never trusts client amounts), creates gateway order, persists `payment_transactions` row with status `CREATED`.
3. Gateway Checkout runs in app.
4. Gateway fires signed webhook (`X-Razorpay-Signature` / Cashfree HMAC) to `POST /functions/v1/verify-webhook`.
5. Edge Function verifies HMAC signature, marks `signature_verified = true`, activates `subscriptions`, issues `digital_membership_cards` QR code, writes `invoices` GST record, logs `audit_logs`, and dispatches notifications.
6. Separate payment accounts/ledgers are enforced for `MEMBERSHIP`, `REWARD`, `DONATION`, `SPONSORSHIP`, and `PROMOTION`.

## 3. Restricted Film Financing Safeguards
- Default state: `RESTRICTED_DEV_MODE`, `public_offer_enabled = false`.
- No public checkout, no pooled profit distribution, and no guaranteed returns messaging.
- Unlocking requires a `legal_approvals` row signed by `COMPLIANCE_ADMIN` referencing written specialist legal counsel approval stored in private bucket `legal-docs` (accessed strictly via short-lived signed URLs).

## 4. Testing Checklist
- [ ] Cold launch renders luxury Hero, Featured Films, Upcoming Releases, and 7 Membership Plans
- [ ] Explore search + language + status filters return accurate results and Movie Details navigates back cleanly
- [ ] Demo Checkout creates GST invoice, updates Digital Member Card tier & QR code, and records segregated `MEMBERSHIP` ledger entry
- [ ] Projects screen clearly separates Donation, Reward, Sponsorship, and Hard-Locked Regulated Financing
- [ ] Producer Portal submits new movie project into `SUBMITTED` state; Admin Portal approves it live into catalog
- [ ] Admin Portal edits plan pricing/availability and change reflects immediately in Plans screen

## 5. Backup & Recovery Plan
- Enable Supabase Point-in-Time Recovery (PITR) and automated daily encrypted PostgreSQL snapshots.
- Export `payment_transactions`, `invoices`, and `audit_logs` daily to immutable cold storage for GST & statutory retention compliance.
