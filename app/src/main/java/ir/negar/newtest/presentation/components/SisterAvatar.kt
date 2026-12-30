package ir.negar.donyayeminoo_khordsalan.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ir.negar.donyayeminoo_khordsalan.R
import ir.negar.donyayeminoo_khordsalan.domain.model.SisterCharacter

@DrawableRes
fun SisterCharacter.avatarRes(): Int = when (this) {
    SisterCharacter.MILA -> R.drawable.sister_mila
    SisterCharacter.RAYA -> R.drawable.sister_raya
    SisterCharacter.MINO -> R.drawable.sister_mino
    SisterCharacter.RAHA -> R.drawable.sister_raha
}

fun SisterCharacter.accentColor(): Color = Color(accentColorHex)

@Composable
fun SisterAvatar(
    sister: SisterCharacter,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
    isHighlighted: Boolean = false,
    ringWidth: Dp = 3.dp,
) {
    val scale by animateFloatAsState(
        targetValue = if (isHighlighted) 1.08f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "sister_avatar_scale",
    )
    val accent = sister.accentColor()

    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.2f))
            .border(
                width = if (isHighlighted) ringWidth + 1.dp else ringWidth,
                color = if (isHighlighted) accent else accent.copy(alpha = 0.72f),
                shape = CircleShape,
            )
            .padding(2.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = sister.avatarRes()),
            contentDescription = stringResource(R.string.cd_sister_avatar, sister.nameFa),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape),
        )
    }
}
