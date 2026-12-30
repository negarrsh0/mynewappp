package ir.negar.donyayeminoo_khordsalan.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.negar.donyayeminoo_khordsalan.domain.model.GameEvent
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonCategory
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonPack
import ir.negar.donyayeminoo_khordsalan.domain.model.ParentalGateReason
import ir.negar.donyayeminoo_khordsalan.domain.model.PurchaseResult
import ir.negar.donyayeminoo_khordsalan.domain.model.SisterCharacter
import ir.negar.donyayeminoo_khordsalan.domain.model.StageConfig
import ir.negar.donyayeminoo_khordsalan.domain.repository.AudioNarrationPlayer
import ir.negar.donyayeminoo_khordsalan.domain.repository.ProgressRepository
import ir.negar.donyayeminoo_khordsalan.domain.usecase.ObserveCatalogUseCase
import ir.negar.donyayeminoo_khordsalan.domain.usecase.UnlockPackUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel @Inject constructor(
    private val observeCatalogUseCase: ObserveCatalogUseCase,
    private val progressRepository: ProgressRepository,
    private val unlockPackUseCase: UnlockPackUseCase,
    private val audioPlayer: AudioNarrationPlayer,
) : ViewModel() {

    private val selectedCategory = MutableStateFlow<LessonCategory?>(null)
    private val spotlightSister = MutableStateFlow(SisterCharacter.MILA)
    private val showAddProfileDialog = MutableStateFlow(false)
    private val pendingParentalGateReason = MutableStateFlow<ParentalGateReason?>(null)
    private val paywallPack = MutableStateFlow<LessonPack?>(null)
    private val showPaywallSheet = MutableStateFlow(false)
    private val isBillingProcessing = MutableStateFlow(false)

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<GameEvent>()
    val events: SharedFlow<GameEvent> = _events.asSharedFlow()

    private data class DialogState(
        val showAddProfile: Boolean,
        val gateReason: ParentalGateReason?,
        val paywallPack: LessonPack?,
        val showPaywall: Boolean,
        val billingBusy: Boolean,
    )

    init {
        observeState()
    }

    private fun observeState() {
        viewModelScope.launch {
            val catalogFlow = selectedCategory.flatMapLatest { filter ->
                observeCatalogUseCase(filter)
            }
            val dialogFlow = combine(
                showAddProfileDialog,
                pendingParentalGateReason,
                paywallPack,
                showPaywallSheet,
                isBillingProcessing,
            ) { addProfile, gateReason, pPack, showPaywall, busy ->
                DialogState(addProfile, gateReason, pPack, showPaywall, busy)
            }

            combine(
                catalogFlow,
                progressRepository.observeProfiles(),
                progressRepository.observeSoundEnabled(),
                spotlightSister,
                dialogFlow,
            ) { snapshot, profiles, soundEnabled, sister, dialogs ->
                audioPlayer.setMuted(!soundEnabled)
                HomeUiState.Ready(
                    profiles = profiles,
                    activeProgress = snapshot.progress,
                    entitlements = snapshot.entitlements,
                    packs = snapshot.filteredPacks,
                    selectedCategory = selectedCategory.value,
                    selectedSisterSpotlight = sister,
                    fullUnlockPriceLabel = snapshot.catalog.fullUnlockPriceLabel,
                    totalAvailableStars = snapshot.totalAvailableStars,
                    freeStageCount = snapshot.freeStageCount,
                    totalStageCount = snapshot.catalog.allStages.size,
                    soundEnabled = soundEnabled,
                    showAddProfileDialog = dialogs.showAddProfile,
                    pendingParentalGateReason = dialogs.gateReason,
                    paywallPack = dialogs.paywallPack,
                    showPaywallSheet = dialogs.showPaywall,
                    isBillingProcessing = dialogs.billingBusy,
                )
            }
                .catch { e ->
                    _uiState.value = HomeUiState.Error(
                        e.localizedMessage ?: "بارگذاری درس‌ها با مشکل روبه‌رو شد."
                    )
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    fun onSelectCategory(category: LessonCategory?) {
        selectedCategory.value = category
    }

    fun onSelectSister(sister: SisterCharacter) {
        spotlightSister.value = sister
        viewModelScope.launch {
            audioPlayer.playVoice("vo_${sister.id.lowercase()}_greeting.ogg")
            _events.emit(GameEvent.ShowFeedbackMessage(sister.greetingFa))
        }
    }

    fun onSelectProfile(profileId: String) {
        viewModelScope.launch {
            progressRepository.selectProfile(profileId)
        }
    }

    fun onToggleSound() {
        val current = (uiState.value as? HomeUiState.Ready)?.soundEnabled ?: true
        viewModelScope.launch {
            progressRepository.setSoundEnabled(!current)
        }
    }

    fun onOpenAddProfile() {
        showAddProfileDialog.value = true
    }

    fun onDismissAddProfile() {
        showAddProfileDialog.value = false
    }

    fun onCreateProfile(name: String, age: Int, favoriteSister: SisterCharacter) {
        viewModelScope.launch {
            progressRepository.createProfile(name, age, favoriteSister)
            showAddProfileDialog.value = false
            _events.emit(GameEvent.ShowFeedbackMessage("پروفایل «$name» ساخته شد!"))
        }
    }

    fun onLockedStageTapped(pack: LessonPack, stage: StageConfig) {
        paywallPack.value = pack
        pendingParentalGateReason.value = ParentalGateReason.UnlockPack(pack.id, stage.id)
        viewModelScope.launch {
            _events.emit(GameEvent.OpenParentalGate(ParentalGateReason.UnlockPack(pack.id, stage.id)))
        }
    }

    fun onOpenChestClicked() {
        paywallPack.value = null
        pendingParentalGateReason.value = ParentalGateReason.UnlockChest
        viewModelScope.launch {
            _events.emit(GameEvent.OpenParentalGate(ParentalGateReason.UnlockChest))
        }
    }

    fun onDismissParentalGate() {
        pendingParentalGateReason.value = null
    }

    fun onParentalGateVerified() {
        val reason = pendingParentalGateReason.value ?: return
        pendingParentalGateReason.value = null
        when (reason) {
            is ParentalGateReason.UnlockPack,
            ParentalGateReason.UnlockChest,
            ParentalGateReason.RestorePurchases,
            -> {
                showPaywallSheet.value = true
            }
        }
    }

    fun onDismissPaywall() {
        showPaywallSheet.value = false
    }

    fun onUnlockPack(packId: String) {
        viewModelScope.launch {
            isBillingProcessing.value = true
            when (val result = unlockPackUseCase.unlockPack(packId)) {
                PurchaseResult.Success -> {
                    showPaywallSheet.value = false
                    audioPlayer.playCelebration()
                    _events.emit(GameEvent.ShowFeedbackMessage("این بسته با موفقیت باز شد!"))
                }

                is PurchaseResult.Error -> {
                    _events.emit(GameEvent.ShowFeedbackMessage(result.messageFa))
                }
            }
            isBillingProcessing.value = false
        }
    }

    fun onUnlockFullChest() {
        viewModelScope.launch {
            isBillingProcessing.value = true
            when (val result = unlockPackUseCase.unlockFullChest()) {
                PurchaseResult.Success -> {
                    showPaywallSheet.value = false
                    audioPlayer.playCelebration()
                    _events.emit(GameEvent.ShowFeedbackMessage("صندوق رها باز شد! همه ۲۸ مرحله آماده بازی هستند."))
                }

                is PurchaseResult.Error -> {
                    _events.emit(GameEvent.ShowFeedbackMessage(result.messageFa))
                }
            }
            isBillingProcessing.value = false
        }
    }

    fun onRestorePurchases() {
        viewModelScope.launch {
            isBillingProcessing.value = true
            unlockPackUseCase.restorePurchases()
            isBillingProcessing.value = false
            _events.emit(GameEvent.ShowFeedbackMessage("خریدهای ذخیره‌شده بررسی شدند."))
        }
    }
}
