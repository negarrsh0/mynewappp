package ir.negar.donyayeminoo_khordsalan.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

    @Query("SELECT * FROM child_profiles ORDER BY createdAtMillis ASC")
    fun observeProfiles(): Flow<List<ChildProfileEntity>>

    @Query("SELECT COUNT(*) FROM child_profiles")
    suspend fun getProfileCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ChildProfileEntity)

    @Query("SELECT * FROM stage_progress WHERE profileId = :profileId")
    fun observeProgressForProfile(profileId: String): Flow<List<StageProgressEntity>>

    @Query("SELECT * FROM stage_progress WHERE profileId = :profileId AND stageId = :stageId LIMIT 1")
    suspend fun getStageProgress(profileId: String, stageId: String): StageProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStageProgress(record: StageProgressEntity)

    @Query("SELECT * FROM unlocked_entitlements")
    fun observeEntitlements(): Flow<List<UnlockedEntitlementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntitlement(entitlement: UnlockedEntitlementEntity)
}
