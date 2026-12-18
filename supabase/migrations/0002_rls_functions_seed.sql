-- GoldTech: row level security, triggers, atomic RPCs and storage policies.
-- Security model: the Android app uses only the anon key + Supabase Auth JWT.
-- Critical operations (service acceptance, order/payment, moderation) run in SECURITY DEFINER RPCs.

-- =====================================================================
-- Helpers
-- =====================================================================

create or replace function public.is_admin()
returns boolean
language sql
stable
security definer
set search_path = public
as $$
    select exists (
        select 1 from public.profiles
        where id = auth.uid() and role = 'ADMIN' and is_active = true
    );
$$;

create or replace function public.current_user_role()
returns text
language sql
stable
security definer
set search_path = public
as $$
    select role from public.profiles where id = auth.uid();
$$;

create or replace function public.set_updated_at()
returns trigger
language plpgsql
as $$
begin
    new.updated_at := now();
    return new;
end;
$$;

do $$
declare
    t text;
begin
    foreach t in array array[
        'profiles', 'technician_profiles', 'products', 'addresses',
        'service_requests', 'listings', 'orders'
    ] loop
        execute format('drop trigger if exists trg_%1$s_updated_at on public.%1$I', t);
        execute format(
            'create trigger trg_%1$s_updated_at before update on public.%1$I for each row execute function public.set_updated_at()',
            t
        );
    end loop;
end;
$$;

-- =====================================================================
-- New auth user -> profile
-- =====================================================================

create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
    v_full_name text;
    v_phone text;
begin
    v_full_name := coalesce(nullif(trim(new.raw_user_meta_data ->> 'full_name'), ''), 'کاربر گلدتک');
    v_phone := coalesce(nullif(trim(new.raw_user_meta_data ->> 'phone'), ''), nullif(trim(new.phone), ''));
    if v_phone is null or v_phone !~ '^09[0-9]{9}$' then
        -- Fall back to a deterministic placeholder so the trigger never blocks auth;
        -- the app always sends a valid Iranian mobile number in metadata.
        v_phone := '09' || lpad((abs(hashtext(new.id::text)) % 1000000000)::text, 9, '0');
    end if;
    insert into public.profiles (id, full_name, phone, email, role)
    values (new.id, v_full_name, v_phone, new.email, 'CUSTOMER')
    on conflict (id) do nothing;
    return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
    after insert on auth.users
    for each row execute function public.handle_new_user();

-- =====================================================================
-- Row Level Security
-- =====================================================================

alter table public.profiles enable row level security;
alter table public.technician_profiles enable row level security;
alter table public.technician_documents enable row level security;
alter table public.categories enable row level security;
alter table public.products enable row level security;
alter table public.product_images enable row level security;
alter table public.favorites enable row level security;
alter table public.cart_items enable row level security;
alter table public.recently_viewed enable row level security;
alter table public.addresses enable row level security;
alter table public.service_categories enable row level security;
alter table public.service_requests enable row level security;
alter table public.service_assignments enable row level security;
alter table public.listings enable row level security;
alter table public.listing_images enable row level security;
alter table public.orders enable row level security;
alter table public.order_items enable row level security;
alter table public.payments enable row level security;
alter table public.reviews enable row level security;
alter table public.notifications enable row level security;
alter table public.audit_logs enable row level security;

-- profiles
drop policy if exists "profiles_select_own_or_admin" on public.profiles;
create policy "profiles_select_own_or_admin" on public.profiles
    for select using (id = auth.uid() or public.is_admin());

drop policy if exists "profiles_update_own_or_admin" on public.profiles;
create policy "profiles_update_own_or_admin" on public.profiles
    for update using (id = auth.uid() or public.is_admin())
    with check (
        public.is_admin()
        or (id = auth.uid() and role = public.current_user_role())
    );

-- technician_profiles
drop policy if exists "technician_profiles_select" on public.technician_profiles;
create policy "technician_profiles_select" on public.technician_profiles
    for select using (user_id = auth.uid() or public.is_admin());

drop policy if exists "technician_profiles_insert_own" on public.technician_profiles;
create policy "technician_profiles_insert_own" on public.technician_profiles
    for insert with check (user_id = auth.uid() and verification_status = 'PENDING');

drop policy if exists "technician_profiles_update_own_or_admin" on public.technician_profiles;
create policy "technician_profiles_update_own_or_admin" on public.technician_profiles
    for update using (public.is_admin() or (user_id = auth.uid() and verification_status in ('NOT_SUBMITTED', 'REJECTED', 'PENDING')))
    with check (
        public.is_admin()
        or (user_id = auth.uid() and verification_status = 'PENDING')
    );

-- technician_documents
drop policy if exists "technician_documents_select" on public.technician_documents;
create policy "technician_documents_select" on public.technician_documents
    for select using (technician_id = auth.uid() or public.is_admin());

drop policy if exists "technician_documents_insert_own" on public.technician_documents;
create policy "technician_documents_insert_own" on public.technician_documents
    for insert with check (technician_id = auth.uid() and status = 'PENDING');

drop policy if exists "technician_documents_delete_own_pending" on public.technician_documents;
create policy "technician_documents_delete_own_pending" on public.technician_documents
    for delete using (technician_id = auth.uid() and status = 'PENDING');

drop policy if exists "technician_documents_admin_all" on public.technician_documents;
create policy "technician_documents_admin_all" on public.technician_documents
    for all using (public.is_admin()) with check (public.is_admin());

-- catalog read + admin write
drop policy if exists "categories_select_all" on public.categories;
create policy "categories_select_all" on public.categories for select using (true);
drop policy if exists "categories_admin_write" on public.categories;
create policy "categories_admin_write" on public.categories for all using (public.is_admin()) with check (public.is_admin());

