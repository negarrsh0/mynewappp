package ir.negar.donyayeminoo_khordsalan.data.repository

import ir.negar.donyayeminoo_khordsalan.data.local.db.ProgressDao
import ir.negar.donyayeminoo_khordsalan.data.local.db.UnlockedEntitlementEntity
import ir.negar.donyayeminoo_khordsalan.data.local.prefs.ProfilePreferencesDataStore
import ir.negar.donyayeminoo_khordsalan.domain.model.EntitlementState
import ir.negar.donyayeminoo_khordsalan.domain.model.PurchaseResult
import ir.negar.donyayeminoo_khordsalan.domain.repository.BillingRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Local/mock billing repository for development and testing.
 * Persists unlocks inside Room so unlocked packs survive process restarts.
 * Replace this binding in RepositoryModule with Google Play BillingClient for production.
 */
@Singleton
class FakeBillingRepository @Inject constructor(
    private val progressDao: ProgressDao,
    private val prefs: ProfilePreferencesDataStore,
) : BillingRepository {

    override fun observeEntitlements(): Flow<EntitlementState> =
        progressDao.observeEntitlements().map { rows ->
            val ids = rows.map { it.entitlementId }.toSet()
            EntitlementState(
                unlockedPackIds = ids.filterNot { it == FULL_UNLOCK_KEY }.toSet(),
                isFullUnlocked = FULL_UNLOCK_KEY in ids,
            )
        }

    override suspend fun purchasePack(packId: String): PurchaseResult {
        delay(220L)
        progressDao.insertEntitlement(
            UnlockedEntitlementEntity(
                entitlementId = packId,
                unlockedAtMillis = System.currentTimeMillis(),
            )
        )
        return PurchaseResult.Success
    }

    override suspend fun purchaseFullUnlock(): PurchaseResult {
        delay(280L)
        progressDao.insertEntitlement(
            UnlockedEntitlementEntity(
                entitlementId = FULL_UNLOCK_KEY,
                unlockedAtMillis = System.currentTimeMillis(),
            )
        )
        prefs.setFullUnlockMirror(true)
        return PurchaseResult.Success
    }

    override suspend fun restorePurchases(): PurchaseResult {
        delay(180L)
        return PurchaseResult.Success
    }

    companion object {
        const val FULL_UNLOCK_KEY = "__FULL_CHEST_UNLOCK__"
    }
}
