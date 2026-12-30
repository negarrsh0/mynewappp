package ir.negar.donyayeminoo_khordsalan.data.local.dto


import ir.negar.donyayeminoo_khordsalan.domain.model.LessonCatalog
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonCategory
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonPack
import ir.negar.donyayeminoo_khordsalan.domain.model.QuestionKind
import ir.negar.donyayeminoo_khordsalan.domain.model.SisterCharacter
import ir.negar.donyayeminoo_khordsalan.domain.model.StageConfig
import ir.negar.donyayeminoo_khordsalan.domain.model.StageOption
import ir.negar.donyayeminoo_khordsalan.domain.model.StageQuestion
import kotlinx.serialization.Serializable

@Serializable
data class CatalogDto(
    val version: Int = 1,
    val fullUnlockPriceLabel: String,
    val packs: List<PackDto>,
)

@Serializable
data class PackDto(
    val id: String,
    val category: String,
    val titleFa: String,
    val titleEn: String,
    val descriptionFa: String,
    val hostSister: String,
    val supporterSister: String,
    val priceLabel: String,
    val isCore: Boolean = true,
    val stages: List<StageDto>,
)

@Serializable
data class StageDto(
    val id: String,
    val packId: String,
    val order: Int,
    val titleFa: String,
    val titleEn: String,
    val hostSister: String,
    val supporterSister: String,
    val minAge: Int,
    val maxAge: Int,
    val isFree: Boolean = false,
    val maxStars: Int = 3,
    val introAudioKey: String,
    val introAnimPath: String,
    val questions: List<QuestionDto>,
)

@Serializable
data class QuestionDto(
    val id: String,
    val promptFa: String,
    val promptEn: String,
    val audioKey: String,
    val animPath: String,
    val kind: String,
    val targetId: String,
    val options: List<OptionDto>,
    val hintFa: String = "",
)

@Serializable
data class OptionDto(
    val id: String,
    val labelFa: String,
    val labelEn: String? = null,
    val visualKey: String,
    val colorHex: String? = null,
    val count: Int? = null,
    val audioKey: String? = null,
)

fun CatalogDto.toDomain(): LessonCatalog = LessonCatalog(
    version = version,
    fullUnlockPriceLabel = fullUnlockPriceLabel,
    packs = packs.map { it.toDomain() },
)

private fun PackDto.toDomain(): LessonPack = LessonPack(
    id = id,
    category = LessonCategory.fromId(category),
    titleFa = titleFa,
    titleEn = titleEn,
    descriptionFa = descriptionFa,
    hostSister = SisterCharacter.fromId(hostSister),
    supporterSister = SisterCharacter.fromId(supporterSister),
    priceLabel = priceLabel,
    isCore = isCore,
    stages = stages.map { it.toDomain() },
)

private fun StageDto.toDomain(): StageConfig = StageConfig(
    id = id,
    packId = packId,
    order = order,
    titleFa = titleFa,
    titleEn = titleEn,
    hostSister = SisterCharacter.fromId(hostSister),
    supporterSister = SisterCharacter.fromId(supporterSister),
    minAge = minAge,
    maxAge = maxAge,
    isFree = isFree,
    maxStars = maxStars,
    introAudioKey = introAudioKey,
    introAnimPath = introAnimPath,
    questions = questions.map { it.toDomain() },
)

private fun QuestionDto.toDomain(): StageQuestion = StageQuestion(
    id = id,
    promptFa = promptFa,
    promptEn = promptEn,
    audioKey = audioKey,
    animPath = animPath,
    kind = QuestionKind.fromId(kind),
    targetId = targetId,
    options = options.map { it.toDomain() },
    hintFa = hintFa,
)

private fun OptionDto.toDomain(): StageOption = StageOption(
    id = id,
    labelFa = labelFa,
    labelEn = labelEn,
    visualKey = visualKey,
    colorHex = colorHex?.removePrefix("#")?.toLongOrNull(16)?.let { raw ->
        if (raw <= 0xFFFFFFL) 0xFF000000L or raw else raw
    },
    count = count,
    audioKey = audioKey,
)