drop policy if exists "products_select_active_or_admin" on public.products;
create policy "products_select_active_or_admin" on public.products
    for select using (is_active = true or public.is_admin());
drop policy if exists "products_admin_write" on public.products;
create policy "products_admin_write" on public.products for all using (public.is_admin()) with check (public.is_admin());

drop policy if exists "product_images_select" on public.product_images;
create policy "product_images_select" on public.product_images for select using (true);
drop policy if exists "product_images_admin_write" on public.product_images;
create policy "product_images_admin_write" on public.product_images for all using (public.is_admin()) with check (public.is_admin());

drop policy if exists "service_categories_select" on public.service_categories;
create policy "service_categories_select" on public.service_categories for select using (is_active = true or public.is_admin());
drop policy if exists "service_categories_admin_write" on public.service_categories;
create policy "service_categories_admin_write" on public.service_categories for all using (public.is_admin()) with check (public.is_admin());

-- favorites / cart / recently viewed (own rows)
drop policy if exists "favorites_own" on public.favorites;
create policy "favorites_own" on public.favorites for all using (user_id = auth.uid()) with check (user_id = auth.uid());

drop policy if exists "cart_items_own" on public.cart_items;
create policy "cart_items_own" on public.cart_items for all using (user_id = auth.uid()) with check (user_id = auth.uid());

drop policy if exists "recently_viewed_own" on public.recently_viewed;
create policy "recently_viewed_own" on public.recently_viewed for all using (user_id = auth.uid()) with check (user_id = auth.uid());

-- addresses
drop policy if exists "addresses_own" on public.addresses;
create policy "addresses_own" on public.addresses
    for all using (user_id = auth.uid() or public.is_admin())
    with check (user_id = auth.uid() or public.is_admin());

-- service requests
drop policy if exists "service_requests_select" on public.service_requests;
create policy "service_requests_select" on public.service_requests
    for select using (
        user_id = auth.uid()
        or technician_id = auth.uid()
        or public.is_admin()
        or (
            status = 'PENDING'
            and technician_id is null
            and exists (
                select 1 from public.technician_profiles tp
                where tp.user_id = auth.uid() and tp.verification_status = 'APPROVED'
            )
        )
    );

drop policy if exists "service_requests_insert_own" on public.service_requests;
create policy "service_requests_insert_own" on public.service_requests
    for insert with check (user_id = auth.uid() and status = 'PENDING' and technician_id is null);

drop policy if exists "service_requests_update_own_pending" on public.service_requests;
create policy "service_requests_update_own_pending" on public.service_requests
    for update using (user_id = auth.uid() and status = 'PENDING')
    with check (user_id = auth.uid() and status = 'PENDING' and technician_id is null);

drop policy if exists "service_requests_admin_all" on public.service_requests;
create policy "service_requests_admin_all" on public.service_requests
    for all using (public.is_admin()) with check (public.is_admin());

-- service assignments: written only by SECURITY DEFINER RPCs
drop policy if exists "service_assignments_select" on public.service_assignments;
create policy "service_assignments_select" on public.service_assignments
    for select using (
        technician_id = auth.uid()
        or public.is_admin()
        or exists (select 1 from public.service_requests sr where sr.id = request_id and sr.user_id = auth.uid())
    );

-- listings
drop policy if exists "listings_select" on public.listings;
create policy "listings_select" on public.listings
    for select using (status = 'APPROVED' or seller_id = auth.uid() or public.is_admin());

drop policy if exists "listings_insert_own" on public.listings;
create policy "listings_insert_own" on public.listings
    for insert with check (seller_id = auth.uid() and status = 'PENDING');

drop policy if exists "listings_update_own" on public.listings;
create policy "listings_update_own" on public.listings
    for update using (seller_id = auth.uid() and status in ('PENDING', 'REJECTED', 'APPROVED', 'SOLD'))
    with check (seller_id = auth.uid() and status in ('PENDING', 'SOLD'));

drop policy if exists "listings_delete_own" on public.listings;
create policy "listings_delete_own" on public.listings
    for delete using (seller_id = auth.uid() or public.is_admin());

drop policy if exists "listings_admin_all" on public.listings;
create policy "listings_admin_all" on public.listings
    for all using (public.is_admin()) with check (public.is_admin());

drop policy if exists "listing_images_select" on public.listing_images;
create policy "listing_images_select" on public.listing_images
    for select using (
        exists (
            select 1 from public.listings l
            where l.id = listing_id and (l.status = 'APPROVED' or l.seller_id = auth.uid() or public.is_admin())
        )
    );

drop policy if exists "listing_images_owner_write" on public.listing_images;
create policy "listing_images_owner_write" on public.listing_images
    for all using (
        exists (select 1 from public.listings l where l.id = listing_id and (l.seller_id = auth.uid() or public.is_admin()))
    )
    with check (
        exists (select 1 from public.listings l where l.id = listing_id and (l.seller_id = auth.uid() or public.is_admin()))
    );

-- orders & payments: created only through place_order RPC
drop policy if exists "orders_select" on public.orders;
create policy "orders_select" on public.orders
    for select using (user_id = auth.uid() or public.is_admin());

drop policy if exists "orders_admin_update" on public.orders;
create policy "orders_admin_update" on public.orders
    for update using (public.is_admin()) with check (public.is_admin());

drop policy if exists "order_items_select" on public.order_items;
create policy "order_items_select" on public.order_items
    for select using (
        exists (select 1 from public.orders o where o.id = order_id and (o.user_id = auth.uid() or public.is_admin()))
    );

drop policy if exists "payments_select" on public.payments;
create policy "payments_select" on public.payments
    for select using (user_id = auth.uid() or public.is_admin());

