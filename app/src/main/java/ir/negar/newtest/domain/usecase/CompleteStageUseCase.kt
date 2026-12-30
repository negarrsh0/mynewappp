package ir.negar.donyayeminoo_khordsalan.domain.usecase

import ir.negar.donyayeminoo_khordsalan.domain.repository.BillingRepository
import ir.negar.donyayeminoo_khordsalan.domain.repository.LessonRepository
import ir.negar.donyayeminoo_khordsalan.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

sealed interface CompleteStageResult {
    data class Saved(
        val stageId: String,
        val starsAwarded: Int,
        val previousBestStars: Int,
        val isNewBest: Boolean,
    ) : CompleteStageResult

    data class Locked(val packId: String, val stageId: String) : CompleteStageResult
    data class NotFound(val stageId: String) : CompleteStageResult
}

class CompleteStageUseCase @Inject constructor(
    private val lessonRepository: LessonRepository,
    private val progressRepository: ProgressRepository,
    private val billingRepository: BillingRepository,
) {
    suspend operator fun invoke(
        profileId: String,
        stageId: String,
        mistakes: Int,
        attempts: Int,
    ): CompleteStageResult {
        val stage = lessonRepository.getStageById(stageId)
            ?: return CompleteStageResult.NotFound(stageId)

        val entitlements = billingRepository.observeEntitlements().first()
        if (!entitlements.isStageUnlocked(stage)) {
            return CompleteStageResult.Locked(packId = stage.packId, stageId = stage.id)
        }

        val currentProgress = progressRepository.observeActiveProfileProgress().first()
        val previousBest = currentProgress.starsForStage(stageId)

        // Child-friendly star scoring: always reward at least 1 star for finishing!
        val computedStars = when {
            mistakes == 0 -> stage.maxStars
            mistakes <= 2 -> (stage.maxStars - 1).coerceAtLeast(2)
            else -> 1
        }.coerceIn(1, stage.maxStars)

        progressRepository.saveStageCompletion(
            profileId = profileId,
            stageId = stageId,
            starsEarned = computedStars,
            attempts = attempts.coerceAtLeast(1),
        )

        return CompleteStageResult.Saved(
            stageId = stageId,
            starsAwarded = computedStars,
            previousBestStars = previousBest,
            isNewBest = computedStars > previousBest,
        )
    }
}
