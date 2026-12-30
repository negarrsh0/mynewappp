package ir.negar.donyayeminoo_khordsalan.presentation.stage

import ir.negar.donyayeminoo_khordsalan.domain.model.LessonPack
import ir.negar.donyayeminoo_khordsalan.domain.model.StageConfig
import ir.negar.donyayeminoo_khordsalan.domain.model.StageQuestion

enum class AnswerFeedback {
    NONE,
    CORRECT,
    WRONG,
}

sealed interface StagePlayUiState {
    data object Loading : StagePlayUiState

    data class Locked(
        val stage: StageConfig,
        val pack: LessonPack?,
        val fullUnlockPriceLabel: String,
        val showParentalGate: Boolean = false,
        val showPaywallSheet: Boolean = false,
        val isBillingProcessing: Boolean = false,
    ) : StagePlayUiState

    data class Playing(
        val stage: StageConfig,
        val pack: LessonPack?,
        val questionIndex: Int,
        val totalQuestions: Int,
        val currentQuestion: StageQuestion,
        val selectedOptionId: String? = null,
        val feedback: AnswerFeedback = AnswerFeedback.NONE,
        val hostLineFa: String,
        val supporterCheerVisible: Boolean = false,
        val mistakes: Int = 0,
        val attempts: Int = 0,
        val soundEnabled: Boolean = true,
    ) : StagePlayUiState

    data class Completed(
        val stage: StageConfig,
        val starsAwarded: Int,
        val previousBestStars: Int,
        val isNewBest: Boolean,
        val nextStage: StageConfig?,
        val isNextStageUnlocked: Boolean,
    ) : StagePlayUiState

    data class Error(val messageFa: String) : StagePlayUiState
}