-- reviews
drop policy if exists "reviews_select_all" on public.reviews;
create policy "reviews_select_all" on public.reviews for select using (true);
drop policy if exists "reviews_insert_own" on public.reviews;
create policy "reviews_insert_own" on public.reviews
    for insert with check (user_id = auth.uid() and rating between 1 and 5);
drop policy if exists "reviews_admin_delete" on public.reviews;
create policy "reviews_admin_delete" on public.reviews for delete using (public.is_admin());

-- notifications
drop policy if exists "notifications_select_own" on public.notifications;
create policy "notifications_select_own" on public.notifications
    for select using (user_id = auth.uid() or public.is_admin());
drop policy if exists "notifications_update_own" on public.notifications;
create policy "notifications_update_own" on public.notifications
    for update using (user_id = auth.uid()) with check (user_id = auth.uid());

-- audit logs
drop policy if exists "audit_logs_admin_select" on public.audit_logs;
create policy "audit_logs_admin_select" on public.audit_logs
    for select using (public.is_admin());

-- =====================================================================
-- Atomic RPCs
-- =====================================================================

-- 1) Accept a service request. Row lock + unique assignment guarantees one technician only.
create or replace function public.accept_service_request(p_request_id uuid)
returns public.service_requests
language plpgsql
security definer
set search_path = public
as $$
declare
    v_uid uuid := auth.uid();
    v_profile public.technician_profiles;
    v_req public.service_requests;
    v_name text;
    v_tech_role text;
begin
    if v_uid is null then
        raise exception 'AUTH_REQUIRED' using errcode = 'P0001';
    end if;

    select role into v_tech_role from public.profiles where id = v_uid and is_active = true;
    if v_tech_role is distinct from 'TECHNICIAN' then
        raise exception 'فقط تکنسین می‌تواند درخواست خدمات را بپذیرد.';
    end if;

    select * into v_profile from public.technician_profiles where user_id = v_uid;
    if v_profile.user_id is null or v_profile.verification_status <> 'APPROVED' then
        raise exception 'حساب تکنسینی شما هنوز تأیید نشده است.';
    end if;

    select * into v_req from public.service_requests where id = p_request_id for update;
    if v_req.id is null then
        raise exception 'درخواست خدمات پیدا نشد.';
    end if;
    if v_req.status <> 'PENDING' or v_req.technician_id is not null then
        raise exception 'این درخواست قبلاً پذیرفته شده یا قابل قبول نیست.';
    end if;
    if v_req.user_id = v_uid then
        raise exception 'نمی‌توانید درخواست خودتان را بپذیرید.';
    end if;

    select full_name into v_name from public.profiles where id = v_uid;

    update public.service_requests
       set status = 'ACCEPTED', technician_id = v_uid, technician_name = v_name, updated_at = now()
     where id = p_request_id
     returning * into v_req;

    insert into public.service_assignments (request_id, technician_id, assigned_at)
    values (p_request_id, v_uid, now());

    insert into public.notifications (user_id, title, body, type, related_id)
    values (v_req.user_id, 'درخواست خدمات شما پذیرفته شد',
            coalesce(v_name, 'تکنسین') || ' درخواست شما را پذیرفت و به‌زودی با شما تماس می‌گیرد.',
            'SERVICE_STATUS', p_request_id::text);

    insert into public.audit_logs (actor_id, actor_name, action, entity_type, entity_id, metadata)
    values (v_uid, coalesce(v_name, ''), 'ACCEPT_SERVICE_REQUEST', 'service_request', p_request_id::text,
            jsonb_build_object('technician_id', v_uid));

    return v_req;
end;
$$;

-- 2) Technician moves ACCEPTED -> IN_PROGRESS -> COMPLETED.
create or replace function public.update_service_status(p_request_id uuid, p_new_status text)
returns public.service_requests
language plpgsql
security definer
set search_path = public
as $$
declare
    v_uid uuid := auth.uid();
    v_req public.service_requests;
    v_name text;
begin
    if v_uid is null then raise exception 'AUTH_REQUIRED'; end if;

    select * into v_req from public.service_requests where id = p_request_id for update;
    if v_req.id is null then raise exception 'درخواست خدمات پیدا نشد.'; end if;
    if v_req.technician_id is distinct from v_uid then
        raise exception 'فقط تکنسین مسئول این درخواست می‌تواند وضعیت را تغییر دهد.';
    end if;
    if not ((v_req.status = 'ACCEPTED' and p_new_status = 'IN_PROGRESS')
         or (v_req.status = 'IN_PROGRESS' and p_new_status = 'COMPLETED')) then
        raise exception 'تغییر وضعیت از % به % مجاز نیست.', v_req.status, p_new_status;
    end if;

    update public.service_requests
       set status = p_new_status, updated_at = now()
     where id = p_request_id
     returning * into v_req;

    if p_new_status = 'COMPLETED' then
        update public.service_assignments
           set completed_at = now()
         where request_id = p_request_id;
        update public.technician_profiles
           set completed_jobs = completed_jobs + 1, updated_at = now()
         where user_id = v_uid;
    end if;

    select full_name into v_name from public.profiles where id = v_uid;
    insert into public.notifications (user_id, title, body, type, related_id)
    values (
        v_req.user_id,
        case when p_new_status = 'IN_PROGRESS' then 'کار روی دستگاه شما آغاز شد' else 'خدمات شما تکمیل شد' end,
        case when p_new_status = 'IN_PROGRESS'
             then coalesce(v_name, 'تکنسین') || ' کار روی تجهیزات شما را شروع کرد.'
             else 'خدمات درخواست شما با موفقیت به پایان رسید.' end,
        'SERVICE_STATUS', p_request_id::text
    );

    insert into public.audit_logs (actor_id, actor_name, action, entity_type, entity_id, metadata)
    values (v_uid, coalesce(v_name, ''), 'UPDATE_SERVICE_STATUS', 'service_request', p_request_id::text,
            jsonb_build_object('from', v_req.status, 'to', p_new_status));

    return v_req;
