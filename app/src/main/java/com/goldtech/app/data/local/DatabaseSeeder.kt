package com.goldtech.app.data.local

import com.goldtech.app.core.utils.AppConstants
import com.goldtech.app.core.utils.PasswordHasher
import com.goldtech.app.data.local.entity.AddressEntity
import com.goldtech.app.data.local.entity.AuditLogEntity
import com.goldtech.app.data.local.entity.CategoryEntity
import com.goldtech.app.data.local.entity.FavoriteEntity
import com.goldtech.app.data.local.entity.ListingEntity
import com.goldtech.app.data.local.entity.NotificationEntity
import com.goldtech.app.data.local.entity.OrderEntity
import com.goldtech.app.data.local.entity.PaymentEntity
import com.goldtech.app.data.local.entity.ProductEntity
import com.goldtech.app.data.local.entity.RecentlyViewedEntity
import com.goldtech.app.data.local.entity.ReviewEntity
import com.goldtech.app.data.local.entity.ServiceAssignmentEntity
import com.goldtech.app.data.local.entity.ServiceCategoryEntity
import com.goldtech.app.data.local.entity.ServiceRequestEntity
import com.goldtech.app.data.local.entity.TechnicianDocumentEntity
import com.goldtech.app.data.local.entity.TechnicianProfileEntity
import com.goldtech.app.data.local.entity.UserEntity
import com.goldtech.app.domain.model.Address
import com.goldtech.app.domain.model.OrderItem
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseSeeder @Inject constructor(private val dao: GoldTechDao) {
    private val mutex = Mutex()

    suspend fun seedIfNeeded() = mutex.withLock {
        if (dao.countUsers() > 0) return@withLock
        seed()
    }

    private fun asset(name: String): String = AppConstants.ASSET_BASE + name

    private suspend fun seed() {
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        val hour = 3_600_000L
        val salt = PasswordHasher.generateSalt()
        val pass = PasswordHasher.hash(AppConstants.DEMO_PASSWORD, salt)

        // ---------- Users ----------
        val admin = UserEntity("user_admin", "امیرحسین نادری", AppConstants.DEMO_ADMIN_PHONE, "admin@goldtech.ir", pass, salt, "ADMIN", "", true, now - 120 * day)
        val customer = UserEntity("user_customer", "سارا محمدی", AppConstants.DEMO_CUSTOMER_PHONE, "sara@example.com", pass, salt, "CUSTOMER", "", true, now - 60 * day)
        val tech = UserEntity("user_tech", "مهدی کریمی", AppConstants.DEMO_TECHNICIAN_PHONE, "mehdi@example.com", pass, salt, "TECHNICIAN", "", true, now - 90 * day)
        val techPending = UserEntity("user_tech_pending", "رضا احمدی", AppConstants.DEMO_TECHNICIAN_PENDING_PHONE, "reza@example.com", pass, salt, "TECHNICIAN", "", true, now - 4 * day)
        dao.insertUser(admin); dao.insertUser(customer); dao.insertUser(tech); dao.insertUser(techPending)

        // ---------- Addresses ----------
        val homeAddress = Address("addr_home", customer.id, "خانه", "سارا محمدی", customer.phone, "تهران", "تهران", "خیابان ولیعصر، کوچه بهار، پلاک ۱۲، واحد ۴", "1968743211", true)
        val workAddress = Address("addr_work", customer.id, "کارگاه", "سارا محمدی", customer.phone, "تهران", "کرج", "شهرک صنعتی بهارستان، خیابان گلستان، پلاک ۲۸", "3149876543", false)
        dao.upsertAddress(homeAddress.toAddressEntity()); dao.upsertAddress(workAddress.toAddressEntity())

        // ---------- Technician profiles ----------
        dao.upsertTechnicianProfile(
            TechnicianProfileEntity(tech.id, tech.fullName, tech.phone, "تعمیر کمپرسور و سیستم‌های هوای فشرده", 12, "کارشناس مکانیک و تعمیرکار ارشد کمپرسورهای اسکرو و پیستونی با ۱۲ سال سابقه در صنایع مختلف.", "تهران", "0012345678", "TH-4521", "APPROVED", null, 4.9, 38, now - 85 * day, now - 82 * day)
        )
        dao.insertTechnicianDocument(TechnicianDocumentEntity("doc_1", tech.id, "کارت ملی", "national_id", asset("calibration_device.jpg"), "APPROVED", now - 85 * day))
        dao.insertTechnicianDocument(TechnicianDocumentEntity("doc_2", tech.id, "گواهی مهارت فنی", "certificate", asset("generator.jpg"), "APPROVED", now - 85 * day))

        dao.upsertTechnicianProfile(
            TechnicianProfileEntity(techPending.id, techPending.fullName, techPending.phone, "نصب و راه‌اندازی تجهیزات برق صنعتی", 5, "تکنسین برق صناعی با تمرکز بر نصب و راه‌اندازی ژنراتور و تابلوهای برق.", "اصفهان", "0098765432", "EL-7781", "PENDING", null, 0.0, 0, now - 2 * day, null)
        )
        dao.insertTechnicianDocument(TechnicianDocumentEntity("doc_3", techPending.id, "کارت ملی", "national_id", asset("calibration_device.jpg"), "PENDING", now - 2 * day))
        dao.insertTechnicianDocument(TechnicianDocumentEntity("doc_4", techPending.id, "گواهی مهارت فنی", "certificate", asset("welding_machine.jpg"), "PENDING", now - 2 * day))

        // ---------- Catalog ----------
        val categories = listOf(
            CategoryEntity("cat_compressor", "کمپرسور و هوای فشرده", "compressor", "air", 1, true),
            CategoryEntity("cat_welding", "جوشکاری و برش", "welding", "welding", 2, true),
            CategoryEntity("cat_power", "تولید برق و ژنراتور", "power", "power", 3, true),
            CategoryEntity("cat_cnc", "ماشین‌کاری CNC", "cnc", "cnc", 4, true),
            CategoryEntity("cat_hydraulic", "هیدرولیک و پرس", "hydraulic", "hydraulic", 5, true),
            CategoryEntity("cat_lifting", "بالابر و لیفتراک", "lifting", "lifting", 6, true),
            CategoryEntity("cat_tools", "ابزار صنعتی و اندازه‌گیری", "tools", "tools", 7, true)
        )
        dao.insertCategories(categories)
        val catName = categories.associate { it.id to it.name }

        fun product(
            id: String, cat: String, name: String, brand: String, model: String, price: Long, stock: Int,
            image: String, description: String, specs: Map<String, String>, rating: Double = 4.5,
            reviews: Int = 0, featured: Boolean = false, sales: Int = 0, createdDaysAgo: Long = 30
        ) = ProductEntity(
            id, cat, catName[cat].orEmpty(), name, brand, model, description, specs, price, stock,
            listOf(asset(image)), rating, reviews, featured, true, sales, now - createdDaysAgo * day
        )

        val products = listOf(
            product(
                "prod_comp_1", "cat_compressor", "کمپرسور اسکرو ۷.۵ کیلووات", "Atlas Copco", "GA 7.5", 285_000_000L, 4, "air_compressor.jpg",
                "کمپرسور اسکرو روغن‌کاری‌شده با راندمان بالا، مناسب کارگاه‌های تولیدی و خطوط هوای فشرده پیوسته. مجهز به کنترلر الکترونیکی هوشمند و سیستم خاموش‌شدن خودکار.",
                mapOf("توان موتور" to "۷.۵ کیلووات", "ظرفیت تخلیه" to "۱.۲ متر مکعب بر دقیقه", "فشار کاری" to "۸ بار", "نوع" to "اسکرو روغن‌کاری‌شده", "سطح صدا" to "۶۷ دسی‌بل"),
                rating = 4.8, reviews = 24, featured = true, sales = 18, createdDaysAgo = 48
            ),
            product(
                "prod_comp_2", "cat_compressor", "کمپرسور پیستونی ۳ اسب", "Boge", "P 300", 68_500_000L, 7, "air_compressor.jpg",
                "کمپرسور پیستونی تک‌فاز با تانک ۱۰۰ لیتری و شیر اطمینان، مناسب رنگ‌آمیزی، بادگیری لاستیک و مصارف کارگاهی سبک.",
                mapOf("توان موتور" to "۳ اسب بخار", "حجم تانک" to "۱۰۰ لیتر", "فشار کاری" to "۱۰ بار", "ولتاژ" to "۲۲۰ ولت"),
                rating = 4.5, reviews = 11, sales = 22, createdDaysAgo = 40
            ),
            product(
                "prod_comp_3", "cat_compressor", "درایر تبریدی ۱۰۰ لیتری", "Kaeser", "TD 61", 74_000_000L, 0, "air_compressor.jpg",
                "درایر تبریدی برای حذف رطوبت هوای فشرده و محافظت از ابزارهای پنوماتیک. نقطه شبنم پایین و مصرف انرژی بهینه.",
                mapOf("ظرفیت" to "۱۰۰ لیتر بر ثانیه", "نقطه شبنم" to "۳ درجه سانتی‌گراد", "فشار مجاز" to "۱۶ بار", "ولتاژ" to "۲۲۰ ولت"),
                rating = 4.6, reviews = 6, sales = 9, createdDaysAgo = 35
            ),
            product(
                "prod_weld_1", "cat_welding", "دستگاه جوش اینورتر ۳۰۰ آمپر", "Kemppi", "Master 315", 92_000_000L, 6, "welding_machine.jpg",
                "دستگاه جوش اینورتر حرفه‌ای سه‌فاز با قابلیت جوشکاری الکترود و TIG، مجهز به نمایشگر دیجیتال و محافظت حرارتی. مناسب کارگاه‌های سنگین و پروژه‌های صناعی.",
                mapOf("جریان خروجی" to "۳۰۰ آمپر", "ولتاژ ورودی" to "۳۸۰ ولت سه‌فاز", "چرخه کاری" to "۶۰٪ در ۲۵۰ آمپر", "وزن" to "۲۴ کیلوگرم"),
                rating = 4.9, reviews = 35, featured = true, sales = 31, createdDaysAgo = 45
            ),
            product(
                "prod_weld_2", "cat_welding", "دستگاه برش پلاسما ۱۰۵ آمپر", "Hypertherm", "Powermax 105", 245_000_000L, 2, "welding_machine.jpg",
                "سیستم برش پلاسما صنعتی با قابلیت برش تمیز ورق‌های تا ۳۸ میلی‌متر. سازگار با میزهای CNC و مناسب صنایع فلزی.",
                mapOf("جریان خروجی" to "۱۰۵ آمپر", "ضخامت برش" to "تا ۳۸ میلی‌متر", "ولتاژ ورودی" to "۳۸۰ ولت", "گاز" to "هوا یا نیتروژن"),
                rating = 4.7, reviews = 8, sales = 6, createdDaysAgo = 32
            ),
            product(
                "prod_power_1", "cat_power", "ژنراتور دیزلی ۵۰ کاوا", "Caterpillar", "DE50", 620_000_000L, 2, "generator.jpg",
                "ژنراتور دیزلی بی‌صدا با توان ۵۰ کاوا، مناسب کارخانه‌ها، پروژه‌های عمرانی و تأمین برق اضطراری. شامل تابلو کنترل دیجیتال و سیستم پیش‌گرمکن.",
                mapOf("توان خروجی" to "۵۰ کاوا / ۴۰ کیلووات", "نوع سوخت" to "دیزل", "مخزن سوخت" to "۲۰۰ لیتر", "سطح صدا" to "۷۵ دسی‌بل در ۷ متر", "وزن" to "۱٬۲۰۰ کیلوگرم"),
                rating = 4.8, reviews = 12, featured = true, sales = 7, createdDaysAgo = 50
            ),
            product(
                "prod_power_2", "cat_power", "موتور برق بنزینی ۵.۵ کیلووات", "Honda", "GX390", 84_000_000L, 10, "generator.jpg",
                "موتور برق بنزینی قابل حمل با موتور اصیل هوندا، استارت دستی و خروجی ۲۲۰ ولت. مناسب کارگاه‌های کوچک و مصارف خانگی.",
                mapOf("توان خروجی" to "۵.۵ کیلووات", "نوع سوخت" to "بنزین", "مخزن سوخت" to "۲۵ لیتر", "استارت" to "دستی", "وزن" to "۸۲ کیلوگرم"),
                rating = 4.6, reviews = 19, sales = 27, createdDaysAgo = 42
            ),
            product(
                "prod_cnc_1", "cat_cnc", "دستگاه تراش CNC دو محوره", "Haas", "ST-20", 1_850_000_000L, 1, "cnc_lathe.jpg",
                "مرکز تراش CNC صنعتی با دقت بالا، کنترلر Haas و قابلیت فرزکاری محورهای کمکی. مناسب تولید انبوه قطعات فلزی دقیق.",
                mapOf("حداکثر قطر کار" to "۳۲۰ میلی‌متر", "حداکثر طول کار" to "۵۸۴ میلی‌متر", "توان اسپیندل" to "۱۴.۹ کیلووات", "سرعت اسپیندل" to "۴٬۰۰۰ دور بر دقیقه", "کنترلر" to "Haas NEXT"),
                rating = 4.9, reviews = 5, featured = true, sales = 3, createdDaysAgo = 55
            ),
            product(
                "prod_hyd_1", "cat_hydraulic", "پرس هیدرولیک ۱۰۰ تن", "Schuler", "HP-100", 760_000_000L, 2, "hydraulic_press.jpg",
                "پرس هیدرولیک ۱۰۰ تن با شیرهای تناسبی و سیستم ایمنی دو دسته، مناسب خم‌کاری، پرسکاری و فرم‌دهی ورق‌های صنعتی.",
                mapOf("نیروی پرس" to "۱۰۰ تن", "کورس پیستون" to "۲۵۰ میلی‌متر", "توان موتور" to "۱۱ کیلووات", "فشار کاری" to "۲۵۰ بار"),
                rating = 4.7, reviews = 7, sales = 5, createdDaysAgo = 38
            ),
            product(
                "prod_lift_1", "cat_lifting", "لیفتراک دیزلی ۳ تن", "Toyota", "FD30", 980_000_000L, 1, "forklift.jpg",
                "لیفتراک دیزلی ۳ تن با دکل سه‌طبقه و ارتفاع بالابر ۴.۵ متر. سیستم انتقال قدرت اتوماتیک و کابین ایمن با دید کامل.",
                mapOf("ظرفیت بار" to "۳٬۰۰۰ کیلوگرم", "ارتفاع بالابر" to "۴.۵ متر", "نوع سوخت" to "دیزل", "وزن" to "۴٬۳۰۰ کیلوگرم", "حداکثر سرعت" to "۱۹ کیلومتر بر ساعت"),
                rating = 4.8, reviews = 14, featured = true, sales = 4, createdDaysAgo = 46
            ),
            product(
                "prod_tool_1", "cat_tools", "آچار بکس بادی صنعتی", "Chicago Pneumatic", "CP7782", 38_500_000L, 15, "torque_wrench.jpg",
                "آچار بکس بادی با گشتاور بالا برای باز و بسته کردن اتصالات سنگین صنعتی. بدنه آلومینیومی مقاوم و مصرف هوای بهینه.",
                mapOf("گشتاور" to "۱٬۴۰۰ نیوتن‌متر", "درایو" to "۱ اینچ", "مصرف هوا" to "۲۸ لیتر بر ثانیه", "وزن" to "۴.۸ کیلوگرم"),
                rating = 4.6, reviews = 28, sales = 42, createdDaysAgo = 28
            ),
            product(
                "prod_tool_2", "cat_tools", "کالیبراتور فشار دیجیتال", "Fluke", "700G", 116_000_000L, 5, "calibration_device.jpg",
                "کالیبراتور فشار دیجیتال با دقت ۰.۰۵٪ و بدنه ضد ضربه. مناسب کالیبراسیون ترانسمیترها، شیرهای اطمینان و تجهیزات اندازه‌گیری.",
                mapOf("محدوده فشار" to "۰ تا ۷۰۰ بار", "دقت" to "۰.۰۵٪ قرائت", "محافظت" to "IP67", "باتری" to "دو عدد AA"),
                rating = 4.9, reviews = 9, sales = 12, createdDaysAgo = 33
            )
        )
        dao.insertProducts(products)

        // ---------- Favorites & recently viewed ----------
        dao.insertFavorite(FavoriteEntity(customer.id, "prod_comp_1", now - 4 * day))
        dao.insertFavorite(FavoriteEntity(customer.id, "prod_lift_1", now - 2 * day))
        dao.upsertRecentlyViewed(RecentlyViewedEntity(customer.id, "prod_lift_1", now - 2 * hour))
        dao.upsertRecentlyViewed(RecentlyViewedEntity(customer.id, "prod_weld_1", now - 5 * hour))
        dao.upsertRecentlyViewed(RecentlyViewedEntity(customer.id, "prod_comp_1", now - day))

        // ---------- Service categories ----------
        dao.insertServiceCategories(
            listOf(
                ServiceCategoryEntity("svc_repair", "تعمیر تخصصی", "repair", "repair", "عیب‌یابی و تعمیر تجهیزات صنعتی در محل یا کارگاه", 850_000L, true),
                ServiceCategoryEntity("svc_install", "نصب و راه‌اندازی", "install", "install", "نصب، راه‌اندازی و آموزش اپراتور توسط تکنسین مجاز", 1_500_000L, true),
                ServiceCategoryEntity("svc_calibrate", "کالیبراسیون", "calibrate", "calibrate", "کالیبراسیون دقیق تجهیزات اندازه‌گیری و کنترل صنعتی", 1_200_000L, true),
                ServiceCategoryEntity("svc_maintain", "نگهداری پیشگیرانه", "maintain", "maintain", "سرویس دوره‌ای، بازرسی و افزایش عمر مفید دستگاه‌ها", 950_000L, true)
            )
        )

        // ---------- Service requests ----------
        val srv1 = ServiceRequestEntity(
            "srv_1", customer.id, "svc_repair", "تعمیر تخصصی", "کمپرسور اسکرو", "Atlas Copco", "GA 7.5",
            "دستگاه هنگام رسیدن به فشار ۶ بار با خطای دما خاموش می‌شود و فشار روغن پایین است. نیاز به بررسی فوری دارم.",
            listOf(asset("air_compressor.jpg")), homeAddress.fullText, now + 2 * day, "۹ تا ۱۲", "PENDING", null, null,
            850_000L, null, now - 5 * hour, now - 5 * hour
        )
        val srv2 = ServiceRequestEntity(
            "srv_2", customer.id, "svc_install", "نصب و راه‌اندازی", "دستگاه جوش اینورتر", "Kemppi", "Master 315",
            "نیاز به نصب دستگاه جوش جدید در کارگاه، سیم‌کشی سه‌فاز و آموزش اپراتور برای شروع کار داریم.",
            listOf(asset("welding_machine.jpg")), workAddress.fullText, now + day, "۱۵ تا ۱۸", "ACCEPTED", tech.id, tech.fullName,
            1_500_000L, null, now - day, now - 3 * hour
        )
        val srv3 = ServiceRequestEntity(
            "srv_3", customer.id, "svc_calibrate", "کالیبراسیون", "کالیبراتور فشار دیجیتال", "Fluke", "700G",
            "کالیبراسیون سالانه کالیبراتور فشار و صدور گواهی کالیبراسیون برای ممیزی ISO.",
            listOf(asset("calibration_device.jpg")), homeAddress.fullText, now - 20 * day, "۹ تا ۱۲", "COMPLETED", tech.id, tech.fullName,
            1_200_000L, null, now - 22 * day, now - 19 * day
        )
        val srv4 = ServiceRequestEntity(
            "srv_4", customer.id, "svc_install", "نصب و راه‌اندازی", "ژنراتور دیزلی", "Caterpillar", "DE50",
            "نصب و راه‌اندازی ژنراتور ۵۰ کاوا در محل کارگاه و اتصال به تابلو برق اضطراری. نیاز به بازدید و برآورد هزینه دارم.",
            emptyList(), workAddress.fullText, now + 4 * day, "۹ تا ۱۲", "PENDING", null, null,
            1_500_000L, null, now - 2 * hour, now - 2 * hour
        )
        dao.insertServiceRequest(srv1); dao.insertServiceRequest(srv2); dao.insertServiceRequest(srv3); dao.insertServiceRequest(srv4)
        dao.insertAssignment(ServiceAssignmentEntity("asg_1", srv2.id, tech.id, now - 3 * hour, null))
        dao.insertAssignment(ServiceAssignmentEntity("asg_2", srv3.id, tech.id, now - 21 * day, now - 19 * day))

        // ---------- Listings ----------
        dao.upsertListing(
            ListingEntity(
                "lst_1", customer.id, customer.fullName, customer.phone, "لیفتراک دیزلی تویوتا ۳ تن، مدل ۲۰۱۸",
                "بالابر و لیفتراک", "Toyota", "FD30", 2018, "در حد نو",
                "لیفتراک دیزلی تویوتا ۳ تن با ۴٬۲۰۰ ساعت کارکرد. دکل سه‌طبقه سالم، لاستیک‌ها نو، سرویس کامل موتور و گیربکس انجام شده است. دستگاه در کارگاه قابل بازدید است.",
                780_000_000L, "تهران", listOf(asset("forklift.jpg")), "APPROVED", null, 124, now - 6 * day, now - 5 * day
            )
        )
        dao.upsertListing(
            ListingEntity(
                "lst_2", tech.id, tech.fullName, tech.phone, "دستگاه جوش اینورتر کمپی ۳۰۰ آمپر",
                "جوشکاری و برش", "Kemppi", "Master 315", 2021, "سالم",
                "دستگاه جوش کمپی مدل Master 315، ساخت ۲۰۲۱، دارای گارانتی سلامت فنی. کابل‌ها و انبر جوش همراه دستگاه تحویل داده می‌شود. امکان تست در محل وجود دارد.",
                68_000_000L, "کرج", listOf(asset("welding_machine.jpg")), "APPROVED", null, 86, now - 4 * day, now - 3 * day
            )
        )
        dao.upsertListing(
            ListingEntity(
                "lst_3", customer.id, customer.fullName, customer.phone, "پرس هیدرولیک ۶۰ تن دست دوم",
                "هیدرولیک و پرس", "Dake", "HP-60", 2016, "نیاز به تعمیر",
                "پرس هیدرولیک ۶۰ تن با بدنه سالم. شیر کنترل هیدرولیک نیاز به سرویس دارد و شیلنگ‌ها بهتر است تعویض شوند. قیمت با توجه به وضعیت دستگاه مناسب است.",
                195_000_000L, "اصفهان", listOf(asset("hydraulic_press.jpg")), "PENDING", null, 19, now - day, now - day
            )
        )
        dao.upsertListing(
            ListingEntity(
                "lst_4", customer.id, customer.fullName, customer.phone, "کمپرسور اسکرو اطلس کوپکو ۱۰ کیلووات",
                "کمپرسور و هوای فشرده", "Atlas Copco", "GA 11", 2019, "در حد نو",
                "کمپرسور اسکرو ۱۰ کیلووات با ۸٬۰۰۰ ساعت کارکرد و سرویس‌های دوره‌ای منظم. دستگاه به‌طور کامل تست شده و آماده بهره‌برداری است.",
                340_000_000L, "تهران", listOf(asset("generator.jpg")), "REJECTED", "تصاویر بارگذاری‌شده با دستگاه اعلام‌شده هم‌خوانی ندارد. لطفاً تصاویر واقعی کمپرسور را بارگذاری کنید.", 7, now - 2 * day, now - day
            )
        )
        dao.upsertListing(
            ListingEntity(
                "lst_5", tech.id, tech.fullName, tech.phone, "دستگاه تراش CNC کوچک Haas CL-1",
                "ماشین‌کاری CNC", "Haas", "CL-1", 2017, "سالم",
                "دستگاه تراش CNC هااس CL-1 با کنترلر روشن و اسپیندل بدون لرزش. مناسب تولید قطعات کوچک دقیق. دستگاه در کارگاه قابل بازدید و تست است.",
                620_000_000L, "شیراز", listOf(asset("cnc_lathe.jpg")), "APPROVED", null, 63, now - 3 * day, now - 2 * day
            )
        )

        // ---------- Reviews ----------
        val reviews = listOf(
            ReviewEntity("rev_1", "prod_comp_1", "seed_1", "حمیدرضا نجفی", 5, "کیفیت ساخت عالی و مصرف برق منطقی. بعد از سه ماه کار پیوسته هیچ افت فشار نداشتیم.", now - 12 * day),
            ReviewEntity("rev_2", "prod_comp_1", "seed_2", "شرکت پویا صنعت", 4, "دستگاه خوبی است. پشتیبانی و ارسال به موقع انجام شد.", now - 8 * day),
            ReviewEntity("rev_3", "prod_weld_1", "seed_3", "کارگاه فولاد آرین", 5, "قوس جوش بسیار پایدار است و در آمپر بالا هم افت ندارد. برای کار سنگین گزینه مطمئنی است.", now - 10 * day),
            ReviewEntity("rev_4", "prod_lift_1", "seed_4", "علی مرادی", 5, "لیفتراک سالم و فنی بود. کارشناسان گلدتک قبل از خرید هماهنگی بازدید را سریع انجام دادند.", now - 7 * day),
            ReviewEntity("rev_5", "prod_tool_1", "seed_5", "مجید کاظمی", 4, "گشتاور خوبی دارد و برای باز کردن پیچ‌های سنگین بسیار کاربردی است.", now - 5 * day)
        )
        reviews.forEach { dao.insertReview(it) }

        // ---------- Orders & payments ----------
        val order1Items = listOf(OrderItem("prod_tool_1", "آچار بکس بادی صنعتی", asset("torque_wrench.jpg"), 38_500_000L, 1), OrderItem("prod_tool_2", "کالیبراتور فشار دیجیتال", asset("calibration_device.jpg"), 116_000_000L, 1))
        val order2Items = listOf(OrderItem("prod_weld_1", "دستگاه جوش اینورتر ۳۰۰ آمپر", asset("welding_machine.jpg"), 92_000_000L, 1))
        val order3Items = listOf(OrderItem("prod_comp_2", "کمپرسور پیستونی ۳ اسب", asset("air_compressor.jpg"), 68_500_000L, 1))
        val order1 = OrderEntity("ord_1", customer.id, order1Items, homeAddress, 154_500_000L, 0L, 154_500_000L, "DELIVERED", "SUCCESS", "GT-884120", "seed_order_1", now - 25 * day, now - 21 * day)
        val order2 = OrderEntity("ord_2", customer.id, order2Items, workAddress, 92_000_000L, 0L, 92_000_000L, "PROCESSING", "SUCCESS", "GT-903511", "seed_order_2", now - 3 * day, now - day)
        val order3 = OrderEntity("ord_3", customer.id, order3Items, homeAddress, 68_500_000L, 0L, 68_500_000L, "PAYMENT_FAILED", "FAILED", "-", "seed_order_3", now - 6 * day, now - 6 * day)
        dao.insertOrder(order1); dao.insertOrder(order2); dao.insertOrder(order3)
        dao.insertPayment(PaymentEntity("pay_1", order1.id, customer.id, order1.total, "SUCCESS", "mock", "MOCK-810245", "seed_order_1", null, now - 25 * day))
        dao.insertPayment(PaymentEntity("pay_2", order2.id, customer.id, order2.total, "SUCCESS", "mock", "MOCK-917352", "seed_order_2", null, now - 3 * day))
        dao.insertPayment(PaymentEntity("pay_3", order3.id, customer.id, order3.total, "FAILED", "mock", "MOCK-FAILED-03", "seed_order_3", "موجودی حساب کافی نیست (شبیه‌سازی)", now - 6 * day))

        // ---------- Notifications ----------
        fun notify(id: String, userId: String, title: String, body: String, type: String, read: Boolean, related: String?, ago: Long) =
            NotificationEntity(id, userId, title, body, type, read, related, now - ago)

        listOf(
            notify("ntf_1", customer.id, "درخواست خدمات شما پذیرفته شد", "مهدی کریمی درخواست نصب دستگاه جوش شما را پذیرفت و به‌زودی با شما تماس می‌گیرد.", "SERVICE_STATUS", false, "srv_2", 3 * hour),
            notify("ntf_2", customer.id, "پرداخت ناموفق", "پرداخت سفارش کمپرسور پیستونی ناموفق بود. مبلغی از حساب شما کسر نشده است.", "PAYMENT", true, "ord_3", 6 * day),
            notify("ntf_3", customer.id, "سفارش شما تحویل شد", "سفارش با کد رهگیری GT-884120 تحویل شد. از خرید شما سپاسگزاریم.", "ORDER", true, "ord_1", 21 * day),
            notify("ntf_4", admin.id, "درخواست تأیید تکنسین", "رضا احمدی مدارک احراز هویت خود را ارسال کرده و در انتظار بررسی است.", "TECHNICIAN", false, techPending.id, 2 * day),
            notify("ntf_5", admin.id, "آگهی در انتظار تأیید", "آگهی «پرس هیدرولیک ۶۰ تن دست دوم» برای انتشار نیاز به تأیید دارد.", "LISTING", false, "lst_3", day),
            notify("ntf_6", tech.id, "کار جدید در منطقه شما", "درخواست تعمیر کمپرسور اسکرو در تهران ثبت شده است.", "SERVICE", false, "srv_1", 5 * hour),
            notify("ntf_7", tech.id, "کار جدید به شما تخصیص یافت", "درخواست نصب دستگاه جوش به شما تخصیص داده شد.", "SERVICE", false, "srv_2_detail", 3 * hour)
        ).forEach { dao.insertNotification(it) }

        // ---------- Audit logs ----------
        dao.insertAuditLog(AuditLogEntity("aud_1", admin.id, admin.fullName, "APPROVE_TECHNICIAN", "technician", tech.id, "مدارک تکنسین تأیید شد.", now - 82 * day))
        dao.insertAuditLog(AuditLogEntity("aud_2", admin.id, admin.fullName, "APPROVE_LISTING", "listing", "lst_1", "آگهی لیفتراک تأیید و منتشر شد.", now - 5 * day))
        dao.insertAuditLog(AuditLogEntity("aud_3", customer.id, customer.fullName, "PLACE_ORDER", "order", "ord_2", "سفارش با پرداخت موفق ثبت شد.", now - 3 * day))
    }
}

// Local helpers so the seeder can build entities from domain helpers.
private fun Address.toAddressEntity() = AddressEntity(id, userId, title, recipientName, phone, province, city, street, postalCode, isDefault)
