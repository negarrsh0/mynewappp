package ir.negar.donyayeminoo_khordsalan.domain.model

data class StageConfig(
    val id: String,
    val packId: String,
    val order: Int,
    val titleFa: String,
    val titleEn: String,
    val hostSister: SisterCharacter,
    val supporterSister: SisterCharacter,
    val minAge: Int,
    val maxAge: Int,
    val isFree: Boolean,
    val maxStars: Int,
    val introAudioKey: String,
    val introAnimPath: String,
    val questions: List<StageQuestion>,
)
