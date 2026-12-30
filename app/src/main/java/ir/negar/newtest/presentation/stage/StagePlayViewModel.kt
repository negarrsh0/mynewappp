package ir.negar.donyayeminoo_khordsalan.presentation.stage

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.negar.donyayeminoo_khordsalan.domain.model.GameEvent
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonPack
import ir.negar.donyayeminoo_khordsalan.domain.model.ParentalGateReason
import ir.negar.donyayeminoo_khordsalan.domain.model.PurchaseResult
import ir.negar.donyayeminoo_khordsalan.domain.model.StageConfig
import ir.negar.donyayeminoo_khordsalan.domain.repository.AudioNarrationPlayer
import ir.negar.donyayeminoo_khordsalan.domain.repository.BillingRepository
import ir.negar.donyayeminoo_khordsalan.domain.repository.LessonRepository
import ir.negar.donyayeminoo_khordsalan.domain.repository.ProgressRepository
import ir.negar.donyayeminoo_khordsalan.domain.usecase.CompleteStageResult
import ir.negar.donyayeminoo_khordsalan.domain.usecase.CompleteStageUseCase
import ir.negar.donyayeminoo_khordsalan.domain.usecase.UnlockPackUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StagePlayViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val lessonRepository: LessonRepository,
    private val progressRepository: ProgressRepository,
    private val billingRepository: BillingRepository,
    private val completeStageUseCase: CompleteStageUseCase,
    private val unlockPackUseCase: UnlockPackUseCase,
    private val audioPlayer: AudioNarrationPlayer,
) : ViewModel() {

    private val stageIdArg: String = savedStateHandle.get<String>(ARG_STAGE_ID).orEmpty()

    private val _uiState = MutableStateFlow<StagePlayUiState>(StagePlayUiState.Loading)
    val uiState: StateFlow<StagePlayUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<GameEvent>()
    val events: SharedFlow<GameEvent> = _events.asSharedFlow()

    private var cachedStage: StageConfig? = null
    private var cachedPack: LessonPack? = null
    private var cachedFullPrice: String = ""
    private var isAdvancing: Boolean = false

    private val lockedDialogState = MutableStateFlow(LockedDialogs())

    private data class LockedDialogs(
        val showGate: Boolean = false,
        val showPaywall: Boolean = false,
        val isProcessing: Boolean = false,
    )

    init {
        if (stageIdArg.isNotBlank()) {
            loadStage(stageIdArg)
        }
    }

    fun loadStage(stageId: String) {
        viewModelScope.launch {
            val catalog = lessonRepository.getCatalog()
            val stage = catalog.findStageById(stageId)
            if (stage == null) {
                _uiState.value = StagePlayUiState.Error("مرحله مورد نظر پیدا نشد.")
                return@launch
            }
            cachedStage = stage
            cachedPack = catalog.findPackById(stage.packId)
            cachedFullPrice = catalog.fullUnlockPriceLabel

            combine(
                billingRepository.observeEntitlements(),
                progressRepository.observeSoundEnabled(),
                lockedDialogState,
            ) { entitlements, soundEnabled, dialogs ->
                Triple(entitlements, soundEnabled, dialogs)
            }.collect { (entitlements, soundEnabled, dialogs) ->
                audioPlayer.setMuted(!soundEnabled)
                val unlocked = entitlements.isStageUnlocked(stage)
                val current = _uiState.value

                if (!unlocked) {
                    val wasNotLocked = current !is StagePlayUiState.Locked
                    _uiState.value = StagePlayUiState.Locked(
                        stage = stage,
                        pack = cachedPack,
                        fullUnlockPriceLabel = cachedFullPrice,
                        showParentalGate = dialogs.showGate,
                        showPaywallSheet = dialogs.showPaywall,
                        isBillingProcessing = dialogs.isProcessing,
                    )
                    if (wasNotLocked) {
                        _events.emit(GameEvent.ShowUnlockPrompt(stage.packId, stage.id))
                    }
                } else if (current is StagePlayUiState.Loading || current is StagePlayUiState.Locked) {
                    startPlaying(stage, soundEnabled)
                } else if (current is StagePlayUiState.Playing && current.soundEnabled != soundEnabled) {
                    _uiState.value = current.copy(soundEnabled = soundEnabled)
                }
            }
        }
    }

    private suspend fun startPlaying(stage: StageConfig, soundEnabled: Boolean) {
        val firstQuestion = stage.questions.firstOrNull()
        if (firstQuestion == null) {
            _uiState.value = StagePlayUiState.Error("این مرحله هنوز سؤالی ندارد.")
            return
        }
        _uiState.value = StagePlayUiState.Playing(
            stage = stage,
            pack = cachedPack,
            questionIndex = 0,
            totalQuestions = stage.questions.size,
            currentQuestion = firstQuestion,
            hostLineFa = firstQuestion.promptFa,
            soundEnabled = soundEnabled,
        )
        audioPlayer.playVoice(firstQuestion.audioKey)
        _events.emit(GameEvent.PlayAudio(firstQuestion.audioKey))
    }

    fun onReplayPromptAudio() {
        val playing = _uiState.value as? StagePlayUiState.Playing ?: return
        viewModelScope.launch {
            audioPlayer.playVoice(playing.currentQuestion.audioKey)
            _events.emit(GameEvent.PlayAudio(playing.currentQuestion.audioKey))
        }
    }

    fun onToggleSound() {
        val playing = _uiState.value as? StagePlayUiState.Playing ?: return
        viewModelScope.launch {
            progressRepository.setSoundEnabled(!playing.soundEnabled)
        }
    }

    fun onOptionSelected(optionId: String) {
        val playing = _uiState.value as? StagePlayUiState.Playing ?: return
        if (isAdvancing || playing.feedback == AnswerFeedback.CORRECT) return

        val question = playing.currentQuestion
        val newAttempts = playing.attempts + 1

        if (optionId == question.targetId) {
            audioPlayer.playCorrectChime()
            _uiState.value = playing.copy(
                selectedOptionId = optionId,
                feedback = AnswerFeedback.CORRECT,
                hostLineFa = playing.stage.hostSister.cheerFa,
                supporterCheerVisible = true,
                attempts = newAttempts,
            )
            isAdvancing = true
            viewModelScope.launch {
                delay(750L)
                advanceOrComplete(
                    stage = playing.stage,
                    nextIndex = playing.questionIndex + 1,
                    mistakes = playing.mistakes,
                    attempts = newAttempts,
                    soundEnabled = playing.soundEnabled,
                )
                isAdvancing = false
            }
        } else {
            audioPlayer.playRetryChime()
            _uiState.value = playing.copy(
                selectedOptionId = optionId,
                feedback = AnswerFeedback.WRONG,
                hostLineFa = if (question.hintFa.isNotBlank()) {
                    question.hintFa
                } else {
                    playing.stage.hostSister.encourageFa
                },
                supporterCheerVisible = false,
                mistakes = playing.mistakes + 1,
                attempts = newAttempts,
            )
        }
    }

    private suspend fun advanceOrComplete(
        stage: StageConfig,
        nextIndex: Int,
        mistakes: Int,
        attempts: Int,
        soundEnabled: Boolean,
    ) {
        if (nextIndex < stage.questions.size) {
            val nextQuestion = stage.questions[nextIndex]
            _uiState.value = StagePlayUiState.Playing(
                stage = stage,
                pack = cachedPack,
                questionIndex = nextIndex,
                totalQuestions = stage.questions.size,
                currentQuestion = nextQuestion,
                hostLineFa = nextQuestion.promptFa,
                mistakes = mistakes,
                attempts = attempts,
                soundEnabled = soundEnabled,
            )
            audioPlayer.playVoice(nextQuestion.audioKey)
            _events.emit(GameEvent.PlayAudio(nextQuestion.audioKey))
        } else {
            val profileId = progressRepository.observeActiveProfileId().first()
            val result = completeStageUseCase(
                profileId = profileId,
                stageId = stage.id,
                mistakes = mistakes,
                attempts = attempts,
            )
            when (result) {
                is CompleteStageResult.Saved -> {
                    val catalog = lessonRepository.getCatalog()
                    val entitlements = billingRepository.observeEntitlements().first()
                    val nextStage = catalog.nextStageAfter(stage.id)
                    audioPlayer.playCelebration()
                    _uiState.value = StagePlayUiState.Completed(
                        stage = stage,
                        starsAwarded = result.starsAwarded,
                        previousBestStars = result.previousBestStars,
                        isNewBest = result.isNewBest,
                        nextStage = nextStage,
                        isNextStageUnlocked = nextStage?.let { entitlements.isStageUnlocked(it) } ?: false,
                    )
                }

                is CompleteStageResult.Locked -> {
                    _events.emit(GameEvent.ShowUnlockPrompt(result.packId, result.stageId))
                }

                is CompleteStageResult.NotFound -> {
                    _uiState.value = StagePlayUiState.Error("خطا در ذخیره ستاره‌ها.")
                }
            }
        }
    }

    fun onRetryStage() {
        val stage = cachedStage ?: return
        val soundEnabled = true
        viewModelScope.launch {
            startPlaying(stage, soundEnabled)
        }
    }

    fun onRequestUnlockFromLockedScreen() {
        val locked = _uiState.value as? StagePlayUiState.Locked ?: return
        lockedDialogState.value = lockedDialogState.value.copy(showGate = true)
        viewModelScope.launch {
            _events.emit(
                GameEvent.OpenParentalGate(
                    ParentalGateReason.UnlockPack(locked.stage.packId, locked.stage.id)
                )
            )
        }
    }

    fun onDismissParentalGate() {
        lockedDialogState.value = lockedDialogState.value.copy(showGate = false)
    }

    fun onParentalGateVerified() {
        lockedDialogState.value = lockedDialogState.value.copy(showGate = false, showPaywall = true)
    }

    fun onDismissPaywall() {
        lockedDialogState.value = lockedDialogState.value.copy(showPaywall = false)
    }

    fun onUnlockPack(packId: String) {
        viewModelScope.launch {
            lockedDialogState.value = lockedDialogState.value.copy(isProcessing = true)
            when (val result = unlockPackUseCase.unlockPack(packId)) {
                PurchaseResult.Success -> {
                    lockedDialogState.value = LockedDialogs()
                    audioPlayer.playCelebration()
                    _events.emit(GameEvent.ShowFeedbackMessage("بسته باز شد! بیا بازی کنیم!"))
                }

                is PurchaseResult.Error -> {
                    lockedDialogState.value = lockedDialogState.value.copy(isProcessing = false)
                    _events.emit(GameEvent.ShowFeedbackMessage(result.messageFa))
                }
            }
        }
    }

    fun onUnlockFullChest() {
        viewModelScope.launch {
            lockedDialogState.value = lockedDialogState.value.copy(isProcessing = true)
            when (val result = unlockPackUseCase.unlockFullChest()) {
                PurchaseResult.Success -> {
                    lockedDialogState.value = LockedDialogs()
                    audioPlayer.playCelebration()
                    _events.emit(GameEvent.ShowFeedbackMessage("صندوق رها باز شد!"))
                }

                is PurchaseResult.Error -> {
                    lockedDialogState.value = lockedDialogState.value.copy(isProcessing = false)
                    _events.emit(GameEvent.ShowFeedbackMessage(result.messageFa))
                }
            }
        }
    }

    fun onRestorePurchases() {
        viewModelScope.launch {
            lockedDialogState.value = lockedDialogState.value.copy(isProcessing = true)
            unlockPackUseCase.restorePurchases()
            lockedDialogState.value = lockedDialogState.value.copy(isProcessing = false)
            _events.emit(GameEvent.ShowFeedbackMessage("خریدها بررسی شدند."))
        }
    }

    override fun onCleared() {
        audioPlayer.stop()
        super.onCleared()
    }

    companion object {
        const val ARG_STAGE_ID = "stageId"
    }
}
