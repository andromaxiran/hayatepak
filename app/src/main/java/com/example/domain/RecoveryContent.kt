package com.example.domain

import com.example.data.local.SubstanceCategory

data class SubstancePreset(
    val name: String,
    val category: SubstanceCategory,
    val defaultUnit: String,
    val defaultDailyAmount: Double,
    val defaultCostToman: Long
)

data class CleanMilestone(
    val id: String,
    val title: String,
    val daysRequired: Int,
    val description: String
)

data class HealthRecoveryStage(
    val id: String,
    val title: String,
    val hoursRequired: Long,
    val description: String
)

data class GroundingStep(
    val title: String,
    val description: String
)

object RecoveryContent {

    val substancePresets = listOf(
        SubstancePreset("تریاک و شیره", SubstanceCategory.OPIOIDS, "نوبت", 3.0, 200_000L),
        SubstancePreset("متادون / ب۲", SubstanceCategory.OPIOIDS, "قرص / میلی", 2.0, 120_000L),
        SubstancePreset("هروئین", SubstanceCategory.OPIOIDS, "نوبت", 3.0, 300_000L),
        SubstancePreset("گل / ماری‌جوانا", SubstanceCategory.PSYCHEDELICS, "نوبت", 2.0, 150_000L),
        SubstancePreset("شیشه / محرک‌ها", SubstanceCategory.PSYCHEDELICS, "نوبت", 2.0, 250_000L),
        SubstancePreset("اکستازی / ال‌اس‌دی", SubstanceCategory.PSYCHEDELICS, "دوز", 1.0, 350_000L),
        SubstancePreset("سایر مواد / سفارشی", SubstanceCategory.CUSTOM, "واحد", 2.0, 100_000L)
    )

    val triggerOptions = listOf(
        "استرس و فشار",
        "تنهایی",
        "بی‌خوابی",
        "خستگی جسمی",
        "خشم یا غم",
        "جمع قدیمی",
        "بی‌حوصلگی",
        "درد جسمی",
        "خاطرات گذشته",
        "مشاجره"
    )

    val goalCategories = listOf(
        "سلامتی",
        "مالی",
        "روابط",
        "ذهنی",
        "روزانه"
    )

    val motivationalQuotes = listOf(
        "لازم نیست تمام جاده را همین امروز طی کنی؛ فقط همین یک پله را با آرامش بردار.",
        "هر موج وسوسه مانند ابر گذرا است؛ چند نفس عمیق بکش و عبور آن را تماشا کن.",
        "شجاعت واقعی در بی‌نقص بودن نیست، در دوباره برخاستن و ادامه دادن است.",
        "امروز که مراقب خودت هستی، بهترین هدیه را به آینده خودت می‌دهی.",
        "آرامش پایدار از تصمیم‌های کوچک و پیوسته امروز ساخته می‌شود.",
        "اگر دیروز سخت بود، امروز فرصتی تازه است؛ بدن و ذهن تو در حال ترمیم هستند.",
        "به خودت بابت هر ساعت پاکی و مقاومت افتخار کن؛ این دستاورد واقعی است.",
        "تو خیلی بزرگ‌تر و قدرتمندتر از یک وسوسه چنددقیقه‌ای هستی.",
        "هر نه گفتن به مصرف، یک بله بلند به آزادی، سلامت و عزت‌نفس است.",
        "تغییر واقعی آرام و پیوسته اتفاق می‌افتد؛ به روند پله‌پله خود اعتماد کن.",
        "وقتی ذهن خسته است، استراحت کن و آب بنوش؛ تصمیم‌های بزرگ را با آرامش بگیر.",
        "هیچ‌کس از مسیر بهبودی پشیمان نمی‌شود؛ یک قدم کوچک امروز، فردایی روشن می‌سازد.",
        "تو حق داری بدون وابستگی نفس بکشی، بخوابی و از زندگی لذت ببری.",
        "در لحظه‌های سخت فقط ۱۵ دقیقه صبر کن؛ ذهن دوباره آرام می‌گیرد.",
        "هر بار که احساساتت را بدون فرار می‌پذیری، قوی‌تر می‌شوی.",
        "پشتیبانی و مهربانی با خودت نیمی از مسیر ترک است.",
        "بدنت برای بهبودی ساخته شده؛ هر روز بدون آسیب، گامی به سوی تعادل است.",
        "مقایسه نکن؛ تنها رقیب تو، دیروزِ خودت است."
    )

