package ir.negar.donyayeminoo_khordsalan.domain.model

data class ChildProfile(
    val id: String,
    val name: String,
    val age: Int,
    val favoriteSister: SisterCharacter,
    val createdAtMillis: Long,
)

data class StageProgressRecord(
    val profileId: String,
    val stageId: String,
    val starsEarned: Int,
    val bestAttempts: Int,
    val completedAtMillis: Long,
)

data class ChildProfileProgress(
    val profile: ChildProfile,
    val stageProgress: Map<String, StageProgressRecord>,
    val totalStars: Int,
    val completedStageIds: Set<String>,
) {
    fun starsForStage(stageId: String): Int = stageProgress[stageId]?.starsEarned ?: 0
    fun isStageCompleted(stageId: String): Boolean = stageId in completedStageIds
}

data class EntitlementState(
    val unlockedPackIds: Set<String> = emptySet(),
    val isFullUnlocked: Boolean = false,
) {
    fun isStageUnlocked(stage: StageConfig): Boolean =
        stage.isFree || isFullUnlocked || stage.packId in unlockedPackIds

    fun isPackUnlocked(pack: LessonPack): Boolean =
        isFullUnlocked || pack.id in unlockedPackIds
}

data class StickerReward(
    val id: String,
    val titleFa: String,
    val requiredStars: Int,
    val iconKey: String,
    val sister: SisterCharacter,
    val isUnlocked: Boolean,
)

sealed interface GameEvent {
    data class PlayAudio(val audioKey: String) : GameEvent
    data class ShowUnlockPrompt(val packId: String, val stageId: String?) : GameEvent
    data class OpenParentalGate(val reason: ParentalGateReason) : GameEvent
    data class ShowFeedbackMessage(val messageFa: String) : GameEvent
}

sealed interface ParentalGateReason {
    data class UnlockPack(val packId: String, val stageId: String? = null) : ParentalGateReason
    data object UnlockChest : ParentalGateReason
    data object RestorePurchases : ParentalGateReason
}

sealed interface PurchaseResult {
    data object Success : PurchaseResult
    data class Error(val messageFa: String) : PurchaseResult
}
