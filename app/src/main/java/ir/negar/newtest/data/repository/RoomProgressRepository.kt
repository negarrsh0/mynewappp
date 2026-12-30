package ir.negar.donyayeminoo_khordsalan.data.repository

import ir.negar.donyayeminoo_khordsalan.data.local.db.ChildProfileEntity
import ir.negar.donyayeminoo_khordsalan.data.local.db.ProgressDao
import ir.negar.donyayeminoo_khordsalan.data.local.db.StageProgressEntity
import ir.negar.donyayeminoo_khordsalan.data.local.prefs.ProfilePreferencesDataStore
import ir.negar.donyayeminoo_khordsalan.domain.model.ChildProfile
import ir.negar.donyayeminoo_khordsalan.domain.model.ChildProfileProgress
import ir.negar.donyayeminoo_khordsalan.domain.model.SisterCharacter
import ir.negar.donyayeminoo_khordsalan.domain.model.StageProgressRecord
import ir.negar.donyayeminoo_khordsalan.domain.repository.ProgressRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@OptIn(ExperimentalCoroutinesApi::class)
class RoomProgressRepository @Inject constructor(
    private val progressDao: ProgressDao,
    private val prefs: ProfilePreferencesDataStore,
) : ProgressRepository {

    private suspend fun ensureDefaultProfile() {
        if (progressDao.getProfileCount() == 0) {
            progressDao.insertProfile(
                ChildProfileEntity(
                    id = ProfilePreferencesDataStore.DEFAULT_PROFILE_ID,
                    name = "کوچولوی من",
                    age = 3,
                    favoriteSisterId = SisterCharacter.MILA.id,
                    createdAtMillis = System.currentTimeMillis(),
                )
            )
            prefs.setActiveProfileId(ProfilePreferencesDataStore.DEFAULT_PROFILE_ID)
        }
    }

    override fun observeProfiles(): Flow<List<ChildProfile>> =
        progressDao.observeProfiles()
            .onStart { ensureDefaultProfile() }
            .map { entities -> entities.map { it.toDomain() } }

    override fun observeActiveProfileId(): Flow<String> = prefs.activeProfileId

    override fun observeSoundEnabled(): Flow<Boolean> = prefs.soundEnabled

    override fun observeActiveProfileProgress(): Flow<ChildProfileProgress> =
        combine(
            observeProfiles(),
            prefs.activeProfileId,
        ) { profiles, activeId ->
            profiles.firstOrNull { it.id == activeId }
                ?: profiles.firstOrNull()
                ?: ChildProfile(
                    id = ProfilePreferencesDataStore.DEFAULT_PROFILE_ID,
                    name = "کوچولوی من",
                    age = 3,
                    favoriteSister = SisterCharacter.MILA,
                    createdAtMillis = 0L,
                )
        }.flatMapLatest { profile ->
            progressDao.observeProgressForProfile(profile.id).map { rows ->
                val map = rows.associate { row ->
                    row.stageId to StageProgressRecord(
                        profileId = row.profileId,
                        stageId = row.stageId,
                        starsEarned = row.starsEarned,
                        bestAttempts = row.bestAttempts,
                        completedAtMillis = row.completedAtMillis,
                    )
                }
                ChildProfileProgress(
                    profile = profile,
                    stageProgress = map,
                    totalStars = map.values.sumOf { it.starsEarned },
                    completedStageIds = map.keys,
                )
            }
        }

    override suspend fun selectProfile(profileId: String) {
        prefs.setActiveProfileId(profileId)
    }

    override suspend fun createProfile(
        name: String,
        age: Int,
        favoriteSister: SisterCharacter,
    ): ChildProfile {
        val cleanName = name.trim().ifBlank { "کوچولو" }.take(20)
        val id = "profile_${UUID.randomUUID().toString().take(8)}"
        val entity = ChildProfileEntity(
            id = id,
            name = cleanName,
            age = age.coerceIn(2, 6),
            favoriteSisterId = favoriteSister.id,
            createdAtMillis = System.currentTimeMillis(),
        )
        progressDao.insertProfile(entity)
        prefs.setActiveProfileId(id)
        return entity.toDomain()
    }

    override suspend fun setSoundEnabled(enabled: Boolean) {
        prefs.setSoundEnabled(enabled)
    }

    override suspend fun saveStageCompletion(
        profileId: String,
        stageId: String,
        starsEarned: Int,
        attempts: Int,
    ) {
        val existing = progressDao.getStageProgress(profileId, stageId)
        val bestStars = maxOf(existing?.starsEarned ?: 0, starsEarned.coerceIn(1, 3))
        val bestAttempts = if (existing == null) {
            attempts
        } else {
            minOf(existing.bestAttempts, attempts)
        }
        progressDao.upsertStageProgress(
            StageProgressEntity(
                profileId = profileId,
                stageId = stageId,
                starsEarned = bestStars,
                bestAttempts = bestAttempts,
                completedAtMillis = System.currentTimeMillis(),
            )
        )
    }

    private fun ChildProfileEntity.toDomain(): ChildProfile = ChildProfile(
        id = id,
        name = name,
        age = age,
        favoriteSister = SisterCharacter.fromId(favoriteSisterId),
        createdAtMillis = createdAtMillis,
    )
}
