package ir.negar.donyayeminoo_khordsalan.presentation.home

import ir.negar.donyayeminoo_khordsalan.domain.model.ChildProfile
import ir.negar.donyayeminoo_khordsalan.domain.model.ChildProfileProgress
import ir.negar.donyayeminoo_khordsalan.domain.model.EntitlementState
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonCategory
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonPack
import ir.negar.donyayeminoo_khordsalan.domain.model.ParentalGateReason
import ir.negar.donyayeminoo_khordsalan.domain.model.SisterCharacter

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Ready(
        val profiles: List<ChildProfile>,
        val activeProgress: ChildProfileProgress,
        val entitlements: EntitlementState,
        val packs: List<LessonPack>,
        val selectedCategory: LessonCategory?,
        val selectedSisterSpotlight: SisterCharacter,
        val fullUnlockPriceLabel: String,
        val totalAvailableStars: Int,
        val freeStageCount: Int,
        val totalStageCount: Int,
        val soundEnabled: Boolean,
        val showAddProfileDialog: Boolean = false,
        val pendingParentalGateReason: ParentalGateReason? = null,
        val paywallPack: LessonPack? = null,
        val showPaywallSheet: Boolean = false,
        val isBillingProcessing: Boolean = false,
    ) : HomeUiState

    data class Error(val messageFa: String) : HomeUiState
}
