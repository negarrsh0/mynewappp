package ir.negar.donyayeminoo_khordsalan.presentation.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.negar.donyayeminoo_khordsalan.R
import ir.negar.donyayeminoo_khordsalan.domain.model.ChildProfile
import ir.negar.donyayeminoo_khordsalan.domain.model.GameEvent
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonCategory
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonPack
import ir.negar.donyayeminoo_khordsalan.domain.model.SisterCharacter
import ir.negar.donyayeminoo_khordsalan.domain.model.StageConfig
import ir.negar.donyayeminoo_khordsalan.presentation.components.FreeBadge
import ir.negar.donyayeminoo_khordsalan.presentation.components.LockedBadge
import ir.negar.donyayeminoo_khordsalan.presentation.components.ParentalGateDialog
import ir.negar.donyayeminoo_khordsalan.presentation.components.PaywallSheet
import ir.negar.donyayeminoo_khordsalan.presentation.components.SisterAvatar
import ir.negar.donyayeminoo_khordsalan.presentation.components.StarRow
import ir.negar.donyayeminoo_khordsalan.presentation.components.StatusPillBadge
import ir.negar.donyayeminoo_khordsalan.presentation.components.accentColor
import ir.negar.donyayeminoo_khordsalan.presentation.components.icon
import ir.negar.donyayeminoo_khordsalan.ui.theme.EspressoInk
import ir.negar.donyayeminoo_khordsalan.ui.theme.MinoGold
import ir.negar.donyayeminoo_khordsalan.ui.theme.MinoGoldLight
import ir.negar.donyayeminoo_khordsalan.ui.theme.RahaTeal
import ir.negar.donyayeminoo_khordsalan.ui.theme.RahaTealLight
import ir.negar.donyayeminoo_khordsalan.ui.theme.StarGold
import ir.negar.donyayeminoo_khordsalan.ui.theme.SuccessMint
import kotlinx.coroutines.flow.collectLatest

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onStageSelected: (String) -> Unit,
    onOpenChestTab: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collectLatest { event ->
            if (event is GameEvent.ShowFeedbackMessage) {
                snackbarHostState.showSnackbar(event.messageFa)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        when (val current = state) {
            HomeUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            is HomeUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = current.messageFa,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }

            is HomeUiState.Ready -> {
                HomeContent(
                    state = current,
                    onSelectCategory = viewModel::onSelectCategory,
                    onSelectSister = viewModel::onSelectSister,
                    onSelectProfile = viewModel::onSelectProfile,
                    onOpenAddProfile = viewModel::onOpenAddProfile,
                    onToggleSound = viewModel::onToggleSound,
                    onStageClicked = { pack, stage ->
                        if (current.entitlements.isStageUnlocked(stage)) {
                            onStageSelected(stage.id)
                        } else {
                            viewModel.onLockedStageTapped(pack, stage)
                        }
                    },
                    onOpenChestPaywall = viewModel::onOpenChestClicked,
                    onOpenChestTab = onOpenChestTab,
                )

                if (current.showAddProfileDialog) {
                    AddChildProfileDialog(
                        onCreate = viewModel::onCreateProfile,
                        onDismiss = viewModel::onDismissAddProfile,
                    )
                }

                if (current.pendingParentalGateReason != null) {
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
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
        )
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState.Ready,
    onSelectCategory: (LessonCategory?) -> Unit,
    onSelectSister: (SisterCharacter) -> Unit,
    onSelectProfile: (String) -> Unit,
    onOpenAddProfile: () -> Unit,
    onToggleSound: () -> Unit,
    onStageClicked: (LessonPack, StageConfig) -> Unit,
    onOpenChestPaywall: () -> Unit,
    onOpenChestTab: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("home_pack_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "hero") {
                HeroHeaderCard(
                    totalStars = state.activeProgress.totalStars,
                    totalAvailableStars = state.totalAvailableStars,
                    soundEnabled = state.soundEnabled,
                    onToggleSound = onToggleSound,
                    onStarsClick = onOpenChestTab,
                )
            }

            item(key = "profiles") {
                ProfileSelectorRow(
                    profiles = state.profiles,
                    activeProfileId = state.activeProgress.profile.id,
                    onSelectProfile = onSelectProfile,
                    onAddProfile = onOpenAddProfile,
                )
            }

            item(key = "sisters") {
                SisterCastStrip(
                    selectedSister = state.selectedSisterSpotlight,
                    onSelectSister = onSelectSister,
                )
            }

            if (!state.entitlements.isFullUnlocked) {
                item(key = "chest_banner") {
                    RahaChestBanner(
                        freeCount = state.freeStageCount,
                        totalCount = state.totalStageCount,
                        onOpenChest = onOpenChestPaywall,
                    )
                }
            }

            item(key = "filters") {
                CategoryFilterRow(
                    selectedCategory = state.selectedCategory,
                    onSelectCategory = onSelectCategory,
                )
            }

            items(items = state.packs, key = { it.id }) { pack ->
                LessonPackCard(
                    pack = pack,
                    state = state,
                    onStageClicked = { stage -> onStageClicked(pack, stage) },
                    onUnlockPack = {
                        pack.stages.firstOrNull { !state.entitlements.isStageUnlocked(it) }?.let { locked ->
                            onStageClicked(pack, locked)
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun HeroHeaderCard(
    totalStars: Int,
    totalAvailableStars: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onStarsClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp)
            .clip(RoundedCornerShape(28.dp))
            .testTag("home_hero_card"),
    ) {
        Image(
            painter = painterResource(id = R.drawable.sisters_hero),
            contentDescription = stringResource(R.string.brand_title_fa),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.08f),
                            Color.Black.copy(alpha = 0.16f),
                            EspressoInk.copy(alpha = 0.74f),
                        )
                    )
                )
        )

        // Top controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = onStarsClick,
                color = Color.White.copy(alpha = 0.92f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.testTag("home_stars_chip"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = stringResource(R.string.cd_stars_earned, totalStars),
                        tint = StarGold,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$totalStars / $totalAvailableStars",
                        style = MaterialTheme.typography.labelLarge,
                        color = EspressoInk,
                    )
                }
            }

            Surface(
                color = Color.White.copy(alpha = 0.9f),
                shape = CircleShape,
            ) {
                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier.testTag("home_sound_toggle"),
                ) {
                    Icon(
                        imageVector = if (soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = stringResource(R.string.cd_sound_button),
                        tint = RahaTeal,
                    )
                }
            }
        }

        // Bottom brand overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            Text(
                text = stringResource(R.string.brand_title_fa),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.brand_subtitle_fa),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f),
            )
        }
    }
}

