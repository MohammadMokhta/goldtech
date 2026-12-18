-- GoldTech initial database schema (PostgreSQL / Supabase)
-- Apply with: supabase db push   OR run this file in the Supabase SQL editor.
-- The Android client only uses the anon key. Never put the service_role key in the app.

create table if not exists public.profiles (
    id uuid primary key references auth.users(id) on delete cascade,
    full_name text not null check (char_length(trim(full_name)) >= 3),
    phone text not null unique check (phone ~ '^09[0-9]{9}$'),
    email text,
    role text not null default 'CUSTOMER' check (role in ('CUSTOMER', 'TECHNICIAN', 'ADMIN')),
    avatar_url text,
    is_active boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.technician_profiles (
    user_id uuid primary key references public.profiles(id) on delete cascade,
    full_name text not null,
    phone text not null,
    specialty text not null,
    experience_years integer not null default 0 check (experience_years between 0 and 60),
    bio text not null default '',
    city text not null,
    national_id text not null check (national_id ~ '^[0-9]{10}$'),
    license_number text not null,
    verification_status text not null default 'NOT_SUBMITTED'
        check (verification_status in ('NOT_SUBMITTED', 'PENDING', 'APPROVED', 'REJECTED')),
    rejection_reason text,
    rating numeric(2, 1) not null default 0 check (rating between 0 and 5),
    completed_jobs integer not null default 0 check (completed_jobs >= 0),
    submitted_at timestamptz,
    reviewed_at timestamptz,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table if not exists public.technician_documents (
    id uuid primary key default gen_random_uuid(),
    technician_id uuid not null references public.profiles(id) on delete cascade,
    title text not null,
    document_type text not null default 'other',
    file_path text not null,
    status text not null default 'PENDING' check (status in ('PENDING', 'APPROVED', 'REJECTED')),
    uploaded_at timestamptz not null default now(),
    reviewed_at timestamptz
);
create index if not exists idx_technician_documents_technician on public.technician_documents(technician_id);

create table if not exists public.categories (
    id uuid primary key default gen_random_uuid(),
    name text not null,
    slug text not null unique,
    icon text not null default 'category',
    sort_order integer not null default 0,
    is_active boolean not null default true,
    created_at timestamptz not null default now()
);

create table if not exists public.products (
    id uuid primary key default gen_random_uuid(),
    category_id uuid not null references public.categories(id) on delete restrict,
    name text not null check (char_length(trim(name)) >= 3),
    brand text not null,
    model text not null,
    description text not null default '',
    specifications jsonb not null default '{}'::jsonb,
    price_toman bigint not null check (price_toman >= 0),
    stock integer not null default 0 check (stock >= 0),
    rating numeric(2, 1) not null default 0 check (rating between 0 and 5),
    review_count integer not null default 0 check (review_count >= 0),
    is_featured boolean not null default false,
    is_active boolean not null default true,
    sales_count integer not null default 0 check (sales_count >= 0),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create index if not exists idx_products_category on public.products(category_id);
create index if not exists idx_products_featured on public.products(is_featured) where is_active;
create index if not exists idx_products_active on public.products(is_active);

create table if not exists public.product_images (
    id uuid primary key default gen_random_uuid(),
    product_id uuid not null references public.products(id) on delete cascade,
    url text not null,
    storage_path text,
    sort_order integer not null default 0,
    created_at timestamptz not null default now()
);
create index if not exists idx_product_images_product on public.product_images(product_id);

create table if not exists public.favorites (
    user_id uuid not null references public.profiles(id) on delete cascade,
    product_id uuid not null references public.products(id) on delete cascade,
    created_at timestamptz not null default now(),
    primary key (user_id, product_id)
);

create table if not exists public.cart_items (
    user_id uuid not null references public.profiles(id) on delete cascade,
    product_id uuid not null references public.products(id) on delete cascade,
    quantity integer not null default 1 check (quantity between 1 and 99),
    added_at timestamptz not null default now(),
    primary key (user_id, product_id)
);

create table if not exists public.recently_viewed (
    user_id uuid not null references public.profiles(id) on delete cascade,
    product_id uuid not null references public.products(id) on delete cascade,
    viewed_at timestamptz not null default now(),
    primary key (user_id, product_id)
);

create table if not exists public.addresses (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.profiles(id) on delete cascade,
    title text not null,
    recipient_name text not null,
    phone text not null check (phone ~ '^09[0-9]{9}$'),
    province text not null,
    city text not null,
    street text not null,
    postal_code text,
    is_default boolean not null default false,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create index if not exists idx_addresses_user on public.addresses(user_id);

create table if not exists public.service_categories (
    id uuid primary key default gen_random_uuid(),
    name text not null,
    slug text not null unique,
    icon text not null default 'build',
    description text not null default '',
    base_price bigint not null default 0 check (base_price >= 0),
    is_active boolean not null default true,
    created_at timestamptz not null default now()
);

create table if not exists public.service_requests (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.profiles(id) on delete cascade,
    service_category_id uuid not null references public.service_categories(id) on delete restrict,
    equipment_type text not null,
    brand text not null,
    model text not null,
    problem_description text not null check (char_length(trim(problem_description)) >= 10),
    images text[] not null default '{}',
    address_text text not null,
    preferred_date date not null,
    preferred_time text not null,
    status text not null default 'PENDING'
        check (status in ('PENDING', 'ACCEPTED', 'IN_PROGRESS', 'COMPLETED', 'REJECTED', 'CANCELLED')),
    technician_id uuid references public.profiles(id) on delete set null,
    technician_name text,
    price_estimate bigint not null default 0 check (price_estimate >= 0),
    rejection_reason text,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    constraint service_assigned_when_active check (
        status not in ('ACCEPTED', 'IN_PROGRESS', 'COMPLETED') or technician_id is not null
    )
);
create index if not exists idx_service_requests_user on public.service_requests(user_id);
create index if not exists idx_service_requests_technician on public.service_requests(technician_id);
create index if not exists idx_service_requests_status on public.service_requests(status);
create index if not exists idx_service_requests_pending on public.service_requests(status, created_at) where status = 'PENDING';

create table if not exists public.service_assignments (
    id uuid primary key default gen_random_uuid(),
    request_id uuid not null unique references public.service_requests(id) on delete cascade,
    technician_id uuid not null references public.profiles(id) on delete cascade,
    assigned_at timestamptz not null default now(),
    completed_at timestamptz
);
create index if not exists idx_service_assignments_technician on public.service_assignments(technician_id);

create table if not exists public.listings (
    id uuid primary key default gen_random_uuid(),
    seller_id uuid not null references public.profiles(id) on delete cascade,
    title text not null check (char_length(trim(title)) >= 5),
    category text not null,
    brand text not null,
    model text not null,
    year integer not null check (year between 1900 and 2100),
    condition text not null,
    description text not null check (char_length(trim(description)) >= 20),
    price_toman bigint not null check (price_toman > 0),
    city text not null,
    status text not null default 'PENDING' check (status in ('PENDING', 'APPROVED', 'REJECTED', 'SOLD', 'ARCHIVED')),
    rejection_reason text,
    views_count integer not null default 0 check (views_count >= 0),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create index if not exists idx_listings_seller on public.listings(seller_id);
create index if not exists idx_listings_status on public.listings(status);
create index if not exists idx_listings_approved on public.listings(status, created_at desc) where status = 'APPROVED';

create table if not exists public.listing_images (
    id uuid primary key default gen_random_uuid(),
    listing_id uuid not null references public.listings(id) on delete cascade,
    url text not null,
    storage_path text,
    sort_order integer not null default 0,
    created_at timestamptz not null default now()
);
create index if not exists idx_listing_images_listing on public.listing_images(listing_id);

create table if not exists public.orders (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.profiles(id) on delete restrict,
    status text not null default 'PAID' check (status in ('PAYMENT_FAILED', 'PAID', 'PROCESSING', 'SHIPPED', 'DELIVERED', 'CANCELLED')),
    payment_status text not null default 'SUCCESS' check (payment_status in ('PENDING', 'SUCCESS', 'FAILED')),
    subtotal bigint not null check (subtotal >= 0),
    shipping bigint not null default 0 check (shipping >= 0),
    total bigint not null check (total >= 0),
    tracking_code text not null unique,
    idempotency_key text not null unique,
    address_snapshot jsonb not null,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);
create index if not exists idx_orders_user on public.orders(user_id);
create index if not exists idx_orders_status on public.orders(status);
create index if not exists idx_orders_idempotency on public.orders(idempotency_key);

create table if not exists public.order_items (
    id uuid primary key default gen_random_uuid(),
    order_id uuid not null references public.orders(id) on delete cascade,
    product_id uuid references public.products(id) on delete set null,
    product_name text not null,
    image_url text,
    unit_price bigint not null check (unit_price >= 0),
    quantity integer not null check (quantity > 0),
    line_total bigint generated always as (unit_price * quantity) stored
);
create index if not exists idx_order_items_order on public.order_items(order_id);

create table if not exists public.payments (
    id uuid primary key default gen_random_uuid(),
    order_id uuid not null references public.orders(id) on delete cascade,
    user_id uuid not null references public.profiles(id) on delete restrict,
    amount bigint not null check (amount > 0),
    status text not null default 'PENDING' check (status in ('PENDING', 'SUCCESS', 'FAILED')),
    gateway text not null default 'mock',
    reference_id text not null,
    idempotency_key text not null unique,
    failure_reason text,
    created_at timestamptz not null default now()
);
create index if not exists idx_payments_order on public.payments(order_id);
create index if not exists idx_payments_user on public.payments(user_id);

create table if not exists public.reviews (
    id uuid primary key default gen_random_uuid(),
    product_id uuid not null references public.products(id) on delete cascade,
    user_id uuid references public.profiles(id) on delete set null,
    rating integer not null check (rating between 1 and 5),
    comment text not null default '',
    created_at timestamptz not null default now()
);
create index if not exists idx_reviews_product on public.reviews(product_id);
create unique index if not exists uq_reviews_product_user on public.reviews(product_id, user_id) where user_id is not null;

create table if not exists public.notifications (
    id uuid primary key default gen_random_uuid(),
    user_id uuid not null references public.profiles(id) on delete cascade,
    title text not null,
    body text not null,
    type text not null check (type in ('ORDER', 'SERVICE', 'SERVICE_STATUS', 'LISTING', 'PAYMENT', 'TECHNICIAN', 'SYSTEM')),
    is_read boolean not null default false,
    related_id text,
    created_at timestamptz not null default now()
);
create index if not exists idx_notifications_user on public.notifications(user_id, created_at desc);
create index if not exists idx_notifications_unread on public.notifications(user_id) where not is_read;

create table if not exists public.audit_logs (
    id uuid primary key default gen_random_uuid(),
    actor_id uuid references public.profiles(id) on delete set null,
    actor_name text not null,
    action text not null,
    entity_type text not null,
    entity_id text not null,
    metadata jsonb not null default '{}'::jsonb,
    created_at timestamptz not null default now()
);
create index if not exists idx_audit_logs_created on public.audit_logs(created_at desc);
create index if not exists idx_audit_logs_entity on public.audit_logs(entity_type, entity_id);
