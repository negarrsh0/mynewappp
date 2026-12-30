package ir.negar.donyayeminoo_khordsalan.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChildProfileEntity::class,
        StageProgressEntity::class,
        UnlockedEntitlementEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao
}
