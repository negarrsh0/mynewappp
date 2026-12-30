package ir.negar.donyayeminoo_khordsalan.domain.model

enum class SisterCharacter(
    val id: String,
    val nameFa: String,
    val nameEn: String,
    val age: Int,
    val roleFa: String,
    val roleEn: String,
    val greetingFa: String,
    val cheerFa: String,
    val encourageFa: String,
    val accentColorHex: Long,
    val idleAnimPath: String,
    val celebrateAnimPath: String,
) {
    MILA(
        id = "MILA",
        nameFa = "میلا",
        nameEn = "Mila",
        age = 2,
        roleFa = "میزبان رنگ‌ها و واکنش صوتی",
        roleEn = "Host for colors & sound reactions",
        greetingFa = "سلام کوچولو! بیا با هم رنگ‌ها رو پیدا کنیم!",
        cheerFa = "هورا! عالی بود!",
        encourageFa = "اشکال نداره، دوباره نگاه کن!",
        accentColorHex = 0xFFE07A9A,
        idleAnimPath = "flow_anims/mila_idle.mp4",
        celebrateAnimPath = "flow_anims/mila_celebrate.mp4",
    ),
    RAYA(
        id = "RAYA",
        nameFa = "رایا",
        nameEn = "Raya",
        age = 5,
        roleFa = "راهنمای اعداد، الفبا و انگلیسی",
        roleEn = "Guide for numbers, alphabet & English",
        greetingFa = "آماده‌ای با هم بشماریم و کلمه یاد بگیریم؟",
        cheerFa = "آفرین! خیلی باهوشی!",
        encourageFa = "نزدیک بودی! یک بار دیگه بشمار.",
        accentColorHex = 0xFF2F8573,
        idleAnimPath = "flow_anims/raya_idle.mp4",
        celebrateAnimPath = "flow_anims/raya_celebrate.mp4",
    ),
    MINO(
        id = "MINO",
        nameFa = "مینو",
        nameEn = "Mino",
        age = 7,
        roleFa = "چالشگر الگو، صداها و عادت‌های خوب",
        roleEn = "Challenger in patterns, sounds & habits",
        greetingFa = "وقت بازی و کشف کردن رازهای باحاله!",
        cheerFa = "واو! رکورد زدی!",
        encourageFa = "گوش تیز کن و دوباره امتحان کن!",
        accentColorHex = 0xFFE6A21A,
        idleAnimPath = "flow_anims/mino_idle.mp4",
        celebrateAnimPath = "flow_anims/mino_celebrate.mp4",
    ),
    RAHA(
        id = "RAHA",
        nameFa = "رها",
        nameEn = "Raha",
        age = 11,
        roleFa = "نگهبان صندوق ستاره‌ها و راهنمای والدین",
        roleEn = "Keeper of the star chest & parent guide",
        greetingFa = "هر ستاره یک برچسب قشنگ توی صندوق منتظرته!",
        cheerFa = "یک ستاره درخشان دیگه به صندوق اضافه شد!",
        encourageFa = "عجله نکن، هر وقت آماده بودی ادامه بده.",
        accentColorHex = 0xFF2B8A82,
        idleAnimPath = "flow_anims/raha_idle.mp4",
        celebrateAnimPath = "flow_anims/raha_celebrate.mp4",
    );

    companion object {
        fun fromId(value: String): SisterCharacter =
            entries.firstOrNull { it.id.equals(value, ignoreCase = true) } ?: MILA
    }
}
