# GoldTech | گلدتک

اپلیکیشن **نیتیو اندروید** (Kotlin + Jetpack Compose) برای فروش تجهیزات صنعتی، خدمات تعمیر/نصب/کالیبراسیون/نگهداری و بازار دست‌دوم تجهیزات صنعتی. طراحی پریمیوم فارسی و راست‌به‌چپ با پالت طلایی و کرمی.

> این پروژه وب‌سایت، PWA یا WebView نیست. تمام صفحه‌ها با Jetpack Compose و Material 3 ساخته شده‌اند.

## فهرست

1. [قابلیت‌ها](#قابلیتها)
2. [ورود سریع آزمایشی](#ورود-سریع-آزمایشی)
3. [معماری پروژه](#معماری-پروژه)
4. [تصمیم‌های فنی](#تصمیمهای-فنی)
5. [راه‌اندازی و ساخت](#راهاندازی-و-ساخت)
6. [اتصال به Supabase](#اتصال-به-supabase)
7. [Authentication و OTP توسعه](#authentication-و-otp-توسعه)
8. [پرداخت شبیه‌سازی‌شده](#پرداخت-شبیهسازیشده)
9. [اعلان‌ها و آماده‌سازی FCM](#اعلانها-و-آمادهسازی-fcm)
10. [تست‌ها](#تستها)
11. [خروجی‌های المنت](#خروجیهای-المنت)
12. [محدودیت‌ها](#محدودیتها)

## قابلیت‌ها

- **نقش‌ها:** مهمان، مشتری، تکنسین، مدیر سیستم. دسترسی‌ها در لایه دامنه (`AccessPolicy`) و همچنین در RLS و RPCهای Supabase کنترل می‌شوند.
- **احراز هویت:** ثبت‌نام با موبایل، رمز عبور و کد تأیید ۶ رقمی (OTP توسعه)، ورود، نشست پایدار با DataStore، خروج، ویرایش پروفایل.
- **فروشگاه:** دسته‌بندی، جستجو، فیلتر و مرتب‌سازی، جزئیات محصول با مشخصات فنی و نظرات، علاقه‌مندی، سبد خرید، تسویه‌حساب، مدیریت موجودی.
- **خدمات:** ثبت درخواست (نوع دستگاه، برند، مدل، شرح مشکل، تصاویر، نشانی، تاریخ و بازه ساعت)، گردش کار `PENDING → ACCEPTED → IN_PROGRESS → COMPLETED` و وضعیت‌های `REJECTED` و `CANCELLED`.
- **تکنسین:** ارسال اطلاعات حرفه‌ای و مدارک، وضعیت تأیید، مشاهده کارهای موجود، پذیرش، شروع و تکمیل کار، تاریخچه و امتیاز. پذیرش فقط برای تکنسین تأییدشده و به‌صورت اتمیک (فقط یک تکنسین) انجام می‌شود.
- **بازار دست‌دوم:** ثبت و ویرایش آگهی با چند تصویر، حذف، مشاهده وضعیت، تأیید/رد توسط مدیر پیش از انتشار عمومی، علامت «فروخته شد».
- **پرداخت Mock:** پرداخت موفق و ناموفق، تاریخچه تراکنش‌ها، جلوگیری از تراکنش تکراری با کلید Idempotency، برگشت موجودی در صورت ناموفق بودن پرداخت.
- **اعلان‌ها:** اعلان درون‌برنامه‌ای برای سفارش، پذیرش و تغییر وضعیت خدمات، نتیجه پرداخت، تأیید/رد آگهی و تکنسین.
- **سه داشبورد:** مشتری (سفارش‌ها، درخواست‌ها، علاقه‌مندی‌ها، آگهی‌ها، پروفایل)، تکنسین (کارهای موجود/تخصیص‌یافته/تاریخچه، وضعیت مدارک)، مدیر (کاربران، تکنسین‌ها، محصولات، سفارش‌ها، خدمات، آگهی‌ها، تحلیل‌ها، گزارش‌ها و Audit Log).
- **داده نمونه واقع‌گرایانه:** کمپرسور، درایر، دستگاه جوش، برش پلاسما، ژنراتور، تراش CNC، پرس هیدرولیک، لیفتراک، ابزار بادی و کالیبراتور.

## ورود سریع آزمایشی

رمز عبور همه حساب‌های نمونه: `123456` — کد تأیید توسعه: `123456`

| نقش | نام | شماره موبایل | وضعیت |
|---|---|---|---|
| مدیر سیستم | امیرحسین نادری | `09120000001` | دسترسی کامل مدیریت |
| مشتری | سارا محمدی | `09120000002` | سفارش‌ها، خدمات، آگهی‌ها و آدرس‌های نمونه |
| تکنسین تأییدشده | مهدی کریمی | `09120000003` | می‌تواند کار بپذیرد |
| تکنسین در انتظار تأیید | رضا احمدی | `09120000004` | برای آزمایش تأیید مدارک توسط مدیر |

در صفحه ورود، کارت‌های «ورود سریع» برای این چهار حساب وجود دارد. همچنین می‌توانید با هر شماره موبایل جدید ثبت‌نام کنید؛ کد OTP در حالت توسعه روی صفحه نمایش داده می‌شود.

## معماری پروژه

```
app/src/main/java/com/goldtech/app/
├── core/
│   ├── network/        Supabase client, API service, OTP sender, FCM extension point
│   └── utils/          Formatters (Persian digits, Toman, Jalali), Validators, PasswordHasher, SessionDataStore
├── data/
│   ├── remote/         MockPaymentGateway, ImageUploader
│   ├── local/          Room database, DAO, entities, converters, DatabaseSeeder
│   ├── model/          Mappers between entities and domain models
│   └── repository/     Auth, Product, Cart, Order, Service, Technician, Marketplace, Address, Notification, Admin
├── domain/
│   ├── model/          Pure Kotlin models and enums
│   ├── repository/     Repository interfaces + PaymentGateway / RemoteBackend contracts
│   └── usecase/        AuthUseCases, AppUseCases, WorkflowRules (AccessPolicy, ServiceWorkflow, OrderWorkflow, OrderPricing, ListingRules, TechnicianRules)
├── di/                 Hilt modules
├── presentation/
│   ├── components/     Design system components + image pickers
│   ├── theme/          Gold/Cream Material 3 theme, Vazirmatn typography
│   ├── screens/        auth, home, products, cart, orders, services, marketplace, profile, technician, admin
│   └── GoldTechRoot.kt Root view model, NavHost, bottom navigation, central Add sheet
├── MainActivity.kt
└── GoldTechApplication.kt
```

- **MVVM + Clean Architecture:** UI فقط با ViewModel و StateFlow کار می‌کند؛ قوانین کسب‌وکار در `domain/usecase`؛ دسترسی به داده در `data/repository`.
- **حالت‌های UI:** بارگذاری، خطا، خالی و موفقیت در صفحه‌ها پیاده‌سازی شده است.
- **ناوبری:** Navigation Compose با نوار پایین پنج‌بخشی (خانه، فروشگاه، دکمه مرکزی افزودن، پروفایل، سفارش‌های من). دکمه «+» یک شیت با دو گزینه باز می‌کند: «ثبت درخواست خدمات» و «ثبت آگهی دست‌دوم».
- **RTL:** زبان پیش‌فرض فارسی و چیدمان راست‌به‌چپ؛ اعداد فارسی و قالب تومان در سراسر برنامه؛ تاریخ شمسی با تبدیل داخلی (بدون وابستگی به ICU).

## تصمیم‌های فنی

- **Kotlin 2.0.21، Jetpack Compose (BOM 2024.12.01)، Material 3، Navigation Compose 2.8.5، Hilt 2.52، Room 2.6.1، DataStore، Coil، Kotlin Serialization، Retrofit/OkHttp، Supabase Kotlin SDK 2.6.1 (gotrue-kt/postgrest-kt/storage-kt).**
- **حالت آفلاین‌محور:** چون پروژه Supabase و کلیدها در زمان ساخت در دسترس نبود، برنامه به‌صورت کامل با Room + داده اولیه کار می‌کند تا روی دستگاه واقعی قابل استفاده باشد. لایه Supabase (کلاینت، آپلود تصویر، بک‌اند راه دور) و فایل‌های SQL آماده هستند و با قرار دادن URL و anon key فعال می‌شوند.
- **پرداخت:** `PaymentGateway` یک قرارداد مستقل است؛ `MockPaymentGateway` پیاده‌سازی نمایشی آن است. برای درگاه واقعی فقط پیاده‌سازی جدید در Hilt جایگزین می‌شود.
- **کلیدهای امنیتی:** فقط anon key در اپ استفاده می‌شود. `service_role` هرگز نباید در اپ یا مخزن قرار بگیرد.
- **رمز عبور:** در حالت محلی با Salt و SHA-256 (۱۰٬۰۰۰ دور) هش می‌شود. در حالت Supabase، احراز هویت به Supabase Auth واگذار می‌شود.
- **مخازن Maven:** به دلیل عدم دسترسی به Google Maven از شبکه فعلی، در `settings.gradle.kts` آینه‌های منطقه‌ای (Tencent/Huawei/Aliyun) اولویت دارند و در انتها `google()` و `mavenCentral()` قرار دارند. در شبکه بدون محدودیت می‌توانید ترتیب را تغییر دهید.

## راه‌اندازی و ساخت

### پیش‌نیازها

- JDK 17
- Android SDK با `platforms;android-35` و `build-tools;35.0.0`
- Android Studio Ladybug یا جدیدتر (Gradle 8.9، AGP 8.7.3)

### فایل `local.properties`

```properties
sdk.dir=C\:\\tools\\android-sdk
# برای حالت متصل به Supabase (اختیاری):
SUPABASE_URL=https://YOUR_PROJECT_REF.supabase.co
SUPABASE_ANON_KEY=YOUR_ANON_KEY
```

نمونه کامل در `.env.example` آمده است. `local.properties` و `keystore.properties` در `.gitignore` هستند.

### دستورهای ساخت و تست

```bash
# ویندوز (Git Bash) — مسیر JDK و SDK خود را تنظیم کنید
export JAVA_HOME="/c/Program Files/Java/jdk-17"
export ANDROID_HOME="C:\\Android\\Sdk"

./gradlew :app:testDebugUnitTest       # تست‌های واحد
./gradlew :app:assembleDebug           # ساخت APK دیباگ
./gradlew :app:bundleRelease           # ساخت AAB ریلیز
```

یا با Gradle نصب‌شده:

```bash
gradle :app:testDebugUnitTest :app:assembleDebug :app:bundleRelease --console=plain
```

### امضای ریلیز

فایل `keystore.properties` در ریشه پروژه (gitignored):

```properties
storeFile=goldtech-release.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=goldtech
keyPassword=YOUR_KEY_PASSWORD
```

اگر این فایل موجود نباشد، نسخه ریلیز با کلید دیباگ امضا می‌شود (فقط برای آزمایش). کلید ریلیز را در جای امن نگه دارید؛ برای انتشار در Google Play به همان کلید نیاز دارید.

## اتصال به Supabase

پوشه `supabase/` شامل موارد زیر است:

- `supabase/migrations/0001_initial_schema.sql` — جدول‌ها، کلیدهای خارجی، محدودیت‌ها (Constraints)، ایندکس‌ها، تریگرهای `updated_at` و تریگر ساخت پروفایل پس از ثبت‌نام در Auth.
- `supabase/migrations/0002_rls_functions_seed.sql` — سیاست‌های Row Level Security، توابع امن (`SECURITY DEFINER`) و RPCهای اتمیک، گرنت‌ها و باکت‌ها/سیاست‌های Storage.
- `supabase/seed.sql` — دسته‌بندی‌ها، دسته‌های خدمات، محصولات نمونه، تصاویر و نظرات.

جدول‌ها: `profiles`, `technician_profiles`, `technician_documents`, `categories`, `products`, `product_images`, `favorites`, `cart_items`, `recently_viewed`, `addresses`, `service_categories`, `service_requests`, `service_assignments`, `listings`, `listing_images`, `orders`, `order_items`, `payments`, `reviews`, `notifications`, `audit_logs`.

### RPCهای اتمیک

| RPC | نقش | توضیح |
|---|---|---|
| `accept_service_request(request_id)` | تکنسین تأییدشده | قفل ردیف + یکتایی `service_assignments.request_id`؛ فقط یک تکنسین موفق می‌شود |
| `update_service_status(request_id, new_status)` | تکنسین مسئول | فقط `ACCEPTED → IN_PROGRESS → COMPLETED` |
| `cancel_service_request(request_id)` | مشتری/مدیر | فقط در وضعیت `PENDING` یا `ACCEPTED` |
| `reject_service_request(request_id, reason)` | مدیر | فقط درخواست‌های `PENDING` با دلیل اجباری |
| `place_order(items, address, simulate_success, idempotency_key)` | کاربر واردشده | قفل مشورتی روی Idempotency، خواندن قیمت/موجودی از دیتابیس، کاهش اتمیک موجودی، ثبت سفارش، اقلام و پرداخت Mock، اعلان و Audit Log |
| `admin_update_order_status(order_id, target)` | مدیر | انتقال‌های مجاز؛ در لغو، برگشت موجودی |
| `admin_set_user_role(user_id, role)` | مدیر | تغییر نقش با جلوگیری از حذف نقش مدیر فعلی |
| `review_technician(...)` / `review_listing(...)` | مدیر | تأیید یا رد با دلیل اجباری + اعلان + Audit Log |
| `submit_technician_verification(...)` | کاربر | ذخیره اتمیک پروفایل و مدارک با وضعیت `PENDING` |
| `add_review(...)` | کاربر | ثبت/ویرایش نظر و به‌روزرسانی میانگین امتیاز محصول |
| `increment_listing_views(...)` | عمومی | افزایش امن بازدید آگهی تأییدشده |

### مراحل راه‌اندازی Supabase

```bash
# 1) نصب Supabase CLI و ورود
supabase login
supabase link --project-ref YOUR_PROJECT_REF

# 2) اجرای مایگریشن‌ها و داده نمونه
supabase db push
psql "$SUPABASE_DB_URL" -f supabase/seed.sql
```

یا فایل‌های SQL را به ترتیب در **SQL Editor** داشبورد Supabase اجرا کنید (`0001` سپس `0002` سپس `seed.sql`).

3) در **Authentication → Providers → Phone** (یا Email) ورود را فعال کنید و برای آزمایش، تأیید خودکار شماره را در حالت توسعه فعال نگه دارید. کاربران نمونه را با متادیتای `full_name` و `phone` بسازید (جدول حساب‌ها در بالا) و سپس مدیر را ارتقا دهید:

```sql
update public.profiles set role = 'ADMIN' where phone = '09120000001';
```

4) در `local.properties` مقدار `SUPABASE_URL` و `SUPABASE_ANON_KEY` را قرار داده و پروژه را دوباره بسازید. برای آپلود تصاویر، فایل‌ها را در باکت‌های `equipment`، `listings`، `services` یا `technician-documents` (پوشه `auth.uid()`) قرار دهید.

> **مهم:** فایل‌های SQL و معماری سرور آماده هستند، اما چون پروژه Supabase و کلیدها در زمان توسعه در دسترس نبود، اتصال واقعی به Supabase در این محیط تست نشده است. حالت پیش‌فرض و تست‌شده، حالت محلی Room است.

## Authentication و OTP توسعه

- ثبت‌نام: نام، شماره موبایل و رمز عبور → اعتبارسنجی → ارسال کد → تأیید شماره → ساخت حساب با نقش مشتری.
- ورود: شماره موبایل و رمز عبور؛ شماره‌ها با پیشوند `+98`، `98`، ارقام فارسی/عربی و بدون صفر ابتدایی نرمال‌سازی می‌شوند.
- کد تأیید در حالت توسعه `123456` است و در صفحه OTP نمایش داده می‌شود (با لمس کارت، خودکار پر می‌شود).
- `OtpSender` یک واسط مستقل در `core/network/OtpSender.kt` است. برای اتصال پیامک واقعی، پیاده‌سازی‌ای جایگزین کنید که کد را از سرور/سرویس پیامک ارسال کند؛ کد را هرگز در اپ کلاینت تولید یا اعتبارسنجی نکنید.
- نشست کاربر در DataStore ذخیره می‌شود و پس از بازگشایی برنامه بازیابی می‌شود.

## پرداخت شبیه‌سازی‌شده

- در صفحه تسویه‌حساب، انتخاب «پرداخت موفق» یا «پرداخت ناموفق» شبیه‌سازی می‌شود.
- هر تلاش تسویه یک `idempotencyKey` دارد؛ در حالت محلی، سفارش و پرداخت با ایندکس یکتا محافظت می‌شوند و تکرار همان کلید، همان سفارش را برمی‌گرداند.
- در پرداخت ناموفق، موجودی رزروشده به محصولات برگشت داده می‌شود، سبد خرید حفظ می‌شود و تراکنش ناموفق در تاریخچه پرداخت‌ها ثبت می‌شود.
- تراکنش‌های موفق موجودی را کاهش می‌دهند و در تاریخچه پرداخت و جزئیات سفارش دیده می‌شوند.
- در نسخه Supabase، `place_order` همین منطق را به‌صورت اتمیک در دیتابیس اجرا می‌کند. برای درگاه واقعی، تأیید پرداخت باید با Webhook سرور و در یک Edge Function/تانک انجام شود، نه در اپ.

## اعلان‌ها و آماده‌سازی FCM

- اعلان‌های درون‌برنامه‌ای در Room (و در حالت سرور در جدول `notifications`) ذخیره می‌شوند: سفارش جدید، پذیرش خدمات، تغییر وضعیت خدمات، نتیجه پرداخت، تأیید/رد آگهی و تکنسین.
- شمارنده خوانده‌نشده در صفحه خانه، علامت‌گذاری خوانده‌شده و «خواندن همه» پیاده‌سازی شده است.
- لمس اعلان، کاربر را به صفحه مرتبط می‌برد (جزئیات سفارش، درخواست خدمات، آگهی یا درخواست تکنسین).
- واسط `PushNotificationSender` در `core/network/FcmNotifier.kt` نقطه اتصال آینده FCM است؛ در حال حاضر پیاده‌سازی No-op دارد.

## تست‌ها

تست‌های واحد (JUnit 4 + kotlinx-coroutines-test) در `app/src/test/java/com/goldtech/app/`:

- `core/utils/FormattersAndValidatorsTest` — ارقام فارسی/انگلیسی، قالب تومان، تبدیل تاریخ شمسی، نرمال‌سازی موبایل، اعتبارسنجی رمز/قیمت، هش رمز عبور.
- `domain/WorkflowRulesTest` — کنترل دسترسی نقش‌ها، قوانین آگهی، گردش کار خدمات و سفارش، محاسبه ارسال و قیمت، اعتبارسنجی آگهی و تکنسین.
- `domain/AuthUseCasesTest` — اعتبارسنجی ورود، OTP ثبت‌نام، تأیید کد و ویرایش پروفایل.
- `domain/UseCaseRulesTest` — **تست‌های Authorization و Workflow:** پذیرش اتمیک توسط تکنسین (شامل دو تکنسین با وضعیت کهنه)، رد تکنسین تأییدنشده، تغییر وضعیت خدمات، لغو/رد درخواست، ثبت سفارش و Idempotency، تغییر وضعیت سفارش، قوانین آگهی، تأیید تکنسین.
- `data/remote/MockPaymentGatewayTest` — پرداخت موفق، ناموفق، مبلغ نامعتبر و مرجع قطعی خطا.

اجرا: `./gradlew :app:testDebugUnitTest` — گزارش HTML در `app/build/reports/tests/testDebugUnitTest/index.html`.

> تست‌های JVM هستند. تست‌های Instrumentation/Robolectric برای DAOهای Room و تست یکپارچه Supabase در این محیط (بدون شبیه‌ساز/پروژه Supabase) اضافه نشده‌اند.

## خروجی‌های المنت

پس از اجرای دستورهای ساخت:

- APK دیباگ: `app/build/outputs/apk/debug/app-debug.apk` (شناسه `com.goldtech.app.debug`)
- AAB ریلیز: `app/build/outputs/bundle/release/app-release.aab` (شناسه `com.goldtech.app`)
- نسخه کپی‌شده در پوشه `dist/` (در صورت وجود)

مشخصات اپ: `minSdk 26` (اندروید ۸)، `compileSdk/targetSdk 35`، نسخه `1.0.0`، Kotlin 2.0.21، AGP 8.7.3، Gradle 8.9.

## محدودیت‌ها

- **Supabase:** مایگریشن‌ها، RLS، RPCها و seed نوشته شده‌اند اما روی پروژه واقعی Supabase اجرا/تست نشده‌اند؛ اتصال شبکه‌ای به Supabase در این محیط ممکن نبود. اپ در حالت پیش‌فرض با Room کار می‌کند و آپلود تصاویر در حالت آفلاین به فایل محلی دستگاه/دارایی‌های برنامه محدود است.
- **SMS واقعی:** پیاده‌سازی نشده؛ فقط کد OTP توسعه فعال است و نقطه اتصال `OtpSender` آماده است.
- **درگاه پرداخت واقعی:** شبیه‌سازی شده است (`MockPaymentGateway`).
- **Running روی دستگاه:** APK ساخته و با ابزار بررسی می‌شود، اما در این محیط شبیه‌ساز یا دستگاه اندرویدی متصل نبود؛ بنابراین UI به‌صورت بصری روی دستگاه اجرا و بررسی نشده است.
- **FCM:** فقط معماری و واسط آماده است؛ سرویس Firebase اضافه نشده است.
- **تصاویر محصولات:** تصاویر داخل `assets/images` قرار دارند؛ در seed Supabase از URL نمونه استفاده شده و باید تصاویر واقعی در Storage بارگذاری و URLها جایگزین شوند.

---

ساخته‌شده به‌عنوان یک نمونه‌کار حرفه‌ای اندروید — **GoldTech**.
