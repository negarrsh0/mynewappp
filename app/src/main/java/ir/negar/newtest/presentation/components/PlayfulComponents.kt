package ir.negar.donyayeminoo_khordsalan.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CleanHands
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.LooksOne
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.negar.donyayeminoo_khordsalan.domain.model.LessonCategory
import ir.negar.donyayeminoo_khordsalan.ui.theme.EspressoInk
import ir.negar.donyayeminoo_khordsalan.ui.theme.StarGold
import ir.negar.donyayeminoo_khordsalan.ui.theme.SuccessMint

fun LessonCategory.icon(): ImageVector = when (this) {
    LessonCategory.COLORS -> Icons.Rounded.Palette
    LessonCategory.NUMBERS -> Icons.Rounded.LooksOne
    LessonCategory.ALPHABET_ANIMALS -> Icons.Rounded.Pets
    LessonCategory.BASIC_ENGLISH -> Icons.Rounded.Translate
    LessonCategory.SHAPES_SIZES -> Icons.Rounded.Category
    LessonCategory.ENV_SOUNDS -> Icons.Rounded.RecordVoiceOver
    LessonCategory.DAILY_HABITS -> Icons.Rounded.CleanHands
}

fun visualKeyIcon(visualKey: String): ImageVector = when (visualKey) {
    "color_drop" -> Icons.Rounded.WaterDrop
    "color_sun" -> Icons.Rounded.WbSunny
    "color_leaf" -> Icons.Rounded.Eco
    "color_heart" -> Icons.Rounded.Favorite
    "color_flower" -> Icons.Rounded.LocalFlorist
    "color_apple" -> Icons.Rounded.Eco
    "icon_wave" -> Icons.Rounded.WavingHand
    "icon_moon" -> Icons.Rounded.NightsStay
    "icon_check" -> Icons.Rounded.CheckCircle
    "icon_book" -> Icons.Rounded.MenuBook
    "icon_home" -> Icons.Rounded.Home
    "icon_music" -> Icons.Rounded.MusicNote
    "icon_alarm" -> Icons.Rounded.Alarm
    "icon_car" -> Icons.Rounded.DirectionsCar
    "icon_wash" -> Icons.Rounded.CleanHands
    "star" -> Icons.Rounded.Star
    else -> Icons.Rounded.AutoAwesome
}

@Composable
fun StarRow(
    starsEarned: Int,
    maxStars: Int = 3,
    starSize: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(maxStars) { index ->
            val filled = index < starsEarned
            Icon(
                imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                contentDescription = null,
                tint = if (filled) StarGold else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(starSize),
            )
        }
    }
}

@Composable
fun StatusPillBadge(
    label: String,
    containerColor: Color,
    contentColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(50),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun LockedBadge(modifier: Modifier = Modifier) {
    StatusPillBadge(
        label = "قفل",
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        icon = Icons.Rounded.Lock,
        modifier = modifier,
    )
}

@Composable
fun FreeBadge(modifier: Modifier = Modifier) {
    StatusPillBadge(
        label = "رایگان",
        containerColor = SuccessMint.copy(alpha = 0.16f),
        contentColor = SuccessMint,
        icon = Icons.Rounded.AutoAwesome,
        modifier = modifier,
    )
}

@Composable
fun PlayfulShapeVisual(
    visualKey: String,
    tint: Color,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
) {
    when (visualKey) {
        "shape_circle", "size_big", "size_small", "size_tiny" -> {
            val fraction = when (visualKey) {
                "size_big" -> 0.94f
                "size_small" -> 0.56f
                "size_tiny" -> 0.34f
                else -> 0.78f
            }
            Canvas(modifier = modifier.size(size)) {
                val radius = (this.size.minDimension / 2f) * fraction
                drawCircle(color = tint, radius = radius)
                drawCircle(
                    color = Color.White.copy(alpha = 0.25f),
                    radius = radius * 0.26f,
                    center = Offset(
                        center.x - radius * 0.28f,
                        center.y - radius * 0.28f,
                    ),
                )
            }
        }

        "shape_square" -> {
            Canvas(modifier = modifier.size(size)) {
                val side = this.size.minDimension * 0.76f
                val left = (this.size.width - side) / 2f
                val top = (this.size.height - side) / 2f
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(left, top),
                    size = Size(side, side),
                    cornerRadius = CornerRadius(18f, 18f),
                )
            }
        }

        "shape_triangle" -> {
            Canvas(modifier = modifier.size(size)) {
                val path = Path().apply {
                    moveTo(this@Canvas.size.width / 2f, this@Canvas.size.height * 0.12f)
                    lineTo(this@Canvas.size.width * 0.88f, this@Canvas.size.height * 0.86f)
                    lineTo(this@Canvas.size.width * 0.12f, this@Canvas.size.height * 0.86f)
                    close()
                }
                drawPath(path = path, color = tint)
            }
        }

        else -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(20.dp))
                    .background(tint.copy(alpha = if (tint == Color(0xFFFAF8F5)) 1f else 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = visualKeyIcon(visualKey),
                    contentDescription = null,
                    tint = if (tint == Color(0xFFFAF8F5)) EspressoInk.copy(alpha = 0.65f) else tint,
                    modifier = Modifier.size(size * 0.58f),
                )
            }
        }
    }
}