    val cleanlinessMilestones = listOf(
        CleanMilestone("d1", "اولین قدم", 1, "۲۴ ساعت نخست را با اراده پشت سر گذاشتی."),
        CleanMilestone("d3", "شروع تازه", 3, "سه روز پایداری؛ نقطه عطف حساس نخست."),
        CleanMilestone("d7", "یک هفته آزادی", 7, "هفت روز پیوسته مراقبت از جسم و روان."),
        CleanMilestone("d14", "دو هفته پایداری", 14, "عادت‌های سالم آرام‌آرام در حال شکل‌گیری‌اند."),
        CleanMilestone("d30", "یک ماه طلایی", 30, "سی روز افتخار؛ یک ماه کامل پاکی و امید."),
        CleanMilestone("d60", "دو ماه تعادل", 60, "انرژی روزانه و کیفیت خواب بهتر می‌شود."),
        CleanMilestone("d90", "فصل رهایی", 90, "سه ماه استمرار؛ پایه‌های سبک زندگی جدید محکم شد."),
        CleanMilestone("d180", "نیم سال روشنایی", 180, "شش ماه پایداری و بازگشت اعتمادبه‌نفس عمیق."),
        CleanMilestone("d365", "یک سال زندگی نو", 365, "۳۶۵ روز پیروزی پله‌پله بر وابستگی.")
    )

    val healthRecoveryStages = listOf(
        HealthRecoveryStage(
            id = "h24",
            title = "شروع پاک‌سازی اولیه",
            hoursRequired = 24L,
            description = "بدن فرآیند کاهش سطح ماده در خون و بازگرداندن تعادل آب‌رسانی را آغاز می‌کند."
        ),
        HealthRecoveryStage(
            id = "h72",
            title = "آرام شدن ضربان و تنظیم بدن",
            hoursRequired = 72L,
            description = "نوسان‌های حاد جسمی به اوج خود می‌رسند و آرام‌آرام رو به کاهش می‌گذارند."
        ),
        HealthRecoveryStage(
            id = "d7",
            title = "بهبود اولیه اشتها و گوارش",
            hoursRequired = 7L * 24L,
            description = "سیستم گوارش و اشتها شروع به بازیابی ریتم طبیعی خود می‌کنند."
        ),
        HealthRecoveryStage(
            id = "d14",
            title = "تنظیم تدریجی خواب",
            hoursRequired = 14L * 24L,
            description = "سیکل خواب و بیداری منظم‌تر شده و حس سنگینی صبحگاهی کمتر می‌شود."
        ),
        HealthRecoveryStage(
            id = "d30",
            title = "شفافیت ذهن و تمرکز بیشتر",
            hoursRequired = 30L * 24L,
            description = "مه‌آلودگی ذهنی کاهش یافته و توانایی تصمیم‌گیری و حافظه کوتاه‌مدت بهبود می‌یابد."
        ),
        HealthRecoveryStage(
            id = "d60",
            title = "ثبات خلق‌وخو و کاهش اضطراب",
            hoursRequired = 60L * 24L,
            description = "پاسخ احساسی مغز متعادل‌تر شده و انرژی طبیعی روزانه پایدارتر می‌شود."
        ),
        HealthRecoveryStage(
            id = "d90",
            title = "بازسازی مسیرهای پاداش مغز",
            hoursRequired = 90L * 24L,
            description = "لذت بردن از فعالیت‌های ساده روزمره مثل ورزش، موسیقی و گفت‌وگو بازمی‌گردد."
        ),
        HealthRecoveryStage(
            id = "d180",
            title = "استقامت جسمی و آرامش پایدار",
            hoursRequired = 180L * 24L,
            description = "تاب‌آوری در برابر استرس افزایش یافته و سیستم ایمنی تقویت می‌شود."
        ),
        HealthRecoveryStage(
            id = "d365",
            title = "بازیابی عمیق و سبک زندگی سالم",
            hoursRequired = 365L * 24L,
            description = "پس از یک سال، بسیاری از آسیب‌های عملکردی کاهش چشمگیری یافته‌اند."
        )
    )

    val sosGroundingSteps = listOf(
        GroundingStep(
            title = "تغییر مکان فوری",
            description = "از فضایی که محرک وسوسه است خارج شوید و به محیطی روشن و امن بروید."
        ),
        GroundingStep(
            title = "نوشیدن یک لیوان آب خنک",
            description = "آب سرد سیستم عصبی را آرام کرده و توجه ذهن را به لحظه حال برمی‌گرداند."
        ),
        GroundingStep(
            title = "تکنیک ۵-۴-۳-۲-۱",
            description = "۵ چیز که می‌بینید، ۴ چیز که لمس می‌کنید و ۳ صدا که می‌شنوید را نام ببرید."
        ),
        GroundingStep(
            title = "گفت‌وگو با یک فرد امن",
            description = "تنهایی وسوسه را بزرگ می‌کند؛ با حامی یا یکی از نزدیکان مورد اعتماد تماس بگیرید."
        )
    )

    val emergencyHelplines = listOf(
        Pair("خط ملی اعتیاد", "09628"),
        Pair("اورژانس اجتماعی", "123")
    )
}
