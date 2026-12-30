package ir.negar.donyayeminoo_khordsalan.domain.model

data class LessonPack(
    val id: String,
    val category: LessonCategory,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val hostSister: SisterCharacter,
    val supporterSister: SisterCharacter,
    val priceLabel: String,
    val isCore: Boolean,
    val stages: List<StageConfig>,
)

data class LessonCatalog(
    val version: Int,
    val fullUnlockPriceLabel: String,
    val packs: List<LessonPack>,
) {
    val allStages: List<StageConfig> get() = packs.flatMap { it.stages }

    fun findStageById(stageId: String): StageConfig? =
        allStages.firstOrNull { it.id == stageId }

    fun findPackById(packId: String): LessonPack? =
        packs.firstOrNull { it.id == packId }

    fun nextStageAfter(stageId: String): StageConfig? {
        val stages = allStages
        val idx = stages.indexOfFirst { it.id == stageId }
        return if (idx in 0 until stages.lastIndex) stages[idx + 1] else null
    }
}
