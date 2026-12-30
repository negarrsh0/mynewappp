package ir.negar.donyayeminoo_khordsalan.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "child_profiles")
data class ChildProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val age: Int,
    val favoriteSisterId: String,
    val createdAtMillis: Long,
)

@Entity(
    tableName = "stage_progress",
    primaryKeys = ["profileId", "stageId"],
)
data class StageProgressEntity(
    val profileId: String,
    val stageId: String,
    val starsEarned: Int,
    val bestAttempts: Int,
    val completedAtMillis: Long,
)

@Entity(tableName = "unlocked_entitlements")
data class UnlockedEntitlementEntity(
    @PrimaryKey val entitlementId: String,
    val unlockedAtMillis: Long,
)
