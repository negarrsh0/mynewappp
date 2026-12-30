package ir.negar.donyayeminoo_khordsalan.domain.usecase

import ir.negar.donyayeminoo_khordsalan.domain.model.PurchaseResult
import ir.negar.donyayeminoo_khordsalan.domain.repository.BillingRepository
import javax.inject.Inject

class UnlockPackUseCase @Inject constructor(
    private val billingRepository: BillingRepository,
) {
    suspend fun unlockPack(packId: String): PurchaseResult =
        billingRepository.purchasePack(packId)

    suspend fun unlockFullChest(): PurchaseResult =
        billingRepository.purchaseFullUnlock()

    suspend fun restorePurchases(): PurchaseResult =
        billingRepository.restorePurchases()
}
