package ir.negar.donyayeminoo_khordsalan.presentation.stage

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.negar.donyayeminoo_khordsalan.R
import ir.negar.donyayeminoo_khordsalan.domain.model.QuestionKind
import ir.negar.donyayeminoo_khordsalan.domain.model.SisterCharacter
import ir.negar.donyayeminoo_khordsalan.domain.model.StageOption
import ir.negar.donyayeminoo_khordsalan.presentation.components.ParentalGateDialog
import ir.negar.donyayeminoo_khordsalan.presentation.components.PaywallSheet
import ir.negar.donyayeminoo_khordsalan.presentation.components.PlayfulShapeVisual
import ir.negar.donyayeminoo_khordsalan.presentation.components.SisterAvatar
import ir.negar.donyayeminoo_khordsalan.presentation.components.StarRow
import ir.negar.donyayeminoo_khordsalan.presentation.components.accentColor
import ir.negar.donyayeminoo_khordsalan.ui.theme.CoralGentle
import ir.negar.donyayeminoo_khordsalan.ui.theme.FredokaFontFamily
import ir.negar.donyayeminoo_khordsalan.ui.theme.MinoGoldLight
import ir.negar.donyayeminoo_khordsalan.ui.theme.RahaTeal
import ir.negar.donyayeminoo_khordsalan.ui.theme.RahaTealLight
import ir.negar.donyayeminoo_khordsalan.ui.theme.StarGold
import ir.negar.donyayeminoo_khordsalan.ui.theme.SuccessMint

@Composable
fun StagePlayScreen(
    viewModel: StagePlayViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToStage: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        when (val current = state) {
            StagePlayUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            is StagePlayUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(current.messageFa, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onNavigateBack, modifier = Modifier.height(48.dp)) {
                        Text(stringResource(R.string.action_back))
                    }
                }
            }

            is StagePlayUiState.Locked -> {
                LockedStageView(
                    state = current,
                    onBack = onNavigateBack,
                    onUnlockClick = viewModel::onRequestUnlockFromLockedScreen,
                )
                if (current.showParentalGate) {
                    ParentalGateDialog(
                        onVerified = viewModel::onParentalGateVerified,
                        onDismiss = viewModel::onDismissParentalGate,
                    )
                }
                if (current.showPaywallSheet) {
                    PaywallSheet(
                        fullUnlockPriceLabel = current.fullUnlockPriceLabel,
                        isProcessing = current.isBillingProcessing,
                        onUnlockFullChest = viewModel::onUnlockFullChest,
                        onRestorePurchases = viewModel::onRestorePurchases,
                        onDismiss = viewModel::onDismissPaywall,
                    )
                }
            }

            is StagePlayUiState.Playing -> {
                PlayingStageView(
                    state = current,
                    onBack = onNavigateBack,
                    onToggleSound = viewModel::onToggleSound,
                    onReplayAudio = viewModel::onReplayPromptAudio,
                    onOptionSelected = viewModel::onOptionSelected,
                )
            }

            is StagePlayUiState.Completed -> {
                CompletedStageView(
                    state = current,
                    onBackHome = onNavigateBack,
                    onReplay = viewModel::onRetryStage,
                    onNextStage = { nextId -> onNavigateToStage(nextId) },
                )
            }
        }
    }
}

@Composable
private fun LockedStageView(
    state: StagePlayUiState.Locked,
    onBack: () -> Unit,
    onUnlockClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp)
            .padding(24.dp)
            .testTag("stage_locked_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        SisterAvatar(
            sister = SisterCharacter.RAHA,
            size = 110.dp,
            isHighlighted = true,
        )
        Spacer(modifier = Modifier.height(18.dp))
        Surface(
            color = MinoGoldLight,
            shape = CircleShape,
            modifier = Modifier.size(52.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = stringResource(R.string.cd_locked_stage),
                    tint = MaterialTheme.colorScheme.onSecondary,
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = stringResource(R.string.stage_locked_title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.stage_locked_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = onUnlockClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("locked_stage_unlock_button"),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = RahaTeal),
        ) {
            Text(
                text = "باز کردن با تایید والدین",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("locked_stage_back_button"),
            shape = RoundedCornerShape(18.dp),
        ) {
            Text(stringResource(R.string.action_back))
        }
    }
}

