package ir.negar.donyayeminoo_khordsalan.domain.repository

import ir.negar.donyayeminoo_khordsalan.domain.model.ChildProfile
import ir.negar.donyayeminoo_khordsalan.domain.model.ChildProfileProgress
import ir.negar.donyayeminoo_khordsalan.domain.model.SisterCharacter
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    fun observeProfiles(): Flow<List<ChildProfile>>
    fun observeActiveProfileId(): Flow<String>
    fun observeActiveProfileProgress(): Flow<ChildProfileProgress>
    fun observeSoundEnabled(): Flow<Boolean>

    suspend fun selectProfile(profileId: String)
    suspend fun createProfile(
        name: String,
        age: Int,
        favoriteSister: SisterCharacter,
    ): ChildProfile

    suspend fun setSoundEnabled(enabled: Boolean)

    suspend fun saveStageCompletion(
        profileId: String,
        stageId: String,
        starsEarned: Int,
        attempts: Int,
    )
}
