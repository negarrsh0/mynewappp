package ir.negar.donyayeminoo_khordsalan.domain.usecase

import ir.negar.donyayeminoo_khordsalan.domain.model.ChildProfileProgress
import ir.negar.donyayeminoo_khordsalan.domain.model.EntitlementState
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonCatalog
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonCategory
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonPack
import ir.negar.donyayeminoo_khordsalan.domain.model.StageConfig
import ir.negar.donyayeminoo_khordsalan.domain.repository.BillingRepository
import ir.negar.donyayeminoo_khordsalan.domain.repository.LessonRepository
import ir.negar.donyayeminoo_khordsalan.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

data class CatalogSnapshot(
    val catalog: LessonCatalog,
    val progress: ChildProfileProgress,
    val entitlements: EntitlementState,
    val filteredPacks: List<LessonPack>,
) {
    fun isStageUnlocked(stage: StageConfig): Boolean = entitlements.isStageUnlocked(stage)
    fun isPackUnlocked(pack: LessonPack): Boolean = entitlements.isPackUnlocked(pack)
    fun starsForStage(stageId: String): Int = progress.starsForStage(stageId)
    val totalAvailableStars: Int get() = catalog.allStages.sumOf { it.maxStars }
    val freeStageCount: Int get() = catalog.allStages.count { it.isFree }
}

class ObserveCatalogUseCase @Inject constructor(
    private val lessonRepository: LessonRepository,
    private val progressRepository: ProgressRepository,
    private val billingRepository: BillingRepository,
) {
    operator fun invoke(categoryFilter: LessonCategory? = null): Flow<CatalogSnapshot> =
        combine(
            lessonRepository.observeCatalog(),
            progressRepository.observeActiveProfileProgress(),
            billingRepository.observeEntitlements(),
        ) { catalog, progress, entitlements ->
            val filtered = if (categoryFilter == null) {
                catalog.packs
            } else {
                catalog.packs.filter { it.category == categoryFilter }
            }
            CatalogSnapshot(
                catalog = catalog,
                progress = progress,
                entitlements = entitlements,
                filteredPacks = filtered,
            )
        }
}