@Composable
private fun PlayingStageView(
    state: StagePlayUiState.Playing,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onReplayAudio: () -> Unit,
    onOptionSelected: (String) -> Unit,
) {
    val host = state.stage.hostSister
    val supporter = state.stage.supporterSister
    val progress = (state.questionIndex + if (state.feedback == AnswerFeedback.CORRECT) 1f else 0f) /
        state.totalQuestions.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 640.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("stage_playing_view"),
    ) {
        // Top bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("stage_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.stage.titleFa,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = host.accentColor(),
                    trackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                )
            }

            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("stage_sound_toggle"),
                ) {
                    Icon(
                        imageVector = if (state.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = stringResource(R.string.cd_sound_button),
                        tint = host.accentColor(),
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Host Sister + Speech Bubble + Supporter Reaction
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, host.accentColor().copy(alpha = 0.45f), RoundedCornerShape(26.dp)),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SisterAvatar(
                    sister = host,
                    size = 76.dp,
                    isHighlighted = state.feedback == AnswerFeedback.CORRECT,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.hostLineFa,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = when (state.feedback) {
                            AnswerFeedback.CORRECT -> SuccessMint
                            AnswerFeedback.WRONG -> CoralGentle
                            AnswerFeedback.NONE -> MaterialTheme.colorScheme.onSurface
                        },
                        modifier = Modifier.testTag("stage_prompt_text"),
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.currentQuestion.promptEn,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FredokaFontFamily),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        onClick = onReplayAudio,
                        shape = RoundedCornerShape(50),
                        color = host.accentColor().copy(alpha = 0.14f),
                        contentColor = host.accentColor(),
                        modifier = Modifier.testTag("stage_replay_audio"),
                    ) {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.action_replay_sound),
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_replay_sound),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = state.supporterCheerVisible,
            enter = fadeIn() + scaleIn(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = RahaTealLight,
                    shape = RoundedCornerShape(18.dp),
                ) {
                    Text(
                        text = "${supporter.nameFa}: ${supporter.cheerFa}",
                        style = MaterialTheme.typography.labelLarge,
                        color = RahaTeal,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                SisterAvatar(sister = supporter, size = 44.dp, isHighlighted = true)
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "سؤال ${state.questionIndex + 1} از ${state.totalQuestions}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 4.dp),
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Giant kid-friendly interactive option cards
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            state.currentQuestion.options.forEach { option ->
                OptionCard(
                    kind = state.currentQuestion.kind,
                    option = option,
                    isSelected = state.selectedOptionId == option.id,
                    feedback = if (state.selectedOptionId == option.id) state.feedback else AnswerFeedback.NONE,
                    onClick = { onOptionSelected(option.id) },
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionCard(
    kind: QuestionKind,
    option: StageOption,
    isSelected: Boolean,
    feedback: AnswerFeedback,
    onClick: () -> Unit,
) {
    val optionColor = option.colorHex?.let { Color(it) } ?: MaterialTheme.colorScheme.primary
    val borderColor = when (feedback) {
        AnswerFeedback.CORRECT -> SuccessMint
        AnswerFeedback.WRONG -> CoralGentle
        AnswerFeedback.NONE -> optionColor.copy(alpha = 0.45f)
    }
    val containerColor = when (feedback) {
        AnswerFeedback.CORRECT -> SuccessMint.copy(alpha = 0.14f)
        AnswerFeedback.WRONG -> CoralGentle.copy(alpha = 0.12f)
        AnswerFeedback.NONE -> MaterialTheme.colorScheme.background
    }
    val scale by animateFloatAsState(
        targetValue = if (feedback == AnswerFeedback.CORRECT) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "option_scale",
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        tonalElevation = if (isSelected) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .border(width = if (isSelected) 3.dp else 2.dp, color = borderColor, shape = RoundedCornerShape(24.dp))
            .testTag("stage_option_${option.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (kind) {
                QuestionKind.COUNT_MATCH -> {
                    val count = option.count ?: 1
                    Surface(
                        color = optionColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        FlowRow(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            repeat(count.coerceIn(1, 10)) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = StarGold,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = option.labelFa,
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp),
                        color = optionColor,
                    )
                }

                QuestionKind.LETTER_WORD -> {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(optionColor.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (option.visualKey == "letter_card") {
                            Text(
                                text = option.labelFa,
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFamily = if (option.labelFa.firstOrNull()?.code in 65..122) FredokaFontFamily
                                    else MaterialTheme.typography.displaySmall.fontFamily,
                                    fontSize = 38.sp,
                                ),
                                color = optionColor,
                            )
                        } else {
                            PlayfulShapeVisual(
                                visualKey = option.visualKey,
                                tint = optionColor,
                                size = 56.dp,
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (option.visualKey == "letter_card") (option.labelEn ?: option.labelFa) else option.labelFa,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        if (option.visualKey != "letter_card" && !option.labelEn.isNullOrBlank()) {
                            Text(
                                text = option.labelEn,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = FredokaFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                else -> {
                    PlayfulShapeVisual(
                        visualKey = option.visualKey,
                        tint = optionColor,
                        size = 70.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = option.labelFa,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        if (!option.labelEn.isNullOrBlank()) {
                            Text(
                                text = option.labelEn,
                                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = FredokaFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (feedback == AnswerFeedback.CORRECT) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = SuccessMint,
                    modifier = Modifier.size(32.dp),
                )
            }
        }
    }
}

@Composable
private fun CompletedStageView(
    state: StagePlayUiState.Completed,
    onBackHome: () -> Unit,
    onReplay: () -> Unit,
    onNextStage: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 560.dp)
            .padding(24.dp)
            .testTag("stage_completed_view"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SisterAvatar(sister = state.stage.hostSister, size = 86.dp, isHighlighted = true)
            SisterAvatar(sister = SisterCharacter.RAHA, size = 76.dp, isHighlighted = true)
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = stringResource(R.string.stage_complete_title),
            style = MaterialTheme.typography.displaySmall,
            color = RahaTeal,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "${state.stage.titleFa} با موفقیت کامل شد!",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MinoGoldLight,
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StarRow(
                    starsEarned = state.starsAwarded,
                    maxStars = state.stage.maxStars,
                    starSize = 48.dp,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (state.isNewBest) "رکورد جدید ستاره!" else "${state.starsAwarded} ستاره در صندوق رها ذخیره شد",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        state.nextStage?.let { next ->
            Button(
                onClick = { onNextStage(next.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("stage_next_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RahaTeal),
            ) {
                Icon(
                    imageVector = if (state.isNextStageUnlocked) Icons.Rounded.PlayArrow else Icons.Rounded.Lock,
                    contentDescription = null,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${stringResource(R.string.action_next_stage)}: ${next.titleFa}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = onReplay,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("stage_replay_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("بازی دوباره")
            }
            OutlinedButton(
                onClick = onBackHome,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .testTag("stage_home_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.nav_home))
            }
        }
    }
}