end;
$$;

-- 3) Customer (or admin) cancels a PENDING / ACCEPTED request.
create or replace function public.cancel_service_request(p_request_id uuid)
returns public.service_requests
language plpgsql
security definer
set search_path = public
as $$
declare
    v_uid uuid := auth.uid();
    v_req public.service_requests;
    v_admin boolean := public.is_admin();
    v_name text;
begin
    if v_uid is null then raise exception 'AUTH_REQUIRED'; end if;
    select * into v_req from public.service_requests where id = p_request_id for update;
    if v_req.id is null then raise exception 'درخواست خدمات پیدا نشد.'; end if;
    if v_req.user_id <> v_uid and not v_admin then
        raise exception 'فقط ثبت‌کننده درخواست می‌تواند آن را لغو کند.';
    end if;
    if v_req.status not in ('PENDING', 'ACCEPTED') then
        raise exception 'این درخواست در وضعیت فعلی قابل لغو نیست.';
    end if;

    update public.service_requests
       set status = 'CANCELLED', updated_at = now()
     where id = p_request_id
     returning * into v_req;

    if v_req.technician_id is not null then
        insert into public.notifications (user_id, title, body, type, related_id)
        values (v_req.technician_id, 'درخواست خدمات لغو شد',
                'مشتری درخواست خدمات مربوط به ' || v_req.equipment_type || ' را لغو کرد.',
                'SERVICE_STATUS', p_request_id::text);
    end if;

    select full_name into v_name from public.profiles where id = v_uid;
    insert into public.audit_logs (actor_id, actor_name, action, entity_type, entity_id)
    values (v_uid, coalesce(v_name, ''), 'CANCEL_SERVICE_REQUEST', 'service_request', p_request_id::text);

    return v_req;
end;
$$;

-- 4) Admin rejects a PENDING request.
create or replace function public.reject_service_request(p_request_id uuid, p_reason text)
returns public.service_requests
language plpgsql
security definer
set search_path = public
as $$
declare
    v_uid uuid := auth.uid();
    v_req public.service_requests;
    v_name text;
begin
    if not public.is_admin() then raise exception 'فقط مدیر می‌تواند درخواست را رد کند.'; end if;
    if p_reason is null or char_length(trim(p_reason)) < 3 then
        raise exception 'دلیل رد درخواست را وارد کنید.';
    end if;
    select * into v_req from public.service_requests where id = p_request_id for update;
    if v_req.id is null then raise exception 'درخواست خدمات پیدا نشد.'; end if;
    if v_req.status <> 'PENDING' then raise exception 'فقط درخواست‌های در انتظار قابل رد هستند.'; end if;

    update public.service_requests
       set status = 'REJECTED', rejection_reason = trim(p_reason), updated_at = now()
     where id = p_request_id
     returning * into v_req;

    insert into public.notifications (user_id, title, body, type, related_id)
    values (v_req.user_id, 'درخواست خدمات رد شد',
            'دلیل رد درخواست: ' || trim(p_reason), 'SERVICE_STATUS', p_request_id::text);

    select full_name into v_name from public.profiles where id = v_uid;
    insert into public.audit_logs (actor_id, actor_name, action, entity_type, entity_id, metadata)
    values (v_uid, coalesce(v_name, ''), 'REJECT_SERVICE_REQUEST', 'service_request', p_request_id::text,
            jsonb_build_object('reason', trim(p_reason)));

    return v_req;
end;
$$;

-- 5) Place order + mock payment in one atomic transaction.
--    Prices and stock are re-read from the database; the client cannot set prices.
--    Idempotency key prevents duplicate orders/payments and duplicate stock decrements.
create or replace function public.place_order(
    p_items jsonb,
    p_address jsonb,
    p_simulate_success boolean,
    p_idempotency_key text
)
returns public.orders
language plpgsql
security definer
set search_path = public
as $$
declare
    v_uid uuid := auth.uid();
    v_existing public.orders;
    v_order public.orders;
    v_item jsonb;
    v_product public.products;
    v_qty integer;
    v_subtotal bigint := 0;
    v_shipping bigint := 0;
    v_total bigint := 0;
    v_status text;
    v_pay_status text;
    v_tracking text;
    v_ref text;
    v_failure text;
    v_name text;
    v_count integer := 0;
