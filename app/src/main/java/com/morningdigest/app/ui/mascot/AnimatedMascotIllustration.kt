package com.morningdigest.app.ui.mascot

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.morningdigest.app.data.prefs.MascotCharacter

/**
 * Wraps [MascotIllustration] with a small always-on animation so the
 * Assistants tab feels alive instead of a static list of photos:
 * - Everyone gently floats/wobbles, like bobbing in a little bubble - phase
 *   offset per [seedIndex] so a row of them doesn't move in lockstep.
 * - Bully additionally gets a pulsing 👍, Beary a pulsing 👎 - a quick,
 *   readable visual cue for "this one's bullish/bearish" before you even
 *   read the text.
 *
 * Purely decorative - runs on a Compose infinite transition, costs nothing
 * when the screen isn't visible (animations pause with composition).
 */
@Composable
fun AnimatedMascotIllustration(
    character: MascotCharacter,
    modifier: Modifier = Modifier.size(120.dp),
    size: Dp = 120.dp,
    seedIndex: Int = 0
) {
    val transition = rememberInfiniteTransition(label = "mascot_${character.id}_$seedIndex")

    val floatPx by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500 + seedIndex * 130, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )
    val wobbleDeg by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100 + seedIndex * 170, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wobble"
    )

    Box(contentAlignment = Alignment.Center) {
        MascotIllustration(
            character,
            modifier = modifier.graphicsLayer {
                translationY = floatPx
                rotationZ = wobbleDeg
            }
        )

        val badge = when (character) {
            MascotCharacter.BULL -> "👍"
            MascotCharacter.BEAR -> "👎"
            else -> null
        }
        if (badge != null) {
            val badgeScale by transition.animateFloat(
                initialValue = 0.85f,
                targetValue = 1.2f,
                animationSpec = infiniteRepeatable(
                    animation = tween(750, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "badge"
            )
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .graphicsLayer {
                        scaleX = badgeScale
                        scaleY = badgeScale
                        translationY = floatPx
                    }
            ) {
                Text(badge, fontSize = (size.value * 0.34f).sp, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
