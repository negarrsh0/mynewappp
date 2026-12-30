package ir.negar.donyayeminoo_khordsalan.domain.repository

import ir.negar.donyayeminoo_khordsalan.domain.model.LessonCatalog
import ir.negar.donyayeminoo_khordsalan.domain.model.StageConfig
import kotlinx.coroutines.flow.Flow

interface LessonRepository {
    fun observeCatalog(): Flow<LessonCatalog>
    suspend fun getCatalog(): LessonCatalog
    suspend fun getStageById(stageId: String): StageConfig?
}