begin
    if v_uid is null then raise exception 'برای ثبت سفارش ابتدا وارد حساب شوید.'; end if;
    if p_idempotency_key is null or char_length(trim(p_idempotency_key)) < 6 then
        raise exception 'شناسه پرداخت معتبر نیست.';
    end if;
    if p_items is null or jsonb_typeof(p_items) <> 'array' or jsonb_array_length(p_items) = 0 then
        raise exception 'سبد خرید خالی است.';
    end if;
    if p_address is null
       or coalesce(trim(p_address ->> 'recipientName'), '') = ''
       or coalesce(trim(p_address ->> 'phone'), '') = ''
       or coalesce(trim(p_address ->> 'city'), '') = ''
       or coalesce(trim(p_address ->> 'street'), '') = '' then
        raise exception 'نشانی انتخاب‌شده کامل نیست.';
    end if;

    -- Serialize concurrent requests with the same idempotency key.
    perform pg_advisory_xact_lock(hashtext('order:' || trim(p_idempotency_key)));

    select * into v_existing from public.orders where idempotency_key = trim(p_idempotency_key);
    if v_existing.id is not null then
        return v_existing;
    end if;

    create temporary table if not exists _gt_order_lines (
        product_id uuid, product_name text, image_url text, unit_price bigint, quantity integer
    ) on commit drop;
    truncate _gt_order_lines;

    for v_item in select * from jsonb_array_elements(p_items) loop
        begin
            v_qty := (v_item ->> 'quantity')::integer;
            if v_qty is null or v_qty < 1 or v_qty > 99 then
                raise exception 'تعداد سفارش برای هر کالا باید بین ۱ تا ۹۹ باشد.';
            end if;
            select * into v_product from public.products
             where id = (v_item ->> 'productId')::uuid and is_active = true
             for update;
            if v_product.id is null then
                raise exception 'محصول مورد نظر در فروشگاه فعال نیست.';
            end if;
            if v_product.stock < v_qty then
                raise exception 'موجودی کافی برای «%» وجود ندارد.', v_product.name;
            end if;
            insert into _gt_order_lines (product_id, product_name, image_url, unit_price, quantity)
            values (
                v_product.id, v_product.name,
                (select url from public.product_images where product_id = v_product.id order by sort_order limit 1),
                v_product.price_toman, v_qty
            );
            v_subtotal := v_subtotal + (v_product.price_toman * v_qty);
            v_count := v_count + 1;
        exception
            when invalid_text_representation then
                raise exception 'شناسه محصول در سبد خرید نامعتبر است.';
        end;
    end loop;

    if v_count = 0 or v_subtotal <= 0 then raise exception 'سبد خرید خالی است.'; end if;

    if v_subtotal >= 20000000 then
        v_shipping := 0;
    else
        v_shipping := 350000;
    end if;
    v_total := v_subtotal + v_shipping;

    if coalesce(p_simulate_success, false) then
        v_status := 'PAID'; v_pay_status := 'SUCCESS';
        v_failure := null;
    else
        v_status := 'PAYMENT_FAILED'; v_pay_status := 'FAILED';
        v_failure := 'تراکنش توسط بانک تأیید نشد (شبیه‌سازی پرداخت ناموفق).';
    end if;

    v_tracking := 'GT-' || lpad((floor(random() * 900000) + 100000)::text, 6, '0');
    v_ref := case when p_simulate_success then 'MOCK-' || lpad((floor(random() * 900000) + 100000)::text, 6, '0')
                  else 'MOCK-FAILED-' || upper(right(trim(p_idempotency_key), 4)) end;

    insert into public.orders (user_id, status, payment_status, subtotal, shipping, total, tracking_code, idempotency_key, address_snapshot)
    values (v_uid, v_status, v_pay_status, v_subtotal, v_shipping, v_total, v_tracking, trim(p_idempotency_key), p_address)
    returning * into v_order;

    insert into public.order_items (order_id, product_id, product_name, image_url, unit_price, quantity)
    select v_order.id, product_id, product_name, image_url, unit_price, quantity from _gt_order_lines;

    insert into public.payments (order_id, user_id, amount, status, gateway, reference_id, idempotency_key, failure_reason)
    values (v_order.id, v_uid, v_total, v_pay_status, 'mock', v_ref, trim(p_idempotency_key), v_failure);

    if p_simulate_success then
        update public.products p
           set stock = p.stock - l.quantity,
               sales_count = p.sales_count + l.quantity,
               updated_at = now()
          from _gt_order_lines l
         where p.id = l.product_id;

        insert into public.notifications (user_id, title, body, type, related_id)
        values (v_uid, 'سفارش با موفقیت ثبت شد',
                'سفارش شما با کد رهگیری ' || v_tracking || ' ثبت شد و پرداخت آن موفق بود.',
                'ORDER', v_order.id::text);
    else
        insert into public.notifications (user_id, title, body, type, related_id)
        values (v_uid, 'پرداخت ناموفق',
                'پرداخت سفارش ناموفق بود و مبلغی از حساب شما کسر نشد.',
                'PAYMENT', v_order.id::text);
    end if;

    select full_name into v_name from public.profiles where id = v_uid;
    insert into public.audit_logs (actor_id, actor_name, action, entity_type, entity_id, metadata)
    values (v_uid, coalesce(v_name, ''), case when p_simulate_success then 'PLACE_ORDER' else 'PLACE_ORDER_FAILED_PAYMENT' end,
            'order', v_order.id::text,
            jsonb_build_object('total', v_total, 'items', v_count, 'idempotency_key', trim(p_idempotency_key)));

    return v_order;
end;
$$;

-- 6) Admin changes an order status (with stock restore on cancellation).
create or replace function public.admin_update_order_status(p_order_id uuid, p_target text)
returns public.orders
language plpgsql
security definer
set search_path = public
as $$
declare
    v_uid uuid := auth.uid();
    v_order public.orders;
    v_allowed boolean := false;
    v_name text;
