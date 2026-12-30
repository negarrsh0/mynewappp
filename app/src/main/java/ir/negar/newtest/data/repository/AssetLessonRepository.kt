package ir.negar.donyayeminoo_khordsalan.data.repository

import android.content.Context
import ir.negar.donyayeminoo_khordsalan.data.local.dto.CatalogDto
import ir.negar.donyayeminoo_khordsalan.data.local.dto.toDomain
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonCatalog
import ir.negar.donyayeminoo_khordsalan.domain.model.StageConfig
import ir.negar.donyayeminoo_khordsalan.domain.repository.LessonRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AssetLessonRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json,
    private val ioDispatcher: CoroutineDispatcher,
) : LessonRepository {

    private val mutex = Mutex()
    private var cachedCatalog: LessonCatalog? = null

    override fun observeCatalog(): Flow<LessonCatalog> = flow {
        emit(getCatalog())
    }.flowOn(ioDispatcher)

    override suspend fun getCatalog(): LessonCatalog = mutex.withLock {
        cachedCatalog?.let { return@withLock it }
        withContext(ioDispatcher) {
            val rawJson = context.assets.open(CATALOG_ASSET_FILE).bufferedReader().use { it.readText() }
            val dto = json.decodeFromString<CatalogDto>(rawJson)
            dto.toDomain().also { cachedCatalog = it }
        }
    }

    override suspend fun getStageById(stageId: String): StageConfig? =
        getCatalog().findStageById(stageId)

    companion object {
        const val CATALOG_ASSET_FILE = "lessons_catalog.json"
    }
}