@Composable
private fun ProfileSelectorRow(
    profiles: List<ChildProfile>,
    activeProfileId: String,
    onSelectProfile: (String) -> Unit,
    onAddProfile: () -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(items = profiles, key = { it.id }) { profile ->
            val isSelected = profile.id == activeProfileId
            Surface(
                onClick = { onSelectProfile(profile.id) },
                shape = RoundedCornerShape(50),
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("profile_chip_${profile.id}"),
            ) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .padding(start = 6.dp, end = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SisterAvatar(
                        sister = profile.favoriteSister,
                        size = 34.dp,
                        ringWidth = 2.dp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${profile.name} (${profile.age} ساله)",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
        item(key = "add_profile") {
            Surface(
                onClick = onAddProfile,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.testTag("add_profile_button"),
            ) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.action_add_child),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.action_add_child),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun SisterCastStrip(
    selectedSister: SisterCharacter,
    onSelectSister: (SisterCharacter) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                SisterCharacter.entries.forEach { sister ->
                    val active = sister == selectedSister
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectSister(sister) }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("sister_select_${sister.id.lowercase()}"),
                    ) {
                        SisterAvatar(
                            sister = sister,
                            size = 58.dp,
                            isHighlighted = active,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = sister.nameFa,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) sister.accentColor() else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${sister.age} سال",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Text(
                        text = "${selectedSister.nameFa}: ${selectedSister.roleFa}",
                        style = MaterialTheme.typography.labelLarge,
                        color = selectedSister.accentColor(),
                    )
                    Text(
                        text = selectedSister.greetingFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RahaChestBanner(
    freeCount: Int,
    totalCount: Int,
    onOpenChest: () -> Unit,
) {
    Surface(
        onClick = onOpenChest,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, MinoGold.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
            .testTag("home_chest_banner"),
        color = Color.Transparent,
    ) {
        Row(
            modifier = Modifier
                .background(Brush.horizontalGradient(listOf(MinoGoldLight, RahaTealLight)))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SisterAvatar(sister = SisterCharacter.RAHA, size = 50.dp, isHighlighted = true)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.paywall_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "$freeCount مرحله رایگان از $totalCount مرحله — همه رو با هم باز کن!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                color = RahaTeal,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = stringResource(R.string.action_unlock),
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryFilterRow(
    selectedCategory: LessonCategory?,
    onSelectCategory: (LessonCategory?) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "all") {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onSelectCategory(null) },
                label = { Text(stringResource(R.string.filter_all)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("filter_all"),
            )
        }
        items(items = LessonCategory.entries, key = { it.id }) { category ->
            val selected = category == selectedCategory
            FilterChip(
                selected = selected,
                onClick = { onSelectCategory(if (selected) null else category) },
                label = { Text(category.titleFa) },
                leadingIcon = {
                    Icon(
                        imageVector = category.icon(),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(category.accentColorHex),
                    selectedLabelColor = Color.White,
                    selectedLeadingIconColor = Color.White,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("filter_${category.id.lowercase()}"),
            )
        }
    }
}

@Composable
private fun LessonPackCard(
    pack: LessonPack,
    state: HomeUiState.Ready,
    onStageClicked: (StageConfig) -> Unit,
    onUnlockPack: () -> Unit,
) {
    val packAccent = Color(pack.category.accentColorHex)
    val packUnlocked = state.entitlements.isPackUnlocked(pack)
    val hasFreeStage = pack.stages.any { it.isFree }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f), RoundedCornerShape(26.dp))
            .testTag("pack_card_${pack.id}"),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(packAccent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = pack.category.icon(),
                        contentDescription = null,
                        tint = packAccent,
                        modifier = Modifier.size(30.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = pack.titleFa,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        when {
                            packUnlocked -> StatusPillBadge(
                                label = "باز",
                                containerColor = SuccessMint.copy(alpha = 0.16f),
                                contentColor = SuccessMint,
                                icon = Icons.Rounded.CheckCircle,
                            )

                            hasFreeStage -> FreeBadge()
                            else -> LockedBadge()
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = pack.descriptionFa,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                    )
                }

                SisterAvatar(
                    sister = pack.hostSister,
                    size = 46.dp,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(items = pack.stages, key = { it.id }) { stage ->
                    val unlocked = state.entitlements.isStageUnlocked(stage)
                    val stars = state.activeProgress.starsForStage(stage.id)
                    StageTile(
                        stage = stage,
                        packAccent = packAccent,
                        isUnlocked = unlocked,
                        starsEarned = stars,
                        onClick = { onStageClicked(stage) },
                    )
                }
            }

            if (!packUnlocked) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "همراه: ${pack.hostSister.nameFa} و ${pack.supporterSister.nameFa}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    TextButton(
                        onClick = onUnlockPack,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("unlock_pack_btn_${pack.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("باز کردن همه مراحل")
                    }
                }
            }
        }
    }
}

@Composable
private fun StageTile(
    stage: StageConfig,
    packAccent: Color,
    isUnlocked: Boolean,
    starsEarned: Int,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (isUnlocked) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .width(126.dp)
            .border(
                width = if (stage.isFree && starsEarned == 0) 2.dp else 1.dp,
                color = if (isUnlocked) packAccent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(20.dp),
            )
            .testTag("stage_tile_${stage.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (isUnlocked) packAccent.copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Rounded.PlayArrow else Icons.Rounded.Lock,
                    contentDescription = if (isUnlocked) {
                        stringResource(R.string.cd_free_stage)
                    } else {
                        stringResource(R.string.cd_locked_stage)
                    },
                    tint = if (isUnlocked) packAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stage.titleFa,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            when {
                starsEarned > 0 -> StarRow(starsEarned = starsEarned, maxStars = stage.maxStars, starSize = 16.dp)
                stage.isFree -> Text(
                    text = stringResource(R.string.badge_free),
                    style = MaterialTheme.typography.labelSmall,
                    color = SuccessMint,
                    fontWeight = FontWeight.Bold,
                )

                isUnlocked -> Text(
                    text = "شروع بازی",
                    style = MaterialTheme.typography.labelSmall,
                    color = packAccent,
                )

                else -> Text(
                    text = stringResource(R.string.badge_locked),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun AddChildProfileDialog(
    onCreate: (String, Int, SisterCharacter) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var age by remember { mutableIntStateOf(3) }
    var favoriteSister by remember { mutableStateOf(SisterCharacter.MILA) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.profile_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(20) },
                    label = { Text(stringResource(R.string.profile_name_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_name_input"),
                )
                Text(
                    text = "${stringResource(R.string.profile_age_label)}: $age سال",
                    style = MaterialTheme.typography.labelLarge,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    (2..6).forEach { value ->
                        val selected = value == age
                        Surface(
                            onClick = { age = value },
                            shape = CircleShape,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("$value", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    SisterCharacter.entries.forEach { sister ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { favoriteSister = sister }
                                .padding(2.dp),
                        ) {
                            SisterAvatar(
                                sister = sister,
                                size = 44.dp,
                                isHighlighted = favoriteSister == sister,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(name, age, favoriteSister) },
                modifier = Modifier
                    .height(48.dp)
                    .testTag("profile_create_confirm"),
                colors = ButtonDefaults.buttonColors(containerColor = RahaTeal),
            ) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.height(48.dp),
            ) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
