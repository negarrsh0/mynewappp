package ir.negar.donyayeminoo_khordsalan.domain.repository

import ir.negar.donyayeminoo_khordsalan.domain.model.EntitlementState
import ir.negar.donyayeminoo_khordsalan.domain.model.PurchaseResult
import kotlinx.coroutines.flow.Flow

interface BillingRepository {
    fun observeEntitlements(): Flow<EntitlementState>
    suspend fun purchasePack(packId: String): PurchaseResult
    suspend fun purchaseFullUnlock(): PurchaseResult
    suspend fun restorePurchases(): PurchaseResult
}
