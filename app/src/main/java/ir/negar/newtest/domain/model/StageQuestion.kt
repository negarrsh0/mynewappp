package ir.negar.donyayeminoo_khordsalan.domain.model

enum class QuestionKind {
    TAP_COLOR,
    COUNT_MATCH,
    LETTER_WORD,
    SOUND_CHOICE,
    SHAPE_SIZE,
    HABIT_CHOICE;

    companion object {
        fun fromId(value: String): QuestionKind =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: TAP_COLOR
    }
}

data class StageOption(
    val id: String,
    val labelFa: String,
    val labelEn: String? = null,
    val visualKey: String,
    val colorHex: Long? = null,
    val count: Int? = null,
    val audioKey: String? = null,
)

data class StageQuestion(
    val id: String,
    val promptFa: String,
    val promptEn: String,
    val audioKey: String,
    val animPath: String,
    val kind: QuestionKind,
    val targetId: String,
    val options: List<StageOption>,
    val hintFa: String,
)