begin
    if not public.is_admin() then raise exception 'فقط مدیر می‌تواند وضعیت سفارش را تغییر دهد.'; end if;
    select * into v_order from public.orders where id = p_order_id for update;
    if v_order.id is null then raise exception 'سفارش پیدا نشد.'; end if;

    v_allowed := (v_order.status = 'PAID' and p_target in ('PROCESSING', 'CANCELLED'))
              or (v_order.status = 'PROCESSING' and p_target in ('SHIPPED', 'CANCELLED'))
              or (v_order.status = 'SHIPPED' and p_target = 'DELIVERED');
    if not v_allowed then
        raise exception 'تغییر وضعیت از «%» به «%» مجاز نیست.', v_order.status, p_target;
    end if;

    if p_target = 'CANCELLED' then
        update public.products p
           set stock = p.stock + oi.quantity,
               sales_count = greatest(p.sales_count - oi.quantity, 0),
               updated_at = now()
          from public.order_items oi
         where oi.order_id = v_order.id and p.id = oi.product_id;
    end if;

    update public.orders set status = p_target, updated_at = now() where id = p_order_id returning * into v_order;

    insert into public.notifications (user_id, title, body, type, related_id)
    values (v_order.user_id, 'وضعیت سفارش به‌روزرسانی شد',
            'وضعیت سفارش ' || v_order.tracking_code || ' به «' || p_target || '» تغییر کرد.',
            'ORDER', v_order.id::text);

    select full_name into v_name from public.profiles where id = v_uid;
    insert into public.audit_logs (actor_id, actor_name, action, entity_type, entity_id, metadata)
    values (v_uid, coalesce(v_name, ''), 'UPDATE_ORDER_STATUS', 'order', p_order_id::text,
            jsonb_build_object('target', p_target));

    return v_order;
end;
$$;

-- 7) Admin user role management.
create or replace function public.admin_set_user_role(p_user_id uuid, p_role text)
returns public.profiles
language plpgsql
security definer
set search_path = public
as $$
declare
    v_admin uuid := auth.uid();
    v_profile public.profiles;
    v_name text;
begin
    if not public.is_admin() then raise exception 'فقط مدیر می‌تواند نقش کاربر را تغییر دهد.'; end if;
    if p_role not in ('CUSTOMER', 'TECHNICIAN', 'ADMIN') then raise exception 'نقش انتخاب‌شده معتبر نیست.'; end if;
    if p_user_id = v_admin and p_role <> 'ADMIN' then
        raise exception 'نمی‌توانید نقش مدیریتی خودتان را حذف کنید.';
    end if;
    select * into v_profile from public.profiles where id = p_user_id for update;
    if v_profile.id is null then raise exception 'کاربر پیدا نشد.'; end if;

    update public.profiles set role = p_role, updated_at = now() where id = p_user_id returning * into v_profile;

    select full_name into v_name from public.profiles where id = v_admin;
    insert into public.notifications (user_id, title, body, type)
    values (p_user_id, 'نقش حساب شما تغییر کرد', 'نقش دسترسی شما به «' || p_role || '» تغییر یافت.', 'SYSTEM');

    insert into public.audit_logs (actor_id, actor_name, action, entity_type, entity_id, metadata)
    values (v_admin, coalesce(v_name, ''), 'CHANGE_USER_ROLE', 'profile', p_user_id::text,
            jsonb_build_object('role', p_role));
    return v_profile;
end;
$$;

-- 8) Admin reviews technician verification documents.
create or replace function public.review_technician(
    p_technician_id uuid, p_approve boolean, p_reason text default ''
)
returns public.technician_profiles
language plpgsql
security definer
set search_path = public
as $$
declare
    v_admin uuid := auth.uid();
    v_tp public.technician_profiles;
    v_name text;
begin
    if not public.is_admin() then raise exception 'فقط مدیر می‌تواند مدارک تکنسین را بررسی کند.'; end if;
    if not coalesce(p_approve, false) and char_length(trim(coalesce(p_reason, ''))) < 3 then
        raise exception 'دلیل رد مدارک را وارد کنید.';
    end if;

    select * into v_tp from public.technician_profiles where user_id = p_technician_id for update;
    if v_tp.user_id is null then raise exception 'پروفایل تکنسین پیدا نشد.'; end if;
    if v_tp.verification_status <> 'PENDING' then
        raise exception 'این پرونده در حال بررسی نیست.';
    end if;

    update public.technician_profiles
       set verification_status = case when p_approve then 'APPROVED' else 'REJECTED' end,
           rejection_reason = case when p_approve then null else trim(p_reason) end,
           reviewed_at = now(), updated_at = now()
     where user_id = p_technician_id
     returning * into v_tp;

    update public.technician_documents
       set status = case when p_approve then 'APPROVED' else 'REJECTED' end, reviewed_at = now()
     where technician_id = p_technician_id and status = 'PENDING';

    update public.profiles set role = 'TECHNICIAN', updated_at = now() where id = p_technician_id;

    insert into public.notifications (user_id, title, body, type, related_id)
    values (p_technician_id,
            case when p_approve then 'حساب تکنسینی شما تأیید شد' else 'مدارک تکنسینی شما رد شد' end,
            case when p_approve then 'اکنون می‌توانید درخواست‌های خدمات را بپذیرید.'
                 else 'دلیل رد: ' || trim(coalesce(p_reason, '')) end,
            'TECHNICIAN', p_technician_id::text);

    select full_name into v_name from public.profiles where id = v_admin;
    insert into public.audit_logs (actor_id, actor_name, action, entity_type, entity_id, metadata)
    values (v_admin, coalesce(v_name, ''),
            case when p_approve then 'APPROVE_TECHNICIAN' else 'REJECT_TECHNICIAN' end,
            'technician', p_technician_id::text,
            jsonb_build_object('reason', case when p_approve then null else trim(coalesce(p_reason, '')) end));
    return v_tp;
end;
$$;

-- 9) Admin reviews marketplace listing.
create or replace function public.review_listing(
    p_listing_id uuid, p_approve boolean, p_reason text default ''
)
returns public.listings
language plpgsql
security definer
set search_path = public
as $$
declare
    v_admin uuid := auth.uid();
    v_listing public.listings;
    v_name text;
