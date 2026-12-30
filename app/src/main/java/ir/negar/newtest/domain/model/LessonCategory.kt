package ir.negar.donyayeminoo_khordsalan.domain.model

enum class LessonCategory(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val accentColorHex: Long,
    val isCore: Boolean,
) {
    COLORS(
        id = "COLORS",
        titleFa = "رنگ‌ها",
        titleEn = "Colors",
        accentColorHex = 0xFFE06D8A,
        isCore = true,
    ),
    NUMBERS(
        id = "NUMBERS",
        titleFa = "اعداد",
        titleEn = "Numbers",
        accentColorHex = 0xFF2F8573,
        isCore = true,
    ),
    ALPHABET_ANIMALS(
        id = "ALPHABET_ANIMALS",
        titleFa = "الفبا و حیوانات",
        titleEn = "Alphabet & Animals",
        accentColorHex = 0xFFE69F22,
        isCore = true,
    ),
    BASIC_ENGLISH(
        id = "BASIC_ENGLISH",
        titleFa = "انگلیسی پایه",
        titleEn = "Basic English",
        accentColorHex = 0xFF3E7CB1,
        isCore = true,
    ),
    SHAPES_SIZES(
        id = "SHAPES_SIZES",
        titleFa = "شکل‌ها و اندازه‌ها",
        titleEn = "Shapes & Sizes",
        accentColorHex = 0xFF7B6BB5,
        isCore = false,
    ),
    ENV_SOUNDS(
        id = "ENV_SOUNDS",
        titleFa = "صداهای محیط",
        titleEn = "Environmental Sounds",
        accentColorHex = 0xFF2B8A82,
        isCore = false,
    ),
    DAILY_HABITS(
        id = "DAILY_HABITS",
        titleFa = "عادت‌های روزانه",
        titleEn = "Daily Habits",
        accentColorHex = 0xFFE07A5F,
        isCore = false,
    );

    companion object {
        fun fromId(value: String): LessonCategory =
            entries.firstOrNull { it.id.equals(value, ignoreCase = true) } ?: COLORS
    }
}
