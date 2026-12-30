package ir.negar.donyayeminoo_khordsalan.presentation.chest

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.negar.donyayeminoo_khordsalan.R
import ir.negar.donyayeminoo_khordsalan.domain.model.SisterCharacter
import ir.negar.donyayeminoo_khordsalan.domain.model.StickerReward
import ir.negar.donyayeminoo_khordsalan.presentation.components.ParentalGateDialog
import ir.negar.donyayeminoo_khordsalan.presentation.components.PaywallSheet
import ir.negar.donyayeminoo_khordsalan.presentation.components.SisterAvatar
import ir.negar.donyayeminoo_khordsalan.presentation.components.StatusPillBadge
import ir.negar.donyayeminoo_khordsalan.presentation.components.accentColor
import ir.negar.donyayeminoo_khordsalan.presentation.home.HomeUiState
import ir.negar.donyayeminoo_khordsalan.presentation.home.HomeViewModel
import ir.negar.donyayeminoo_khordsalan.ui.theme.MinoGold
import ir.negar.donyayeminoo_khordsalan.ui.theme.MinoGoldLight
import ir.negar.donyayeminoo_khordsalan.ui.theme.RahaTeal
import ir.negar.donyayeminoo_khordsalan.ui.theme.RahaTealLight
import ir.negar.donyayeminoo_khordsalan.ui.theme.StarGold
import ir.negar.donyayeminoo_khordsalan.ui.theme.SuccessMint

@Composable
fun StarChestScreen(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        when (val current = state) {
            HomeUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            is HomeUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(current.messageFa)
                }
            }

            is HomeUiState.Ready -> {
                val totalStars = current.activeProgress.totalStars
                val stickers = buildStickers(totalStars)
                val guidanceItems = listOf(
                    "برای کودکان ۲ تا ۳ سال با مراحل رنگ‌های میلا شروع کنید و خودتان هم نام رنگ‌ها را تکرار کنید.",
                    "همراهی ۵ تا ۱۰ دقیقه بازی روزانه با رایا، شمارش و الفبا را بدون فشار ماندگار می‌کند.",
                    "ستاره‌ها و برچسب‌های مینو و رها برای تشویق تلاش کودک است، حتی اگر اشتباه کند.",
                    "دروازه والدین (نگه‌داشتن دکمه یا حل جمع) از لمس تصادفی خرید جلوگیری می‌کند.",
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .testTag("star_chest_screen"),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item(key = "chest_header") {
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .background(Brush.horizontalGradient(listOf(RahaTealLight, MinoGoldLight)))
                                    .padding(20.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    SisterAvatar(sister = SisterCharacter.RAHA, size = 76.dp, isHighlighted = true)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = stringResource(R.string.star_chest_title),
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = "${current.activeProgress.profile.name} • $totalStars از ${current.totalAvailableStars} ستاره",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                LinearProgressIndicator(
                                    progress = {
                                        (totalStars.toFloat() / current.totalAvailableStars.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = RahaTeal,
                                    trackColor = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                                )
                                if (!current.entitlements.isFullUnlocked) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Button(
                                        onClick = viewModel::onOpenChestClicked,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("chest_unlock_cta"),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = RahaTeal),
                                    ) {
                                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("باز کردن کامل صندوق رها")
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    StatusPillBadge(
                                        label = "همه ۲۸ مرحله باز است!",
                                        containerColor = SuccessMint.copy(alpha = 0.2f),
                                        contentColor = SuccessMint,
                                        icon = Icons.Rounded.CheckCircle,
                                    )
                                }
                            }
                        }
                    }

                    item(key = "stickers_title") {
                        Text(
                            text = "برچسب‌های جایزه",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    items(items = stickers, key = { it.id }) { sticker ->
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = 1.dp,
                                    color = if (sticker.isUnlocked) sticker.sister.accentColor().copy(alpha = 0.55f)
                                    else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(22.dp),
                                ),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                SisterAvatar(
                                    sister = sticker.sister,
                                    size = 54.dp,
                                    isHighlighted = sticker.isUnlocked,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = sticker.titleFa,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = if (sticker.isUnlocked) "دریافت شده!" else "نیاز به ${sticker.requiredStars} ستاره",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (sticker.isUnlocked) SuccessMint else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Icon(
                                    imageVector = if (sticker.isUnlocked) Icons.Rounded.Star else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (sticker.isUnlocked) StarGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }

                    item(key = "guidance_title") {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = MinoGold,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.parent_guidance_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    items(items = guidanceItems) { tip ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = RahaTeal,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(18.dp),
                                )
                                Text(
                                    text = tip,
                                    style = MaterialTheme.typography.bodyLarge,
                                )
                            }
                        }
                    }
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
    }
}

private fun buildStickers(totalStars: Int): List<StickerReward> = listOf(
    StickerReward("stk_mila", "برچسب خرگوش مهربان میلا", 3, "bunny", SisterCharacter.MILA, totalStars >= 3),
    StickerReward("stk_raya", "برچسب دفترچه ستاره‌ای رایا", 6, "book", SisterCharacter.RAYA, totalStars >= 6),
    StickerReward("stk_mino", "برچسب بی‌سیم کاشف مینو", 12, "walkie", SisterCharacter.MINO, totalStars >= 12),
    StickerReward("stk_raha", "برچسب کلید طلایی صندوق رها", 24, "key", SisterCharacter.RAHA, totalStars >= 24),
)