begin
    if not public.is_admin() then raise exception 'فقط مدیر می‌تواند آگهی را بررسی کند.'; end if;
    if not coalesce(p_approve, false) and char_length(trim(coalesce(p_reason, ''))) < 3 then
        raise exception 'دلیل رد آگهی را وارد کنید.';
    end if;
    select * into v_listing from public.listings where id = p_listing_id for update;
    if v_listing.id is null then raise exception 'آگهی پیدا نشد.'; end if;
    if v_listing.status <> 'PENDING' then raise exception 'این آگهی در انتظار بررسی نیست.'; end if;

    update public.listings
       set status = case when p_approve then 'APPROVED' else 'REJECTED' end,
           rejection_reason = case when p_approve then null else trim(p_reason) end,
           updated_at = now()
     where id = p_listing_id
     returning * into v_listing;

    insert into public.notifications (user_id, title, body, type, related_id)
    values (v_listing.seller_id,
            case when p_approve then 'آگهی شما تأیید و منتشر شد' else 'آگهی شما رد شد' end,
            case when p_approve then 'آگهی «' || v_listing.title || '» اکنون در بازار گلدتک قابل مشاهده است.'
                 else 'دلیل رد آگهی: ' || trim(coalesce(p_reason, '')) end,
            'LISTING', p_listing_id::text);

    select full_name into v_name from public.profiles where id = v_admin;
    insert into public.audit_logs (actor_id, actor_name, action, entity_type, entity_id, metadata)
    values (v_admin, coalesce(v_name, ''),
            case when p_approve then 'APPROVE_LISTING' else 'REJECT_LISTING' end,
            'listing', p_listing_id::text,
            jsonb_build_object('reason', case when p_approve then null else trim(coalesce(p_reason, '')) end));
    return v_listing;
end;
$$;

-- 10) Add review + update product aggregate rating (one review per user per product).
create or replace function public.add_review(p_product_id uuid, p_rating integer, p_comment text)
returns public.reviews
language plpgsql
security definer
set search_path = public
as $$
declare
    v_uid uuid := auth.uid();
    v_review public.reviews;
begin
    if v_uid is null then raise exception 'برای ثبت نظر ابتدا وارد شوید.'; end if;
    if p_rating is null or p_rating < 1 or p_rating > 5 then raise exception 'امتیاز باید بین ۱ تا ۵ باشد.'; end if;
    if char_length(trim(coalesce(p_comment, ''))) < 3 then raise exception 'متن نظر را کامل بنویسید.'; end if;
    if not exists (select 1 from public.products where id = p_product_id and is_active = true) then
        raise exception 'محصول پیدا نشد.';
    end if;

    insert into public.reviews (product_id, user_id, rating, comment)
    values (p_product_id, v_uid, p_rating, trim(p_comment))
    on conflict (product_id, user_id) where user_id is not null
    do update set rating = excluded.rating, comment = excluded.comment, created_at = now()
    returning * into v_review;

    update public.products p
       set rating = coalesce((select round(avg(r.rating)::numeric, 1) from public.reviews r where r.product_id = p_product_id), 0),
           review_count = (select count(*) from public.reviews r where r.product_id = p_product_id),
           updated_at = now()
     where p.id = p_product_id;

    return v_review;
end;
$$;

-- 11) Increment listing views safely (only approved listings).
create or replace function public.increment_listing_views(p_listing_id uuid)
returns void
language plpgsql
security definer
set search_path = public
as $$
begin
    update public.listings set views_count = views_count + 1
     where id = p_listing_id and status = 'APPROVED';
end;
$$;

-- 12) Technician submits verification (profile + documents atomically, forced to PENDING).
create or replace function public.submit_technician_verification(
    p_specialty text, p_experience_years integer, p_bio text, p_city text,
    p_national_id text, p_license_number text, p_documents jsonb
)
returns public.technician_profiles
language plpgsql
security definer
set search_path = public
as $$
declare
    v_uid uuid := auth.uid();
    v_profile public.profiles;
    v_tp public.technician_profiles;
    v_doc jsonb;
    v_count integer := 0;
begin
    if v_uid is null then raise exception 'AUTH_REQUIRED'; end if;
    select * into v_profile from public.profiles where id = v_uid;
    if v_profile.id is null then raise exception 'کاربر پیدا نشد.'; end if;
    if v_profile.role = 'ADMIN' then raise exception 'حساب مدیر نیازی به احراز هویت تکنسین ندارد.'; end if;
    if char_length(trim(coalesce(p_specialty, ''))) < 3 then raise exception 'تخصص را وارد کنید.'; end if;
    if p_experience_years is null or p_experience_years < 0 or p_experience_years > 60 then raise exception 'سابقه کار را درست وارد کنید.'; end if;
    if char_length(trim(coalesce(p_city, ''))) < 2 then raise exception 'شهر فعالیت را وارد کنید.'; end if;
    if coalesce(p_national_id, '') !~ '^[0-9]{10}$' then raise exception 'کد ملی باید ۱۰ رقم باشد.'; end if;
    if char_length(trim(coalesce(p_license_number, ''))) < 4 then raise exception 'شماره پروانه یا گواهی مهارت را وارد کنید.'; end if;
    if char_length(trim(coalesce(p_bio, ''))) < 20 then raise exception 'توضیح درباره تخصص و سوابق باید حداقل ۲۰ کاراکتر باشد.'; end if;
    if p_documents is null or jsonb_typeof(p_documents) <> 'array' or jsonb_array_length(p_documents) < 2 then
        raise exception 'حداقل دو مدرک (کارت ملی و گواهی مهارت) بارگذاری کنید.';
    end if;
    if jsonb_array_length(p_documents) > 4 then raise exception 'حداکثر چهار مدرک قابل بارگذاری است.'; end if;

    perform pg_advisory_xact_lock(hashtext('technician:' || v_uid::text));
    select * into v_tp from public.technician_profiles where user_id = v_uid for update;
    if v_tp.user_id is not null and v_tp.verification_status = 'PENDING' then
        raise exception 'مدارک شما قبلاً ارسال شده و در انتظار بررسی است.';
    end if;
    if v_tp.user_id is not null and v_tp.verification_status = 'APPROVED' then
        raise exception 'حساب تکنسینی شما قبلاً تأیید شده است.';
    end if;

    insert into public.technician_profiles
        (user_id, full_name, phone, specialty, experience_years, bio, city, national_id, license_number, verification_status, rejection_reason, submitted_at)
    values
        (v_uid, v_profile.full_name, v_profile.phone, trim(p_specialty), p_experience_years, trim(p_bio), trim(p_city),
         p_national_id, trim(p_license_number), 'PENDING', null, now())
    on conflict (user_id) do update set
        full_name = excluded.full_name, phone = excluded.phone, specialty = excluded.specialty,
        experience_years = excluded.experience_years, bio = excluded.bio, city = excluded.city,
        national_id = excluded.national_id, license_number = excluded.license_number,
        verification_status = 'PENDING', rejection_reason = null, submitted_at = now(), reviewed_at = null, updated_at = now()
    returning * into v_tp;

    delete from public.technician_documents where technician_id = v_uid and status = 'PENDING';
    for v_doc in select * from jsonb_array_elements(p_documents) loop
        insert into public.technician_documents (technician_id, title, document_type, file_path, status)
        values (v_uid, coalesce(nullif(trim(v_doc ->> 'title'), ''), 'مدرک'), coalesce(nullif(trim(v_doc ->> 'type'), ''), 'other'),
                coalesce(nullif(trim(v_doc ->> 'path'), ''), ''), 'PENDING');
        v_count := v_count + 1;
    end loop;
    if v_count < 2 then raise exception 'حداقل دو مدرک بارگذاری کنید.'; end if;

    update public.profiles set role = 'TECHNICIAN', updated_at = now() where id = v_uid and role = 'CUSTOMER';

    insert into public.notifications (user_id, title, body, type)
    select id, 'درخواست تأیید تکنسین', v_profile.full_name || ' مدارک احراز هویت خود را ارسال کرده است.', 'TECHNICIAN'
      from public.profiles where role = 'ADMIN' and is_active = true;

    insert into public.audit_logs (actor_id, actor_name, action, entity_type, entity_id)
    values (v_uid, v_profile.full_name, 'SUBMIT_TECHNICIAN_VERIFICATION', 'technician', v_uid::text);

    return v_tp;
end;
$$;

-- =====================================================================
-- Function privileges: RPCs are callable by signed-in users only (views counter also by anon)
-- =====================================================================

revoke all on function public.accept_service_request(uuid) from public;
revoke all on function public.update_service_status(uuid, text) from public;
revoke all on function public.cancel_service_request(uuid) from public;
revoke all on function public.reject_service_request(uuid, text) from public;
revoke all on function public.place_order(jsonb, jsonb, boolean, text) from public;
revoke all on function public.admin_update_order_status(uuid, text) from public;
revoke all on function public.admin_set_user_role(uuid, text) from public;
revoke all on function public.review_technician(uuid, boolean, text) from public;
revoke all on function public.review_listing(uuid, boolean, text) from public;
revoke all on function public.add_review(uuid, integer, text) from public;
revoke all on function public.increment_listing_views(uuid) from public;
revoke all on function public.submit_technician_verification(text, integer, text, text, text, text, jsonb) from public;

grant execute on function public.accept_service_request(uuid) to authenticated;
grant execute on function public.update_service_status(uuid, text) to authenticated;
grant execute on function public.cancel_service_request(uuid) to authenticated;
grant execute on function public.reject_service_request(uuid, text) to authenticated;
grant execute on function public.place_order(jsonb, jsonb, boolean, text) to authenticated;
grant execute on function public.admin_update_order_status(uuid, text) to authenticated;
grant execute on function public.admin_set_user_role(uuid, text) to authenticated;
grant execute on function public.review_technician(uuid, boolean, text) to authenticated;
grant execute on function public.review_listing(uuid, boolean, text) to authenticated;
grant execute on function public.add_review(uuid, integer, text) to authenticated;
grant execute on function public.increment_listing_views(uuid) to anon, authenticated;
grant execute on function public.submit_technician_verification(text, integer, text, text, text, text, jsonb) to authenticated;

-- =====================================================================
-- Storage buckets & policies
-- =====================================================================

insert into storage.buckets (id, name, public)
values
    ('equipment', 'equipment', true),
    ('listings', 'listings', true),
    ('services', 'services', true),
    ('technician-documents', 'technician-documents', false)
on conflict (id) do nothing;

drop policy if exists "storage_public_read_equipment" on storage.objects;
create policy "storage_public_read_equipment" on storage.objects
    for select using (bucket_id in ('equipment', 'listings', 'services'));

drop policy if exists "storage_auth_upload_own_folder" on storage.objects;
create policy "storage_auth_upload_own_folder" on storage.objects
    for insert to authenticated
    with check (
        bucket_id in ('equipment', 'listings', 'services', 'technician-documents')
        and (storage.foldername(name))[1] = auth.uid()::text
    );

drop policy if exists "storage_owner_update_delete" on storage.objects;
create policy "storage_owner_update_delete" on storage.objects
    for all to authenticated
    using (
        bucket_id in ('equipment', 'listings', 'services', 'technician-documents')
        and ((storage.foldername(name))[1] = auth.uid()::text or public.is_admin())
    )
    with check (
        bucket_id in ('equipment', 'listings', 'services', 'technician-documents')
        and ((storage.foldername(name))[1] = auth.uid()::text or public.is_admin())
    );
